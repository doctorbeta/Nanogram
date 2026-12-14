package org.telegram.saragram;

import android.content.Context;
import android.graphics.Color;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Full visual customization for Anti-Deleted messages: opacity, tag color, bubble highlight tint,
 * tint strength, custom tag text, and optional strikethrough.
 */
public class SaragramAntiDeleteStyleActivity extends UniversalFragment {

    private static final int ID_STYLE_ENABLED = 1;
    private static final int ID_OPACITY = 2;
    private static final int ID_TAG_COLOR = 3;
    private static final int ID_BUBBLE_TINT = 4;
    private static final int ID_BUBBLE_TINT_ALPHA = 5;
    private static final int ID_CUSTOM_TAG = 6;
    private static final int ID_STRIKETHROUGH = 7;
    private static final int ID_RESET_DEFAULTS = 8;

    private static final int[] COLOR_VALUES = {
            0,
            0xFFE53935,
            0xFFC81D4E,
            0xFFFB8C00,
            0xFFF9A825,
            0xFF8E24AA,
            0xFF1E88E5,
            0xFF00897B,
            0xFF78909C
    };

    private static final String[] COLOR_KEYS = {
            "antidelete_color_default",
            "antidelete_color_red",
            "antidelete_color_crimson",
            "antidelete_color_orange",
            "antidelete_color_amber",
            "antidelete_color_purple",
            "antidelete_color_blue",
            "antidelete_color_teal",
            "antidelete_color_gray"
    };

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        fragmentView = super.createView(context);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        return fragmentView;
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    protected CharSequence getTitle() {
        return SaragramStrings.get("antidelete_style_title");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(SaragramStrings.get("sec_antidelete_style")));
        items.add(UItem.asCheck(ID_STYLE_ENABLED, SaragramStrings.get("antidelete_style_enabled"))
                .setChecked(SaragramConfig.isAntiDeleteStyleEnabled()));

        if (SaragramConfig.isAntiDeleteStyleEnabled()) {
            String opacityLabel = formatPercent(SaragramConfig.getAntiDeleteOpacityPercent());
            items.add(UItem.asButton(ID_OPACITY, SaragramStrings.get("antidelete_opacity"), opacityLabel));
            items.add(UItem.asButton(ID_TAG_COLOR, SaragramStrings.get("antidelete_tag_color"), describeColor(SaragramConfig.getAntiDeleteTagColor(), false)));
            items.add(UItem.asButton(ID_BUBBLE_TINT, SaragramStrings.get("antidelete_bubble_tint"), describeColor(SaragramConfig.getAntiDeleteBubbleTintColor(), true)));
            if (SaragramConfig.getAntiDeleteBubbleTintColor() != 0) {
                String tintAlphaLabel = formatPercent(SaragramConfig.getAntiDeleteBubbleTintAlphaPercent());
                items.add(UItem.asButton(ID_BUBBLE_TINT_ALPHA, SaragramStrings.get("antidelete_bubble_tint_alpha"), tintAlphaLabel));
            }
            items.add(UItem.asButton(ID_CUSTOM_TAG, SaragramStrings.get("antidelete_custom_tag"), SaragramAntiDeleteManager.getDeletedTagText()));
            items.add(UItem.asCheck(ID_STRIKETHROUGH, SaragramStrings.get("antidelete_strikethrough"))
                    .setChecked(SaragramConfig.isAntiDeleteStrikethrough()));
            items.add(UItem.asButton(ID_RESET_DEFAULTS, SaragramStrings.get("antidelete_style_reset")));
        }

        items.add(UItem.asShadow(SaragramStrings.get("antidelete_style_info")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_STYLE_ENABLED:
                SaragramConfig.setAntiDeleteStyleEnabled(!SaragramConfig.isAntiDeleteStyleEnabled());
                notifyChats();
                break;
            case ID_OPACITY:
                showPercentSliderDialog(
                        SaragramStrings.get("antidelete_opacity"),
                        25,
                        100,
                        SaragramConfig.getAntiDeleteOpacityPercent(),
                        val -> {
                            SaragramConfig.setAntiDeleteOpacityPercent(val);
                            notifyChats();
                            listView.adapter.update(true);
                        }
                );
                return;
            case ID_TAG_COLOR:
                showColorPickerDialog(false);
                return;
            case ID_BUBBLE_TINT:
                showColorPickerDialog(true);
                return;
            case ID_BUBBLE_TINT_ALPHA:
                showPercentSliderDialog(
                        SaragramStrings.get("antidelete_bubble_tint_alpha"),
                        8,
                        70,
                        SaragramConfig.getAntiDeleteBubbleTintAlphaPercent(),
                        val -> {
                            SaragramConfig.setAntiDeleteBubbleTintAlphaPercent(val);
                            notifyChats();
                            listView.adapter.update(true);
                        }
                );
                return;
            case ID_CUSTOM_TAG:
                showCustomTagDialog();
                return;
            case ID_STRIKETHROUGH:
                SaragramConfig.setAntiDeleteStrikethrough(!SaragramConfig.isAntiDeleteStrikethrough());
                notifyChats();
                break;
            case ID_RESET_DEFAULTS:
                SaragramConfig.setAntiDeleteStyleEnabled(true);
                SaragramConfig.setAntiDeleteOpacityPercent(55);
                SaragramConfig.setAntiDeleteTagColor(0);
                SaragramConfig.setAntiDeleteBubbleTintColor(0);
                SaragramConfig.setAntiDeleteBubbleTintAlphaPercent(24);
                SaragramConfig.setAntiDeleteCustomTag("");
                SaragramConfig.setAntiDeleteStrikethrough(false);
                notifyChats();
                BulletinFactory.of(this).createSimpleBulletin(
                        org.telegram.messenger.R.raw.contact_check,
                        SaragramStrings.get("antidelete_style_reset_done")
                ).show();
                break;
            default:
                return;
        }
        listView.adapter.update(true);
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private interface IntConsumer {
        void accept(int value);
    }

    private void showPercentSliderDialog(String title, int minVal, int maxVal, int currentVal, IntConsumer onSave) {
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(24);
        root.setPadding(pad, AndroidUtilities.dp(12), pad, AndroidUtilities.dp(8));

        TextView valueLabel = new TextView(context);
        valueLabel.setTextSize(18);
        valueLabel.setGravity(Gravity.CENTER);
        valueLabel.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        valueLabel.setText(formatPercent(currentVal));
        root.addView(valueLabel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        SeekBar seekBar = new SeekBar(context);
        seekBar.setMax(maxVal - minVal);
        seekBar.setProgress(Math.max(0, Math.min(maxVal - minVal, currentVal - minVal)));
        seekBar.setContentDescription(title + " " + formatPercent(currentVal));
        final int[] selected = {currentVal};
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                selected[0] = minVal + progress;
                String pct = formatPercent(selected[0]);
                valueLabel.setText(pct);
                sb.setContentDescription(title + " " + pct);
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                SaragramAccessibility.announce(formatPercent(selected[0]));
            }
        });
        root.addView(seekBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setView(root);
        builder.setPositiveButton(SaragramStrings.get("save"), (d, w) -> onSave.accept(selected[0]));
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        showDialog(builder.create());
    }

    private void showColorPickerDialog(boolean forBubble) {
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        CharSequence[] labels = new CharSequence[COLOR_VALUES.length + 1];
        for (int i = 0; i < COLOR_VALUES.length; i++) {
            if (i == 0 && forBubble) {
                labels[i] = SaragramStrings.get("antidelete_color_none");
            } else {
                labels[i] = SaragramStrings.get(COLOR_KEYS[i]);
            }
        }
        labels[COLOR_VALUES.length] = SaragramStrings.get("antidelete_color_custom_hex");

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get(forBubble ? "antidelete_bubble_tint" : "antidelete_tag_color"));
        builder.setItems(labels, (d, which) -> {
            if (which == COLOR_VALUES.length) {
                showHexColorDialog(forBubble);
                return;
            }
            if (which >= 0 && which < COLOR_VALUES.length) {
                int chosen = COLOR_VALUES[which];
                if (forBubble) {
                    SaragramConfig.setAntiDeleteBubbleTintColor(chosen);
                } else {
                    SaragramConfig.setAntiDeleteTagColor(chosen);
                }
                notifyChats();
                listView.adapter.update(true);
            }
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        showDialog(builder.create());
    }

    private void showHexColorDialog(boolean forBubble) {
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        int current = forBubble ? SaragramConfig.getAntiDeleteBubbleTintColor() : SaragramConfig.getAntiDeleteTagColor();
        FrameLayout container = new FrameLayout(context);
        EditText input = new EditText(context);
        SaragramUi.styleEditText(input, null);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setHint("#E53935");
        if (current != 0) {
            input.setText(String.format(Locale.US, "#%06X", current & 0xFFFFFF));
        }
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        container.addView(input, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 24, 8, 24, 0));

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("antidelete_color_custom_hex"));
        builder.setView(container);
        builder.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            String raw = input.getText() != null ? input.getText().toString().trim() : "";
            if (!raw.startsWith("#")) {
                raw = "#" + raw;
            }
            try {
                int parsed = Color.parseColor(raw) | 0xFF000000;
                if (forBubble) {
                    SaragramConfig.setAntiDeleteBubbleTintColor(parsed);
                } else {
                    SaragramConfig.setAntiDeleteTagColor(parsed);
                }
                notifyChats();
                listView.adapter.update(true);
            } catch (Throwable e) {
                SaragramUi.showErrorBulletinSafe(this, SaragramStrings.get("antidelete_color_hex_invalid"));
            }
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        showDialog(builder.create());
    }

    private void showCustomTagDialog() {
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        FrameLayout container = new FrameLayout(context);
        EditText input = new EditText(context);
        SaragramUi.styleEditText(input, null);
        input.setSingleLine(true);
        input.setHint(SaragramStrings.get("msg_deleted_tag"));
        input.setText(SaragramConfig.getAntiDeleteCustomTag());
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        container.addView(input, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 24, 8, 24, 0));

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("antidelete_custom_tag"));
        builder.setView(container);
        builder.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            SaragramConfig.setAntiDeleteCustomTag(input.getText() != null ? input.getText().toString() : "");
            notifyChats();
            listView.adapter.update(true);
        });
        builder.setNeutralButton(SaragramStrings.get("reset_default"), (d, w) -> {
            SaragramConfig.setAntiDeleteCustomTag("");
            notifyChats();
            listView.adapter.update(true);
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        showDialog(builder.create());
    }

    private void notifyChats() {
        getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
    }

    private static String formatPercent(int percent) {
        String s = percent + "%";
        return SaragramStrings.isPersian() ? SaragramStrings.toPersianDigits(s) : s;
    }

    private static String describeColor(int color, boolean forBubble) {
        if (color == 0) {
            return SaragramStrings.get(forBubble ? "antidelete_color_none" : "antidelete_color_default");
        }
        for (int i = 1; i < COLOR_VALUES.length; i++) {
            if (COLOR_VALUES[i] == color) {
                return SaragramStrings.get(COLOR_KEYS[i]);
            }
        }
        return String.format(Locale.US, "#%06X", color & 0xFFFFFF);
    }

    public static String getSummary() {
        if (!SaragramConfig.isAntiDeleteStyleEnabled()) {
            return SaragramStrings.get("proxy_mode_off");
        }
        return formatPercent(SaragramConfig.getAntiDeleteOpacityPercent());
    }
}
