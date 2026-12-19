package org.telegram.saragram;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.ProfileSearchCell;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;

/**
 * Dedicated "My Groups & Channels" screen (User Reports #6 & #7):
 * Lists every group and channel created/owned by the current user,
 * organized into 3 accessible top tabs: All, My Groups, My Channels,
 * with live search and automatic server refresh (including archived/forgotten chats).
 */
public class SaragramMyCreatedChatsActivity extends BaseFragment {

    private static final int TAB_ALL = 0;
    private static final int TAB_GROUPS = 1;
    private static final int TAB_CHANNELS = 2;

    private final ArrayList<TLRPC.Chat> allCreatedChats = new ArrayList<>();
    private final ArrayList<TLRPC.Chat> visibleChats = new ArrayList<>();
    private int currentTab = TAB_ALL;
    private String searchQuery = "";
    private boolean loadingFromServer = false;

    private TextView tabAllView;
    private TextView tabGroupsView;
    private TextView tabChannelsView;
    private TextView emptyView;
    private RecyclerListView listView;
    private ListAdapter adapter;

    @Override
    public View createView(Context context) {
        boolean fa = SaragramStrings.isPersian();

        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(fa ? "گروه‌ها و کانال‌های من" : "My Groups & Channels");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == 2) {
                    refreshFromServer();
                }
            }
        });

        ActionBarMenu menu = actionBar.createMenu();
        ActionBarMenuItem searchItem = menu.addItem(1, R.drawable.outline_header_search).setIsSearchField(true).setActionBarMenuItemSearchListener(new ActionBarMenuItem.ActionBarMenuItemSearchListener() {
            @Override
            public void onTextChanged(EditText editText) {
                searchQuery = editText.getText() != null ? editText.getText().toString().trim() : "";
                applyFilterAndRefresh();
            }

            @Override
            public void onSearchCollapse() {
                searchQuery = "";
                applyFilterAndRefresh();
            }
        });
        searchItem.setSearchFieldHint(fa ? "جست‌وجو بین گروه‌ها و کانال‌های من..." : "Search my groups & channels...");
        searchItem.setContentDescription(fa ? "جست‌وجو" : "Search");

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        // 3 accessible top tabs: All | My Groups | My Channels
        LinearLayout tabBar = new LinearLayout(context);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        tabBar.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(6), AndroidUtilities.dp(8), AndroidUtilities.dp(6));

        tabAllView = createTabButton(context, fa ? "همه" : "All", TAB_ALL);
        tabGroupsView = createTabButton(context, fa ? "گروه‌های من" : "My Groups", TAB_GROUPS);
        tabChannelsView = createTabButton(context, fa ? "کانال‌های من" : "My Channels", TAB_CHANNELS);

        tabBar.addView(tabAllView, new LinearLayout.LayoutParams(0, AndroidUtilities.dp(40), 1f));
        tabBar.addView(tabGroupsView, new LinearLayout.LayoutParams(0, AndroidUtilities.dp(40), 1f));
        tabBar.addView(tabChannelsView, new LinearLayout.LayoutParams(0, AndroidUtilities.dp(40), 1f));
        root.addView(tabBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        View divider = new View(context);
        divider.setBackgroundColor(Theme.getColor(Theme.key_divider));
        root.addView(divider, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 1));

        FrameLayout contentContainer = new FrameLayout(context);
        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        listView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        adapter = new ListAdapter(context);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((view, position) -> {
            if (position < 0 || position >= visibleChats.size()) return;
            TLRPC.Chat chat = visibleChats.get(position);
            if (chat == null) return;
            Bundle args = new Bundle();
            args.putLong("chat_id", chat.id);
            presentFragment(new ChatActivity(args));
        });
        contentContainer.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        emptyView = new TextView(context);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        emptyView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        emptyView.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(24), AndroidUtilities.dp(24), AndroidUtilities.dp(24));
        emptyView.setVisibility(View.GONE);
        contentContainer.addView(emptyView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        root.addView(contentContainer, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1f));

        loadFromLocalCache();
        updateTabStyles();
        refreshFromServer();

        fragmentView = root;
        return fragmentView;
    }

    private TextView createTabButton(Context context, String label, int tabIndex) {
        TextView tv = new TextView(context);
        tv.setText(label);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        tv.setTypeface(AndroidUtilities.bold());
        tv.setFocusable(true);
        tv.setClickable(true);
        tv.setOnClickListener(v -> {
            if (currentTab != tabIndex) {
                currentTab = tabIndex;
                updateTabStyles();
                applyFilterAndRefresh();
                SaragramAccessibility.announce(tv.getText());
            }
        });
        return tv;
    }

    private void updateTabStyles() {
        boolean fa = SaragramStrings.isPersian();
        int groupsCount = 0;
        int channelsCount = 0;
        for (TLRPC.Chat c : allCreatedChats) {
            if (ChatObject.isChannelAndNotMegaGroup(c)) {
                channelsCount++;
            } else {
                groupsCount++;
            }
        }
        int totalCount = allCreatedChats.size();
        styleTab(tabAllView, (fa ? "همه" : "All") + " (" + totalCount + ")", currentTab == TAB_ALL);
        styleTab(tabGroupsView, (fa ? "گروه‌های من" : "My Groups") + " (" + groupsCount + ")", currentTab == TAB_GROUPS);
        styleTab(tabChannelsView, (fa ? "کانال‌های من" : "My Channels") + " (" + channelsCount + ")", currentTab == TAB_CHANNELS);
    }

    private void styleTab(TextView tv, String text, boolean selected) {
        if (tv == null) return;
        tv.setText(text);
        tv.setSelected(selected);
        int accent = Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4);
        int normal = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText);
        tv.setTextColor(selected ? Theme.getColor(Theme.key_featuredStickers_buttonText) : normal);
        if (selected) {
            tv.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(10), accent));
        } else {
            tv.setBackground(null);
        }
        boolean fa = SaragramStrings.isPersian();
        tv.setContentDescription(text + (selected ? (fa ? "، انتخاب شده" : ", selected") : ""));
    }

    private void loadFromLocalCache() {
        LinkedHashMap<Long, TLRPC.Chat> map = new LinkedHashMap<>();
        MessagesController mc = getMessagesController();
        if (mc != null) {
            ArrayList<TLRPC.Dialog> dialogs = mc.getAllDialogs();
            if (dialogs != null) {
                for (int i = 0; i < dialogs.size(); i++) {
                    TLRPC.Dialog d = dialogs.get(i);
                    if (d == null || d.id >= 0) continue;
                    TLRPC.Chat chat = mc.getChat(-d.id);
                    if (isOwnedGroupOrChannel(chat)) {
                        map.put(chat.id, chat);
                    }
                }
            }
        }
        mergeChats(map);
    }

    private void refreshFromServer() {
        if (loadingFromServer) return;
        loadingFromServer = true;

        final LinkedHashMap<Long, TLRPC.Chat> collected = new LinkedHashMap<>();
        for (TLRPC.Chat c : allCreatedChats) {
            collected.put(c.id, c);
        }

        // Request 1: All basic groups + supergroups + private/public channels from server
        TLRPC.TL_messages_getAllChats reqAll = new TLRPC.TL_messages_getAllChats();
        getConnectionsManager().sendRequest(reqAll, (res, err) -> {
            if (res instanceof TLRPC.messages_Chats) {
                TLRPC.messages_Chats chatsRes = (TLRPC.messages_Chats) res;
                getMessagesController().putChats(chatsRes.chats, false);
                synchronized (collected) {
                    for (TLRPC.Chat c : chatsRes.chats) {
                        if (isOwnedGroupOrChannel(c)) {
                            collected.put(c.id, c);
                        }
                    }
                }
            }
            // Request 2: Admined/owned public channels (catches public channels not returned in basic list)
            TLRPC.TL_channels_getAdminedPublicChannels reqPub = new TLRPC.TL_channels_getAdminedPublicChannels();
            getConnectionsManager().sendRequest(reqPub, (res2, err2) -> {
                if (res2 instanceof TLRPC.messages_Chats) {
                    TLRPC.messages_Chats pubRes = (TLRPC.messages_Chats) res2;
                    getMessagesController().putChats(pubRes.chats, false);
                    synchronized (collected) {
                        for (TLRPC.Chat c : pubRes.chats) {
                            if (isOwnedGroupOrChannel(c)) {
                                collected.put(c.id, c);
                            }
                        }
                    }
                }
                AndroidUtilities.runOnUIThread(() -> {
                    loadingFromServer = false;
                    synchronized (collected) {
                        mergeChats(collected);
                    }
                });
            }, ConnectionsManager.RequestFlagFailOnServerErrors);
        }, ConnectionsManager.RequestFlagFailOnServerErrors);
    }

    private static boolean isOwnedGroupOrChannel(TLRPC.Chat chat) {
        if (chat == null || chat.deactivated || chat.left || chat.kicked || chat.migrated_to != null) {
            return false;
        }
        return chat.creator;
    }

    private void mergeChats(LinkedHashMap<Long, TLRPC.Chat> map) {
        allCreatedChats.clear();
        allCreatedChats.addAll(map.values());
        Collections.sort(allCreatedChats, (a, b) -> {
            String ta = a != null && a.title != null ? a.title : "";
            String tb = b != null && b.title != null ? b.title : "";
            return ta.compareToIgnoreCase(tb);
        });
        updateTabStyles();
        applyFilterAndRefresh();
    }

    private void applyFilterAndRefresh() {
        visibleChats.clear();
        String q = searchQuery == null ? "" : searchQuery.toLowerCase(Locale.ROOT);
        for (TLRPC.Chat c : allCreatedChats) {
            boolean isChannel = ChatObject.isChannelAndNotMegaGroup(c);
            if (currentTab == TAB_GROUPS && isChannel) continue;
            if (currentTab == TAB_CHANNELS && !isChannel) continue;
            if (!TextUtils.isEmpty(q)) {
                String title = c.title != null ? c.title.toLowerCase(Locale.ROOT) : "";
                String uname = c.username != null ? c.username.toLowerCase(Locale.ROOT) : "";
                if (!title.contains(q) && !uname.contains(q)) {
                    continue;
                }
            }
            visibleChats.add(c);
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        if (emptyView != null) {
            boolean fa = SaragramStrings.isPersian();
            if (visibleChats.isEmpty()) {
                emptyView.setVisibility(View.VISIBLE);
                if (loadingFromServer) {
                    emptyView.setText(fa ? "در حال دریافت لیست گروه‌ها و کانال‌های شما..." : "Loading your groups and channels...");
                } else if (currentTab == TAB_GROUPS) {
                    emptyView.setText(fa ? "گروهی که سازنده آن باشید پیدا نشد." : "No groups created by you were found.");
                } else if (currentTab == TAB_CHANNELS) {
                    emptyView.setText(fa ? "کانالی که سازنده آن باشید پیدا نشد." : "No channels created by you were found.");
                } else {
                    emptyView.setText(fa ? "گروه یا کانالی که سازنده آن باشید پیدا نشد." : "No groups or channels created by you were found.");
                }
            } else {
                emptyView.setVisibility(View.GONE);
            }
        }
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {
        private final Context mContext;

        ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return true;
        }

        @Override
        public int getItemCount() {
            return visibleChats.size();
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ProfileSearchCell cell = new ProfileSearchCell(mContext);
            cell.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            return new RecyclerListView.Holder(cell);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            ProfileSearchCell cell = (ProfileSearchCell) holder.itemView;
            TLRPC.Chat chat = visibleChats.get(position);
            boolean fa = SaragramStrings.isPersian();
            boolean isChannel = ChatObject.isChannelAndNotMegaGroup(chat);
            String typeStr = isChannel
                    ? (fa ? "کانال (سازنده)" : "Channel (Creator)")
                    : (fa ? "گروه (سازنده)" : "Group (Creator)");
            StringBuilder sub = new StringBuilder(typeStr);
            if (!TextUtils.isEmpty(chat.username)) {
                sub.append(" • @").append(chat.username);
            }
            if (chat.participants_count > 0) {
                sub.append(" • ").append(chat.participants_count).append(fa ? " عضو" : " members");
            }
            cell.setData(chat, null, chat.title, sub.toString(), false, false);
            cell.useSeparator = position < visibleChats.size() - 1;
            cell.setContentDescription((chat.title != null ? chat.title : "") + ". " + sub);
        }
    }
}
