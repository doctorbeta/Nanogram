package org.telegram.saragram;

import android.text.TextUtils;

import org.telegram.messenger.LocaleController;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class SaragramStrings {

    private static final Map<String, String> FA = new HashMap<>();
    private static final Map<String, String> EN = new HashMap<>();

    static {
        put("app_name", "ساراگرام", "Saragram");
        put("settings_title", "تنظیمات ساراگرام", "Saragram Settings");
        put("settings_subtitle", "پروکسی خودکار، فونت، تقویم شمسی و شخصی‌سازی", "Auto-proxy, fonts, calendar & customization");
        put("settings_help_header", "پشتیبانی و درباره", "Support & About");

        // Onboarding slides
        put("intro_1_title", "ساراگرام", "Saragram");
        put("intro_1_msg", "پیام‌رسان سریع، ایمن و سبک با ابزارهای کاربردی برای استفاده روزمره.", "A fast, secure, and clean messenger packed with practical everyday tools.");
        put("intro_2_title", "اتصال هوشمند", "Smart Connection");
        put("intro_2_msg", "پروکسی‌های سالم را خودکار پیدا و اتصال واقعی‌شان را تست می‌کند تا همیشه آنلاین بمانید.", "Automatically finds fresh proxies and verifies real connectivity so you stay online.");
        put("intro_3_title", "فونت و تقویم شمسی", "Fonts & Persian Calendar");
        put("intro_3_msg", "تقویم شمسی یکپارچه، فونت‌های فارسی آماده یا فایل فونت دلخواه و شخصی‌سازی کامل ظاهر.", "Built-in Persian calendar, curated or custom device fonts, and deep UI customization.");
        put("intro_4_title", "کنترل ویس و فوروارد", "Voice & Forwarding");
        put("intro_4_msg", "عقب و جلو بردن دقیق ویس، سرعت پخش تا ۲.۵ برابر، کنترل سنسور مجاورت و فوروارد بدون نقل‌قول.", "Precision voice seeking, up to 2.5x playback speed, proximity control, and quote-free forwarding.");
        put("intro_5_title", "ایمنی و سرعت بیشتر", "Safeguards & Speed");
        put("intro_5_msg", "تأیید قبل از تماس یا ارسال استیکر و ویس، دانلود خودکار خاموش و سرعت بالاتر در دریافت فایل‌ها.", "Optional confirmations before calls or sends, auto-download off by default, and faster downloads.");
        put("intro_6_title", "متن‌باز و همیشه به‌روز", "Open & Up to Date");
        put("intro_6_msg", "آزاد، شفاف و مجهز به دریافت مستقیم نسخه‌های جدید از داخل خود برنامه.", "Open-source and equipped with seamless built-in update checks and direct installation.");

        // Hub categories
        put("sec_categories", "دسته‌بندی‌ها", "Categories");
        put("cat_proxy", "اتصال هوشمند", "Smart Connection");
        put("cat_general", "ظاهر و فونت", "Appearance & Fonts");
        put("cat_chat", "چت و رسانه", "Chats & Media");
        put("cat_accessibility", "دسترس‌پذیری", "Accessibility");
        put("sec_categories_info", "امکانات ساراگرام را بر اساس هر بخش تنظیم کنید.", "Configure Saragram features by category.");

        // Smart Connection screen
        put("sec_proxy_mode", "حالت اتصال", "Connection Mode");
        put("proxy_mode", "پروکسی خودکار", "Auto-proxy");
        put("proxy_mode_smart", "هوشمند (هنگام قطع اتصال)", "Smart (when blocked)");
        put("proxy_mode_always", "همیشه روشن", "Always on");
        put("proxy_mode_off", "خاموش", "Off");
        put("proxy_status_label", "وضعیت", "Status");
        put("proxy_status_searching", "در حال جستجو...", "Searching...");
        put("proxy_status_fetching", "در حال دریافت پروکسی‌ها...", "Fetching proxies...");
        put("proxy_status_testing_fmt", "بررسی %d پروکسی...", "Testing %d proxies...");
        put("proxy_status_verifying_fmt", "تست سرور %d از %d (%d میلی‌ثانیه)...", "Verifying %d/%d (%d ms)...");
        put("proxy_status_connecting", "در حال اتصال...", "Connecting...");
        put("proxy_status_connected", "متصل", "Connected");
        put("proxy_status_connected_ping_fmt", "متصل (%d میلی‌ثانیه)", "Connected (%d ms)");
        put("proxy_status_fetch_failed", "دریافت لیست پروکسی ناموفق بود", "Failed to fetch proxy lists");
        put("proxy_status_none_reachable", "پروکسی سالمی پیدا نشد؛ دوباره تلاش کنید", "No reachable proxy found; try again");
        put("proxy_status_connect_failed", "اتصال پایدار برقرار نشد؛ دوباره امتحان کنید", "Could not establish connection; retry");
        put("sec_proxy_actions", "ابزارها و منابع", "Controls & Sources");
        put("proxy_find_now", "اتصال به سریع‌ترین پروکسی", "Connect to fastest proxy");
        put("proxy_disable_now", "قطع پروکسی", "Disconnect proxy");
        put("proxy_open_list", "لیست پروکسی‌ها", "Proxy list");
        put("proxy_custom_source", "منبع اختصاصی پروکسی", "Custom proxy source");
        put("proxy_custom_source_hint", "https://example.com/proxies.txt", "https://example.com/proxies.txt");
        put("proxy_custom_source_unset", "تنظیم نشده", "Not set");
        put("proxy_info_footer", "پروکسی‌های سالم را خودکار پیدا و اتصال واقعی‌شان را تست می‌کند. پروکسی‌های از کار افتاده حذف می‌شوند و در صورت تمام شدن لیست، پروکسی جدید جایگزین می‌شود.", "Finds working proxies automatically and verifies real datacenter connectivity. Unavailable entries are pruned automatically and replaced with fresh ones when needed.");

        // Appearance & Fonts screen
        put("sec_fonts", "فونت", "Font");
        put("app_font", "فونت برنامه", "App font");
        put("import_custom_font", "انتخاب فایل فونت از گوشی", "Pick font file from device");
        put("font_default", "پیش‌فرض ساراگرام", "Saragram Default");
        put("font_system", "فونت سیستم", "System Font");
        put("font_vazirmatn", "وزیرمتن (Vazirmatn)", "Vazirmatn");
        put("font_sahel", "ساحل (Sahel)", "Sahel");
        put("font_estedad", "استعداد (Estedad)", "Estedad");
        put("font_shabnam", "شبنم (Shabnam)", "Shabnam");
        put("font_custom", "فونت انتخابی", "Custom Font");
        put("font_imported_ok", "فونت اعمال شد. برای تغییر در همه صفحات، برنامه را یک بار ببندید و باز کنید.", "Font applied. Restart Saragram once to update every screen.");
        put("font_import_failed", "فایل انتخاب‌شده فونت معتبر TTF یا OTF نیست.", "Selected file is not a valid TTF or OTF font.");
        put("sec_fonts_info", "از فونت‌های فارسی آماده استفاده کنید یا فایل فونت TTF/OTF دلخواه خود را انتخاب کنید.", "Choose a built-in Persian font or pick any TTF/OTF file from your device.");

        put("sec_calendar", "تقویم و ساعت", "Calendar & Time");
        put("jalali_mode", "تقویم شمسی", "Persian calendar");
        put("jalali_auto", "خودکار در زبان فارسی", "Auto for Persian");
        put("jalali_always", "همیشه روشن", "Always on");
        put("jalali_off", "خاموش", "Off");
        put("show_time_seconds", "نمایش ثانیه در ساعت پیام‌ها", "Show seconds in timestamps");
        put("sec_calendar_info", "در حالت خودکار، هر زمان زبان برنامه فارسی باشد تاریخ‌ها به صورت شمسی نمایش داده می‌شوند.", "In auto mode, dates use the Persian calendar whenever Persian language is active.");

        put("sec_header_chatlist", "لیست چت‌ها و نوار بالا", "Chat List & Header");
        put("show_name_in_header", "نمایش نام شما در نوار بالا", "Show your name in header");
        put("hide_stories", "مخفی کردن نوار استوری‌ها", "Hide Stories bar");
        put("hide_fab", "مخفی کردن دکمه چت جدید", "Hide compose button");
        put("disable_swipe_archive", "غیرفعال کردن آرشیو با کشیدن", "Disable swipe to archive");
        put("disable_folder_swipe", "غیرفعال کردن تغییر پوشه با کشیدن", "Disable folder swipe gesture");
        put("hide_all_chats_tab", "مخفی کردن تب «همه چت‌ها»", "Hide \"All Chats\" tab");

        put("sec_general_ui", "پروفایل و ظاهر", "Profile & Interface");
        put("hide_phone_settings", "مخفی کردن شماره در تنظیمات", "Hide phone in Settings");
        put("hide_phone_profile", "مخفی کردن شماره در پروفایل من", "Hide phone in My Profile");
        put("show_id_profile", "نمایش شناسه عددی در پروفایل", "Show numeric ID in profiles");
        put("show_dc_profile", "نمایش دیتاسنتر (DC) در پروفایل", "Show datacenter (DC) in profiles");
        put("hide_chat_avatars", "مخفی کردن آواتارها در گروه", "Hide avatars in groups");
        put("disable_sticker_emoji_autoplay", "توقف انیمیشن خودکار استیکر و ایموجی", "Disable sticker & emoji autoplay");
        put("exact_file_size", "نمایش حجم دقیق فایل‌ها", "Show exact file sizes");
        put("confirm_exit_app", "تأیید خروج با دوبار برگشت", "Double-tap back to exit");
        put("use_system_font", "استفاده از فونت سیستم", "Use system font");
        put("sec_general_ui_info", "شناسه عددی و دیتاسنتر در پروفایل کاربران، گروه‌ها و کانال‌ها نمایش داده می‌شود و با لمس کپی خواهد شد.", "Numeric ID and datacenter appear in user, group, and channel profiles with tap-to-copy.");
        put("profile_id_label", "شناسه عددی", "Numeric ID");
        put("profile_dc_label", "دیتاسنتر", "Datacenter");
        put("profile_id_dc_label", "شناسه و دیتاسنتر", "ID & Datacenter");
        put("profile_id_copied", "کپی شد", "Copied");

        put("sec_links", "لینک‌ها و مرورگر", "Links & Browser");
        put("open_links_external", "باز کردن لینک‌ها در مرورگر گوشی", "Open links in external browser");
        put("clean_tracking_links", "حذف کدهای ردیابی از لینک‌ها", "Strip tracking parameters from links");
        put("sec_links_info", "پارامترهای ردیابی مانند utm و igsh قبل از باز شدن لینک به صورت خودکار پاک می‌شوند.", "Tracking parameters such as utm and igsh are removed automatically before opening links.");

        // Chats & Media screen
        put("sec_speed_media", "سرعت و کیفیت رسانه", "Speed & Media Quality");
        put("download_speed_boost", "افزایش سرعت دانلود", "Download speed boost");
        put("send_hq_photos", "ارسال پیش‌فرض عکس با کیفیت بالا", "Send photos in HD by default");
        put("keep_original_filename", "حفظ نام اصلی فایل هنگام ذخیره", "Keep original filename on save");

        put("sec_forward", "منوی پیام و فوروارد", "Message Menu & Forwarding");
        put("double_tap_action", "عملکرد دو بار لمس پیام", "Message double-tap action");
        put("dt_reaction", "واکنش سریع (پیش‌فرض)", "Quick reaction (Default)");
        put("dt_reply", "پاسخ به پیام", "Reply");
        put("dt_copy", "کپی متن", "Copy text");
        put("dt_forward", "فوروارد", "Forward");
        put("dt_save", "ذخیره در پیام‌های ذخیره‌شده", "Save to Saved Messages");
        put("dt_none", "غیرفعال", "Disabled");
        put("saved_to_cloud", "در پیام‌های ذخیره‌شده ذخیره شد", "Saved to Saved Messages");
        put("show_jump_first_msg", "گزینه «رفتن به اولین پیام» در منوی چت", "\"Jump to first message\" in chat menu");
        put("jump_first_msg", "رفتن به اولین پیام", "Jump to first message");
        put("show_fwd_no_quote", "گزینه «فوروارد بدون نقل‌قول» در منو", "\"Forward without quote\" in menu");
        put("menu_save_cloud", "گزینه «ذخیره در پیام‌های ذخیره‌شده» در منو", "\"Save to Saved Messages\" in menu");
        put("menu_repeat_msg", "گزینه «تکرار پیام» در منو", "\"Repeat message\" in menu");
        put("menu_msg_details", "گزینه «جزئیات پیام» در منو", "\"Message details\" in menu");
        put("fwd_no_quote_default", "حذف خودکار نام فرستنده هنگام فوروارد", "Hide sender name by default");
        put("fwd_hide_caption_default", "حذف خودکار کپشن هنگام فوروارد", "Hide caption by default");

        put("sec_voice_media", "ویس و ویدیو", "Voice & Video");
        put("voice_skip_step", "گام جلو و عقب بردن ویس", "Voice seek step");
        put("voice_skip_seconds_fmt", "%d ثانیه", "%d seconds");
        put("extended_voice_speeds", "سرعت پخش ویس تا ۲.۵ برابر", "Extended voice speeds (up to 2.5x)");
        put("disable_proximity", "غیرفعال کردن سنسور مجاورت", "Disable proximity sensor");
        put("disable_next_voice_autoplay", "توقف پخش خودکار ویس بعدی", "Disable next voice autoplay");
        put("rear_camera_round_video", "شروع ویدیومسیج با دوربین پشت", "Start video messages with rear camera");
        put("dont_pause_music_video", "عدم قطع موزیک هنگام دیدن ویدیو", "Keep music playing during videos");

        put("sec_chat_safety", "چت و ایمنی", "Chat & Safeguards");
        put("hide_channel_bottom_bar", "مخفی کردن نوار پایین کانال‌ها", "Hide channel bottom bar");
        put("hide_chat_gift_button", "مخفی کردن دکمه هدیه در کادر چت", "Hide gift button in input bar");
        put("confirm_call", "تأیید قبل از تماس", "Confirm before calls");
        put("confirm_sticker_gif", "تأیید قبل از ارسال استیکر و گیف", "Confirm before stickers & GIFs");
        put("confirm_voice_video_msg", "تأیید قبل از ارسال ویس و ویدیومسیج", "Confirm before voice & video notes");
        put("disable_next_channel", "غیرفعال کردن رفتن به کانال بعدی", "Disable pull-up to next channel");
        put("sec_forward_voice_info", "دانلود خودکار رسانه در نصب اولیه خاموش است و در بخش داده‌ها و حافظه قابل تغییر است.", "Media auto-download is off by default on fresh installs and can be changed in Data and Storage.");

        // Confirmation & Details dialogs
        put("confirm_call_title", "تأیید تماس", "Confirm Call");
        put("confirm_call_msg_fmt", "با %s تماس صوتی برقرار شود؟", "Start a voice call with %s?");
        put("confirm_video_call_msg_fmt", "با %s تماس تصویری برقرار شود؟", "Start a video call with %s?");
        put("confirm_group_call_msg_fmt", "تماس صوتی در «%s» شروع شود؟", "Start a voice chat in \"%s\"?");
        put("call_action", "تماس", "Call");
        put("confirm_sticker_title", "ارسال استیکر", "Send Sticker");
        put("confirm_sticker_msg", "این استیکر ارسال شود؟", "Send this sticker?");
        put("confirm_gif_title", "ارسال گیف", "Send GIF");
        put("confirm_gif_msg", "این گیف ارسال شود؟", "Send this GIF?");
        put("confirm_voice_title", "ارسال پیام ضبط‌شده", "Send Recorded Message");
        put("confirm_voice_msg", "این پیام ارسال شود؟", "Send this recorded message?");
        put("discard_action", "حذف", "Discard");
        put("send_action", "ارسال", "Send");

        put("save_to_cloud_action", "ذخیره در پیام‌های ذخیره‌شده", "Save to Saved Messages");
        put("repeat_msg_action", "تکرار پیام", "Repeat message");
        put("msg_details_action", "جزئیات پیام", "Message details");
        put("msg_details_title", "جزئیات پیام", "Message Details");
        put("msg_details_id", "شناسه پیام", "Message ID");
        put("msg_details_chat_id", "شناسه چت", "Chat ID");
        put("msg_details_sender_id", "شناسه فرستنده", "Sender ID");
        put("msg_details_date", "تاریخ و ساعت", "Date & Time");
        put("msg_details_edit_date", "آخرین ویرایش", "Edited");
        put("msg_details_file", "نام فایل", "File name");
        put("msg_details_mime", "نوع فایل", "File type");
        put("msg_details_size", "حجم فایل", "File size");
        put("msg_details_dc", "دیتاسنتر", "Datacenter");
        put("copy_action", "کپی", "Copy");
        put("press_back_again_exit", "برای خروج دوباره دکمه برگشت را بزنید", "Press back again to exit");

        // Accessibility screen
        put("sec_accessibility", "دسترس‌پذیری", "Accessibility");
        put("sec_accessibility_info", "تنظیمات اختصاصی TalkBack و Jieshuo برای خوانش دقیق‌تر پیام‌ها و کنترل سریع.", "Screen-reader options for TalkBack and Jieshuo for clearer reading and direct actions.");
        put("fix_wrong_today", "اصلاح تاریخ پیام‌ها در صفحه‌خوان", "Fix message dates for screen readers");
        put("quick_msg_actions", "اکشن‌های سریع روی پیام‌ها", "Quick actions on messages");
        put("announce_pinned", "اعلام چت‌های پین شده", "Announce pinned chats");
        put("announce_playback", "اعلام صوتی تغییرات پخش ویس", "Announce voice seek & speed");
        put("hide_read_status", "مخفی کردن «خوانده شده» در خوانش پیام", "Omit \"Read\" status in messages");
        put("hide_views", "مخفی کردن تعداد بازدید در خوانش پیام", "Omit view count in messages");
        put("hide_reactions", "مخفی کردن ری‌اکشن‌ها در خوانش پیام", "Omit reactions in messages");
        put("compact_chat_list", "خوانش فشرده لیست چت‌ها", "Compact chat list reading");

        // Updates & About
        put("sec_updates_about", "به‌روزرسانی و درباره", "Updates & About");
        put("auto_check_updates", "بررسی خودکار به‌روزرسانی", "Auto-check for updates");
        put("check_updates_now", "بررسی به‌روزرسانی", "Check for updates");
        put("open_channel", "کانال آوانت (@avanet_team)", "Official Channel (@avanet_team)");
        put("open_github", "گیتهاب ساراگرام", "Saragram on GitHub");
        put("about_footer_fmt", "ساراگرام نسخه %s\nتوسعه‌یافته توسط محمد مهدی هاشم‌بیگی (@avanet_team)", "Saragram v%s\nDeveloped by Mohamad Mehdi Hashembeigi (@avanet_team)");

        // Runtime actions & announcements
        put("forward_no_quote", "فوروارد بدون نقل‌قول", "Forward without quote");
        put("acc_copy_text", "کپی متن پیام", "Copy message text");
        put("acc_reply_msg", "پاسخ به پیام", "Reply to message");
        put("acc_fwd_no_quote", "فوروارد بدون نقل‌قول", "Forward without quote");
        put("acc_voice_back_fmt", "عقب بردن %d ثانیه", "Rewind %d seconds");
        put("acc_voice_forward_fmt", "جلو بردن %d ثانیه", "Fast forward %d seconds");
        put("acc_voice_speed_fmt", "تغییر سرعت پخش (فعلی %s)", "Change playback speed (current %s)");
        put("acc_pinned_chat", "پین شده", "Pinned");
        put("acc_copied_announcement", "متن پیام کپی شد", "Message text copied");
        put("acc_replying_announcement", "آماده نوشتن پاسخ", "Replying to message");
        put("acc_playing_now", "در حال پخش", "Playing");
        put("acc_paused_now", "متوقف شده", "Paused");
        put("acc_speed_fmt", "سرعت %s", "Speed %s");
        put("acc_position_fmt", "%s از %s", "%s of %s");
        put("acc_player_speed_fmt", "سرعت پخش، فعلی %s", "Playback speed, currently %s");
        put("acc_speed_changed_fmt", "سرعت پخش %s برابر", "Playback speed %sx");
        put("acc_seek_start", "ابتدای فایل صوتی", "Start of audio");
        put("acc_speed_25x", "خیلی سریع (2.5x)", "Ultra fast (2.5x)");

        // Auto-updater
        put("update_checking", "در حال بررسی نسخه جدید...", "Checking for updates...");
        put("update_up_to_date", "جدیدترین نسخه ساراگرام روی گوشی شما نصب است.", "You already have the latest version of Saragram.");
        put("update_check_failed", "بررسی به‌روزرسانی ناموفق بود. اتصال اینترنت را بررسی کنید.", "Could not check for updates. Check your internet connection.");
        put("update_available_title_fmt", "نسخه جدید ساراگرام (%s)", "Saragram Update (%s)");
        put("update_size_fmt", "حجم فایل: %s", "File size: %s");
        put("update_no_notes", "توضیحات این نسخه در گیتهاب ثبت شده است.", "Release notes are available on GitHub.");
        put("update_download_install", "دانلود و نصب", "Download & Install");
        put("update_later", "بعداً", "Later");
        put("update_skip", "رد کردن این نسخه", "Skip this version");
        put("update_downloading_title", "در حال دانلود ساراگرام", "Downloading Saragram");
        put("update_downloading_progress_fmt", "در حال دانلود... %d%% (%s از %s)", "Downloading... %d%% (%s of %s)");
        put("update_downloading_unknown_fmt", "در حال دانلود... %s", "Downloading... %s");
        put("update_download_failed", "دانلود ناموفق بود. دوباره تلاش کنید.", "Download failed. Please try again.");
        put("update_install_error", "فایل دانلود شد اما نصب‌کننده باز نشد.", "APK downloaded, but launching the installer failed.");
        put("cancel", "لغو", "Cancel");
        put("ok", "باشه", "OK");
        put("save", "ذخیره", "Save");
        put("clear", "پاک کردن", "Clear");

        // Phase 5 Pro Features & Voice Changer
        put("upload_speed_boost", "افزایش سرعت آپلود", "Upload speed boost");
        put("show_google_translate", "گزینه «ترجمه با گوگل» در منوی پیام", "\"Google Translate\" in message menu");
        put("gtranslate_action", "ترجمه با گوگل", "Translate (Google)");
        put("gtranslate_title", "ترجمه", "Translation");
        put("gtranslate_to_en", "به انگلیسی", "To English");
        put("gtranslate_to_fa", "به فارسی", "To Persian");
        put("gtranslate_failed", "ترجمه ناموفق بود؛ اتصال اینترنت را بررسی کنید", "Translation failed; check connection");

        put("show_user_msgs_filter", "گزینه «پیام‌های این کاربر» در گروه‌ها", "\"User messages\" in group menu");
        put("user_msgs_action", "پیام‌های این کاربر", "User's messages");
        put("show_delete_my_msgs", "گزینه «حذف همه پیام‌های من» در گروه‌ها", "\"Delete all my messages\" in group menu");
        put("delete_my_msgs_action", "حذف همه پیام‌های من", "Delete all my messages");
        put("delete_my_msgs_title", "حذف پیام‌های من", "Delete My Messages");
        put("delete_my_msgs_confirm", "تمام پیام‌هایی که در این گروه ارسال کرده‌اید حذف شوند؟ این عمل قابل بازگشت نیست.", "Delete all messages you sent in this group? This cannot be undone.");
        put("delete_action", "حذف", "Delete");
        put("delete_my_msgs_done_fmt", "%d پیام شما حذف شد", "Deleted %d of your messages");
        put("delete_my_msgs_none", "پیامی از شما در این گروه پیدا نشد", "No messages from you found in this group");

        put("show_direct_phone_chat", "گزینه «چت با شماره تلفن» در منوی اصلی", "\"Chat by phone\" in main menu");
        put("direct_phone_title", "چت با شماره تلفن", "Chat by phone number");
        put("direct_phone_desc", "شماره را بدون نیاز به ذخیره در مخاطبین وارد کنید.", "Enter a phone number to open a chat without saving it.");
        put("direct_phone_hint", "0912... یا +98912...", "+98912...");
        put("open_chat_action", "باز کردن چت", "Open chat");
        put("direct_phone_invalid", "شماره واردشده معتبر نیست", "Invalid phone number");
        put("direct_phone_not_found", "کاربری با این شماره پیدا نشد یا دسترسی شماره را بسته است", "No user found or phone lookup is restricted");

        put("show_mark_all_read", "گزینه «خوانده‌شده کردن همه چت‌ها» در منو", "\"Mark all as read\" in main menu");
        put("mark_all_read_action", "خوانده‌شده کردن همه چت‌ها", "Mark all chats as read");
        put("mark_all_read_confirm", "همه چت‌های خوانده‌نشده این پوشه به عنوان خوانده‌شده علامت بخورند؟", "Mark all unread chats in this folder as read?");
        put("mark_all_read_done_fmt", "%d چت خوانده‌شده شد", "Marked %d chats as read");
        put("mark_all_read_none", "چت خوانده‌نشده‌ای در این پوشه نیست", "No unread chats in this folder");

        put("show_account_age", "نمایش تاریخ تقریبی ساخت اکانت در پروفایل", "Show estimated account age in profile");
        put("profile_account_age_label", "ساخت اکانت (تقریبی)", "Account created (est.)");
        put("account_age_older", "قبل از ۱۳۹۳ (۲۰۱۴)", "Before 2014");
        put("account_age_newer", "۱۴۰۵ یا جدیدتر", "2026 or newer");
        put("account_age_jalali_fmt", "حدود %s (%d)", "Around %s (%d)");
        put("account_age_greg_fmt", "~%s %d", "~%s %d");

        put("hide_channel_share_btn", "مخفی کردن دکمه اشتراک‌گذاری کنار پست‌های کانال", "Hide channel share button");
        put("disable_heavy_blur", "حالت فوق‌سریع (حذف بلور سنگین)", "Performance mode (disable heavy blur)");

        put("sec_backup", "پشتیبان‌گیری", "Backup & Restore");
        put("backup_export", "ذخیره تنظیمات ساراگرام (JSON)", "Export Saragram settings (JSON)");
        put("backup_import", "بازیابی تنظیمات ساراگرام", "Restore Saragram settings");
        put("backup_export_ok", "فایل پشتیبان تنظیمات ذخیره شد", "Settings backup saved");
        put("backup_export_failed", "ذخیره فایل پشتیبان ناموفق بود", "Failed to save backup");
        put("backup_import_ok", "تنظیمات ساراگرام با موفقیت بازیابی شد", "Saragram settings restored");
        put("backup_import_failed", "فایل انتخاب‌شده پشتیبان معتبر ساراگرام نیست", "Selected file is not a valid Saragram backup");

        put("voice_changer", "تغییر صدا", "Voice Changer");
        put("show_voice_changer_menu", "گزینه «تغییر صدا» در منوی چت‌ها", "\"Voice Changer\" in chat menu");
        put("vc_normal", "عادی (خاموش)", "Normal (Off)");
        put("vc_robot", "ربات", "Robot");
        put("vc_deep", "بم / عمیق", "Deep / Bass");
        put("vc_high", "زیر / کودک", "High / Chipmunk");
        put("vc_echo", "اکو / سالن", "Echo / Hall");
        put("vc_radio", "رادیو / تلفن", "Radio / Phone");
        put("vc_selected_fmt", "تغییر صدا: %s", "Voice Changer: %s");

        // Phase 6 Studio Voice Quality & 20 New Features
        put("voice_quality", "کیفیت ضبط ویس", "Voice recording quality");
        put("vq_standard", "عادی (30 kbps)", "Standard (30 kbps)");
        put("vq_hd", "باکیفیت (64 kbps)", "HD (64 kbps)");
        put("vq_studio", "استودیویی (96 kbps)", "Studio (96 kbps)");
        put("clean_mic_source", "ضبط شفاف میکروفون (بدون فیلتر خفه‌کننده)", "Clean microphone capture");
        put("voice_noise_suppression", "حذف نویز هوشمند (RNNoise)", "Noise suppression (RNNoise)");
        put("use_legacy_voice_recorder", "استفاده از موتور ضبط کلاسیک ویس", "Use classic voice recorder");

        put("qr_login_btn", "ورود سریع با کد QR", "Log in with QR Code");
        put("qr_login_title", "ورود با کد QR", "QR Code Login");
        put("qr_login_loading", "در حال ساخت کد QR...", "Generating QR code...");
        put("qr_login_hint", "در دستگاه دیگر (گوشی یا کامپیوتر) وارد تنظیمات ← دستگاه‌ها ← اتصال دستگاه جدید شوید و این کد را اسکن کنید.", "On another logged-in device, open Settings > Devices > Link Desktop Device and scan this code.");
        put("qr_login_2fa_note", "رمز دوم (تأیید دو مرحله‌ای) فعال است؛ لطفاً با شماره وارد شوید.", "Two-step password is enabled; please sign in using your phone number.");
        put("qr_login_failed", "ساخت کد QR ناموفق بود. اتصال اینترنت یا پروکسی را بررسی کنید.", "Failed to generate QR code. Check connection or proxy.");
        put("login_app_code_tip", "نکته: کد ورود به پیام‌های تلگرام شما در دستگاه یا نسخه دیگر ارسال شده است.", "Note: The code was sent to your Telegram messages on another active session.");

        put("show_mention_all", "گزینه «منشن همه (@all)» در گروه‌ها", "\"Mention all (@all)\" in group menu");
        put("mention_all_action", "منشن همه اعضا (@all)", "Mention all (@all)");
        put("mention_all_no_members", "لیست اعضای گروه هنوز بارگذاری نشده است", "Group members list is not loaded yet");
        put("mention_all_inserted_fmt", "%d عضو در کادر پیام منشن شدند", "Inserted mentions for %d members");

        put("enable_profile_notes", "یادداشت شخصی محلی در پروفایل چت‌ها", "Local private notes in profiles");
        put("profile_note_label", "یادداشت شخصی", "Personal Note");
        put("profile_note_empty", "افزودن یادداشت...", "Add a note...");
        put("profile_note_hint", "یادداشت خصوصی (فقط روی گوشی شما ذخیره می‌شود)", "Private note (stored locally on your device)");
        put("profile_note_saved", "یادداشت ذخیره شد", "Note saved");

        put("remember_video_speed", "حفظ سرعت پخش ویدیو برای ویدیوهای بعدی", "Remember video playback speed");
        put("video_swipe_gestures", "تنظیم نور و صدا با کشیدن روی صفحه ویدیو", "Swipe for brightness & volume on videos");
        put("gesture_brightness_fmt", "روشنایی: %d%%", "Brightness: %d%%");
        put("gesture_volume_fmt", "صدا: %d%%", "Volume: %d%%");

        put("disable_swipe_reply", "غیرفعال کردن کشیدن پیام برای پاسخ", "Disable swipe to reply");
        put("disable_haptic_feedback", "غیرفعال کردن لرزش و ویبره دکمه‌ها", "Disable haptic vibration");

        put("show_jump_msg_id", "گزینه «پرش به شماره پیام» در منوی چت", "\"Jump to message ID\" in chat menu");
        put("jump_msg_id_action", "پرش به شماره پیام", "Jump to message ID");
        put("jump_msg_id_hint", "شماره پیام (مثلاً 1250)", "Message ID (e.g. 1250)");
        put("jump_action", "برو", "Go");

        put("hide_join_leave_msgs", "مخفی کردن پیام‌های عضویت و خروج در گروه‌ها", "Hide join & leave messages in groups");
        put("show_save_voice_downloads", "گزینه «ذخیره ویس/ویدیومسیج در Downloads»", "\"Save voice/video note\" in menu");
        put("save_voice_action", "ذخیره در Downloads", "Save to Downloads");
        put("save_voice_not_downloaded", "ابتدا ویس یا ویدیومسیج را دانلود کنید", "Please download the voice/video note first");
        put("save_voice_done_fmt", "ذخیره شد: %s", "Saved: %s");
        put("save_voice_failed", "ذخیره فایل ناموفق بود", "Failed to save file");

        put("hide_keyboard_on_scroll", "مخفی کردن خودکار کیبورد هنگام اسکرول چت", "Hide keyboard when scrolling chat");
        put("confirm_external_links", "تأیید و نمایش دامنه قبل از باز کردن لینک خارجی", "Confirm external links (anti-phishing)");
        put("confirm_link_title", "باز کردن لینک خارجی", "Open External Link");
        put("confirm_link_msg_fmt", "دامنه: %s\n\nآدرس کامل:\n%s", "Domain: %s\n\nFull URL:\n%s");
        put("open_link_action", "باز کردن", "Open");

        put("unlimited_photo_zoom", "زوم نامحدود عکس‌ها (تا ۱۰ برابر)", "Unlimited photo zoom (up to 10x)");
        put("show_weekday_dates", "نمایش نام روز هفته در تاریخ جداکننده چت‌ها", "Show weekday in chat date headers");
        put("always_show_proxy_icon", "نمایش دائمی آیکون پروکسی در نوار بالا", "Always show proxy icon in header");

        put("sticker_size", "اندازه استیکرها در چت", "Sticker size in chats");
        put("sticker_size_normal", "عادی (۱۰۰٪)", "Normal (100%)");
        put("sticker_size_medium", "متوسط (۷۸٪)", "Medium (78%)");
        put("sticker_size_small", "کوچک (۶۰٪)", "Small (60%)");
        put("disable_big_emojis", "غیرفعال کردن بزرگ‌نمایی ایموجی‌های تکی", "Disable big single emojis");
        put("hide_similar_channels", "مخفی کردن باکس «کانال‌های مشابه»", "Hide \"Similar Channels\" box");
        put("disable_video_gif_autoplay", "توقف پخش خودکار ویدیوها و گیف‌ها", "Disable video & GIF autoplay");

        put("quick_cache_clean", "پاکسازی سریع کش", "Quick cache cleaner");
        put("cache_calculating", "در حال محاسبه...", "Calculating...");
        put("cache_clean_confirm_fmt", "حدود %s فایل کش موقت پاک شود؟ (پیام‌ها و حساب کاربری شما دست نمی‌خورند.)", "Clear approximately %s of temporary cache? (Your messages and accounts remain intact.)");
        put("cache_clean_done_fmt", "%s فضای خالی آزاد شد", "Freed %s of storage");
        put("cache_already_clean", "کش برنامه خالی است", "Cache is already clean");

        // Phase 7: Search, Stereo/48kHz/256kbps Voice, Progress %, Privacy/Ghost/Anti-Delete, Accessibility & 19 Pro Tools
        put("settings_search_hint", "جستجو در تنظیمات ساراگرام...", "Search Saragram settings...");
        put("settings_search_empty", "تنظیمی با این عبارت پیدا نشد", "No matching settings found");
        put("settings_search_results_fmt", "نتایج جستجو (%d)", "Search results (%d)");
        put("cat_privacy", "حریم خصوصی و حالت روح", "Privacy & Ghost Mode");
        put("cat_privacy_on", "حالت روح فعال", "Ghost active");

        // Studio voice stereo, sample rate, extended bitrates, boost, output, sleep timer
        put("vq_ultra", "فوق‌استودیویی (۱۲۸ کیلوبیت)", "Ultra Studio (128 kbps)");
        put("vq_master", "مسترینگ (۱۹۲ کیلوبیت)", "Mastering (192 kbps)");
        put("vq_max", "حداکثر کیفیت (۲۵۶ کیلوبیت)", "Maximum (256 kbps)");
        put("voice_channel_mode", "حالت کانال ضبط ویس", "Voice recording channels");
        put("vch_auto", "خودکار (استریو در گوشی‌های پشتیبان)", "Auto (Stereo if supported)");
        put("vch_stereo", "استریو (۲ کاناله)", "Stereo (2-channel)");
        put("vch_mono", "مونو (تک‌کاناله)", "Mono (1-channel)");
        put("voice_sample_rate", "سمپل‌ریت ضبط ویس", "Voice sample rate");
        put("voice_volume_boost", "تقویت صدای ویس‌ها و ویدیومسیج‌های کم‌صدا (تا ۲۰۰٪)", "Boost quiet voice & video notes (up to 200%)");
        put("voice_output_mode", "خروجی پخش ویس", "Voice playback output");
        put("vout_auto", "خودکار", "Auto");
        put("vout_speaker", "همیشه بلندگو", "Always speaker");
        put("vout_earpiece", "همیشه گوشی تماس", "Always earpiece");

        put("sleep_timer_title", "تایمر خواب پخش صدا", "Audio sleep timer");
        put("sleep_off", "خاموش", "Off");
        put("sleep_15m", "۱۵ دقیقه", "15 minutes");
        put("sleep_30m", "۳۰ دقیقه", "30 minutes");
        put("sleep_60m", "۶۰ دقیقه", "60 minutes");
        put("sleep_end_track", "پایان همین فایل", "End of current track");
        put("sleep_remaining_fmt", "%d دقیقه باقی‌مانده", "%d min remaining");
        put("sleep_set_fmt", "تایمر خواب تنظیم شد: %s", "Sleep timer: %s");
        put("sleep_triggered", "تایمر خواب تمام شد و پخش متوقف گردید", "Sleep timer finished, playback paused");

        // Upload & download progress %
        put("show_progress_percent", "نمایش و خوانش درصد دانلود و آپلود رسانه‌ها", "Show & announce upload/download percentage");
        put("acc_downloading_pct_fmt", "در حال دانلود %d درصد", "Downloading %d%%");

        // Accessibility: Screen curtain & exact counts
        put("hide_chat_appearance", "مخفی کردن ظاهر گفتگوها و پیام‌ها", "Hide chat & message appearance");
        put("hide_chat_appearance_info", "از ترسیم گفتگوها و پیام‌ها صرف‌نظر می‌کند؛ صفحه‌خوان سریع‌تر می‌شود و صفحه از دید اطرافیان پنهان می‌ماند، در حالی که همه‌چیز برای صفحه‌خوان خوانا است.", "Skips visual drawing of chat lists and messages for faster screen-reader response and visual privacy while keeping everything readable.");
        put("exact_counts", "اعلام تعداد دقیق اعضا و بازدیدها", "Show & announce exact member and view counts");

        // Composer hides, pinned bar, custom download folder, account switcher
        put("hide_send_as_btn", "پنهان کردن دکمه «ارسال به عنوان»", "Hide \"Send As\" button");
        put("hide_ai_editor_btn", "پنهان کردن دکمه ویرایشگر هوش مصنوعی", "Hide AI editor button");
        put("hide_rich_editor_btn", "پنهان کردن دکمه ویرایشگر پیشرفته", "Hide advanced editor button");
        put("hide_pinned_msg", "پنهان کردن پیام سنجاق‌شده در گفتگوها", "Hide pinned message bar in chats");
        put("hide_visual_reactions", "مخفی کردن ری‌اکشن‌های زیر پیام‌ها", "Hide reactions under messages");

        put("custom_download_dir", "پوشه ذخیره فایل‌های دانلودی", "Custom downloads folder");
        put("custom_download_dir_default", "پیش‌فرض سیستم (Downloads)", "System default (Downloads)");
        put("custom_download_dir_saved", "پوشه ذخیره فایل‌ها تنظیم شد", "Custom downloads folder saved");
        put("custom_download_dir_reset", "پوشه دانلود به حالت پیش‌فرض برگشت", "Reset downloads folder to default");
        put("custom_download_dir_reset_action", "بازگشت به پیش‌فرض", "Reset to default");
        put("custom_download_dir_pick_action", "انتخاب پوشه جدید", "Choose folder");

        put("show_account_switcher", "نمایش دکمه تعویض سریع حساب در نوار بالا", "Show quick account switcher in header");
        put("switch_account_title", "تعویض حساب", "Switch Account");
        put("add_account_action", "افزودن حساب جدید", "Add account");

        // Privacy, Ghost, Anti-Delete, Edit History, Sponsor, Ads
        put("sec_ghost_mode", "حالت روح (پیش‌فرض خاموش)", "Ghost Mode (default off)");
        put("ghost_dont_read", "نخواندن پیام‌ها (ارسال نشدن تیک دوم)", "Don't send read receipts");
        put("ghost_dont_type", "مخفی کردن وضعیت در حال نوشتن و ضبط ویس", "Hide typing & recording status");
        put("ghost_stay_offline", "آنلاین نشدن (ماندن در وضعیت آفلاین)", "Stay offline (don't appear online)");
        put("ghost_read_on_send", "خوانده شدن خودکار هنگام ارسال پاسخ", "Mark as read when I reply");
        put("sec_ghost_info", "تمامی گزینه‌های حالت روح به صورت پیش‌فرض خاموش هستند و هر زمان می‌توانید جداگانه روشن یا خاموش کنید.", "All ghost mode options are off by default and can be toggled individually at any time.");

        put("sec_anti_delete", "ضد حذف و تاریخچه ویرایش (آنتی‌دلیت)", "Anti-Delete & Edit History");
        put("anti_delete_enabled", "جلوگیری از حذف پیام‌ها توسط دیگران (آنتی‌دلیت)", "Keep deleted messages locally (Anti-Delete)");
        put("save_edit_history", "ذخیره متن قبلی پیام‌های ویرایش‌شده", "Save previous text of edited messages");
        put("clear_antidelete_data", "پاک‌سازی آرشیو پیام‌های حذف و ویرایش‌شده", "Clear deleted & edit history archive");
        put("clear_antidelete_confirm", "تمام نشانگرهای حذف و تاریخچه ویرایش‌های ذخیره‌شده پاک شوند؟", "Clear all saved deleted markers and edit history?");
        put("clear_antidelete_done", "آرشیو ضد حذف و ویرایش پاک شد", "Anti-delete & edit history cleared");
        put("sec_antidelete_info", "پیام‌هایی که پس از فعال‌سازی حذف شوند با برچسب «حذف‌شده» روی گوشی شما باقی می‌مانند و نسخه‌های قبلی پیام‌های ویرایش‌شده از منوی «تاریخچه ویرایش» و «جزئیات پیام» قابل مشاهده هستند.", "Messages deleted after enabling remain locally with a Deleted tag, and edited versions are viewable in Edit History and Message Details.");
        put("msg_deleted_tag", "حذف‌شده", "Deleted");
        put("msg_details_status", "وضعیت محلی", "Local status");
        put("edit_history_title", "تاریخچه ویرایش‌ها", "Edit History");
        put("edit_history_version_fmt", "نسخه %d (%s):", "Version %d (%s):");
        put("edit_history_current", "نسخه فعلی:", "Current version:");

        put("sec_local_privacy", "حریم خصوصی محلی", "Local Privacy");
        put("local_chat_lock", "قفل اختصاصی چت‌های منتخب با رمز پین", "Per-chat local PIN lock");
        put("chat_lock_change_pin", "تنظیم یا تغییر رمز قفل چت‌ها", "Set or change chat lock PIN");
        put("chat_lock_pin_set", "تنظیم شده", "Set");
        put("chat_lock_pin_not_set", "تنظیم نشده", "Not set");
        put("chat_lock_set_pin_title", "تعیین رمز قفل چت", "Set Chat Lock PIN");
        put("chat_lock_set_pin_hint", "حداقل ۴ رقم وارد کنید", "Enter at least 4 digits");
        put("chat_lock_pin_short", "رمز باید حداقل ۴ رقم باشد", "PIN must be at least 4 digits");
        put("chat_lock_pin_saved", "رمز قفل چت ذخیره شد", "Chat lock PIN saved");
        put("chat_lock_enter_pin_title", "ورود رمز قفل چت", "Enter Chat Lock PIN");
        put("chat_lock_enter_pin_hint", "رمز پین را وارد کنید", "Enter PIN");
        put("chat_lock_wrong_pin", "رمز اشتباه است", "Incorrect PIN");
        put("chat_lock_lock_action", "قفل کردن این گفتگو", "Lock this chat");
        put("chat_lock_unlock_action", "برداشتن قفل این گفتگو", "Unlock this chat");
        put("chat_lock_locked_done", "این گفتگو قفل شد", "Chat locked");
        put("chat_lock_unlocked_done", "قفل این گفتگو برداشته شد", "Chat unlocked");

        put("strip_photo_exif", "حذف اطلاعات محرمانه EXIF (لوکیشن و مدل گوشی) از عکس‌ها", "Strip EXIF metadata (GPS/camera) from photos");
        put("disable_cloud_drafts", "غیرفعال کردن همگام‌سازی پیش‌نویس‌های ابری", "Disable cloud draft synchronization");
        put("disable_search_history", "غیرفعال کردن ذخیره تاریخچه جستجوها", "Disable saving search history");
        put("clear_search_history", "پاک‌سازی یک‌ضربه تاریخچه جستجو", "Clear search history now");
        put("search_history_cleared", "تاریخچه جستجو پاک شد", "Search history cleared");

        put("sec_ads_sponsor", "اسپانسر و تبلیغات (اختیاری)", "Sponsor & Ads (Optional)");
        put("hide_proxy_sponsor", "مخفی کردن کانال اسپانسر پروکسی", "Hide proxy sponsor channel");
        put("disable_ads", "غیرفعال کردن پیام‌های تبلیغاتی تلگرام", "Disable sponsored messages & ads");
        put("sec_ads_sponsor_info", "این گزینه‌ها پیش‌فرض خاموش هستند و صرفاً نمایش محلی کانال حامی پروکسی و تبلیغات را کنترل می‌کنند.", "These options are off by default and control local display of proxy sponsor channels and ads.");

        // 19 Pro Tools strings
        put("auto_split_long_msgs", "تقسیم خودکار پیام‌های طولانی‌تر از ۴۰۹۶ کاراکتر", "Auto-split messages longer than 4096 chars");
        put("show_outgoing_translate", "گزینه «ترجمه متن کادر» قبل از ارسال در منوی چت", "\"Translate draft\" before sending in chat menu");
        put("outgoing_translate_target", "زبان مقصد ترجمه قبل از ارسال", "Outgoing translate target language");
        put("outgoing_translate_action", "ترجمه متن کادر", "Translate draft text");
        put("outgoing_translate_empty", "ابتدا متنی در کادر پیام بنویسید", "Type a message in the input box first");
        put("outgoing_translate_done", "متن کادر ترجمه شد", "Draft text translated");

        put("enable_inline_calc", "ماشین‌حساب هوشمند داخل کادر چت (مثل =250000*12)", "Inline calculator in chat (=250000*12)");
        put("show_text_tools", "ابزار اصلاح سریع متن (اعداد و فاصله‌ها) در منوی چت", "Quick text tools (digits & spacing) in chat menu");
        put("text_tools_title", "ابزارهای اصلاح متن", "Quick Text Tools");
        put("text_tools_empty", "کادر پیام خالی است", "Message input is empty");
        put("text_tool_to_fa_digits", "تبدیل اعداد به فارسی (۱۲۳)", "Convert digits to Persian");
        put("text_tool_to_en_digits", "تبدیل اعداد به انگلیسی (123)", "Convert digits to English");
        put("text_tool_clean_spaces", "حذف فاصله‌های اضافه و مرتب‌سازی خطوط", "Clean extra spaces & blank lines");
        put("text_tool_eval_calc", "محاسبه عبارت ریاضی (=)", "Evaluate math expression");
        put("text_tool_calc_invalid", "عبارت ریاضی معتبر نیست", "Invalid math expression");
        put("text_tools_applied", "اصلاح متن اعمال شد", "Text updated");

        put("show_bookmarks_feature", "فعال کردن بوک‌مارک (نشانه‌گذاری) پیام‌ها", "Enable message bookmarks");
        put("bookmarks_title", "پیام‌های نشانه‌گذاری‌شده", "Bookmarked Messages");
        put("bookmarks_empty", "هنوز پیامی نشانه‌گذاری نکرده‌اید. با فعال کردن بوک‌مارک، از منوی هر پیام می‌توانید آن را اینجا ذخیره کنید.", "No bookmarked messages yet. Enable bookmarks and save any message from its popup menu.");
        put("bookmarks_count_fmt", "نشانه‌ها (%d)", "Bookmarks (%d)");
        put("bookmarks_hint", "برای پرش مستقیم به اصل پیام لمس کنید؛ برای حذف، طولانی نگه دارید.", "Tap a bookmark to jump to the original message; long-press to remove.");
        put("bookmark_add_action", "نشانه‌گذاری پیام", "Bookmark message");
        put("bookmark_remove_action", "حذف نشانه", "Remove bookmark");
        put("bookmark_added", "پیام نشانه‌گذاری شد", "Message bookmarked");
        put("bookmark_removed", "نشانه پیام حذف شد", "Bookmark removed");
        put("bookmark_remove_title", "حذف نشانه پیام", "Remove Bookmark");
        put("bookmark_media_fallback", "پیام رسانه‌ای", "Media message");

        put("enable_reading_pos_memory", "حافظه موقعیت خواندن (برگشت به محل قبلی در چت)", "Reading position memory (return to previous spot)");
        put("read_pos_back_action", "برگشت به محل قبلی خواندن", "Return to previous reading spot");
        put("read_pos_none", "هنوز موقعیت قبلی در این گفتگو ثبت نشده است", "No previous reading position saved in this chat yet");

        put("show_qr_generator", "ساخت سریع QR Code برای پیام، کاربر و کانال", "Quick QR Code generator for messages & profiles");
        put("qr_gen_title", "کد QR", "QR Code");
        put("qr_gen_action", "ساخت کد QR", "Generate QR Code");

        put("show_unread_header", "نمایش تعداد چت‌های خوانده‌نشده در عنوان هدر", "Show unread chats count in header");
        put("show_proxy_ping_header", "نمایش پینگ زنده پروکسی در عنوان هدر", "Show live proxy ping in header");

        put("sec_menu_customizer", "شخصی‌سازی منوی اصلی و تنظیمات", "Menu Customizer");
        put("hide_menu_wallet", "مخفی کردن کیف پول (Wallet)", "Hide Wallet");
        put("hide_menu_premium", "مخفی کردن گزینه پرمیوم در تنظیمات", "Hide Premium in Settings");
        put("hide_menu_calls", "مخفی کردن «تماس‌ها» از منوی اصلی", "Hide Calls from main menu");
        put("hide_menu_contacts", "مخفی کردن «مخاطبین» از منوی اصلی", "Hide Contacts from main menu");
        put("hide_menu_saved", "مخفی کردن «پیام‌های ذخیره‌شده» از منوی اصلی", "Hide Saved Messages from main menu");

        put("selective_cache_clean", "پاک‌سازی انتخابی کش", "Selective cache cleaner");
        put("cache_cat_images", "فقط عکس‌ها", "Photos only");
        put("cache_cat_videos", "فقط ویدیوها", "Videos only");
        put("cache_cat_audio", "فقط ویس‌ها و صداها", "Voices & audio only");
        put("cache_cat_docs", "فقط اسناد و فایل‌ها", "Documents & files only");
        put("cache_cat_older_7d", "فایل‌های کش قدیمی‌تر از ۷ روز", "Cached files older than 7 days");

        // Phase 8 — Biometric Chat Lock, 30 World-Class Features, 1000-Select & Local GIFs
        put("chat_lock_biometric", "باز کردن قفل چت با اثر انگشت", "Unlock chat lock with fingerprint");
        put("chat_lock_biometric_title", "بازگشایی با اثر انگشت", "Unlock with Biometrics");
        put("chat_lock_biometric_sub", "برای ورود به این چت اثر انگشت خود را لمس کنید", "Touch the fingerprint sensor to open this chat");
        put("chat_lock_vault_biometric_sub", "برای باز کردن پوشه چت‌های مخفی اثر انگشت را لمس کنید", "Touch the fingerprint sensor to open Hidden Chats Vault");
        put("chat_lock_use_pin", "ورود با رمز PIN", "Use PIN");
        put("chat_lock_decoy_pin", "تنظیم رمز جعلی اضطراری (پوشه مخفی)", "Set emergency decoy PIN (Hidden Vault)");
        put("chat_lock_decoy_hint", "رمز دوم (حداقل ۴ رقم، متفاوت از رمز اصلی)", "Secondary PIN (min 4 digits, different from main)");
        put("chat_lock_decoy_saved", "رمز جعلی اضطراری ذخیره شد.", "Decoy PIN saved.");
        put("chat_lock_decoy_same_err", "رمز جعلی باید با رمز اصلی متفاوت باشد.", "Decoy PIN must be different from main PIN.");
        put("chat_lock_decoy_cleared", "رمز جعلی حذف شد.", "Decoy PIN cleared.");

        put("extended_msg_selection", "افزایش محدودیت انتخاب پیام (تا ۱۰۰۰ پیام)", "Extended message selection (up to 1000 messages)");
        put("batch_processing_fmt", "در حال پردازش %1$d پیام در دسته‌های ۱۰۰تایی...", "Processing %1$d messages in 100-item batches...");
        put("batch_done_fmt", "عملیات روی %1$d پیام انجام شد.", "Completed on %1$d messages.");

        put("local_gifs_enabled", "گنجینه محلی گیف نامحدود", "Local unlimited favorite GIFs");
        put("local_gifs_title", "گیف‌های محلی من", "My Local GIFs");
        put("local_gifs_save_action", "ذخیره در گیف‌های محلی", "Save to Local GIFs");
        put("local_gifs_saved", "گیف در گنجینه محلی ذخیره شد.", "GIF saved to local vault.");
        put("local_gifs_empty", "هنوز گیفی در گنجینه محلی ذخیره نکرده‌اید.", "No local GIFs saved yet.");
        put("local_gifs_count_fmt", "%1$d گیف ذخیره‌شده محلی", "%1$d locally saved GIFs");
        put("local_gifs_sent", "گیف ارسال شد.", "GIF sent.");
        put("local_gifs_remove_title", "حذف گیف محلی", "Remove local GIF");

        put("screenshot_alert_enabled", "هشدار و ثبت محلی اسکرین‌شات (چت مخفی و مدیای یک‌بارمصرف)", "Screenshot alert & local log (Secret Chats / view-once)");
        put("screenshot_log_title", "تاریخچه محلی اسکرین‌شات‌ها", "Local screenshot log");
        put("screenshot_log_empty", "هنوز هیچ اسکرین‌شاتی ثبت نشده است.", "No screenshots recorded yet.");
        put("screenshot_detected_fmt", "هشدار: %1$s از گفتگو اسکرین‌شات گرفت!", "Alert: %1$s took a screenshot!");
        put("no_forwards_shortcut", "میانبر محافظت محتوا (جلوگیری از اسکرین‌شات/فوروارد)", "Content protection shortcut (disable sharing)");
        put("no_forwards_action", "محافظت محتوا (قفل اسکرین‌شات/فوروارد)", "Content Protection (No Sharing)");
        put("no_forwards_enabled_msg", "درخواست فعال‌سازی محافظت محتوا ارسال شد.", "Content protection enable requested.");
        put("no_forwards_disabled_msg", "محافظت محتوا غیرفعال شد.", "Content protection disabled.");

        // Category 1 — Smart Chat
        put("show_quick_replies", "پاسخ‌های آماده و سریع (Quick Replies)", "Quick Replies & saved templates");
        put("quick_replies_action", "درج پاسخ آماده", "Insert Quick Reply");
        put("quick_replies_manage", "مدیریت پاسخ‌های آماده", "Manage Quick Replies");
        put("quick_replies_empty", "هنوز پاسخ آماده‌ای ثبت نشده است.", "No quick replies saved yet.");
        put("quick_replies_add", "افزودن پاسخ آماده جدید", "Add new quick reply");
        put("quick_replies_title_hint", "عنوان کوتاه (مثلاً شماره کارت)", "Short title (e.g. Bank Card)");
        put("quick_replies_body_hint", "متن کامل پیام", "Full message text");
        put("quick_replies_saved", "پاسخ آماده ذخیره شد.", "Quick reply saved.");

        put("auto_sig_title", "امضای خودکار پیام‌ها و کانال", "Auto signature");
        put("auto_sig_off", "خاموش", "Off");
        put("auto_sig_channels", "فقط در کانال‌ها", "Channels only");
        put("auto_sig_all", "در همه چت‌ها و کانال‌ها", "All chats & channels");
        put("auto_sig_text_title", "متن امضای خودکار", "Auto signature text");
        put("auto_sig_text_hint", "مثلاً @avanet_team یا نام شما", "e.g. @avanet_team or your name");

        put("show_multi_send", "ارسال همزمان به چند چت (Multi-Send)", "Multi-Send to multiple chats");
        put("multi_send_action", "ارسال همزمان به چند چت", "Multi-Send");
        put("multi_send_msg_hint", "متن پیام برای ارسال همزمان...", "Message text to send to selected chats...");
        put("multi_send_pick_chats", "انتخاب چت‌های مقصد", "Select destination chats");
        put("multi_send_done_fmt", "پیام به %1$d چت ارسال شد.", "Sent message to %1$d chats.");
        put("multi_send_none", "هیچ چتی انتخاب نشد.", "No chats selected.");

        put("show_quick_format", "نوار قالب‌بندی سریع در چت (اسپویلر/نقل‌قول/کد)", "Quick Format tool (Spoiler/Quote/Code/Bold)");
        put("quick_format_action", "قالب‌بندی سریع متن", "Quick Format Text");
        put("fmt_spoiler", "مخفی کردن (اسپویلر)", "Spoiler (Hide)");
        put("fmt_quote", "نقل‌قول (Quote)", "Block Quote");
        put("fmt_mono", "کد (Monospace)", "Monospace / Code");
        put("fmt_bold", "ضخیم (Bold)", "Bold");
        put("fmt_italic", "کج (Italic)", "Italic");
        put("fmt_strike", "خط‌خورده (Strikethrough)", "Strikethrough");
        put("fmt_underline", "زیرخط (Underline)", "Underline");
        put("fmt_applied", "قالب‌بندی اعمال شد.", "Formatting applied.");

        put("show_edit_time_jump_orig", "ساعت دقیق ویرایش و پرش به پیام اصلی فوروارد", "Exact edit time & jump to original forwarded post");
        put("jump_original_post", "رفتن به پیام اصلی", "Jump to Original Message");
        put("edited_at_fmt", "ویرایش %1$s", "edited %1$s");

        // Category 2 — Media, Audio & Speed
        put("show_transfer_speed", "نمایش زنده سرعت دانلود و آپلود (KB/s - MB/s)", "Live download/upload speed meter");
        put("acc_speed_suffix_fmt", "، سرعت %1$s", ", speed %1$s");

        put("equalizer_title", "اکولایزر صوتی ۵ بانده", "5-Band Audio Equalizer");
        put("eq_off", "خاموش (نرمال)", "Off (Flat)");
        put("eq_voice", "شفاف‌سازی ویس و پادکست", "Voice Clarity / Podcast");
        put("eq_bass", "بیس قوی", "Bass Boost");
        put("eq_music", "موسیقی زنده", "Music Bright");
        put("eq_treble", "زیر و شفاف", "Treble Boost");
        put("eq_custom", "تنظیم دستی ۵ باند", "Custom 5-Band");
        put("eq_custom_edit", "تنظیم اسلایدرهای دستی", "Adjust custom sliders");
        put("eq_applied", "اکولایزر اعمال شد.", "Equalizer preset applied.");

        put("precision_speeds", "سرعت‌های پخش دقیق (0.5x تا 3.0x)", "Precision playback speeds (0.5x to 3.0x)");
        put("speed_picker_title", "انتخاب سرعت پخش", "Select Playback Speed");

        put("headset_auto_pause", "مکث خودکار هنگام قطع هندزفری و محافظت ضبط", "Auto-pause on headset disconnect & record guard");
        put("acc_headset_disconnected_paused", "هندزفری قطع شد؛ پخش صدا متوقف شد.", "Headset disconnected; playback paused.");

        put("export_voice_custom_name", "ذخیره و اشتراک ویس با نام دلخواه", "Export/share voice with custom name");
        put("export_voice_action", "ذخیره ویس با نام دلخواه", "Export Voice (Custom Name)");
        put("export_voice_name_hint", "نام فایل (بدون پسوند)", "File name (without extension)");
        put("export_and_share", "ذخیره و اشتراک", "Save & Share");

        // Category 3 — Security & Privacy
        put("hidden_chats_enabled", "پوشه چت‌های مخفی (Hidden Vault)", "Hidden Chats Vault");
        put("hidden_chats_title", "پوشه چت‌های مخفی", "Hidden Chats Vault");
        put("hidden_chats_open", "باز کردن پوشه چت‌های مخفی", "Open Hidden Chats Vault");
        put("hidden_chat_hide_action", "مخفی کردن چت در پوشه مخفی", "Hide Chat in Vault");
        put("hidden_chat_unhide_action", "خارج کردن از پوشه مخفی", "Unhide Chat");
        put("hidden_chat_hidden_done", "چت به پوشه مخفی منتقل شد. برای باز کردن روی عنوان ساراگرام نگه دارید.", "Chat moved to Hidden Vault. Long-press header title to open.");
        put("hidden_chat_unhidden_done", "چت از پوشه مخفی خارج شد.", "Chat removed from Hidden Vault.");
        put("hidden_chats_empty", "هیچ چت مخفی وجود ندارد.", "No hidden chats.");
        put("hidden_chats_hint", "روی هر چت بزنید تا باز شود؛ نگه دارید تا از حالت مخفی خارج شود.", "Tap a chat to open; long-press to unhide.");

        put("hide_locked_notif_preview", "مخفی کردن فرستنده و متن چت‌های قفل‌شده در نوتیفیکیشن", "Hide locked/hidden chat details in notifications");
        put("screen_security_flag", "قفل اسکرین‌شات و محو کردن در برنامه‌های اخیر", "Block screenshots & hide in Recent Apps");
        put("screen_security_applied", "محافظت صفحه اعمال شد.", "Screen security updated.");

        put("contact_change_tracker", "ثبت محلی تغییرات نام و پروفایل مخاطبین", "Track contact name & bio changes locally");
        put("contact_history_title", "تاریخچه تغییرات پروفایل", "Profile Change History");
        put("contact_history_empty", "هنوز تغییری برای این مخاطب ثبت نشده است.", "No changes recorded for this contact yet.");
        put("contact_changed_notice_fmt", "تغییر پروفایل ثبت شد: %1$s", "Profile change logged: %1$s");

        // Category 4 — Search, Group Tools & Reminders
        put("message_reminder_enabled", "یادآور محلی روی پیام‌ها (Alarm Reminder)", "Local message reminders");
        put("reminders_title", "یادآورهای فعال پیام‌ها", "Active Message Reminders");
        put("reminder_set_action", "تنظیم یادآور برای این پیام", "Set Reminder");
        put("reminder_15m", "۱۵ دقیقه دیگر", "In 15 minutes");
        put("reminder_30m", "۳۰ دقیقه دیگر", "In 30 minutes");
        put("reminder_1h", "۱ ساعت دیگر", "In 1 hour");
        put("reminder_3h", "۳ ساعت دیگر", "In 3 hours");
        put("reminder_tomorrow", "فردا ساعت ۹ صبح", "Tomorrow at 9:00 AM");
        put("reminder_custom_min", "دقیقه دلخواه...", "Custom minutes...");
        put("reminder_custom_hint", "چند دقیقه دیگر یادآوری شود؟", "Remind in how many minutes?");
        put("reminder_scheduled_fmt", "یادآور برای %1$s تنظیم شد.", "Reminder scheduled for %1$s.");
        put("reminder_notif_title", "یادآور پیام ساراگرام", "Saragram Message Reminder");
        put("reminders_empty", "هیچ یادآور فعالی وجود ندارد.", "No active reminders.");
        put("reminder_cancelled", "یادآور لغو شد.", "Reminder cancelled.");

        put("jalali_date_jump", "پرش مستقیم به تاریخ شمسی در چت", "Jump to Jalali date in chat");
        put("jalali_jump_action", "پرش به تاریخ شمسی", "Jump to Jalali Date");
        put("jalali_year", "سال شمسی", "Jalali Year");
        put("jalali_month", "ماه", "Month");
        put("jalali_day", "روز", "Day");

        put("entity_extractor", "استخراج هوشمند لینک‌ها، آیدی‌ها و شماره‌ها", "Smart link, mention & phone extractor");
        put("extract_entities_action", "استخراج لینک‌ها و شماره‌ها", "Extract Links & Numbers");
        put("extract_entities_none", "لینک، آیدی یا شماره‌ای در این پیام پیدا نشد.", "No links, mentions, or phone numbers found.");
        put("extract_copy_all", "کپی همه موارد", "Copy All");

        put("smart_quick_tabs", "تب‌های فیلتر هوشمند آماده (خوانده‌نشده/شخصی/گروه/کانال)", "Smart quick filter tabs (Unread/Users/Groups/Channels)");
        put("tab_all", "همه", "All");
        put("tab_unread", "خوانده‌نشده", "Unread");
        put("tab_users", "شخصی", "Users");
        put("tab_groups", "گروه‌ها", "Groups");
        put("tab_channels", "کانال‌ها", "Channels");
        put("tab_bots", "ربات‌ها", "Bots");

        put("chat_analytics", "داشبورد آمار محلی چت", "Local chat analytics");
        put("chat_analytics_action", "آمار محلی این چت", "Chat Analytics");
        put("chat_analytics_empty", "پیامی برای تحلیل در حافظه فعلی چت نیست.", "No loaded messages to analyze.");

        // Category 5 — Visuals, Fonts & Customization
        put("amoled_pitch_black", "حالت مشکی مطلق AMOLED (در تم شب)", "True Pitch-Black AMOLED mode (Dark theme)");
        put("custom_header_title", "نام دلخواه عنوان بالای صفحه اصلی", "Custom main header title");
        put("custom_header_hint", "خالی بگذارید تا «ساراگرام» نمایش داده شود", "Leave empty for default Saragram title");
        put("bubble_radius_title", "انحنای گوشه حباب پیام‌ها", "Message bubble corner radius");
        put("compact_dialog_list", "حالت فشرده لیست چت‌ها", "Compact chat list layout");

        put("chat_quick_action_title", "دکمه اکشن سریع در نوار بالای چت", "Chat header quick action button");
        put("qa_off", "خاموش", "Off");
        put("qa_ghost", "تغییر سریع حالت روح", "Toggle Ghost Mode");
        put("qa_voice_changer", "تغییر صدای ویس", "Voice Changer");
        put("qa_bookmarks", "بوک‌مارک‌های من", "My Bookmarks");
        put("qa_saved", "پیام‌های ذخیره‌شده", "Saved Messages");
        put("qa_quick_replies", "درج پاسخ آماده", "Insert Quick Reply");
        put("qa_auto_read", "خواندن خودکار پیام‌ها", "Toggle Auto-Read");

        put("font_weight_title", "ضخامت (وزن) فونت برنامه", "App font weight");
        put("font_weight_normal", "عادی (Normal)", "Normal");
        put("font_weight_medium", "متوسط (Medium)", "Medium");
        put("font_weight_bold", "ضخیم (Bold)", "Bold");
        put("extended_font_size", "اندازه فونت گسترده چت (10 تا 36)", "Extended chat font size (10–36)");

        // Category 6 — Smart Accessibility & Productivity
        put("talkback_noise_cleaner", "پاکساز کاراکترهای تزئینی و ایموجی تکراری در صفحه‌خوان", "Clean decorative symbols & repeated emojis for TalkBack");
        put("auto_read_incoming", "خواندن خودکار پیام‌های جدید در چت باز", "Auto-read incoming messages in open chat");
        put("auto_read_on", "خواندن خودکار پیام‌های جدید روشن شد.", "Auto-read incoming messages enabled.");
        put("auto_read_off", "خواندن خودکار پیام‌های جدید خاموش شد.", "Auto-read incoming messages disabled.");

        put("smart_chat_status", "اعلام خلاصه وضعیت چت با صفحه‌خوان", "Smart chat status announcer");
        put("smart_chat_status_action", "خلاصه وضعیت این چت", "Chat Status Summary");

        put("quick_notes_title", "دفترچه یادداشت و چک‌لیست ساراگرام", "Saragram Quick Notes & To-Do");
        put("quick_notes_add", "یادداشت یا کار جدید", "New note or to-do");
        put("quick_notes_empty", "هنوز یادداشتی ثبت نکرده‌اید.", "No notes or to-dos yet.");
        put("quick_notes_hint_title", "عنوان یادداشت", "Note title");
        put("quick_notes_hint_body", "متن یادداشت (اختیاری)", "Note content (optional)");
        put("quick_notes_is_todo", "تبدیل به آیتم چک‌لیست (تیک‌دار)", "Make this a checkable to-do item");
        put("quick_notes_pin", "پین کردن به بالا", "Pin to top");
        put("quick_notes_export", "ذخیره همه یادداشت‌ها در TXT", "Export all notes to TXT");
        put("quick_notes_exported_fmt", "یادداشت‌ها در %1$s ذخیره شد.", "Notes exported to %1$s.");

        put("chat_exporter", "خروجی متنی چت (TXT با تاریخ شمسی)", "Local chat exporter (TXT with Jalali dates)");
        put("chat_export_action", "خروجی متنی این چت (TXT)", "Export Chat to TXT");
        put("chat_export_done_fmt", "%1$d پیام در %2$s ذخیره شد.", "Exported %1$d messages to %2$s.");
        put("chat_export_failed", "خطا در خروجی گرفتن از چت.", "Failed to export chat.");
        put("copy_text", "کپی متن", "Copy text");

        // Phase 9 — Proxy Telegram Channels & Unfiltered Mirrors, Timed Media, Anti-Delete Style & Call Scheduling
        put("proxy_fetch_tg_channels", "دریافت پروکسی سریع از کانال‌های تلگرام", "Fetch fresh proxies from Telegram channels");
        put("proxy_use_tg_channels", "استفاده خودکار از کانال‌های پروکسی تلگرام", "Auto-harvest proxies from Telegram channels");
        put("proxy_tg_channels_list", "کانال‌های پروکسی تلگرام", "Telegram proxy channels");
        put("proxy_tg_channels_hint", "نام کاربری کانال‌ها را با کاما جدا کنید (مثلاً ProxyMTProto, MTP_roto)", "Comma-separated channel usernames (e.g. ProxyMTProto, MTP_roto)");
        put("proxy_status_fetching_channels", "در حال دریافت پروکسی از کانال‌های تلگرام...", "Fetching proxies from Telegram channels...");
        put("proxy_sources_info", "ساراگرام علاوه بر میرورهای بدون فیلتر و مستقیم، به‌طور خودکار پروکسی‌های تازه را از کانال‌های تلگرام ذخیره می‌کند تا حتی بدون فیلترشکن سریع‌ترین پروکسی در دسترس باشد.", "Saragram combines unfiltered mirrors, direct feeds, and Telegram proxy channels with local caching so fast proxies load reliably even without a VPN.");
        put("reset_default", "بازگشت به پیش‌فرض", "Reset to default");

        put("save_timed_media_enabled", "دکمه ذخیره عکس و ویدیوی تایم‌دار (یک‌بار مصرف)", "Save button for timed / view-once media");
        put("allow_timed_media_screenshot", "اجازه اسکرین‌شات در صفحه مدیای تایم‌دار", "Allow screenshots in timed media viewer");
        put("save_timed_media_action", "ذخیره مدیای تایم‌دار", "Save timed media");
        put("save_timed_media_done_fmt", "با موفقیت ذخیره شد: %1$s", "Saved successfully: %1$s");
        put("save_timed_media_failed", "ذخیره مدیای تایم‌دار ناموفق بود.", "Failed to save timed media.");

        put("antidelete_style_title", "شخصی‌سازی ظاهر پیام‌های حذف‌شده", "Deleted message appearance");
        put("sec_antidelete_style", "ظاهر و رنگ پیام‌های حذف‌شده (آنتی‌دلیت)", "Deleted message style (Anti-Delete)");
        put("antidelete_style_enabled", "کمرنگ شدن و استایل سفارشی پیام‌های حذف‌شده", "Dim & style deleted messages");
        put("antidelete_opacity", "درصد شفافیت / پررنگی پیام حذف‌شده", "Deleted message opacity");
        put("antidelete_tag_color", "رنگ برچسب حذف‌شده", "Deleted tag color");
        put("antidelete_bubble_tint", "رنگ پس‌زمینه / هایلایت حباب پیام", "Bubble highlight tint color");
        put("antidelete_bubble_tint_alpha", "شدت رنگ هایلایت حباب", "Bubble highlight intensity");
        put("antidelete_custom_tag", "متن دلخواه برچسب حذف‌شده", "Custom deleted label text");
        put("antidelete_strikethrough", "خط‌خورده کردن متن پیام حذف‌شده", "Strikethrough deleted message text");
        put("antidelete_style_reset", "بازگردانی ظاهر پیام‌های حذف‌شده به پیش‌فرض", "Reset deleted message style to default");
        put("antidelete_style_reset_done", "تنظیمات ظاهر پیام‌های حذف‌شده به پیش‌فرض برگشت.", "Deleted message style reset to default.");
        put("antidelete_style_info", "می‌توانید میزان کمرنگی (۲۵٪ تا ۱۰۰٪)، رنگ برچسب، رنگ هایلایت حباب، متن برچسب و خط‌خوردگی پیام‌های پاک‌شده را دقیقاً به سلیقه خود تنظیم کنید.", "Customize opacity (25%–100%), tag color, bubble highlight tint, custom label text, and strikethrough for anti-deleted messages.");
        put("antidelete_color_default", "پیش‌فرض پوسته", "Theme default");
        put("antidelete_color_none", "بدون رنگ (فقط کمرنگ)", "None (dim only)");
        put("antidelete_color_red", "قرمز", "Red");
        put("antidelete_color_crimson", "زرشکی ساراگرام", "Saragram Crimson");
        put("antidelete_color_orange", "نارنجی", "Orange");
        put("antidelete_color_amber", "کهربایی / زرد", "Amber");
        put("antidelete_color_purple", "بنفش", "Purple");
        put("antidelete_color_blue", "آبی", "Blue");
        put("antidelete_color_teal", "سبزآبی", "Teal");
        put("antidelete_color_gray", "خاکستری", "Gray");
        put("antidelete_color_custom_hex", "کد رنگ دلخواه (Hex)", "Custom Hex color");
        put("antidelete_color_hex_invalid", "کد رنگ نامعتبر است. نمونه درست: #E53935", "Invalid hex color. Example: #E53935");

        put("call_schedule_action", "زمان‌بندی تماس", "Schedule Call");
        put("call_schedule_title", "زمان‌بندی تماس خصوصی", "Schedule Private Call");
        put("call_schedule_voice", "تماس صوتی", "Voice Call");
        put("call_schedule_video", "تماس تصویری", "Video Call");
        put("call_schedule_hour", "ساعت", "Hour");
        put("call_schedule_minute", "دقیقه", "Minute");
        put("call_schedule_send_reminder", "ارسال پیام یادآور خودکار به مخاطب", "Send automatic reminder message to contact");
        put("call_schedule_confirm", "ثبت زمان‌بندی", "Schedule");
        put("call_schedule_past_error", "لطفاً زمانی در آینده انتخاب کنید.", "Please select a future date and time.");
        put("call_schedule_done_fmt", "تماس با %1$s برای %2$s زمان‌بندی شد.", "Call with %1$s scheduled for %2$s.");
        put("call_schedule_reminder_msg_fmt", "یادآوری تماس: یک %1$s برای %2$s زمان‌بندی شده است.", "Call reminder: A %1$s has been scheduled for %2$s.");
        put("call_schedule_notif_title", "زمان تماس فرا رسید", "Scheduled Call");
        put("call_schedule_notif_voice", "برای شروع تماس صوتی ضربه بزنید", "Tap to start your scheduled voice call");
        put("call_schedule_notif_video", "برای شروع تماس تصویری ضربه بزنید", "Tap to start your scheduled video call");
        put("call_schedule_start_now", "برقراری تماس", "Start Call");
        put("call_schedule_open_chat", "باز کردن چت", "Open Chat");
        put("call_schedule_manager_title", "تماس‌های زمان‌بندی‌شده", "Scheduled Calls");
        put("call_schedule_empty", "هیچ تماس زمان‌بندی‌شده فعالی ندارید. از منوی چت خصوصی یا پروفایل مخاطب می‌توانید تماس زمان‌بندی کنید.", "No upcoming scheduled calls. Open any private chat or user profile menu to schedule a call.");
        put("call_schedule_cancelled", "زمان‌بندی تماس لغو شد.", "Scheduled call cancelled.");
        put("call_scheduler_enabled", "نمایش گزینه زمان‌بندی تماس خصوصی در چت و پروفایل", "Show 1-on-1 call scheduling in chat & profile");

        put("allow_restricted_content", "کپی، ذخیره، اسکرین‌شات و ارسال از کانال‌های محدودشده", "Allow copy, save, screenshot & resend in restricted chats");
        put("restricted_media_downloading", "فایل مدیا هنوز دانلود نشده بود؛ دانلود آن شروع شد. پس از تکمیل دوباره ارسال کنید.", "Media wasn't downloaded yet; download started. Resend once completed.");

        // --- Saragram v2.0.0: 9 Clean Categories ---
        put("cat_appearance", "ظاهر، تم و فونت", "Appearance, Themes & Fonts");
        put("cat_custom_lang", "زبان و متن‌های سفارشی", "Custom Language & UI Text");
        put("cat_chats_only", "چت و پیام‌ها", "Chats & Messages");
        put("cat_media_audio", "صدا، ویس و رسانه", "Audio, Voice & Media");
        put("cat_tools", "ابزارها و امکانات حرفه‌ای", "Pro Tools & Utilities");
        put("cat_about_updates", "به‌روزرسانی، بکاپ و درباره", "Updates, Backup & About");
        put("secret_admin_panel_btn", "ورود به پنل مدیریت ساراگرام", "Open Saragram Admin Panel");
        put("secret_admin_panel_sub", "دسترسی ویژه مدیران مجاز", "Authorized admin access");

        // What's New Confirmation Dialog
        put("whats_new_menu", "چه خبر در این نسخه؟", "What's New in This Version");
        put("whats_new_title_fmt", "چه خبر در ساراگرام v%s؟", "What's New in Saragram v%s?");
        put("whats_new_confirm", "تأیید و ادامه", "Confirm & Continue");
        put("whats_new_v2_body",
                "به ساراگرام نسخه ۲.۰.۰ خوش آمدید!\n\n"
                + "• ارتقای هسته به آخرین نسخه رسمی تلگرام (13.4.6)\n"
                + "• مرتب‌سازی کامل تنظیمات ساراگرام در ۹ دسته‌بندی شفاف و رفع سرریز متن‌ها\n"
                + "• زبان و متن‌های سفارشی (Custom Language): تغییر دلخواه نام دکمه‌ها و وضعیت‌ها مثل «ضبط پیام صوتی»\n"
                + "• اتصال هوشمند به پنل اختصاصی: پروکسی‌های VIP لایه اول، اعلان‌ها، فونت و پک زبان ابری و ارسال گزارش\n"
                + "• ابزار کامل انکد و دیکد (Base64، Base32، Hex، Binary، URL، Morse، هش و رمزنگاری AES-256)\n"
                + "• ادغام گیف‌های محلی مستقیم در پنل ایموجی/گیف + افزودن از گالری و انتقال یکجای گیف‌های ابری\n"
                + "• ۱۵ قابلیت تخصصی دسترس‌پذیری صفحه‌خوان (پیمایش یک‌سوایپی پیام‌های طولانی، خواندن کامل آرا و درصد نظرسنجی‌ها، ترتیب خواندن، خلاصه‌ساز لینک، OCR، کلیدهای ولوم، سکوت هوشمند و...)\n"
                + "• ۴۷ قابلیت حرفه‌ای جدید: پین محلی نامحدود، زمان‌بندی شمسی، پاسخ‌گوی خودکار، کارت نقل‌قول، ارسال موزیک به عنوان ویس، برش ویس، افکت‌های جدید تغییر صدا، تکرار A-B، مزاحم‌نشوید زمان‌بندی‌شده، ضداسپم پی‌وی، قفل با تکان دادن گوشی با تنظیم حساسیت، اسکرین‌شات امن، تبدیل رایگان ویس به متن، متن به ویس، اسکنر QR، حالت مطالعه، پروفایل‌های آماده تنظیمات و بیشتر!",
                "Welcome to Saragram v2.0.0!\n\n"
                + "• Upgraded core to Telegram Android 13.4.6\n"
                + "• Reorganized Settings into 9 clean categories with wrapped multiline text\n"
                + "• Pro Custom Language editor (customize any UI label while keeping Saragram branding)\n"
                + "• Private backend integration: Layer-1 VIP proxies, announcements, cloud fonts/packs & feedback\n"
                + "• Full Encode/Decode & AES-256 Encryption toolkit in Tools and Message menus\n"
                + "• Local GIFs directly inside Emoji/GIF panel + gallery importer & cloud GIF copy\n"
                + "• 15 Screen-Reader Accessibility upgrades (single-swipe long messages, exact poll vote & percentage reader, custom reading order, link summarizer, OCR, volume keys, auto-silence & more)\n"
                + "• 47 new Pro features across Chats, Audio, Privacy, Appearance & Productivity!");

        // Custom Language Strings
        put("custom_lang_sec_main", "تنظیمات زبان سفارشی", "Custom Language Settings");
        put("custom_lang_enable", "فعال‌سازی زبان سفارشی", "Enable custom language");
        put("custom_lang_add_word", "افزودن قانون جایگزینی کلمه سراسری", "Add global word replacement");
        put("custom_lang_fun_preset", "اعمال پک آماده طنز فارسی (مثلاً زر زدن)", "Apply Fun Persian Preset");
        put("custom_lang_brand_lock_info", "می‌توانید تمام دکمه‌ها و متن‌های برنامه (مثل «ضبط پیام صوتی» یا «در حال نوشتن») را به دلخواه عوض کنید. نام و برند «ساراگرام» همیشه محافظت‌شده باقی می‌ماند.", "Customize any button, status, or label across the app. Saragram branding always stays protected.");
        put("custom_lang_word_rules", "قوانین جایگزینی سراسری فعال", "Active Global Word Rules");
        put("custom_lang_sec_packs", "پک‌های زبان و اشتراک‌گذاری", "Language Packs & Sharing");
        put("custom_lang_export", "خروجی فایل پک زبان (.json)", "Export language pack (.json)");
        put("custom_lang_import", "ورودی فایل پک زبان (.json)", "Import language pack (.json)");
        put("custom_lang_reset", "بازگردانی همه متون به حالت عادی", "Reset all custom texts");
        put("custom_lang_search_hint", "جستجو در متون برنامه (مثلاً ضبط، ارسال...)", "Search app strings...");
        put("custom_lang_find_hint", "متن فعلی (مثلاً ضبط پیام صوتی)", "Original text");
        put("custom_lang_replace_hint", "متن دلخواه جدید (مثلاً زر زدن)", "New custom text");
        put("custom_lang_applied", "تغییرات زبان سفارشی اعمال شد.", "Custom language applied.");
        put("custom_lang_reset_done", "همه متون به حالت عادی برگشتند.", "All custom texts reset.");
        put("custom_lang_restore_one", "پیش‌فرض", "Default");
        put("custom_lang_brand_protected", "نام و برند «ساراگرام» قابل تغییر نیست.", "Saragram branding cannot be overwritten.");
        put("custom_lang_exported", "فایل پک زبان با موفقیت ذخیره شد.", "Language pack exported.");
        put("custom_lang_imported", "پک زبان با موفقیت وارد و فعال شد.", "Language pack imported and applied.");
        put("custom_lang_import_failed", "فایل پک زبان نامعتبر است.", "Invalid language pack file.");
        put("cloud_lang_packs", "دریافت پک‌های زبان آنلاین از سرور", "Download Online Language Packs");
        put("cloud_lang_empty", "فعلاً پک زبان آنلاینی روی سرور منتشر نشده است.", "No cloud language packs available yet.");
        put("cloud_fonts_title", "دریافت فونت‌های فارسی آنلاین از سرور", "Download Online Fonts");
        put("cloud_fonts_empty", "فعلاً فونت آنلاینی روی سرور منتشر نشده است.", "No cloud fonts available yet.");

        // Panel Bug Report
        put("bug_report_title", "ارسال گزارش باگ یا پیشنهاد به سازنده", "Send Bug Report or Feedback");
        put("bug_report_hint", "توضیح مشکل یا پیشنهاد خود را بنویسید...", "Describe the issue or suggestion...");
        put("bug_report_contact_hint", "آیدی تلگرام یا راه ارتباطی (اختیاری)", "Telegram username or contact (optional)");
        put("bug_report_short", "لطفاً توضیح بیشتری بنویسید.", "Please enter a longer message.");
        put("bug_report_sent", "گزارش شما با موفقیت به سازنده ارسال شد.", "Feedback sent successfully.");
        put("bug_report_failed", "ارسال گزارش ناموفق بود؛ اتصال اینترنت را بررسی کنید.", "Failed to send report.");

        // Encode / Decode Toolkit
        put("codec_title", "ابزار انکد، دیکد و رمزنگاری", "Encode, Decode & Encryption");
        put("codec_menu_action", "دیکد / انکد پیام", "Decode / Encode");
        put("codec_auto_decode", "تشخیص خودکار و دیکد سریع", "Auto-Detect & Decode");
        put("codec_open_full", "باز کردن صفحه کامل ابزار انکد/دیکد", "Open Full Codec Studio");
        put("codec_input_hint", "متن ورودی را اینجا بنویسید یا پیست کنید...", "Enter or paste text here...");
        put("codec_output_hint", "خروجی اینجا نمایش داده می‌شود...", "Result appears here...");
        put("codec_aes_pass_hint", "کلید / رمز عبور برای AES-256 (اختیاری)", "Password for AES-256 (optional)");
        put("codec_result_title", "نتیجه تبدیل", "Result");
        put("codec_insert_chat", "قرار دادن در کادر پیام", "Insert into chat");
        put("codec_input_empty", "متن ورودی خالی است.", "Input text is empty.");
        put("codec_auto_failed", "کد قابل تشخیصی (Base64/Hex/Binary/URL/Morse) پیدا نشد.", "No encoded format detected.");
        put("codec_aes_wrong_pass", "رمز عبور اشتباه یا متن رمزنگاری‌شده نامعتبر است.", "Wrong password or invalid encrypted text.");
        put("codec_failed", "تبدیل انجام نشد؛ فرمت ورودی را بررسی کنید.", "Conversion failed; check input format.");

        // Local GIFs Enhancements
        put("local_gifs_in_emoji", "نمایش دکمه گیف‌های محلی داخل پنل ایموجی و گیف", "Show Local GIFs button inside Emoji/GIF panel");
        put("local_gifs_import_gallery", "افزودن گیف یا ویدیو از حافظه گوشی", "Import GIF/MP4 from phone storage");
        put("local_gifs_copy_cloud", "کپی یکجای گیف‌های ابری اکانت به خزانه محلی", "Copy all downloaded cloud GIFs here");
        put("local_gifs_copied_fmt", "%d گیف به خزانه محلی اضافه شد.", "Added %d GIF(s) to Local Vault.");
        put("local_gifs_btn_short", "گیف محلی", "Local GIFs");

        // 15 Blind & Screen-Reader Accessibility Strings
        put("a11y_single_swipe", "پیمایش یک‌سوایپی پیام‌های طولانی (هر سوایپ = پیام بعدی)", "Single-swipe long messages (1 swipe = next message)");
        put("a11y_poll_votes", "خواندن دقیق تعداد آرا و درصد گزینه‌های نظرسنجی", "Read exact poll vote counts & percentages");
        put("a11y_read_order", "ترتیب خواندن پیام توسط صفحه‌خوان", "Message reading order");
        put("a11y_order_default", "فرستنده -> متن -> ساعت", "Sender -> Text -> Time");
        put("a11y_order_text_first", "اول متن -> فرستنده -> ساعت", "Text -> Sender -> Time");
        put("a11y_order_time_first", "ساعت -> فرستنده -> متن", "Time -> Sender -> Text");
        put("a11y_summarize_links", "خلاصه‌سازی لینک‌های طولانی و هشتگ‌های رگباری", "Summarize long links & repeated hashtags");
        put("a11y_image_ocr", "خواندن متن داخل عکس (OCR) و توصیف استیکر", "Image text OCR & sticker description");
        put("a11y_live_activity", "اعلام آرام تایپ و ضبط ویس طرف مقابل در چت باز", "Quietly announce typing/recording in open chat");
        put("a11y_vol_keys", "کنترل با دکمه‌های ولوم گوشی", "Volume keys control");
        put("a11y_vol_off", "عادی (خاموش)", "Normal (Off)");
        put("a11y_vol_msgs", "پیمایش پیام قبلی و بعدی", "Previous / Next message");
        put("a11y_vol_voice", "عقب و جلو بردن ویس", "Rewind / Fast-forward voice");
        put("a11y_rich_context", "خلاصه تمیز ریپلای، فوروارد و نظرسنجی‌ها", "Clean summary for replies, forwards & polls");
        put("a11y_voice_cues", "بوق و ویبره متمایز برای شروع، مکث و ارسال ویس", "Distinct audio/haptic cues for voice recording");
        put("a11y_silence_voice", "توقف خودکار خواندن صفحه‌خوان حین پخش/ضبط ویس", "Auto-silence screen reader during voice play/record");
        put("a11y_voice_quick_menu", "منوی دسترسی سریع کامل برای کنترل ویس", "Full accessible quick menu for voice controls");
        put("a11y_confirm_chat_send", "تأیید نام چت قبل از اولین ارسال در هر چت", "Confirm chat name before first send");
        put("a11y_voice_search", "دکمه جستجوی صوتی سریع در چت و لیست چت‌ها", "Voice search shortcut in chat & chat list");
        put("a11y_focus_stable", "حالت پایداری فوکوس (جلوگیری از پریدن فوکوس به بالا)", "Focus-stable mode (prevent focus jumps)");
        put("a11y_quick_status_btn", "دکمه گزارش سریع وضعیت (پروکسی، پینگ، خوانده‌نشده)", "Quick status announcer button in header");
        put("a11y_full_dialog_preview", "خواندن کامل متن آخرین پیام در لیست گفتگوها (بدون برش)", "Read full last message in chat list (no truncation)");
        put("a11y_quick_guide", "راهنمای کامل صفحه‌خوان و کلیدهای ساراگرام", "Screen-Reader Quick Guide");

        // Selected 47 Pro Features Strings
        put("v2_local_pin", "پین محلی نامحدود چت‌ها (Local Pin)", "Unlimited local pinned chats");
        put("v2_local_pin_action", "پین محلی در ساراگرام", "Local Pin");
        put("v2_local_unpin_action", "برداشتن پین محلی", "Remove Local Pin");
        put("v2_jalali_scheduler", "زمان‌بندی پیام با تقویم شمسی", "Jalali message scheduler");
        put("v2_silent_send", "ارسال بی‌صدا به صورت پیش‌فرض", "Default silent message sending");
        put("v2_auto_reply", "پاسخ‌گوی خودکار هنگام مشغله (Auto-Reply)", "Auto-reply when away");
        put("v2_auto_reply_text", "متن پاسخ‌گوی خودکار", "Auto-reply message text");
        put("v2_quote_card_action", "ساخت کارت تصویری نقل‌قول (استوری)", "Create Quote Card image");
        put("v2_range_cleaner_action", "پاکسازی هوشمند پیام‌های من (بازه/نوع)", "Smart range message cleaner");
        put("v2_reply_chain_jump", "پرش بین زنجیره ریپلای‌ها و برگشت به جای قبلی", "Reply chain jump & return");
        put("v2_persian_autofix", "اصلاح خودکار حروف عربی و نیم‌فاصله در ارسال", "Auto-fix Persian letters & ZWNJ on send");
        put("v2_audio_as_voice_action", "ارسال فایل صوتی گوشی به عنوان ویس واقعی", "Send audio file as Voice Note");
        put("v2_voice_trimmer", "برش و حذف سکوت ویس قبل از ارسال", "Trim voice before sending");
        put("v2_voice_queue_beeps", "بوق کوتاه جداکننده بین ویس‌های پشت‌سرهم", "Short beep between consecutive voice notes");
        put("v2_screen_off_rec", "ادامه ضبط ویس هنگام خاموش شدن صفحه", "Keep recording voice when screen turns off");
        put("v2_voice_ab_loop", "حالت تکرار A-B روی ویس و موزیک", "A-B loop repeat on voice & audio");
        put("v2_sticker_png_action", "ذخیره استیکر به عنوان عکس PNG", "Save sticker as PNG");
        put("v2_sched_dnd", "حالت مزاحم نشوید زمان‌بندی‌شده (با لیست VIP)", "Scheduled Do-Not-Disturb (with VIP list)");
        put("v2_dnd_hours", "ساعات مزاحم نشوید", "DND active hours");
        put("v2_unknown_dm_guard", "ضداسپم هوشمند پی‌وی‌های ناشناس", "Unknown DM anti-spam guard");
        put("v2_lock_settings", "قفل مستقل تنظیمات ساراگرام و آرشیو", "Lock Saragram Settings & Archive");
        put("v2_blur_media", "تار کردن خودکار عکس و ویدیو تا زمان لمس", "Blur photos & videos until tapped");
        put("v2_confirm_join_inline", "تأیید قبل از عضویت یا زدن دکمه‌های ربات", "Confirm before join or bot inline buttons");
        put("v2_hide_service_noise", "مخفی کردن پیام‌های سرویس گروه (پین/ویس‌چت/عکس)", "Hide group service noise messages");
        put("v2_local_online_watch", "اعلان محلی آنلاین شدن مخاطبین منتخب", "Local online watcher for selected contacts");
        put("v2_url_unshortener", "نمایش آدرس مقصد واقعی لینک‌های کوتاه‌شده", "Expand shortened URLs before opening");
        put("v2_shake_lock", "قفل اضطراری فوری با تکان دادن گوشی", "Shake phone to lock immediately");
        put("v2_shake_sensitivity", "حساسیت تکان دادن گوشی", "Shake sensitivity");
        put("v2_privacy_anonymize", "حالت اسکرین‌شات امن (مخفی کردن نام و عکس)", "Safe screenshot mode (anonymize chat)");
        put("v2_bottom_folder_tabs", "انتقال نوار پوشه‌ها به پایین صفحه", "Move folder tabs to bottom");
        put("v2_unread_msg_badge", "نمایش تعداد کل پیام‌های خوانده‌نشده روی پوشه", "Show total unread messages on folder badge");
        put("v2_quick_jump_fab", "دکمه پرش سریع به اول/خوانده‌نشده/آخر چت", "Quick jump button in chat");
        put("v2_orientation_lock", "قفل چرخش صفحه داخل ساراگرام", "In-app screen orientation lock");
        put("v2_orient_auto", "خودکار (سیستم)", "Auto (System)");
        put("v2_orient_portrait", "قفل عمودی", "Portrait lock");
        put("v2_orient_landscape", "قفل افقی", "Landscape lock");
        put("v2_line_spacing", "فاصله خطوط متن فارسی", "Persian line spacing");
        put("v2_avatar_size", "اندازه آواتارها", "Avatar size");
        put("v2_recent_chats_bar", "نوار سریع جابه‌جایی بین چت‌های اخیر", "Recent chats quick-switcher bar");
        put("v2_main_list_wallpaper", "پس‌زمینه اختصاصی برای صفحه لیست چت‌ها", "Custom wallpaper for main chat list");
        put("v2_color_tags_action", "برچسب رنگی محلی چت", "Local color tag");
        put("v2_per_chat_accent_action", "رنگ اختصاصی این چت", "Custom accent for this chat");
        put("v2_free_stt", "تبدیل رایگان ویس به متن (بدون پرمیوم)", "Free voice-to-text transcription");
        put("v2_free_stt_action", "تبدیل ویس به متن (رایگان)", "Transcribe voice (Free)");
        put("v2_tts_voice_action", "تبدیل متن به ویس با گوینده گوشی", "Convert text to Voice Note (TTS)");
        put("v2_unread_digest", "خلاصه خوانده‌نشده‌ها و کلمات کلیدی مهم", "Unread digest & highlight keywords");
        put("highlight_keywords_title", "کلمات کلیدی مهم (هایلایت در خلاصه پیام‌ها)", "Highlight keywords (Unread digest)");
        put("v2_admin_toolkit", "جعبه ابزار ادمین گروه و کانال", "Group/Channel Admin Toolkit");
        put("v2_event_sounds", "افکت‌های صوتی کوتاه برای رویدادها", "Short audio cues for app events");
        put("v2_reader_mode_action", "باز کردن در حالت مطالعه (Reader Mode)", "Open in Reader Mode");
        put("v2_inline_converter", "تبدیل تاریخ شمسی/میلادی و واحد در کادر پیام", "Inline Jalali date & unit converter");
        put("v2_scan_qr_photo_action", "اسکن کد QR از روی عکس", "Scan QR from photo");
        put("v2_setting_profiles", "پروفایل‌های آماده تنظیمات (تک‌کلیک)", "One-Tap Setting Profiles");
        put("v2_hide_bottom_nav", "شخصی‌سازی و خلوت کردن نوار پایین", "Compact bottom navigation bar");
        put("last_seen_format_title", "نحوه نمایش آخرین بازدید مخاطبین", "Last seen display format");
        put("last_seen_mode_default", "پیش‌فرض (ساعت و تاریخ)", "Default (Exact time)");
        put("last_seen_mode_relative", "زمان نسبی (چند دقیقه پیش اینجا بوده)", "Relative time (e.g. 5 min ago)");
        put("last_seen_mode_both", "هر دو همزمان (زمان نسبی + ساعت دقیق)", "Both (Relative + Exact time)");

        // v2.1.0 Pro Suite (strictly opt-in, default OFF)
        put("sec_v21_pro", "امکانات پیشرفته ساراگرام ۲.۱ (اختیاری)", "Saragram 2.1 Pro Features (Opt-In)");
        put("v21_member_transfer", "انتقال امن اعضای گروه (دستی و ضد ریپورت)", "Safe Group Member Transfer (Manual & Throttled)");
        put("v21_recurring_msg", "ارسال پیام تکرارشونده (روزانه / هفتگی / ماهانه)", "Recurring Scheduled Messages (Daily/Weekly/Monthly)");
        put("v21_combined_filter", "فیلتر ترکیبی جستجو در چت (لینک، فایل، ویس، تاریخ)", "Combined In-Chat Filter (Links, Media, Voice, Date)");
        put("v21_quick_reply_vars", "متغیرهای هوشمند در پاسخ‌های آماده ({name}، {date})", "Smart Variables in Quick Replies ({name}, {date})");
        put("v21_undo_send", "تأخیر کوتاه قبل از ارسال برای لغو (Undo Send)", "Undo Send (Short Cancel Window Before Sending)");
        put("v21_undo_send_delay", "مدت زمان لغو قبل از ارسال", "Undo Send Delay Duration");
        put("v21_smart_token_copy", "کپی هوشمند کد تایید (OTP)، شماره کارت و شبا", "Smart Copy OTP, Card Number & IBAN from Messages");
        put("v21_merge_messages", "ادغام چند پیام انتخاب‌شده در یک پیام یکپارچه", "Merge Selected Messages into One");
        put("v21_local_auto_prune", "پاکسازی خودکار پیام‌های قدیمی من در چت", "Auto-Prune Old Own Messages in Chat");
        put("v21_bookmark_tags", "برچسب رنگی بوک‌مارک‌ها (کاری، مالی، فوری، ایده)", "Color-Coded Bookmark Tags");
        put("v21_edit_diff_view", "نمایش مقایسه تفاوت تغییرات در تاریخچه ویرایش", "Accessible Edit-History Diff View");
        put("v21_scrollable_peek", "پیش‌نمایش اسکرول‌پذیر چت بدون سین خوردن (Peek)", "Scrollable Unread Chat Peek");
        put("v21_channel_cloner", "بازنشر هوشمند پست کانال (تعویض آیدی منبع با امضای شما)", "Smart Channel Post Cloner (Swap Source @handle)");
        put("v21_channel_cloner_sig", "امضای کانال شما برای بازنشر پست", "Your Channel Signature for Cloner");
        put("v21_cross_account_fwd", "ارسال سریع پیام به پیام‌های ذخیره‌شده اکانت دیگر", "Cross-Account Quick Forward");
        put("v21_hashtag_index", "ساخت خودکار فهرست هشتگ‌های کانال", "Channel Hashtag Index Builder");

        put("v21_skip_silence", "حذف خودکار سکوت هنگام پخش ویس و پادکست (Skip Silence)", "Skip Silence in Voice & Podcast Playback");
        put("v21_audio_timestamps", "نشانه‌گذاری زمان‌بندی (Timestamp) روی ویس‌های طولانی", "Voice Note Timestamp Bookmarks");
        put("v21_extract_audio", "استخراج صدای ویدیو به فایل صوتی (M4A)", "Extract Audio Track from Video (M4A)");
        put("v21_media_to_gif_sticker", "تبدیل سریع ویدیو به گیف محلی و عکس به استیکر WebP", "Quick Video-to-GIF & Photo-to-Sticker");
        put("v21_reverse_img_search", "جستجوی معکوس عکس در اینترنت (Google Lens / Yandex)", "Reverse Image Search (Google Lens / Yandex)");
        put("v21_manual_compressor", "فشرده‌سازی دستی عکس و کاهش حجم قبل از ارسال", "Manual Photo Quality & Size Compressor");
        put("v21_enhanced_mini_bar", "نوار پخش‌کننده صوتی پیشرفته با کنترل‌های سریع", "Enhanced Mini Audio Player Bar");
        put("v21_media_playlist", "پخش پیوسته موزیک‌ها و صوت‌های چت (پلی‌لیست)", "Continuous Channel/Chat Audio Playlist");
        put("v21_quick_voice_tile", "کاشی ضبط سریع ویس در نوار بالای اندروید", "Android Quick Settings Voice Tile");
        put("v21_channel_subfolder", "پوشه‌بندی خودکار دانلودها بر اساس نام کانال/گروه", "Auto-Sort Downloads by Channel/Group Name");

        put("v21_clean_mic_guard", "محافظ ضبط ویس تمیز (قطع موقت خوانش صفحه‌خوان هنگام شروع ضبط)", "Clean-Mic Recording Guard (Silence Reader on Record)");
        put("v21_unread_catchup", "خلاصه صوتی سریع پیام‌های خوانده‌نشده چت", "Instant Unread Messages Audio Catch-Up");
        put("v21_concise_media_meta", "خوانش خلاصه و دقیق مدت، ابعاد و حجم رسانه", "Concise Spoken Media Duration, Size & Dimensions");
        put("v21_quick_element_jump", "پرش سریع صفحه‌خوان بین لینک‌ها، ویس‌ها و فایل‌ها", "Quick Element Jump (Links / Voices / Media)");
        put("v21_persian_dictation", "دستورات صوتی فارسی هنگام دیکته (خط جدید، پاک کن، ارسال)", "Persian Voice Dictation Editing Commands");
        put("v21_bot_kbd_a11y", "دسترس‌پذیری پیشرفته دکمه‌های شیشه‌ای و کیبورد ربات‌ها", "Enhanced Bot Inline & Reply Keyboard Accessibility");
        put("v21_per_chat_tts", "تنظیم سرعت و لحن اختصاصی خوانش صفحه‌خوان برای هر چت", "Per-Chat TTS Reading Profile");
        put("v21_transfer_announcer", "اعلام صوتی درصد دانلود و آپلود برای صفحه‌خوان", "Accessible Transfer Progress Announcer");
        put("v21_smart_haptics", "بازخورد ویبره هوشمند برای رویدادهای مهم چت", "Smart Haptic Feedback Patterns");
        put("v21_clean_sr_chat", "حالت چت خلوت و بهینه ویژه کاربران صفحه‌خوان", "Clean Screen-Reader Chat Mode");

        put("v21_app_camouflage", "تغییر آیکون لانچر (مخفی‌سازی ماشین‌حساب / یادداشت)", "Launcher App Camouflage (Calculator / Notes)");
        put("v21_intruder_log", "تله متجاوز (ثبت گزارش تلاش‌های ناموفق رمز)", "Intruder Log (Record Failed PIN Attempts)");
        put("v21_intruder_log_view", "مشاهده گزارش تلاش‌های ناموفق رمز", "View Intruder Attempt Log");
        put("v21_per_chat_ghost", "حالت روح انتخابی برای هر چت (لیست سفید / استثنا)", "Per-Chat Selective Ghost Mode");
        put("v21_per_chat_ghost_scope", "محدوده اعمال حالت روح انتخابی", "Per-Chat Ghost Scope Mode");
        put("v21_phishing_shield", "سپر ضد فیشینگ لینک‌های بانکی و مشکوک ایرانی", "Iranian Banking & Scam URL Phishing Shield");
        put("v21_deep_metadata_clean", "پاکساز عمیق متادیتای عکس و اسناد PDF قبل از ارسال", "Deep Photo & PDF Metadata Cleaner");
        put("v21_auto_lock_timeout", "قفل خودکار ساراگرام پس از عدم فعالیت", "Auto-Lock Inactivity Timeout");
        put("v21_destructive_guard", "تأیید دومرحله‌ای برای عملیات حساس و غیرقابل‌بازگشت", "2-Step Destructive Action Guard");
        put("v21_anti_spam_filter", "فیلتر ضد اسپم هوشمند برای پیام‌های ناشناس", "Smart Anti-Spam Filter for Unknown DMs");
        put("v21_session_watchdog", "نگهبان نشست‌های فعال (هشدار ورود دستگاه جدید)", "Active Session Watchdog");
        put("v21_session_watchdog_now", "بررسی نشست‌های فعال اکنون", "Inspect Active Sessions Now");
        put("v21_encrypted_backup", "پشتیبان‌گیری و بازیابی رمزنگاری‌شده AES-256", "AES-256 Encrypted Backup & Restore");
        put("v21_encrypted_backup_open", "باز کردن ابزار بکاپ رمزنگاری‌شده AES-256", "Open AES-256 Encrypted Backup Tool");

        put("v21_live_font_preview", "پیش‌نمایش زنده فونت روی حباب چت هنگام انتخاب", "Live Chat-Bubble Font Preview Picker");
        put("v21_auto_day_night_amoled", "زمان‌بندی خودکار حالت مشکی مطلق AMOLED در شب", "Auto Night AMOLED Pitch-Black Schedule");
        put("v21_proxy_auto_failover", "تعویض خودکار پروکسی به سریع‌ترین سرور", "Auto-Failover to Fastest Proxy");
        put("v21_proxy_benchmark_now", "بنچمارک زنده همه پروکسی‌ها", "Run Live Proxy Benchmark");
        put("v21_dc_latency_monitor", "مانیتور زنده پینگ دیتاسنترهای تلگرام (DC1 تا DC5)", "Telegram DC1–DC5 Latency Monitor");
        put("v21_dc_monitor_now", "تست زنده پینگ دیتاسنترها (DC1–DC5)", "Test DC1–DC5 Latency Now");
        put("v21_financial_helper", "ابزار مالی و بانکی فارسی (اعتبارسنجی کارت و تبدیل ریال/تومان)", "Persian Financial Helper (Card Luhn & Toman/Rial)");
        put("v21_storage_analyzer", "آمارگیر مصرف حافظه و کش ساراگرام", "Storage & Cache Usage Analyzer");
        put("v21_storage_analyzer_now", "تحلیل دقیق فضای مصرفی اکنون", "Analyze Storage Usage Now");
        put("v21_bug_tracker", "پیگیری وضعیت گزارش باگ‌ها و پاسخ ادمین", "Track My Bug Reports & Admin Replies");
        put("v21_my_bug_reports_btn", "مشاهده وضعیت گزارش‌های ارسالی من", "View My Submitted Bug Reports");
        put("v21_intruder_selfie", "گرفتن سلفی بی‌صدا با دوربین جلو و ذخیره در گالری", "Silent Front-Camera Selfie to Gallery");
        put("v21_intruder_threshold", "تعداد رمز اشتباه قبل از ثبت و عکاسی", "Wrong PIN Attempts Before Capture");
        put("v21_theme_studio", "تم‌های رنگی و شخصی‌سازی چت‌ها", "Chat Themes & Color Studio");
        put("v21_fancy_text", "زیبانویس پیام در منوی سه‌نقطه چت (فارسی و انگلیسی)", "Fancy Text Styler in Chat Menu");
        put("v21_social_downloader", "دانلودر یوتیوب، اینستاگرام و شبکه‌های اجتماعی", "YouTube, Instagram & Social Downloader");
        put("v21_social_downloader_open", "باز کردن دانلودر شبکه‌های اجتماعی", "Open Social Media Downloader");

        // v2.1.1 User Requests & 50 Ultra Features (strictly opt-in, default OFF)
        put("sec_v211_ultra", "امکانات جدید نسخه ۲.۱.۱ (اختیاری)", "New in Saragram 2.1.1 (Opt-In)");
        put("close", "بستن", "Close");
        put("v211_my_created_chats", "گروه‌ها و کانال‌های من", "My Groups & Channels");
        put("v211_fingerprint_unlock", "باز کردن قفل ساراگرام با اثر انگشت", "Unlock Saragram Lock with Fingerprint");
        put("v211_hide_chat_type_prefix", "حذف پیشوند «کانال» و «گروه» از خوانش صفحه‌خوان", "Hide 'Channel' & 'Group' Prefix in Screen Reader");
        put("v211_swipe_link_nodes", "جداسازی لینک‌ها و هشتگ‌ها با سوایپ مستقل (دو ضربه = باز کردن)", "Swipeable Virtual Nodes for Links & Hashtags");
        put("v211_dl_done_beep", "پخش بوق کوتاه هنگام تکمیل دانلود فایل", "Play Short Beep When Download Completes");

        put("v211_online_watch", "خبر آنلاین شدن مخاطب به همراه پیام آماده", "Contact Online Alert with Ready Message");
        put("v211_unread_filter", "دکمه فیلتر سریع خوانده‌نشده‌ها و منشن‌ها در جست‌وجو", "One-Tap Unread & Mentions Filter Button");
        put("v211_cross_group_search", "جست‌وجوی پیام‌های یک کاربر در گروه‌های مشترک", "Search User History Across Shared Groups");
        put("v211_edit_history", "ثبت محلی تاریخچه ویرایش‌های پیام (قبل و بعد)", "Local Message Edit History (Before / After)");
        put("v211_saved_tabs", "دسته‌بندی پیام‌های ذخیره‌شده (متن، لینک، ویس، فایل، عکس)", "Categorized Saved Messages Tabs");
        put("v211_snippets", "میانبرهای متنی سریع (/card ← متن کامل)", "Quick Text Snippets (/card Expansion)");
        put("v211_snippets_manage", "مدیریت میانبرهای متنی سریع", "Manage Quick Text Snippets");
        put("v211_auto_archive_ch", "آرشیو خودکار کانال‌های بی‌صدا و غیرفعال", "Auto-Archive Stale Muted Channels");
        put("v211_auto_archive_run", "اجرای آرشیو کانال‌های غیرفعال اکنون", "Archive Inactive Muted Channels Now");
        put("v211_per_chat_cache", "نمایش حجم و پاک‌سازی کش اختصاصی هر چت", "Per-Chat Cache Size & 1-Tap Clean");
        put("v211_finglish_conv", "تبدیل فینگلیش به فارسی در منوی چت", "Finglish to Persian Converter");
        put("v211_post_summarizer", "خلاصه‌ساز آفلاین ۳ خطی پست‌های طولانی", "Offline 3-Line Long Post Summarizer");

        put("v211_conn_state", "اعلام صوتی تغییر وضعیت اینترنت و پروکسی", "Announce Network & Proxy State Changes");
        put("v211_pitch_beep", "بوق پلکانی درصد پیشرفت دانلود (شبیه NVDA)", "Stepped Pitch Progress Beep (220-1760Hz)");
        put("v211_auto_read_queue", "صف خواندن خودکار پیام‌های جدید بدون قطع پیام قبلی", "Non-Interrupting Incoming Message Read Queue");
        put("v211_chat_voice_search", "جست‌وجوی صوتی مستقیم داخل چت و کانال", "In-Chat Direct Voice Search");
        put("v211_peer_status", "اعلام صوتی آنلاین شدن، تایپ یا ضبط ویس مخاطب در چت باز", "Speak Peer Online / Typing Status in Open Chat");
        put("v211_fa_reactions", "خوانش دقیق و تفکیک‌شده ری‌اکشن‌ها به فارسی", "Persian Itemized Reaction Readout");
        put("v211_nav_haptics", "ویبره متمایز برای پیام خودی، مخاطب و ابتدا/انتهای چت", "Distinct Navigation & Edge Haptics");
        put("v211_quick_jump", "پرش سریع به اولین پیام خوانده‌نشده و پیام‌های سنجاق‌شده", "Quick Jump to First Unread / Pinned");
        put("v211_sticker_desc", "توصیف خودکار استیکر و گیف با نام پک و ایموجی", "Auto-Describe Sticker & GIF Pack / Emoji");

        put("v211_decoy_pin", "تنظیم رمز نمایشی (Decoy PIN) برای حالت مخفی", "Setup Decoy PIN (Stealth Unlock)");
        put("v211_devices_lock", "قفل اختصاصی بخش نشست‌های فعال (Devices)", "Lock Active Sessions (Devices) Behind PIN");
        put("v211_new_device_alert", "هشدار فوری ورود دستگاه جدید + دکمه قطع سریع نشست", "Instant Alert on New Device Login");
        put("v211_hide_phone_id", "مخفی کردن شماره تلفن و آیدی در تنظیمات و منو", "Hide Phone Number & Username in Settings");
        put("v211_self_destruct", "تایمر حذف خودکار پیام‌های ارسالی", "Outgoing Message Self-Destruct Timer");
        put("v211_confirm_call_voice", "تایید دومرحله‌ای قبل از تماس، ویس و استیکر", "2-Step Confirm Before Call / Voice / Sticker");
        put("v211_phishing_shield_v2", "سپر ضد فیشینگ بانکی و شاپرک ایرانی", "Iranian Banking & Shaparak Phishing Shield");
        put("v211_incognito_exit", "پاک‌سازی خودکار کش موقت و سابقه جست‌وجو هنگام خروج", "Incognito Exit Auto-Clear Cache & Search");
        put("v211_aes_backup", "پشتیبان رمزنگاری‌شده AES-256 با رمز عبور دلخواه", "AES-256 Password-Encrypted Settings Backup");
        put("v211_mute_unknowns", "بی‌صدا و آرشیو خودکار پیام پی‌وی‌های ناشناس", "Auto-Mute & Archive Unknown Private Senders");

        put("v211_vid_to_audio", "استخراج سریع صدا از ویدیو به M4A", "1-Tap Video to M4A Audio Extractor");
        put("v211_indep_pitch", "کنترل مستقل زیر و بمی صدا (Pitch)", "Independent Audio Playback Pitch Control");
        put("v211_ch_music_player", "پلیر موزیک پیوسته کانال (پخش همه و تصادفی)", "Continuous Channel Music Player");
        put("v211_media_compress", "فشرده‌ساز هوشمند عکس با انتخاب کیفیت هدف", "Smart Photo Compressor with Quality Target");
        put("v211_photo_sticker", "ساخت استیکر ۵۱۲×۵۱۲ WebP از عکس با یک لمس", "1-Tap Photo to 512x512 WebP Sticker");
        put("v211_voice_round_conv", "تبدیل ویدیومسیج گرد به فایل صوتی", "Convert Round Video to Audio");
        put("v211_mic_source", "انتخاب دستی منبع میکروفون ضبط صدا", "Manual Recording Microphone Source");
        put("v211_voice_autogain", "تقویت خودکار ویس‌های کم‌صدا (تا ۱۵ دسی‌بل)", "Quiet Voice Auto-Gain Booster (+15 dB)");
        put("v211_dl_queue_wifi", "صف دانلود شبانه و فقط وای‌فای", "Night / Wi-Fi-Only Download Queue");
        put("v211_dl_queue_open", "مشاهده وضعیت صف دانلود شبانه / وای‌فای", "View Night / Wi-Fi Download Queue");
        put("v211_mp3_tag_editor", "ویرایشگر تگ‌های MP3 (نام آهنگ، خواننده، آلبوم)", "MP3 ID3v2 Tag Editor");

        put("v211_watermark", "واترمارک خودکار متن یا آیدی کانال روی عکس‌ها", "Auto Text / Channel Watermark on Photos");
        put("v211_ch_post_queue", "صف زمان‌بندی انتشار پست‌های کانال (هر چند ساعت)", "Scheduled Channel Post Queue");
        put("v211_del_acc_cleaner", "پاک‌سازی گروهی اکانت‌های حذف‌شده (Deleted Accounts)", "Deleted Accounts Bulk Cleaner");
        put("v211_unified_inbox", "صندوق پیام یکپارچه همه اکانت‌ها", "Multi-Account Unified Inbox");
        put("v211_jalali_pomodoro", "تقویم مناسبت‌های شمسی و تایمر تمرکز پومودورو", "Jalali Events Calendar & Pomodoro Timer");
        put("v211_qr_studio", "استودیوی ساخت کد QR برای لینک، متن و پروفایل", "Built-in QR Code Studio");
        put("v211_export_csv", "خروجی لیست مخاطبین، کانال‌ها و گروه‌ها (CSV)", "Export Contacts, Channels & Groups (CSV)");
        put("v211_dialog_font_delta", "اندازه فونت مستقل لیست چت‌ها نسبت به داخل چت", "Independent Chat List Font Size");
        put("v211_composer_buttons", "شخصی‌سازی دکمه‌های نوار پایین چت (هدیه/استیکر/ربات)", "Customize Bottom Chat Composer Buttons");
        put("v211_ultra_lite", "حالت فوق‌سبک صرفه‌جویی اینترنت و باتری", "Ultra-Lite Data & Battery Saver Mode");
    }

    private SaragramStrings() {
    }

    private static void put(String key, String fa, String en) {
        FA.put(key, fa);
        EN.put(key, en);
    }

    public static boolean isPersian() {
        try {
            LocaleController lc = LocaleController.getInstance();
            if (lc != null) {
                LocaleController.LocaleInfo info = lc.getCurrentLocaleInfo();
                if (info != null) {
                    if (isPersianCode(info.shortName) || isPersianCode(info.pluralLangCode) || isPersianCode(info.baseLangCode)) {
                        return true;
                    }
                }
                Locale locale = lc.getCurrentLocale();
                if (locale != null && isPersianCode(locale.getLanguage())) {
                    return true;
                }
            }
        } catch (Throwable ignore) {
        }
        Locale def = Locale.getDefault();
        return def != null && isPersianCode(def.getLanguage());
    }

    private static boolean isPersianCode(String code) {
        if (TextUtils.isEmpty(code)) {
            return false;
        }
        String lower = code.toLowerCase(Locale.US);
        return lower.equals("fa") || lower.startsWith("fa_") || lower.startsWith("fa-");
    }

    public static String get(String key) {
        Map<String, String> table = isPersian() ? FA : EN;
        String value = table.get(key);
        if (value == null) {
            value = EN.get(key);
        }
        String res = value != null ? value : key;
        return SaragramCustomLanguageManager.apply(key, res);
    }

    public static String format(String key, Object... args) {
        String template = get(key);
        try {
            String formatted = String.format(isPersian() ? new Locale("fa") : Locale.US, template, args);
            return isPersian() ? toPersianDigits(formatted) : formatted;
        } catch (Throwable e) {
            return template;
        }
    }

    public static String toPersianDigits(String input) {
        if (TextUtils.isEmpty(input)) {
            return input;
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append((char) ('۰' + (c - '0')));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String toAsciiDigits(String input) {
        if (TextUtils.isEmpty(input)) {
            return input;
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '\u06F0' && c <= '\u06F9') {
                sb.append((char) ('0' + (c - '\u06F0')));
            } else if (c >= '\u0660' && c <= '\u0669') {
                sb.append((char) ('0' + (c - '\u0660')));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
