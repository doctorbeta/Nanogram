package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildConfig;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays a clean, item-by-item scrollable "What's New" dialog where every section header
 * and every single change is its own individual focusable row (ideal for both TalkBack/Jieshuo
 * single-swipe browsing and sighted scrolling), with zero raw Markdown symbols.
 */
public final class SaragramChangelogHelper {

    private static final String PREFS = "saragram_changelog";
    private static final String KEY_LAST_SEEN = "last_seen_version";
    private static boolean shownThisProcess = false;

    public static final class Entry {
        public final boolean isHeader;
        public final String title;
        public final String detail;

        public Entry(boolean isHeader, String title, String detail) {
            this.isHeader = isHeader;
            this.title = title;
            this.detail = detail;
        }
    }

    private SaragramChangelogHelper() {
    }

    public static void maybeShowAfterUpdate(Activity activity) {
        if (activity == null || activity.isFinishing() || shownThisProcess) {
            return;
        }
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) return;
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String current = BuildConfig.SARAGRAM_VERSION;
        String lastSeen = p.getString(KEY_LAST_SEEN, "");
        if (TextUtils.equals(current, lastSeen)) {
            return;
        }
        shownThisProcess = true;
        AndroidUtilities.runOnUIThread(() -> {
            if (!activity.isFinishing()) {
                showChangelogDialog(activity, true);
            }
        }, 700);
    }

    public static void showChangelogDialog(Activity activity, boolean requireConfirm) {
        if (activity == null || activity.isFinishing()) return;
        String current = BuildConfig.SARAGRAM_VERSION;
        String remote = SaragramPanelClient.getRemoteChangelogForVersion(current);

        List<Entry> entries = !TextUtils.isEmpty(remote)
                ? parsePlainEntries(remote)
                : buildBuiltInEntries(SaragramStrings.isPersian());

        View content = buildStructuredListView(activity, entries);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(SaragramStrings.format("whats_new_title_fmt", current));
        b.setView(content);
        b.setPositiveButton(SaragramStrings.get("whats_new_confirm"), (d, w) -> markCurrentVersionSeen());
        try {
            AlertDialog dialog = b.create();
            if (requireConfirm) {
                dialog.setCancelable(false);
                dialog.setCanceledOnTouchOutside(false);
            }
            dialog.show();
        } catch (Throwable ignore) {
        }
    }

    /**
     * Builds a clean scrollable list view from raw Markdown/plain release notes (used by both
     * the post-update changelog and the in-app updater dialog), stripping all raw Markdown markers.
     */
    public static View buildStructuredListViewFromText(Context context, String rawText) {
        return buildStructuredListView(context, parsePlainEntries(rawText));
    }

    public static String stripMarkdownNoise(String raw) {
        if (TextUtils.isEmpty(raw)) return "";
        return raw
                .replaceAll("\\*\\*(.*?)\\*\\*", "$1")
                .replaceAll("`([^`]+)`", "$1")
                .replaceAll("\\[([^\\]]+)\\]\\([^)]+\\)", "$1")
                .replaceAll("^#{1,6}\\s*", "")
                .replaceAll("^[•\\-*]+\\s*", "")
                .trim();
    }

    private static List<Entry> parsePlainEntries(String raw) {
        List<Entry> out = new ArrayList<>();
        if (TextUtils.isEmpty(raw)) return out;
        String[] lines = raw.replace("\r\n", "\n").split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.equals("---") || trimmed.equals("***")) {
                continue;
            }
            boolean isHeading = trimmed.startsWith("#");
            String clean = stripMarkdownNoise(trimmed);
            if (clean.isEmpty()) continue;
            if (isHeading) {
                out.add(new Entry(true, clean, null));
            } else {
                int colon = clean.indexOf(':');
                if (colon > 2 && colon < 60 && colon < clean.length() - 2) {
                    String head = clean.substring(0, colon).trim();
                    String tail = clean.substring(colon + 1).trim();
                    out.add(new Entry(false, head, tail));
                } else {
                    out.add(new Entry(false, clean, null));
                }
            }
        }
        return out;
    }

    private static List<Entry> buildBuiltInEntries(boolean fa) {
        List<Entry> list = new ArrayList<>();
        if (fa) {
            list.add(new Entry(true, "رفع باگ‌ها و پایداری نسخه ۲.۱.۰", null));
            list.add(new Entry(false, "خوانایی کامل تمام کادرهای متنی در اندروید ۱۶", "کادر ارسال گزارش باگ و تمام پنجره‌های ورودی ساراگرام در هر تم روشن، تاریک و آمولد با کنتراست بالا و کادر مشخص نمایش داده می‌شوند."));
            list.add(new Entry(false, "رفع کامل مشکل ارسال و پیش‌نمایش گیف‌های محلی", "ارسال گیف از لیست گیف‌های محلی کاملاً اصلاح شد و اکنون تمام گیف‌ها با پیش‌نمایش تصویری واقعی نمایش داده می‌شوند."));
            list.add(new Entry(false, "رفع صفحه سیاه پخش تمام‌صفحه گیف‌ها", "گیف‌ها در نمایش تمام‌صفحه بلافاصله و بدون نیاز به بستن و باز کردن مجدد پخش می‌شوند."));
            list.add(new Entry(false, "عملکرد دقیق حالت روح روی شمارنده خوانده‌نشده", "با فعال بودن تیک نخواندن پیام‌ها، هنگام باز کردن گفتگو پیام برای خود شما خوانده می‌شود و شمارنده صفر می‌ماند، اما برای طرف مقابل هیچ تیک خوانده‌شدنی ارسال نمی‌شود."));
            list.add(new Entry(false, "اعمال ۱۰۰ درصدی کاستوم لنگوج و پک‌های آماده میویی و جوجو", "تغییر وضعیت‌هایی مثل «در حال نوشتن» و تمام متن‌های برنامه کامل اعمال می‌شود و پک‌های آماده میویی (پیشی) و جوجو با یک لمس اضافه شدند."));
            list.add(new Entry(false, "قفل کامل نام «ساراگرام» و حذف نمایش نام تلگرام", "نام ساراگرام در هدر و سراسر برنامه تثبیت شد تا هیچ‌وقت عبارت تلگرام نمایش داده نشود."));
            list.add(new Entry(false, "رفع گفتن «بدون برچسب» تاک‌بک هنگام شروع ضبط ویس", "دکمه‌های بی‌برچسب پنل ضبط هنگام نگه داشتن میکروفون سکوت می‌کنند تا ضبط ویس بدون صدای اضافی صفحه‌خوان انجام شود."));
            list.add(new Entry(false, "انتقال دکمه جستجوی صوتی به داخل کادر جستجو", "هدر اصلی خلوت‌تر شد و جستجو با صدا دقیقاً داخل نوار جستجو قرار گرفت."));
            list.add(new Entry(false, "رفع کامل نمایش نوار جستجوی تنظیمات و فونت ایران‌نستعلیق", "نوار جستجو بالای صفحه تنظیمات ساراگرام نمایش داده می‌شود و فونت نستعلیق با ایران‌نستعلیق اصیل فارسی و فاصله خطوط دقیق جایگزین شد."));

            list.add(new Entry(true, "فونت‌ها، تم‌ها و امکانات جدید اختیاری (پیش‌فرض خاموش)", null));
            list.add(new Entry(false, "فونت‌های جدید فارسی و انگلیسی", "افزودن ایران‌نستعلیق اصیل فارسی، گلزار، لاله‌زار، مرحی، امیری و فونت‌های ترکیبی انگلیسی Poppins، Playfair و Dancing Script همراه با پیش‌نمایش زنده حباب چت."));
            list.add(new Entry(false, "تم‌های رنگی چت و شخصی‌سازی کامل رنگ‌ها", "۸ تم آماده (آبی و مشکی، زرشکی سلطنتی، زمردی، بنفش کهکشانی، طلایی آمولد، اقیانوسی، سرمه‌ای و رزگلد) همراه با انتخاب دستی رنگ پیام من، پیام طرف، هدر و پس‌زمینه."));
            list.add(new Entry(false, "تله متجاوز با سلفی بی‌صدای دوربین جلو به گالری", "امکان تنظیم تعداد رمز اشتباه (۱ تا ۵ بار) و عکاسی بی‌صدا با دوربین جلو و ذخیره مستقیم در گالری (Pictures/Saragram/Intruder)."));
            list.add(new Entry(false, "دانلودر یوتیوب، اینستاگرام، تیک‌تاک، ایکس و آپارات", "دریافت ویدیو با انتخاب کیفیت یا صوت MP3 بدون نیاز به فیلترشکن، ذخیره در Downloads/Saragram/Social و ارسال مستقیم در چت."));
            list.add(new Entry(false, "زیبانویس پیام در منوی سه‌نقطه چت", "سبک‌های کشیده و قاب‌دار فارسی به همراه ۱۲ فونت واقعی یونیکد انگلیسی قابل مشاهده برای طرف مقابل."));
            list.add(new Entry(false, "انتقال امن اعضای گروه", "قابلیت اختیاری انتخاب دستی اعضا و دعوت زمان‌بندی‌شده به گروه یا کانال مقصد با محافظت ضد ریپورت."));
            list.add(new Entry(false, "مجموعه کامل قابلیت‌های پیشرفته ساراگرام ۲.۱", "پنجاه ابزار تازه در بخش‌های گفتگو، صوت و رسانه، دسترس‌پذیری صفحه‌خوان، امنیت و شبکه (شامل حذف سکوت ویس، پیام تکرارشونده، کپی کد تایید، سپر ضد فیشینگ ایرانی، مخفی‌سازی آیکون، بکاپ رمزنگاری AES-256، بنچمارک زنده پروکسی و پیگیری پاسخ گزارش باگ‌ها) — همگی بدون تکرار و با پیش‌فرض خاموش."));
        } else {
            list.add(new Entry(true, "Bug Fixes & Stability in 2.1.0", null));
            list.add(new Entry(false, "High-Contrast Text Inputs on Android 16", "Bug report boxes and all Saragram input dialogs now maintain crisp contrast across Light, Dark, and AMOLED themes."));
            list.add(new Entry(false, "Local GIF Sending & Live Visual Previews", "Fixed silent local GIF send failures and rebuilt the local GIF vault with real visual thumbnails."));
            list.add(new Entry(false, "Fullscreen GIF Black-Screen Fix", "Fullscreen GIFs now decode and animate immediately on the first open."));
            list.add(new Entry(false, "Accurate Local Read State in Ghost Mode", "Opening a chat in Ghost Mode clears your local unread badge without sending read receipts to the sender."));
            list.add(new Entry(false, "100% Custom Language Coverage + Meowi & Juju Packs", "Custom overrides now apply reliably to typing indicators and modern strings, with one-tap Meowi and Juju presets."));
            list.add(new Entry(false, "Permanent Saragram Branding", "Locked Saragram branding in headers and strings so Telegram never reappears."));
            list.add(new Entry(false, "Clean TalkBack Voice Recording", "Eliminated the 'Unlabeled' TalkBack announcement right when voice recording begins."));
            list.add(new Entry(false, "Voice Search Moved Inside Search Bar", "Cleaner main header with voice search neatly inside the search field."));

            list.add(new Entry(true, "New Fonts & 50 Opt-In Pro Features (Default Off)", null));
            list.add(new Entry(false, "New Persian & English Fonts", "Added Nastaliq, Gulzar, Lalezar, Marhey, Amiri, Poppins, Playfair, and Dancing Script with an optional live bubble preview picker."));
            list.add(new Entry(false, "Safe Group Member Transfer", "Opt-in manual multi-select transfer with rate-limiting and flood protection."));
            list.add(new Entry(false, "50 Opt-In Pro Tools", "Skip Silence, Recurring Messages, OTP Smart Copy, Phishing Shield, App Camouflage, AES-256 Encrypted Backup, Live Proxy Benchmark, Bug Report Tracker, and 42 more tools — zero duplicates, all off by default."));
        }
        return list;
    }

    private static View buildStructuredListView(Context context, List<Entry> entries) {
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        int hPad = AndroidUtilities.dp(18);
        container.setPadding(hPad, AndroidUtilities.dp(8), hPad, AndroidUtilities.dp(12));

        int primaryColor = Theme.getColor(Theme.key_dialogTextBlack);
        int secondaryColor = Theme.getColor(Theme.key_dialogTextGray3);
        int accentColor = Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader);
        int dividerColor = Theme.getColor(Theme.key_divider);

        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);
            if (e.isHeader) {
                TextView header = new TextView(context);
                header.setText(e.title);
                header.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                header.setTypeface(AndroidUtilities.bold());
                header.setTextColor(accentColor);
                header.setFocusable(true);
                header.setPadding(0, AndroidUtilities.dp(i == 0 ? 4 : 14), 0, AndroidUtilities.dp(6));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    header.setAccessibilityHeading(true);
                }
                container.addView(header, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            } else {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setFocusable(true);
                row.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(8), AndroidUtilities.dp(6), AndroidUtilities.dp(8));

                TextView titleView = new TextView(context);
                titleView.setText(e.title);
                titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.5f);
                titleView.setTypeface(AndroidUtilities.bold());
                titleView.setTextColor(primaryColor);
                titleView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(titleView);

                if (!TextUtils.isEmpty(e.detail)) {
                    TextView detailView = new TextView(context);
                    detailView.setText(e.detail);
                    detailView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
                    detailView.setTextColor(secondaryColor);
                    detailView.setLineSpacing(AndroidUtilities.dp(2), 1.0f);
                    detailView.setPadding(0, AndroidUtilities.dp(3), 0, 0);
                    detailView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    row.addView(detailView);
                    row.setContentDescription(e.title + ". " + e.detail);
                } else {
                    row.setContentDescription(e.title);
                }

                container.addView(row, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

                if (i + 1 < entries.size() && !entries.get(i + 1).isHeader) {
                    View div = new View(context);
                    div.setBackgroundColor(dividerColor);
                    div.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1);
                    dlp.topMargin = AndroidUtilities.dp(2);
                    dlp.bottomMargin = AndroidUtilities.dp(2);
                    container.addView(div, dlp);
                }
            }
        }

        return container;
    }

    public static void markCurrentVersionSeen() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) return;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LAST_SEEN, BuildConfig.SARAGRAM_VERSION)
                .apply();
    }
}
