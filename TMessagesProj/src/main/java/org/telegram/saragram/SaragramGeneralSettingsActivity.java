package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

public class SaragramGeneralSettingsActivity extends UniversalFragment {

    private static final int REQ_PICK_FONT = 7491;
    private static final int REQ_PICK_DOWNLOAD_DIR = 7495;
    private static final int REQ_PICK_LIST_WALLPAPER = 7496;

    private static final int ID_APP_FONT = 1;
    private static final int ID_IMPORT_FONT = 2;
    private static final int ID_CLOUD_FONTS = 211;
    private static final int ID_FONT_WEIGHT = 4;
    private static final int ID_EXTENDED_FONT_SIZE = 5;
    private static final int ID_CUSTOM_DOWNLOAD_DIR = 3;

    private static final int ID_AMOLED_PITCH_BLACK = 70;
    private static final int ID_CUSTOM_HEADER_TITLE = 71;
    private static final int ID_BUBBLE_RADIUS = 72;
    private static final int ID_COMPACT_DIALOG_LIST = 73;
    private static final int ID_SMART_QUICK_TABS = 74;
    private static final int ID_V2_BOTTOM_TABS = 75;
    private static final int ID_V2_UNREAD_BADGE = 76;
    private static final int ID_V2_ORIENT_LOCK = 77;
    private static final int ID_V2_LINE_SPACING = 78;
    private static final int ID_V2_AVATAR_SIZE = 79;
    private static final int ID_V2_RECENT_BAR = 80;
    private static final int ID_V2_LIST_WALLPAPER = 81;
    private static final int ID_V2_HIDE_BOTTOM_NAV = 82;

    private static final int ID_JALALI_MODE = 10;
    private static final int ID_SHOW_TIME_SECONDS = 11;
    private static final int ID_SHOW_WEEKDAY_DATES = 12;
    private static final int ID_LAST_SEEN_MODE = 13;

    private static final int ID_SHOW_NAME_HEADER = 20;
    private static final int ID_SHOW_UNREAD_HEADER = 201;
    private static final int ID_SHOW_PROXY_PING_HEADER = 202;
    private static final int ID_SHOW_ACCOUNT_SWITCHER = 203;
    private static final int ID_ALWAYS_SHOW_PROXY_ICON = 21;
    private static final int ID_HIDE_STORIES = 22;
    private static final int ID_HIDE_FAB = 23;
    private static final int ID_DISABLE_SWIPE_ARCHIVE = 24;
    private static final int ID_DISABLE_FOLDER_SWIPE = 25;
    private static final int ID_HIDE_ALL_CHATS_TAB = 26;
    private static final int ID_SHOW_DIRECT_PHONE = 27;
    private static final int ID_SHOW_MARK_ALL_READ = 28;

    private static final int ID_HIDE_PHONE_SETTINGS = 30;
    private static final int ID_HIDE_PHONE_PROFILE = 31;
    private static final int ID_SHOW_ID_PROFILE = 32;
    private static final int ID_SHOW_DC_PROFILE = 33;
    private static final int ID_SHOW_ACCOUNT_AGE = 34;
    private static final int ID_ENABLE_PROFILE_NOTES = 35;
    private static final int ID_HIDE_CHAT_AVATARS = 36;
    private static final int ID_STICKER_SIZE = 37;
    private static final int ID_DISABLE_BIG_EMOJIS = 38;
    private static final int ID_DISABLE_STICKER_AUTOPLAY = 39;
    private static final int ID_DISABLE_HEAVY_BLUR = 40;
    private static final int ID_DISABLE_HAPTIC = 41;
    private static final int ID_UNLIMITED_PHOTO_ZOOM = 42;
    private static final int ID_EXACT_FILE_SIZE = 43;
    private static final int ID_CONFIRM_EXIT_APP = 44;

    private static final int ID_OPEN_LINKS_EXTERNAL = 50;
    private static final int ID_CLEAN_TRACKING_LINKS = 51;
    private static final int ID_CONFIRM_EXTERNAL_LINKS = 52;
    private static final int ID_EXACT_COUNTS = 53;
    private static final int ID_SHOW_QR_GENERATOR = 54;

    private static final int ID_HIDE_MENU_WALLET = 60;
    private static final int ID_HIDE_MENU_PREMIUM = 61;
    private static final int ID_HIDE_MENU_CALLS = 62;
    private static final int ID_HIDE_MENU_CONTACTS = 63;
    private static final int ID_HIDE_MENU_SAVED = 64;
    private static final int ID_V21_LIVE_FONT_PREVIEW = 645;
    private static final int ID_V21_AUTO_DAY_NIGHT_AMOLED = 648;
    private static final int ID_V21_THEME_STUDIO = 651;
    private static final int ID_V211_DIALOG_FONT_DELTA = 848;
    private static final int ID_V211_COMPOSER_BUTTONS = 849;
    private static final int ID_V211_ULTRA_LITE = 850;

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
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    protected CharSequence getTitle() {
        return SaragramStrings.get("cat_general");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(SaragramStrings.get("sec_fonts")));
        items.add(UItem.asButton(ID_APP_FONT, SaragramStrings.get("app_font"), SaragramFontManager.getCurrentFontLabel()));
        items.add(UItem.asButton(ID_CLOUD_FONTS, SaragramStrings.get("cloud_fonts_title")));
        items.add(UItem.asButton(ID_IMPORT_FONT, SaragramStrings.get("import_custom_font")));
        items.add(UItem.asButton(ID_FONT_WEIGHT, SaragramStrings.get("font_weight_title"), getFontWeightLabel()));
        items.add(UItem.asButton(ID_EXTENDED_FONT_SIZE, SaragramStrings.get("extended_font_size"), org.telegram.messenger.SharedConfig.fontSize + " sp"));
        items.add(UItem.asButton(ID_V2_LINE_SPACING, SaragramStrings.get("v2_line_spacing"), SaragramConfig.getPersianLineSpacingDp() + " dp"));
        items.add(UItem.asCheck(ID_V21_LIVE_FONT_PREVIEW, SaragramStrings.get("v21_live_font_preview"))
                .setChecked(SaragramConfig.isLiveFontPreviewEnabled()));
        items.add(UItem.asShadow(SaragramStrings.get("sec_fonts_info")));

        items.add(UItem.asHeader(SaragramStrings.get("sec_calendar")));
        items.add(UItem.asButton(ID_JALALI_MODE, SaragramStrings.get("jalali_mode"), getJalaliModeLabel()));
        items.add(UItem.asCheck(ID_SHOW_TIME_SECONDS, SaragramStrings.get("show_time_seconds"))
                .setChecked(SaragramConfig.isShowTimeSeconds()));
        items.add(UItem.asCheck(ID_SHOW_WEEKDAY_DATES, SaragramStrings.get("show_weekday_dates"))
                .setChecked(SaragramConfig.isShowWeekdayInDates()));
        items.add(UItem.asButton(ID_LAST_SEEN_MODE, SaragramStrings.get("last_seen_format_title"), getLastSeenModeLabel()));
        items.add(UItem.asShadow(SaragramStrings.get("sec_calendar_info")));

        items.add(UItem.asHeader(SaragramStrings.get("sec_header_chatlist")));
        items.add(UItem.asButton(ID_V21_THEME_STUDIO, SaragramStrings.get("v21_theme_studio"), SaragramThemeStudio.getCurrentThemeLabel()));
        items.add(UItem.asCheck(ID_AMOLED_PITCH_BLACK, SaragramStrings.get("amoled_pitch_black"))
                .setChecked(SaragramConfig.isAmoledPitchBlack()));
        items.add(UItem.asCheck(ID_V21_AUTO_DAY_NIGHT_AMOLED, SaragramStrings.get("v21_auto_day_night_amoled"))
                .setChecked(SaragramConfig.isAutoDayNightAmoledEnabled()));
        items.add(UItem.asButton(ID_BUBBLE_RADIUS, SaragramStrings.get("bubble_radius_title"), org.telegram.messenger.SharedConfig.bubbleRadius + " dp"));
        items.add(UItem.asCheck(ID_COMPACT_DIALOG_LIST, SaragramStrings.get("compact_dialog_list"))
                .setChecked(SaragramConfig.isCompactDialogList()));
        items.add(UItem.asCheck(ID_SMART_QUICK_TABS, SaragramStrings.get("smart_quick_tabs"))
                .setChecked(SaragramConfig.isSmartQuickTabsEnabled()));
        items.add(UItem.asCheck(ID_V2_BOTTOM_TABS, SaragramStrings.get("v2_bottom_folder_tabs"))
                .setChecked(SaragramConfig.isBottomFolderTabsEnabled()));
        items.add(UItem.asCheck(ID_V2_UNREAD_BADGE, SaragramStrings.get("v2_unread_msg_badge"))
                .setChecked(SaragramConfig.isUnreadMessageCountBadge()));
        items.add(UItem.asCheck(ID_V2_RECENT_BAR, SaragramStrings.get("v2_recent_chats_bar"))
                .setChecked(SaragramConfig.isRecentChatsBarEnabled()));
        items.add(UItem.asButton(ID_V2_AVATAR_SIZE, SaragramStrings.get("v2_avatar_size"), SaragramConfig.getAvatarSizePercent() + "%"));
        items.add(UItem.asButton(ID_V2_ORIENT_LOCK, SaragramStrings.get("v2_orientation_lock"), getOrientationLockLabel()));
        items.add(UItem.asButton(ID_V2_LIST_WALLPAPER, SaragramStrings.get("v2_main_list_wallpaper"),
                SaragramConfig.getMainListWallpaperPath().isEmpty() ? SaragramStrings.get("custom_download_dir_default") : "✓"));
        items.add(UItem.asCheck(ID_V2_HIDE_BOTTOM_NAV, SaragramStrings.get("v2_hide_bottom_nav"))
                .setChecked(SaragramConfig.isHideBottomNavLabels()));
        items.add(UItem.asCheck(ID_SHOW_UNREAD_HEADER, SaragramStrings.get("show_unread_header"))
                .setChecked(SaragramConfig.isShowUnreadInHeader()));
        items.add(UItem.asCheck(ID_SHOW_PROXY_PING_HEADER, SaragramStrings.get("show_proxy_ping_header"))
                .setChecked(SaragramConfig.isShowProxyPingInHeader()));
        items.add(UItem.asCheck(ID_SHOW_ACCOUNT_SWITCHER, SaragramStrings.get("show_account_switcher"))
                .setChecked(SaragramConfig.isShowAccountSwitcherBtn()));
        items.add(UItem.asCheck(ID_ALWAYS_SHOW_PROXY_ICON, SaragramStrings.get("always_show_proxy_icon"))
                .setChecked(SaragramConfig.isAlwaysShowProxyIcon()));
        items.add(UItem.asCheck(ID_HIDE_STORIES, SaragramStrings.get("hide_stories"))
                .setChecked(SaragramConfig.isHideStories()));
        items.add(UItem.asCheck(ID_HIDE_FAB, SaragramStrings.get("hide_fab"))
                .setChecked(SaragramConfig.isHideFab()));
        items.add(UItem.asCheck(ID_DISABLE_SWIPE_ARCHIVE, SaragramStrings.get("disable_swipe_archive"))
                .setChecked(SaragramConfig.isDisableSwipeArchive()));
        items.add(UItem.asCheck(ID_DISABLE_FOLDER_SWIPE, SaragramStrings.get("disable_folder_swipe"))
                .setChecked(SaragramConfig.isDisableFolderSwipe()));
        items.add(UItem.asCheck(ID_HIDE_ALL_CHATS_TAB, SaragramStrings.get("hide_all_chats_tab"))
                .setChecked(SaragramConfig.isHideAllChatsTab()));
        items.add(UItem.asCheck(ID_SHOW_MARK_ALL_READ, SaragramStrings.get("show_mark_all_read"))
                .setChecked(SaragramConfig.isShowMarkAllRead()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_general_ui")));
        items.add(UItem.asCheck(ID_HIDE_PHONE_SETTINGS, SaragramStrings.get("hide_phone_settings"))
                .setChecked(SaragramConfig.isHidePhoneInSettings()));
        items.add(UItem.asCheck(ID_HIDE_PHONE_PROFILE, SaragramStrings.get("hide_phone_profile"))
                .setChecked(SaragramConfig.isHidePhoneInProfile()));
        items.add(UItem.asCheck(ID_SHOW_ID_PROFILE, SaragramStrings.get("show_id_profile"))
                .setChecked(SaragramConfig.isShowIdInProfile()));
        items.add(UItem.asCheck(ID_SHOW_DC_PROFILE, SaragramStrings.get("show_dc_profile"))
                .setChecked(SaragramConfig.isShowDcInProfile()));
        items.add(UItem.asCheck(ID_SHOW_ACCOUNT_AGE, SaragramStrings.get("show_account_age"))
                .setChecked(SaragramConfig.isShowAccountAgeInProfile()));
        items.add(UItem.asCheck(ID_ENABLE_PROFILE_NOTES, SaragramStrings.get("enable_profile_notes"))
                .setChecked(SaragramConfig.isEnableProfileNotes()));
        items.add(UItem.asCheck(ID_HIDE_CHAT_AVATARS, SaragramStrings.get("hide_chat_avatars"))
                .setChecked(SaragramConfig.isHideChatAvatars()));
        items.add(UItem.asButton(ID_STICKER_SIZE, SaragramStrings.get("sticker_size"), getStickerSizeLabel()));
        items.add(UItem.asCheck(ID_DISABLE_BIG_EMOJIS, SaragramStrings.get("disable_big_emojis"))
                .setChecked(SaragramConfig.isDisableBigEmojis()));
        items.add(UItem.asCheck(ID_DISABLE_STICKER_AUTOPLAY, SaragramStrings.get("disable_sticker_emoji_autoplay"))
                .setChecked(SaragramConfig.isDisableStickerEmojiAutoplay()));
        items.add(UItem.asCheck(ID_DISABLE_HEAVY_BLUR, SaragramStrings.get("disable_heavy_blur"))
                .setChecked(SaragramConfig.isDisableHeavyBlur()));
        items.add(UItem.asCheck(ID_DISABLE_HAPTIC, SaragramStrings.get("disable_haptic_feedback"))
                .setChecked(SaragramConfig.isDisableHapticFeedback()));
        items.add(UItem.asCheck(ID_EXACT_FILE_SIZE, SaragramStrings.get("exact_file_size"))
                .setChecked(SaragramConfig.isExactFileSize()));
        items.add(UItem.asCheck(ID_CONFIRM_EXIT_APP, SaragramStrings.get("confirm_exit_app"))
                .setChecked(SaragramConfig.isConfirmExitApp()));
        items.add(UItem.asShadow(SaragramStrings.get("sec_general_ui_info")));

        items.add(UItem.asHeader(SaragramStrings.get("sec_menu_customizer")));
        items.add(UItem.asCheck(ID_HIDE_MENU_WALLET, SaragramStrings.get("hide_menu_wallet"))
                .setChecked(SaragramConfig.isHideMenuWallet()));
        items.add(UItem.asCheck(ID_HIDE_MENU_PREMIUM, SaragramStrings.get("hide_menu_premium"))
                .setChecked(SaragramConfig.isHideMenuPremium()));
        items.add(UItem.asCheck(ID_HIDE_MENU_CALLS, SaragramStrings.get("hide_menu_calls"))
                .setChecked(SaragramConfig.isHideMenuCalls()));
        items.add(UItem.asCheck(ID_HIDE_MENU_CONTACTS, SaragramStrings.get("hide_menu_contacts"))
                .setChecked(SaragramConfig.isHideMenuContacts()));
        items.add(UItem.asCheck(ID_HIDE_MENU_SAVED, SaragramStrings.get("hide_menu_saved"))
                .setChecked(SaragramConfig.isHideMenuSaved()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_links")));
        items.add(UItem.asCheck(ID_OPEN_LINKS_EXTERNAL, SaragramStrings.get("open_links_external"))
                .setChecked(SaragramConfig.isOpenLinksExternal()));
        items.add(UItem.asCheck(ID_CLEAN_TRACKING_LINKS, SaragramStrings.get("clean_tracking_links"))
                .setChecked(SaragramConfig.isCleanTrackingLinks()));
        items.add(UItem.asCheck(ID_CONFIRM_EXTERNAL_LINKS, SaragramStrings.get("confirm_external_links"))
                .setChecked(SaragramConfig.isConfirmExternalLinks()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_v211_ultra")));
        int fDelta = SaragramConfig.getDialogListFontDeltaDp();
        items.add(UItem.asButton(ID_V211_DIALOG_FONT_DELTA, SaragramStrings.get("v211_dialog_font_delta"),
                fDelta == 0 ? SaragramStrings.get("font_default") : ((fDelta > 0 ? "+" : "") + fDelta)));
        items.add(UItem.asButton(ID_V211_COMPOSER_BUTTONS, SaragramStrings.get("v211_composer_buttons"),
                SaragramConfig.isCustomComposerButtonsEnabled() ? "✓" : SaragramStrings.get("proxy_mode_off")));
        items.add(UItem.asCheck(ID_V211_ULTRA_LITE, SaragramStrings.get("v211_ultra_lite"))
                .setChecked(SaragramConfig.isUltraLiteDataSaverEnabled()));
        items.add(UItem.asShadow(SaragramStrings.get("sec_links_info")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_APP_FONT:
                showFontPickerDialog();
                return;
            case ID_CLOUD_FONTS:
                SaragramPanelClient.showCloudFontsDialog(getParentActivity(), this, () -> {
                    if (listView != null && listView.adapter != null) listView.adapter.update(true);
                });
                return;
            case ID_IMPORT_FONT:
                launchFontFilePicker();
                return;
            case ID_V2_LINE_SPACING:
                showLineSpacingDialog();
                return;
            case ID_V2_AVATAR_SIZE:
                showAvatarSizeDialog();
                return;
            case ID_V2_ORIENT_LOCK:
                showOrientationLockDialog();
                return;
            case ID_V2_BOTTOM_TABS:
                SaragramConfig.setBottomFolderTabsEnabled(!SaragramConfig.isBottomFolderTabsEnabled());
                getNotificationCenter().postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ID_V2_UNREAD_BADGE:
                SaragramConfig.setUnreadMessageCountBadge(!SaragramConfig.isUnreadMessageCountBadge());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_V2_RECENT_BAR:
                SaragramConfig.setRecentChatsBarEnabled(!SaragramConfig.isRecentChatsBarEnabled());
                break;
            case ID_V2_HIDE_BOTTOM_NAV:
                SaragramConfig.setHideBottomNavLabels(!SaragramConfig.isHideBottomNavLabels());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_V2_LIST_WALLPAPER:
                showMainListWallpaperOptions();
                return;
            case ID_FONT_WEIGHT:
                showFontWeightDialog();
                return;
            case ID_EXTENDED_FONT_SIZE:
                showExtendedFontSizeDialog();
                return;
            case ID_AMOLED_PITCH_BLACK:
                SaragramConfig.setAmoledPitchBlack(!SaragramConfig.isAmoledPitchBlack());
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, false);
                break;
            case ID_BUBBLE_RADIUS:
                showBubbleRadiusDialog();
                return;
            case ID_COMPACT_DIALOG_LIST:
                SaragramConfig.setCompactDialogList(!SaragramConfig.isCompactDialogList());
                getNotificationCenter().postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ID_SMART_QUICK_TABS:
                SaragramConfig.setSmartQuickTabsEnabled(!SaragramConfig.isSmartQuickTabsEnabled());
                getNotificationCenter().postNotificationName(NotificationCenter.mainUserInfoChanged);
                break;
            case ID_CUSTOM_DOWNLOAD_DIR:
                showDownloadDirOptions();
                return;
            case ID_JALALI_MODE:
                showJalaliModeDialog();
                return;
            case ID_SHOW_TIME_SECONDS:
                SaragramConfig.setShowTimeSeconds(!SaragramConfig.isShowTimeSeconds());
                LocaleController.getInstance().recreateFormatters();
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_SHOW_WEEKDAY_DATES:
                SaragramConfig.setShowWeekdayInDates(!SaragramConfig.isShowWeekdayInDates());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_LAST_SEEN_MODE:
                showLastSeenModeDialog();
                return;
            case ID_SHOW_UNREAD_HEADER:
                SaragramConfig.setShowUnreadInHeader(!SaragramConfig.isShowUnreadInHeader());
                getNotificationCenter().postNotificationName(NotificationCenter.mainUserInfoChanged);
                break;
            case ID_SHOW_PROXY_PING_HEADER:
                SaragramConfig.setShowProxyPingInHeader(!SaragramConfig.isShowProxyPingInHeader());
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
                break;
            case ID_SHOW_ACCOUNT_SWITCHER:
                SaragramConfig.setShowAccountSwitcherBtn(!SaragramConfig.isShowAccountSwitcherBtn());
                getNotificationCenter().postNotificationName(NotificationCenter.mainUserInfoChanged);
                break;
            case ID_ALWAYS_SHOW_PROXY_ICON:
                SaragramConfig.setAlwaysShowProxyIcon(!SaragramConfig.isAlwaysShowProxyIcon());
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
                break;
            case ID_HIDE_STORIES:
                SaragramConfig.setHideStories(!SaragramConfig.isHideStories());
                getNotificationCenter().postNotificationName(NotificationCenter.storiesUpdated);
                break;
            case ID_HIDE_FAB:
                SaragramConfig.setHideFab(!SaragramConfig.isHideFab());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_DISABLE_SWIPE_ARCHIVE:
                SaragramConfig.setDisableSwipeArchive(!SaragramConfig.isDisableSwipeArchive());
                break;
            case ID_DISABLE_FOLDER_SWIPE:
                SaragramConfig.setDisableFolderSwipe(!SaragramConfig.isDisableFolderSwipe());
                break;
            case ID_HIDE_ALL_CHATS_TAB:
                SaragramConfig.setHideAllChatsTab(!SaragramConfig.isHideAllChatsTab());
                getNotificationCenter().postNotificationName(NotificationCenter.dialogFiltersUpdated);
                break;
            case ID_SHOW_DIRECT_PHONE:
                SaragramConfig.setShowDirectChatByPhone(!SaragramConfig.isShowDirectChatByPhone());
                break;
            case ID_SHOW_MARK_ALL_READ:
                SaragramConfig.setShowMarkAllRead(!SaragramConfig.isShowMarkAllRead());
                break;
            case ID_HIDE_PHONE_SETTINGS:
                SaragramConfig.setHidePhoneInSettings(!SaragramConfig.isHidePhoneInSettings());
                getNotificationCenter().postNotificationName(NotificationCenter.mainUserInfoChanged);
                break;
            case ID_HIDE_PHONE_PROFILE:
                SaragramConfig.setHidePhoneInProfile(!SaragramConfig.isHidePhoneInProfile());
                break;
            case ID_SHOW_ID_PROFILE:
                SaragramConfig.setShowIdInProfile(!SaragramConfig.isShowIdInProfile());
                break;
            case ID_SHOW_DC_PROFILE:
                SaragramConfig.setShowDcInProfile(!SaragramConfig.isShowDcInProfile());
                break;
            case ID_SHOW_ACCOUNT_AGE:
                SaragramConfig.setShowAccountAgeInProfile(!SaragramConfig.isShowAccountAgeInProfile());
                break;
            case ID_ENABLE_PROFILE_NOTES:
                SaragramConfig.setEnableProfileNotes(!SaragramConfig.isEnableProfileNotes());
                break;
            case ID_HIDE_CHAT_AVATARS:
                SaragramConfig.setHideChatAvatars(!SaragramConfig.isHideChatAvatars());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_STICKER_SIZE:
                showStickerSizeDialog();
                return;
            case ID_DISABLE_BIG_EMOJIS:
                SaragramConfig.setDisableBigEmojis(!SaragramConfig.isDisableBigEmojis());
                break;
            case ID_DISABLE_STICKER_AUTOPLAY:
                SaragramConfig.setDisableStickerEmojiAutoplay(!SaragramConfig.isDisableStickerEmojiAutoplay());
                break;
            case ID_DISABLE_HEAVY_BLUR:
                SaragramConfig.setDisableHeavyBlur(!SaragramConfig.isDisableHeavyBlur());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_DISABLE_HAPTIC:
                SaragramConfig.setDisableHapticFeedback(!SaragramConfig.isDisableHapticFeedback());
                break;
            case ID_UNLIMITED_PHOTO_ZOOM:
                SaragramConfig.setUnlimitedPhotoZoom(!SaragramConfig.isUnlimitedPhotoZoom());
                break;
            case ID_EXACT_FILE_SIZE:
                SaragramConfig.setExactFileSize(!SaragramConfig.isExactFileSize());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_CONFIRM_EXIT_APP:
                SaragramConfig.setConfirmExitApp(!SaragramConfig.isConfirmExitApp());
                break;
            case ID_OPEN_LINKS_EXTERNAL:
                SaragramConfig.setOpenLinksExternal(!SaragramConfig.isOpenLinksExternal());
                break;
            case ID_CLEAN_TRACKING_LINKS:
                SaragramConfig.setCleanTrackingLinks(!SaragramConfig.isCleanTrackingLinks());
                break;
            case ID_CONFIRM_EXTERNAL_LINKS:
                SaragramConfig.setConfirmExternalLinks(!SaragramConfig.isConfirmExternalLinks());
                break;
            case ID_EXACT_COUNTS:
                SaragramConfig.setExactCounts(!SaragramConfig.isExactCounts());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_SHOW_QR_GENERATOR:
                SaragramConfig.setShowQrGenerator(!SaragramConfig.isShowQrGenerator());
                break;
            case ID_HIDE_MENU_WALLET:
                SaragramConfig.setHideMenuWallet(!SaragramConfig.isHideMenuWallet());
                break;
            case ID_HIDE_MENU_PREMIUM:
                SaragramConfig.setHideMenuPremium(!SaragramConfig.isHideMenuPremium());
                break;
            case ID_HIDE_MENU_CALLS:
                SaragramConfig.setHideMenuCalls(!SaragramConfig.isHideMenuCalls());
                break;
            case ID_HIDE_MENU_CONTACTS:
                SaragramConfig.setHideMenuContacts(!SaragramConfig.isHideMenuContacts());
                break;
            case ID_HIDE_MENU_SAVED:
                SaragramConfig.setHideMenuSaved(!SaragramConfig.isHideMenuSaved());
                break;
            case ID_V21_LIVE_FONT_PREVIEW:
                SaragramConfig.setLiveFontPreviewEnabled(!SaragramConfig.isLiveFontPreviewEnabled());
                break;
            case ID_V21_AUTO_DAY_NIGHT_AMOLED:
                SaragramConfig.setAutoDayNightAmoledEnabled(!SaragramConfig.isAutoDayNightAmoledEnabled());
                SaragramNetworkProTools.checkAutoDayNightAmoledSchedule();
                break;
            case ID_V21_THEME_STUDIO:
                presentFragment(new SaragramThemeSettingsActivity());
                return;
            case ID_V211_DIALOG_FONT_DELTA:
                SaragramPowerUltraTools.showDialogFontDeltaDialog(getParentActivity(), () -> {
                    getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                    if (listView != null && listView.adapter != null) listView.adapter.update(true);
                });
                return;
            case ID_V211_COMPOSER_BUTTONS:
                SaragramPowerUltraTools.showComposerButtonsDialog(getParentActivity(), () -> {
                    getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                    if (listView != null && listView.adapter != null) listView.adapter.update(true);
                });
                return;
            case ID_V211_ULTRA_LITE:
                SaragramPowerUltraTools.applyUltraLitePreset(!SaragramConfig.isUltraLiteDataSaverEnabled());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            default:
                return;
        }
        listView.adapter.update(true);
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private void showFontPickerDialog() {
        if (!SaragramUi.isActivityUsable(getParentActivity())) {
            return;
        }
        final boolean hasCustom = SaragramFontManager.hasCustomFont(getParentActivity());
        final int[] allModes = hasCustom
                ? new int[]{
                        SaragramConfig.FONT_DEFAULT, SaragramConfig.FONT_SYSTEM,
                        SaragramConfig.FONT_VAZIRMATN, SaragramConfig.FONT_SAHEL,
                        SaragramConfig.FONT_ESTEDAD, SaragramConfig.FONT_SHABNAM,
                        SaragramConfig.FONT_NASTALIQ, SaragramConfig.FONT_GULZAR,
                        SaragramConfig.FONT_LALEZAR, SaragramConfig.FONT_MARHEY,
                        SaragramConfig.FONT_AMIRI,
                        SaragramConfig.FONT_POPPINS, SaragramConfig.FONT_PLAYFAIR,
                        SaragramConfig.FONT_DANCING,
                        SaragramConfig.FONT_CUSTOM
                }
                : new int[]{
                        SaragramConfig.FONT_DEFAULT, SaragramConfig.FONT_SYSTEM,
                        SaragramConfig.FONT_VAZIRMATN, SaragramConfig.FONT_SAHEL,
                        SaragramConfig.FONT_ESTEDAD, SaragramConfig.FONT_SHABNAM,
                        SaragramConfig.FONT_NASTALIQ, SaragramConfig.FONT_GULZAR,
                        SaragramConfig.FONT_LALEZAR, SaragramConfig.FONT_MARHEY,
                        SaragramConfig.FONT_AMIRI,
                        SaragramConfig.FONT_POPPINS, SaragramConfig.FONT_PLAYFAIR,
                        SaragramConfig.FONT_DANCING
                };

        if (SaragramConfig.isLiveFontPreviewEnabled()) {
            showLiveFontPreviewPicker(allModes);
            return;
        }

        final ArrayList<CharSequence> labels = new ArrayList<>();
        for (int m : allModes) {
            labels.add(SaragramFontManager.getFontLabelForMode(m));
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("app_font"));
        builder.setItems(labels.toArray(new CharSequence[0]), (dialog, which) -> {
            if (which >= 0 && which < allModes.length) {
                SaragramConfig.setFontMode(allModes[which]);
                SaragramFontManager.refreshAllUi(getParentActivity());
                listView.adapter.update(true);
            }
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(getParentActivity(), this, builder);
    }

    /**
     * Feature #45: Live Font & Typography Previewer showing a sample chat bubble before applying the font.
     */
    private void showLiveFontPreviewPicker(final int[] allModes) {
        final android.app.Activity act = getParentActivity();
        if (!SaragramUi.isActivityUsable(act)) return;
        final boolean fa = SaragramStrings.isPersian();
        final int[] selected = new int[]{SaragramConfig.getFontMode()};

        android.widget.LinearLayout root = new android.widget.LinearLayout(act);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = org.telegram.messenger.AndroidUtilities.dp(16);
        root.setPadding(pad, org.telegram.messenger.AndroidUtilities.dp(8), pad, org.telegram.messenger.AndroidUtilities.dp(8));

        final android.widget.TextView bubble = new android.widget.TextView(act);
        bubble.setText(fa
                ? "سلام! این یک پیش‌نمایش زنده از فونت ساراگرام است.\nHello! Live Saragram font preview — ۱۲۳۴۵۶۷۸۹۰"
                : "Hello! This is a live Saragram font preview.\nسلام! پیش‌نمایش زنده فونت ساراگرام — 1234567890");
        bubble.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, org.telegram.messenger.SharedConfig.fontSize);
        bubble.setLineSpacing(org.telegram.messenger.AndroidUtilities.dp(SaragramConfig.getPersianLineSpacingDp()), 1.0f);
        bubble.setTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack));
        bubble.setPadding(org.telegram.messenger.AndroidUtilities.dp(14), org.telegram.messenger.AndroidUtilities.dp(12),
                org.telegram.messenger.AndroidUtilities.dp(14), org.telegram.messenger.AndroidUtilities.dp(12));
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setCornerRadius(org.telegram.messenger.AndroidUtilities.dp(14));
        bg.setColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_windowBackgroundGray));
        bubble.setBackground(bg);
        bubble.setTypeface(SaragramFontManager.loadPreviewTypeface(act, selected[0]));
        root.addView(bubble, new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT));

        android.widget.ScrollView sv = new android.widget.ScrollView(act);
        android.widget.LinearLayout listBox = new android.widget.LinearLayout(act);
        listBox.setOrientation(android.widget.LinearLayout.VERTICAL);
        sv.addView(listBox);

        for (final int m : allModes) {
            android.widget.TextView row = new android.widget.TextView(act);
            row.setText(SaragramFontManager.getFontLabelForMode(m));
            row.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 15.5f);
            row.setTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack));
            row.setTypeface(SaragramFontManager.loadPreviewTypeface(act, m));
            row.setPadding(org.telegram.messenger.AndroidUtilities.dp(10), org.telegram.messenger.AndroidUtilities.dp(10),
                    org.telegram.messenger.AndroidUtilities.dp(10), org.telegram.messenger.AndroidUtilities.dp(10));
            row.setOnClickListener(v -> {
                selected[0] = m;
                bubble.setTypeface(SaragramFontManager.loadPreviewTypeface(act, m));
            });
            listBox.addView(row);
        }
        android.widget.LinearLayout.LayoutParams svLp = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT, org.telegram.messenger.AndroidUtilities.dp(240));
        svLp.topMargin = org.telegram.messenger.AndroidUtilities.dp(10);
        root.addView(sv, svLp);

        AlertDialog.Builder b = new AlertDialog.Builder(act);
        b.setTitle(fa ? "انتخاب و پیش‌نمایش زنده فونت" : "Live Font Previewer");
        b.setView(root);
        b.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            SaragramConfig.setFontMode(selected[0]);
            SaragramFontManager.refreshAllUi(act);
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(act, this, b);
    }

    private void launchFontFilePicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                    "font/ttf",
                    "font/otf",
                    "application/x-font-ttf",
                    "application/x-font-otf",
                    "application/octet-stream"
            });
            startActivityForResult(intent, REQ_PICK_FONT);
        } catch (Exception e) {
            try {
                Intent fallback = new Intent(Intent.ACTION_GET_CONTENT);
                fallback.setType("*/*");
                startActivityForResult(fallback, REQ_PICK_FONT);
            } catch (Exception ignore) {
            }
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_FONT && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            Context context = getParentActivity();
            if (uri != null && context != null) {
                boolean ok = SaragramFontManager.importCustomFont(context, uri);
                if (ok) {
                    SaragramFontManager.refreshAllUi(getParentActivity());
                    if (listView != null && listView.adapter != null) {
                        listView.adapter.update(true);
                    }
                    BulletinFactory.of(this).createSimpleBulletin(
                            org.telegram.messenger.R.raw.contact_check,
                            SaragramStrings.get("font_imported_ok")
                    ).show();
                } else {
                    BulletinFactory.of(this).createErrorBulletin(
                            SaragramStrings.get("font_import_failed")
                    ).show();
                }
            }
        } else if (requestCode == REQ_PICK_DOWNLOAD_DIR && resultCode == Activity.RESULT_OK && data != null) {
            Uri treeUri = data.getData();
            Context context = getParentActivity();
            if (treeUri != null && context != null) {
                try {
                    int flags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    if (flags == 0) {
                        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
                    }
                    context.getContentResolver().takePersistableUriPermission(treeUri, flags);
                } catch (Throwable ignore) {
                }
                String label = treeUri.getLastPathSegment();
                if (label == null || label.isEmpty()) {
                    label = treeUri.toString();
                }
                SaragramConfig.setCustomDownloadDir(treeUri.toString(), label);
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
                BulletinFactory.of(this).createSimpleBulletin(
                        org.telegram.messenger.R.raw.contact_check,
                        SaragramStrings.get("custom_download_dir_saved")
                ).show();
            }
        } else if (requestCode == REQ_PICK_LIST_WALLPAPER && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            Context context = getParentActivity();
            if (uri != null && context != null) {
                try {
                    java.io.File outFile = new java.io.File(context.getFilesDir(), "saragram_list_wallpaper.jpg");
                    try (java.io.InputStream in = context.getContentResolver().openInputStream(uri);
                         java.io.FileOutputStream out = new java.io.FileOutputStream(outFile)) {
                        if (in != null) {
                            byte[] buf = new byte[8192];
                            int n;
                            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                        }
                    }
                    SaragramConfig.setMainListWallpaperPath(outFile.getAbsolutePath());
                    getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                    if (listView != null && listView.adapter != null) listView.adapter.update(true);
                    SaragramUi.showBulletinSafe(this, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("save"));
                } catch (Throwable ignore) {
                }
            }
        }
    }

    private String getLastSeenModeLabel() {
        int m = SaragramConfig.getLastSeenFormatMode();
        if (m == SaragramLastSeenHelper.MODE_RELATIVE) return SaragramStrings.get("last_seen_mode_relative");
        if (m == SaragramLastSeenHelper.MODE_BOTH) return SaragramStrings.get("last_seen_mode_both");
        return SaragramStrings.get("last_seen_mode_default");
    }

    private void showLastSeenModeDialog() {
        if (getParentActivity() == null) return;
        CharSequence[] opts = {
                SaragramStrings.get("last_seen_mode_default"),
                SaragramStrings.get("last_seen_mode_relative"),
                SaragramStrings.get("last_seen_mode_both")
        };
        new AlertDialog.Builder(getParentActivity())
                .setTitle(SaragramStrings.get("last_seen_format_title"))
                .setItems(opts, (d, w) -> {
                    SaragramConfig.setLastSeenFormatMode(w);
                    getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                    listView.adapter.update(true);
                }).show();
    }

    private String getOrientationLockLabel() {
        int m = SaragramConfig.getOrientationLockMode();
        if (m == 1) return SaragramStrings.get("v2_orient_portrait");
        if (m == 2) return SaragramStrings.get("v2_orient_landscape");
        return SaragramStrings.get("v2_orient_auto");
    }

    private void showOrientationLockDialog() {
        if (getParentActivity() == null) return;
        CharSequence[] opts = {
                SaragramStrings.get("v2_orient_auto"),
                SaragramStrings.get("v2_orient_portrait"),
                SaragramStrings.get("v2_orient_landscape")
        };
        new AlertDialog.Builder(getParentActivity())
                .setTitle(SaragramStrings.get("v2_orientation_lock"))
                .setItems(opts, (d, w) -> {
                    SaragramConfig.setOrientationLockMode(w);
                    if (getParentActivity() instanceof org.telegram.ui.LaunchActivity) {
                        ((org.telegram.ui.LaunchActivity) getParentActivity()).applySaragramOrientationLock();
                    }
                    listView.adapter.update(true);
                }).show();
    }

    private void showLineSpacingDialog() {
        if (getParentActivity() == null) return;
        int[] vals = {0, 2, 3, 4, 6, 8};
        CharSequence[] opts = {"0 dp (پیش‌فرض)", "+2 dp", "+3 dp", "+4 dp", "+6 dp", "+8 dp"};
        new AlertDialog.Builder(getParentActivity())
                .setTitle(SaragramStrings.get("v2_line_spacing"))
                .setItems(opts, (d, w) -> {
                    SaragramConfig.setPersianLineSpacingDp(vals[w]);
                    getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                    listView.adapter.update(true);
                }).show();
    }

    private void showAvatarSizeDialog() {
        if (getParentActivity() == null) return;
        int[] vals = {80, 90, 100, 110, 120};
        CharSequence[] opts = {"80%", "90%", "100% (پیش‌فرض)", "110%", "120%"};
        new AlertDialog.Builder(getParentActivity())
                .setTitle(SaragramStrings.get("v2_avatar_size"))
                .setItems(opts, (d, w) -> {
                    SaragramConfig.setAvatarSizePercent(vals[w]);
                    getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                    listView.adapter.update(true);
                }).show();
    }

    private void showMainListWallpaperOptions() {
        if (getParentActivity() == null) return;
        if (SaragramConfig.getMainListWallpaperPath().isEmpty()) {
            launchWallpaperPicker();
            return;
        }
        CharSequence[] opts = {SaragramStrings.get("custom_download_dir_pick_action"), SaragramStrings.get("clear")};
        new AlertDialog.Builder(getParentActivity())
                .setTitle(SaragramStrings.get("v2_main_list_wallpaper"))
                .setItems(opts, (d, w) -> {
                    if (w == 0) {
                        launchWallpaperPicker();
                    } else {
                        SaragramConfig.setMainListWallpaperPath("");
                        getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                        listView.adapter.update(true);
                    }
                }).show();
    }

    private void launchWallpaperPicker() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, REQ_PICK_LIST_WALLPAPER);
        } catch (Exception ignore) {
        }
    }

    private void showDownloadDirOptions() {
        if (getParentActivity() == null) {
            return;
        }
        String current = SaragramConfig.getCustomDownloadDirUri();
        if (current == null || current.isEmpty()) {
            launchDownloadDirPicker();
            return;
        }
        CharSequence[] choices = new CharSequence[]{
                SaragramStrings.get("custom_download_dir_pick_action"),
                SaragramStrings.get("custom_download_dir_reset_action")
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("custom_download_dir"));
        builder.setItems(choices, (d, which) -> {
            if (which == 0) {
                launchDownloadDirPicker();
            } else {
                SaragramConfig.setCustomDownloadDir("", "");
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
                BulletinFactory.of(this).createSimpleBulletin(
                        org.telegram.messenger.R.raw.contact_check,
                        SaragramStrings.get("custom_download_dir_reset")
                ).show();
            }
        });
        showDialog(builder.create());
    }

    private void launchDownloadDirPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(intent, REQ_PICK_DOWNLOAD_DIR);
        } catch (Exception ignore) {
        }
    }

    private String getStickerSizeLabel() {
        switch (SaragramConfig.getStickerSizeMode()) {
            case 1:
                return SaragramStrings.get("sticker_size_medium");
            case 2:
                return SaragramStrings.get("sticker_size_small");
            default:
                return SaragramStrings.get("sticker_size_normal");
        }
    }

    private void showStickerSizeDialog() {
        if (getParentActivity() == null) {
            return;
        }
        CharSequence[] choices = new CharSequence[]{
                SaragramStrings.get("sticker_size_normal"),
                SaragramStrings.get("sticker_size_medium"),
                SaragramStrings.get("sticker_size_small")
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("sticker_size"));
        builder.setItems(choices, (dialog, which) -> {
            SaragramConfig.setStickerSizeMode(which);
            getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private String getJalaliModeLabel() {
        switch (SaragramConfig.getJalaliMode()) {
            case SaragramConfig.JALALI_ALWAYS_ON:
                return SaragramStrings.get("jalali_always");
            case SaragramConfig.JALALI_OFF:
                return SaragramStrings.get("jalali_off");
            default:
                return SaragramStrings.get("jalali_auto");
        }
    }

    private void showJalaliModeDialog() {
        if (getParentActivity() == null) {
            return;
        }
        CharSequence[] choices = new CharSequence[]{
                SaragramStrings.get("jalali_auto"),
                SaragramStrings.get("jalali_always"),
                SaragramStrings.get("jalali_off")
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("jalali_mode"));
        builder.setItems(choices, (dialog, which) -> {
            SaragramConfig.setJalaliMode(which);
            LocaleController.getInstance().recreateFormatters();
            getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private String getFontWeightLabel() {
        switch (SaragramConfig.getFontWeightMode()) {
            case SaragramConfig.FONT_WEIGHT_MEDIUM:
                return SaragramStrings.get("font_weight_medium");
            case SaragramConfig.FONT_WEIGHT_BOLD:
                return SaragramStrings.get("font_weight_bold");
            default:
                return SaragramStrings.get("font_weight_normal");
        }
    }

    private void showFontWeightDialog() {
        if (getParentActivity() == null) return;
        CharSequence[] items = new CharSequence[]{
                SaragramStrings.get("font_weight_normal"),
                SaragramStrings.get("font_weight_medium"),
                SaragramStrings.get("font_weight_bold")
        };
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("font_weight_title"));
        b.setItems(items, (d, which) -> {
            SaragramConfig.setFontWeightMode(which);
            SaragramFontManager.refreshAllUi(getParentActivity());
            listView.adapter.update(true);
        });
        showDialog(b.create());
    }

    private void showExtendedFontSizeDialog() {
        if (getParentActivity() == null) return;
        final int[] sizes = new int[]{10, 12, 14, 16, 18, 20, 22, 24, 28, 32, 36};
        CharSequence[] labels = new CharSequence[sizes.length];
        for (int i = 0; i < sizes.length; i++) {
            labels[i] = sizes[i] + " sp";
        }
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("extended_font_size"));
        b.setItems(labels, (d, which) -> {
            int chosen = sizes[which];
            org.telegram.messenger.SharedConfig.fontSize = chosen;
            org.telegram.messenger.ApplicationLoader.applicationContext
                    .getSharedPreferences("mainconfig", Activity.MODE_PRIVATE)
                    .edit()
                    .putInt("fons_size", chosen)
                    .apply();
            getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
            listView.adapter.update(true);
        });
        showDialog(b.create());
    }

    private void showBubbleRadiusDialog() {
        if (getParentActivity() == null) return;
        final int[] radii = new int[]{0, 4, 8, 12, 17, 22, 26};
        CharSequence[] labels = new CharSequence[radii.length];
        for (int i = 0; i < radii.length; i++) {
            labels[i] = radii[i] + " dp";
        }
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("bubble_radius_title"));
        b.setItems(labels, (d, which) -> {
            int chosen = radii[which];
            org.telegram.messenger.SharedConfig.bubbleRadius = chosen;
            org.telegram.messenger.ApplicationLoader.applicationContext
                    .getSharedPreferences("mainconfig", Activity.MODE_PRIVATE)
                    .edit()
                    .putInt("bubbleRadius", chosen)
                    .apply();
            getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
            listView.adapter.update(true);
        });
        SaragramUi.showDialogSafe(getParentActivity(), this, b);
    }
}
