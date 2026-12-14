package org.telegram.saragram;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.zxing.EncodeHintType;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.TelegramQRCodeWriter;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

import java.util.HashMap;

public final class SaragramQrGenerator {

    private SaragramQrGenerator() {
    }

    public static void showQrDialog(Context context, BaseFragment fragment, String title, String content) {
        if (context == null || TextUtils.isEmpty(content)) {
            return;
        }
        String trimmed = content.trim();
        if (trimmed.length() > 1000) {
            trimmed = trimmed.substring(0, 1000);
        }
        int qrPx = AndroidUtilities.dp(240);
        Bitmap bmp = render(trimmed, qrPx);
        if (bmp == null) {
            return;
        }

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER_HORIZONTAL);
        container.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(12), AndroidUtilities.dp(20), AndroidUtilities.dp(8));

        ImageView imageView = new ImageView(context);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageView.setBackgroundColor(Color.WHITE);
        imageView.setImageBitmap(bmp);
        container.addView(imageView, LayoutHelper.createLinear(240, 240, Gravity.CENTER_HORIZONTAL, 0, 8, 0, 10));

        TextView caption = new TextView(context);
        caption.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        caption.setGravity(Gravity.CENTER);
        caption.setTextColor(Theme.getColor(Theme.key_dialogTextGray2));
        caption.setMaxLines(3);
        caption.setEllipsize(TextUtils.TruncateAt.END);
        caption.setText(trimmed);
        container.addView(caption, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 4, 0, 4, 4));

        final String finalContent = trimmed;
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(TextUtils.isEmpty(title) ? SaragramStrings.get("qr_gen_title") : title);
        builder.setView(container);
        builder.setPositiveButton(SaragramStrings.get("copy_action"), (d, w) -> {
            AndroidUtilities.addToClipboard(finalContent);
            if (fragment != null) {
                SaragramUi.showCopyBulletinSafe(fragment, SaragramStrings.get("profile_id_copied"));
            }
            SaragramAccessibility.announce(SaragramStrings.get("profile_id_copied"));
        });
        builder.setNegativeButton(SaragramStrings.get("ok"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static Bitmap render(String contents, int size) {
        try {
            HashMap<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 1);
            TelegramQRCodeWriter writer = new TelegramQRCodeWriter();
            return writer.encode(contents, size, size, hints, null);
        } catch (Throwable ignore) {
            return null;
        }
    }
}
