package org.telegram.saragram;

import android.content.Context;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/**
 * Category 7: Pro Tools & Productivity Hub (Encode/Decode Studio, Bookmarks, Quick Notes,
 * Reminders, Scheduled Calls, Local GIFs, Unread Digest/Keywords, Free STT, Event Sounds,
 * Inline Converter, Admin Toolkit, and One-Tap Setting Profiles).
 */
public class SaragramToolsSettingsActivity extends UniversalFragment {

    private static final int ID_CODEC_STUDIO = 1;
    private static final int ID_BOOKMARKS = 2;
    private static final int ID_QUICK_NOTES = 3;
    private static final int ID_REMINDERS = 4;
    private static final int ID_SCHEDULED_CALLS = 5;
    private static final int ID_LOCAL_GIFS = 6;
    private static final int ID_UNREAD_DIGEST = 61;
    private static final int ID_SETTING_PROFILES = 7;
    private static final int ID_HIGHLIGHT_KEYWORDS = 8;
    private static final int ID_FREE_STT = 9;
    private static final int ID_INLINE_CONVERTER = 10;
    private static final int ID_EVENT_SOUNDS = 11;
    private static final int ID_GOOGLE_TRANSLATE = 12;
    private static final int ID_DIRECT_PHONE_CHAT = 13;
    private static final int ID_QR_GENERATOR = 14;
    private static final int ID_ENTITY_EXTRACTOR = 15;
    private static final int ID_INLINE_CALC = 16;
    private static final int ID_V21_FINANCIAL_HELPER = 618;
    private static final int ID_V21_STORAGE_ANALYZER = 642;
    private static final int ID_V21_STORAGE_ANALYZER_NOW = 6421;
    private static final int ID_V21_SOCIAL_DOWNLOADER = 653;
    private static final int ID_V21_SOCIAL_DOWNLOADER_OPEN = 6531;
    private static final int ID_V211_WATERMARK = 845;
    private static final int ID_V211_DEL_ACC_CLEANER = 846;
    private static final int ID_V211_UNIFIED_INBOX = 847;
    private static final int ID_V211_JALALI_POMODORO = 851;
    private static final int ID_V211_QR_STUDIO = 852;
    private static final int ID_V211_EXPORT_CSV = 853;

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
        return SaragramStrings.get("cat_tools");
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(SaragramStrings.get("cat_tools")));
        items.add(UItem.asButton(ID_CODEC_STUDIO, SaragramStrings.get("codec_title")));
        items.add(UItem.asButton(ID_UNREAD_DIGEST, SaragramStrings.get("v2_unread_digest")));
        items.add(UItem.asButton(ID_SETTING_PROFILES, SaragramStrings.get("v2_setting_profiles")));
        items.add(UItem.asButton(ID_BOOKMARKS, SaragramStrings.get("bookmarks_title")));
        items.add(UItem.asButton(ID_QUICK_NOTES, SaragramStrings.get("quick_notes_title")));
        items.add(UItem.asButton(ID_REMINDERS, SaragramStrings.get("reminders_title")));
        items.add(UItem.asButton(ID_SCHEDULED_CALLS, SaragramStrings.get("call_schedule_manager_title")));

        items.add(UItem.asHeader(SaragramStrings.get("sec_categories")));
        items.add(UItem.asButton(ID_HIGHLIGHT_KEYWORDS, SaragramStrings.get("highlight_keywords_title"),
                SaragramConfig.getHighlightKeywords().isEmpty() ? SaragramStrings.get("proxy_custom_source_unset") : "✓"));
        items.add(UItem.asCheck(ID_FREE_STT, SaragramStrings.get("v2_free_stt")).setChecked(SaragramConfig.isFreeSttEnabled()));
        items.add(UItem.asCheck(ID_INLINE_CONVERTER, SaragramStrings.get("v2_inline_converter")).setChecked(SaragramConfig.isInlineConverterEnabled()));
        items.add(UItem.asCheck(ID_INLINE_CALC, SaragramStrings.get("enable_inline_calc")).setChecked(SaragramConfig.isEnableInlineCalculator()));
        items.add(UItem.asCheck(ID_EVENT_SOUNDS, SaragramStrings.get("v2_event_sounds")).setChecked(SaragramConfig.isCustomEventSoundsEnabled()));
        items.add(UItem.asCheck(ID_GOOGLE_TRANSLATE, SaragramStrings.get("show_google_translate")).setChecked(SaragramConfig.isShowGoogleTranslate()));
        items.add(UItem.asCheck(ID_DIRECT_PHONE_CHAT, SaragramStrings.get("show_direct_phone_chat")).setChecked(SaragramConfig.isShowDirectChatByPhone()));
        items.add(UItem.asCheck(ID_QR_GENERATOR, SaragramStrings.get("show_qr_generator")).setChecked(SaragramConfig.isShowQrGenerator()));
        items.add(UItem.asCheck(ID_ENTITY_EXTRACTOR, SaragramStrings.get("entity_extractor")).setChecked(SaragramConfig.isEntityExtractorEnabled()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_v21_pro")));
        items.add(UItem.asCheck(ID_V21_FINANCIAL_HELPER, SaragramStrings.get("v21_financial_helper"))
                .setChecked(SaragramConfig.isPersianFinancialHelperEnabled()));
        items.add(UItem.asCheck(ID_V21_STORAGE_ANALYZER, SaragramStrings.get("v21_storage_analyzer"))
                .setChecked(SaragramConfig.isStorageAnalyzerEnabled()));
        items.add(UItem.asButton(ID_V21_STORAGE_ANALYZER_NOW, SaragramStrings.get("v21_storage_analyzer_now")));
        items.add(UItem.asCheck(ID_V21_SOCIAL_DOWNLOADER, SaragramStrings.get("v21_social_downloader"))
                .setChecked(SaragramConfig.isSocialDownloaderEnabled()));
        if (SaragramConfig.isSocialDownloaderEnabled()) {
            items.add(UItem.asButton(ID_V21_SOCIAL_DOWNLOADER_OPEN, SaragramStrings.get("v21_social_downloader_open")));
        }

        items.add(UItem.asHeader(SaragramStrings.get("sec_v211_ultra")));
        items.add(UItem.asButton(ID_V211_WATERMARK, SaragramStrings.get("v211_watermark"),
                SaragramConfig.isPhotoWatermarkEnabled() ? SaragramConfig.getPhotoWatermarkText() : SaragramStrings.get("proxy_mode_off")));
        items.add(UItem.asButton(ID_V211_DEL_ACC_CLEANER, SaragramStrings.get("v211_del_acc_cleaner")));
        items.add(UItem.asButton(ID_V211_UNIFIED_INBOX, SaragramStrings.get("v211_unified_inbox")));
        items.add(UItem.asButton(ID_V211_JALALI_POMODORO, SaragramStrings.get("v211_jalali_pomodoro")));
        items.add(UItem.asButton(ID_V211_QR_STUDIO, SaragramStrings.get("v211_qr_studio")));
        items.add(UItem.asButton(ID_V211_EXPORT_CSV, SaragramStrings.get("v211_export_csv")));
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_CODEC_STUDIO: presentFragment(new SaragramCodecActivity()); return;
            case ID_UNREAD_DIGEST: presentFragment(new SaragramUnreadDigestActivity()); return;
            case ID_BOOKMARKS: presentFragment(new SaragramBookmarksActivity()); return;
            case ID_QUICK_NOTES: presentFragment(new SaragramQuickNotesActivity()); return;
            case ID_REMINDERS: presentFragment(new SaragramRemindersActivity()); return;
            case ID_SCHEDULED_CALLS: presentFragment(new SaragramScheduledCallsActivity()); return;
            case ID_LOCAL_GIFS: presentFragment(new SaragramLocalGifsActivity()); return;
            case ID_SETTING_PROFILES: showSettingProfilesDialog(); return;
            case ID_HIGHLIGHT_KEYWORDS: showKeywordsDialog(); return;
            case ID_FREE_STT: SaragramConfig.setFreeSttEnabled(!SaragramConfig.isFreeSttEnabled()); refresh(); return;
            case ID_INLINE_CONVERTER: SaragramConfig.setInlineConverterEnabled(!SaragramConfig.isInlineConverterEnabled()); refresh(); return;
            case ID_INLINE_CALC: SaragramConfig.setEnableInlineCalculator(!SaragramConfig.isEnableInlineCalculator()); refresh(); return;
            case ID_EVENT_SOUNDS: SaragramConfig.setCustomEventSoundsEnabled(!SaragramConfig.isCustomEventSoundsEnabled()); refresh(); return;
            case ID_GOOGLE_TRANSLATE: SaragramConfig.setShowGoogleTranslate(!SaragramConfig.isShowGoogleTranslate()); refresh(); return;
            case ID_DIRECT_PHONE_CHAT: SaragramConfig.setShowDirectChatByPhone(!SaragramConfig.isShowDirectChatByPhone()); refresh(); return;
            case ID_QR_GENERATOR: SaragramConfig.setShowQrGenerator(!SaragramConfig.isShowQrGenerator()); refresh(); return;
            case ID_ENTITY_EXTRACTOR: SaragramConfig.setEntityExtractorEnabled(!SaragramConfig.isEntityExtractorEnabled()); refresh(); return;
            case ID_V21_FINANCIAL_HELPER: SaragramConfig.setPersianFinancialHelperEnabled(!SaragramConfig.isPersianFinancialHelperEnabled()); refresh(); return;
            case ID_V21_STORAGE_ANALYZER: SaragramConfig.setStorageAnalyzerEnabled(!SaragramConfig.isStorageAnalyzerEnabled()); refresh(); return;
            case ID_V21_STORAGE_ANALYZER_NOW: SaragramNetworkProTools.showStorageAnalyzerDialog(getParentActivity(), this); return;
            case ID_V21_SOCIAL_DOWNLOADER: SaragramConfig.setSocialDownloaderEnabled(!SaragramConfig.isSocialDownloaderEnabled()); refresh(); return;
            case ID_V21_SOCIAL_DOWNLOADER_OPEN: SaragramSocialDownloader.showDownloaderDialog(getParentActivity(), this, currentAccount, 0L, ""); return;
            case ID_V211_WATERMARK: SaragramPowerUltraTools.showWatermarkConfigDialog(getParentActivity(), this::refresh); return;
            case ID_V211_DEL_ACC_CLEANER: SaragramPowerUltraTools.showDeletedAccountsCleanerDialog(getParentActivity(), currentAccount); return;
            case ID_V211_UNIFIED_INBOX: SaragramPowerUltraTools.showUnifiedInboxDialog(this); return;
            case ID_V211_JALALI_POMODORO: SaragramPowerUltraTools.showJalaliEventsAndPomodoroDialog(getParentActivity()); return;
            case ID_V211_QR_STUDIO: SaragramPowerUltraTools.showQrStudioDialog(getParentActivity(), this, currentAccount); return;
            case ID_V211_EXPORT_CSV: SaragramPowerUltraTools.showExportDataDialog(getParentActivity(), currentAccount); return;
            default: return;
        }
    }

    private void showKeywordsDialog() {
        if (!SaragramUi.isActivityUsable(getParentActivity())) return;
        LinearLayout box = new LinearLayout(getParentActivity());
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));
        EditText input = SaragramUi.addLabeledInput(
                box, getParentActivity(),
                SaragramStrings.isPersian() ? "کلمات کلیدی (با ویرگول جدا کنید):" : "Keywords (comma separated):",
                SaragramStrings.isPersian() ? "مثال: فوری، جلسه، محمد" : "e.g. urgent, meeting, payment",
                android.text.InputType.TYPE_CLASS_TEXT,
                false
        );
        input.setText(SaragramConfig.getHighlightKeywords());
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("highlight_keywords_title"));
        b.setView(box);
        b.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            SaragramConfig.setHighlightKeywords(input.getText() != null ? input.getText().toString().trim() : "");
            refresh();
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(getParentActivity(), this, b);
    }

    private void showSettingProfilesDialog() {
        if (getParentActivity() == null) return;
        CharSequence[] profiles = {
                "حالت مطالعه و شب (AMOLED + فونت بزرگ + بی‌صدا)",
                "حالت حداکثر حریم خصوصی (روح + آنتی‌دیلیت + قفل اسکرین‌شات + بدون پیش‌نویس)",
                "حالت کم‌مصرف باتری و اینترنت (بدون انیمیشن/بلور/دانلود خودکار)",
                "حالت دسترس‌پذیری ویژه صفحه‌خوان (یک‌سوایپی + آرای نظرسنجی + خلاصه‌ساز لینک)",
                "بازگردانی حالت عادی"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("v2_setting_profiles"));
        b.setItems(profiles, (d, which) -> {
            switch (which) {
                case 0:
                    SaragramConfig.setAmoledPitchBlack(true);
                    SaragramConfig.setScheduledDndEnabled(true);
                    SaragramConfig.setPersianLineSpacingDp(3);
                    break;
                case 1:
                    SaragramConfig.setGhostDontRead(true);
                    SaragramConfig.setGhostDontType(true);
                    SaragramConfig.setAntiDeleteEnabled(true);
                    SaragramConfig.setScreenSecurityEnabled(true);
                    SaragramConfig.setDisableCloudDrafts(true);
                    break;
                case 2:
                    SaragramConfig.setDisableHeavyBlur(true);
                    SaragramConfig.setDisableStickerEmojiAutoplay(true);
                    SaragramConfig.setDisableVideoGifAutoplay(true);
                    break;
                case 3:
                    SaragramConfig.setSingleSwipeLongMessages(true);
                    SaragramConfig.setPollVoteReaderEnabled(true);
                    SaragramConfig.setA11ySummarizeLinksHashtags(true);
                    SaragramConfig.setA11yVoiceRecorderCues(true);
                    SaragramConfig.setA11yFocusStableMode(true);
                    break;
                case 4:
                    SaragramConfig.setAmoledPitchBlack(false);
                    SaragramConfig.setGhostDontRead(false);
                    SaragramConfig.setGhostDontType(false);
                    SaragramConfig.setScreenSecurityEnabled(false);
                    SaragramConfig.setDisableHeavyBlur(false);
                    break;
            }
            SaragramUi.showBulletinSafe(this, R.raw.contact_check, SaragramStrings.get("save"));
            refresh();
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        showDialog(b.create());
    }
}
