package org.telegram.saragram;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Generates high-resolution shareable Quote Card images from any text message (Feature #6).
 */
public final class SaragramQuoteCardHelper {

    private SaragramQuoteCardHelper() {
    }

    public static void generateAndShare(Context context, BaseFragment fragment, String author, MessageObject msg) {
        if (context == null || msg == null) return;
        CharSequence raw = SaragramAccessibility.extractCopyableText(msg);
        if (TextUtils.isEmpty(raw)) {
            if (fragment != null) {
                BulletinFactory.of(fragment).createErrorBulletin(
                        SaragramStrings.isPersian() ? "این پیام متن قابل تبدیل ندارد." : "This message has no text."
                ).show();
            }
            return;
        }
        String text = raw.toString().trim();
        if (text.length() > 650) {
            text = text.substring(0, 650) + "…";
        }
        String dateLabel = msg.messageOwner != null && msg.messageOwner.date > 0
                ? JalaliCalendar.formatDayMonth(msg.messageOwner.date * 1000L)
                : "";
        final String finalText = text;
        final String safeAuthor = TextUtils.isEmpty(author) ? "Saragram" : author.trim();

        new Thread(() -> {
            try {
                File out = renderCard(context, safeAuthor, finalText, dateLabel);
                AndroidUtilities.runOnUIThread(() -> {
                    if (out != null && out.exists()) {
                        SaragramMediaSaver.shareFile(context, out, "image/png");
                        if (fragment != null) {
                            SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, SaragramStrings.isPersian() ? "کارت نقل‌قول آماده اشتراک‌گذاری شد." : "Quote card ready to share.");
                        }
                    }
                });
            } catch (Throwable ignore) {
            }
        }, "SaragramQuoteCard").start();
    }

    private static File renderCard(Context context, String author, String text, String dateLabel) throws Exception {
        int size = 1080;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        // Elegant deep sapphire-to-violet gradient background
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setShader(new LinearGradient(0, 0, size, size,
                new int[]{0xFF0F172A, 0xFF1E293B, 0xFF1E3A8A}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, size, size, bg);

        // Glass card container
        Paint card = new Paint(Paint.ANTI_ALIAS_FLAG);
        card.setColor(0x22FFFFFF);
        RectF cardRect = new RectF(72, 110, size - 72, size - 110);
        c.drawRoundRect(cardRect, 48, 48, card);

        Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(2.5f);
        border.setColor(0x4438BDF8);
        c.drawRoundRect(cardRect, 48, 48, border);

        // Decorative quote mark
        Paint quoteMark = new Paint(Paint.ANTI_ALIAS_FLAG);
        quoteMark.setColor(0x6638BDF8);
        quoteMark.setTextSize(140);
        quoteMark.setTypeface(Typeface.DEFAULT_BOLD);
        c.drawText("“", 115, 235, quoteMark);

        // Message body layout
        TextPaint bodyPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        bodyPaint.setColor(Color.WHITE);
        bodyPaint.setTextSize(text.length() > 300 ? 34f : text.length() > 140 ? 42f : 50f);
        Typeface tf = AndroidUtilities.getTypeface("fonts/rmedium.ttf");
        if (tf != null) bodyPaint.setTypeface(tf);

        int textW = size - 230;
        StaticLayout layout;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            layout = StaticLayout.Builder.obtain(text, 0, text.length(), bodyPaint, textW)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setLineSpacing(14f, 1.15f)
                    .setMaxLines(14)
                    .setEllipsize(TextUtils.TruncateAt.END)
                    .build();
        } else {
            layout = new StaticLayout(text, bodyPaint, textW, Layout.Alignment.ALIGN_CENTER, 1.15f, 14f, false);
        }
        float textTop = Math.max(230f, (size - layout.getHeight()) / 2f - 24f);
        c.save();
        c.translate(115, textTop);
        layout.draw(c);
        c.restore();

        // Author & Date footer
        Paint metaPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        metaPaint.setColor(0xFF38BDF8);
        metaPaint.setTextSize(34f);
        metaPaint.setTextAlign(Paint.Align.CENTER);
        if (tf != null) metaPaint.setTypeface(tf);
        String footer = dateLabel.isEmpty() ? author : (author + "  •  " + dateLabel);
        c.drawText(footer, size / 2f, size - 190, metaPaint);

        Paint brandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        brandPaint.setColor(0x88CBD5E1);
        brandPaint.setTextSize(26f);
        brandPaint.setTextAlign(Paint.Align.CENTER);
        c.drawText("Saragram", size / 2f, size - 135, brandPaint);

        File dir = new File(context.getCacheDir(), "saragram_quotes");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "quote_" + System.currentTimeMillis() + ".png");
        try (FileOutputStream fos = new FileOutputStream(out)) {
            bmp.compress(Bitmap.CompressFormat.PNG, 95, fos);
        }
        bmp.recycle();
        return out;
    }
}
