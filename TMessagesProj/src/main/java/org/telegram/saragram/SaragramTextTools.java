package org.telegram.saragram;

import android.content.Context;
import android.text.TextUtils;

import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.ChatActivityEnterView;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Inline calculator (=expr), quick Persian/English text normalizer, and auto-split for >4096 char messages.
 */
public final class SaragramTextTools {

    private SaragramTextTools() {
    }

    public static List<String> splitMessage(String text, int maxLen) {
        List<String> parts = new ArrayList<>();
        if (TextUtils.isEmpty(text) || maxLen < 200 || text.length() <= maxLen) {
            parts.add(text == null ? "" : text);
            return parts;
        }
        int pos = 0;
        int len = text.length();
        while (pos < len) {
            if (len - pos <= maxLen) {
                parts.add(text.substring(pos));
                break;
            }
            int end = pos + maxLen;
            int splitAt = text.lastIndexOf('\n', end);
            if (splitAt <= pos + maxLen / 2) {
                splitAt = text.lastIndexOf(' ', end);
            }
            if (splitAt <= pos + maxLen / 2) {
                splitAt = end;
            }
            String chunk = text.substring(pos, splitAt).trim();
            if (!chunk.isEmpty()) {
                parts.add(chunk);
            }
            pos = splitAt;
            while (pos < len && (text.charAt(pos) == ' ' || text.charAt(pos) == '\n')) {
                pos++;
            }
        }
        return parts;
    }

    public static String toEnglishDigits(String input) {
        if (input == null) {
            return "";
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

    public static String cleanWhitespace(String input) {
        if (input == null) {
            return "";
        }
        String[] lines = input.replace("\r\n", "\n").split("\n", -1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            String cleaned = lines[i].trim().replaceAll("[ \\t]{2,}", " ");
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(cleaned);
        }
        return sb.toString().replaceAll("\\n{3,}", "\n\n").trim();
    }

    /**
     * Evaluates expressions starting with '=' (e.g. "=250000*12", "=(100+50)/3").
     * Returns formatted result string or null if not a valid math expression.
     */
    public static String evaluateInlineCalc(String raw) {
        if (TextUtils.isEmpty(raw)) {
            return null;
        }
        String trimmed = raw.trim();
        if (!trimmed.startsWith("=") || trimmed.length() < 2) {
            return null;
        }
        String expr = toEnglishDigits(trimmed.substring(1))
                .replace('×', '*')
                .replace('÷', '/')
                .replace('−', '-')
                .replace(',', '.')
                .replace(" ", "");
        if (expr.isEmpty()) {
            return null;
        }
        try {
            ExprParser parser = new ExprParser(expr);
            double val = parser.parseExpression();
            if (parser.pos != expr.length() || Double.isNaN(val) || Double.isInfinite(val)) {
                return null;
            }
            DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.US);
            DecimalFormat df = new DecimalFormat("#,##0.######", sym);
            String formatted = df.format(val);
            if (SaragramStrings.isPersian()) {
                formatted = SaragramStrings.toPersianDigits(formatted);
            }
            return formatted;
        } catch (Throwable ignore) {
            return null;
        }
    }

    public static void showToolsDialog(Context context, BaseFragment fragment, ChatActivityEnterView enterView) {
        if (context == null || enterView == null || enterView.getEditField() == null) {
            return;
        }
        CharSequence cur = enterView.getEditField().getText();
        final String text = cur != null ? cur.toString() : "";
        if (text.trim().isEmpty()) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("text_tools_empty"));
            }
            return;
        }
        CharSequence[] items = new CharSequence[]{
                SaragramStrings.get("text_tool_to_fa_digits"),
                SaragramStrings.get("text_tool_to_en_digits"),
                SaragramStrings.get("text_tool_clean_spaces"),
                SaragramStrings.get("text_tool_eval_calc")
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("text_tools_title"));
        builder.setItems(items, (d, which) -> {
            String result = null;
            if (which == 0) {
                result = SaragramStrings.toPersianDigits(text);
            } else if (which == 1) {
                result = toEnglishDigits(text);
            } else if (which == 2) {
                result = cleanWhitespace(text);
            } else if (which == 3) {
                String exprInput = text.trim().startsWith("=") ? text.trim() : ("=" + text.trim());
                result = evaluateInlineCalc(exprInput);
                if (result == null && fragment != null) {
                    SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("text_tool_calc_invalid"));
                    return;
                }
            }
            if (result != null) {
                enterView.setFieldText(result);
                enterView.getEditField().setSelection(result.length());
                SaragramAccessibility.announce(SaragramStrings.get("text_tools_applied"));
            }
        });
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static final class ExprParser {
        private final String s;
        int pos = 0;

        ExprParser(String s) {
            this.s = s;
        }

        double parseExpression() {
            double x = parseTerm();
            while (pos < s.length()) {
                char op = s.charAt(pos);
                if (op == '+') {
                    pos++;
                    x += parseTerm();
                } else if (op == '-') {
                    pos++;
                    x -= parseTerm();
                } else {
                    break;
                }
            }
            return x;
        }

        private double parseTerm() {
            double x = parsePower();
            while (pos < s.length()) {
                char op = s.charAt(pos);
                if (op == '*') {
                    pos++;
                    x *= parsePower();
                } else if (op == '/') {
                    pos++;
                    double d = parsePower();
                    if (d == 0.0) throw new ArithmeticException("div0");
                    x /= d;
                } else if (op == '%') {
                    pos++;
                    double d = parsePower();
                    if (d == 0.0) throw new ArithmeticException("mod0");
                    x %= d;
                } else {
                    break;
                }
            }
            return x;
        }

        private double parsePower() {
            double x = parseFactor();
            if (pos < s.length() && s.charAt(pos) == '^') {
                pos++;
                x = Math.pow(x, parsePower());
            }
            return x;
        }

        private double parseFactor() {
            if (pos >= s.length()) {
                throw new IllegalArgumentException("eof");
            }
            char c = s.charAt(pos);
            if (c == '+') {
                pos++;
                return parseFactor();
            }
            if (c == '-') {
                pos++;
                return -parseFactor();
            }
            if (c == '(') {
                pos++;
                double x = parseExpression();
                if (pos >= s.length() || s.charAt(pos) != ')') {
                    throw new IllegalArgumentException("paren");
                }
                pos++;
                return x;
            }
            int start = pos;
            boolean hasDot = false;
            while (pos < s.length()) {
                char ch = s.charAt(pos);
                if (ch >= '0' && ch <= '9') {
                    pos++;
                } else if (ch == '.' && !hasDot) {
                    hasDot = true;
                    pos++;
                } else {
                    break;
                }
            }
            if (pos == start) {
                throw new IllegalArgumentException("num");
            }
            return Double.parseDouble(s.substring(start, pos));
        }
    }
}
