package org.telegram.saragram;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;

import org.telegram.messenger.BuildConfig;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.List;

/**
 * Clean 9-Category Saragram Settings Hub with instant search and hidden In-App Admin Panel entry
 * (visible strictly to phone numbers authorized on https://oxintec.ir/sgpanel).
 */
public class SaragramSettingsActivity extends UniversalFragment {

    private static final int ID_SEARCH = 900;

    private static final int ID_CAT_PROXY = 1;
    private static final int ID_CAT_APPEARANCE = 2;
    private static final int ID_CAT_CUSTOM_LANG = 3;
    private static final int ID_CAT_CHAT = 4;
    private static final int ID_CAT_MEDIA = 5;
    private static final int ID_CAT_PRIVACY = 6;
    private static final int ID_CAT_TOOLS = 7;
    private static final int ID_CAT_ACCESSIBILITY = 8;
    private static final int ID_CAT_ABOUT = 9;
    private static final int ID_MY_CREATED_CHATS = 10;
    private static final int ID_SECRET_ADMIN = 99;

    private String searchQuery = "";

    @Override
    protected boolean useSimpleActionBar() {
        return false;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        fragmentView = super.createView(context);
        listView.setSections();
        listView.setSectionsDrawBackground(true);

        if (actionBar != null) {
            ActionBarMenu menu = actionBar.createMenu();
            ActionBarMenuItem searchItem = menu.addItem(ID_SEARCH, R.drawable.outline_header_search)
                    .setIsSearchField(true)
                    .setActionBarMenuItemSearchListener(new ActionBarMenuItem.ActionBarMenuItemSearchListener() {
                        @Override
                        public void onSearchExpand() {
                            refresh();
                        }

                        @Override
                        public void onSearchCollapse() {
                            searchQuery = "";
                            refresh();
                        }

                        @Override
                        public void onTextChanged(EditText editText) {
                            searchQuery = editText != null && editText.getText() != null
                                    ? editText.getText().toString().trim()
                                    : "";
                            refresh();
                        }
                    });
            searchItem.setSearchFieldHint(SaragramStrings.get("settings_search_hint"));
            searchItem.setContentDescription(SaragramStrings.get("settings_search_hint"));
        }

        return fragmentView;
    }

    private boolean saragramSettingsUnlocked = false;

    @Override
    public void onResume() {
        super.onResume();
        if (SaragramConfig.isLockSettingsEnabled() && SaragramChatLockManager.hasPin() && !saragramSettingsUnlocked && getParentActivity() != null) {
            if (listView != null) listView.setVisibility(View.INVISIBLE);
            SaragramChatLockManager.promptUnlock(getParentActivity(), this, -999999L, () -> {
                saragramSettingsUnlocked = true;
                if (listView != null) listView.setVisibility(View.VISIBLE);
                SaragramPanelClient.checkAdminPhoneAsync(currentAccount, ok -> refresh());
                refresh();
            }, this::finishFragment);
            return;
        }
        SaragramPanelClient.checkAdminPhoneAsync(currentAccount, ok -> refresh());
        refresh();
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return null;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    protected CharSequence getTitle() {
        return SaragramStrings.get("settings_title");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (!TextUtils.isEmpty(searchQuery)) {
            List<SaragramSettingsSearch.Entry> matches = SaragramSettingsSearch.search(searchQuery);
            if (matches.isEmpty()) {
                items.add(UItem.asShadow(SaragramStrings.get("settings_search_empty")));
                return;
            }
            items.add(UItem.asHeader(SaragramStrings.format("settings_search_results_fmt", matches.size())));
            for (SaragramSettingsSearch.Entry e : matches) {
                String title = SaragramStrings.get(e.titleKey);
                if (e.isToggle()) {
                    items.add(UItem.asCheck(e.id, title).setChecked(e.getter.get()));
                } else {
                    items.add(UItem.asButton(e.id, title, SaragramStrings.get(e.categoryKey)));
                }
            }
            return;
        }

        items.add(UItem.asHeader(SaragramStrings.get("sec_categories")));
        items.add(UItem.asButton(ID_MY_CREATED_CHATS, SaragramStrings.get("v211_my_created_chats")));
        items.add(UItem.asButton(ID_CAT_PROXY, SaragramStrings.get("cat_proxy"), SaragramProxyManager.getCurrentSummary()));
        items.add(UItem.asButton(ID_CAT_APPEARANCE, SaragramStrings.get("cat_appearance")));
        int langCount = SaragramCustomLanguageManager.getActiveRulesCount();
        items.add(UItem.asButton(
                ID_CAT_CUSTOM_LANG,
                SaragramStrings.get("cat_custom_lang"),
                SaragramCustomLanguageManager.isEnabled() && langCount > 0 ? String.valueOf(langCount) : ""
        ));
        items.add(UItem.asButton(ID_CAT_CHAT, SaragramStrings.get("cat_chats_only")));
        items.add(UItem.asButton(ID_CAT_MEDIA, SaragramStrings.get("cat_media_audio")));
        items.add(UItem.asButton(
                ID_CAT_PRIVACY,
                SaragramStrings.get("cat_privacy"),
                SaragramConfig.isAnyGhostActive() ? SaragramStrings.get("cat_privacy_on") : ""
        ));
        items.add(UItem.asButton(ID_CAT_TOOLS, SaragramStrings.get("cat_tools")));
        items.add(UItem.asButton(ID_CAT_ACCESSIBILITY, SaragramStrings.get("cat_accessibility")));
        items.add(UItem.asButton(ID_CAT_ABOUT, SaragramStrings.get("cat_about_updates"), "v" + BuildConfig.SARAGRAM_VERSION));

        if (SaragramPanelClient.isCurrentUserAuthorizedAdmin(currentAccount)) {
            items.add(UItem.asButton(ID_SECRET_ADMIN, SaragramStrings.get("secret_admin_panel_btn"), SaragramPanelClient.getCurrentAdminRole()).accent());
        }

        items.add(UItem.asShadow(SaragramStrings.format("about_footer_fmt", BuildConfig.SARAGRAM_VERSION)));
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id >= 5000) {
            SaragramSettingsSearch.Entry entry = SaragramSettingsSearch.findById(item.id);
            if (entry != null) {
                if (entry.isToggle()) {
                    boolean next = !entry.getter.get();
                    entry.setter.set(next);
                    getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                    refresh();
                } else if (entry.action != null) {
                    entry.action.run(this);
                }
            }
            return;
        }
        switch (item.id) {
            case ID_MY_CREATED_CHATS: presentFragment(new SaragramMyCreatedChatsActivity()); return;
            case ID_CAT_PROXY: presentFragment(new SaragramProxySettingsActivity()); return;
            case ID_CAT_APPEARANCE: presentFragment(new SaragramGeneralSettingsActivity()); return;
            case ID_CAT_CUSTOM_LANG: presentFragment(new SaragramCustomLanguageActivity()); return;
            case ID_CAT_CHAT: presentFragment(new SaragramChatSettingsActivity()); return;
            case ID_CAT_MEDIA: presentFragment(new SaragramMediaSettingsActivity()); return;
            case ID_CAT_PRIVACY: presentFragment(new SaragramPrivacySettingsActivity()); return;
            case ID_CAT_TOOLS: presentFragment(new SaragramToolsSettingsActivity()); return;
            case ID_CAT_ACCESSIBILITY: presentFragment(new SaragramAccessibilitySettingsActivity()); return;
            case ID_CAT_ABOUT: presentFragment(new SaragramAboutSettingsActivity()); return;
            case ID_SECRET_ADMIN: SaragramPanelClient.openInAppAdminPanel(getParentActivity(), currentAccount); return;
            default: return;
        }
    }
}
