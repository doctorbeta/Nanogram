package org.telegram.saragram;

import android.content.Context;
import android.view.View;

import org.telegram.messenger.NotificationCenter;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/**
 * Category 3: Blind & Screen-Reader Accessibility Settings (TalkBack / Jieshuo / Commentary).
 */
public class SaragramAccessibilitySettingsActivity extends UniversalFragment {

    private static final int ID_SINGLE_SWIPE = 100;
    private static final int ID_POLL_VOTES = 101;
    private static final int ID_READ_ORDER = 102;
    private static final int ID_SUMMARIZE_LINKS = 103;
    private static final int ID_IMAGE_OCR = 104;
    private static final int ID_LIVE_ACTIVITY = 105;
    private static final int ID_VOL_KEYS = 106;
    private static final int ID_RICH_CONTEXT = 107;
    private static final int ID_VOICE_CUES = 108;
    private static final int ID_SILENCE_VOICE = 109;
    private static final int ID_VOICE_QUICK_MENU = 110;
    private static final int ID_CONFIRM_CHAT_SEND = 111;
    private static final int ID_VOICE_SEARCH = 112;
    private static final int ID_FOCUS_STABLE = 113;
    private static final int ID_QUICK_STATUS_BTN = 114;
    private static final int ID_FULL_DIALOG_PREVIEW = 116;
    private static final int ID_QUICK_GUIDE = 115;

    private static final int ID_FIX_WRONG_TODAY = 1;
    private static final int ID_QUICK_MSG_ACTIONS = 2;
    private static final int ID_ANNOUNCE_PINNED = 3;
    private static final int ID_ANNOUNCE_PLAYBACK = 4;
    private static final int ID_HIDE_READ_STATUS = 5;
    private static final int ID_HIDE_VIEWS = 6;
    private static final int ID_HIDE_REACTIONS = 7;
    private static final int ID_COMPACT_CHAT_LIST = 8;
    private static final int ID_HIDE_CHAT_APPEARANCE = 9;
    private static final int ID_EXACT_COUNTS = 10;
    private static final int ID_SHOW_PROGRESS_PERCENT = 11;
    private static final int ID_TALKBACK_NOISE_CLEANER = 12;
    private static final int ID_AUTO_READ_INCOMING = 13;
    private static final int ID_SMART_CHAT_STATUS = 14;

    private static final int ID_V21_CLEAN_MIC_GUARD = 621;
    private static final int ID_V21_UNREAD_CATCHUP = 622;
    private static final int ID_V21_CONCISE_MEDIA_META = 623;
    private static final int ID_V21_QUICK_ELEMENT_JUMP = 624;
    private static final int ID_V21_PERSIAN_DICTATION = 625;
    private static final int ID_V21_BOT_KBD_A11Y = 626;
    private static final int ID_V21_PER_CHAT_TTS = 627;
    private static final int ID_V21_TRANSFER_ANNOUNCER = 628;
    private static final int ID_V21_SMART_HAPTICS = 629;
    private static final int ID_V21_CLEAN_SR_CHAT = 630;

    private static final int ID_V211_HIDE_CHAT_TYPE_PREFIX = 811;
    private static final int ID_V211_SWIPE_LINK_NODES = 812;
    private static final int ID_V211_CONN_STATE = 813;
    private static final int ID_V211_PITCH_BEEP = 814;
    private static final int ID_V211_AUTO_READ_QUEUE = 815;
    private static final int ID_V211_CHAT_VOICE_SEARCH = 816;
    private static final int ID_V211_PEER_STATUS = 817;
    private static final int ID_V211_FA_REACTIONS = 818;
    private static final int ID_V211_NAV_HAPTICS = 819;
    private static final int ID_V211_QUICK_JUMP = 820;
    private static final int ID_V211_STICKER_DESC = 821;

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
        return SaragramStrings.get("cat_accessibility");
    }

    private String getReadOrderLabel() {
        return SaragramA11yUltraTools.getReadOrderLabel(SaragramConfig.getA11yReadOrder());
    }

    private String getVolKeysLabel() {
        int m = SaragramConfig.getA11yVolumeKeyMode();
        if (m == 1) return SaragramStrings.get("a11y_vol_msgs");
        if (m == 2) return SaragramStrings.get("a11y_vol_voice");
        return SaragramStrings.get("a11y_vol_off");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(SaragramStrings.get("cat_accessibility")));
        items.add(UItem.asButton(ID_QUICK_GUIDE, SaragramStrings.get("a11y_quick_guide")));
        items.add(UItem.asCheck(ID_SINGLE_SWIPE, SaragramStrings.get("a11y_single_swipe"))
                .setChecked(SaragramConfig.isSingleSwipeLongMessages()));
        items.add(UItem.asCheck(ID_POLL_VOTES, SaragramStrings.get("a11y_poll_votes"))
                .setChecked(SaragramConfig.isPollVoteReaderEnabled()));
        items.add(UItem.asButton(ID_READ_ORDER, SaragramStrings.get("a11y_read_order"), getReadOrderLabel()));
        items.add(UItem.asCheck(ID_SUMMARIZE_LINKS, SaragramStrings.get("a11y_summarize_links"))
                .setChecked(SaragramConfig.isA11ySummarizeLinksHashtags()));
        items.add(UItem.asCheck(ID_IMAGE_OCR, SaragramStrings.get("a11y_image_ocr"))
                .setChecked(SaragramConfig.isA11yImageOcrEnabled()));
        items.add(UItem.asCheck(ID_LIVE_ACTIVITY, SaragramStrings.get("a11y_live_activity"))
                .setChecked(SaragramConfig.isA11yLiveActivityAnnounce()));
        items.add(UItem.asButton(ID_VOL_KEYS, SaragramStrings.get("a11y_vol_keys"), getVolKeysLabel()));
        items.add(UItem.asCheck(ID_RICH_CONTEXT, SaragramStrings.get("a11y_rich_context"))
                .setChecked(SaragramConfig.isA11yRichContextSummary()));
        items.add(UItem.asCheck(ID_VOICE_CUES, SaragramStrings.get("a11y_voice_cues"))
                .setChecked(SaragramConfig.isA11yVoiceRecorderCues()));
        items.add(UItem.asCheck(ID_SILENCE_VOICE, SaragramStrings.get("a11y_silence_voice"))
                .setChecked(SaragramConfig.isA11ySilenceOnVoice()));
        items.add(UItem.asCheck(ID_VOICE_QUICK_MENU, SaragramStrings.get("a11y_voice_quick_menu"))
                .setChecked(SaragramConfig.isA11yVoiceQuickMenu()));
        items.add(UItem.asCheck(ID_CONFIRM_CHAT_SEND, SaragramStrings.get("a11y_confirm_chat_send"))
                .setChecked(SaragramConfig.isA11yConfirmChatBeforeSend()));
        items.add(UItem.asCheck(ID_VOICE_SEARCH, SaragramStrings.get("a11y_voice_search"))
                .setChecked(SaragramConfig.isA11yVoiceSearchShortcut()));
        items.add(UItem.asCheck(ID_FOCUS_STABLE, SaragramStrings.get("a11y_focus_stable"))
                .setChecked(SaragramConfig.isA11yFocusStableMode()));
        items.add(UItem.asCheck(ID_QUICK_STATUS_BTN, SaragramStrings.get("a11y_quick_status_btn"))
                .setChecked(SaragramConfig.isA11yQuickStatusButton()));
        items.add(UItem.asCheck(ID_FULL_DIALOG_PREVIEW, SaragramStrings.get("a11y_full_dialog_preview"))
                .setChecked(SaragramConfig.isA11yFullDialogPreviewEnabled()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_accessibility")));
        items.add(UItem.asCheck(ID_FIX_WRONG_TODAY, SaragramStrings.get("fix_wrong_today"))
                .setChecked(SaragramConfig.isFixWrongTodayEnabled()));
        items.add(UItem.asCheck(ID_QUICK_MSG_ACTIONS, SaragramStrings.get("quick_msg_actions"))
                .setChecked(SaragramConfig.isQuickMessageActionsEnabled()));
        items.add(UItem.asCheck(ID_ANNOUNCE_PINNED, SaragramStrings.get("announce_pinned"))
                .setChecked(SaragramConfig.isAnnouncePinnedChatsEnabled()));
        items.add(UItem.asCheck(ID_ANNOUNCE_PLAYBACK, SaragramStrings.get("announce_playback"))
                .setChecked(SaragramConfig.isAnnouncePlaybackChangesEnabled()));
        items.add(UItem.asCheck(ID_HIDE_READ_STATUS, SaragramStrings.get("hide_read_status"))
                .setChecked(SaragramConfig.isHideReadStatusInMessages()));
        items.add(UItem.asCheck(ID_HIDE_VIEWS, SaragramStrings.get("hide_views"))
                .setChecked(SaragramConfig.isHideViewsInMessages()));
        items.add(UItem.asCheck(ID_HIDE_REACTIONS, SaragramStrings.get("hide_reactions"))
                .setChecked(SaragramConfig.isHideReactionsInMessages()));
        items.add(UItem.asCheck(ID_COMPACT_CHAT_LIST, SaragramStrings.get("compact_chat_list"))
                .setChecked(SaragramConfig.isCompactChatListReading()));
        items.add(UItem.asCheck(ID_EXACT_COUNTS, SaragramStrings.get("exact_counts"))
                .setChecked(SaragramConfig.isExactCounts()));
        items.add(UItem.asCheck(ID_TALKBACK_NOISE_CLEANER, SaragramStrings.get("talkback_noise_cleaner"))
                .setChecked(SaragramConfig.isTalkBackNoiseCleaner()));
        items.add(UItem.asCheck(ID_AUTO_READ_INCOMING, SaragramStrings.get("auto_read_incoming"))
                .setChecked(SaragramConfig.isAutoReadIncoming()));
        items.add(UItem.asCheck(ID_SMART_CHAT_STATUS, SaragramStrings.get("smart_chat_status"))
                .setChecked(SaragramConfig.isSmartChatStatusAnnouncer()));
        items.add(UItem.asCheck(ID_HIDE_CHAT_APPEARANCE, SaragramStrings.get("hide_chat_appearance"))
                .setChecked(SaragramConfig.isHideChatAppearance()));
        items.add(UItem.asShadow(SaragramStrings.get("hide_chat_appearance_info")));

        items.add(UItem.asHeader(SaragramStrings.get("sec_v21_pro")));
        items.add(UItem.asCheck(ID_V21_CLEAN_MIC_GUARD, SaragramStrings.get("v21_clean_mic_guard"))
                .setChecked(SaragramConfig.isCleanMicRecordingGuard()));
        items.add(UItem.asCheck(ID_V21_UNREAD_CATCHUP, SaragramStrings.get("v21_unread_catchup"))
                .setChecked(SaragramConfig.isUnreadAudioCatchUpEnabled()));
        items.add(UItem.asCheck(ID_V21_CONCISE_MEDIA_META, SaragramStrings.get("v21_concise_media_meta"))
                .setChecked(SaragramConfig.isConciseMediaMetaEnabled()));
        items.add(UItem.asCheck(ID_V21_QUICK_ELEMENT_JUMP, SaragramStrings.get("v21_quick_element_jump"))
                .setChecked(SaragramConfig.isQuickElementJumpEnabled()));
        items.add(UItem.asCheck(ID_V21_PERSIAN_DICTATION, SaragramStrings.get("v21_persian_dictation"))
                .setChecked(SaragramConfig.isPersianDictationCommandsEnabled()));
        items.add(UItem.asCheck(ID_V21_BOT_KBD_A11Y, SaragramStrings.get("v21_bot_kbd_a11y"))
                .setChecked(SaragramConfig.isBotKeyboardA11yEnabled()));
        items.add(UItem.asCheck(ID_V21_PER_CHAT_TTS, SaragramStrings.get("v21_per_chat_tts"))
                .setChecked(SaragramConfig.isPerChatTtsProfileEnabled()));
        items.add(UItem.asCheck(ID_V21_TRANSFER_ANNOUNCER, SaragramStrings.get("v21_transfer_announcer"))
                .setChecked(SaragramConfig.isAccessibleTransferAnnouncerEnabled()));
        items.add(UItem.asCheck(ID_V21_SMART_HAPTICS, SaragramStrings.get("v21_smart_haptics"))
                .setChecked(SaragramConfig.isSmartHapticPatternsEnabled()));
        items.add(UItem.asCheck(ID_V21_CLEAN_SR_CHAT, SaragramStrings.get("v21_clean_sr_chat"))
                .setChecked(SaragramConfig.isCleanScreenReaderChatEnabled()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_v211_ultra")));
        items.add(UItem.asCheck(ID_V211_HIDE_CHAT_TYPE_PREFIX, SaragramStrings.get("v211_hide_chat_type_prefix"))
                .setChecked(SaragramConfig.isHideChatTypePrefixEnabled()));
        items.add(UItem.asCheck(ID_V211_SWIPE_LINK_NODES, SaragramStrings.get("v211_swipe_link_nodes"))
                .setChecked(SaragramConfig.isSwipeLinkNodesEnabled()));
        items.add(UItem.asCheck(ID_V211_CONN_STATE, SaragramStrings.get("v211_conn_state"))
                .setChecked(SaragramConfig.isAnnounceConnStateEnabled()));
        items.add(UItem.asCheck(ID_V211_PITCH_BEEP, SaragramStrings.get("v211_pitch_beep"))
                .setChecked(SaragramConfig.isProgressPitchBeepEnabled()));
        items.add(UItem.asCheck(ID_V211_AUTO_READ_QUEUE, SaragramStrings.get("v211_auto_read_queue"))
                .setChecked(SaragramConfig.isAutoReadIncomingQueueEnabled()));
        items.add(UItem.asCheck(ID_V211_CHAT_VOICE_SEARCH, SaragramStrings.get("v211_chat_voice_search"))
                .setChecked(SaragramConfig.isInChatVoiceSearchEnabled()));
        items.add(UItem.asCheck(ID_V211_PEER_STATUS, SaragramStrings.get("v211_peer_status"))
                .setChecked(SaragramConfig.isAnnouncePeerLiveStatusEnabled()));
        items.add(UItem.asCheck(ID_V211_FA_REACTIONS, SaragramStrings.get("v211_fa_reactions"))
                .setChecked(SaragramConfig.isPersianReactionReadoutEnabled()));
        items.add(UItem.asCheck(ID_V211_NAV_HAPTICS, SaragramStrings.get("v211_nav_haptics"))
                .setChecked(SaragramConfig.isSmartNavHapticsEnabled()));
        items.add(UItem.asCheck(ID_V211_QUICK_JUMP, SaragramStrings.get("v211_quick_jump"))
                .setChecked(SaragramConfig.isQuickJumpUnreadPinEnabled()));
        items.add(UItem.asCheck(ID_V211_STICKER_DESC, SaragramStrings.get("v211_sticker_desc"))
                .setChecked(SaragramConfig.isStickerPackDescribeEnabled()));
        items.add(UItem.asShadow(SaragramStrings.get("sec_accessibility_info")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_QUICK_GUIDE:
                showAccessibleGuideDialog();
                return;
            case ID_SINGLE_SWIPE:
                SaragramConfig.setSingleSwipeLongMessages(!SaragramConfig.isSingleSwipeLongMessages());
                SaragramConfig.bumpAccessibilityVersion();
                break;
            case ID_POLL_VOTES:
                SaragramConfig.setPollVoteReaderEnabled(!SaragramConfig.isPollVoteReaderEnabled());
                SaragramConfig.bumpAccessibilityVersion();
                break;
            case ID_READ_ORDER:
                if (getParentActivity() != null) {
                    CharSequence[] opts = {
                            SaragramA11yUltraTools.getReadOrderLabel(0),
                            SaragramA11yUltraTools.getReadOrderLabel(1),
                            SaragramA11yUltraTools.getReadOrderLabel(2),
                            SaragramA11yUltraTools.getReadOrderLabel(3),
                            SaragramA11yUltraTools.getReadOrderLabel(4),
                            SaragramA11yUltraTools.getReadOrderLabel(5)
                    };
                    new AlertDialog.Builder(getParentActivity()).setTitle(SaragramStrings.get("a11y_read_order"))
                            .setItems(opts, (d, w) -> {
                                SaragramConfig.setA11yReadOrder(w);
                                listView.adapter.update(true);
                            }).show();
                }
                return;
            case ID_SUMMARIZE_LINKS:
                SaragramConfig.setA11ySummarizeLinksHashtags(!SaragramConfig.isA11ySummarizeLinksHashtags());
                SaragramConfig.bumpAccessibilityVersion();
                break;
            case ID_IMAGE_OCR:
                SaragramConfig.setA11yImageOcrEnabled(!SaragramConfig.isA11yImageOcrEnabled());
                break;
            case ID_LIVE_ACTIVITY:
                SaragramConfig.setA11yLiveActivityAnnounce(!SaragramConfig.isA11yLiveActivityAnnounce());
                break;
            case ID_VOL_KEYS:
                if (getParentActivity() != null) {
                    CharSequence[] opts = {
                            SaragramStrings.get("a11y_vol_off"),
                            SaragramStrings.get("a11y_vol_msgs"),
                            SaragramStrings.get("a11y_vol_voice")
                    };
                    new AlertDialog.Builder(getParentActivity()).setTitle(SaragramStrings.get("a11y_vol_keys"))
                            .setItems(opts, (d, w) -> {
                                SaragramConfig.setA11yVolumeKeyMode(w);
                                listView.adapter.update(true);
                            }).show();
                }
                return;
            case ID_RICH_CONTEXT:
                SaragramConfig.setA11yRichContextSummary(!SaragramConfig.isA11yRichContextSummary());
                SaragramConfig.bumpAccessibilityVersion();
                break;
            case ID_VOICE_CUES:
                SaragramConfig.setA11yVoiceRecorderCues(!SaragramConfig.isA11yVoiceRecorderCues());
                break;
            case ID_SILENCE_VOICE:
                SaragramConfig.setA11ySilenceOnVoice(!SaragramConfig.isA11ySilenceOnVoice());
                break;
            case ID_VOICE_QUICK_MENU:
                SaragramConfig.setA11yVoiceQuickMenu(!SaragramConfig.isA11yVoiceQuickMenu());
                break;
            case ID_CONFIRM_CHAT_SEND:
                SaragramConfig.setA11yConfirmChatBeforeSend(!SaragramConfig.isA11yConfirmChatBeforeSend());
                break;
            case ID_VOICE_SEARCH:
                SaragramConfig.setA11yVoiceSearchShortcut(!SaragramConfig.isA11yVoiceSearchShortcut());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_FOCUS_STABLE:
                SaragramConfig.setA11yFocusStableMode(!SaragramConfig.isA11yFocusStableMode());
                break;
            case ID_QUICK_STATUS_BTN:
                SaragramConfig.setA11yQuickStatusButton(!SaragramConfig.isA11yQuickStatusButton());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_FULL_DIALOG_PREVIEW:
                SaragramConfig.setA11yFullDialogPreviewEnabled(!SaragramConfig.isA11yFullDialogPreviewEnabled());
                SaragramConfig.bumpAccessibilityVersion();
                getNotificationCenter().postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ID_FIX_WRONG_TODAY:
                SaragramConfig.setFixWrongTodayEnabled(!SaragramConfig.isFixWrongTodayEnabled());
                break;
            case ID_QUICK_MSG_ACTIONS:
                SaragramConfig.setQuickMessageActionsEnabled(!SaragramConfig.isQuickMessageActionsEnabled());
                break;
            case ID_ANNOUNCE_PINNED:
                SaragramConfig.setAnnouncePinnedChatsEnabled(!SaragramConfig.isAnnouncePinnedChatsEnabled());
                break;
            case ID_ANNOUNCE_PLAYBACK:
                SaragramConfig.setAnnouncePlaybackChangesEnabled(!SaragramConfig.isAnnouncePlaybackChangesEnabled());
                break;
            case ID_HIDE_READ_STATUS:
                SaragramConfig.setHideReadStatusInMessages(!SaragramConfig.isHideReadStatusInMessages());
                break;
            case ID_HIDE_VIEWS:
                SaragramConfig.setHideViewsInMessages(!SaragramConfig.isHideViewsInMessages());
                break;
            case ID_HIDE_REACTIONS:
                SaragramConfig.setHideReactionsInMessages(!SaragramConfig.isHideReactionsInMessages());
                break;
            case ID_COMPACT_CHAT_LIST:
                SaragramConfig.setCompactChatListReading(!SaragramConfig.isCompactChatListReading());
                break;
            case ID_EXACT_COUNTS:
                SaragramConfig.setExactCounts(!SaragramConfig.isExactCounts());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_SHOW_PROGRESS_PERCENT:
                SaragramConfig.setShowProgressPercent(!SaragramConfig.isShowProgressPercent());
                break;
            case ID_TALKBACK_NOISE_CLEANER:
                SaragramConfig.setTalkBackNoiseCleaner(!SaragramConfig.isTalkBackNoiseCleaner());
                break;
            case ID_AUTO_READ_INCOMING:
                SaragramConfig.setAutoReadIncoming(!SaragramConfig.isAutoReadIncoming());
                break;
            case ID_SMART_CHAT_STATUS:
                SaragramConfig.setSmartChatStatusAnnouncer(!SaragramConfig.isSmartChatStatusAnnouncer());
                break;
            case ID_HIDE_CHAT_APPEARANCE:
                SaragramConfig.setHideChatAppearance(!SaragramConfig.isHideChatAppearance());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                break;
            case ID_V21_CLEAN_MIC_GUARD:
                SaragramConfig.setCleanMicRecordingGuard(!SaragramConfig.isCleanMicRecordingGuard());
                break;
            case ID_V21_UNREAD_CATCHUP:
                SaragramConfig.setUnreadAudioCatchUpEnabled(!SaragramConfig.isUnreadAudioCatchUpEnabled());
                break;
            case ID_V21_CONCISE_MEDIA_META:
                SaragramConfig.setConciseMediaMetaEnabled(!SaragramConfig.isConciseMediaMetaEnabled());
                SaragramConfig.bumpAccessibilityVersion();
                break;
            case ID_V21_QUICK_ELEMENT_JUMP:
                SaragramConfig.setQuickElementJumpEnabled(!SaragramConfig.isQuickElementJumpEnabled());
                break;
            case ID_V21_PERSIAN_DICTATION:
                SaragramConfig.setPersianDictationCommandsEnabled(!SaragramConfig.isPersianDictationCommandsEnabled());
                break;
            case ID_V21_BOT_KBD_A11Y:
                SaragramConfig.setBotKeyboardA11yEnabled(!SaragramConfig.isBotKeyboardA11yEnabled());
                SaragramConfig.bumpAccessibilityVersion();
                break;
            case ID_V21_PER_CHAT_TTS:
                SaragramConfig.setPerChatTtsProfileEnabled(!SaragramConfig.isPerChatTtsProfileEnabled());
                break;
            case ID_V21_TRANSFER_ANNOUNCER:
                SaragramConfig.setAccessibleTransferAnnouncerEnabled(!SaragramConfig.isAccessibleTransferAnnouncerEnabled());
                break;
            case ID_V21_SMART_HAPTICS:
                SaragramConfig.setSmartHapticPatternsEnabled(!SaragramConfig.isSmartHapticPatternsEnabled());
                break;
            case ID_V21_CLEAN_SR_CHAT:
                SaragramConfig.setCleanScreenReaderChatEnabled(!SaragramConfig.isCleanScreenReaderChatEnabled());
                SaragramConfig.bumpAccessibilityVersion();
                break;
            case ID_V211_HIDE_CHAT_TYPE_PREFIX:
                SaragramConfig.setHideChatTypePrefixEnabled(!SaragramConfig.isHideChatTypePrefixEnabled());
                getNotificationCenter().postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ID_V211_SWIPE_LINK_NODES:
                SaragramConfig.setSwipeLinkNodesEnabled(!SaragramConfig.isSwipeLinkNodesEnabled());
                break;
            case ID_V211_CONN_STATE:
                SaragramConfig.setAnnounceConnStateEnabled(!SaragramConfig.isAnnounceConnStateEnabled());
                break;
            case ID_V211_PITCH_BEEP:
                SaragramConfig.setProgressPitchBeepEnabled(!SaragramConfig.isProgressPitchBeepEnabled());
                break;
            case ID_V211_AUTO_READ_QUEUE:
                SaragramConfig.setAutoReadIncomingQueueEnabled(!SaragramConfig.isAutoReadIncomingQueueEnabled());
                break;
            case ID_V211_CHAT_VOICE_SEARCH:
                SaragramConfig.setInChatVoiceSearchEnabled(!SaragramConfig.isInChatVoiceSearchEnabled());
                break;
            case ID_V211_PEER_STATUS:
                SaragramConfig.setAnnouncePeerLiveStatusEnabled(!SaragramConfig.isAnnouncePeerLiveStatusEnabled());
                break;
            case ID_V211_FA_REACTIONS:
                SaragramConfig.setPersianReactionReadoutEnabled(!SaragramConfig.isPersianReactionReadoutEnabled());
                break;
            case ID_V211_NAV_HAPTICS:
                SaragramConfig.setSmartNavHapticsEnabled(!SaragramConfig.isSmartNavHapticsEnabled());
                break;
            case ID_V211_QUICK_JUMP:
                SaragramConfig.setQuickJumpUnreadPinEnabled(!SaragramConfig.isQuickJumpUnreadPinEnabled());
                break;
            case ID_V211_STICKER_DESC:
                SaragramConfig.setStickerPackDescribeEnabled(!SaragramConfig.isStickerPackDescribeEnabled());
                break;
            default:
                return;
        }
        listView.adapter.update(true);
    }

    private void showAccessibleGuideDialog() {
        if (getParentActivity() == null) return;
        String guide = SaragramStrings.isPersian()
                ? "راهنمای سریع دسترس‌پذیری ساراگرام ۲.۰:\n\n"
                + "• پیمایش یک‌سوایپی پیام‌های طولانی: هر پیام (هر چقدر هم طولانی و پر از لینک باشد) با یک سوایپ کامل خوانده می‌شود و سوایپ بعدی مستقیم روی پیام بعدی می‌رود.\n\n"
                + "• خواندن دقیق نظرسنجی‌ها: عنوان نظرسنجی، کل آرا، تعداد رأی و درصد هر گزینه و انتخاب شما را کامل می‌خواند.\n\n"
                + "• کنترل با دکمه‌های ولوم: می‌توانید دکمه‌های کم و زیاد صدا را روی پرش به پیام قبلی/بعدی یا عقب/جلو بردن ویس تنظیم کنید.\n\n"
                + "• بوق و ویبره ضبط ویس: شروع ضبط، قفل ضبط، مکث و ارسال ویس هرکدام صدای کوتاه متمایز دارند.\n\n"
                + "• منوی اکشن سریع (سوایپ بالا/پایین در TalkBack یا Jieshuo): پاسخ، فوروارد بدون نام، کپی، ذخیره در پیام‌های ذخیره‌شده، دیکد/انکد و کنترل سریع ویس بدون باز کردن منوی طولانی.\n\n"
                + "• پرده صفحه اختصاصی نابینایان: با فعال‌کردن «مخفی کردن ظاهر گفتگو»، صفحه چت برای افراد کناری سیاه و خوانش صفحه‌خوان کاملاً فعال می‌ماند."
                : "Saragram 2.0 Screen-Reader Quick Guide:\n\n"
                + "- Single-Swipe Long Messages: Each message reads in one unified node so 1 swipe always moves to the next message.\n\n"
                + "- Exact Poll Vote Reader: Announces question, total votes, exact vote count, percentage, and your selected option.\n\n"
                + "- Volume Keys Control: Map volume up/down to previous/next message or voice seek.\n\n"
                + "- Voice Recording Cues: Distinct short tones & haptics for record start, lock, pause, and send.\n\n"
                + "- TalkBack / Jieshuo Custom Actions: Quick Reply, Forward without Quote, Copy, Decode/Encode, and Voice Controls directly from custom actions.";
        new AlertDialog.Builder(getParentActivity())
                .setTitle(SaragramStrings.get("a11y_quick_guide"))
                .setMessage(guide)
                .setPositiveButton(SaragramStrings.get("ok"), null)
                .show();
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
