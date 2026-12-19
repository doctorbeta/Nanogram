package org.telegram.saragram;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

public final class SaragramConfig {

    private static final String PREFS_NAME = "saragram_config";

    public static final int JALALI_AUTO_PERSIAN = 0;
    public static final int JALALI_ALWAYS_ON = 1;
    public static final int JALALI_OFF = 2;

    public static final int PROXY_MODE_SMART = 0;
    public static final int PROXY_MODE_ALWAYS = 1;
    public static final int PROXY_MODE_OFF = 2;

    public static final int FONT_DEFAULT = 0;
    public static final int FONT_SYSTEM = 1;
    public static final int FONT_VAZIRMATN = 2;
    public static final int FONT_SAHEL = 3;
    public static final int FONT_ESTEDAD = 4;
    public static final int FONT_SHABNAM = 5;
    public static final int FONT_CUSTOM = 6;
    public static final int FONT_NASTALIQ = 7;
    public static final int FONT_GULZAR = 8;
    public static final int FONT_LALEZAR = 9;
    public static final int FONT_MARHEY = 10;
    public static final int FONT_AMIRI = 11;
    public static final int FONT_POPPINS = 12;
    public static final int FONT_PLAYFAIR = 13;
    public static final int FONT_DANCING = 14;

    public static final int DOUBLE_TAP_REACTION = 0;
    public static final int DOUBLE_TAP_REPLY = 1;
    public static final int DOUBLE_TAP_COPY = 2;
    public static final int DOUBLE_TAP_FORWARD = 3;
    public static final int DOUBLE_TAP_SAVE = 4;
    public static final int DOUBLE_TAP_NONE = 5;

    public static final int VOICE_CH_AUTO = 0;
    public static final int VOICE_CH_STEREO = 1;
    public static final int VOICE_CH_MONO = 2;

    public static final int VOICE_OUT_AUTO = 0;
    public static final int VOICE_OUT_SPEAKER = 1;
    public static final int VOICE_OUT_EARPIECE = 2;

    public static final int AUTO_SIG_OFF = 0;
    public static final int AUTO_SIG_CHANNELS = 1;
    public static final int AUTO_SIG_ALL = 2;

    public static final int EQ_OFF = 0;
    public static final int EQ_VOICE_CLARITY = 1;
    public static final int EQ_BASS = 2;
    public static final int EQ_MUSIC = 3;
    public static final int EQ_TREBLE = 4;
    public static final int EQ_CUSTOM = 5;

    public static final int QUICK_ACTION_OFF = 0;
    public static final int QUICK_ACTION_GHOST = 1;
    public static final int QUICK_ACTION_VOICE_CHANGER = 2;
    public static final int QUICK_ACTION_BOOKMARKS = 3;
    public static final int QUICK_ACTION_SAVED = 4;
    public static final int QUICK_ACTION_QUICK_REPLIES = 5;
    public static final int QUICK_ACTION_AUTO_READ = 6;

    public static final int FONT_WEIGHT_NORMAL = 0;
    public static final int FONT_WEIGHT_MEDIUM = 1;
    public static final int FONT_WEIGHT_BOLD = 2;

    private static final String KEY_JALALI_MODE = "jalali_mode";
    private static final String KEY_FIX_WRONG_TODAY = "fix_wrong_today";
    private static final String KEY_QUICK_MSG_ACTIONS = "quick_msg_actions";
    private static final String KEY_ANNOUNCE_PINNED = "announce_pinned";
    private static final String KEY_ANNOUNCE_PLAYBACK = "announce_playback";
    private static final String KEY_HIDE_READ_STATUS = "hide_read_status";
    private static final String KEY_HIDE_VIEWS = "hide_views";
    private static final String KEY_HIDE_REACTIONS = "hide_reactions";
    private static final String KEY_COMPACT_CHAT_LIST = "compact_chat_list";
    private static final String KEY_SHOW_FWD_NO_QUOTE = "show_fwd_no_quote";
    private static final String KEY_FWD_NO_QUOTE_DEFAULT = "fwd_no_quote_default";
    private static final String KEY_FWD_HIDE_CAPTION_DEFAULT = "fwd_hide_caption_default";
    private static final String KEY_VOICE_SKIP_SECONDS = "voice_skip_seconds";
    private static final String KEY_EXTENDED_VOICE_SPEEDS = "extended_voice_speeds";
    private static final String KEY_AUTO_CHECK_UPDATES = "auto_check_updates";
    private static final String KEY_LAST_UPDATE_CHECK = "last_update_check";
    private static final String KEY_SKIPPED_UPDATE_TAG = "skipped_update_tag";

    // Auto-proxy & universal power-user settings
    private static final String KEY_PROXY_MODE = "proxy_mode";
    private static final String KEY_PROXY_CUSTOM_URL = "proxy_custom_url";
    private static final String KEY_DISABLE_PROXIMITY = "disable_proximity";
    private static final String KEY_CONFIRM_CALL = "confirm_call";
    private static final String KEY_CONFIRM_STICKER_GIF = "confirm_sticker_gif";
    private static final String KEY_HIDE_PHONE_SETTINGS = "hide_phone_settings";
    private static final String KEY_HIDE_PHONE_PROFILE = "hide_phone_profile";
    private static final String KEY_SHOW_ID_PROFILE = "show_id_profile";
    private static final String KEY_HIDE_STORIES = "hide_stories";
    private static final String KEY_DISABLE_NEXT_CHANNEL = "disable_next_channel";
    private static final String KEY_SHOW_TIME_SECONDS = "show_time_seconds";
    private static final String KEY_USE_SYSTEM_FONT = "use_system_font";

    // Phase 3 customization, fonts & performance
    private static final String KEY_FONT_MODE = "font_mode";
    private static final String KEY_CUSTOM_FONT_NAME = "custom_font_name";
    private static final String KEY_SHOW_NAME_IN_HEADER = "show_name_in_header";
    private static final String KEY_HIDE_FAB = "hide_fab";
    private static final String KEY_DISABLE_SWIPE_ARCHIVE = "disable_swipe_archive";
    private static final String KEY_HIDE_ALL_CHATS_TAB = "hide_all_chats_tab";
    private static final String KEY_DOUBLE_TAP_ACTION = "double_tap_action";
    private static final String KEY_SHOW_JUMP_FIRST_MSG = "show_jump_first_msg";
    private static final String KEY_KEEP_ORIGINAL_FILENAME = "keep_original_filename";
    private static final String KEY_DISABLE_NEXT_VOICE_AUTOPLAY = "disable_next_voice_autoplay";
    private static final String KEY_CONFIRM_VOICE_VIDEO_MSG = "confirm_voice_video_msg";
    private static final String KEY_EXACT_FILE_SIZE = "exact_file_size";
    private static final String KEY_HIDE_CHAT_AVATARS = "hide_chat_avatars";
    private static final String KEY_DISABLE_STICKER_EMOJI_AUTOPLAY = "disable_sticker_emoji_autoplay";
    private static final String KEY_DOWNLOAD_SPEED_BOOST = "download_speed_boost";

    // Phase 4 power features (all default OFF)
    private static final String KEY_MENU_SAVE_CLOUD = "menu_save_cloud";
    private static final String KEY_MENU_REPEAT_MSG = "menu_repeat_msg";
    private static final String KEY_MENU_MSG_DETAILS = "menu_msg_details";
    private static final String KEY_SHOW_DC_PROFILE = "show_dc_profile";
    private static final String KEY_CONFIRM_EXIT_APP = "confirm_exit_app";
    private static final String KEY_DISABLE_FOLDER_SWIPE = "disable_folder_swipe";
    private static final String KEY_HIDE_CHANNEL_BOTTOM_BAR = "hide_channel_bottom_bar";
    private static final String KEY_OPEN_LINKS_EXTERNAL = "open_links_external";
    private static final String KEY_CLEAN_TRACKING_LINKS = "clean_tracking_links";
    private static final String KEY_REAR_CAMERA_ROUND_VIDEO = "rear_camera_round_video";
    private static final String KEY_DONT_PAUSE_MUSIC_VIDEO = "dont_pause_music_video";
    private static final String KEY_HIDE_CHAT_GIFT_BUTTON = "hide_chat_gift_button";

    // Phase 5 pro features (10 feature toggles default OFF; voice changer mode defaults NORMAL)
    private static final String KEY_SHOW_GOOGLE_TRANSLATE = "show_google_translate";
    private static final String KEY_UPLOAD_SPEED_BOOST = "upload_speed_boost";
    private static final String KEY_SHOW_DIRECT_PHONE_CHAT = "show_direct_phone_chat";
    private static final String KEY_SHOW_DELETE_MY_MSGS = "show_delete_my_msgs";
    private static final String KEY_SHOW_USER_MSGS_FILTER = "show_user_msgs_filter";
    private static final String KEY_SHOW_ACCOUNT_AGE = "show_account_age";
    private static final String KEY_SHOW_MARK_ALL_READ = "show_mark_all_read";
    private static final String KEY_HIDE_CHANNEL_SHARE_BTN = "hide_channel_share_btn";
    private static final String KEY_DISABLE_HEAVY_BLUR = "disable_heavy_blur";
    private static final String KEY_VOICE_CHANGER_MODE = "voice_changer_mode";
    private static final String KEY_SHOW_VOICE_CHANGER_MENU = "show_voice_changer_menu";

    // Phase 6 studio voice quality & 20 new features
    private static final String KEY_VOICE_QUALITY_MODE = "voice_quality_mode";
    private static final String KEY_CLEAN_MIC_SOURCE = "clean_mic_source";
    private static final String KEY_VOICE_NOISE_SUPPRESSION = "voice_noise_suppression";
    private static final String KEY_USE_LEGACY_VOICE_RECORDER = "use_legacy_voice_recorder";

    private static final String KEY_SHOW_MENTION_ALL = "show_mention_all";
    private static final String KEY_ENABLE_PROFILE_NOTES = "enable_profile_notes";
    private static final String KEY_REMEMBER_VIDEO_SPEED = "remember_video_speed";
    private static final String KEY_SAVED_VIDEO_SPEED = "saved_video_speed";
    private static final String KEY_VIDEO_SWIPE_GESTURES = "video_swipe_gestures";
    private static final String KEY_DISABLE_SWIPE_REPLY = "disable_swipe_reply";
    private static final String KEY_DISABLE_HAPTIC = "disable_haptic";
    private static final String KEY_SHOW_JUMP_MSG_ID = "show_jump_msg_id";
    private static final String KEY_HIDE_JOIN_LEAVE_MSGS = "hide_join_leave_msgs";
    private static final String KEY_SHOW_SAVE_VOICE_DOWNLOADS = "show_save_voice_downloads";
    private static final String KEY_HIDE_KEYBOARD_ON_SCROLL = "hide_keyboard_on_scroll";
    private static final String KEY_CONFIRM_EXTERNAL_LINKS = "confirm_external_links";
    private static final String KEY_UNLIMITED_PHOTO_ZOOM = "unlimited_photo_zoom";
    private static final String KEY_SHOW_WEEKDAY_DATES = "show_weekday_dates";
    private static final String KEY_ALWAYS_SHOW_PROXY_ICON = "always_show_proxy_icon";
    private static final String KEY_STICKER_SIZE_MODE = "sticker_size_mode";
    private static final String KEY_DISABLE_BIG_EMOJIS = "disable_big_emojis";
    private static final String KEY_HIDE_SIMILAR_CHANNELS = "hide_similar_channels";
    private static final String KEY_DISABLE_VIDEO_GIF_AUTOPLAY = "disable_video_gif_autoplay";

    // Phase 7 audio stereo/sample rate, progress %, privacy/ghost/anti-delete, accessibility & 19 pro features
    private static final String KEY_VOICE_CHANNEL_MODE = "voice_channel_mode";
    private static final String KEY_VOICE_SAMPLE_RATE = "voice_sample_rate";
    private static final String KEY_VOICE_VOLUME_BOOST = "voice_volume_boost";
    private static final String KEY_VOICE_OUTPUT_MODE = "voice_output_mode";
    private static final String KEY_SHOW_PROGRESS_PERCENT = "show_progress_percent";

    private static final String KEY_HIDE_CHAT_APPEARANCE = "hide_chat_appearance";
    private static final String KEY_EXACT_COUNTS = "exact_counts";
    private static final String KEY_HIDE_SEND_AS_BTN = "hide_send_as_btn";
    private static final String KEY_HIDE_AI_EDITOR_BTN = "hide_ai_editor_btn";
    private static final String KEY_HIDE_RICH_EDITOR_BTN = "hide_rich_editor_btn";
    private static final String KEY_HIDE_PINNED_MSG = "hide_pinned_msg";
    private static final String KEY_CUSTOM_DOWNLOAD_URI = "custom_download_uri";
    private static final String KEY_CUSTOM_DOWNLOAD_LABEL = "custom_download_label";
    private static final String KEY_SHOW_ACCOUNT_SWITCHER = "show_account_switcher";

    private static final String KEY_GHOST_DONT_READ = "ghost_dont_read";
    private static final String KEY_GHOST_DONT_TYPE = "ghost_dont_type";
    private static final String KEY_GHOST_STAY_OFFLINE = "ghost_stay_offline";
    private static final String KEY_GHOST_READ_ON_SEND = "ghost_read_on_send";
    private static final String KEY_ANTI_DELETE_ENABLED = "anti_delete_enabled";
    private static final String KEY_SAVE_EDIT_HISTORY = "save_edit_history";
    private static final String KEY_HIDE_PROXY_SPONSOR = "hide_proxy_sponsor";
    private static final String KEY_DISABLE_ADS = "disable_ads";

    private static final String KEY_AUTO_SPLIT_LONG_MSGS = "auto_split_long_msgs";
    private static final String KEY_SHOW_OUTGOING_TRANSLATE = "show_outgoing_translate";
    private static final String KEY_OUTGOING_TRANSLATE_TARGET = "outgoing_translate_target";
    private static final String KEY_ENABLE_INLINE_CALC = "enable_inline_calc";
    private static final String KEY_SHOW_TEXT_TOOLS = "show_text_tools";
    private static final String KEY_SHOW_BOOKMARKS = "show_bookmarks";
    private static final String KEY_DISABLE_SEARCH_HISTORY = "disable_search_history";
    private static final String KEY_HIDE_MENU_WALLET = "hide_menu_wallet";
    private static final String KEY_HIDE_MENU_PREMIUM = "hide_menu_premium";
    private static final String KEY_HIDE_MENU_CALLS = "hide_menu_calls";
    private static final String KEY_HIDE_MENU_CONTACTS = "hide_menu_contacts";
    private static final String KEY_HIDE_MENU_SAVED = "hide_menu_saved";
    private static final String KEY_HIDE_MENU_ARCHIVED = "hide_menu_archived";
    private static final String KEY_HIDE_MENU_STORIES = "hide_menu_stories";
    private static final String KEY_LOCAL_CHAT_LOCK = "local_chat_lock";
    private static final String KEY_STRIP_PHOTO_EXIF = "strip_photo_exif";
    private static final String KEY_HIDE_VISUAL_REACTIONS = "hide_visual_reactions";
    private static final String KEY_READING_POS_MEMORY = "reading_pos_memory";
    private static final String KEY_SHOW_QR_GENERATOR = "show_qr_generator";
    private static final String KEY_DISABLE_CLOUD_DRAFTS = "disable_cloud_drafts";
    private static final String KEY_SHOW_UNREAD_HEADER = "show_unread_header";
    private static final String KEY_SHOW_PROXY_PING_HEADER = "show_proxy_ping_header";

    // Phase 8 world-class expansion
    private static final String KEY_CHAT_LOCK_BIOMETRIC = "chat_lock_biometric";
    private static final String KEY_EXTENDED_MSG_SELECTION = "extended_msg_selection";
    private static final String KEY_LOCAL_GIFS_ENABLED = "local_gifs_enabled";
    private static final String KEY_SCREENSHOT_ALERT = "screenshot_alert";
    private static final String KEY_NO_FORWARDS_SHORTCUT = "no_forwards_shortcut";

    private static final String KEY_SHOW_QUICK_REPLIES = "show_quick_replies";
    private static final String KEY_AUTO_SIG_MODE = "auto_sig_mode";
    private static final String KEY_AUTO_SIG_TEXT = "auto_sig_text";
    private static final String KEY_SHOW_MULTI_SEND = "show_multi_send";
    private static final String KEY_SHOW_QUICK_FORMAT = "show_quick_format";
    private static final String KEY_SHOW_EDIT_TIME_JUMP_ORIG = "show_edit_time_jump_orig";

    private static final String KEY_SHOW_TRANSFER_SPEED = "show_transfer_speed";
    private static final String KEY_EQUALIZER_PRESET = "equalizer_preset";
    private static final String KEY_EQUALIZER_CUSTOM_BANDS = "equalizer_custom_bands";
    private static final String KEY_PRECISION_SPEEDS = "precision_speeds";
    private static final String KEY_HEADSET_AUTO_PAUSE = "headset_auto_pause";
    private static final String KEY_EXPORT_VOICE_CUSTOM_NAME = "export_voice_custom_name";

    private static final String KEY_HIDDEN_CHATS_ENABLED = "hidden_chats_enabled";
    private static final String KEY_HIDE_LOCKED_NOTIF_PREVIEW = "hide_locked_notif_preview";
    private static final String KEY_SCREEN_SECURITY_FLAG = "screen_security_flag";
    private static final String KEY_CONTACT_CHANGE_TRACKER = "contact_change_tracker";

    private static final String KEY_MESSAGE_REMINDER_ENABLED = "message_reminder_enabled";
    private static final String KEY_JALALI_DATE_JUMP = "jalali_date_jump";
    private static final String KEY_ENTITY_EXTRACTOR = "entity_extractor";
    private static final String KEY_SMART_QUICK_TABS = "smart_quick_tabs";
    private static final String KEY_CHAT_ANALYTICS = "chat_analytics";

    private static final String KEY_AMOLED_PITCH_BLACK = "amoled_pitch_black";
    private static final String KEY_CUSTOM_HEADER_TITLE = "custom_header_title";
    private static final String KEY_COMPACT_DIALOG_LIST = "compact_dialog_list";
    private static final String KEY_CHAT_QUICK_ACTION = "chat_quick_action";
    private static final String KEY_FONT_WEIGHT_MODE = "font_weight_mode";

    private static final String KEY_TALKBACK_NOISE_CLEANER = "talkback_noise_cleaner";
    private static final String KEY_AUTO_READ_INCOMING = "auto_read_incoming";
    private static final String KEY_SMART_CHAT_STATUS = "smart_chat_status";
    private static final String KEY_CHAT_EXPORTER = "chat_exporter";

    // Phase 9 proxy sources, timed media privacy, anti-delete visual customization & call scheduling
    private static final String KEY_PROXY_TG_CHANNELS = "proxy_tg_channels";
    private static final String KEY_PROXY_USE_TG_CHANNELS = "proxy_use_tg_channels";
    private static final String KEY_SAVE_TIMED_MEDIA = "save_timed_media";
    private static final String KEY_ALLOW_TIMED_SCREENSHOT = "allow_timed_screenshot";
    private static final String KEY_ALLOW_RESTRICTED_CONTENT = "allow_restricted_content";
    private static final String KEY_ANTIDELETE_STYLE_ENABLED = "antidelete_style_enabled";
    private static final String KEY_ANTIDELETE_OPACITY = "antidelete_opacity";
    private static final String KEY_ANTIDELETE_TAG_COLOR = "antidelete_tag_color";
    private static final String KEY_ANTIDELETE_BUBBLE_TINT = "antidelete_bubble_tint";
    private static final String KEY_ANTIDELETE_BUBBLE_TINT_ALPHA = "antidelete_bubble_tint_alpha";
    private static final String KEY_ANTIDELETE_CUSTOM_TAG = "antidelete_custom_tag";
    private static final String KEY_ANTIDELETE_STRIKETHROUGH = "antidelete_strikethrough";
    private static final String KEY_CALL_SCHEDULER_ENABLED = "call_scheduler_enabled";

    public static final String DEFAULT_PROXY_TG_CHANNELS = "ProxyMTProto,MTP_roto,iMTProto,iran_proxi,iRoProxy,darkproxy,TelMTProto";

    private static volatile SharedPreferences prefs;

    // Incremented when TalkBack formatting toggles change so cached message accessibility text invalidates immediately.
    private static volatile int accessibilityVersion = 1;

    private SaragramConfig() {
    }

    private static SharedPreferences getPrefs() {
        if (prefs == null) {
            synchronized (SaragramConfig.class) {
                if (prefs == null && ApplicationLoader.applicationContext != null) {
                    prefs = ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
        return prefs;
    }

    public static int getAccessibilityVersion() {
        return accessibilityVersion;
    }

    public static void bumpAccessibilityVersion() {
        accessibilityVersion++;
    }

    // --- Persian Calendar ---

    public static int getJalaliMode() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_JALALI_MODE, JALALI_AUTO_PERSIAN) : JALALI_AUTO_PERSIAN;
    }

    public static void setJalaliMode(int mode) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_JALALI_MODE, mode).apply();
        }
        bumpAccessibilityVersion();
    }

    public static boolean isJalaliEnabled() {
        int mode = getJalaliMode();
        if (mode == JALALI_ALWAYS_ON) {
            return true;
        }
        if (mode == JALALI_OFF) {
            return false;
        }
        return SaragramStrings.isPersian();
    }

    // --- Smart Auto-Proxy ---

    public static int getProxyMode() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_PROXY_MODE, PROXY_MODE_OFF) : PROXY_MODE_OFF;
    }

    public static boolean hasExplicitProxyModeChoice() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean("proxy_mode_explicit_v211", false);
    }

    public static void setProxyModeInternalDefaultOff() {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_PROXY_MODE, PROXY_MODE_OFF).apply();
        }
    }

    public static void setProxyMode(int mode) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_PROXY_MODE, mode).putBoolean("proxy_mode_explicit_v211", true).apply();
        }
    }

    public static String getCustomProxySourceUrl() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getString(KEY_PROXY_CUSTOM_URL, "") : "";
    }

    public static void setCustomProxySourceUrl(String url) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putString(KEY_PROXY_CUSTOM_URL, url == null ? "" : url.trim()).apply();
        }
    }

    // --- Fonts ---

    public static int getFontMode() {
        SharedPreferences p = getPrefs();
        if (p == null) {
            return FONT_DEFAULT;
        }
        if (p.contains(KEY_FONT_MODE)) {
            return p.getInt(KEY_FONT_MODE, FONT_DEFAULT);
        }
        return p.getBoolean(KEY_USE_SYSTEM_FONT, false) ? FONT_SYSTEM : FONT_DEFAULT;
    }

    public static void setFontMode(int mode) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit()
                    .putInt(KEY_FONT_MODE, mode)
                    .putBoolean(KEY_USE_SYSTEM_FONT, mode == FONT_SYSTEM)
                    .apply();
        }
        SaragramFontManager.invalidateCache();
    }

    public static String getCustomFontName() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getString(KEY_CUSTOM_FONT_NAME, "") : "";
    }

    public static void setCustomFontName(String name) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putString(KEY_CUSTOM_FONT_NAME, name == null ? "" : name.trim()).apply();
        }
    }

    public static boolean isUseSystemFont() {
        return getFontMode() == FONT_SYSTEM;
    }

    public static void setUseSystemFont(boolean value) {
        setFontMode(value ? FONT_SYSTEM : FONT_DEFAULT);
    }

    // --- Universal General, Header & Appearance Settings ---

    public static boolean isHidePhoneInSettings() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_PHONE_SETTINGS, false);
    }

    public static void setHidePhoneInSettings(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_PHONE_SETTINGS, value).apply();
        }
    }

    public static boolean isHidePhoneInProfile() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_PHONE_PROFILE, false);
    }

    public static void setHidePhoneInProfile(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_PHONE_PROFILE, value).apply();
        }
    }

    public static boolean isShowIdInProfile() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_SHOW_ID_PROFILE, true);
    }

    public static void setShowIdInProfile(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_ID_PROFILE, value).apply();
        }
    }

    public static boolean isHideStories() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_STORIES, false);
    }

    public static void setHideStories(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_STORIES, value).apply();
        }
    }

    public static boolean isShowTimeSeconds() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_TIME_SECONDS, false);
    }

    public static void setShowTimeSeconds(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_TIME_SECONDS, value).apply();
        }
        bumpAccessibilityVersion();
    }

    public static boolean isShowNameInHeader() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_NAME_IN_HEADER, false);
    }

    public static void setShowNameInHeader(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_NAME_IN_HEADER, value).apply();
        }
    }

    public static boolean isHideFab() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_FAB, false);
    }

    public static void setHideFab(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_FAB, value).apply();
        }
    }

    public static boolean isDisableSwipeArchive() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_SWIPE_ARCHIVE, false);
    }

    public static void setDisableSwipeArchive(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_SWIPE_ARCHIVE, value).apply();
        }
    }

    public static boolean isHideAllChatsTab() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_ALL_CHATS_TAB, false);
    }

    public static void setHideAllChatsTab(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_ALL_CHATS_TAB, value).apply();
        }
    }

    public static boolean isHideChatAvatars() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_CHAT_AVATARS, false);
    }

    public static void setHideChatAvatars(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_CHAT_AVATARS, value).apply();
        }
    }

    public static boolean isDisableStickerEmojiAutoplay() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_STICKER_EMOJI_AUTOPLAY, false);
    }

    public static void setDisableStickerEmojiAutoplay(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_STICKER_EMOJI_AUTOPLAY, value).apply();
        }
    }

    public static boolean isExactFileSize() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_EXACT_FILE_SIZE, false);
    }

    public static void setExactFileSize(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_EXACT_FILE_SIZE, value).apply();
        }
    }

    // --- Chat, Forward, Media & Performance Settings ---

    public static int getDoubleTapAction() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_DOUBLE_TAP_ACTION, DOUBLE_TAP_REACTION) : DOUBLE_TAP_REACTION;
    }

    public static void setDoubleTapAction(int action) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_DOUBLE_TAP_ACTION, action).apply();
        }
    }

    public static boolean isShowJumpToFirstMessage() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_SHOW_JUMP_FIRST_MSG, true);
    }

    public static void setShowJumpToFirstMessage(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_JUMP_FIRST_MSG, value).apply();
        }
    }

    public static boolean isKeepOriginalFilename() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_KEEP_ORIGINAL_FILENAME, true);
    }

    public static void setKeepOriginalFilename(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_KEEP_ORIGINAL_FILENAME, value).apply();
        }
    }

    public static boolean isDisableNextVoiceAutoplay() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_NEXT_VOICE_AUTOPLAY, false);
    }

    public static void setDisableNextVoiceAutoplay(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_NEXT_VOICE_AUTOPLAY, value).apply();
        }
    }

    public static boolean isConfirmBeforeVoiceVideoMsg() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_CONFIRM_VOICE_VIDEO_MSG, false);
    }

    public static void setConfirmBeforeVoiceVideoMsg(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CONFIRM_VOICE_VIDEO_MSG, value).apply();
        }
    }

    public static boolean isDownloadSpeedBoostEnabled() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_DOWNLOAD_SPEED_BOOST, true);
    }

    public static void setDownloadSpeedBoostEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DOWNLOAD_SPEED_BOOST, value).apply();
        }
    }

    public static boolean isDisableProximitySensor() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_PROXIMITY, false);
    }

    public static void setDisableProximitySensor(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_PROXIMITY, value).apply();
        }
    }

    public static boolean isConfirmBeforeCall() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_CONFIRM_CALL, false);
    }

    public static void setConfirmBeforeCall(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CONFIRM_CALL, value).apply();
        }
    }

    public static boolean isConfirmBeforeStickerGif() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_CONFIRM_STICKER_GIF, false);
    }

    public static void setConfirmBeforeStickerGif(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CONFIRM_STICKER_GIF, value).apply();
        }
    }

    public static boolean isDisableNextChannelSwipe() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_NEXT_CHANNEL, false);
    }

    public static void setDisableNextChannelSwipe(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_NEXT_CHANNEL, value).apply();
        }
    }

    public static boolean showForwardNoQuoteInMenu() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_SHOW_FWD_NO_QUOTE, true);
    }

    public static void setShowForwardNoQuoteInMenu(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_FWD_NO_QUOTE, value).apply();
        }
    }

    public static boolean isForwardNoQuoteDefault() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_FWD_NO_QUOTE_DEFAULT, false);
    }

    public static void setForwardNoQuoteDefault(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_FWD_NO_QUOTE_DEFAULT, value).apply();
        }
    }

    public static boolean isForwardHideCaptionDefault() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_FWD_HIDE_CAPTION_DEFAULT, false);
    }

    public static void setForwardHideCaptionDefault(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_FWD_HIDE_CAPTION_DEFAULT, value).apply();
        }
    }

    public static int getVoiceSkipSeconds() {
        SharedPreferences p = getPrefs();
        int seconds = p != null ? p.getInt(KEY_VOICE_SKIP_SECONDS, 5) : 5;
        if (seconds != 5 && seconds != 10 && seconds != 15) {
            return 5;
        }
        return seconds;
    }

    public static void setVoiceSkipSeconds(int seconds) {
        if (seconds != 5 && seconds != 10 && seconds != 15) {
            seconds = 5;
        }
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_VOICE_SKIP_SECONDS, seconds).apply();
        }
    }

    public static boolean isExtendedVoiceSpeedsEnabled() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_EXTENDED_VOICE_SPEEDS, true);
    }

    public static void setExtendedVoiceSpeedsEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_EXTENDED_VOICE_SPEEDS, value).apply();
        }
    }

    // --- Accessibility Settings ---

    public static boolean isFixWrongTodayEnabled() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_FIX_WRONG_TODAY, true);
    }

    public static void setFixWrongTodayEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_FIX_WRONG_TODAY, value).apply();
        }
        bumpAccessibilityVersion();
    }

    public static boolean isQuickMessageActionsEnabled() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_QUICK_MSG_ACTIONS, true);
    }

    public static void setQuickMessageActionsEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_QUICK_MSG_ACTIONS, value).apply();
        }
        bumpAccessibilityVersion();
    }

    public static boolean isAnnouncePinnedChatsEnabled() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_ANNOUNCE_PINNED, true);
    }

    public static void setAnnouncePinnedChatsEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_ANNOUNCE_PINNED, value).apply();
        }
        bumpAccessibilityVersion();
    }

    public static boolean isAnnouncePlaybackChangesEnabled() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_ANNOUNCE_PLAYBACK, true);
    }

    public static void setAnnouncePlaybackChangesEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_ANNOUNCE_PLAYBACK, value).apply();
        }
    }

    public static boolean isHideReadStatusInMessages() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_READ_STATUS, false);
    }

    public static void setHideReadStatusInMessages(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_READ_STATUS, value).apply();
        }
        bumpAccessibilityVersion();
    }

    public static boolean isHideViewsInMessages() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_VIEWS, false);
    }

    public static void setHideViewsInMessages(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_VIEWS, value).apply();
        }
        bumpAccessibilityVersion();
    }

    public static boolean isHideReactionsInMessages() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_REACTIONS, false);
    }

    public static void setHideReactionsInMessages(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_REACTIONS, value).apply();
        }
        bumpAccessibilityVersion();
    }

    public static boolean isCompactChatListReading() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_COMPACT_CHAT_LIST, false);
    }

    public static void setCompactChatListReading(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_COMPACT_CHAT_LIST, value).apply();
        }
        bumpAccessibilityVersion();
    }

    // --- Auto-Updater ---

    public static boolean isAutoCheckUpdatesEnabled() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_AUTO_CHECK_UPDATES, true);
    }

    public static void setAutoCheckUpdatesEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_AUTO_CHECK_UPDATES, value).apply();
        }
    }

    public static long getLastUpdateCheckTime() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getLong(KEY_LAST_UPDATE_CHECK, 0L) : 0L;
    }

    public static void setLastUpdateCheckTime(long millis) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putLong(KEY_LAST_UPDATE_CHECK, millis).apply();
        }
    }

    public static String getSkippedUpdateTag() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getString(KEY_SKIPPED_UPDATE_TAG, "") : "";
    }

    public static void setSkippedUpdateTag(String tag) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putString(KEY_SKIPPED_UPDATE_TAG, tag == null ? "" : tag).apply();
        }
    }

    // --- Phase 4 Power Features (all default OFF) ---

    public static boolean isShowMenuSaveCloud() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_MENU_SAVE_CLOUD, false);
    }

    public static void setShowMenuSaveCloud(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_MENU_SAVE_CLOUD, value).apply();
        }
    }

    public static boolean isShowMenuRepeatMsg() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_MENU_REPEAT_MSG, false);
    }

    public static void setShowMenuRepeatMsg(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_MENU_REPEAT_MSG, value).apply();
        }
    }

    public static boolean isShowMenuMsgDetails() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_MENU_MSG_DETAILS, false);
    }

    public static void setShowMenuMsgDetails(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_MENU_MSG_DETAILS, value).apply();
        }
    }

    public static boolean isShowDcInProfile() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_DC_PROFILE, false);
    }

    public static void setShowDcInProfile(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_DC_PROFILE, value).apply();
        }
    }

    public static boolean isConfirmExitApp() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_CONFIRM_EXIT_APP, false);
    }

    public static void setConfirmExitApp(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CONFIRM_EXIT_APP, value).apply();
        }
    }

    public static boolean isDisableFolderSwipe() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_FOLDER_SWIPE, false);
    }

    public static void setDisableFolderSwipe(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_FOLDER_SWIPE, value).apply();
        }
    }

    public static boolean isHideChannelBottomBar() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_CHANNEL_BOTTOM_BAR, false);
    }

    public static void setHideChannelBottomBar(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_CHANNEL_BOTTOM_BAR, value).apply();
        }
    }

    public static boolean isOpenLinksExternal() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_OPEN_LINKS_EXTERNAL, false);
    }

    public static void setOpenLinksExternal(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_OPEN_LINKS_EXTERNAL, value).apply();
        }
    }

    public static boolean isCleanTrackingLinks() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_CLEAN_TRACKING_LINKS, false);
    }

    public static void setCleanTrackingLinks(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CLEAN_TRACKING_LINKS, value).apply();
        }
    }

    public static boolean isRearCameraRoundVideo() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_REAR_CAMERA_ROUND_VIDEO, false);
    }

    public static void setRearCameraRoundVideo(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_REAR_CAMERA_ROUND_VIDEO, value).apply();
        }
    }

    public static boolean isDontPauseMusicOnVideo() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DONT_PAUSE_MUSIC_VIDEO, false);
    }

    public static void setDontPauseMusicOnVideo(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DONT_PAUSE_MUSIC_VIDEO, value).apply();
        }
    }

    public static boolean isHideChatGiftButton() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_CHAT_GIFT_BUTTON, false);
    }

    public static void setHideChatGiftButton(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_CHAT_GIFT_BUTTON, value).apply();
        }
    }

    // --- Phase 5 Pro Features ---

    public static boolean isShowGoogleTranslate() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_GOOGLE_TRANSLATE, false);
    }

    public static void setShowGoogleTranslate(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_GOOGLE_TRANSLATE, value).apply();
        }
    }

    public static boolean isUploadSpeedBoostEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_UPLOAD_SPEED_BOOST, false);
    }

    public static void setUploadSpeedBoostEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_UPLOAD_SPEED_BOOST, value).apply();
        }
    }

    public static boolean isShowDirectChatByPhone() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_DIRECT_PHONE_CHAT, false);
    }

    public static void setShowDirectChatByPhone(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_DIRECT_PHONE_CHAT, value).apply();
        }
    }

    public static boolean isShowDeleteMyMessages() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_DELETE_MY_MSGS, false);
    }

    public static void setShowDeleteMyMessages(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_DELETE_MY_MSGS, value).apply();
        }
    }

    public static boolean isShowUserMessagesFilter() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_USER_MSGS_FILTER, false);
    }

    public static void setShowUserMessagesFilter(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_USER_MSGS_FILTER, value).apply();
        }
    }

    public static boolean isShowAccountAgeInProfile() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_ACCOUNT_AGE, false);
    }

    public static void setShowAccountAgeInProfile(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_ACCOUNT_AGE, value).apply();
        }
    }

    public static boolean isShowMarkAllRead() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_MARK_ALL_READ, false);
    }

    public static void setShowMarkAllRead(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_MARK_ALL_READ, value).apply();
        }
    }

    public static boolean isHideChannelShareButton() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_CHANNEL_SHARE_BTN, false);
    }

    public static void setHideChannelShareButton(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_CHANNEL_SHARE_BTN, value).apply();
        }
    }

    public static boolean isDisableHeavyBlur() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_HEAVY_BLUR, false);
    }

    public static void setDisableHeavyBlur(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_HEAVY_BLUR, value).apply();
        }
    }

    public static int getVoiceChangerMode() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_VOICE_CHANGER_MODE, SaragramVoiceChanger.MODE_NORMAL) : SaragramVoiceChanger.MODE_NORMAL;
    }

    public static void setVoiceChangerMode(int mode) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_VOICE_CHANGER_MODE, mode).apply();
        }
    }

    public static boolean isShowVoiceChangerInMenu() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_SHOW_VOICE_CHANGER_MENU, true);
    }

    public static void setShowVoiceChangerInMenu(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_VOICE_CHANGER_MENU, value).apply();
        }
    }

    // --- Phase 6 Studio Voice Quality (Studio 96kbps + Clean Mic default ON; RNNoise default OFF) ---

    public static int getVoiceQualityMode() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_VOICE_QUALITY_MODE, SaragramVoiceQuality.QUALITY_STUDIO) : SaragramVoiceQuality.QUALITY_STUDIO;
    }

    public static void setVoiceQualityMode(int mode) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_VOICE_QUALITY_MODE, mode).apply();
        }
        SaragramVoiceQuality.syncNative();
    }

    public static boolean isCleanMicSource() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_CLEAN_MIC_SOURCE, true);
    }

    public static void setCleanMicSource(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CLEAN_MIC_SOURCE, value).apply();
        }
    }

    public static boolean isVoiceNoiseSuppression() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_VOICE_NOISE_SUPPRESSION, false);
    }

    public static void setVoiceNoiseSuppression(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_VOICE_NOISE_SUPPRESSION, value).apply();
        }
    }

    public static boolean isUseLegacyVoiceRecorder() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_USE_LEGACY_VOICE_RECORDER, false);
    }

    public static void setUseLegacyVoiceRecorder(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_USE_LEGACY_VOICE_RECORDER, value).apply();
        }
    }

    // --- Phase 6 Power Features (all strictly default OFF / Normal) ---

    public static boolean isShowMentionAll() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_MENTION_ALL, false);
    }

    public static void setShowMentionAll(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_MENTION_ALL, value).apply();
        }
    }

    public static boolean isEnableProfileNotes() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_ENABLE_PROFILE_NOTES, false);
    }

    public static void setEnableProfileNotes(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_ENABLE_PROFILE_NOTES, value).apply();
        }
    }

    public static boolean isRememberVideoSpeed() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_REMEMBER_VIDEO_SPEED, false);
    }

    public static void setRememberVideoSpeed(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_REMEMBER_VIDEO_SPEED, value).apply();
        }
    }

    public static float getSavedVideoSpeed() {
        SharedPreferences p = getPrefs();
        float s = p != null ? p.getFloat(KEY_SAVED_VIDEO_SPEED, 1.0f) : 1.0f;
        return (s >= 0.25f && s <= 2.5f) ? s : 1.0f;
    }

    public static void setSavedVideoSpeed(float speed) {
        SharedPreferences p = getPrefs();
        if (p != null && speed >= 0.25f && speed <= 2.5f) {
            p.edit().putFloat(KEY_SAVED_VIDEO_SPEED, speed).apply();
        }
    }

    public static boolean isVideoSwipeGestures() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_VIDEO_SWIPE_GESTURES, false);
    }

    public static void setVideoSwipeGestures(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_VIDEO_SWIPE_GESTURES, value).apply();
        }
    }

    public static boolean isDisableSwipeToReply() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_SWIPE_REPLY, false);
    }

    public static void setDisableSwipeToReply(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_SWIPE_REPLY, value).apply();
        }
    }

    public static boolean isDisableHapticFeedback() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_HAPTIC, false);
    }

    public static void setDisableHapticFeedback(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_HAPTIC, value).apply();
        }
    }

    public static boolean isShowJumpToMessageId() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_JUMP_MSG_ID, false);
    }

    public static void setShowJumpToMessageId(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_JUMP_MSG_ID, value).apply();
        }
    }

    public static boolean isHideJoinLeaveMessages() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_JOIN_LEAVE_MSGS, false);
    }

    public static void setHideJoinLeaveMessages(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_JOIN_LEAVE_MSGS, value).apply();
        }
    }

    public static boolean isShowSaveVoiceDownloads() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_SAVE_VOICE_DOWNLOADS, false);
    }

    public static void setShowSaveVoiceDownloads(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_SAVE_VOICE_DOWNLOADS, value).apply();
        }
    }

    public static boolean isHideKeyboardOnScroll() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_KEYBOARD_ON_SCROLL, false);
    }

    public static void setHideKeyboardOnScroll(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_KEYBOARD_ON_SCROLL, value).apply();
        }
    }

    public static boolean isConfirmExternalLinks() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_CONFIRM_EXTERNAL_LINKS, false);
    }

    public static void setConfirmExternalLinks(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CONFIRM_EXTERNAL_LINKS, value).apply();
        }
    }

    public static boolean isUnlimitedPhotoZoom() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_UNLIMITED_PHOTO_ZOOM, false);
    }

    public static void setUnlimitedPhotoZoom(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_UNLIMITED_PHOTO_ZOOM, value).apply();
        }
    }

    public static boolean isShowWeekdayInDates() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_WEEKDAY_DATES, false);
    }

    public static void setShowWeekdayInDates(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_WEEKDAY_DATES, value).apply();
        }
    }

    public static boolean isAlwaysShowProxyIcon() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_ALWAYS_SHOW_PROXY_ICON, false);
    }

    public static void setAlwaysShowProxyIcon(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_ALWAYS_SHOW_PROXY_ICON, value).apply();
        }
    }

    public static int getStickerSizeMode() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_STICKER_SIZE_MODE, 0) : 0;
    }

    public static void setStickerSizeMode(int mode) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_STICKER_SIZE_MODE, mode).apply();
        }
    }

    public static float getStickerScaleFactor() {
        switch (getStickerSizeMode()) {
            case 1:
                return 0.78f;
            case 2:
                return 0.60f;
            default:
                return 1.0f;
        }
    }

    public static boolean isDisableBigEmojis() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_BIG_EMOJIS, false);
    }

    public static void setDisableBigEmojis(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_BIG_EMOJIS, value).apply();
        }
    }

    public static boolean isHideSimilarChannels() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_SIMILAR_CHANNELS, false);
    }

    public static void setHideSimilarChannels(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_SIMILAR_CHANNELS, value).apply();
        }
    }

    public static boolean isDisableVideoGifAutoplay() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_VIDEO_GIF_AUTOPLAY, false);
    }

    public static void setDisableVideoGifAutoplay(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_VIDEO_GIF_AUTOPLAY, value).apply();
        }
    }

    // --- Phase 7 Audio & Playback ---

    public static int getVoiceChannelMode() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_VOICE_CHANNEL_MODE, VOICE_CH_AUTO) : VOICE_CH_AUTO;
    }

    public static void setVoiceChannelMode(int mode) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_VOICE_CHANNEL_MODE, mode).apply();
        }
    }

    public static int getVoiceSampleRate() {
        SharedPreferences p = getPrefs();
        int sr = p != null ? p.getInt(KEY_VOICE_SAMPLE_RATE, 48000) : 48000;
        if (sr != 16000 && sr != 24000 && sr != 48000) {
            return 48000;
        }
        return sr;
    }

    public static void setVoiceSampleRate(int sampleRate) {
        if (sampleRate != 16000 && sampleRate != 24000 && sampleRate != 48000) {
            sampleRate = 48000;
        }
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_VOICE_SAMPLE_RATE, sampleRate).apply();
        }
    }

    public static boolean isVoiceVolumeBoost() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_VOICE_VOLUME_BOOST, false);
    }

    public static void setVoiceVolumeBoost(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_VOICE_VOLUME_BOOST, value).apply();
        }
    }

    public static int getVoiceOutputMode() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_VOICE_OUTPUT_MODE, VOICE_OUT_AUTO) : VOICE_OUT_AUTO;
    }

    public static void setVoiceOutputMode(int mode) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_VOICE_OUTPUT_MODE, mode).apply();
        }
    }

    public static boolean isShowProgressPercent() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_SHOW_PROGRESS_PERCENT, true);
    }

    public static void setShowProgressPercent(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_PROGRESS_PERCENT, value).apply();
        }
        bumpAccessibilityVersion();
    }

    // --- Phase 7 Accessibility, Composer & Custom Folder (all default OFF) ---

    public static boolean isHideChatAppearance() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_CHAT_APPEARANCE, false);
    }

    public static void setHideChatAppearance(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_CHAT_APPEARANCE, value).apply();
        }
        bumpAccessibilityVersion();
    }

    public static boolean isExactCounts() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_EXACT_COUNTS, false);
    }

    public static void setExactCounts(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_EXACT_COUNTS, value).apply();
        }
        bumpAccessibilityVersion();
    }

    public static boolean isHideSendAsButton() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_SEND_AS_BTN, false);
    }

    public static void setHideSendAsButton(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_SEND_AS_BTN, value).apply();
        }
    }

    public static boolean isHideAiEditorButton() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_AI_EDITOR_BTN, false);
    }

    public static void setHideAiEditorButton(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_AI_EDITOR_BTN, value).apply();
        }
    }

    public static boolean isHideRichEditorButton() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_RICH_EDITOR_BTN, false);
    }

    public static void setHideRichEditorButton(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_RICH_EDITOR_BTN, value).apply();
        }
    }

    public static boolean isHidePinnedMessage() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_PINNED_MSG, false);
    }

    public static void setHidePinnedMessage(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_PINNED_MSG, value).apply();
        }
    }

    public static String getCustomDownloadDirUri() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getString(KEY_CUSTOM_DOWNLOAD_URI, "") : "";
    }

    public static String getCustomDownloadDirLabel() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getString(KEY_CUSTOM_DOWNLOAD_LABEL, "") : "";
    }

    public static void setCustomDownloadDir(String uri, String label) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit()
                    .putString(KEY_CUSTOM_DOWNLOAD_URI, uri == null ? "" : uri)
                    .putString(KEY_CUSTOM_DOWNLOAD_LABEL, label == null ? "" : label)
                    .apply();
        }
    }

    public static boolean isShowAccountSwitcherBtn() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_ACCOUNT_SWITCHER, false);
    }

    public static void setShowAccountSwitcherBtn(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_ACCOUNT_SWITCHER, value).apply();
        }
    }

    // --- Phase 7 Ghost Mode, Anti-Delete, Edit History, Sponsor & Ads (ALL default OFF) ---

    public static boolean isGhostDontRead() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_GHOST_DONT_READ, false);
    }

    public static void setGhostDontRead(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_GHOST_DONT_READ, value).apply();
        }
    }

    public static boolean isGhostDontType() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_GHOST_DONT_TYPE, false);
    }

    public static void setGhostDontType(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_GHOST_DONT_TYPE, value).apply();
        }
    }

    public static boolean isGhostStayOffline() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_GHOST_STAY_OFFLINE, false);
    }

    public static void setGhostStayOffline(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_GHOST_STAY_OFFLINE, value).apply();
        }
    }

    public static boolean isGhostReadOnSend() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_GHOST_READ_ON_SEND, true);
    }

    public static void setGhostReadOnSend(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_GHOST_READ_ON_SEND, value).apply();
        }
    }

    public static boolean isAnyGhostActive() {
        return isGhostDontRead() || isGhostDontType() || isGhostStayOffline();
    }

    public static boolean isAntiDeleteEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_ANTI_DELETE_ENABLED, false);
    }

    public static void setAntiDeleteEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_ANTI_DELETE_ENABLED, value).apply();
        }
    }

    public static boolean isSaveEditHistoryEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SAVE_EDIT_HISTORY, false);
    }

    public static void setSaveEditHistoryEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SAVE_EDIT_HISTORY, value).apply();
        }
    }

    public static boolean isHideProxySponsor() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_PROXY_SPONSOR, false);
    }

    public static void setHideProxySponsor(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_PROXY_SPONSOR, value).apply();
        }
    }

    public static boolean isDisableAds() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_ADS, false);
    }

    public static void setDisableAds(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_ADS, value).apply();
        }
    }

    // --- Phase 7 Pro Tools (ALL default OFF) ---

    public static boolean isAutoSplitLongMessages() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_AUTO_SPLIT_LONG_MSGS, false);
    }

    public static void setAutoSplitLongMessages(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_AUTO_SPLIT_LONG_MSGS, value).apply();
        }
    }

    public static boolean isShowOutgoingTranslate() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_OUTGOING_TRANSLATE, false);
    }

    public static void setShowOutgoingTranslate(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_OUTGOING_TRANSLATE, value).apply();
        }
    }

    public static String getOutgoingTranslateTarget() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getString(KEY_OUTGOING_TRANSLATE_TARGET, "en") : "en";
    }

    public static void setOutgoingTranslateTarget(String lang) {
        SharedPreferences p = getPrefs();
        if (p != null && lang != null && !lang.isEmpty()) {
            p.edit().putString(KEY_OUTGOING_TRANSLATE_TARGET, lang).apply();
        }
    }

    public static boolean isEnableInlineCalculator() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_ENABLE_INLINE_CALC, false);
    }

    public static void setEnableInlineCalculator(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_ENABLE_INLINE_CALC, value).apply();
        }
    }

    public static boolean isShowTextTools() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_TEXT_TOOLS, false);
    }

    public static void setShowTextTools(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_TEXT_TOOLS, value).apply();
        }
    }

    public static boolean isShowBookmarksFeature() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_BOOKMARKS, false);
    }

    public static void setShowBookmarksFeature(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_BOOKMARKS, value).apply();
        }
    }

    public static boolean isDisableSaveSearchHistory() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_SEARCH_HISTORY, false);
    }

    public static void setDisableSaveSearchHistory(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_SEARCH_HISTORY, value).apply();
        }
    }

    public static boolean isHideMenuWallet() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_MENU_WALLET, false);
    }

    public static void setHideMenuWallet(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_MENU_WALLET, value).apply();
        }
    }

    public static boolean isHideMenuPremium() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_MENU_PREMIUM, false);
    }

    public static void setHideMenuPremium(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_MENU_PREMIUM, value).apply();
        }
    }

    public static boolean isHideMenuCalls() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_MENU_CALLS, false);
    }

    public static void setHideMenuCalls(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_MENU_CALLS, value).apply();
        }
    }

    public static boolean isHideMenuContacts() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_MENU_CONTACTS, false);
    }

    public static void setHideMenuContacts(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_MENU_CONTACTS, value).apply();
        }
    }

    public static boolean isHideMenuSaved() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_MENU_SAVED, false);
    }

    public static void setHideMenuSaved(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_MENU_SAVED, value).apply();
        }
    }

    public static boolean isHideMenuArchived() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_MENU_ARCHIVED, false);
    }

    public static void setHideMenuArchived(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_MENU_ARCHIVED, value).apply();
        }
    }

    public static boolean isHideMenuStories() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_MENU_STORIES, false);
    }

    public static void setHideMenuStories(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_MENU_STORIES, value).apply();
        }
    }

    public static boolean isLocalChatLockEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_LOCAL_CHAT_LOCK, false);
    }

    public static void setLocalChatLockEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_LOCAL_CHAT_LOCK, value).apply();
        }
    }

    public static boolean isStripPhotoExif() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_STRIP_PHOTO_EXIF, false);
    }

    public static void setStripPhotoExif(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_STRIP_PHOTO_EXIF, value).apply();
        }
    }

    public static boolean isHideVisualReactions() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_VISUAL_REACTIONS, false);
    }

    public static void setHideVisualReactions(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_VISUAL_REACTIONS, value).apply();
        }
    }

    public static boolean isEnableReadingPositionMemory() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_READING_POS_MEMORY, false);
    }

    public static void setEnableReadingPositionMemory(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_READING_POS_MEMORY, value).apply();
        }
    }

    public static boolean isShowQrGenerator() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_QR_GENERATOR, false);
    }

    public static void setShowQrGenerator(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_QR_GENERATOR, value).apply();
        }
    }

    public static boolean isDisableCloudDrafts() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_DISABLE_CLOUD_DRAFTS, false);
    }

    public static void setDisableCloudDrafts(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DISABLE_CLOUD_DRAFTS, value).apply();
        }
    }

    public static boolean isShowUnreadInHeader() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_UNREAD_HEADER, false);
    }

    public static void setShowUnreadInHeader(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_UNREAD_HEADER, value).apply();
        }
    }

    public static boolean isShowProxyPingInHeader() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_PROXY_PING_HEADER, false);
    }

    public static void setShowProxyPingInHeader(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_PROXY_PING_HEADER, value).apply();
        }
    }

    // --- Phase 8 Settings ---

    public static boolean isChatLockBiometricEnabled() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_CHAT_LOCK_BIOMETRIC, true);
    }

    public static void setChatLockBiometricEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CHAT_LOCK_BIOMETRIC, value).apply();
        }
    }

    public static boolean isExtendedMessageSelection() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_EXTENDED_MSG_SELECTION, true);
    }

    public static void setExtendedMessageSelection(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_EXTENDED_MSG_SELECTION, value).apply();
        }
    }

    public static boolean isLocalGifsEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_LOCAL_GIFS_ENABLED, false);
    }

    public static void setLocalGifsEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_LOCAL_GIFS_ENABLED, value).apply();
        }
    }

    public static boolean isScreenshotAlertEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SCREENSHOT_ALERT, false);
    }

    public static void setScreenshotAlertEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SCREENSHOT_ALERT, value).apply();
        }
    }

    public static boolean isNoForwardsShortcutEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_NO_FORWARDS_SHORTCUT, false);
    }

    public static void setNoForwardsShortcutEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_NO_FORWARDS_SHORTCUT, value).apply();
        }
    }

    public static boolean isShowQuickReplies() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_QUICK_REPLIES, false);
    }

    public static void setShowQuickReplies(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_QUICK_REPLIES, value).apply();
        }
    }

    public static int getAutoSignatureMode() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_AUTO_SIG_MODE, AUTO_SIG_OFF) : AUTO_SIG_OFF;
    }

    public static void setAutoSignatureMode(int mode) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_AUTO_SIG_MODE, mode).apply();
        }
    }

    public static String getAutoSignatureText() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getString(KEY_AUTO_SIG_TEXT, "") : "";
    }

    public static void setAutoSignatureText(String text) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putString(KEY_AUTO_SIG_TEXT, text == null ? "" : text).apply();
        }
    }

    public static boolean isShowMultiSend() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_MULTI_SEND, false);
    }

    public static void setShowMultiSend(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_MULTI_SEND, value).apply();
        }
    }

    public static boolean isShowQuickFormat() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_QUICK_FORMAT, false);
    }

    public static void setShowQuickFormat(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_QUICK_FORMAT, value).apply();
        }
    }

    public static boolean isShowEditTimeAndJumpOriginal() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_EDIT_TIME_JUMP_ORIG, false);
    }

    public static void setShowEditTimeAndJumpOriginal(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_EDIT_TIME_JUMP_ORIG, value).apply();
        }
    }

    public static boolean isShowTransferSpeed() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SHOW_TRANSFER_SPEED, false);
    }

    public static void setShowTransferSpeed(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_TRANSFER_SPEED, value).apply();
        }
    }

    public static int getEqualizerPreset() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_EQUALIZER_PRESET, EQ_OFF) : EQ_OFF;
    }

    public static void setEqualizerPreset(int preset) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_EQUALIZER_PRESET, preset).apply();
        }
    }

    public static String getEqualizerCustomBands() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getString(KEY_EQUALIZER_CUSTOM_BANDS, "0,0,0,0,0") : "0,0,0,0,0";
    }

    public static void setEqualizerCustomBands(String bands) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putString(KEY_EQUALIZER_CUSTOM_BANDS, bands == null ? "0,0,0,0,0" : bands).apply();
        }
    }

    public static boolean isPrecisionPlaybackSpeeds() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_PRECISION_SPEEDS, false);
    }

    public static void setPrecisionPlaybackSpeeds(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_PRECISION_SPEEDS, value).apply();
        }
    }

    public static boolean isHeadsetAutoPauseEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HEADSET_AUTO_PAUSE, false);
    }

    public static void setHeadsetAutoPauseEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HEADSET_AUTO_PAUSE, value).apply();
        }
    }

    public static boolean isExportVoiceCustomName() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_EXPORT_VOICE_CUSTOM_NAME, false);
    }

    public static void setExportVoiceCustomName(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_EXPORT_VOICE_CUSTOM_NAME, value).apply();
        }
    }

    public static boolean isHiddenChatsEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDDEN_CHATS_ENABLED, false);
    }

    public static void setHiddenChatsEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDDEN_CHATS_ENABLED, value).apply();
        }
    }

    public static boolean isHideLockedNotificationPreview() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_HIDE_LOCKED_NOTIF_PREVIEW, false);
    }

    public static void setHideLockedNotificationPreview(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_HIDE_LOCKED_NOTIF_PREVIEW, value).apply();
        }
    }

    public static boolean isScreenSecurityEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SCREEN_SECURITY_FLAG, false);
    }

    public static void setScreenSecurityEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SCREEN_SECURITY_FLAG, value).apply();
        }
    }

    public static boolean isContactChangeTrackerEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_CONTACT_CHANGE_TRACKER, false);
    }

    public static void setContactChangeTrackerEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CONTACT_CHANGE_TRACKER, value).apply();
        }
    }

    public static boolean isMessageReminderEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_MESSAGE_REMINDER_ENABLED, false);
    }

    public static void setMessageReminderEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_MESSAGE_REMINDER_ENABLED, value).apply();
        }
    }

    public static boolean isJalaliDateJumpEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_JALALI_DATE_JUMP, false);
    }

    public static void setJalaliDateJumpEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_JALALI_DATE_JUMP, value).apply();
        }
    }

    public static boolean isEntityExtractorEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_ENTITY_EXTRACTOR, false);
    }

    public static void setEntityExtractorEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_ENTITY_EXTRACTOR, value).apply();
        }
    }

    public static boolean isSmartQuickTabsEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SMART_QUICK_TABS, false);
    }

    public static void setSmartQuickTabsEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SMART_QUICK_TABS, value).apply();
        }
    }

    public static boolean isChatAnalyticsEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_CHAT_ANALYTICS, false);
    }

    public static void setChatAnalyticsEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CHAT_ANALYTICS, value).apply();
        }
    }

    public static boolean isAmoledPitchBlack() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_AMOLED_PITCH_BLACK, false);
    }

    public static void setAmoledPitchBlack(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_AMOLED_PITCH_BLACK, value).apply();
        }
    }

    public static String getCustomHeaderTitle() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getString(KEY_CUSTOM_HEADER_TITLE, "") : "";
    }

    public static void setCustomHeaderTitle(String title) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putString(KEY_CUSTOM_HEADER_TITLE, title == null ? "" : title.trim()).apply();
        }
    }

    public static boolean isCompactDialogList() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_COMPACT_DIALOG_LIST, false);
    }

    public static void setCompactDialogList(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_COMPACT_DIALOG_LIST, value).apply();
        }
    }

    public static int getChatQuickAction() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_CHAT_QUICK_ACTION, QUICK_ACTION_OFF) : QUICK_ACTION_OFF;
    }

    public static void setChatQuickAction(int mode) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_CHAT_QUICK_ACTION, mode).apply();
        }
    }

    public static int getFontWeightMode() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_FONT_WEIGHT_MODE, FONT_WEIGHT_NORMAL) : FONT_WEIGHT_NORMAL;
    }

    public static void setFontWeightMode(int mode) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_FONT_WEIGHT_MODE, mode).apply();
            SaragramFontManager.invalidateCache();
        }
    }

    public static boolean isTalkBackNoiseCleaner() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_TALKBACK_NOISE_CLEANER, false);
    }

    public static void setTalkBackNoiseCleaner(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_TALKBACK_NOISE_CLEANER, value).apply();
            bumpAccessibilityVersion();
        }
    }

    public static boolean isAutoReadIncoming() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_AUTO_READ_INCOMING, false);
    }

    public static void setAutoReadIncoming(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_AUTO_READ_INCOMING, value).apply();
        }
    }

    public static boolean isSmartChatStatusAnnouncer() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SMART_CHAT_STATUS, false);
    }

    public static void setSmartChatStatusAnnouncer(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SMART_CHAT_STATUS, value).apply();
        }
    }

    public static boolean isChatExporterEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_CHAT_EXPORTER, false);
    }

    public static void setChatExporterEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CHAT_EXPORTER, value).apply();
        }
    }

    // --- Phase 9: Proxy Telegram Channels, Timed Media, Anti-Delete Style & Call Scheduler ---

    public static String getProxyTelegramChannels() {
        SharedPreferences p = getPrefs();
        if (p == null) {
            return DEFAULT_PROXY_TG_CHANNELS;
        }
        String val = p.getString(KEY_PROXY_TG_CHANNELS, DEFAULT_PROXY_TG_CHANNELS);
        return val == null ? "" : val.trim();
    }

    public static void setProxyTelegramChannels(String channels) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putString(KEY_PROXY_TG_CHANNELS, channels == null ? "" : channels.trim()).apply();
        }
    }

    public static boolean isProxyUseTelegramChannels() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_PROXY_USE_TG_CHANNELS, true);
    }

    public static void setProxyUseTelegramChannels(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_PROXY_USE_TG_CHANNELS, value).apply();
        }
    }

    public static boolean isSaveTimedMediaEnabled() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_SAVE_TIMED_MEDIA, false);
    }

    public static void setSaveTimedMediaEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SAVE_TIMED_MEDIA, value).apply();
        }
    }

    public static boolean isAllowTimedMediaScreenshot() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_ALLOW_TIMED_SCREENSHOT, false);
    }

    public static void setAllowTimedMediaScreenshot(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_ALLOW_TIMED_SCREENSHOT, value).apply();
        }
    }

    public static boolean isAllowRestrictedContent() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_ALLOW_RESTRICTED_CONTENT, false);
    }

    public static void setAllowRestrictedContent(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_ALLOW_RESTRICTED_CONTENT, value).apply();
        }
    }

    public static boolean isAntiDeleteStyleEnabled() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_ANTIDELETE_STYLE_ENABLED, true);
    }

    public static void setAntiDeleteStyleEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_ANTIDELETE_STYLE_ENABLED, value).apply();
        }
    }

    public static int getAntiDeleteOpacityPercent() {
        SharedPreferences p = getPrefs();
        int val = p != null ? p.getInt(KEY_ANTIDELETE_OPACITY, 55) : 55;
        return Math.max(25, Math.min(100, val));
    }

    public static void setAntiDeleteOpacityPercent(int percent) {
        int clamped = Math.max(25, Math.min(100, percent));
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_ANTIDELETE_OPACITY, clamped).apply();
        }
    }

    public static int getAntiDeleteTagColor() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_ANTIDELETE_TAG_COLOR, 0) : 0;
    }

    public static void setAntiDeleteTagColor(int color) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_ANTIDELETE_TAG_COLOR, color).apply();
        }
    }

    public static int getAntiDeleteBubbleTintColor() {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(KEY_ANTIDELETE_BUBBLE_TINT, 0) : 0;
    }

    public static void setAntiDeleteBubbleTintColor(int color) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_ANTIDELETE_BUBBLE_TINT, color).apply();
        }
    }

    public static int getAntiDeleteBubbleTintAlphaPercent() {
        SharedPreferences p = getPrefs();
        int val = p != null ? p.getInt(KEY_ANTIDELETE_BUBBLE_TINT_ALPHA, 24) : 24;
        return Math.max(8, Math.min(70, val));
    }

    public static void setAntiDeleteBubbleTintAlphaPercent(int percent) {
        int clamped = Math.max(8, Math.min(70, percent));
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putInt(KEY_ANTIDELETE_BUBBLE_TINT_ALPHA, clamped).apply();
        }
    }

    public static String getAntiDeleteCustomTag() {
        SharedPreferences p = getPrefs();
        String val = p != null ? p.getString(KEY_ANTIDELETE_CUSTOM_TAG, "") : "";
        return val == null ? "" : val.trim();
    }

    public static void setAntiDeleteCustomTag(String tag) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putString(KEY_ANTIDELETE_CUSTOM_TAG, tag == null ? "" : tag.trim()).apply();
        }
    }

    public static boolean isAntiDeleteStrikethrough() {
        SharedPreferences p = getPrefs();
        return p != null && p.getBoolean(KEY_ANTIDELETE_STRIKETHROUGH, false);
    }

    public static void setAntiDeleteStrikethrough(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_ANTIDELETE_STRIKETHROUGH, value).apply();
        }
    }

    public static boolean isCallSchedulerEnabled() {
        SharedPreferences p = getPrefs();
        return p == null || p.getBoolean(KEY_CALL_SCHEDULER_ENABLED, true);
    }

    public static void setCallSchedulerEnabled(boolean value) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putBoolean(KEY_CALL_SCHEDULER_ENABLED, value).apply();
        }
    }

    // --- Saragram v2.0.0 Configuration Flags ---
    private static boolean getBool(String key, boolean defVal) {
        SharedPreferences p = getPrefs();
        return p != null ? p.getBoolean(key, defVal) : defVal;
    }

    private static void setBool(String key, boolean val) {
        SharedPreferences p = getPrefs();
        if (p != null) p.edit().putBoolean(key, val).apply();
    }

    private static int getInt(String key, int defVal) {
        SharedPreferences p = getPrefs();
        return p != null ? p.getInt(key, defVal) : defVal;
    }

    private static void setInt(String key, int val) {
        SharedPreferences p = getPrefs();
        if (p != null) p.edit().putInt(key, val).apply();
    }

    private static String getStr(String key, String defVal) {
        SharedPreferences p = getPrefs();
        String v = p != null ? p.getString(key, defVal) : defVal;
        return v == null ? defVal : v;
    }

    private static void setStr(String key, String val) {
        SharedPreferences p = getPrefs();
        if (p != null) p.edit().putString(key, val == null ? "" : val).apply();
    }

    // Local GIFs in Emoji Panel
    public static boolean isLocalGifsInEmojiEnabled() { return getBool("v2_local_gifs_emoji", true); }
    public static void setLocalGifsInEmojiEnabled(boolean v) { setBool("v2_local_gifs_emoji", v); }

    // 15 Blind & Screen-Reader Accessibility Upgrades + Poll Vote Reader + Single-Swipe Long Messages
    public static boolean isSingleSwipeLongMessages() { return getBool("v2_a11y_single_swipe", false); }
    public static void setSingleSwipeLongMessages(boolean v) { setBool("v2_a11y_single_swipe", v); }

    public static boolean isPollVoteReaderEnabled() { return getBool("v2_a11y_poll_votes", true); }
    public static void setPollVoteReaderEnabled(boolean v) { setBool("v2_a11y_poll_votes", v); }

    // 0 = Sender->Text->Time, 1 = Text->Sender->Time, 2 = Time->Sender->Text,
    // 3 = Text->Time->Sender, 4 = Sender->Time->Text, 5 = Time->Text->Sender
    public static int getA11yReadOrder() { return getInt("v2_a11y_read_order", 0); }
    public static void setA11yReadOrder(int v) {
        setInt("v2_a11y_read_order", Math.max(0, Math.min(5, v)));
        bumpAccessibilityVersion();
    }

    public static boolean isA11ySummarizeLinksHashtags() { return getBool("v2_a11y_summarize_links", false); }
    public static void setA11ySummarizeLinksHashtags(boolean v) { setBool("v2_a11y_summarize_links", v); }

    public static boolean isA11yImageOcrEnabled() { return getBool("v2_a11y_image_ocr", false); }
    public static void setA11yImageOcrEnabled(boolean v) { setBool("v2_a11y_image_ocr", v); }

    public static boolean isA11yLiveActivityAnnounce() { return getBool("v2_a11y_live_activity", false); }
    public static void setA11yLiveActivityAnnounce(boolean v) { setBool("v2_a11y_live_activity", v); }

    // 0 = Off, 1 = Navigate Messages, 2 = Seek Voice +/- step
    public static int getA11yVolumeKeyMode() { return getInt("v2_a11y_vol_keys", 0); }
    public static void setA11yVolumeKeyMode(int v) { setInt("v2_a11y_vol_keys", Math.max(0, Math.min(2, v))); }

    public static boolean isA11yRichContextSummary() { return getBool("v2_a11y_rich_context", false); }
    public static void setA11yRichContextSummary(boolean v) { setBool("v2_a11y_rich_context", v); }

    public static boolean isA11yFullDialogPreviewEnabled() { return getBool("v2_a11y_full_dialog_preview", false); }
    public static void setA11yFullDialogPreviewEnabled(boolean v) { setBool("v2_a11y_full_dialog_preview", v); }

    public static boolean isA11yVoiceRecorderCues() { return getBool("v2_a11y_voice_cues", false); }
    public static void setA11yVoiceRecorderCues(boolean v) { setBool("v2_a11y_voice_cues", v); }

    public static boolean isA11ySilenceOnVoice() { return getBool("v2_a11y_silence_voice", false); }
    public static void setA11ySilenceOnVoice(boolean v) { setBool("v2_a11y_silence_voice", v); }

    public static boolean isA11yVoiceQuickMenu() { return getBool("v2_a11y_voice_quick_menu", true); }
    public static void setA11yVoiceQuickMenu(boolean v) { setBool("v2_a11y_voice_quick_menu", v); }

    public static boolean isA11yConfirmChatBeforeSend() { return getBool("v2_a11y_confirm_chat_send", false); }
    public static void setA11yConfirmChatBeforeSend(boolean v) { setBool("v2_a11y_confirm_chat_send", v); }

    public static boolean isA11yVoiceSearchShortcut() { return getBool("v2_a11y_voice_search", false); }
    public static void setA11yVoiceSearchShortcut(boolean v) { setBool("v2_a11y_voice_search", v); }

    public static boolean isA11yFocusStableMode() { return getBool("v2_a11y_focus_stable", false); }
    public static void setA11yFocusStableMode(boolean v) { setBool("v2_a11y_focus_stable", v); }

    public static boolean isA11yQuickStatusButton() { return getBool("v2_a11y_quick_status_btn", false); }
    public static void setA11yQuickStatusButton(boolean v) { setBool("v2_a11y_quick_status_btn", v); }

    // Category 1: Chat & Messaging Pro Features
    public static boolean isLocalPinEnabled() { return getBool("v2_local_pin", false); }
    public static void setLocalPinEnabled(boolean v) { setBool("v2_local_pin", v); }

    public static boolean isJalaliMessageSchedulerEnabled() { return getBool("v2_jalali_msg_sched", true); }
    public static void setJalaliMessageSchedulerEnabled(boolean v) { setBool("v2_jalali_msg_sched", v); }

    public static boolean isDefaultSilentSendEnabled() { return getBool("v2_default_silent_send", false); }
    public static void setDefaultSilentSendEnabled(boolean v) { setBool("v2_default_silent_send", v); }

    public static boolean isAutoReplyEnabled() { return getBool("v2_auto_reply", false); }
    public static void setAutoReplyEnabled(boolean v) { setBool("v2_auto_reply", v); }

    public static String getAutoReplyText() { return getStr("v2_auto_reply_text", "سلام، الان در دسترس نیستم و به زودی پاسخ می‌دهم."); }
    public static void setAutoReplyText(String v) { setStr("v2_auto_reply_text", v); }

    public static int getAutoReplyCooldownMinutes() { return getInt("v2_auto_reply_cooldown", 30); }
    public static void setAutoReplyCooldownMinutes(int v) { setInt("v2_auto_reply_cooldown", Math.max(1, Math.min(1440, v))); }

    public static boolean isPersianAutoFixEnabled() { return getBool("v2_persian_autofix", false); }
    public static void setPersianAutoFixEnabled(boolean v) { setBool("v2_persian_autofix", v); }

    public static boolean isReplyChainJumpEnabled() { return getBool("v2_reply_chain_jump", true); }
    public static void setReplyChainJumpEnabled(boolean v) { setBool("v2_reply_chain_jump", v); }

    // Category 2: Voice, Audio & Media Pro Features
    public static boolean isVoiceTrimmerEnabled() { return getBool("v2_voice_trimmer", false); }
    public static void setVoiceTrimmerEnabled(boolean v) { setBool("v2_voice_trimmer", v); }

    public static boolean isVoiceQueueBeepsEnabled() { return getBool("v2_voice_queue_beeps", false); }
    public static void setVoiceQueueBeepsEnabled(boolean v) { setBool("v2_voice_queue_beeps", v); }

    public static boolean isScreenOffVoiceRecording() { return getBool("v2_screen_off_voice_rec", false); }
    public static void setScreenOffVoiceRecording(boolean v) { setBool("v2_screen_off_voice_rec", v); }

    public static boolean isVoiceAbLoopEnabled() { return getBool("v2_voice_ab_loop", false); }
    public static void setVoiceAbLoopEnabled(boolean v) { setBool("v2_voice_ab_loop", v); }

    // Category 3: Security, Privacy & Anti-Spam Pro Features
    public static boolean isScheduledDndEnabled() { return getBool("v2_sched_dnd", false); }
    public static void setScheduledDndEnabled(boolean v) { setBool("v2_sched_dnd", v); }

    public static int getDndStartHour() { return getInt("v2_dnd_start_h", 23); }
    public static void setDndStartHour(int h) { setInt("v2_dnd_start_h", Math.max(0, Math.min(23, h))); }

    public static int getDndEndHour() { return getInt("v2_dnd_end_h", 7); }
    public static void setDndEndHour(int h) { setInt("v2_dnd_end_h", Math.max(0, Math.min(23, h))); }

    public static boolean isUnknownDmGuardEnabled() { return getBool("v2_unknown_dm_guard", false); }
    public static void setUnknownDmGuardEnabled(boolean v) { setBool("v2_unknown_dm_guard", v); }

    public static boolean isLockSettingsEnabled() { return getBool("v2_lock_settings", false); }
    public static void setLockSettingsEnabled(boolean v) { setBool("v2_lock_settings", v); }

    public static boolean isBlurSensitiveMediaEnabled() { return getBool("v2_blur_sensitive_media", false); }
    public static void setBlurSensitiveMediaEnabled(boolean v) { setBool("v2_blur_sensitive_media", v); }

    public static boolean isConfirmJoinInlineGuard() { return getBool("v2_confirm_join_inline", false); }
    public static void setConfirmJoinInlineGuard(boolean v) { setBool("v2_confirm_join_inline", v); }

    public static boolean isAutoHideServiceNoise() { return getBool("v2_auto_hide_service_noise", false); }
    public static void setAutoHideServiceNoise(boolean v) { setBool("v2_auto_hide_service_noise", v); }

    public static boolean isLocalOnlineWatchEnabled() { return getBool("v2_local_online_watch", false); }
    public static void setLocalOnlineWatchEnabled(boolean v) { setBool("v2_local_online_watch", v); }

    public static boolean isUrlUnshortenerEnabled() { return getBool("v2_url_unshortener", false); }
    public static void setUrlUnshortenerEnabled(boolean v) { setBool("v2_url_unshortener", v); }

    public static boolean isShakeToLockEnabled() { return getBool("v2_shake_lock", false); }
    public static void setShakeToLockEnabled(boolean v) { setBool("v2_shake_lock", v); }

    // Shake sensitivity: 1 (Low / gentle) .. 10 (High / hard shake), default 5 (Medium = ~2.4g)
    public static int getShakeSensitivity() { return getInt("v2_shake_sensitivity", 5); }
    public static void setShakeSensitivity(int v) { setInt("v2_shake_sensitivity", Math.max(1, Math.min(10, v))); }

    public static boolean isPrivacyAnonymizeMode() { return getBool("v2_privacy_anonymize", false); }
    public static void setPrivacyAnonymizeMode(boolean v) { setBool("v2_privacy_anonymize", v); }

    // Category 4: Appearance, Navigation & Personalization Pro Features
    public static boolean isBottomFolderTabsEnabled() { return getBool("v2_bottom_folder_tabs", false); }
    public static void setBottomFolderTabsEnabled(boolean v) { setBool("v2_bottom_folder_tabs", v); }

    public static boolean isUnreadMessageCountBadge() { return getBool("v2_unread_msg_count_badge", false); }
    public static void setUnreadMessageCountBadge(boolean v) { setBool("v2_unread_msg_count_badge", v); }

    public static boolean isQuickJumpFabEnabled() { return getBool("v2_quick_jump_fab", false); }
    public static void setQuickJumpFabEnabled(boolean v) { setBool("v2_quick_jump_fab", v); }

    // 0 = Auto, 1 = Portrait Lock, 2 = Landscape Lock
    public static int getOrientationLockMode() { return getInt("v2_orientation_lock", 0); }
    public static void setOrientationLockMode(int v) { setInt("v2_orientation_lock", Math.max(0, Math.min(2, v))); }

    // Extra Persian line spacing in dp (0..8)
    public static int getPersianLineSpacingDp() { return getInt("v2_line_spacing_dp", 0); }
    public static void setPersianLineSpacingDp(int v) { setInt("v2_line_spacing_dp", Math.max(0, Math.min(8, v))); }

    // Avatar size scale percent (75..125, default 100)
    public static int getAvatarSizePercent() { return getInt("v2_avatar_size_pct", 100); }
    public static void setAvatarSizePercent(int v) { setInt("v2_avatar_size_pct", Math.max(75, Math.min(125, v))); }

    public static boolean isRecentChatsBarEnabled() { return getBool("v2_recent_chats_bar", false); }
    public static void setRecentChatsBarEnabled(boolean v) { setBool("v2_recent_chats_bar", v); }

    public static String getMainListWallpaperPath() { return getStr("v2_main_list_wallpaper", ""); }
    public static void setMainListWallpaperPath(String path) { setStr("v2_main_list_wallpaper", path); }

    // Category 5: Smart Tools & Productivity Pro Features
    public static boolean isFreeSttEnabled() { return getBool("v2_free_stt", true); }
    public static void setFreeSttEnabled(boolean v) { setBool("v2_free_stt", v); }

    public static String getHighlightKeywords() { return getStr("v2_highlight_keywords", ""); }
    public static void setHighlightKeywords(String v) { setStr("v2_highlight_keywords", v); }

    public static boolean isCustomEventSoundsEnabled() { return getBool("v2_event_sounds", false); }
    public static void setCustomEventSoundsEnabled(boolean v) { setBool("v2_event_sounds", v); }

    public static boolean isInlineConverterEnabled() { return getBool("v2_inline_converter", true); }
    public static void setInlineConverterEnabled(boolean v) { setBool("v2_inline_converter", v); }

    public static boolean isHideBottomNavLabels() { return getBool("v2_hide_bottom_nav", false); }
    public static void setHideBottomNavLabels(boolean v) { setBool("v2_hide_bottom_nav", v); }

    // Last-seen display format: 0 = default, 1 = relative ("5 min ago"), 2 = both
    public static int getLastSeenFormatMode() { return getInt("v2_last_seen_mode", 0); }
    public static void setLastSeenFormatMode(int v) { setInt("v2_last_seen_mode", Math.max(0, Math.min(2, v))); }

    // --- Saragram 2.1.0 Safe Member Transfer & 50 Opt-In Pro Features (ALL STRICTLY DEFAULT OFF) ---

    public static boolean isSafeMemberTransferEnabled() { return getBool("v21_safe_member_transfer", false); }
    public static void setSafeMemberTransferEnabled(boolean v) { setBool("v21_safe_member_transfer", v); }

    // Category 1: Chat & Messaging (#1-#10)
    public static boolean isRecurringScheduledEnabled() { return getBool("v21_recurring_sched", false); }
    public static void setRecurringScheduledEnabled(boolean v) { setBool("v21_recurring_sched", v); }

    public static boolean isCombinedChatFilterEnabled() { return getBool("v21_combined_filter", false); }
    public static void setCombinedChatFilterEnabled(boolean v) { setBool("v21_combined_filter", v); }

    public static boolean isSmartSnippetVarsEnabled() { return getBool("v21_snippet_vars", false); }
    public static void setSmartSnippetVarsEnabled(boolean v) { setBool("v21_snippet_vars", v); }

    public static boolean isUndoSendEnabled() { return getBool("v21_undo_send", false); }
    public static void setUndoSendEnabled(boolean v) { setBool("v21_undo_send", v); }
    public static int getUndoSendDelaySeconds() { return getInt("v21_undo_send_sec", 5); }
    public static void setUndoSendDelaySeconds(int v) { setInt("v21_undo_send_sec", Math.max(3, Math.min(10, v))); }

    public static boolean isSmartTokenCopyEnabled() { return getBool("v21_smart_token_copy", false); }
    public static void setSmartTokenCopyEnabled(boolean v) { setBool("v21_smart_token_copy", v); }

    public static boolean isMergeMessagesEnabled() { return getBool("v21_merge_messages", false); }
    public static void setMergeMessagesEnabled(boolean v) { setBool("v21_merge_messages", v); }

    public static boolean isLocalAutoPruneEnabled() { return getBool("v21_local_auto_prune", false); }
    public static void setLocalAutoPruneEnabled(boolean v) { setBool("v21_local_auto_prune", v); }

    public static boolean isBookmarkColorTagsEnabled() { return getBool("v21_bookmark_color_tags", false); }
    public static void setBookmarkColorTagsEnabled(boolean v) { setBool("v21_bookmark_color_tags", v); }

    public static boolean isEditDiffViewEnabled() { return getBool("v21_edit_diff_view", false); }
    public static void setEditDiffViewEnabled(boolean v) { setBool("v21_edit_diff_view", v); }

    public static boolean isScrollablePeekEnabled() { return getBool("v21_scrollable_peek", false); }
    public static void setScrollablePeekEnabled(boolean v) { setBool("v21_scrollable_peek", v); }

    // Category 2: Audio, Media & Smart Tools (#11-#20)
    public static boolean isSkipSilenceEnabled() { return getBool("v21_skip_silence", false); }
    public static void setSkipSilenceEnabled(boolean v) { setBool("v21_skip_silence", v); }

    public static boolean isAudioTimestampsEnabled() { return getBool("v21_audio_timestamps", false); }
    public static void setAudioTimestampsEnabled(boolean v) { setBool("v21_audio_timestamps", v); }

    public static boolean isVideoToAudioEnabled() { return getBool("v21_video_to_audio", false); }
    public static void setVideoToAudioEnabled(boolean v) { setBool("v21_video_to_audio", v); }

    public static boolean isQuickGifStickerMakerEnabled() { return getBool("v21_quick_gif_sticker", false); }
    public static void setQuickGifStickerMakerEnabled(boolean v) { setBool("v21_quick_gif_sticker", v); }

    public static boolean isReverseImageSearchEnabled() { return getBool("v21_reverse_img_search", false); }
    public static void setReverseImageSearchEnabled(boolean v) { setBool("v21_reverse_img_search", v); }

    public static boolean isManualMediaCompressorEnabled() { return getBool("v21_manual_compressor", false); }
    public static void setManualMediaCompressorEnabled(boolean v) { setBool("v21_manual_compressor", v); }

    public static boolean isEnhancedMiniAudioBarEnabled() { return getBool("v21_enhanced_mini_bar", false); }
    public static void setEnhancedMiniAudioBarEnabled(boolean v) { setBool("v21_enhanced_mini_bar", v); }

    public static boolean isPersianFinancialHelperEnabled() { return getBool("v21_persian_financial", false); }
    public static void setPersianFinancialHelperEnabled(boolean v) { setBool("v21_persian_financial", v); }

    public static boolean isChannelMusicPlaylistEnabled() { return getBool("v21_channel_music_playlist", false); }
    public static void setChannelMusicPlaylistEnabled(boolean v) { setBool("v21_channel_music_playlist", v); }

    public static boolean isQuickVoiceTileEnabled() { return getBool("v21_quick_voice_tile", false); }
    public static void setQuickVoiceTileEnabled(boolean v) { setBool("v21_quick_voice_tile", v); }

    // Category 3: TalkBack & Blind Accessibility (#21-#30)
    public static boolean isCleanMicRecordingGuard() { return getBool("v21_clean_mic_guard", false); }
    public static void setCleanMicRecordingGuard(boolean v) { setBool("v21_clean_mic_guard", v); }

    public static boolean isUnreadAudioCatchUpEnabled() { return getBool("v21_unread_catchup", false); }
    public static void setUnreadAudioCatchUpEnabled(boolean v) { setBool("v21_unread_catchup", v); }

    public static boolean isConciseMediaMetaEnabled() { return getBool("v21_concise_media_meta", false); }
    public static void setConciseMediaMetaEnabled(boolean v) { setBool("v21_concise_media_meta", v); }

    public static boolean isQuickElementJumpEnabled() { return getBool("v21_quick_element_jump", false); }
    public static void setQuickElementJumpEnabled(boolean v) { setBool("v21_quick_element_jump", v); }

    public static boolean isPersianDictationCommandsEnabled() { return getBool("v21_persian_dictation_cmds", false); }
    public static void setPersianDictationCommandsEnabled(boolean v) { setBool("v21_persian_dictation_cmds", v); }

    public static boolean isBotKeyboardA11yEnabled() { return getBool("v21_bot_kbd_a11y", false); }
    public static void setBotKeyboardA11yEnabled(boolean v) { setBool("v21_bot_kbd_a11y", v); }

    public static boolean isPerChatTtsProfileEnabled() { return getBool("v21_per_chat_tts", false); }
    public static void setPerChatTtsProfileEnabled(boolean v) { setBool("v21_per_chat_tts", v); }

    public static boolean isAccessibleTransferAnnouncerEnabled() { return getBool("v21_transfer_announcer", false); }
    public static void setAccessibleTransferAnnouncerEnabled(boolean v) { setBool("v21_transfer_announcer", v); }

    public static boolean isSmartHapticPatternsEnabled() { return getBool("v21_smart_haptics", false); }
    public static void setSmartHapticPatternsEnabled(boolean v) { setBool("v21_smart_haptics", v); }

    public static boolean isCleanScreenReaderChatEnabled() { return getBool("v21_clean_sr_chat", false); }
    public static void setCleanScreenReaderChatEnabled(boolean v) { setBool("v21_clean_sr_chat", v); }

    // Category 4: Privacy, Security & Anti-Spam (#31-#40)
    public static int getAppDisguiseMode() { return getInt("v21_app_disguise_mode", 0); }
    public static void setAppDisguiseMode(int v) { setInt("v21_app_disguise_mode", Math.max(0, Math.min(2, v))); }

    public static boolean isIntruderLogEnabled() { return getBool("v21_intruder_log", false); }
    public static void setIntruderLogEnabled(boolean v) { setBool("v21_intruder_log", v); }
    public static boolean isIntruderSelfieEnabled() { return getBool("v21_intruder_selfie", false); }
    public static void setIntruderSelfieEnabled(boolean v) { setBool("v21_intruder_selfie", v); }
    public static int getIntruderAttemptThreshold() { return getInt("v21_intruder_threshold", 3); }
    public static void setIntruderAttemptThreshold(int v) { setInt("v21_intruder_threshold", Math.max(1, Math.min(5, v))); }

    public static boolean isPerChatGhostEnabled() { return getBool("v21_per_chat_ghost", false); }
    public static void setPerChatGhostEnabled(boolean v) { setBool("v21_per_chat_ghost", v); }

    public static boolean isPhishingShieldEnabled() { return getBool("v21_phishing_shield", false); }
    public static void setPhishingShieldEnabled(boolean v) { setBool("v21_phishing_shield", v); }

    public static boolean isDeepMetadataCleanerEnabled() { return getBool("v21_deep_meta_clean", false); }
    public static void setDeepMetadataCleanerEnabled(boolean v) { setBool("v21_deep_meta_clean", v); }

    public static int getAutoLockTimeoutMinutes() { return getInt("v21_auto_lock_mins", 0); }
    public static void setAutoLockTimeoutMinutes(int v) { setInt("v21_auto_lock_mins", Math.max(0, Math.min(15, v))); }

    public static boolean isDestructiveActionGuardEnabled() { return getBool("v21_destructive_guard", false); }
    public static void setDestructiveActionGuardEnabled(boolean v) { setBool("v21_destructive_guard", v); }

    public static boolean isAntiSpamFilterEnabled() { return getBool("v21_antispam_filter", false); }
    public static void setAntiSpamFilterEnabled(boolean v) { setBool("v21_antispam_filter", v); }
    public static String getAntiSpamKeywords() { return getStr("v21_antispam_kw", ""); }
    public static void setAntiSpamKeywords(String v) { setStr("v21_antispam_kw", v); }

    public static boolean isSessionWatchdogEnabled() { return getBool("v21_session_watchdog", false); }
    public static void setSessionWatchdogEnabled(boolean v) { setBool("v21_session_watchdog", v); }

    public static boolean isEncryptedBackupEnabled() { return getBool("v21_encrypted_backup", false); }
    public static void setEncryptedBackupEnabled(boolean v) { setBool("v21_encrypted_backup", v); }

    // Category 5: Network, Channel, UI & Panel (#41-#50)
    public static boolean isProxyAutoFailoverEnabled() { return getBool("v21_proxy_failover", false); }
    public static void setProxyAutoFailoverEnabled(boolean v) { setBool("v21_proxy_failover", v); }

    public static boolean isStorageAnalyzerEnabled() { return getBool("v21_storage_analyzer", false); }
    public static void setStorageAnalyzerEnabled(boolean v) { setBool("v21_storage_analyzer", v); }

    public static boolean isChannelPostClonerEnabled() { return getBool("v21_post_cloner", false); }
    public static void setChannelPostClonerEnabled(boolean v) { setBool("v21_post_cloner", v); }
    public static String getChannelClonerSignature() { return getStr("v21_cloner_sig", ""); }
    public static void setChannelClonerSignature(String v) { setStr("v21_cloner_sig", v); }

    public static boolean isCrossAccountForwardEnabled() { return getBool("v21_cross_acc_fwd", false); }
    public static void setCrossAccountForwardEnabled(boolean v) { setBool("v21_cross_acc_fwd", v); }

    public static boolean isLiveFontPreviewEnabled() { return getBool("v21_live_font_preview", false); }
    public static void setLiveFontPreviewEnabled(boolean v) { setBool("v21_live_font_preview", v); }

    public static boolean isChannelSubfolderSaveEnabled() { return getBool("v21_channel_subfolder", false); }
    public static void setChannelSubfolderSaveEnabled(boolean v) { setBool("v21_channel_subfolder", v); }

    public static boolean isChannelHashtagIndexEnabled() { return getBool("v21_hashtag_index", false); }
    public static void setChannelHashtagIndexEnabled(boolean v) { setBool("v21_hashtag_index", v); }

    public static boolean isAutoDayNightAmoledEnabled() { return getBool("v21_auto_day_night", false); }
    public static void setAutoDayNightAmoledEnabled(boolean v) { setBool("v21_auto_day_night", v); }
    public static int getAutoNightStartHour() { return getInt("v21_night_start_h", 20); }
    public static void setAutoNightStartHour(int v) { setInt("v21_night_start_h", Math.max(0, Math.min(23, v))); }
    public static int getAutoNightEndHour() { return getInt("v21_night_end_h", 6); }
    public static void setAutoNightEndHour(int v) { setInt("v21_night_end_h", Math.max(0, Math.min(23, v))); }

    public static boolean isDcLatencyMonitorEnabled() { return getBool("v21_dc_monitor", false); }
    public static void setDcLatencyMonitorEnabled(boolean v) { setBool("v21_dc_monitor", v); }

    public static boolean isMyBugReportsTrackerEnabled() { return getBool("v21_my_bug_reports", false); }
    public static void setMyBugReportsTrackerEnabled(boolean v) { setBool("v21_my_bug_reports", v); }

    // v2.1.0 Theme Studio (preset 0 = default Telegram theme)
    public static int getChatThemePreset() { return getInt("v21_chat_theme_preset", 0); }
    public static void setChatThemePreset(int v) { setInt("v21_chat_theme_preset", Math.max(0, Math.min(9, v))); }
    public static int getCustomThemeOutBubble() { return getInt("v21_theme_out_bubble", 0xFF1D63ED); }
    public static void setCustomThemeOutBubble(int c) { setInt("v21_theme_out_bubble", c); }
    public static int getCustomThemeInBubble() { return getInt("v21_theme_in_bubble", 0xFF161920); }
    public static void setCustomThemeInBubble(int c) { setInt("v21_theme_in_bubble", c); }
    public static int getCustomThemeHeader() { return getInt("v21_theme_header", 0xFF0F172A); }
    public static void setCustomThemeHeader(int c) { setInt("v21_theme_header", c); }
    public static int getCustomThemeChatBg() { return getInt("v21_theme_chat_bg", 0xFF090C12); }
    public static void setCustomThemeChatBg(int c) { setInt("v21_theme_chat_bg", c); }

    // v2.1.0 Fancy Text Styler ("Ziba-Nevis") & Social Media Downloader (both default OFF)
    public static boolean isFancyTextEnabled() { return getBool("v21_fancy_text", false); }
    public static void setFancyTextEnabled(boolean v) { setBool("v21_fancy_text", v); }
    public static boolean isSocialDownloaderEnabled() { return getBool("v21_social_downloader", false); }
    public static void setSocialDownloaderEnabled(boolean v) { setBool("v21_social_downloader", v); }

    // --- v2.1.1 User Requests & 48 Opt-In Ultra Features (ALL strictly default OFF) ---

    // User Reports (#4-#8) & Accessibility/Media requests
    public static boolean isFingerprintLockUnlockEnabled() { return getBool("v211_fingerprint_unlock", false); }
    public static void setFingerprintLockUnlockEnabled(boolean v) { setBool("v211_fingerprint_unlock", v); }
    public static boolean isHideChatTypePrefixEnabled() { return getBool("v211_hide_chat_type_prefix", false); }
    public static void setHideChatTypePrefixEnabled(boolean v) { setBool("v211_hide_chat_type_prefix", v); bumpAccessibilityVersion(); }
    public static boolean isSwipeLinkNodesEnabled() { return getBool("v211_swipe_link_nodes", false); }
    public static void setSwipeLinkNodesEnabled(boolean v) { setBool("v211_swipe_link_nodes", v); bumpAccessibilityVersion(); }
    public static boolean isDownloadCompleteBeepEnabled() { return getBool("v211_dl_done_beep", false); }
    public static void setDownloadCompleteBeepEnabled(boolean v) { setBool("v211_dl_done_beep", v); }

    // Category 1: Smart Chat (#1-#10)
    public static boolean isOnlineWatchNotifyEnabled() { return getBool("v211_online_watch", false); }
    public static void setOnlineWatchNotifyEnabled(boolean v) { setBool("v211_online_watch", v); }
    public static boolean isUnreadMentionsFilterEnabled() { return getBool("v211_unread_filter", false); }
    public static void setUnreadMentionsFilterEnabled(boolean v) { setBool("v211_unread_filter", v); }
    public static boolean isCrossGroupUserSearchEnabled() { return getBool("v211_user_group_search", false); }
    public static void setCrossGroupUserSearchEnabled(boolean v) { setBool("v211_user_group_search", v); }
    public static boolean isLocalEditHistoryEnabled() { return getBool("v211_edit_history", false); }
    public static void setLocalEditHistoryEnabled(boolean v) { setBool("v211_edit_history", v); }
    public static boolean isSavedMsgTabsEnabled() { return getBool("v211_saved_tabs", false); }
    public static void setSavedMsgTabsEnabled(boolean v) { setBool("v211_saved_tabs", v); }
    public static boolean isTextSnippetsEnabled() { return getBool("v211_snippets", false); }
    public static void setTextSnippetsEnabled(boolean v) { setBool("v211_snippets", v); }
    public static boolean isAutoArchiveStaleChannelsEnabled() { return getBool("v211_auto_archive_ch", false); }
    public static void setAutoArchiveStaleChannelsEnabled(boolean v) { setBool("v211_auto_archive_ch", v); }
    public static int getAutoArchiveStaleDays() { return getInt("v211_auto_archive_days", 30); }
    public static void setAutoArchiveStaleDays(int v) { setInt("v211_auto_archive_days", Math.max(7, Math.min(365, v))); }
    public static boolean isPerChatCacheCleanEnabled() { return getBool("v211_chat_cache_clean", false); }
    public static void setPerChatCacheCleanEnabled(boolean v) { setBool("v211_chat_cache_clean", v); }
    public static boolean isFinglishConverterEnabled() { return getBool("v211_finglish_conv", false); }
    public static void setFinglishConverterEnabled(boolean v) { setBool("v211_finglish_conv", v); }
    public static boolean isLocalPostSummarizerEnabled() { return getBool("v211_post_summarizer", false); }
    public static void setLocalPostSummarizerEnabled(boolean v) { setBool("v211_post_summarizer", v); }

    // Category 2: TalkBack Accessibility (#11-#20)
    public static boolean isAnnounceConnStateEnabled() { return getBool("v211_a11y_conn_state", false); }
    public static void setAnnounceConnStateEnabled(boolean v) { setBool("v211_a11y_conn_state", v); }
    public static boolean isProgressPitchBeepEnabled() { return getBool("v211_a11y_pitch_beep", false); }
    public static void setProgressPitchBeepEnabled(boolean v) { setBool("v211_a11y_pitch_beep", v); }
    public static boolean isAutoReadIncomingQueueEnabled() { return getBool("v211_a11y_auto_read_queue", false); }
    public static void setAutoReadIncomingQueueEnabled(boolean v) { setBool("v211_a11y_auto_read_queue", v); }
    public static boolean isInChatVoiceSearchEnabled() { return getBool("v211_a11y_chat_voice_search", false); }
    public static void setInChatVoiceSearchEnabled(boolean v) { setBool("v211_a11y_chat_voice_search", v); }
    public static boolean isAnnouncePeerLiveStatusEnabled() { return getBool("v211_a11y_peer_status", false); }
    public static void setAnnouncePeerLiveStatusEnabled(boolean v) { setBool("v211_a11y_peer_status", v); }
    public static boolean isPersianReactionReadoutEnabled() { return getBool("v211_a11y_fa_reactions", false); }
    public static void setPersianReactionReadoutEnabled(boolean v) { setBool("v211_a11y_fa_reactions", v); bumpAccessibilityVersion(); }
    public static boolean isSmartNavHapticsEnabled() { return getBool("v211_a11y_nav_haptics", false); }
    public static void setSmartNavHapticsEnabled(boolean v) { setBool("v211_a11y_nav_haptics", v); }
    public static boolean isQuickJumpUnreadPinEnabled() { return getBool("v211_a11y_quick_jump", false); }
    public static void setQuickJumpUnreadPinEnabled(boolean v) { setBool("v211_a11y_quick_jump", v); }
    public static boolean isStickerPackDescribeEnabled() { return getBool("v211_a11y_sticker_desc", false); }
    public static void setStickerPackDescribeEnabled(boolean v) { setBool("v211_a11y_sticker_desc", v); bumpAccessibilityVersion(); }

    // Category 3: Privacy & Security (#21-#30)
    public static boolean isDecoyPinEnabled() { return getBool("v211_decoy_pin_on", false); }
    public static void setDecoyPinEnabled(boolean v) { setBool("v211_decoy_pin_on", v); }
    public static String getDecoyPinHash() { return getStr("v211_decoy_pin_hash", ""); }
    public static void setDecoyPinHash(String v) { setStr("v211_decoy_pin_hash", v); }
    public static boolean isSettingsDevicesLockEnabled() { return getBool("v211_devices_lock", false); }
    public static void setSettingsDevicesLockEnabled(boolean v) { setBool("v211_devices_lock", v); }
    public static boolean isNewDeviceAlertEnabled() { return getBool("v211_new_device_alert", false); }
    public static void setNewDeviceAlertEnabled(boolean v) { setBool("v211_new_device_alert", v); }
    public static boolean isHidePhoneAndIdEnabled() { return getBool("v211_hide_phone_id", false); }
    public static void setHidePhoneAndIdEnabled(boolean v) { setBool("v211_hide_phone_id", v); }
    public static boolean isSelfDestructOutMsgEnabled() { return getBool("v211_self_destruct_out", false); }
    public static void setSelfDestructOutMsgEnabled(boolean v) { setBool("v211_self_destruct_out", v); }
    public static int getSelfDestructOutSeconds() { return getInt("v211_self_destruct_sec", 60); }
    public static void setSelfDestructOutSeconds(int v) { setInt("v211_self_destruct_sec", Math.max(10, Math.min(86400, v))); }
    public static boolean isConfirmCallAndVoiceEnabled() { return getBool("v211_confirm_call_voice", false); }
    public static void setConfirmCallAndVoiceEnabled(boolean v) { setBool("v211_confirm_call_voice", v); }
    public static boolean isPhishingShieldV2Enabled() { return getBool("v211_phishing_shield", false); }
    public static void setPhishingShieldV2Enabled(boolean v) { setBool("v211_phishing_shield", v); }
    public static boolean isIncognitoExitCleanEnabled() { return getBool("v211_incognito_exit", false); }
    public static void setIncognitoExitCleanEnabled(boolean v) { setBool("v211_incognito_exit", v); }
    public static boolean isAesBackupPasswordEnabled() { return getBool("v211_aes_backup", false); }
    public static void setAesBackupPasswordEnabled(boolean v) { setBool("v211_aes_backup", v); }
    public static boolean isAutoMuteArchiveUnknownsEnabled() { return getBool("v211_mute_unknowns", false); }
    public static void setAutoMuteArchiveUnknownsEnabled(boolean v) { setBool("v211_mute_unknowns", v); }

    // Category 4: Media, Audio & Video (#31-#40)
    public static boolean isVideoToAudioExtractEnabled() { return getBool("v211_vid_to_audio", false); }
    public static void setVideoToAudioExtractEnabled(boolean v) { setBool("v211_vid_to_audio", v); }
    public static boolean isIndependentSpeedPitchEnabled() { return getBool("v211_indep_pitch", false); }
    public static void setIndependentSpeedPitchEnabled(boolean v) { setBool("v211_indep_pitch", v); }
    public static float getPlaybackPitchFactor() { return getInt("v211_pitch_x100", 100) / 100f; }
    public static void setPlaybackPitchFactor(float f) { setInt("v211_pitch_x100", Math.max(50, Math.min(200, Math.round(f * 100f)))); }
    public static boolean isChannelMusicPlayerEnabled() { return getBool("v211_ch_music_player", false); }
    public static void setChannelMusicPlayerEnabled(boolean v) { setBool("v211_ch_music_player", v); }
    public static boolean isSmartMediaCompressorEnabled() { return getBool("v211_media_compress", false); }
    public static void setSmartMediaCompressorEnabled(boolean v) { setBool("v211_media_compress", v); }
    public static int getMediaCompressQuality() { return getInt("v211_compress_q", 72); }
    public static void setMediaCompressQuality(int v) { setInt("v211_compress_q", Math.max(30, Math.min(95, v))); }
    public static boolean isPhotoToStickerMakerEnabled() { return getBool("v211_photo_sticker", false); }
    public static void setPhotoToStickerMakerEnabled(boolean v) { setBool("v211_photo_sticker", v); }
    public static boolean isVoiceRoundConverterEnabled() { return getBool("v211_voice_round_conv", false); }
    public static void setVoiceRoundConverterEnabled(boolean v) { setBool("v211_voice_round_conv", v); }
    public static int getVoiceMicSourceMode() { return getInt("v211_mic_source", 0); } // 0=default,1=MIC,2=VOICE_RECOG,3=VOICE_COMM,4=CAMCORDER
    public static void setVoiceMicSourceMode(int v) { setInt("v211_mic_source", Math.max(0, Math.min(4, v))); }
    public static boolean isVoiceAutoGainBoostEnabled() { return getBool("v211_voice_autogain", false); }
    public static void setVoiceAutoGainBoostEnabled(boolean v) { setBool("v211_voice_autogain", v); }
    public static boolean isNightWifiDownloadQueueEnabled() { return getBool("v211_dl_queue_wifi", false); }
    public static void setNightWifiDownloadQueueEnabled(boolean v) { setBool("v211_dl_queue_wifi", v); }
    public static boolean isMp3TagEditorEnabled() { return getBool("v211_mp3_tag_editor", false); }
    public static void setMp3TagEditorEnabled(boolean v) { setBool("v211_mp3_tag_editor", v); }

    // Category 5: Channel/Group Management & Power Tools (#41-#50)
    public static boolean isPhotoWatermarkEnabled() { return getBool("v211_photo_watermark", false); }
    public static void setPhotoWatermarkEnabled(boolean v) { setBool("v211_photo_watermark", v); }
    public static String getPhotoWatermarkText() { return getStr("v211_watermark_text", ""); }
    public static void setPhotoWatermarkText(String v) { setStr("v211_watermark_text", v); }
    public static boolean isChannelPostQueueEnabled() { return getBool("v211_ch_post_queue", false); }
    public static void setChannelPostQueueEnabled(boolean v) { setBool("v211_ch_post_queue", v); }
    public static boolean isDeletedAccountsCleanerEnabled() { return getBool("v211_del_acc_cleaner", false); }
    public static void setDeletedAccountsCleanerEnabled(boolean v) { setBool("v211_del_acc_cleaner", v); }
    public static boolean isUnifiedInboxEnabled() { return getBool("v211_unified_inbox", false); }
    public static void setUnifiedInboxEnabled(boolean v) { setBool("v211_unified_inbox", v); }
    public static boolean isJalaliEventsPomodoroEnabled() { return getBool("v211_jalali_pomodoro", false); }
    public static void setJalaliEventsPomodoroEnabled(boolean v) { setBool("v211_jalali_pomodoro", v); }
    public static boolean isQrStudioEnabled() { return getBool("v211_qr_studio", false); }
    public static void setQrStudioEnabled(boolean v) { setBool("v211_qr_studio", v); }
    public static boolean isContactsChannelsExportEnabled() { return getBool("v211_export_csv", false); }
    public static void setContactsChannelsExportEnabled(boolean v) { setBool("v211_export_csv", v); }
    public static int getDialogListFontDeltaDp() { return getInt("v211_dialog_font_delta", 0); } // -3..+6, 0=default
    public static void setDialogListFontDeltaDp(int v) { setInt("v211_dialog_font_delta", Math.max(-3, Math.min(6, v))); }
    public static boolean isCustomComposerButtonsEnabled() { return getBool("v211_custom_composer", false); }
    public static void setCustomComposerButtonsEnabled(boolean v) { setBool("v211_custom_composer", v); }
    public static boolean isHideComposerGiftButton() { return getBool("v211_hide_gift_btn", false); }
    public static void setHideComposerGiftButton(boolean v) { setBool("v211_hide_gift_btn", v); }
    public static boolean isHideComposerStickerButton() { return getBool("v211_hide_sticker_btn", false); }
    public static void setHideComposerStickerButton(boolean v) { setBool("v211_hide_sticker_btn", v); }
    public static boolean isHideComposerBotButton() { return getBool("v211_hide_bot_btn", false); }
    public static void setHideComposerBotButton(boolean v) { setBool("v211_hide_bot_btn", v); }
    public static boolean isUltraLiteDataSaverEnabled() { return getBool("v211_ultra_lite", false); }
    public static void setUltraLiteDataSaverEnabled(boolean v) { setBool("v211_ultra_lite", v); }
}
