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
            list.add(new Entry(true, "رفع خطاها و بهبودهای کلیدی نسخه ۲.۱.۱", null));
            list.add(new Entry(false, "رفع ریشه‌ای خطای Authorization error و خروج ناگهانی حساب", "بررسی پروکسی‌ها به‌صورت کامل بهینه‌سازی شد؛ پیش‌تست با TCP خالص بدون ارسال کلید نشست، تست ترتیبی یک‌به‌یک، غیرفعال‌سازی چرخش تهاجمی پروکسی و مهاجرت امن خودکار برای پایداری صددرصدی اکانت."));
            list.add(new Entry(false, "بخش اختصاصی «گروه‌ها و کانال‌های من» با ۳ تب مجزا", "از داخل تنظیمات ساراگرام و نوار جست‌وجوی اصلی می‌توانید همه گروه‌ها و کانال‌هایی را که سازنده آن‌ها هستید در ۳ تب همه، گروه‌های من و کانال‌های من ببینید و جست‌وجو کنید."));
            list.add(new Entry(false, "باز کردن قفل ساراگرام با اثر انگشت", "امکان باز کردن قفل داخلی ساراگرام با سنسور اثر انگشت و بیومتریک گوشی اضافه شد."));
            list.add(new Entry(false, "به‌روزرسانی خودکار لیست نشست‌های فعال (Devices)", "صفحه دستگاه‌های فعال هنگام بازگشت و هر ۱۰ ثانیه به‌صورت زنده رفرش می‌شود تا خروج از کلاینت‌های دیگر بلافاصله منعکس شود."));
            list.add(new Entry(false, "رفع کامل گیر کردن اسکرول داخل کادرهای متنی طولانی", "اسکرول عمودی دستی داخل تمام کادرهای ویرایش چندخطی ساراگرام کاملاً روان و بدون گیر کردن شد."));
            list.add(new Entry(false, "رفع پریدن فوکوس صفحه‌خوان روی پیام‌ها وسط ضبط ویس", "هنگام ضبط پیام صوتی، لیست پیام‌های پشت صفحه موقتاً از دسترس صفحه‌خوان پنهان می‌شود تا TalkBack وسط صدای شما پیامی نخواند."));

            list.add(new Entry(true, "ارتقای دسترس‌پذیری صفحه‌خوان و رسانه", null));
            list.add(new Entry(false, "دسترس‌پذیری کامل تبدیل ویس به متن تلگرام", "دکمه تبدیل ویس به متن حتی در حالت یک‌سوایپی فعال است، از منوی اکشن TalkBack هم قابل اجرا و کپی است و شروع و پایان تبدیل را صوتی اعلام می‌کند."));
            list.add(new Entry(false, "فعال ماندن لینک‌ها و هشتگ‌ها در حالت یک‌سوایپی + جداسازی با سوایپ", "لینک‌ها و هشتگ‌ها دیگر در حالت یک‌سوایپی غیرفعال نمی‌شوند و با گزینه جدید می‌توانید هر لینک و هشتگ را به‌صورت جداگانه با سوایپ ببینید و با دو ضربه مستقیم باز کنید."));
            list.add(new Entry(false, "حذف اختیاری پیشوند «کانال» و «گروه» + بوق پایان دانلود", "گزینه خوانش مستقیم نام چت بدون پیشوند کانال/گروه و پخش بوق کوتاه هنگام تکمیل دانلود فایل اضافه شد."));

            list.add(new Entry(true, "۵۰ قابلیت جدید و حرفه‌ای (همگی اختیاری و پیش‌فرض خاموش)", null));
            list.add(new Entry(false, "چت هوشمند (#۱ تا #۱۰)", "خبر آنلاین شدن مخاطب با پیام آماده، فیلتر خوانده‌نشده و منشن، جست‌وجوی کاربر در گروه‌های مشترک، تاریخچه محلی ویرایش پیام، دسته‌بندی پیام‌های ذخیره‌شده، میانبرهای متنی (/card)، آرشیو کانال‌های غیرفعال، پاک‌سازی کش اختصاصی هر چت، تبدیل فینگلیش به فارسی و خلاصه‌ساز ۳ خطی آفلاین."));
            list.add(new Entry(false, "دسترس‌پذیری پیشرفته (#۱۱ تا #۲۰)", "اعلام صوتی وضعیت اتصال و پروکسی، بوق پلکانی پیشرفت دانلود (شبیه NVDA)، صف خواندن خودکار پیام‌های جدید، ترتیب ۶ حالته خواندن پیام، جست‌وجوی صوتی داخل چت، اعلام وضعیت زنده مخاطب، خوانش فارسی ری‌اکشن‌ها، ویبره متمایز، پرش سریع به خوانده‌نشده/سنجاق و توصیف استیکر و گیف با نام پک."));
            list.add(new Entry(false, "حریم خصوصی و امنیت (#۲۱ تا #۳۰)", "رمز نمایشی (Decoy PIN)، قفل اختصاصی نشست‌های فعال، هشدار فوری ورود دستگاه جدید، مخفی کردن شماره و آیدی، تایمر حذف خودکار پیام ارسالی، تایید دومرحله‌ای تماس/ویس، سپر ضد فیشینگ بانکی و شاپرک ایرانی، پاک‌سازی هنگام خروج، بکاپ رمزنگاری‌شده AES-256 و بی‌صدا/آرشیو خودکار ناشناس‌ها."));
            list.add(new Entry(false, "رسانه، صوت و ویدیو (#۳۱ تا #۴۰)", "استخراج صدای ویدیو به M4A، کنترل مستقل زیر و بمی صدا (Pitch)، پلیر موزیک پیوسته کانال، فشرده‌ساز هوشمند عکس، ساخت استیکر ۵۱۲×۵۱۲ WebP، تبدیل ویدیومسیج به صوت، انتخاب منبع میکروفون، تقویت خودکار ویس‌های کم‌صدا تا ۱۵ دسی‌بل، صف دانلود شبانه/وای‌فای و ویرایشگر تگ MP3."));
            list.add(new Entry(false, "ابزارهای مدیریت و قدرت (#۴۱ تا #۵۰)", "واترمارک خودکار عکس، صف زمان‌بندی پست کانال، پاک‌سازی اکانت‌های حذف‌شده، صندوق یکپارچه چند اکانت، تقویم مناسبت‌های شمسی و تایمر پومودورو، استودیوی QR، خروجی CSV مخاطبین و کانال‌ها، اندازه فونت مستقل لیست چت، شخصی‌سازی دکمه‌های پایین چت و حالت فوق‌سبک اینترنت و باتری."));
        } else {
            list.add(new Entry(true, "Key Fixes & Stability in 2.1.1", null));
            list.add(new Entry(false, "Permanent Fix for Authorization Error / Session Drops", "Rebuilt proxy probing to use pure TCP pre-checks with zero MTProto key fan-out, sequential 1-by-1 verification, disabled experimental parallel engine checks, and automatic safe migration."));
            list.add(new Entry(false, "Dedicated 'My Groups & Channels' Screen (3 Tabs)", "Browse and search all groups and channels you created in 3 clean tabs (All, My Groups, My Channels) from Saragram Settings or the main search bar."));
            list.add(new Entry(false, "Fingerprint Unlock, Live Devices Refresh & Smooth Multiline Scrolling", "Added biometric unlock for Saragram Lock, automatic live refresh on Active Sessions, and fixed stuck vertical scrolling inside long EditText boxes."));
            list.add(new Entry(false, "Fixed TalkBack Jumping to Messages While Recording Voice", "Message list temporarily hides from TalkBack during voice recording so your screen reader never interrupts your recording."));

            list.add(new Entry(true, "Accessibility & Media Upgrades", null));
            list.add(new Entry(false, "Full TalkBack Support for Voice Transcription", "Voice transcription button works even in Single-Swipe mode, offers quick TalkBack actions to transcribe/copy, and announces progress and results."));
            list.add(new Entry(false, "Active Links in Single-Swipe + Optional Swipeable Link Nodes", "Links and hashtags stay clickable in Single-Swipe mode, plus a new opt-in toggle exposes each link/hashtag as its own swipeable node."));
            list.add(new Entry(false, "Hide Channel/Group Prefix & Download Completion Beep", "Optional screen-reader toggle to skip Channel/Group prefixes plus optional short chime on file download completion."));

            list.add(new Entry(true, "50 New Opt-In Pro Tools (All Default Off)", null));
            list.add(new Entry(false, "Full 50-Feature Ultra Suite", "Contact online alerts, unread/mentions filter, cross-group user search, edit history, Saved Messages tabs, /card snippets, Finglish converter, 3-line summarizer, NVDA pitch progress beep, Persian reaction readout, Decoy PIN, Shaparak phishing shield, AES-256 backup, audio extractor, pitch control, +15dB voice auto-gain, MP3 ID3 editor, watermark, post queue, unified inbox, Jalali Pomodoro, CSV export, and more — all default off with zero duplicates."));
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
