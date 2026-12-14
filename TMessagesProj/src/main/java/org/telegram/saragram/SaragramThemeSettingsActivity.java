package org.telegram.saragram;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/**
 * Visual Theme Studio & Custom Chat Bubble Color Picker for Saragram.
 * Includes 8 designer presets plus custom color selection for outgoing bubble,
 * incoming bubble, header, and chat background.
 */
public class SaragramThemeSettingsActivity extends UniversalFragment {

    private static final int ID_PREVIEW = 10;
    private static final int ID_PRESET_BASE = 100;
    private static final int ID_CUSTOM_OUT = 201;
    private static final int ID_CUSTOM_IN = 202;
    private static final int ID_CUSTOM_HEADER = 203;
    private static final int ID_CUSTOM_BG = 204;
    private static final int ID_RESET_DEFAULT = 300;

    private static final String[] SWATCH_NAMES_FA = {
            "آبی روشن", "آبی کلاسیک", "زرشکی سلطنتی", "شرابی تیره",
            "زمردی", "سبز تیره", "بنفش کهکشانی", "یاسی تیره",
            "طلایی کهربایی", "نارنجی گرم", "فیروزه‌ای اقیانوسی", "سرمه‌ای شب",
            "رزگلد", "ذغالی مشکی", "مشکی مطلق (AMOLED)", "سفید کلاسیک"
    };
    private static final String[] SWATCH_NAMES_EN = {
            "Bright Blue", "Classic Blue", "Royal Crimson", "Deep Wine",
            "Emerald", "Forest Green", "Cosmic Violet", "Deep Plum",
            "Amber Gold", "Warm Orange", "Ocean Teal", "Midnight Navy",
            "Rose Gold", "Charcoal", "Pitch Black (AMOLED)", "Classic White"
    };
    private static final int[] SWATCH_COLORS = {
            0xFF1D63ED, 0xFF1E40AF, 0xFF8F1D3E, 0xFF5B1026,
            0xFF0F7657, 0xFF094D38, 0xFF6633B3, 0xFF401D78,
            0xFF966A12, 0xFFC2410C, 0xFF0E7490, 0xFF0F172A,
            0xFFAD4D6E, 0xFF161920, 0xFF000000, 0xFFF3F4F6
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
        return SaragramStrings.get("v21_theme_studio");
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        boolean fa = SaragramStrings.isPersian();
        int activePreset = SaragramConfig.getChatThemePreset();

        if (getParentActivity() != null) {
            items.add(UItem.asCustom(ID_PREVIEW, buildPreviewCard(getParentActivity())));
        }

        items.add(UItem.asHeader(fa ? "تم‌های آماده و حرفه‌ای چت" : "Ready-Made Designer Chat Themes"));
        items.add(UItem.asCheck(ID_PRESET_BASE + SaragramThemeStudio.PRESET_DEFAULT,
                fa ? "تم پیش‌فرض تلگرام (خاموش)" : "Telegram Default (Off)")
                .setChecked(activePreset == SaragramThemeStudio.PRESET_DEFAULT));

        for (SaragramThemeStudio.Palette p : SaragramThemeStudio.PRESETS) {
            items.add(UItem.asCheck(ID_PRESET_BASE + p.id, fa ? p.nameFa : p.nameEn)
                    .setChecked(activePreset == p.id));
        }

        items.add(UItem.asHeader(fa ? "ساخت تم شخصی (شخصی‌سازی کامل رنگ‌ها)" : "Custom Theme Color Studio"));
        items.add(UItem.asButton(ID_CUSTOM_OUT,
                fa ? "رنگ حباب پیام من" : "My Message Bubble Color",
                colorHex(SaragramConfig.getCustomThemeOutBubble())));
        items.add(UItem.asButton(ID_CUSTOM_IN,
                fa ? "رنگ حباب پیام طرف مقابل" : "Incoming Message Bubble Color",
                colorHex(SaragramConfig.getCustomThemeInBubble())));
        items.add(UItem.asButton(ID_CUSTOM_HEADER,
                fa ? "رنگ نوار بالای صفحه (هدر)" : "Top Header Bar Color",
                colorHex(SaragramConfig.getCustomThemeHeader())));
        items.add(UItem.asButton(ID_CUSTOM_BG,
                fa ? "رنگ پس‌زمینه چت" : "Chat Background Color",
                colorHex(SaragramConfig.getCustomThemeChatBg())));
        items.add(UItem.asButton(ID_RESET_DEFAULT,
                fa ? "بازگشت به تم پیش‌فرض" : "Reset to Default Theme"));
        items.add(UItem.asShadow(fa
                ? "رنگ متن، ساعت و پاسخ روی هر حباب به صورت خودکار برای بالاترین خوانایی تنظیم می‌شود."
                : "Text, time, and reply contrast automatically adapt to every bubble color."));
    }

    private View buildPreviewCard(Context ctx) {
        boolean fa = SaragramStrings.isPersian();
        SaragramThemeStudio.Palette pal = SaragramThemeStudio.getActivePalette();
        int bg = pal != null ? pal.chatBg : 0xFF0E1621;
        int hdr = pal != null ? pal.header : 0xFF17212B;
        int inC = pal != null ? pal.inBubble : 0xFF182533;
        int outC = pal != null ? pal.outBubble : 0xFF2B5278;

        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(bg);
        cardBg.setCornerRadius(AndroidUtilities.dp(14));
        card.setBackground(cardBg);
        card.setPadding(0, 0, 0, AndroidUtilities.dp(12));

        TextView headerView = new TextView(ctx);
        headerView.setText(fa ? ("پیش‌نمایش زنده: " + SaragramThemeStudio.getCurrentThemeLabel())
                : ("Live Preview: " + SaragramThemeStudio.getCurrentThemeLabel()));
        headerView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        headerView.setTypeface(AndroidUtilities.bold());
        headerView.setTextColor(SaragramThemeStudio.isDark(hdr) ? Color.WHITE : 0xFF111827);
        headerView.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
        GradientDrawable hdrBg = new GradientDrawable();
        hdrBg.setColor(hdr);
        float r = AndroidUtilities.dp(14);
        hdrBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        headerView.setBackground(hdrBg);
        card.addView(headerView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView inBubble = new TextView(ctx);
        inBubble.setText(fa ? "پیام طرف مقابل: سلام! این تم جدید ساراگرام خیلی شیک شده." : "Incoming: Hey! This new Saragram theme looks awesome.");
        inBubble.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        inBubble.setTextColor(SaragramThemeStudio.isDark(inC) ? 0xFFF3F4F6 : 0xFF111827);
        inBubble.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(inC);
        inBg.setCornerRadius(AndroidUtilities.dp(14));
        inBubble.setBackground(inBg);
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        inLp.gravity = Gravity.LEFT;
        inLp.setMargins(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(40), AndroidUtilities.dp(6));
        card.addView(inBubble, inLp);

        TextView outBubble = new TextView(ctx);
        outBubble.setText(fa ? "پیام من: آره دقیقاً، رنگ حباب‌ها و کنتراست متن عالیه!" : "Outgoing: Totally! Crisp bubbles and contrast.");
        outBubble.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f);
        outBubble.setTextColor(SaragramThemeStudio.isDark(outC) ? Color.WHITE : 0xFF111827);
        outBubble.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8));
        GradientDrawable outBg = new GradientDrawable();
        outBg.setColor(outC);
        outBg.setCornerRadius(AndroidUtilities.dp(14));
        outBubble.setBackground(outBg);
        LinearLayout.LayoutParams outLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        outLp.gravity = Gravity.RIGHT;
        outLp.setMargins(AndroidUtilities.dp(40), AndroidUtilities.dp(4), AndroidUtilities.dp(12), AndroidUtilities.dp(4));
        card.addView(outBubble, outLp);

        LinearLayout wrapper = new LinearLayout(ctx);
        wrapper.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(6));
        wrapper.addView(card, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        wrapper.setContentDescription(fa
                ? ("پیش‌نمایش تم فعال: " + SaragramThemeStudio.getCurrentThemeLabel())
                : ("Active theme preview: " + SaragramThemeStudio.getCurrentThemeLabel()));
        return wrapper;
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id >= ID_PRESET_BASE && item.id < ID_PRESET_BASE + 20) {
            int presetId = item.id - ID_PRESET_BASE;
            SaragramConfig.setChatThemePreset(presetId);
            if (presetId >= SaragramThemeStudio.PRESET_BLUE_BLACK && presetId <= SaragramThemeStudio.PRESET_ROSE_GOLD) {
                SaragramThemeStudio.Palette p = SaragramThemeStudio.getActivePalette();
                if (p != null) {
                    SaragramConfig.setCustomThemeOutBubble(p.outBubble);
                    SaragramConfig.setCustomThemeInBubble(p.inBubble);
                    SaragramConfig.setCustomThemeHeader(p.header);
                    SaragramConfig.setCustomThemeChatBg(p.chatBg);
                }
            }
            SaragramThemeStudio.applyLiveRefresh(getParentActivity());
            SaragramUi.showBulletinSafe(this, R.raw.contact_check, SaragramThemeStudio.getCurrentThemeLabel());
            refresh();
            return;
        }
        switch (item.id) {
            case ID_CUSTOM_OUT:
                showColorPickerDialog(SaragramStrings.isPersian() ? "رنگ حباب پیام من" : "My Message Bubble",
                        SaragramConfig.getCustomThemeOutBubble(), c -> {
                            SaragramConfig.setCustomThemeOutBubble(c);
                            activateCustomAndRefresh();
                        });
                return;
            case ID_CUSTOM_IN:
                showColorPickerDialog(SaragramStrings.isPersian() ? "رنگ حباب پیام طرف مقابل" : "Incoming Bubble",
                        SaragramConfig.getCustomThemeInBubble(), c -> {
                            SaragramConfig.setCustomThemeInBubble(c);
                            activateCustomAndRefresh();
                        });
                return;
            case ID_CUSTOM_HEADER:
                showColorPickerDialog(SaragramStrings.isPersian() ? "رنگ نوار بالا (هدر)" : "Top Header Bar",
                        SaragramConfig.getCustomThemeHeader(), c -> {
                            SaragramConfig.setCustomThemeHeader(c);
                            activateCustomAndRefresh();
                        });
                return;
            case ID_CUSTOM_BG:
                showColorPickerDialog(SaragramStrings.isPersian() ? "رنگ پس‌زمینه چت" : "Chat Background",
                        SaragramConfig.getCustomThemeChatBg(), c -> {
                            SaragramConfig.setCustomThemeChatBg(c);
                            activateCustomAndRefresh();
                        });
                return;
            case ID_RESET_DEFAULT:
                SaragramConfig.setChatThemePreset(SaragramThemeStudio.PRESET_DEFAULT);
                SaragramThemeStudio.applyLiveRefresh(getParentActivity());
                SaragramUi.showBulletinSafe(this, R.raw.contact_check,
                        SaragramStrings.isPersian() ? "تم به حالت پیش‌فرض برگشت." : "Reset to default theme.");
                refresh();
                return;
            default:
                return;
        }
    }

    private void activateCustomAndRefresh() {
        SaragramConfig.setChatThemePreset(SaragramThemeStudio.PRESET_CUSTOM);
        SaragramThemeStudio.applyLiveRefresh(getParentActivity());
        refresh();
    }

    private interface ColorCallback {
        void onPicked(int color);
    }

    private void showColorPickerDialog(String title, int currentColor, ColorCallback cb) {
        if (!SaragramUi.isActivityUsable(getParentActivity())) return;
        boolean fa = SaragramStrings.isPersian();
        CharSequence[] items = new CharSequence[SWATCH_COLORS.length + 1];
        for (int i = 0; i < SWATCH_COLORS.length; i++) {
            String label = fa ? SWATCH_NAMES_FA[i] : SWATCH_NAMES_EN[i];
            items[i] = (SWATCH_COLORS[i] == currentColor ? "✓ " : "") + label + " (" + colorHex(SWATCH_COLORS[i]) + ")";
        }
        items[SWATCH_COLORS.length] = fa ? "ورود کد رنگ دلخواه (#RRGGBB)..." : "Enter custom hex color (#RRGGBB)...";

        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(title);
        b.setItems(items, (d, which) -> {
            if (which == SWATCH_COLORS.length) {
                showHexInputDialog(title, currentColor, cb);
            } else if (which >= 0 && which < SWATCH_COLORS.length) {
                cb.onPicked(SWATCH_COLORS[which]);
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(getParentActivity(), this, b);
    }

    private void showHexInputDialog(String title, int currentColor, ColorCallback cb) {
        if (!SaragramUi.isActivityUsable(getParentActivity())) return;
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = new LinearLayout(getParentActivity());
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));
        EditText input = SaragramUi.addLabeledInput(box, getParentActivity(),
                fa ? "کد رنگ هگز (مثال #8F1D3E):" : "Hex color code (e.g. #8F1D3E):",
                "#1D63ED", InputType.TYPE_CLASS_TEXT, false);
        input.setText(colorHex(currentColor));

        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(title);
        b.setView(box);
        b.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            String raw = input.getText() != null ? input.getText().toString().trim() : "";
            if (!raw.startsWith("#")) raw = "#" + raw;
            try {
                int parsed = Color.parseColor(raw);
                cb.onPicked(parsed | 0xFF000000);
            } catch (Throwable ignore) {
                SaragramUi.showErrorBulletinSafe(this, fa ? "کد رنگ معتبر نیست (مثال: #8F1D3E)." : "Invalid hex color (e.g. #8F1D3E).");
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(getParentActivity(), this, b);
    }

    private static String colorHex(int color) {
        return String.format("#%06X", (color & 0xFFFFFF));
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
