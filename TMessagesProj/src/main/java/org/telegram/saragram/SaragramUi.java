package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;

/**
 * Shared UI styling and crash-safe presentation helpers for all Saragram dialogs, inputs, and bulletins.
 */
public final class SaragramUi {

    private SaragramUi() {
    }

    public static boolean isActivityUsable(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return false;
        }
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN_MR1 || !activity.isDestroyed();
    }

    public static boolean isFragmentAttached(BaseFragment fragment) {
        return fragment != null
                && fragment.getFragmentView() != null
                && isActivityUsable(fragment.getParentActivity());
    }

    /**
     * Styles an EditText so text, hint, cursor, and box border stay high-contrast on Android 14-16
     * regardless of system Light/Dark vs Telegram Light/Dark/AMOLED theme mismatch.
     */
    public static EditText styleEditText(EditText input, String hintText) {
        if (input == null) {
            return null;
        }
        int dialogBg = Theme.getColor(Theme.key_dialogBackground);
        boolean darkDialog = isColorDark(dialogBg);

        int textColor = Theme.getColor(Theme.key_dialogTextBlack);
        int hintColor = Theme.getColor(Theme.key_dialogTextHint);
        if (isColorDark(textColor) == darkDialog) {
            textColor = darkDialog ? 0xFFF2F4F7 : 0xFF1A1D21;
        }
        if (Math.abs(luminance(hintColor) - luminance(dialogBg)) < 0.18f) {
            hintColor = darkDialog ? 0xFFA0A8B3 : 0xFF6B7280;
        }

        int fieldFill = darkDialog ? blendColor(dialogBg, 0xFFFFFFFF, 0.08f) : blendColor(dialogBg, 0xFF000000, 0.045f);
        int borderColor = darkDialog ? 0x66FFFFFF : 0x44000000;

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(AndroidUtilities.dp(10));
        bg.setColor(fieldFill);
        bg.setStroke(AndroidUtilities.dp(1.2f), borderColor);

        input.setBackground(bg);
        input.setTextColor(textColor);
        input.setHintTextColor(hintColor);
        input.setHighlightColor(Theme.getColor(Theme.key_chat_inTextSelectionHighlight));
        input.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
        input.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));
        input.setMinimumHeight(AndroidUtilities.dp(46));
        input.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        boolean multiline = (input.getInputType() & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
        input.setGravity((LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT) | (multiline ? Gravity.TOP : Gravity.CENTER_VERTICAL));
        if (multiline) {
            // Bug #8 fix: allow smooth manual vertical scrolling of long text inside dialogs & ScrollViews
            input.setVerticalScrollBarEnabled(true);
            input.setScrollBarStyle(View.SCROLLBARS_INSIDE_INSET);
            input.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
            input.setScrollContainer(true);
            input.setMovementMethod(android.text.method.ScrollingMovementMethod.getInstance());
            input.setOnTouchListener((v, event) -> {
                if (v.hasFocus() && (v.canScrollVertically(1) || v.canScrollVertically(-1))) {
                    android.view.ViewParent parent = v.getParent();
                    if (parent != null) {
                        int act = event.getActionMasked();
                        if (act == android.view.MotionEvent.ACTION_DOWN || act == android.view.MotionEvent.ACTION_MOVE) {
                            parent.requestDisallowInterceptTouchEvent(true);
                        } else if (act == android.view.MotionEvent.ACTION_UP || act == android.view.MotionEvent.ACTION_CANCEL) {
                            parent.requestDisallowInterceptTouchEvent(false);
                        }
                    }
                }
                return false;
            });
        }

        if (!TextUtils.isEmpty(hintText)) {
            input.setHint(hintText);
            if (TextUtils.isEmpty(input.getContentDescription())) {
                input.setContentDescription(hintText);
            }
        }
        if (input.getId() == View.NO_ID) {
            input.setId(View.generateViewId());
        }
        return input;
    }

    public static LinearLayout createDialogContainer(Context context) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));
        return box;
    }

    public static EditText createTextInput(Context context, String hintText, int inputType, boolean multiline) {
        EditText input = createStyledInput(context, hintText, inputType, multiline);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = AndroidUtilities.dp(6);
        lp.bottomMargin = AndroidUtilities.dp(6);
        input.setLayoutParams(lp);
        return input;
    }

    public static EditText createStyledInput(Context context, String hintText, int inputType, boolean multiline) {
        EditText input = new EditText(context);
        input.setInputType(multiline ? (inputType | InputType.TYPE_TEXT_FLAG_MULTI_LINE) : inputType);
        input.setSingleLine(!multiline);
        if (multiline) {
            input.setMinLines(3);
            input.setMaxLines(6);
        }
        return styleEditText(input, hintText);
    }

    public static EditText addLabeledInput(LinearLayout container, Context context, String labelText, String hintText, int inputType, boolean multiline) {
        TextView label = new TextView(context);
        label.setText(labelText);
        int dialogBg = Theme.getColor(Theme.key_dialogBackground);
        boolean darkDialog = isColorDark(dialogBg);
        int labelColor = Theme.getColor(Theme.key_dialogTextBlack);
        if (isColorDark(labelColor) == darkDialog) {
            labelColor = darkDialog ? 0xFFF2F4F7 : 0xFF1A1D21;
        }
        label.setTextColor(labelColor);
        label.setTypeface(AndroidUtilities.bold());
        label.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        label.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        labelLp.topMargin = container.getChildCount() == 0 ? AndroidUtilities.dp(4) : AndroidUtilities.dp(12);
        labelLp.bottomMargin = AndroidUtilities.dp(5);
        container.addView(label, labelLp);

        EditText input = createStyledInput(context, hintText, inputType, multiline);
        label.setLabelFor(input.getId());
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        container.addView(input, inputLp);
        return input;
    }

    public static void showBulletinSafe(BaseFragment fragment, int iconRes, CharSequence text) {
        if (TextUtils.isEmpty(text)) {
            return;
        }
        AndroidUtilities.runOnUIThread(() -> {
            if (!isFragmentAttached(fragment)) {
                return;
            }
            try {
                BulletinFactory.of(fragment).createSimpleBulletin(iconRes, text).show();
            } catch (Throwable ignore) {
            }
        });
    }

    public static void showErrorBulletinSafe(BaseFragment fragment, CharSequence text) {
        if (TextUtils.isEmpty(text)) {
            return;
        }
        AndroidUtilities.runOnUIThread(() -> {
            if (!isFragmentAttached(fragment)) {
                return;
            }
            try {
                BulletinFactory.of(fragment).createErrorBulletin(text).show();
            } catch (Throwable ignore) {
            }
        });
    }

    public static void showCopyBulletinSafe(BaseFragment fragment, CharSequence text) {
        if (TextUtils.isEmpty(text)) {
            return;
        }
        AndroidUtilities.runOnUIThread(() -> {
            if (!isFragmentAttached(fragment)) {
                return;
            }
            try {
                BulletinFactory.of(fragment).createCopyBulletin(text.toString()).show();
            } catch (Throwable ignore) {
            }
        });
    }

    public static void showDialogSafe(Activity activity, BaseFragment fragment, AlertDialog.Builder builder) {
        if (builder == null) {
            return;
        }
        AndroidUtilities.runOnUIThread(() -> {
            try {
                Activity target = activity != null ? activity : (fragment != null ? fragment.getParentActivity() : null);
                if (!isActivityUsable(target)) {
                    return;
                }
                AlertDialog dialog = builder.create();
                if (isFragmentAttached(fragment)) {
                    fragment.showDialog(dialog);
                } else {
                    dialog.show();
                }
            } catch (Throwable ignore) {
            }
        });
    }

    public static void showToastSafe(Context ctx, CharSequence text, int duration) {
        if (TextUtils.isEmpty(text)) {
            return;
        }
        AndroidUtilities.runOnUIThread(() -> {
            try {
                Context appCtx = ctx != null ? ctx.getApplicationContext() : ApplicationLoader.applicationContext;
                if (appCtx != null) {
                    Toast.makeText(appCtx, text, duration).show();
                }
            } catch (Throwable ignore) {
            }
        });
    }

    private static float luminance(int color) {
        float r = Color.red(color) / 255f;
        float g = Color.green(color) / 255f;
        float b = Color.blue(color) / 255f;
        return 0.2126f * r + 0.7152f * g + 0.0722f * b;
    }

    private static boolean isColorDark(int color) {
        return luminance(color) < 0.45f;
    }

    private static int blendColor(int base, int overlay, float ratio) {
        float inv = 1f - ratio;
        int r = Math.round(Color.red(base) * inv + Color.red(overlay) * ratio);
        int g = Math.round(Color.green(base) * inv + Color.green(overlay) * ratio);
        int b = Math.round(Color.blue(base) * inv + Color.blue(overlay) * ratio);
        return Color.argb(255, Math.min(255, Math.max(0, r)), Math.min(255, Math.max(0, g)), Math.min(255, Math.max(0, b)));
    }
}
