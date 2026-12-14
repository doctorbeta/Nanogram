package org.telegram.saragram;

import android.content.Context;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.util.ArrayList;

/**
 * Group & Channel Admin Power Toolkit (Feature #44):
 * - Scan & remove Deleted Accounts from group/supergroup
 * - Export visible/fetched member list (names, usernames, IDs) to clipboard or Downloads TXT
 * - Show quick group/channel statistics & admin summary
 */
public final class SaragramAdminToolkit {

    private SaragramAdminToolkit() {
    }

    public static void showToolkitDialog(Context context, BaseFragment fragment, int account, TLRPC.Chat chat, TLRPC.ChatFull chatInfo) {
        if (context == null || chat == null) return;
        boolean fa = SaragramStrings.isPersian();
        CharSequence[] opts = fa ? new CharSequence[]{
                "اسکن و حذف اکانت‌های دلیت‌اکانت (Deleted Accounts)",
                "خروجی لیست اعضا و آیدی‌ها (ذخیره در فایل TXT)",
                "کپی لیست اعضای بارگذاری‌شده در کلیپ‌بورد",
                "گزارش آمار و اطلاعات فنی گروه/کانال"
        } : new CharSequence[]{
                "Scan & Remove Deleted Accounts",
                "Export Member List to TXT File",
                "Copy Loaded Members to Clipboard",
                "Group/Channel Technical Summary"
        };

        AlertDialog.Builder b = new AlertDialog.Builder(context);
        b.setTitle(SaragramStrings.get("v2_admin_toolkit"));
        b.setItems(opts, (d, which) -> {
            switch (which) {
                case 0:
                    scanAndCleanDeletedAccounts(context, fragment, account, chat);
                    break;
                case 1:
                    exportMembers(context, fragment, account, chat, true);
                    break;
                case 2:
                    exportMembers(context, fragment, account, chat, false);
                    break;
                case 3:
                    showTechnicalSummary(context, fragment, chat, chatInfo);
                    break;
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) fragment.showDialog(b.create()); else b.show();
    }

    private static void scanAndCleanDeletedAccounts(Context context, BaseFragment fragment, int account, TLRPC.Chat chat) {
        boolean fa = SaragramStrings.isPersian();
        if (!ChatObject.isChannel(chat)) {
            if (fragment != null) {
                BulletinFactory.of(fragment).createErrorBulletin(
                        fa ? "این قابلیت برای سوپرگروه‌ها و کانال‌ها فعال است." : "Available for supergroups and channels."
                ).show();
            }
            return;
        }
        TLRPC.TL_channels_getParticipants req = new TLRPC.TL_channels_getParticipants();
        req.channel = MessagesController.getInstance(account).getInputChannel(chat.id);
        req.filter = new TLRPC.TL_channelParticipantsRecent();
        req.offset = 0;
        req.limit = 200;

        if (fragment != null) {
            SaragramUi.showBulletinSafe(fragment, R.raw.info, fa ? "در حال بررسی لیست اعضا برای اکانت‌های حذف‌شده..." : "Scanning members for deleted accounts...");
        }
        ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (!(response instanceof TLRPC.TL_channels_channelParticipants)) {
                if (fragment != null) {
                    BulletinFactory.of(fragment).createErrorBulletin(
                            fa ? "دسترسی به لیست اعضا امکان‌پذیر نبود." : "Could not fetch participant list."
                    ).show();
                }
                return;
            }
            TLRPC.TL_channels_channelParticipants res = (TLRPC.TL_channels_channelParticipants) response;
            MessagesController.getInstance(account).putUsers(res.users, false);
            ArrayList<TLRPC.User> deletedUsers = new ArrayList<>();
            for (int i = 0; i < res.users.size(); i++) {
                TLRPC.User u = res.users.get(i);
                if (u != null && UserObject.isDeleted(u)) {
                    deletedUsers.add(u);
                }
            }
            if (deletedUsers.isEmpty()) {
                if (fragment != null) {
                    SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, fa ? "هیچ اکانت حذف‌شده‌ای در ۲۰۰ عضو اخیر پیدا نشد." : "No deleted accounts found.");
                }
                return;
            }
            String confirm = fa
                    ? ("تعداد " + deletedUsers.size() + " اکانت حذف‌شده پیدا شد. همه از گروه حذف شوند؟")
                    : ("Found " + deletedUsers.size() + " deleted account(s). Remove them now?");
            new AlertDialog.Builder(context)
                    .setTitle(SaragramStrings.get("v2_admin_toolkit"))
                    .setMessage(confirm)
                    .setPositiveButton(fa ? "حذف همه" : "Remove All", (cd, cw) -> {
                        for (TLRPC.User u : deletedUsers) {
                            MessagesController.getInstance(account).deleteParticipantFromChat(chat.id, u);
                        }
                        if (fragment != null) {
                            BulletinFactory.of(fragment).createSimpleBulletin(R.raw.contact_check,
                                    fa ? (deletedUsers.size() + " اکانت حذف‌شده پاکسازی شد.")
                                            : ("Removed " + deletedUsers.size() + " deleted accounts.")).show();
                        }
                    })
                    .setNegativeButton(SaragramStrings.get("cancel"), null)
                    .show();
        }));
    }

    private static void exportMembers(Context context, BaseFragment fragment, int account, TLRPC.Chat chat, boolean toFile) {
        boolean fa = SaragramStrings.isPersian();
        if (!ChatObject.isChannel(chat)) {
            if (fragment != null) {
                BulletinFactory.of(fragment).createErrorBulletin(
                        fa ? "این قابلیت برای سوپرگروه‌ها و کانال‌ها فعال است." : "Available for supergroups and channels."
                ).show();
            }
            return;
        }
        TLRPC.TL_channels_getParticipants req = new TLRPC.TL_channels_getParticipants();
        req.channel = MessagesController.getInstance(account).getInputChannel(chat.id);
        req.filter = new TLRPC.TL_channelParticipantsRecent();
        req.offset = 0;
        req.limit = 200;
        ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (!(response instanceof TLRPC.TL_channels_channelParticipants)) {
                if (fragment != null) {
                    BulletinFactory.of(fragment).createErrorBulletin(
                            fa ? "دریافت لیست اعضا ناموفق بود." : "Could not load members."
                    ).show();
                }
                return;
            }
            TLRPC.TL_channels_channelParticipants res = (TLRPC.TL_channels_channelParticipants) response;
            StringBuilder sb = new StringBuilder();
            sb.append("# ").append(chat.title).append(" (ID: -100").append(chat.id).append(")\n");
            sb.append("# Count: ").append(res.users.size()).append("\n\n");
            for (int i = 0; i < res.users.size(); i++) {
                TLRPC.User u = res.users.get(i);
                if (u == null) continue;
                String name = UserObject.getUserName(u);
                String uname = !TextUtils.isEmpty(u.username) ? ("@" + u.username) : "-";
                sb.append(i + 1).append(". ").append(name).append(" | ").append(uname).append(" | ID: ").append(u.id);
                if (UserObject.isDeleted(u)) sb.append(" [DELETED]");
                if (u.bot) sb.append(" [BOT]");
                sb.append("\n");
            }
            String content = sb.toString();
            if (toFile) {
                String fname = "members_" + SaragramMediaSaver.sanitizeFileName(chat.title) + ".txt";
                boolean ok = SaragramMediaSaver.saveTextToDownloads(context, fname, content);
                if (fragment != null) {
                    BulletinFactory.of(fragment).createSimpleBulletin(
                            ok ? R.raw.contact_check : R.raw.error,
                            ok ? (fa ? ("ذخیره شد: Downloads/" + fname) : ("Saved: Downloads/" + fname))
                                    : (fa ? "ذخیره فایل ناموفق بود." : "Save failed.")
                    ).show();
                }
            } else {
                AndroidUtilities.addToClipboard(content);
                if (fragment != null) {
                    SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, fa ? ("لیست " + res.users.size() + " عضو کپی شد.") : ("Copied " + res.users.size() + " members."));
                }
            }
        }));
    }

    private static void showTechnicalSummary(Context context, BaseFragment fragment, TLRPC.Chat chat, TLRPC.ChatFull info) {
        boolean fa = SaragramStrings.isPersian();
        int count = info != null && info.participants_count > 0 ? info.participants_count : chat.participants_count;
        int admins = info != null ? info.admins_count : 0;
        int banned = info != null ? info.kicked_count : 0;
        String msg = (fa ? "نام: " : "Title: ") + chat.title
                + "\n" + (fa ? "شناسه: " : "ID: ") + (ChatObject.isChannel(chat) ? ("-100" + chat.id) : ("-" + chat.id))
                + (!TextUtils.isEmpty(chat.username) ? ("\n@" + chat.username) : "")
                + "\n" + (fa ? "تعداد اعضا: " : "Members: ") + count
                + (admins > 0 ? ("\n" + (fa ? "تعداد ادمین‌ها: " : "Admins: ") + admins) : "")
                + (banned > 0 ? ("\n" + (fa ? "تعداد مسدودها: " : "Banned: ") + banned) : "")
                + "\n" + (fa ? "محافظت محتوا: " : "NoForwards: ") + (chat.noforwards ? (fa ? "فعال" : "Yes") : (fa ? "غیرفعال" : "No"));
        AlertDialog.Builder b = new AlertDialog.Builder(context);
        b.setTitle(SaragramStrings.get("v2_admin_toolkit"));
        b.setMessage(msg);
        b.setPositiveButton(SaragramStrings.get("copy_action"), (d, w) -> AndroidUtilities.addToClipboard(msg));
        b.setNegativeButton(SaragramStrings.get("ok"), null);
        if (fragment != null) fragment.showDialog(b.create()); else b.show();
    }
}
