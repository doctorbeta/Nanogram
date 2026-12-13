package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildConfig;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/**
 * Category 9: Updates, What's New Changelog, Backup/Restore, Cache Cleaners, Bug Reports,
 * About Saragram, and Secret In-App Admin Panel entry (visible ONLY to authorized admin phone numbers).
 */
public class SaragramAboutSettingsActivity extends UniversalFragment {

    private static final int REQ_EXPORT_BACKUP = 7641;
    private static final int REQ_IMPORT_BACKUP = 7642;

    private static final int ID_WHATS_NEW = 1;
    private static final int ID_AUTO_UPDATE = 2;
    private static final int ID_CHECK_UPDATE = 3;
    private static final int ID_BUG_REPORT = 4;
    private static final int ID_QUICK_CACHE = 5;
    private static final int ID_SELECTIVE_CACHE = 6;
    private static final int ID_EXPORT_BACKUP = 7;
    private static final int ID_IMPORT_BACKUP = 8;
    private static final int ID_CHANNEL = 9;
    private static final int ID_GITHUB = 10;
    private static final int ID_SECRET_ADMIN = 99;
    private static final int ID_V21_BUG_TRACKER = 650;
    private static final int ID_V21_MY_BUG_REPORTS = 6501;

    private long cachedSizeBytes = -1L;
    private boolean cleaningCache = false;

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        fragmentView = super.createView(context);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        return fragmentView;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshCacheSize();
        SaragramPanelClient.checkAdminPhoneAsync(currentAccount, ok -> refresh());
        refresh();
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private void refreshCacheSize() {
        if (getParentActivity() == null) return;
        SaragramCacheCleaner.computeCacheSizeAsync(getParentActivity(), bytes -> {
            cachedSizeBytes = bytes;
            refresh();
        });
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    protected CharSequence getTitle() {
        return SaragramStrings.get("cat_about_updates");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(SaragramStrings.get("sec_updates_about")));
        items.add(UItem.asButton(ID_WHATS_NEW, SaragramStrings.get("whats_new_menu"), "v" + BuildConfig.SARAGRAM_VERSION));
        items.add(UItem.asCheck(ID_AUTO_UPDATE, SaragramStrings.get("auto_check_updates"))
                .setChecked(SaragramConfig.isAutoCheckUpdatesEnabled()));
        items.add(UItem.asButton(ID_CHECK_UPDATE, SaragramStrings.get("check_updates_now")));
        items.add(UItem.asButton(ID_BUG_REPORT, SaragramStrings.get("bug_report_title")));
        items.add(UItem.asCheck(ID_V21_BUG_TRACKER, SaragramStrings.get("v21_bug_tracker"))
                .setChecked(SaragramConfig.isMyBugReportsTrackerEnabled()));
        if (SaragramConfig.isMyBugReportsTrackerEnabled()) {
            items.add(UItem.asButton(ID_V21_MY_BUG_REPORTS, SaragramStrings.get("v21_my_bug_reports_btn")));
        }

        items.add(UItem.asHeader(SaragramStrings.get("sec_backup")));
        String cacheVal = (cachedSizeBytes < 0 || cleaningCache)
                ? SaragramStrings.get("cache_calculating")
                : AndroidUtilities.formatFileSize(cachedSizeBytes);
        items.add(UItem.asButton(ID_QUICK_CACHE, SaragramStrings.get("quick_cache_clean"), cacheVal));
        items.add(UItem.asButton(ID_SELECTIVE_CACHE, SaragramStrings.get("selective_cache_clean")));
        items.add(UItem.asButton(ID_EXPORT_BACKUP, SaragramStrings.get("backup_export")));
        items.add(UItem.asButton(ID_IMPORT_BACKUP, SaragramStrings.get("backup_import")));

        items.add(UItem.asHeader(SaragramStrings.get("settings_help_header")));
        items.add(UItem.asButton(ID_CHANNEL, SaragramStrings.get("open_channel")));
        items.add(UItem.asButton(ID_GITHUB, SaragramStrings.get("open_github")));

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
        switch (item.id) {
            case ID_WHATS_NEW:
                SaragramChangelogHelper.showChangelogDialog(getParentActivity(), false);
                return;
            case ID_AUTO_UPDATE:
                SaragramConfig.setAutoCheckUpdatesEnabled(!SaragramConfig.isAutoCheckUpdatesEnabled());
                refresh();
                return;
            case ID_CHECK_UPDATE:
                SaragramUpdater.checkForUpdates(getParentActivity(), true);
                return;
            case ID_BUG_REPORT:
                SaragramPanelClient.showBugReportDialog(getParentActivity(), this);
                return;
            case ID_V21_BUG_TRACKER:
                SaragramConfig.setMyBugReportsTrackerEnabled(!SaragramConfig.isMyBugReportsTrackerEnabled());
                refresh();
                return;
            case ID_V21_MY_BUG_REPORTS:
                SaragramPanelClient.showMyBugReportsDialog(getParentActivity(), this);
                return;
            case ID_QUICK_CACHE:
                confirmAndCleanCache();
                return;
            case ID_SELECTIVE_CACHE:
                SaragramCacheCleaner.showSelectiveCleanerDialog(getParentActivity(), this, this::refreshCacheSize);
                return;
            case ID_EXPORT_BACKUP:
                try {
                    Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("application/json");
                    i.putExtra(Intent.EXTRA_TITLE, "saragram_settings_backup.json");
                    startActivityForResult(i, REQ_EXPORT_BACKUP);
                } catch (Exception ignore) {
                }
                return;
            case ID_IMPORT_BACKUP:
                try {
                    Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("*/*");
                    startActivityForResult(i, REQ_IMPORT_BACKUP);
                } catch (Exception ignore) {
                }
                return;
            case ID_CHANNEL:
                getMessagesController().openByUserName("avanet_team", this, 1);
                return;
            case ID_GITHUB:
                if (getParentActivity() != null) Browser.openUrl(getParentActivity(), SaragramUpdater.REPO_URL);
                return;
            case ID_SECRET_ADMIN:
                SaragramPanelClient.openInAppAdminPanel(getParentActivity(), currentAccount);
                return;
            default:
                return;
        }
    }

    private void confirmAndCleanCache() {
        if (getParentActivity() == null || cleaningCache) return;
        String sizeStr = cachedSizeBytes > 0 ? AndroidUtilities.formatFileSize(cachedSizeBytes) : "...";
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("quick_cache_clean"));
        b.setMessage(SaragramStrings.format("cache_clean_confirm_fmt", sizeStr));
        b.setPositiveButton(SaragramStrings.get("clear"), (d, w) -> {
            cleaningCache = true;
            refresh();
            SaragramCacheCleaner.clearCacheAsync(getParentActivity(), freed -> {
                cleaningCache = false;
                refreshCacheSize();
                String msg = freed > 0
                        ? SaragramStrings.format("cache_clean_done_fmt", AndroidUtilities.formatFileSize(freed))
                        : SaragramStrings.get("cache_already_clean");
                SaragramUi.showBulletinSafe(this, R.raw.contact_check, msg);
            });
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        showDialog(b.create());
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null || getParentActivity() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQ_EXPORT_BACKUP) {
            if (SaragramBackupManager.exportToUri(getParentActivity(), uri)) {
                SaragramUi.showBulletinSafe(this, R.raw.contact_check, SaragramStrings.get("backup_export_ok"));
            }
        } else if (requestCode == REQ_IMPORT_BACKUP) {
            if (SaragramBackupManager.importFromUri(getParentActivity(), uri)) {
                SaragramUi.showBulletinSafe(this, R.raw.contact_check, SaragramStrings.get("backup_import_ok"));
            }
        }
    }
}
