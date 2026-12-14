package org.telegram.saragram;

import android.app.Activity;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

import java.util.ArrayList;
import java.util.List;

/**
 * Fancy Text Styler ("زیبانویس") accessible from the chat 3-dot menu (strictly opt-in, default OFF).
 * Produces real Unicode English alphabets and Persian calligraphic/framed styles visible to all recipients.
 */
public final class SaragramFancyTextHelper {

    public interface TextCallback {
        void onApply(String styledText);
    }

    private static final String PERSIAN_DUAL_JOINERS = "بپتثجچحخسشصضطظعغفقکگلمنهیكئ";

    private SaragramFancyTextHelper() {
    }

    public static void showFancyTextDialog(Activity activity, BaseFragment fragment, String initialText, TextCallback onInsertToChat) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        boolean fa = SaragramStrings.isPersian();

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(18);
        root.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(8));

        EditText input = SaragramUi.addLabeledInput(
                root,
                activity,
                fa ? "متن خود را بنویسید (فارسی یا انگلیسی):" : "Type your text (Persian or English):",
                fa ? "مثال: سلام رفیق یا Hello Saragram" : "e.g. Hello Saragram",
                InputType.TYPE_CLASS_TEXT,
                false
        );
        if (!TextUtils.isEmpty(initialText)) {
            input.setText(initialText);
            input.setSelection(initialText.length());
        }

        TextView hint = new TextView(activity);
        hint.setText(fa ? "روی هر سبک لمس کنید تا در کادر پیام قرار بگیرد یا کپی شود:" : "Tap any style to insert into chat or copy:");
        hint.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        hint.setTextColor(Theme.getColor(Theme.key_dialogTextGray3));
        hint.setPadding(0, AndroidUtilities.dp(10), 0, AndroidUtilities.dp(6));
        root.addView(hint);

        LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(listContainer);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(320));
        root.addView(scroll, scrollLp);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "زیبانویس پیام (فارسی و انگلیسی)" : "Fancy Text Styler");
        b.setView(root);
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        final AlertDialog dialog = b.create();

        Runnable rebuildStyles = () -> {
            String raw = input.getText() != null ? input.getText().toString().trim() : "";
            String sample = TextUtils.isEmpty(raw) ? (fa ? "سلام ساراگرام | Saragram" : "Hello Saragram") : raw;
            listContainer.removeAllViews();
            List<String[]> variants = generateVariants(sample, fa);
            int textColor = Theme.getColor(Theme.key_dialogTextBlack);
            int subColor = Theme.getColor(Theme.key_dialogTextGray3);
            int dividerColor = Theme.getColor(Theme.key_divider);

            for (int i = 0; i < variants.size(); i++) {
                final String styleTitle = variants.get(i)[0];
                final String styled = variants.get(i)[1];

                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setFocusable(true);
                row.setClickable(true);
                row.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(9), AndroidUtilities.dp(6), AndroidUtilities.dp(9));
                row.setBackground(Theme.getSelectorDrawable(false));

                TextView labelTv = new TextView(activity);
                labelTv.setText(styleTitle);
                labelTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
                labelTv.setTextColor(subColor);
                labelTv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(labelTv);

                TextView previewTv = new TextView(activity);
                previewTv.setText(styled);
                previewTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
                previewTv.setTextColor(textColor);
                previewTv.setPadding(0, AndroidUtilities.dp(2), 0, 0);
                previewTv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(previewTv);

                row.setContentDescription(styleTitle + ": " + styled);
                row.setOnClickListener(v -> {
                    String finalOut = TextUtils.isEmpty(raw) ? styled : styled;
                    if (onInsertToChat != null) {
                        onInsertToChat.onApply(finalOut);
                        SaragramUi.showBulletinSafe(fragment, R.raw.contact_check,
                                fa ? "متن زیبانویس در کادر پیام قرار گرفت." : "Styled text inserted into message box.");
                    } else {
                        AndroidUtilities.addToClipboard(finalOut);
                        SaragramUi.showCopyBulletinSafe(fragment, SaragramStrings.get("acc_copied_announcement"));
                    }
                    try { dialog.dismiss(); } catch (Throwable ignore) {}
                });
                row.setOnLongClickListener(v -> {
                    AndroidUtilities.addToClipboard(styled);
                    SaragramUi.showCopyBulletinSafe(fragment, SaragramStrings.get("acc_copied_announcement"));
                    return true;
                });

                listContainer.addView(row, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                if (i + 1 < variants.size()) {
                    View div = new View(activity);
                    div.setBackgroundColor(dividerColor);
                    div.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    listContainer.addView(div, new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, 1));
                }
            }
        };

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { rebuildStyles.run(); }
        });

        rebuildStyles.run();
        if (fragment != null) {
            try { fragment.showDialog(dialog); } catch (Throwable ignore) { dialog.show(); }
        } else {
            try { dialog.show(); } catch (Throwable ignore) {}
        }
    }

    public static List<String[]> generateVariants(String text, boolean fa) {
        List<String[]> out = new ArrayList<>();
        // Persian calligraphic & framed styles
        out.add(new String[]{fa ? "کشیده هنری فارسی" : "Persian Kashida", applyKashida(text, 1)});
        out.add(new String[]{fa ? "کشیده سلطنتی دوبل" : "Double Kashida", applyKashida(text, 2)});
        out.add(new String[]{fa ? "قاب سلطنتی" : "Royal Frame", "꧁༺ " + text + " ༻꧂"});
        out.add(new String[]{fa ? "قاب ستاره‌ای" : "Star Frame", "★彡 " + text + " 彡★"});
        out.add(new String[]{fa ? "قاب الماسی" : "Diamond Frame", "« ✦ " + text + " ✦ »"});
        out.add(new String[]{fa ? "قاب کلاسیک" : "Classic Frame", "ღ ═══ " + text + " ═══ ღ"});
        out.add(new String[]{fa ? "تزئینی نقطه‌دار" : "Sparkle Decor", "•°• " + text + " •°•"});
        out.add(new String[]{fa ? "فاصله‌دار مدرن" : "Wide Spaced", spaceOut(text)});

        // 12 real Unicode English alphabets (visible identically to all Telegram recipients)
        out.add(new String[]{fa ? "انگلیسی ضخیم (Bold Serif)" : "Bold Serif", mapUnicodeFont(text, 0x1D400, 0x1D41A, 0x1D7CE)});
        out.add(new String[]{fa ? "انگلیسی کج (Italic)" : "Italic Serif", mapUnicodeFont(text, 0x1D434, 0x1D44E, 0)});
        out.add(new String[]{fa ? "انگلیسی ضخیم کج (Bold Italic)" : "Bold Italic", mapUnicodeFont(text, 0x1D468, 0x1D482, 0)});
        out.add(new String[]{fa ? "دست‌نویس انگلیسی (Script)" : "Calligraphic Script", mapUnicodeFont(text, 0x1D4D0, 0x1D4EA, 0)});
        out.add(new String[]{fa ? "گوتیک کلاسیک (Fraktur)" : "Fraktur Gothic", mapUnicodeFont(text, 0x1D504, 0x1D51E, 0)});
        out.add(new String[]{fa ? "گوتیک ضخیم (Bold Fraktur)" : "Bold Fraktur", mapUnicodeFont(text, 0x1D56C, 0x1D586, 0)});
        out.add(new String[]{fa ? "دوبل توخالی (Double-Struck)" : "Double-Struck", mapUnicodeFont(text, 0x1D538, 0x1D552, 0x1D7D8)});
        out.add(new String[]{fa ? "مدرن ضخیم (Sans Bold)" : "Sans-Serif Bold", mapUnicodeFont(text, 0x1D5D4, 0x1D5EE, 0x1D7EC)});
        out.add(new String[]{fa ? "تایپ‌رایتر (Monospace)" : "Monospace", mapUnicodeFont(text, 0x1D670, 0x1D68A, 0x1D7F6)});
        out.add(new String[]{fa ? "حروف دایره‌ای (Circled)" : "Circled Letters", mapUnicodeFont(text, 0x24B6, 0x24D0, 0)});
        out.add(new String[]{fa ? "حروف مربعی (Squared)" : "Squared Letters", mapSquared(text)});
        out.add(new String[]{fa ? "پهن ژاپنی (Fullwidth)" : "Fullwidth Aesthetic", mapFullwidth(text)});
        return out;
    }

    private static String applyKashida(String text, int repeat) {
        if (TextUtils.isEmpty(text)) return text;
        StringBuilder sb = new StringBuilder(text.length() * 2);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            sb.append(c);
            if (PERSIAN_DUAL_JOINERS.indexOf(c) >= 0 && i + 1 < text.length()) {
                char next = text.charAt(i + 1);
                if (isPersianLetter(next)) {
                    for (int r = 0; r < repeat; r++) sb.append('\u0640');
                }
            }
        }
        return sb.toString();
    }

    private static boolean isPersianLetter(char c) {
        return (c >= '\u0621' && c <= '\u064A') || c == 'پ' || c == 'چ' || c == 'ژ' || c == 'ک' || c == 'گ' || c == 'ی';
    }

    private static String spaceOut(String text) {
        StringBuilder sb = new StringBuilder(text.length() * 2);
        for (int i = 0; i < text.length(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(text.charAt(i));
        }
        return sb.toString();
    }

    private static String mapUnicodeFont(String text, int upperBase, int lowerBase, int digitBase) {
        StringBuilder sb = new StringBuilder(text.length() * 2);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= 'A' && c <= 'Z') {
                sb.appendCodePoint(fixMathHole(upperBase + (c - 'A'), upperBase, c));
            } else if (c >= 'a' && c <= 'z') {
                sb.appendCodePoint(fixMathHole(lowerBase + (c - 'a'), lowerBase, c));
            } else if (digitBase != 0 && c >= '0' && c <= '9') {
                sb.appendCodePoint(digitBase + (c - '0'));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static int fixMathHole(int cp, int base, char c) {
        // Unicode math italic 'h' is U+210E; Fraktur/Double-Struck have historical BMP codepoints
        if (base == 0x1D44E && c == 'h') return 0x210E;
        if (base == 0x1D504) {
            if (c == 'C') return 0x212D;
            if (c == 'H') return 0x210C;
            if (c == 'I') return 0x2111;
            if (c == 'R') return 0x211C;
            if (c == 'Z') return 0x2128;
        }
        if (base == 0x1D538) {
            if (c == 'C') return 0x2102;
            if (c == 'H') return 0x210D;
            if (c == 'N') return 0x2115;
            if (c == 'P') return 0x2119;
            if (c == 'Q') return 0x211A;
            if (c == 'R') return 0x211D;
            if (c == 'Z') return 0x2124;
        }
        return cp;
    }

    private static String mapSquared(String text) {
        StringBuilder sb = new StringBuilder(text.length() * 2);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= 'A' && c <= 'Z') sb.appendCodePoint(0x1F130 + (c - 'A'));
            else if (c >= 'a' && c <= 'z') sb.appendCodePoint(0x1F130 + (c - 'a'));
            else sb.append(c);
        }
        return sb.toString();
    }

    private static String mapFullwidth(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= 0x21 && c <= 0x7E) sb.append((char) (0xFF00 + (c - 0x20)));
            else sb.append(c);
        }
        return sb.toString();
    }
}
