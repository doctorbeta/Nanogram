package org.telegram.saragram;

import android.text.TextUtils;

import org.telegram.ui.ActionBar.BaseFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Bilingual keyword search engine across all Saragram settings.
 */
public final class SaragramSettingsSearch {

    public interface BoolGetter {
        boolean get();
    }

    public interface BoolSetter {
        void set(boolean v);
    }

    public interface ActionRunner {
        void run(BaseFragment host);
    }

    public static final class Entry {
        public final int id;
        public final String titleKey;
        public final String categoryKey;
        public final String keywords;
        public final BoolGetter getter;
        public final BoolSetter setter;
        public final ActionRunner action;

        public Entry(int id, String titleKey, String categoryKey, String keywords, BoolGetter getter, BoolSetter setter, ActionRunner action) {
            this.id = id;
            this.titleKey = titleKey;
            this.categoryKey = categoryKey;
            this.keywords = keywords == null ? "" : keywords.toLowerCase(Locale.ROOT);
            this.getter = getter;
            this.setter = setter;
            this.action = action;
        }

        public boolean isToggle() {
            return getter != null && setter != null;
        }
    }

    private static List<Entry> entries;

    private SaragramSettingsSearch() {
    }

    private static List<Entry> getEntries() {
        if (entries != null) {
            return entries;
        }
        List<Entry> list = new ArrayList<>();
        int id = 5000;

        // Categories & pickers
        addNav(list, id++, "cat_proxy", "sec_categories", "پروکسی اتصال هوشمند فیلترشکن mtproto proxy smart auto", f -> f.presentFragment(new SaragramProxySettingsActivity()));
        addNav(list, id++, "app_font", "cat_general", "فونت قلم وزیر ساحل استعداد شبنم فونت دلخواه font ttf", f -> f.presentFragment(new SaragramGeneralSettingsActivity()));
        addNav(list, id++, "jalali_mode", "cat_general", "تقویم شمسی تاریخ جلالی فارسی calendar jalali persian date", f -> f.presentFragment(new SaragramGeneralSettingsActivity()));
        addNav(list, id++, "last_seen_format_title", "cat_general", "آخرین بازدید زمان نسبی دقیقه پیش ساعت بازدید last seen relative time", f -> f.presentFragment(new SaragramGeneralSettingsActivity()));
        addNav(list, id++, "custom_download_dir", "cat_general", "پوشه دانلود مسیر ذخیره فایل فولدر download folder directory", f -> f.presentFragment(new SaragramGeneralSettingsActivity()));
        addNav(list, id++, "voice_quality", "cat_chat", "کیفیت ویس صدا بیت ریت استودیو 96 128 192 256 opus bitrate voice quality", f -> f.presentFragment(new SaragramChatSettingsActivity()));
        addNav(list, id++, "voice_channel_mode", "cat_chat", "استریو مونو ضبط صدا دو کاناله stereo mono voice record", f -> f.presentFragment(new SaragramChatSettingsActivity()));
        addNav(list, id++, "voice_sample_rate", "cat_chat", "سمپل ریت 48000 هرتز sample rate khz voice", f -> f.presentFragment(new SaragramChatSettingsActivity()));
        addNav(list, id++, "voice_output_mode", "cat_chat", "بلندگو اسپیکر گوشی تماس خروجی صدا speaker earpiece voice", f -> f.presentFragment(new SaragramChatSettingsActivity()));
        addNav(list, id++, "sleep_timer_title", "cat_chat", "تایمر خواب پخش ویس پادکست موزیک sleep timer", f -> SaragramSleepTimer.showPickerDialog(f.getParentActivity(), f, null));
        addNav(list, id++, "voice_changer", "cat_chat", "تغییر صدا ربات بم نازک اکو رادیو voice changer", f -> SaragramVoiceChanger.showPickerDialog(f.getParentActivity(), f, null));
        addNav(list, id++, "bookmarks_title", "cat_chat", "بوک مارک نشانه گذاری پیام مهم bookmark saved", f -> f.presentFragment(new SaragramBookmarksActivity()));
        addNav(list, id++, "selective_cache_clean", "sec_backup", "کش حافظه پاکسازی حذف ویدیو عکس فایل cache clean storage", f -> SaragramCacheCleaner.showSelectiveCleanerDialog(f.getParentActivity(), f, null));
        addNav(list, id++, "double_tap_action", "cat_chat", "دو بار ضربه ریپلای ری اکشن double tap", f -> f.presentFragment(new SaragramChatSettingsActivity()));
        addNav(list, id++, "sticker_size", "cat_general", "اندازه استیکر سایز بزرگ کوچک sticker size", f -> f.presentFragment(new SaragramGeneralSettingsActivity()));

        // Privacy, Ghost, Anti-Delete, Sponsor, Ads
        addToggle(list, id++, "ghost_dont_read", "cat_privacy", "حالت روح نخواندن پیام تیک دوم ghost read receipt", SaragramConfig::isGhostDontRead, SaragramConfig::setGhostDontRead);
        addToggle(list, id++, "ghost_dont_type", "cat_privacy", "حالت روح تایپینگ نوشتن ضبط ghost typing", SaragramConfig::isGhostDontType, SaragramConfig::setGhostDontType);
        addToggle(list, id++, "ghost_stay_offline", "cat_privacy", "حالت روح آنلاین نشدن آفلاین ghost offline online", SaragramConfig::isGhostStayOffline, SaragramConfig::setGhostStayOffline);
        addToggle(list, id++, "ghost_read_on_send", "cat_privacy", "حالت روح خواندن هنگام ارسال پاسخ ghost read on send", SaragramConfig::isGhostReadOnSend, SaragramConfig::setGhostReadOnSend);
        addToggle(list, id++, "anti_delete_enabled", "cat_privacy", "آنتی دلیت ضد حذف پیام پاک شده anti delete deleted", SaragramConfig::isAntiDeleteEnabled, SaragramConfig::setAntiDeleteEnabled);
        addToggle(list, id++, "save_edit_history", "cat_privacy", "تاریخچه ویرایش ادیت پیام قبلی edit history", SaragramConfig::isSaveEditHistoryEnabled, SaragramConfig::setSaveEditHistoryEnabled);
        addToggle(list, id++, "local_chat_lock", "cat_privacy", "قفل چت رمز پین خصوصی chat lock pin", SaragramConfig::isLocalChatLockEnabled, SaragramConfig::setLocalChatLockEnabled);
        addToggle(list, id++, "strip_photo_exif", "cat_privacy", "حذف اطلاعات عکس متادیتا لوکیشن دوربین exif metadata gps", SaragramConfig::isStripPhotoExif, SaragramConfig::setStripPhotoExif);
        addToggle(list, id++, "disable_cloud_drafts", "cat_privacy", "پیش نویس ابری درفت cloud draft sync", SaragramConfig::isDisableCloudDrafts, SaragramConfig::setDisableCloudDrafts);
        addToggle(list, id++, "disable_search_history", "cat_privacy", "تاریخچه جستجو ذخیره جستجو recent search history", SaragramConfig::isDisableSaveSearchHistory, SaragramConfig::setDisableSaveSearchHistory);
        addToggle(list, id++, "hide_proxy_sponsor", "cat_privacy", "کانال اسپانسر پروکسی حامی مخفی proxy sponsor channel", SaragramConfig::isHideProxySponsor, SaragramConfig::setHideProxySponsor);
        addToggle(list, id++, "disable_ads", "cat_privacy", "تبلیغات اسپانسر حذف تبلیغ ads sponsored", SaragramConfig::isDisableAds, SaragramConfig::setDisableAds);

        // Accessibility
        addToggle(list, id++, "hide_chat_appearance", "cat_accessibility", "مخفی کردن ظاهر گفتگو پیام پرده صفحه نابینا حریم خصوصی screen curtain hide chat", SaragramConfig::isHideChatAppearance, SaragramConfig::setHideChatAppearance);
        addToggle(list, id++, "exact_counts", "cat_accessibility", "تعداد دقیق اعضا بازدید عدد گرد exact count members views", SaragramConfig::isExactCounts, SaragramConfig::setExactCounts);
        addToggle(list, id++, "show_progress_percent", "cat_chat", "درصد دانلود آپلود پیشرفت فایل ویس progress percent upload download", SaragramConfig::isShowProgressPercent, SaragramConfig::setShowProgressPercent);
        addToggle(list, id++, "fix_wrong_today", "cat_accessibility", "اصلاح تاریخ امروز صفحه خوان تاک بک talkback date today", SaragramConfig::isFixWrongTodayEnabled, SaragramConfig::setFixWrongTodayEnabled);
        addToggle(list, id++, "quick_msg_actions", "cat_accessibility", "اکشن سریع پیام تاک بک quick actions talkback", SaragramConfig::isQuickMessageActionsEnabled, SaragramConfig::setQuickMessageActionsEnabled);
        addToggle(list, id++, "compact_chat_list", "cat_accessibility", "خوانش فشرده لیست چت صفحه خوان compact chat list", SaragramConfig::isCompactChatListReading, SaragramConfig::setCompactChatListReading);

        // Chat & Media
        addToggle(list, id++, "download_speed_boost", "cat_chat", "سرعت دانلود افزایش download speed boost", SaragramConfig::isDownloadSpeedBoostEnabled, SaragramConfig::setDownloadSpeedBoostEnabled);
        addToggle(list, id++, "upload_speed_boost", "cat_chat", "سرعت آپلود افزایش upload speed boost", SaragramConfig::isUploadSpeedBoostEnabled, SaragramConfig::setUploadSpeedBoostEnabled);
        addToggle(list, id++, "clean_mic_source", "cat_chat", "میکروفون تمیز کیفیت ویس mic clean audio", SaragramConfig::isCleanMicSource, SaragramConfig::setCleanMicSource);
        addToggle(list, id++, "voice_noise_suppression", "cat_chat", "نویزگیر rnnoise حذف نویز صدا noise suppression", SaragramConfig::isVoiceNoiseSuppression, SaragramConfig::setVoiceNoiseSuppression);
        addToggle(list, id++, "voice_volume_boost", "cat_chat", "تقویت صدا ویس بلندتر 200 درصد volume boost loud", SaragramConfig::isVoiceVolumeBoost, SaragramConfig::setVoiceVolumeBoost);
        addToggle(list, id++, "confirm_voice_video_msg", "cat_chat", "تایید قبل از ارسال ویس ویدیومسیج confirm voice video", SaragramConfig::isConfirmBeforeVoiceVideoMsg, SaragramConfig::setConfirmBeforeVoiceVideoMsg);
        addToggle(list, id++, "confirm_call", "cat_chat", "تایید قبل از تماس زنگ confirm call", SaragramConfig::isConfirmBeforeCall, SaragramConfig::setConfirmBeforeCall);
        addToggle(list, id++, "confirm_sticker_gif", "cat_chat", "تایید استیکر گیف confirm sticker gif", SaragramConfig::isConfirmBeforeStickerGif, SaragramConfig::setConfirmBeforeStickerGif);
        addToggle(list, id++, "auto_split_long_msgs", "cat_chat", "تقسیم خودکار پیام طولانی 4096 split long message", SaragramConfig::isAutoSplitLongMessages, SaragramConfig::setAutoSplitLongMessages);
        addToggle(list, id++, "show_outgoing_translate", "cat_chat", "ترجمه متن قبل ارسال مترجم کادر چت translate outgoing", SaragramConfig::isShowOutgoingTranslate, SaragramConfig::setShowOutgoingTranslate);
        addToggle(list, id++, "enable_inline_calc", "cat_chat", "ماشین حساب محاسبه گر کادر چت calculator math", SaragramConfig::isEnableInlineCalculator, SaragramConfig::setEnableInlineCalculator);
        addToggle(list, id++, "show_text_tools", "cat_chat", "اصلاح متن اعداد فارسی انگلیسی فاصله text tools digits", SaragramConfig::isShowTextTools, SaragramConfig::setShowTextTools);
        addToggle(list, id++, "show_bookmarks_feature", "cat_chat", "بوک مارک نشانه گذاری پیام bookmark", SaragramConfig::isShowBookmarksFeature, SaragramConfig::setShowBookmarksFeature);
        addToggle(list, id++, "enable_reading_pos_memory", "cat_chat", "حافظه موقعیت خواندن برگشت محل قبلی reading position scroll", SaragramConfig::isEnableReadingPositionMemory, SaragramConfig::setEnableReadingPositionMemory);
        addToggle(list, id++, "hide_send_as_btn", "cat_chat", "پنهان دکمه ارسال به عنوان فرستنده send as hide", SaragramConfig::isHideSendAsButton, SaragramConfig::setHideSendAsButton);
        addToggle(list, id++, "hide_ai_editor_btn", "cat_chat", "پنهان ویرایشگر هوش مصنوعی ai editor hide", SaragramConfig::isHideAiEditorButton, SaragramConfig::setHideAiEditorButton);
        addToggle(list, id++, "hide_rich_editor_btn", "cat_chat", "پنهان ویرایشگر پیشرفته متن rich article editor hide", SaragramConfig::isHideRichEditorButton, SaragramConfig::setHideRichEditorButton);
        addToggle(list, id++, "hide_pinned_msg", "cat_chat", "پنهان پیام سنجاق شده پین pinned message hide", SaragramConfig::isHidePinnedMessage, SaragramConfig::setHidePinnedMessage);
        addToggle(list, id++, "hide_visual_reactions", "cat_chat", "مخفی ری اکشن زیر پیام واکنش reactions hide", SaragramConfig::isHideVisualReactions, SaragramConfig::setHideVisualReactions);
        addToggle(list, id++, "show_google_translate", "cat_chat", "ترجمه گوگل رایگان پیام translate google", SaragramConfig::isShowGoogleTranslate, SaragramConfig::setShowGoogleTranslate);
        addToggle(list, id++, "show_mention_all", "cat_chat", "منشن همگانی تگ همه اعضا گروه mention all", SaragramConfig::isShowMentionAll, SaragramConfig::setShowMentionAll);
        addToggle(list, id++, "show_save_voice_downloads", "cat_chat", "ذخیره ویس ویدیومسیج دانلود save voice downloads", SaragramConfig::isShowSaveVoiceDownloads, SaragramConfig::setShowSaveVoiceDownloads);
        addToggle(list, id++, "show_jump_msg_id", "cat_chat", "پرش به شماره پیام آیدی jump message id", SaragramConfig::isShowJumpToMessageId, SaragramConfig::setShowJumpToMessageId);
        addToggle(list, id++, "hide_join_leave_msgs", "cat_chat", "مخفی پیام عضویت خروج گروه join leave", SaragramConfig::isHideJoinLeaveMessages, SaragramConfig::setHideJoinLeaveMessages);
        addToggle(list, id++, "hide_keyboard_on_scroll", "cat_chat", "بستن کیبورد اسکرول keyboard scroll", SaragramConfig::isHideKeyboardOnScroll, SaragramConfig::setHideKeyboardOnScroll);
        addToggle(list, id++, "disable_swipe_reply", "cat_chat", "کشیدن برای ریپلای غیرفعال swipe reply", SaragramConfig::isDisableSwipeToReply, SaragramConfig::setDisableSwipeToReply);
        addToggle(list, id++, "remember_video_speed", "cat_chat", "حفظ سرعت پخش ویدیو remember video speed", SaragramConfig::isRememberVideoSpeed, SaragramConfig::setRememberVideoSpeed);
        addToggle(list, id++, "video_swipe_gestures", "cat_chat", "ژست نور صدا ویدیو brightness volume gesture", SaragramConfig::isVideoSwipeGestures, SaragramConfig::setVideoSwipeGestures);
        addToggle(list, id++, "disable_video_gif_autoplay", "cat_chat", "پخش خودکار ویدیو گیف autoplay video gif", SaragramConfig::isDisableVideoGifAutoplay, SaragramConfig::setDisableVideoGifAutoplay);

        // General & Appearance & Header & Menu Customizer
        addToggle(list, id++, "show_account_switcher", "cat_general", "دکمه تعویض حساب اکانت switch account", SaragramConfig::isShowAccountSwitcherBtn, SaragramConfig::setShowAccountSwitcherBtn);
        addToggle(list, id++, "show_unread_header", "cat_general", "تعداد خوانده نشده عنوان هدر unread count header", SaragramConfig::isShowUnreadInHeader, SaragramConfig::setShowUnreadInHeader);
        addToggle(list, id++, "show_proxy_ping_header", "cat_general", "پینگ زنده پروکسی هدر proxy ping header ms", SaragramConfig::isShowProxyPingInHeader, SaragramConfig::setShowProxyPingInHeader);
        addToggle(list, id++, "show_qr_generator", "cat_general", "ساخت کیو آر کد پیام کاربر کانال qr code generator", SaragramConfig::isShowQrGenerator, SaragramConfig::setShowQrGenerator);
        addToggle(list, id++, "show_weekday_dates", "cat_general", "روز هفته تاریخ شنبه جمعه weekday date", SaragramConfig::isShowWeekdayInDates, SaragramConfig::setShowWeekdayInDates);
        addToggle(list, id++, "always_show_proxy_icon", "cat_general", "آیکون سپر پروکسی هدر proxy shield icon", SaragramConfig::isAlwaysShowProxyIcon, SaragramConfig::setAlwaysShowProxyIcon);
        addToggle(list, id++, "enable_profile_notes", "cat_general", "یادداشت پروفایل کاربر گروه note profile", SaragramConfig::isEnableProfileNotes, SaragramConfig::setEnableProfileNotes);
        addToggle(list, id++, "confirm_external_links", "cat_general", "تایید لینک بیرونی ضد فیشینگ confirm external link phishing", SaragramConfig::isConfirmExternalLinks, SaragramConfig::setConfirmExternalLinks);
        addToggle(list, id++, "unlimited_photo_zoom", "cat_general", "زوم نامحدود عکس ده برابر photo zoom 10x", SaragramConfig::isUnlimitedPhotoZoom, SaragramConfig::setUnlimitedPhotoZoom);
        addToggle(list, id++, "disable_haptic_feedback", "cat_general", "ویبره لرزش لمسی haptic vibration", SaragramConfig::isDisableHapticFeedback, SaragramConfig::setDisableHapticFeedback);
        addToggle(list, id++, "hide_menu_wallet", "cat_general", "مخفی کیف پول منو wallet menu hide", SaragramConfig::isHideMenuWallet, SaragramConfig::setHideMenuWallet);
        addToggle(list, id++, "hide_menu_premium", "cat_general", "مخفی پرمیوم منو premium menu hide", SaragramConfig::isHideMenuPremium, SaragramConfig::setHideMenuPremium);
        addToggle(list, id++, "hide_menu_calls", "cat_general", "مخفی تماس ها منو calls menu hide", SaragramConfig::isHideMenuCalls, SaragramConfig::setHideMenuCalls);
        addToggle(list, id++, "hide_menu_contacts", "cat_general", "مخفی مخاطبین منو contacts menu hide", SaragramConfig::isHideMenuContacts, SaragramConfig::setHideMenuContacts);
        addToggle(list, id++, "hide_menu_saved", "cat_general", "مخفی پیام های ذخیره منو saved messages hide", SaragramConfig::isHideMenuSaved, SaragramConfig::setHideMenuSaved);

        // Phase 8 Search Entries
        addToggle(list, id++, "chat_lock_biometric", "cat_privacy", "اثر انگشت بیومتریک قفل چت fingerprint biometric chat lock", SaragramConfig::isChatLockBiometricEnabled, SaragramConfig::setChatLockBiometricEnabled);
        addToggle(list, id++, "extended_msg_selection", "cat_chat", "انتخاب 1000 پیام محدودیت سلکت select 1000 limit batch", SaragramConfig::isExtendedMessageSelection, SaragramConfig::setExtendedMessageSelection);
        addToggle(list, id++, "local_gifs_enabled", "cat_chat", "گیف محلی نامحدود 200 gif local vault unlimited", SaragramConfig::isLocalGifsEnabled, SaragramConfig::setLocalGifsEnabled);
        addNav(list, id++, "local_gifs_title", "cat_chat", "گیف های محلی من گنجینه گیف my local gifs", f -> f.presentFragment(new SaragramLocalGifsActivity()));
        addToggle(list, id++, "screenshot_alert_enabled", "cat_privacy", "اسکرین شات هشدار تاریخچه چت مخفی screenshot alert secret log", SaragramConfig::isScreenshotAlertEnabled, SaragramConfig::setScreenshotAlertEnabled);
        addToggle(list, id++, "no_forwards_shortcut", "cat_privacy", "محافظت محتوا قفل اسکرین شات فوروارد noforwards disable sharing", SaragramConfig::isNoForwardsShortcutEnabled, SaragramConfig::setNoForwardsShortcutEnabled);

        addToggle(list, id++, "show_quick_replies", "cat_chat", "پاسخ آماده سریع قالب پیام quick replies template", SaragramConfig::isShowQuickReplies, SaragramConfig::setShowQuickReplies);
        addNav(list, id++, "quick_replies_manage", "cat_chat", "مدیریت پاسخ آماده شماره کارت quick reply edit", f -> SaragramQuickRepliesManager.showManageDialog(f.getParentActivity(), f));
        addNav(list, id++, "auto_sig_title", "cat_chat", "امضا خودکار پیام کانال auto signature", f -> f.presentFragment(new SaragramChatSettingsActivity()));
        addToggle(list, id++, "show_multi_send", "cat_chat", "ارسال همزمان چند چت گروهی multi send broadcast", SaragramConfig::isShowMultiSend, SaragramConfig::setShowMultiSend);
        addToggle(list, id++, "show_quick_format", "cat_chat", "قالب بندی سریع اسپویلر نقل قول کد بولد quick format spoiler quote code", SaragramConfig::isShowQuickFormat, SaragramConfig::setShowQuickFormat);
        addToggle(list, id++, "show_edit_time_jump_orig", "cat_chat", "ساعت ویرایش پرش پیام اصلی فوروارد edit time jump original", SaragramConfig::isShowEditTimeAndJumpOriginal, SaragramConfig::setShowEditTimeAndJumpOriginal);

        addToggle(list, id++, "show_transfer_speed", "cat_chat", "سرعت دانلود آپلود زنده کیلوبایت مگابایت transfer speed meter mb kb", SaragramConfig::isShowTransferSpeed, SaragramConfig::setShowTransferSpeed);
        addNav(list, id++, "equalizer_title", "cat_chat", "اکولایزر صوتی 5 باند صدا بیس پادکست equalizer audio eq bass", f -> SaragramEqualizer.showEqualizerDialog(f.getParentActivity(), f, null));
        addToggle(list, id++, "precision_speeds", "cat_chat", "سرعت پخش دقیق 0.5 3 برابر precision playback speed 3x", SaragramConfig::isPrecisionPlaybackSpeeds, SaragramConfig::setPrecisionPlaybackSpeeds);
        addToggle(list, id++, "headset_auto_pause", "cat_chat", "هندزفری بلوتوث مکث خودکار هدفون headset bluetooth auto pause", SaragramConfig::isHeadsetAutoPauseEnabled, SaragramConfig::setHeadsetAutoPauseEnabled);
        addToggle(list, id++, "export_voice_custom_name", "cat_chat", "ذخیره اشتراک ویس نام دلخواه export voice custom name", SaragramConfig::isExportVoiceCustomName, SaragramConfig::setExportVoiceCustomName);

        addToggle(list, id++, "hidden_chats_enabled", "cat_privacy", "چت مخفی پوشه مخفی hidden chats vault", SaragramConfig::isHiddenChatsEnabled, SaragramConfig::setHiddenChatsEnabled);
        addNav(list, id++, "hidden_chats_open", "cat_privacy", "باز کردن پوشه چت های مخفی open hidden vault", SaragramHiddenChatsManager::openVaultFromHost);
        addToggle(list, id++, "hide_locked_notif_preview", "cat_privacy", "مخفی نوتیفیکیشن اعلان چت قفل شده locked notification preview hide", SaragramConfig::isHideLockedNotificationPreview, SaragramConfig::setHideLockedNotificationPreview);
        addToggle(list, id++, "screen_security_flag", "cat_privacy", "قفل اسکرین شات برنامه های اخیر flag secure screenshot recents", SaragramConfig::isScreenSecurityEnabled, SaragramConfig::setScreenSecurityEnabled);
        addToggle(list, id++, "contact_change_tracker", "cat_privacy", "تغییرات نام پروفایل مخاطب تاریخچه contact change history tracker", SaragramConfig::isContactChangeTrackerEnabled, SaragramConfig::setContactChangeTrackerEnabled);

        addToggle(list, id++, "message_reminder_enabled", "cat_chat", "یادآور پیام آلارم زنگ زمان reminder alarm schedule", SaragramConfig::isMessageReminderEnabled, SaragramConfig::setMessageReminderEnabled);
        addNav(list, id++, "reminders_title", "cat_chat", "یادآورهای فعال active reminders", f -> f.presentFragment(new SaragramRemindersActivity()));
        addToggle(list, id++, "jalali_date_jump", "cat_chat", "پرش تاریخ شمسی جلالی جستجو jalali date jump", SaragramConfig::isJalaliDateJumpEnabled, SaragramConfig::setJalaliDateJumpEnabled);
        addToggle(list, id++, "entity_extractor", "cat_chat", "استخراج لینک شماره تلفن آیدی extract links phone mentions", SaragramConfig::isEntityExtractorEnabled, SaragramConfig::setEntityExtractorEnabled);
        addToggle(list, id++, "smart_quick_tabs", "cat_general", "تب فیلتر هوشمند خوانده نشده گروه کانال ربات smart quick tabs filter", SaragramConfig::isSmartQuickTabsEnabled, SaragramConfig::setSmartQuickTabsEnabled);
        addToggle(list, id++, "chat_analytics", "cat_chat", "آمار چت تحلیل پیام analytics stats", SaragramConfig::isChatAnalyticsEnabled, SaragramConfig::setChatAnalyticsEnabled);

        addToggle(list, id++, "amoled_pitch_black", "cat_general", "مشکی مطلق آمولد تم شب سیاه amoled pitch black dark theme", SaragramConfig::isAmoledPitchBlack, SaragramConfig::setAmoledPitchBlack);
        addNav(list, id++, "bubble_radius_title", "cat_general", "انحنای حباب پیام گوشه bubble corner radius", f -> f.presentFragment(new SaragramGeneralSettingsActivity()));
        addToggle(list, id++, "compact_dialog_list", "cat_general", "فشرده لیست چت ها جمع و جور compact dialog list", SaragramConfig::isCompactDialogList, SaragramConfig::setCompactDialogList);
        addNav(list, id++, "chat_quick_action_title", "cat_chat", "دکمه اکشن سریع بالای چت quick action button header", f -> f.presentFragment(new SaragramChatSettingsActivity()));
        addNav(list, id++, "font_weight_title", "cat_general", "ضخامت وزن فونت اندازه بزرگ font weight scale bold", f -> f.presentFragment(new SaragramGeneralSettingsActivity()));

        addToggle(list, id++, "talkback_noise_cleaner", "cat_accessibility", "پاکساز ایموجی تزئینی صفحه‌خوان تاک بک talkback noise cleaner emoji", SaragramConfig::isTalkBackNoiseCleaner, SaragramConfig::setTalkBackNoiseCleaner);
        addToggle(list, id++, "auto_read_incoming", "cat_accessibility", "خواندن خودکار پیام جدید صفحه‌خوان auto read incoming tts", SaragramConfig::isAutoReadIncoming, SaragramConfig::setAutoReadIncoming);
        addToggle(list, id++, "smart_chat_status", "cat_accessibility", "خلاصه وضعیت چت صفحه‌خوان smart chat status announcer", SaragramConfig::isSmartChatStatusAnnouncer, SaragramConfig::setSmartChatStatusAnnouncer);
        addNav(list, id++, "quick_notes_title", "sec_categories", "دفترچه یادداشت چک لیست کارها notes todo checklist", f -> f.presentFragment(new SaragramQuickNotesActivity()));
        addToggle(list, id++, "chat_exporter", "cat_chat", "خروجی متنی چت ذخیره فایل txt export chat", SaragramConfig::isChatExporterEnabled, SaragramConfig::setChatExporterEnabled);

        // Phase 9 Search Entries
        addToggle(list, id++, "proxy_use_tg_channels", "cat_proxy", "پروکسی کانال تلگرام بدون فیلتر سرعت proxy telegram channels", SaragramConfig::isProxyUseTelegramChannels, SaragramConfig::setProxyUseTelegramChannels);
        addNav(list, id++, "proxy_tg_channels_list", "cat_proxy", "کانال های پروکسی تلگرام منبع پروکسی proxy channels", f -> f.presentFragment(new SaragramProxySettingsActivity()));
        addToggle(list, id++, "save_timed_media_enabled", "cat_privacy", "ذخیره عکس ویدیو تایم دار یکبار مصرف سکرت timed media view once save", SaragramConfig::isSaveTimedMediaEnabled, SaragramConfig::setSaveTimedMediaEnabled);
        addToggle(list, id++, "allow_timed_media_screenshot", "cat_privacy", "اسکرین شات عکس تایم دار یکبار مصرف screenshot timed media", SaragramConfig::isAllowTimedMediaScreenshot, SaragramConfig::setAllowTimedMediaScreenshot);
        addNav(list, id++, "antidelete_style_title", "cat_privacy", "ظاهر رنگ کمرنگی شفافیت پیام حذف شده آنتی دلیت anti delete opacity color dim", f -> f.presentFragment(new SaragramAntiDeleteStyleActivity()));
        addNav(list, id++, "call_schedule_manager_title", "sec_categories", "زمان بندی تماس صوتی تصویری تقویم شمسی schedule call", f -> f.presentFragment(new SaragramScheduledCallsActivity()));
        addToggle(list, id++, "call_scheduler_enabled", "cat_chat", "زمان بندی تماس خصوصی چت پروفایل schedule call menu", SaragramConfig::isCallSchedulerEnabled, SaragramConfig::setCallSchedulerEnabled);
        addToggle(list, id++, "allow_restricted_content", "cat_privacy", "کانال بسته کپی ذخیره فوروارد اسکرین شات محدودیت ذخیره محتوا restricted content noforwards copy save", SaragramConfig::isAllowRestrictedContent, SaragramConfig::setAllowRestrictedContent);

        // v2.0.0 Search Entries
        addNav(list, id++, "cat_custom_lang", "sec_categories", "کاستوم لنگوج زبان اختصاصی ویرایش متن دکمه زر زدن custom language pack", f -> f.presentFragment(new SaragramCustomLanguageActivity()));
        addNav(list, id++, "cat_media_audio", "sec_categories", "صوت ویس رسانه اکولایزر دانلود استریو audio voice media", f -> f.presentFragment(new SaragramMediaSettingsActivity()));
        addNav(list, id++, "cat_tools", "sec_categories", "ابزارهای حرفه‌ای دیکد انکد پروفایل بوک مارک یادداشت tools codec profiles", f -> f.presentFragment(new SaragramToolsSettingsActivity()));
        addNav(list, id++, "cat_about_panel", "sec_categories", "درباره ساراگرام گزارش باگ تغییرات آپدیت بکاپ about changelog bug report", f -> f.presentFragment(new SaragramAboutSettingsActivity()));
        addNav(list, id++, "codec_title", "cat_tools", "دیکد انکد رمزنگاری base64 hex binary morse aes sha256 codec encode decode", f -> f.presentFragment(new SaragramCodecActivity()));
        addNav(list, id++, "bug_report_title", "cat_about_panel", "گزارش باگ پیشنهاد مشکل سازنده feedback bug report", f -> SaragramPanelClient.showBugReportDialog(f.getParentActivity(), f));
        addNav(list, id++, "cloud_fonts_title", "cat_general", "فونت آنلاین سرور فارسی cloud fonts", f -> SaragramPanelClient.showCloudFontsDialog(f.getParentActivity(), f, null));
        addToggle(list, id++, "a11y_single_swipe", "cat_accessibility", "یک سوایپی پیام طولانی صفحه‌خوان تاک بک جیشیو single swipe long message talkback", SaragramConfig::isSingleSwipeLongMessages, SaragramConfig::setSingleSwipeLongMessages);
        addToggle(list, id++, "a11y_poll_votes", "cat_accessibility", "نظرسنجی رای تعداد درصد گزینه صفحه‌خوان poll vote count percentage", SaragramConfig::isPollVoteReaderEnabled, SaragramConfig::setPollVoteReaderEnabled);
        addToggle(list, id++, "a11y_summarize_links", "cat_accessibility", "خلاصه لینک هشتگ صفحه‌خوان summarize links hashtags", SaragramConfig::isA11ySummarizeLinksHashtags, SaragramConfig::setA11ySummarizeLinksHashtags);
        addToggle(list, id++, "a11y_image_ocr", "cat_accessibility", "متن عکس استیکر ocr image sticker describe", SaragramConfig::isA11yImageOcrEnabled, SaragramConfig::setA11yImageOcrEnabled);
        addToggle(list, id++, "a11y_voice_cues", "cat_accessibility", "بوق ویبره ضبط ویس صوتی voice cues haptic", SaragramConfig::isA11yVoiceRecorderCues, SaragramConfig::setA11yVoiceRecorderCues);
        addToggle(list, id++, "a11y_silence_voice", "cat_accessibility", "سکوت صفحه‌خوان پخش ضبط ویس silence screen reader voice", SaragramConfig::isA11ySilenceOnVoice, SaragramConfig::setA11ySilenceOnVoice);
        addToggle(list, id++, "a11y_confirm_chat_send", "cat_accessibility", "تایید نام چت ارسال اشتباه confirm chat name send", SaragramConfig::isA11yConfirmChatBeforeSend, SaragramConfig::setA11yConfirmChatBeforeSend);
        addToggle(list, id++, "a11y_focus_stable", "cat_accessibility", "پایداری فوکوس پرش بالا focus stable mode", SaragramConfig::isA11yFocusStableMode, SaragramConfig::setA11yFocusStableMode);
        addToggle(list, id++, "a11y_full_dialog_preview", "cat_accessibility", "خواندن کامل پیام لیست گفتگو بدون برش full dialog preview message", SaragramConfig::isA11yFullDialogPreviewEnabled, SaragramConfig::setA11yFullDialogPreviewEnabled);
        addToggle(list, id++, "local_gifs_in_emoji", "cat_media_audio", "گیف محلی پنل ایموجی گالری local gifs emoji panel", SaragramConfig::isLocalGifsInEmojiEnabled, SaragramConfig::setLocalGifsInEmojiEnabled);
        addToggle(list, id++, "v2_local_pin", "cat_chat", "پین محلی نامحدود سنجاق چت local pin unlimited", SaragramConfig::isLocalPinEnabled, SaragramConfig::setLocalPinEnabled);
        addToggle(list, id++, "v2_silent_send", "cat_chat", "ارسال بی صدا پیش فرض silent send default", SaragramConfig::isDefaultSilentSendEnabled, SaragramConfig::setDefaultSilentSendEnabled);
        addToggle(list, id++, "v2_auto_reply", "cat_chat", "پاسخگو خودکار مشغله auto reply away", SaragramConfig::isAutoReplyEnabled, SaragramConfig::setAutoReplyEnabled);
        addToggle(list, id++, "v2_persian_autofix", "cat_chat", "اصلاح فارسی عربی نیم فاصله persian autofix zwnj", SaragramConfig::isPersianAutoFixEnabled, SaragramConfig::setPersianAutoFixEnabled);
        addToggle(list, id++, "v2_sched_dnd", "cat_privacy", "مزاحم نشوید شب زمان بندی vip dnd schedule", SaragramConfig::isScheduledDndEnabled, SaragramConfig::setScheduledDndEnabled);
        addToggle(list, id++, "v2_shake_lock", "cat_privacy", "تکان گوشی قفل اضطراری حساسیت shake lock panic sensitivity", SaragramConfig::isShakeToLockEnabled, SaragramConfig::setShakeToLockEnabled);
        addToggle(list, id++, "v2_blur_media", "cat_privacy", "تار کردن عکس ویدیو محو blur sensitive media", SaragramConfig::isBlurSensitiveMediaEnabled, SaragramConfig::setBlurSensitiveMediaEnabled);
        addToggle(list, id++, "v2_privacy_anonymize", "cat_privacy", "اسکرین شات امن مخفی نام عکس anonymize screenshot", SaragramConfig::isPrivacyAnonymizeMode, SaragramConfig::setPrivacyAnonymizeMode);
        addToggle(list, id++, "v2_free_stt", "cat_tools", "تبدیل ویس به متن رایگان stt transcribe voice", SaragramConfig::isFreeSttEnabled, SaragramConfig::setFreeSttEnabled);
        addToggle(list, id++, "v2_inline_converter", "cat_tools", "تبدیل تاریخ شمسی میلادی واحد inline converter", SaragramConfig::isInlineConverterEnabled, SaragramConfig::setInlineConverterEnabled);

        // v2.1.0 Pro Suite Search Entries (zero duplicates, strictly opt-in)
        addToggle(list, id++, "v21_member_transfer", "cat_chat", "انتقال عضو اعضا گروه کانال ادد ممبر member transfer invite", SaragramConfig::isSafeMemberTransferEnabled, SaragramConfig::setSafeMemberTransferEnabled);
        addToggle(list, id++, "v21_recurring_msg", "cat_chat", "پیام تکرارشونده روزانه هفتگی ماهانه recurring schedule", SaragramConfig::isRecurringScheduledEnabled, SaragramConfig::setRecurringScheduledEnabled);
        addToggle(list, id++, "v21_combined_filter", "cat_chat", "فیلتر ترکیبی جستجو لینک فایل ویس تاریخ combined filter", SaragramConfig::isCombinedChatFilterEnabled, SaragramConfig::setCombinedChatFilterEnabled);
        addToggle(list, id++, "v21_quick_reply_vars", "cat_chat", "متغیر پاسخ آماده نام تاریخ ساعت quick reply variables snippet", SaragramConfig::isSmartSnippetVarsEnabled, SaragramConfig::setSmartSnippetVarsEnabled);
        addToggle(list, id++, "v21_undo_send", "cat_chat", "تاخیر ارسال لغو undo send delay", SaragramConfig::isUndoSendEnabled, SaragramConfig::setUndoSendEnabled);
        addToggle(list, id++, "v21_smart_token_copy", "cat_chat", "کپی کد تایید otp شماره کارت شبا smart token copy", SaragramConfig::isSmartTokenCopyEnabled, SaragramConfig::setSmartTokenCopyEnabled);
        addToggle(list, id++, "v21_merge_messages", "cat_chat", "ادغام پیام چند پیام انتخاب merge messages", SaragramConfig::isMergeMessagesEnabled, SaragramConfig::setMergeMessagesEnabled);
        addToggle(list, id++, "v21_local_auto_prune", "cat_chat", "پاکسازی خودکار پیام قدیمی من auto prune delete", SaragramConfig::isLocalAutoPruneEnabled, SaragramConfig::setLocalAutoPruneEnabled);
        addToggle(list, id++, "v21_bookmark_tags", "cat_chat", "برچسب رنگی بوک مارک فوری مالی کاری bookmark tags", SaragramConfig::isBookmarkColorTagsEnabled, SaragramConfig::setBookmarkColorTagsEnabled);
        addToggle(list, id++, "v21_edit_diff_view", "cat_chat", "تفاوت ویرایش مقایسه تاریخچه edit diff view", SaragramConfig::isEditDiffViewEnabled, SaragramConfig::setEditDiffViewEnabled);
        addToggle(list, id++, "v21_scrollable_peek", "cat_chat", "پیش نمایش اسکرول چت بدون سین peek preview", SaragramConfig::isScrollablePeekEnabled, SaragramConfig::setScrollablePeekEnabled);
        addToggle(list, id++, "v21_channel_cloner", "cat_chat", "کپی بازنشر پست کانال امضا cloner signature", SaragramConfig::isChannelPostClonerEnabled, SaragramConfig::setChannelPostClonerEnabled);
        addToggle(list, id++, "v21_cross_account_fwd", "cat_chat", "ارسال اکانت دیگر فوروارد cross account forward", SaragramConfig::isCrossAccountForwardEnabled, SaragramConfig::setCrossAccountForwardEnabled);
        addToggle(list, id++, "v21_hashtag_index", "cat_chat", "فهرست هشتگ کانال hashtag index", SaragramConfig::isChannelHashtagIndexEnabled, SaragramConfig::setChannelHashtagIndexEnabled);

        addToggle(list, id++, "v21_skip_silence", "cat_media_audio", "حذف سکوت ویس پادکست skip silence", SaragramConfig::isSkipSilenceEnabled, SaragramConfig::setSkipSilenceEnabled);
        addToggle(list, id++, "v21_audio_timestamps", "cat_media_audio", "نشان زمان ویس چپتر audio timestamps bookmark", SaragramConfig::isAudioTimestampsEnabled, SaragramConfig::setAudioTimestampsEnabled);
        addToggle(list, id++, "v21_extract_audio", "cat_media_audio", "استخراج صدا ویدیو m4a extract audio", SaragramConfig::isVideoToAudioEnabled, SaragramConfig::setVideoToAudioEnabled);
        addToggle(list, id++, "v21_media_to_gif_sticker", "cat_media_audio", "تبدیل ویدیو گیف عکس استیکر webp gif sticker", SaragramConfig::isQuickGifStickerMakerEnabled, SaragramConfig::setQuickGifStickerMakerEnabled);
        addToggle(list, id++, "v21_reverse_img_search", "cat_media_audio", "جستجو معکوس عکس گوگل لنز یاندکس reverse image search", SaragramConfig::isReverseImageSearchEnabled, SaragramConfig::setReverseImageSearchEnabled);
        addToggle(list, id++, "v21_manual_compressor", "cat_media_audio", "فشرده سازی دستی عکس کاهش حجم compressor", SaragramConfig::isManualMediaCompressorEnabled, SaragramConfig::setManualMediaCompressorEnabled);
        addToggle(list, id++, "v21_enhanced_mini_bar", "cat_media_audio", "نوار پخش صوتی پیشرفته mini audio bar", SaragramConfig::isEnhancedMiniAudioBarEnabled, SaragramConfig::setEnhancedMiniAudioBarEnabled);
        addToggle(list, id++, "v21_media_playlist", "cat_media_audio", "پخش پیوسته موزیک چت پلی لیست audio playlist", SaragramConfig::isChannelMusicPlaylistEnabled, SaragramConfig::setChannelMusicPlaylistEnabled);
        addToggle(list, id++, "v21_quick_voice_tile", "cat_media_audio", "کاشی نوار بالا ضبط سریع ویس quick tile", SaragramConfig::isQuickVoiceTileEnabled, SaragramConfig::setQuickVoiceTileEnabled);
        addToggle(list, id++, "v21_channel_subfolder", "cat_media_audio", "پوشه بندی دانلود کانال گروه subfolder save", SaragramConfig::isChannelSubfolderSaveEnabled, SaragramConfig::setChannelSubfolderSaveEnabled);

        addToggle(list, id++, "v21_clean_mic_guard", "cat_accessibility", "ضبط ویس تمیز سکوت تاک بک بدون برچسب clean mic guard", SaragramConfig::isCleanMicRecordingGuard, SaragramConfig::setCleanMicRecordingGuard);
        addToggle(list, id++, "v21_unread_catchup", "cat_accessibility", "خلاصه صوتی پیام خوانده نشده unread audio catch up", SaragramConfig::isUnreadAudioCatchUpEnabled, SaragramConfig::setUnreadAudioCatchUpEnabled);
        addToggle(list, id++, "v21_concise_media_meta", "cat_accessibility", "خوانش مدت حجم ابعاد رسانه concise media meta", SaragramConfig::isConciseMediaMetaEnabled, SaragramConfig::setConciseMediaMetaEnabled);
        addToggle(list, id++, "v21_quick_element_jump", "cat_accessibility", "پرش سریع لینک ویس فایل quick element jump", SaragramConfig::isQuickElementJumpEnabled, SaragramConfig::setQuickElementJumpEnabled);
        addToggle(list, id++, "v21_persian_dictation", "cat_accessibility", "دستور صوتی دیکته فارسی خط جدید persian dictation", SaragramConfig::isPersianDictationCommandsEnabled, SaragramConfig::setPersianDictationCommandsEnabled);
        addToggle(list, id++, "v21_bot_kbd_a11y", "cat_accessibility", "دسترس پذیری کیبورد شیشه ای ربات bot keyboard a11y", SaragramConfig::isBotKeyboardA11yEnabled, SaragramConfig::setBotKeyboardA11yEnabled);
        addToggle(list, id++, "v21_per_chat_tts", "cat_accessibility", "تنظیم سرعت لحن خوانش چت per chat tts", SaragramConfig::isPerChatTtsProfileEnabled, SaragramConfig::setPerChatTtsProfileEnabled);
        addToggle(list, id++, "v21_transfer_announcer", "cat_accessibility", "اعلام صوتی درصد دانلود آپلود transfer announcer", SaragramConfig::isAccessibleTransferAnnouncerEnabled, SaragramConfig::setAccessibleTransferAnnouncerEnabled);
        addToggle(list, id++, "v21_smart_haptics", "cat_accessibility", "ویبره هوشمند صفحه‌خوان smart haptics", SaragramConfig::isSmartHapticPatternsEnabled, SaragramConfig::setSmartHapticPatternsEnabled);
        addToggle(list, id++, "v21_clean_sr_chat", "cat_accessibility", "حالت چت خلوت صفحه‌خوان clean screen reader chat", SaragramConfig::isCleanScreenReaderChatEnabled, SaragramConfig::setCleanScreenReaderChatEnabled);

        addNav(list, id++, "v21_app_camouflage", "cat_privacy", "مخفی سازی آیکون ماشین حساب یادداشت camouflage disguise icon", f -> SaragramPrivacyProTools.showCamouflageDialog(f.getParentActivity(), f));
        addToggle(list, id++, "v21_intruder_log", "cat_privacy", "تله متجاوز گزارش رمز اشتباه intruder log pin", SaragramConfig::isIntruderLogEnabled, SaragramConfig::setIntruderLogEnabled);
        addToggle(list, id++, "v21_per_chat_ghost", "cat_privacy", "حالت روح انتخابی چت لیست استثنا per chat ghost", SaragramConfig::isPerChatGhostEnabled, SaragramConfig::setPerChatGhostEnabled);
        addToggle(list, id++, "v21_phishing_shield", "cat_privacy", "ضد فیشینگ لینک بانکی شاپرک کلاهبرداری phishing shield", SaragramConfig::isPhishingShieldEnabled, SaragramConfig::setPhishingShieldEnabled);
        addToggle(list, id++, "v21_deep_metadata_clean", "cat_privacy", "پاکسازی متادیتا پی دی اف عکس deep metadata pdf", SaragramConfig::isDeepMetadataCleanerEnabled, SaragramConfig::setDeepMetadataCleanerEnabled);
        addNav(list, id++, "v21_auto_lock_timeout", "cat_privacy", "قفل خودکار عدم فعالیت تایمر auto lock timeout", f -> f.presentFragment(new SaragramPrivacySettingsActivity()));
        addToggle(list, id++, "v21_destructive_guard", "cat_privacy", "تایید دومرحله ای حذف چت خروج destructive guard", SaragramConfig::isDestructiveActionGuardEnabled, SaragramConfig::setDestructiveActionGuardEnabled);
        addToggle(list, id++, "v21_anti_spam_filter", "cat_privacy", "ضد اسپم پیام ناشناس فیلتر anti spam filter", SaragramConfig::isAntiSpamFilterEnabled, SaragramConfig::setAntiSpamFilterEnabled);
        addToggle(list, id++, "v21_session_watchdog", "cat_privacy", "نشست فعال ورود دستگاه جدید هشدار session watchdog", SaragramConfig::isSessionWatchdogEnabled, SaragramConfig::setSessionWatchdogEnabled);
        addToggle(list, id++, "v21_encrypted_backup", "cat_privacy", "بکاپ رمزنگاری aes256 encrypted backup", SaragramConfig::isEncryptedBackupEnabled, SaragramConfig::setEncryptedBackupEnabled);

        addToggle(list, id++, "v21_live_font_preview", "cat_general", "پیش نمایش زنده فونت حباب چت live font preview", SaragramConfig::isLiveFontPreviewEnabled, SaragramConfig::setLiveFontPreviewEnabled);
        addToggle(list, id++, "v21_auto_day_night_amoled", "cat_general", "زمان بندی خودکار آمولد شب روز auto amoled night", SaragramConfig::isAutoDayNightAmoledEnabled, SaragramConfig::setAutoDayNightAmoledEnabled);
        addToggle(list, id++, "v21_proxy_auto_failover", "cat_proxy", "تعویض خودکار پروکسی بنچمارک proxy auto failover benchmark", SaragramConfig::isProxyAutoFailoverEnabled, SaragramConfig::setProxyAutoFailoverEnabled);
        addToggle(list, id++, "v21_dc_latency_monitor", "cat_proxy", "مانیتور پینگ دیتاسنتر تلگرام dc1 dc5 latency", SaragramConfig::isDcLatencyMonitorEnabled, SaragramConfig::setDcLatencyMonitorEnabled);
        addToggle(list, id++, "v21_financial_helper", "cat_tools", "ابزار مالی کارت بانکی تومان ریال حروف financial helper luhn", SaragramConfig::isPersianFinancialHelperEnabled, SaragramConfig::setPersianFinancialHelperEnabled);
        addToggle(list, id++, "v21_storage_analyzer", "cat_tools", "آمارگیر مصرف حافظه کش storage analyzer", SaragramConfig::isStorageAnalyzerEnabled, SaragramConfig::setStorageAnalyzerEnabled);
        addToggle(list, id++, "v21_bug_tracker", "cat_about_panel", "پیگیری گزارش باگ پاسخ ادمین bug reports tracker", SaragramConfig::isMyBugReportsTrackerEnabled, SaragramConfig::setMyBugReportsTrackerEnabled);
        addToggle(list, id++, "v21_intruder_selfie", "cat_privacy", "سلفی دوربین جلو تله متجاوز رمز اشتباه گالری intruder selfie camera gallery", SaragramConfig::isIntruderSelfieEnabled, SaragramConfig::setIntruderSelfieEnabled);
        addNav(list, id++, "v21_theme_studio", "cat_general", "تم رنگی حباب آبی مشکی زرشکی شخصی سازی رنگ theme studio bubble colors", f -> f.presentFragment(new SaragramThemeSettingsActivity()));
        addToggle(list, id++, "v21_fancy_text", "cat_chat", "زیبانویس فونت پیام انگلیسی کشیده قاب fancy text styler", SaragramConfig::isFancyTextEnabled, SaragramConfig::setFancyTextEnabled);
        addToggle(list, id++, "v21_social_downloader", "cat_tools", "دانلودر یوتیوب اینستاگرام تیک تاک ایکس آپارات سوشال youtube instagram downloader", SaragramConfig::isSocialDownloaderEnabled, SaragramConfig::setSocialDownloaderEnabled);

        // v2.1.1 User Requests & 50 Ultra Suite Search Entries
        addNav(list, id++, "v211_my_created_chats", "sec_categories", "گروه ها کانال های من سازنده مالک creator owner my groups channels", f -> f.presentFragment(new SaragramMyCreatedChatsActivity()));
        addToggle(list, id++, "v211_fingerprint_unlock", "cat_privacy", "اثر انگشت قفل ساراگرام بیومتریک fingerprint biometric unlock", SaragramConfig::isFingerprintLockUnlockEnabled, SaragramConfig::setFingerprintLockUnlockEnabled);
        addToggle(list, id++, "v211_hide_chat_type_prefix", "cat_accessibility", "حذف پیشوند کانال گروه صفحه‌خوان hide channel group prefix talkback", SaragramConfig::isHideChatTypePrefixEnabled, SaragramConfig::setHideChatTypePrefixEnabled);
        addToggle(list, id++, "v211_swipe_link_nodes", "cat_accessibility", "جداسازی لینک هشتگ سوایپ مستقل تاک بک swipeable links hashtags", SaragramConfig::isSwipeLinkNodesEnabled, SaragramConfig::setSwipeLinkNodesEnabled);
        addToggle(list, id++, "v211_dl_done_beep", "cat_media_audio", "بوق پایان دانلود تکمیل فایل download complete beep", SaragramConfig::isDownloadCompleteBeepEnabled, SaragramConfig::setDownloadCompleteBeepEnabled);
        addToggle(list, id++, "v211_online_watch", "cat_chat", "خبر آنلاین شدن مخاطب پیام آماده online watch alert", SaragramConfig::isOnlineWatchNotifyEnabled, SaragramConfig::setOnlineWatchNotifyEnabled);
        addToggle(list, id++, "v211_unread_filter", "cat_chat", "فیلتر خوانده نشده منشن unread mentions filter", SaragramConfig::isUnreadMentionsFilterEnabled, SaragramConfig::setUnreadMentionsFilterEnabled);
        addToggle(list, id++, "v211_cross_group_search", "cat_chat", "جستجو کاربر گروه مشترک cross group user search", SaragramConfig::isCrossGroupUserSearchEnabled, SaragramConfig::setCrossGroupUserSearchEnabled);
        addToggle(list, id++, "v211_edit_history", "cat_chat", "تاریخچه ویرایش پیام قبل بعد local edit history", SaragramConfig::isLocalEditHistoryEnabled, SaragramConfig::setLocalEditHistoryEnabled);
        addToggle(list, id++, "v211_saved_tabs", "cat_chat", "دسته بندی پیام ذخیره شده saved messages tabs", SaragramConfig::isSavedMsgTabsEnabled, SaragramConfig::setSavedMsgTabsEnabled);
        addToggle(list, id++, "v211_snippets", "cat_chat", "میانبر متنی سریع اسنیپت card snippets", SaragramConfig::isTextSnippetsEnabled, SaragramConfig::setTextSnippetsEnabled);
        addToggle(list, id++, "v211_auto_archive_ch", "cat_chat", "آرشیو خودکار کانال غیرفعال بی صدا auto archive channels", SaragramConfig::isAutoArchiveStaleChannelsEnabled, SaragramConfig::setAutoArchiveStaleChannelsEnabled);
        addToggle(list, id++, "v211_per_chat_cache", "cat_chat", "کش اختصاصی چت پاکسازی per chat cache clean", SaragramConfig::isPerChatCacheCleanEnabled, SaragramConfig::setPerChatCacheCleanEnabled);
        addToggle(list, id++, "v211_finglish_conv", "cat_chat", "فینگلیش فارسی تبدیل finglish persian converter", SaragramConfig::isFinglishConverterEnabled, SaragramConfig::setFinglishConverterEnabled);
        addToggle(list, id++, "v211_post_summarizer", "cat_chat", "خلاصه ساز پست طولانی سه خطی post summarizer", SaragramConfig::isLocalPostSummarizerEnabled, SaragramConfig::setLocalPostSummarizerEnabled);
        addToggle(list, id++, "v211_conn_state", "cat_accessibility", "اعلام صوتی اتصال اینترنت پروکسی connection state announce", SaragramConfig::isAnnounceConnStateEnabled, SaragramConfig::setAnnounceConnStateEnabled);
        addToggle(list, id++, "v211_pitch_beep", "cat_accessibility", "بوق پلکانی پیشرفت دانلود nvda pitch progress beep", SaragramConfig::isProgressPitchBeepEnabled, SaragramConfig::setProgressPitchBeepEnabled);
        addToggle(list, id++, "v211_auto_read_queue", "cat_accessibility", "صف خواندن خودکار پیام جدید auto read incoming queue", SaragramConfig::isAutoReadIncomingQueueEnabled, SaragramConfig::setAutoReadIncomingQueueEnabled);
        addToggle(list, id++, "v211_chat_voice_search", "cat_accessibility", "جستجو صوتی داخل چت in chat voice search", SaragramConfig::isInChatVoiceSearchEnabled, SaragramConfig::setInChatVoiceSearchEnabled);
        addToggle(list, id++, "v211_peer_status", "cat_accessibility", "اعلام آنلاین تایپ مخاطب peer live status", SaragramConfig::isAnnouncePeerLiveStatusEnabled, SaragramConfig::setAnnouncePeerLiveStatusEnabled);
        addToggle(list, id++, "v211_fa_reactions", "cat_accessibility", "خوانش فارسی ری اکشن واکنش قلب لایک persian reactions", SaragramConfig::isPersianReactionReadoutEnabled, SaragramConfig::setPersianReactionReadoutEnabled);
        addToggle(list, id++, "v211_nav_haptics", "cat_accessibility", "ویبره تفکیک پیام خودی مخاطب navigation haptics", SaragramConfig::isSmartNavHapticsEnabled, SaragramConfig::setSmartNavHapticsEnabled);
        addToggle(list, id++, "v211_quick_jump", "cat_accessibility", "پرش سریع خوانده نشده سنجاق quick jump unread pinned", SaragramConfig::isQuickJumpUnreadPinEnabled, SaragramConfig::setQuickJumpUnreadPinEnabled);
        addToggle(list, id++, "v211_sticker_desc", "cat_accessibility", "توصیف استیکر گیف پک ایموجی sticker gif pack describe", SaragramConfig::isStickerPackDescribeEnabled, SaragramConfig::setStickerPackDescribeEnabled);
        addNav(list, id++, "v211_decoy_pin", "cat_privacy", "رمز نمایشی فیک decoy pin stealth", f -> SaragramPrivacyUltraTools.showDecoyPinSetupDialog(f.getParentActivity()));
        addToggle(list, id++, "v211_devices_lock", "cat_privacy", "قفل نشست فعال دستگاه devices lock", SaragramConfig::isSettingsDevicesLockEnabled, SaragramConfig::setSettingsDevicesLockEnabled);
        addToggle(list, id++, "v211_new_device_alert", "cat_privacy", "هشدار ورود دستگاه جدید نشست new device alert", SaragramConfig::isNewDeviceAlertEnabled, SaragramConfig::setNewDeviceAlertEnabled);
        addToggle(list, id++, "v211_hide_phone_id", "cat_privacy", "مخفی شماره تلفن آیدی hide phone username", SaragramConfig::isHidePhoneAndIdEnabled, SaragramConfig::setHidePhoneAndIdEnabled);
        addNav(list, id++, "v211_self_destruct", "cat_privacy", "تایمر حذف خودکار پیام self destruct timer", f -> SaragramPrivacyUltraTools.showSelfDestructTimerPicker(f.getParentActivity(), null));
        addToggle(list, id++, "v211_confirm_call_voice", "cat_privacy", "تایید دومرحله ای تماس ویس استیکر confirm call voice", SaragramConfig::isConfirmCallAndVoiceEnabled, SaragramConfig::setConfirmCallAndVoiceEnabled);
        addToggle(list, id++, "v211_phishing_shield_v2", "cat_privacy", "فیشینگ بانکی شاپرک ایرانی shaparak phishing shield", SaragramConfig::isPhishingShieldV2Enabled, SaragramConfig::setPhishingShieldV2Enabled);
        addToggle(list, id++, "v211_incognito_exit", "cat_privacy", "پاکسازی خروج کش جستجو incognito exit clean", SaragramConfig::isIncognitoExitCleanEnabled, SaragramConfig::setIncognitoExitCleanEnabled);
        addNav(list, id++, "v211_aes_backup", "cat_privacy", "بکاپ رمزنگاری aes256 پسورد encrypted backup", f -> SaragramPrivacyUltraTools.showEncryptedBackupDialog(f.getParentActivity()));
        addToggle(list, id++, "v211_mute_unknowns", "cat_privacy", "بی صدا آرشیو ناشناس mute archive unknowns", SaragramConfig::isAutoMuteArchiveUnknownsEnabled, SaragramConfig::setAutoMuteArchiveUnknownsEnabled);
        addToggle(list, id++, "v211_vid_to_audio", "cat_media_audio", "استخراج صدا ویدیو m4a video to audio", SaragramConfig::isVideoToAudioExtractEnabled, SaragramConfig::setVideoToAudioExtractEnabled);
        addNav(list, id++, "v211_indep_pitch", "cat_media_audio", "زیر و بمی صدا پیچ سرعت independent pitch", f -> SaragramMediaUltraTools.showPitchControlDialog(f.getParentActivity(), null));
        addToggle(list, id++, "v211_ch_music_player", "cat_media_audio", "پلیر موزیک کانال تکرار تصادفی channel music player", SaragramConfig::isChannelMusicPlayerEnabled, SaragramConfig::setChannelMusicPlayerEnabled);
        addNav(list, id++, "v211_media_compress", "cat_media_audio", "فشرده ساز عکس کیفیت smart compressor", f -> SaragramMediaUltraTools.showMediaCompressorSettingsDialog(f.getParentActivity(), null));
        addToggle(list, id++, "v211_photo_sticker", "cat_media_audio", "ساخت استیکر webp عکس photo to sticker", SaragramConfig::isPhotoToStickerMakerEnabled, SaragramConfig::setPhotoToStickerMakerEnabled);
        addToggle(list, id++, "v211_voice_round_conv", "cat_media_audio", "تبدیل ویدیومسیج صوت round video voice", SaragramConfig::isVoiceRoundConverterEnabled, SaragramConfig::setVoiceRoundConverterEnabled);
        addNav(list, id++, "v211_mic_source", "cat_media_audio", "منبع میکروفون ضبط mic source", f -> SaragramMediaUltraTools.showMicSourcePickerDialog(f.getParentActivity(), null));
        addToggle(list, id++, "v211_voice_autogain", "cat_media_audio", "تقویت ویس کم صدا loudness auto gain", SaragramConfig::isVoiceAutoGainBoostEnabled, SaragramConfig::setVoiceAutoGainBoostEnabled);
        addToggle(list, id++, "v211_dl_queue_wifi", "cat_media_audio", "صف دانلود شبانه وای فای night wifi queue", SaragramConfig::isNightWifiDownloadQueueEnabled, SaragramConfig::setNightWifiDownloadQueueEnabled);
        addToggle(list, id++, "v211_mp3_tag_editor", "cat_media_audio", "ویرایش تگ mp3 id3 خواننده آلبوم tag editor", SaragramConfig::isMp3TagEditorEnabled, SaragramConfig::setMp3TagEditorEnabled);
        addNav(list, id++, "v211_watermark", "cat_tools", "واترمارک عکس کانال watermark photo", f -> SaragramPowerUltraTools.showWatermarkConfigDialog(f.getParentActivity(), null));
        addToggle(list, id++, "v211_ch_post_queue", "cat_chat", "صف زمان بندی پست کانال post queue", SaragramConfig::isChannelPostQueueEnabled, SaragramConfig::setChannelPostQueueEnabled);
        addNav(list, id++, "v211_del_acc_cleaner", "cat_tools", "حذف اکانت دیلیت شده پاکسازی deleted accounts cleaner", f -> SaragramPowerUltraTools.showDeletedAccountsCleanerDialog(f.getParentActivity(), f.getCurrentAccount()));
        addNav(list, id++, "v211_unified_inbox", "cat_tools", "صندوق یکپارچه چند اکانت unified inbox", SaragramPowerUltraTools::showUnifiedInboxDialog);
        addNav(list, id++, "v211_jalali_pomodoro", "cat_tools", "تقویم شمسی مناسبت پومودورو تمرکز jalali pomodoro", f -> SaragramPowerUltraTools.showJalaliEventsAndPomodoroDialog(f.getParentActivity()));
        addNav(list, id++, "v211_qr_studio", "cat_tools", "استودیو ساخت کد کیو آر qr studio", f -> SaragramPowerUltraTools.showQrStudioDialog(f.getParentActivity(), f, f.getCurrentAccount()));
        addNav(list, id++, "v211_export_csv", "cat_tools", "خروجی مخاطبین کانال گروه csv export", f -> SaragramPowerUltraTools.showExportDataDialog(f.getParentActivity(), f.getCurrentAccount()));
        addNav(list, id++, "v211_dialog_font_delta", "cat_general", "اندازه فونت لیست چت مستقل dialog font delta", f -> SaragramPowerUltraTools.showDialogFontDeltaDialog(f.getParentActivity(), null));
        addNav(list, id++, "v211_composer_buttons", "cat_general", "شخصی سازی دکمه پایین چت هدیه استیکر composer buttons", f -> SaragramPowerUltraTools.showComposerButtonsDialog(f.getParentActivity(), null));
        addToggle(list, id++, "v211_ultra_lite", "cat_general", "حالت فوق سبک اینترنت باتری ultra lite data saver", SaragramConfig::isUltraLiteDataSaverEnabled, SaragramPowerUltraTools::applyUltraLitePreset);

        entries = list;
        return entries;
    }

    private static void addToggle(List<Entry> list, int id, String titleKey, String catKey, String kw, BoolGetter g, BoolSetter s) {
        list.add(new Entry(id, titleKey, catKey, kw, g, s, null));
    }

    private static void addNav(List<Entry> list, int id, String titleKey, String catKey, String kw, ActionRunner action) {
        list.add(new Entry(id, titleKey, catKey, kw, null, null, action));
    }

    public static List<Entry> search(String rawQuery) {
        List<Entry> out = new ArrayList<>();
        if (TextUtils.isEmpty(rawQuery)) {
            return out;
        }
        String q = normalize(rawQuery);
        if (q.isEmpty()) {
            return out;
        }
        String[] tokens = q.split("\\s+");
        for (Entry e : getEntries()) {
            String title = normalize(SaragramStrings.get(e.titleKey));
            String cat = normalize(SaragramStrings.get(e.categoryKey));
            String haystack = title + " " + cat + " " + normalize(e.keywords);
            boolean allMatch = true;
            for (String tok : tokens) {
                if (!tok.isEmpty() && !haystack.contains(tok)) {
                    allMatch = false;
                    break;
                }
            }
            if (allMatch) {
                out.add(e);
            }
        }
        return out;
    }

    public static Entry findById(int id) {
        for (Entry e : getEntries()) {
            if (e.id == id) {
                return e;
            }
        }
        return null;
    }

    private static String normalize(String s) {
        if (s == null) return "";
        return s.toLowerCase(Locale.ROOT)
                .replace('\u064A', '\u06CC') // Arabic Yeh -> Persian Yeh
                .replace('\u0643', '\u06A9') // Arabic Kaf -> Persian Kaf
                .replace('\u200C', ' ')      // ZWNJ -> space for forgiving search
                .trim();
    }
}
