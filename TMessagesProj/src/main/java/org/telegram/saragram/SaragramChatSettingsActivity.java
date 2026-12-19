package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.view.View;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

public class SaragramChatSettingsActivity extends UniversalFragment {

    private static final int ID_DOWNLOAD_SPEED_BOOST = 1;
    private static final int ID_UPLOAD_SPEED_BOOST = 2;
    private static final int ID_SEND_HQ_PHOTOS = 3;
    private static final int ID_KEEP_ORIGINAL_FILENAME = 4;
    private static final int ID_SHOW_PROGRESS_PERCENT = 5;
    private static final int ID_SHOW_TRANSFER_SPEED = 6;
    private static final int ID_LOCAL_GIFS_ENABLED = 7;
    private static final int ID_OPEN_LOCAL_GIFS = 8;

    private static final int ID_EXTENDED_SELECTION = 292;
    private static final int ID_SHOW_QUICK_REPLIES = 293;
    private static final int ID_MANAGE_QUICK_REPLIES = 294;
    private static final int ID_AUTO_SIG_MODE = 295;
    private static final int ID_AUTO_SIG_TEXT = 296;
    private static final int ID_SHOW_MULTI_SEND = 297;
    private static final int ID_SHOW_QUICK_FORMAT = 298;
    private static final int ID_SHOW_EDIT_TIME_JUMP = 299;
    private static final int ID_CHAT_QUICK_ACTION = 300;
    private static final int ID_MESSAGE_REMINDER = 303;
    private static final int ID_OPEN_REMINDERS = 304;
    private static final int ID_CALL_SCHEDULER = 309;
    private static final int ID_OPEN_SCHEDULED_CALLS = 310;
    private static final int ID_JALALI_DATE_JUMP = 305;
    private static final int ID_ENTITY_EXTRACTOR = 306;
    private static final int ID_CHAT_ANALYTICS = 307;
    private static final int ID_CHAT_EXPORTER = 308;

    private static final int ID_V2_LOCAL_PIN = 401;
    private static final int ID_V2_JALALI_SCHED = 402;
    private static final int ID_V2_SILENT_SEND = 403;
    private static final int ID_V2_AUTO_REPLY = 404;
    private static final int ID_V2_AUTO_REPLY_TEXT = 405;
    private static final int ID_V2_REPLY_CHAIN = 406;
    private static final int ID_V2_PERSIAN_AUTOFIX = 407;
    private static final int ID_V2_QUICK_JUMP_FAB = 408;

    private static final int ID_EQUALIZER = 374;
    private static final int ID_PRECISION_SPEEDS = 375;
    private static final int ID_HEADSET_AUTO_PAUSE = 376;
    private static final int ID_EXPORT_VOICE_CUSTOM = 377;

    private static final int ID_DOUBLE_TAP_ACTION = 10;
    private static final int ID_SHOW_JUMP_FIRST_MSG = 11;
    private static final int ID_SHOW_JUMP_MSG_ID = 12;
    private static final int ID_SHOW_FWD_NO_QUOTE = 13;
    private static final int ID_MENU_SAVE_CLOUD = 14;
    private static final int ID_MENU_REPEAT_MSG = 15;
    private static final int ID_MENU_MSG_DETAILS = 16;
    private static final int ID_SHOW_GOOGLE_TRANSLATE = 17;
    private static final int ID_SHOW_SAVE_VOICE_DOWNLOADS = 18;
    private static final int ID_SHOW_USER_MSGS_FILTER = 19;
    private static final int ID_SHOW_MENTION_ALL = 20;
    private static final int ID_SHOW_DELETE_MY_MSGS = 21;
    private static final int ID_FWD_NO_QUOTE_DEFAULT = 22;
    private static final int ID_FWD_HIDE_CAPTION_DEFAULT = 23;
    private static final int ID_AUTO_SPLIT_LONG = 24;
    private static final int ID_SHOW_OUTGOING_TRANSLATE = 25;
    private static final int ID_OUTGOING_TRANSLATE_TARGET = 26;
    private static final int ID_ENABLE_INLINE_CALC = 27;
    private static final int ID_SHOW_TEXT_TOOLS = 28;
    private static final int ID_SHOW_BOOKMARKS = 29;
    private static final int ID_READING_POS_MEMORY = 291;

    private static final int ID_VOICE_QUALITY = 30;
    private static final int ID_VOICE_CHANNEL_MODE = 301;
    private static final int ID_VOICE_SAMPLE_RATE = 302;
    private static final int ID_CLEAN_MIC_SOURCE = 31;
    private static final int ID_VOICE_NOISE_SUPPRESSION = 32;
    private static final int ID_USE_LEGACY_VOICE_RECORDER = 33;
    private static final int ID_VOICE_CHANGER = 34;
    private static final int ID_SHOW_VOICE_CHANGER_MENU = 35;
    private static final int ID_VOICE_SKIP_STEP = 36;
    private static final int ID_EXTENDED_VOICE_SPEEDS = 37;
    private static final int ID_VOICE_VOLUME_BOOST = 371;
    private static final int ID_VOICE_OUTPUT_MODE = 372;
    private static final int ID_SLEEP_TIMER = 373;
    private static final int ID_DISABLE_PROXIMITY = 38;
    private static final int ID_DISABLE_NEXT_VOICE_AUTOPLAY = 39;
    private static final int ID_REAR_CAMERA_ROUND_VIDEO = 40;
    private static final int ID_DONT_PAUSE_MUSIC_VIDEO = 41;
    private static final int ID_REMEMBER_VIDEO_SPEED = 42;
    private static final int ID_VIDEO_SWIPE_GESTURES = 43;
    private static final int ID_DISABLE_VIDEO_GIF_AUTOPLAY = 44;

    private static final int ID_HIDE_CHANNEL_BOTTOM_BAR = 50;
    private static final int ID_HIDE_CHANNEL_SHARE_BTN = 51;
    private static final int ID_HIDE_SIMILAR_CHANNELS = 52;
    private static final int ID_HIDE_JOIN_LEAVE_MSGS = 53;
    private static final int ID_HIDE_CHAT_GIFT_BUTTON = 54;
    private static final int ID_HIDE_SEND_AS_BTN = 541;
    private static final int ID_HIDE_AI_EDITOR_BTN = 542;
    private static final int ID_HIDE_RICH_EDITOR_BTN = 543;
    private static final int ID_HIDE_PINNED_MSG = 544;
    private static final int ID_HIDE_VISUAL_REACTIONS = 545;
    private static final int ID_DISABLE_SWIPE_REPLY = 55;
    private static final int ID_HIDE_KEYBOARD_ON_SCROLL = 56;
    private static final int ID_CONFIRM_CALL = 57;
    private static final int ID_CONFIRM_STICKER_GIF = 58;
    private static final int ID_CONFIRM_VOICE_VIDEO_MSG = 59;
    private static final int ID_DISABLE_NEXT_CHANNEL = 60;

    private static final int ID_V21_MEMBER_TRANSFER = 600;
    private static final int ID_V211_ONLINE_WATCH = 801;
    private static final int ID_V211_UNREAD_FILTER = 802;
    private static final int ID_V211_CROSS_GROUP_SEARCH = 803;
    private static final int ID_V211_EDIT_HISTORY = 804;
    private static final int ID_V211_SAVED_TABS = 805;
    private static final int ID_V211_SNIPPETS = 806;
    private static final int ID_V211_SNIPPETS_MANAGE = 8061;
    private static final int ID_V211_AUTO_ARCHIVE = 807;
    private static final int ID_V211_AUTO_ARCHIVE_RUN = 8071;
    private static final int ID_V211_PER_CHAT_CACHE = 808;
    private static final int ID_V211_FINGLISH = 809;
    private static final int ID_V211_POST_SUMMARIZER = 810;
    private static final int ID_V211_CHANNEL_POST_QUEUE = 842;
    private static final int ID_V21_RECURRING_MSG = 601;
    private static final int ID_V21_COMBINED_FILTER = 602;
    private static final int ID_V21_QUICK_REPLY_VARS = 603;
    private static final int ID_V21_UNDO_SEND = 604;
    private static final int ID_V21_UNDO_SEND_DELAY = 6041;
    private static final int ID_V21_SMART_TOKEN_COPY = 605;
    private static final int ID_V21_MERGE_MESSAGES = 606;
    private static final int ID_V21_LOCAL_AUTO_PRUNE = 607;
    private static final int ID_V21_BOOKMARK_TAGS = 608;
    private static final int ID_V21_EDIT_DIFF_VIEW = 609;
    private static final int ID_V21_SCROLLABLE_PEEK = 610;
    private static final int ID_V21_CHANNEL_CLONER = 643;
    private static final int ID_V21_CHANNEL_CLONER_SIG = 6431;
    private static final int ID_V21_CROSS_ACCOUNT_FWD = 644;
    private static final int ID_V21_HASHTAG_INDEX = 647;
    private static final int ID_V21_FANCY_TEXT = 652;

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
        return SaragramStrings.get("cat_chat");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(SaragramStrings.get("cat_chat")));
        items.add(UItem.asCheck(ID_V2_LOCAL_PIN, SaragramStrings.get("v2_local_pin"))
                .setChecked(SaragramConfig.isLocalPinEnabled()));
        items.add(UItem.asCheck(ID_V2_JALALI_SCHED, SaragramStrings.get("v2_jalali_scheduler"))
                .setChecked(SaragramConfig.isJalaliMessageSchedulerEnabled()));
        items.add(UItem.asCheck(ID_V2_SILENT_SEND, SaragramStrings.get("v2_silent_send"))
                .setChecked(SaragramConfig.isDefaultSilentSendEnabled()));
        items.add(UItem.asCheck(ID_V2_AUTO_REPLY, SaragramStrings.get("v2_auto_reply"))
                .setChecked(SaragramConfig.isAutoReplyEnabled()));
        if (SaragramConfig.isAutoReplyEnabled()) {
            String arTxt = SaragramConfig.getAutoReplyText();
            items.add(UItem.asButton(ID_V2_AUTO_REPLY_TEXT, SaragramStrings.get("v2_auto_reply_text"),
                    arTxt.length() > 18 ? arTxt.substring(0, 18) + "…" : arTxt));
        }
        items.add(UItem.asCheck(ID_V2_REPLY_CHAIN, SaragramStrings.get("v2_reply_chain_jump"))
                .setChecked(SaragramConfig.isReplyChainJumpEnabled()));
        items.add(UItem.asCheck(ID_V2_PERSIAN_AUTOFIX, SaragramStrings.get("v2_persian_autofix"))
                .setChecked(SaragramConfig.isPersianAutoFixEnabled()));
        items.add(UItem.asCheck(ID_V2_QUICK_JUMP_FAB, SaragramStrings.get("v2_quick_jump_fab"))
                .setChecked(SaragramConfig.isQuickJumpFabEnabled()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_forward")));
        items.add(UItem.asButton(ID_DOUBLE_TAP_ACTION, SaragramStrings.get("double_tap_action"), getDoubleTapLabel()));
        items.add(UItem.asCheck(ID_SHOW_JUMP_FIRST_MSG, SaragramStrings.get("show_jump_first_msg"))
                .setChecked(SaragramConfig.isShowJumpToFirstMessage()));
        items.add(UItem.asCheck(ID_SHOW_JUMP_MSG_ID, SaragramStrings.get("show_jump_msg_id"))
                .setChecked(SaragramConfig.isShowJumpToMessageId()));
        items.add(UItem.asCheck(ID_SHOW_FWD_NO_QUOTE, SaragramStrings.get("show_fwd_no_quote"))
                .setChecked(SaragramConfig.showForwardNoQuoteInMenu()));
        items.add(UItem.asCheck(ID_MENU_SAVE_CLOUD, SaragramStrings.get("menu_save_cloud"))
                .setChecked(SaragramConfig.isShowMenuSaveCloud()));
        items.add(UItem.asCheck(ID_MENU_REPEAT_MSG, SaragramStrings.get("menu_repeat_msg"))
                .setChecked(SaragramConfig.isShowMenuRepeatMsg()));
        items.add(UItem.asCheck(ID_MENU_MSG_DETAILS, SaragramStrings.get("menu_msg_details"))
                .setChecked(SaragramConfig.isShowMenuMsgDetails()));
        items.add(UItem.asCheck(ID_SHOW_USER_MSGS_FILTER, SaragramStrings.get("show_user_msgs_filter"))
                .setChecked(SaragramConfig.isShowUserMessagesFilter()));
        items.add(UItem.asCheck(ID_SHOW_MENTION_ALL, SaragramStrings.get("show_mention_all"))
                .setChecked(SaragramConfig.isShowMentionAll()));
        items.add(UItem.asCheck(ID_SHOW_DELETE_MY_MSGS, SaragramStrings.get("show_delete_my_msgs"))
                .setChecked(SaragramConfig.isShowDeleteMyMessages()));
        items.add(UItem.asCheck(ID_FWD_NO_QUOTE_DEFAULT, SaragramStrings.get("fwd_no_quote_default"))
                .setChecked(SaragramConfig.isForwardNoQuoteDefault()));
        items.add(UItem.asCheck(ID_FWD_HIDE_CAPTION_DEFAULT, SaragramStrings.get("fwd_hide_caption_default"))
                .setChecked(SaragramConfig.isForwardHideCaptionDefault()));
        items.add(UItem.asCheck(ID_AUTO_SPLIT_LONG, SaragramStrings.get("auto_split_long_msgs"))
                .setChecked(SaragramConfig.isAutoSplitLongMessages()));
        items.add(UItem.asCheck(ID_SHOW_OUTGOING_TRANSLATE, SaragramStrings.get("show_outgoing_translate"))
                .setChecked(SaragramConfig.isShowOutgoingTranslate()));
        items.add(UItem.asButton(ID_OUTGOING_TRANSLATE_TARGET, SaragramStrings.get("outgoing_translate_target"), SaragramConfig.getOutgoingTranslateTarget().toUpperCase()));
        items.add(UItem.asCheck(ID_SHOW_TEXT_TOOLS, SaragramStrings.get("show_text_tools"))
                .setChecked(SaragramConfig.isShowTextTools()));
        items.add(UItem.asCheck(ID_SHOW_BOOKMARKS, SaragramStrings.get("show_bookmarks_feature"))
                .setChecked(SaragramConfig.isShowBookmarksFeature()));
        items.add(UItem.asCheck(ID_READING_POS_MEMORY, SaragramStrings.get("enable_reading_pos_memory"))
                .setChecked(SaragramConfig.isEnableReadingPositionMemory()));
        items.add(UItem.asCheck(ID_EXTENDED_SELECTION, SaragramStrings.get("extended_msg_selection"))
                .setChecked(SaragramConfig.isExtendedMessageSelection()));
        items.add(UItem.asButton(ID_CHAT_QUICK_ACTION, SaragramStrings.get("chat_quick_action_title"), getQuickActionLabel()));
        items.add(UItem.asCheck(ID_SHOW_QUICK_REPLIES, SaragramStrings.get("show_quick_replies"))
                .setChecked(SaragramConfig.isShowQuickReplies()));
        items.add(UItem.asButton(ID_MANAGE_QUICK_REPLIES, SaragramStrings.get("quick_replies_manage")));
        items.add(UItem.asButton(ID_AUTO_SIG_MODE, SaragramStrings.get("auto_sig_title"), getAutoSigModeLabel()));
        if (SaragramConfig.getAutoSignatureMode() != SaragramConfig.AUTO_SIG_OFF) {
            String sigText = SaragramConfig.getAutoSignatureText();
            items.add(UItem.asButton(ID_AUTO_SIG_TEXT, SaragramStrings.get("auto_sig_text_title"), sigText.isEmpty() ? "-" : sigText));
        }
        items.add(UItem.asCheck(ID_SHOW_MULTI_SEND, SaragramStrings.get("show_multi_send"))
                .setChecked(SaragramConfig.isShowMultiSend()));
        items.add(UItem.asCheck(ID_SHOW_QUICK_FORMAT, SaragramStrings.get("show_quick_format"))
                .setChecked(SaragramConfig.isShowQuickFormat()));
        items.add(UItem.asCheck(ID_SHOW_EDIT_TIME_JUMP, SaragramStrings.get("show_edit_time_jump_orig"))
                .setChecked(SaragramConfig.isShowEditTimeAndJumpOriginal()));
        items.add(UItem.asCheck(ID_MESSAGE_REMINDER, SaragramStrings.get("message_reminder_enabled"))
                .setChecked(SaragramConfig.isMessageReminderEnabled()));
        items.add(UItem.asCheck(ID_CALL_SCHEDULER, SaragramStrings.get("call_scheduler_enabled"))
                .setChecked(SaragramConfig.isCallSchedulerEnabled()));
        items.add(UItem.asCheck(ID_JALALI_DATE_JUMP, SaragramStrings.get("jalali_date_jump"))
                .setChecked(SaragramConfig.isJalaliDateJumpEnabled()));
        items.add(UItem.asCheck(ID_CHAT_ANALYTICS, SaragramStrings.get("chat_analytics"))
                .setChecked(SaragramConfig.isChatAnalyticsEnabled()));
        items.add(UItem.asCheck(ID_CHAT_EXPORTER, SaragramStrings.get("chat_exporter"))
                .setChecked(SaragramConfig.isChatExporterEnabled()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_chat_safety")));
        items.add(UItem.asCheck(ID_HIDE_CHANNEL_BOTTOM_BAR, SaragramStrings.get("hide_channel_bottom_bar"))
                .setChecked(SaragramConfig.isHideChannelBottomBar()));
        items.add(UItem.asCheck(ID_HIDE_CHANNEL_SHARE_BTN, SaragramStrings.get("hide_channel_share_btn"))
                .setChecked(SaragramConfig.isHideChannelShareButton()));
        items.add(UItem.asCheck(ID_HIDE_SIMILAR_CHANNELS, SaragramStrings.get("hide_similar_channels"))
                .setChecked(SaragramConfig.isHideSimilarChannels()));
        items.add(UItem.asCheck(ID_HIDE_JOIN_LEAVE_MSGS, SaragramStrings.get("hide_join_leave_msgs"))
                .setChecked(SaragramConfig.isHideJoinLeaveMessages()));
        items.add(UItem.asCheck(ID_HIDE_CHAT_GIFT_BUTTON, SaragramStrings.get("hide_chat_gift_button"))
                .setChecked(SaragramConfig.isHideChatGiftButton()));
        items.add(UItem.asCheck(ID_HIDE_SEND_AS_BTN, SaragramStrings.get("hide_send_as_btn"))
                .setChecked(SaragramConfig.isHideSendAsButton()));
        items.add(UItem.asCheck(ID_HIDE_AI_EDITOR_BTN, SaragramStrings.get("hide_ai_editor_btn"))
                .setChecked(SaragramConfig.isHideAiEditorButton()));
        items.add(UItem.asCheck(ID_HIDE_RICH_EDITOR_BTN, SaragramStrings.get("hide_rich_editor_btn"))
                .setChecked(SaragramConfig.isHideRichEditorButton()));
        items.add(UItem.asCheck(ID_HIDE_PINNED_MSG, SaragramStrings.get("hide_pinned_msg"))
                .setChecked(SaragramConfig.isHidePinnedMessage()));
        items.add(UItem.asCheck(ID_HIDE_VISUAL_REACTIONS, SaragramStrings.get("hide_visual_reactions"))
                .setChecked(SaragramConfig.isHideVisualReactions()));
        items.add(UItem.asCheck(ID_DISABLE_SWIPE_REPLY, SaragramStrings.get("disable_swipe_reply"))
                .setChecked(SaragramConfig.isDisableSwipeToReply()));
        items.add(UItem.asCheck(ID_HIDE_KEYBOARD_ON_SCROLL, SaragramStrings.get("hide_keyboard_on_scroll"))
                .setChecked(SaragramConfig.isHideKeyboardOnScroll()));
        items.add(UItem.asCheck(ID_CONFIRM_CALL, SaragramStrings.get("confirm_call"))
                .setChecked(SaragramConfig.isConfirmBeforeCall()));
        items.add(UItem.asCheck(ID_CONFIRM_STICKER_GIF, SaragramStrings.get("confirm_sticker_gif"))
                .setChecked(SaragramConfig.isConfirmBeforeStickerGif()));
        items.add(UItem.asCheck(ID_CONFIRM_VOICE_VIDEO_MSG, SaragramStrings.get("confirm_voice_video_msg"))
                .setChecked(SaragramConfig.isConfirmBeforeVoiceVideoMsg()));
        items.add(UItem.asCheck(ID_DISABLE_NEXT_CHANNEL, SaragramStrings.get("disable_next_channel"))
                .setChecked(SaragramConfig.isDisableNextChannelSwipe()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_v21_pro")));
        items.add(UItem.asCheck(ID_V21_MEMBER_TRANSFER, SaragramStrings.get("v21_member_transfer"))
                .setChecked(SaragramConfig.isSafeMemberTransferEnabled()));
        items.add(UItem.asCheck(ID_V21_RECURRING_MSG, SaragramStrings.get("v21_recurring_msg"))
                .setChecked(SaragramConfig.isRecurringScheduledEnabled()));
        items.add(UItem.asCheck(ID_V21_COMBINED_FILTER, SaragramStrings.get("v21_combined_filter"))
                .setChecked(SaragramConfig.isCombinedChatFilterEnabled()));
        items.add(UItem.asCheck(ID_V21_QUICK_REPLY_VARS, SaragramStrings.get("v21_quick_reply_vars"))
                .setChecked(SaragramConfig.isSmartSnippetVarsEnabled()));
        items.add(UItem.asCheck(ID_V21_UNDO_SEND, SaragramStrings.get("v21_undo_send"))
                .setChecked(SaragramConfig.isUndoSendEnabled()));
        if (SaragramConfig.isUndoSendEnabled()) {
            items.add(UItem.asButton(ID_V21_UNDO_SEND_DELAY, SaragramStrings.get("v21_undo_send_delay"),
                    SaragramStrings.format("voice_skip_seconds_fmt", SaragramConfig.getUndoSendDelaySeconds())));
        }
        items.add(UItem.asCheck(ID_V21_SMART_TOKEN_COPY, SaragramStrings.get("v21_smart_token_copy"))
                .setChecked(SaragramConfig.isSmartTokenCopyEnabled()));
        items.add(UItem.asCheck(ID_V21_MERGE_MESSAGES, SaragramStrings.get("v21_merge_messages"))
                .setChecked(SaragramConfig.isMergeMessagesEnabled()));
        items.add(UItem.asCheck(ID_V21_LOCAL_AUTO_PRUNE, SaragramStrings.get("v21_local_auto_prune"))
                .setChecked(SaragramConfig.isLocalAutoPruneEnabled()));
        items.add(UItem.asCheck(ID_V21_BOOKMARK_TAGS, SaragramStrings.get("v21_bookmark_tags"))
                .setChecked(SaragramConfig.isBookmarkColorTagsEnabled()));
        items.add(UItem.asCheck(ID_V21_EDIT_DIFF_VIEW, SaragramStrings.get("v21_edit_diff_view"))
                .setChecked(SaragramConfig.isEditDiffViewEnabled()));
        items.add(UItem.asCheck(ID_V21_SCROLLABLE_PEEK, SaragramStrings.get("v21_scrollable_peek"))
                .setChecked(SaragramConfig.isScrollablePeekEnabled()));
        items.add(UItem.asCheck(ID_V21_CHANNEL_CLONER, SaragramStrings.get("v21_channel_cloner"))
                .setChecked(SaragramConfig.isChannelPostClonerEnabled()));
        if (SaragramConfig.isChannelPostClonerEnabled()) {
            String sig = SaragramConfig.getChannelClonerSignature();
            items.add(UItem.asButton(ID_V21_CHANNEL_CLONER_SIG, SaragramStrings.get("v21_channel_cloner_sig"),
                    sig.isEmpty() ? SaragramStrings.get("proxy_custom_source_unset") : (sig.length() > 22 ? sig.substring(0, 22) + "…" : sig)));
        }
        items.add(UItem.asCheck(ID_V21_CROSS_ACCOUNT_FWD, SaragramStrings.get("v21_cross_account_fwd"))
                .setChecked(SaragramConfig.isCrossAccountForwardEnabled()));
        items.add(UItem.asCheck(ID_V21_HASHTAG_INDEX, SaragramStrings.get("v21_hashtag_index"))
                .setChecked(SaragramConfig.isChannelHashtagIndexEnabled()));
        items.add(UItem.asCheck(ID_V21_FANCY_TEXT, SaragramStrings.get("v21_fancy_text"))
                .setChecked(SaragramConfig.isFancyTextEnabled()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_v211_ultra")));
        items.add(UItem.asCheck(ID_V211_ONLINE_WATCH, SaragramStrings.get("v211_online_watch"))
                .setChecked(SaragramConfig.isOnlineWatchNotifyEnabled()));
        items.add(UItem.asCheck(ID_V211_UNREAD_FILTER, SaragramStrings.get("v211_unread_filter"))
                .setChecked(SaragramConfig.isUnreadMentionsFilterEnabled()));
        items.add(UItem.asCheck(ID_V211_CROSS_GROUP_SEARCH, SaragramStrings.get("v211_cross_group_search"))
                .setChecked(SaragramConfig.isCrossGroupUserSearchEnabled()));
        items.add(UItem.asCheck(ID_V211_EDIT_HISTORY, SaragramStrings.get("v211_edit_history"))
                .setChecked(SaragramConfig.isLocalEditHistoryEnabled()));
        items.add(UItem.asCheck(ID_V211_SAVED_TABS, SaragramStrings.get("v211_saved_tabs"))
                .setChecked(SaragramConfig.isSavedMsgTabsEnabled()));
        items.add(UItem.asCheck(ID_V211_SNIPPETS, SaragramStrings.get("v211_snippets"))
                .setChecked(SaragramConfig.isTextSnippetsEnabled()));
        if (SaragramConfig.isTextSnippetsEnabled()) {
            items.add(UItem.asButton(ID_V211_SNIPPETS_MANAGE, SaragramStrings.get("v211_snippets_manage"),
                    String.valueOf(SaragramChatUltraTools.getSnippets().size())));
        }
        items.add(UItem.asCheck(ID_V211_AUTO_ARCHIVE, SaragramStrings.get("v211_auto_archive_ch"))
                .setChecked(SaragramConfig.isAutoArchiveStaleChannelsEnabled()));
        if (SaragramConfig.isAutoArchiveStaleChannelsEnabled()) {
            items.add(UItem.asButton(ID_V211_AUTO_ARCHIVE_RUN, SaragramStrings.get("v211_auto_archive_run")));
        }
        items.add(UItem.asCheck(ID_V211_PER_CHAT_CACHE, SaragramStrings.get("v211_per_chat_cache"))
                .setChecked(SaragramConfig.isPerChatCacheCleanEnabled()));
        items.add(UItem.asCheck(ID_V211_FINGLISH, SaragramStrings.get("v211_finglish_conv"))
                .setChecked(SaragramConfig.isFinglishConverterEnabled()));
        items.add(UItem.asCheck(ID_V211_POST_SUMMARIZER, SaragramStrings.get("v211_post_summarizer"))
                .setChecked(SaragramConfig.isLocalPostSummarizerEnabled()));
        items.add(UItem.asCheck(ID_V211_CHANNEL_POST_QUEUE, SaragramStrings.get("v211_ch_post_queue"))
                .setChecked(SaragramConfig.isChannelPostQueueEnabled()));
        items.add(UItem.asShadow(SaragramStrings.get("sec_forward_voice_info")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_DOWNLOAD_SPEED_BOOST:
                SaragramConfig.setDownloadSpeedBoostEnabled(!SaragramConfig.isDownloadSpeedBoostEnabled());
                break;
            case ID_UPLOAD_SPEED_BOOST:
                SaragramConfig.setUploadSpeedBoostEnabled(!SaragramConfig.isUploadSpeedBoostEnabled());
                break;
            case ID_SEND_HQ_PHOTOS:
                SharedConfig.photoHighQualityDefault = !SharedConfig.photoHighQualityDefault;
                ApplicationLoader.applicationContext
                        .getSharedPreferences("mainconfig", Activity.MODE_PRIVATE)
                        .edit()
                        .putBoolean("photoHighQualityDefault", SharedConfig.photoHighQualityDefault)
                        .apply();
                break;
            case ID_KEEP_ORIGINAL_FILENAME:
                SaragramConfig.setKeepOriginalFilename(!SaragramConfig.isKeepOriginalFilename());
                break;
            case ID_SHOW_PROGRESS_PERCENT:
                SaragramConfig.setShowProgressPercent(!SaragramConfig.isShowProgressPercent());
                break;
            case ID_SHOW_TRANSFER_SPEED:
                SaragramConfig.setShowTransferSpeed(!SaragramConfig.isShowTransferSpeed());
                break;
            case ID_LOCAL_GIFS_ENABLED:
                SaragramConfig.setLocalGifsEnabled(!SaragramConfig.isLocalGifsEnabled());
                break;
            case ID_OPEN_LOCAL_GIFS:
                presentFragment(new SaragramLocalGifsActivity());
                return;
            case ID_EXTENDED_SELECTION:
                SaragramConfig.setExtendedMessageSelection(!SaragramConfig.isExtendedMessageSelection());
                break;
            case ID_CHAT_QUICK_ACTION:
                showQuickActionDialog();
                return;
            case ID_SHOW_QUICK_REPLIES:
                SaragramConfig.setShowQuickReplies(!SaragramConfig.isShowQuickReplies());
                break;
            case ID_MANAGE_QUICK_REPLIES:
                SaragramQuickRepliesManager.showManageDialog(getParentActivity(), this);
                return;
            case ID_AUTO_SIG_MODE:
                showAutoSigModeDialog();
                return;
            case ID_AUTO_SIG_TEXT:
                showAutoSigTextDialog();
                return;
            case ID_SHOW_MULTI_SEND:
                SaragramConfig.setShowMultiSend(!SaragramConfig.isShowMultiSend());
                break;
            case ID_SHOW_QUICK_FORMAT:
                SaragramConfig.setShowQuickFormat(!SaragramConfig.isShowQuickFormat());
                break;
            case ID_SHOW_EDIT_TIME_JUMP:
                SaragramConfig.setShowEditTimeAndJumpOriginal(!SaragramConfig.isShowEditTimeAndJumpOriginal());
                break;
            case ID_MESSAGE_REMINDER:
                SaragramConfig.setMessageReminderEnabled(!SaragramConfig.isMessageReminderEnabled());
                break;
            case ID_OPEN_REMINDERS:
                presentFragment(new SaragramRemindersActivity());
                return;
            case ID_CALL_SCHEDULER:
                SaragramConfig.setCallSchedulerEnabled(!SaragramConfig.isCallSchedulerEnabled());
                break;
            case ID_OPEN_SCHEDULED_CALLS:
                presentFragment(new SaragramScheduledCallsActivity());
                return;
            case ID_JALALI_DATE_JUMP:
                SaragramConfig.setJalaliDateJumpEnabled(!SaragramConfig.isJalaliDateJumpEnabled());
                break;
            case ID_ENTITY_EXTRACTOR:
                SaragramConfig.setEntityExtractorEnabled(!SaragramConfig.isEntityExtractorEnabled());
                break;
            case ID_CHAT_ANALYTICS:
                SaragramConfig.setChatAnalyticsEnabled(!SaragramConfig.isChatAnalyticsEnabled());
                break;
            case ID_CHAT_EXPORTER:
                SaragramConfig.setChatExporterEnabled(!SaragramConfig.isChatExporterEnabled());
                break;
            case ID_EQUALIZER:
                SaragramEqualizer.showEqualizerDialog(getParentActivity(), this, () -> {
                    if (listView != null && listView.adapter != null) listView.adapter.update(true);
                });
                return;
            case ID_PRECISION_SPEEDS:
                SaragramConfig.setPrecisionPlaybackSpeeds(!SaragramConfig.isPrecisionPlaybackSpeeds());
                break;
            case ID_HEADSET_AUTO_PAUSE:
                SaragramConfig.setHeadsetAutoPauseEnabled(!SaragramConfig.isHeadsetAutoPauseEnabled());
                break;
            case ID_EXPORT_VOICE_CUSTOM:
                SaragramConfig.setExportVoiceCustomName(!SaragramConfig.isExportVoiceCustomName());
                break;
            case ID_DOUBLE_TAP_ACTION:
                showDoubleTapDialog();
                return;
            case ID_SHOW_JUMP_FIRST_MSG:
                SaragramConfig.setShowJumpToFirstMessage(!SaragramConfig.isShowJumpToFirstMessage());
                break;
            case ID_SHOW_JUMP_MSG_ID:
                SaragramConfig.setShowJumpToMessageId(!SaragramConfig.isShowJumpToMessageId());
                break;
            case ID_SHOW_FWD_NO_QUOTE:
                SaragramConfig.setShowForwardNoQuoteInMenu(!SaragramConfig.showForwardNoQuoteInMenu());
                break;
            case ID_MENU_SAVE_CLOUD:
                SaragramConfig.setShowMenuSaveCloud(!SaragramConfig.isShowMenuSaveCloud());
                break;
            case ID_MENU_REPEAT_MSG:
                SaragramConfig.setShowMenuRepeatMsg(!SaragramConfig.isShowMenuRepeatMsg());
                break;
            case ID_MENU_MSG_DETAILS:
                SaragramConfig.setShowMenuMsgDetails(!SaragramConfig.isShowMenuMsgDetails());
                break;
            case ID_SHOW_GOOGLE_TRANSLATE:
                SaragramConfig.setShowGoogleTranslate(!SaragramConfig.isShowGoogleTranslate());
                break;
            case ID_SHOW_SAVE_VOICE_DOWNLOADS:
                SaragramConfig.setShowSaveVoiceDownloads(!SaragramConfig.isShowSaveVoiceDownloads());
                break;
            case ID_SHOW_USER_MSGS_FILTER:
                SaragramConfig.setShowUserMessagesFilter(!SaragramConfig.isShowUserMessagesFilter());
                break;
            case ID_SHOW_MENTION_ALL:
                SaragramConfig.setShowMentionAll(!SaragramConfig.isShowMentionAll());
                break;
            case ID_SHOW_DELETE_MY_MSGS:
                SaragramConfig.setShowDeleteMyMessages(!SaragramConfig.isShowDeleteMyMessages());
                break;
            case ID_FWD_NO_QUOTE_DEFAULT:
                SaragramConfig.setForwardNoQuoteDefault(!SaragramConfig.isForwardNoQuoteDefault());
                break;
            case ID_FWD_HIDE_CAPTION_DEFAULT:
                SaragramConfig.setForwardHideCaptionDefault(!SaragramConfig.isForwardHideCaptionDefault());
                break;
            case ID_AUTO_SPLIT_LONG:
                SaragramConfig.setAutoSplitLongMessages(!SaragramConfig.isAutoSplitLongMessages());
                break;
            case ID_SHOW_OUTGOING_TRANSLATE:
                SaragramConfig.setShowOutgoingTranslate(!SaragramConfig.isShowOutgoingTranslate());
                break;
            case ID_OUTGOING_TRANSLATE_TARGET:
                showOutgoingTranslateTargetDialog();
                return;
            case ID_ENABLE_INLINE_CALC:
                SaragramConfig.setEnableInlineCalculator(!SaragramConfig.isEnableInlineCalculator());
                break;
            case ID_SHOW_TEXT_TOOLS:
                SaragramConfig.setShowTextTools(!SaragramConfig.isShowTextTools());
                break;
            case ID_SHOW_BOOKMARKS:
                SaragramConfig.setShowBookmarksFeature(!SaragramConfig.isShowBookmarksFeature());
                break;
            case ID_READING_POS_MEMORY:
                SaragramConfig.setEnableReadingPositionMemory(!SaragramConfig.isEnableReadingPositionMemory());
                break;
            case ID_VOICE_QUALITY:
                showVoiceQualityDialog();
                return;
            case ID_VOICE_CHANNEL_MODE:
                showVoiceChannelDialog();
                return;
            case ID_VOICE_SAMPLE_RATE:
                showVoiceSampleRateDialog();
                return;
            case ID_CLEAN_MIC_SOURCE:
                SaragramConfig.setCleanMicSource(!SaragramConfig.isCleanMicSource());
                break;
            case ID_VOICE_NOISE_SUPPRESSION:
                SaragramConfig.setVoiceNoiseSuppression(!SaragramConfig.isVoiceNoiseSuppression());
                break;
            case ID_USE_LEGACY_VOICE_RECORDER:
                SaragramConfig.setUseLegacyVoiceRecorder(!SaragramConfig.isUseLegacyVoiceRecorder());
                break;
            case ID_VOICE_CHANGER:
                SaragramVoiceChanger.showPickerDialog(getParentActivity(), this, () -> {
                    if (listView != null && listView.adapter != null) {
                        listView.adapter.update(true);
                    }
                });
                return;
            case ID_SHOW_VOICE_CHANGER_MENU:
                SaragramConfig.setShowVoiceChangerInMenu(!SaragramConfig.isShowVoiceChangerInMenu());
                break;
            case ID_VOICE_SKIP_STEP:
                showVoiceSkipDialog();
                return;
            case ID_EXTENDED_VOICE_SPEEDS:
                SaragramConfig.setExtendedVoiceSpeedsEnabled(!SaragramConfig.isExtendedVoiceSpeedsEnabled());
                break;
            case ID_VOICE_VOLUME_BOOST:
                SaragramConfig.setVoiceVolumeBoost(!SaragramConfig.isVoiceVolumeBoost());
                break;
            case ID_VOICE_OUTPUT_MODE:
                showVoiceOutputDialog();
                return;
            case ID_SLEEP_TIMER:
                SaragramSleepTimer.showPickerDialog(getParentActivity(), this, () -> {
                    if (listView != null && listView.adapter != null) {
                        listView.adapter.update(true);
                    }
                });
                return;
            case ID_DISABLE_PROXIMITY:
                SaragramConfig.setDisableProximitySensor(!SaragramConfig.isDisableProximitySensor());
                break;
            case ID_DISABLE_NEXT_VOICE_AUTOPLAY:
                SaragramConfig.setDisableNextVoiceAutoplay(!SaragramConfig.isDisableNextVoiceAutoplay());
                break;
            case ID_REAR_CAMERA_ROUND_VIDEO:
                SaragramConfig.setRearCameraRoundVideo(!SaragramConfig.isRearCameraRoundVideo());
                break;
            case ID_DONT_PAUSE_MUSIC_VIDEO:
                SaragramConfig.setDontPauseMusicOnVideo(!SaragramConfig.isDontPauseMusicOnVideo());
                break;
            case ID_REMEMBER_VIDEO_SPEED:
                SaragramConfig.setRememberVideoSpeed(!SaragramConfig.isRememberVideoSpeed());
                break;
            case ID_VIDEO_SWIPE_GESTURES:
                SaragramConfig.setVideoSwipeGestures(!SaragramConfig.isVideoSwipeGestures());
                break;
            case ID_DISABLE_VIDEO_GIF_AUTOPLAY:
                SaragramConfig.setDisableVideoGifAutoplay(!SaragramConfig.isDisableVideoGifAutoplay());
                break;
            case ID_HIDE_CHANNEL_BOTTOM_BAR:
                SaragramConfig.setHideChannelBottomBar(!SaragramConfig.isHideChannelBottomBar());
                break;
            case ID_HIDE_CHANNEL_SHARE_BTN:
                SaragramConfig.setHideChannelShareButton(!SaragramConfig.isHideChannelShareButton());
                break;
            case ID_HIDE_SIMILAR_CHANNELS:
                SaragramConfig.setHideSimilarChannels(!SaragramConfig.isHideSimilarChannels());
                break;
            case ID_HIDE_JOIN_LEAVE_MSGS:
                SaragramConfig.setHideJoinLeaveMessages(!SaragramConfig.isHideJoinLeaveMessages());
                break;
            case ID_HIDE_CHAT_GIFT_BUTTON:
                SaragramConfig.setHideChatGiftButton(!SaragramConfig.isHideChatGiftButton());
                break;
            case ID_HIDE_SEND_AS_BTN:
                SaragramConfig.setHideSendAsButton(!SaragramConfig.isHideSendAsButton());
                break;
            case ID_HIDE_AI_EDITOR_BTN:
                SaragramConfig.setHideAiEditorButton(!SaragramConfig.isHideAiEditorButton());
                break;
            case ID_HIDE_RICH_EDITOR_BTN:
                SaragramConfig.setHideRichEditorButton(!SaragramConfig.isHideRichEditorButton());
                break;
            case ID_HIDE_PINNED_MSG:
                SaragramConfig.setHidePinnedMessage(!SaragramConfig.isHidePinnedMessage());
                break;
            case ID_HIDE_VISUAL_REACTIONS:
                SaragramConfig.setHideVisualReactions(!SaragramConfig.isHideVisualReactions());
                getNotificationCenter().postNotificationName(org.telegram.messenger.NotificationCenter.updateInterfaces, 0);
                break;
            case ID_DISABLE_SWIPE_REPLY:
                SaragramConfig.setDisableSwipeToReply(!SaragramConfig.isDisableSwipeToReply());
                break;
            case ID_HIDE_KEYBOARD_ON_SCROLL:
                SaragramConfig.setHideKeyboardOnScroll(!SaragramConfig.isHideKeyboardOnScroll());
                break;
            case ID_CONFIRM_CALL:
                SaragramConfig.setConfirmBeforeCall(!SaragramConfig.isConfirmBeforeCall());
                break;
            case ID_CONFIRM_STICKER_GIF:
                SaragramConfig.setConfirmBeforeStickerGif(!SaragramConfig.isConfirmBeforeStickerGif());
                break;
            case ID_CONFIRM_VOICE_VIDEO_MSG:
                SaragramConfig.setConfirmBeforeVoiceVideoMsg(!SaragramConfig.isConfirmBeforeVoiceVideoMsg());
                break;
            case ID_DISABLE_NEXT_CHANNEL:
                SaragramConfig.setDisableNextChannelSwipe(!SaragramConfig.isDisableNextChannelSwipe());
                break;
            case ID_V2_LOCAL_PIN:
                SaragramConfig.setLocalPinEnabled(!SaragramConfig.isLocalPinEnabled());
                break;
            case ID_V2_JALALI_SCHED:
                SaragramConfig.setJalaliMessageSchedulerEnabled(!SaragramConfig.isJalaliMessageSchedulerEnabled());
                break;
            case ID_V2_SILENT_SEND:
                SaragramConfig.setDefaultSilentSendEnabled(!SaragramConfig.isDefaultSilentSendEnabled());
                break;
            case ID_V2_AUTO_REPLY:
                SaragramConfig.setAutoReplyEnabled(!SaragramConfig.isAutoReplyEnabled());
                break;
            case ID_V2_AUTO_REPLY_TEXT:
                showAutoReplyTextDialog();
                return;
            case ID_V2_REPLY_CHAIN:
                SaragramConfig.setReplyChainJumpEnabled(!SaragramConfig.isReplyChainJumpEnabled());
                break;
            case ID_V2_PERSIAN_AUTOFIX:
                SaragramConfig.setPersianAutoFixEnabled(!SaragramConfig.isPersianAutoFixEnabled());
                break;
            case ID_V2_QUICK_JUMP_FAB:
                SaragramConfig.setQuickJumpFabEnabled(!SaragramConfig.isQuickJumpFabEnabled());
                break;
            case ID_V21_MEMBER_TRANSFER:
                SaragramConfig.setSafeMemberTransferEnabled(!SaragramConfig.isSafeMemberTransferEnabled());
                break;
            case ID_V21_RECURRING_MSG:
                SaragramConfig.setRecurringScheduledEnabled(!SaragramConfig.isRecurringScheduledEnabled());
                break;
            case ID_V21_COMBINED_FILTER:
                SaragramConfig.setCombinedChatFilterEnabled(!SaragramConfig.isCombinedChatFilterEnabled());
                break;
            case ID_V21_QUICK_REPLY_VARS:
                SaragramConfig.setSmartSnippetVarsEnabled(!SaragramConfig.isSmartSnippetVarsEnabled());
                break;
            case ID_V21_UNDO_SEND:
                SaragramConfig.setUndoSendEnabled(!SaragramConfig.isUndoSendEnabled());
                break;
            case ID_V21_UNDO_SEND_DELAY:
                showUndoSendDelayDialog();
                return;
            case ID_V21_SMART_TOKEN_COPY:
                SaragramConfig.setSmartTokenCopyEnabled(!SaragramConfig.isSmartTokenCopyEnabled());
                break;
            case ID_V21_MERGE_MESSAGES:
                SaragramConfig.setMergeMessagesEnabled(!SaragramConfig.isMergeMessagesEnabled());
                break;
            case ID_V21_LOCAL_AUTO_PRUNE:
                SaragramConfig.setLocalAutoPruneEnabled(!SaragramConfig.isLocalAutoPruneEnabled());
                break;
            case ID_V21_BOOKMARK_TAGS:
                SaragramConfig.setBookmarkColorTagsEnabled(!SaragramConfig.isBookmarkColorTagsEnabled());
                break;
            case ID_V21_EDIT_DIFF_VIEW:
                SaragramConfig.setEditDiffViewEnabled(!SaragramConfig.isEditDiffViewEnabled());
                break;
            case ID_V21_SCROLLABLE_PEEK:
                SaragramConfig.setScrollablePeekEnabled(!SaragramConfig.isScrollablePeekEnabled());
                break;
            case ID_V21_CHANNEL_CLONER:
                SaragramConfig.setChannelPostClonerEnabled(!SaragramConfig.isChannelPostClonerEnabled());
                break;
            case ID_V21_CHANNEL_CLONER_SIG:
                showChannelClonerSigDialog();
                return;
            case ID_V21_CROSS_ACCOUNT_FWD:
                SaragramConfig.setCrossAccountForwardEnabled(!SaragramConfig.isCrossAccountForwardEnabled());
                break;
            case ID_V21_HASHTAG_INDEX:
                SaragramConfig.setChannelHashtagIndexEnabled(!SaragramConfig.isChannelHashtagIndexEnabled());
                break;
            case ID_V21_FANCY_TEXT:
                SaragramConfig.setFancyTextEnabled(!SaragramConfig.isFancyTextEnabled());
                break;
            case ID_V211_ONLINE_WATCH:
                SaragramConfig.setOnlineWatchNotifyEnabled(!SaragramConfig.isOnlineWatchNotifyEnabled());
                break;
            case ID_V211_UNREAD_FILTER:
                SaragramConfig.setUnreadMentionsFilterEnabled(!SaragramConfig.isUnreadMentionsFilterEnabled());
                getNotificationCenter().postNotificationName(org.telegram.messenger.NotificationCenter.updateInterfaces, 0);
                break;
            case ID_V211_CROSS_GROUP_SEARCH:
                SaragramConfig.setCrossGroupUserSearchEnabled(!SaragramConfig.isCrossGroupUserSearchEnabled());
                break;
            case ID_V211_EDIT_HISTORY:
                SaragramConfig.setLocalEditHistoryEnabled(!SaragramConfig.isLocalEditHistoryEnabled());
                break;
            case ID_V211_SAVED_TABS:
                SaragramConfig.setSavedMsgTabsEnabled(!SaragramConfig.isSavedMsgTabsEnabled());
                break;
            case ID_V211_SNIPPETS:
                SaragramConfig.setTextSnippetsEnabled(!SaragramConfig.isTextSnippetsEnabled());
                break;
            case ID_V211_SNIPPETS_MANAGE:
                SaragramChatUltraTools.showSnippetsManagerDialog(getParentActivity());
                return;
            case ID_V211_AUTO_ARCHIVE:
                SaragramConfig.setAutoArchiveStaleChannelsEnabled(!SaragramConfig.isAutoArchiveStaleChannelsEnabled());
                break;
            case ID_V211_AUTO_ARCHIVE_RUN:
                SaragramChatUltraTools.runAutoArchiveStaleMutedChannels(getParentActivity(), currentAccount, true);
                return;
            case ID_V211_PER_CHAT_CACHE:
                SaragramConfig.setPerChatCacheCleanEnabled(!SaragramConfig.isPerChatCacheCleanEnabled());
                break;
            case ID_V211_FINGLISH:
                SaragramConfig.setFinglishConverterEnabled(!SaragramConfig.isFinglishConverterEnabled());
                break;
            case ID_V211_POST_SUMMARIZER:
                SaragramConfig.setLocalPostSummarizerEnabled(!SaragramConfig.isLocalPostSummarizerEnabled());
                break;
            case ID_V211_CHANNEL_POST_QUEUE:
                SaragramConfig.setChannelPostQueueEnabled(!SaragramConfig.isChannelPostQueueEnabled());
                break;
            default:
                return;
        }
        listView.adapter.update(true);
    }

    private void showUndoSendDelayDialog() {
        if (!SaragramUi.isActivityUsable(getParentActivity())) return;
        int[] secs = {3, 5, 8, 10};
        CharSequence[] opts = {
                SaragramStrings.format("voice_skip_seconds_fmt", 3),
                SaragramStrings.format("voice_skip_seconds_fmt", 5),
                SaragramStrings.format("voice_skip_seconds_fmt", 8),
                SaragramStrings.format("voice_skip_seconds_fmt", 10)
        };
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("v21_undo_send_delay"));
        b.setItems(opts, (d, which) -> {
            SaragramConfig.setUndoSendDelaySeconds(secs[which]);
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        });
        SaragramUi.showDialogSafe(getParentActivity(), this, b);
    }

    private void showChannelClonerSigDialog() {
        if (!SaragramUi.isActivityUsable(getParentActivity())) return;
        android.widget.LinearLayout box = new android.widget.LinearLayout(getParentActivity());
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = org.telegram.messenger.AndroidUtilities.dp(20);
        box.setPadding(pad, org.telegram.messenger.AndroidUtilities.dp(8), pad, org.telegram.messenger.AndroidUtilities.dp(4));
        android.widget.EditText input = SaragramUi.addLabeledInput(
                box, getParentActivity(),
                SaragramStrings.get("v21_channel_cloner_sig"),
                "@MyChannel",
                android.text.InputType.TYPE_CLASS_TEXT, false);
        input.setText(SaragramConfig.getChannelClonerSignature());
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("v21_channel_cloner_sig"));
        b.setView(box);
        b.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            SaragramConfig.setChannelClonerSignature(input.getText() != null ? input.getText().toString().trim() : "");
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(getParentActivity(), this, b);
    }

    private void showAutoReplyTextDialog() {
        if (!SaragramUi.isActivityUsable(getParentActivity())) return;
        android.widget.LinearLayout box = new android.widget.LinearLayout(getParentActivity());
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = org.telegram.messenger.AndroidUtilities.dp(20);
        box.setPadding(pad, org.telegram.messenger.AndroidUtilities.dp(8), pad, org.telegram.messenger.AndroidUtilities.dp(4));
        android.widget.EditText input = SaragramUi.addLabeledInput(
                box, getParentActivity(),
                SaragramStrings.get("v2_auto_reply_text"),
                SaragramStrings.get("v2_auto_reply_text"),
                android.text.InputType.TYPE_CLASS_TEXT, true);
        input.setText(SaragramConfig.getAutoReplyText());
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("v2_auto_reply_text"));
        b.setView(box);
        b.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            SaragramConfig.setAutoReplyText(input.getText() != null ? input.getText().toString().trim() : "");
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(getParentActivity(), this, b);
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private String getDoubleTapLabel() {
        switch (SaragramConfig.getDoubleTapAction()) {
            case SaragramConfig.DOUBLE_TAP_REPLY:
                return SaragramStrings.get("dt_reply");
            case SaragramConfig.DOUBLE_TAP_COPY:
                return SaragramStrings.get("dt_copy");
            case SaragramConfig.DOUBLE_TAP_FORWARD:
                return SaragramStrings.get("dt_forward");
            case SaragramConfig.DOUBLE_TAP_SAVE:
                return SaragramStrings.get("dt_save");
            case SaragramConfig.DOUBLE_TAP_NONE:
                return SaragramStrings.get("dt_none");
            default:
                return SaragramStrings.get("dt_reaction");
        }
    }

    private void showDoubleTapDialog() {
        if (getParentActivity() == null) {
            return;
        }
        CharSequence[] choices = new CharSequence[]{
                SaragramStrings.get("dt_reaction"),
                SaragramStrings.get("dt_reply"),
                SaragramStrings.get("dt_copy"),
                SaragramStrings.get("dt_forward"),
                SaragramStrings.get("dt_save"),
                SaragramStrings.get("dt_none")
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("double_tap_action"));
        builder.setItems(choices, (dialog, which) -> {
            SaragramConfig.setDoubleTapAction(which);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private void showVoiceQualityDialog() {
        if (getParentActivity() == null) {
            return;
        }
        CharSequence[] choices = new CharSequence[]{
                SaragramStrings.get("vq_standard"),
                SaragramStrings.get("vq_hd"),
                SaragramStrings.get("vq_studio"),
                SaragramStrings.get("vq_ultra"),
                SaragramStrings.get("vq_master"),
                SaragramStrings.get("vq_max")
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("voice_quality"));
        builder.setItems(choices, (dialog, which) -> {
            SaragramConfig.setVoiceQualityMode(which);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private void showVoiceChannelDialog() {
        if (getParentActivity() == null) {
            return;
        }
        CharSequence[] choices = new CharSequence[]{
                SaragramStrings.get("vch_auto"),
                SaragramStrings.get("vch_stereo"),
                SaragramStrings.get("vch_mono")
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("voice_channel_mode"));
        builder.setItems(choices, (dialog, which) -> {
            SaragramConfig.setVoiceChannelMode(which);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private void showVoiceSampleRateDialog() {
        if (getParentActivity() == null) {
            return;
        }
        final int[] rates = new int[]{48000, 24000, 16000};
        CharSequence[] choices = new CharSequence[]{"48000 Hz (48 kHz)", "24000 Hz (24 kHz)", "16000 Hz (16 kHz)"};
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("voice_sample_rate"));
        builder.setItems(choices, (dialog, which) -> {
            if (which >= 0 && which < rates.length) {
                SaragramConfig.setVoiceSampleRate(rates[which]);
                listView.adapter.update(true);
            }
        });
        showDialog(builder.create());
    }

    private String getVoiceOutputLabel() {
        switch (SaragramConfig.getVoiceOutputMode()) {
            case SaragramConfig.VOICE_OUT_SPEAKER:
                return SaragramStrings.get("vout_speaker");
            case SaragramConfig.VOICE_OUT_EARPIECE:
                return SaragramStrings.get("vout_earpiece");
            default:
                return SaragramStrings.get("vout_auto");
        }
    }

    private void showVoiceOutputDialog() {
        if (getParentActivity() == null) {
            return;
        }
        CharSequence[] choices = new CharSequence[]{
                SaragramStrings.get("vout_auto"),
                SaragramStrings.get("vout_speaker"),
                SaragramStrings.get("vout_earpiece")
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("voice_output_mode"));
        builder.setItems(choices, (dialog, which) -> {
            SaragramConfig.setVoiceOutputMode(which);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private void showOutgoingTranslateTargetDialog() {
        if (getParentActivity() == null) {
            return;
        }
        final String[] codes = new String[]{"en", "fa", "ar", "tr", "de", "fr", "ru"};
        CharSequence[] choices = new CharSequence[]{
                "English (EN)", "فارسی (FA)", "العربية (AR)", "Türkçe (TR)", "Deutsch (DE)", "Français (FR)", "Русский (RU)"
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("outgoing_translate_target"));
        builder.setItems(choices, (dialog, which) -> {
            if (which >= 0 && which < codes.length) {
                SaragramConfig.setOutgoingTranslateTarget(codes[which]);
                listView.adapter.update(true);
            }
        });
        showDialog(builder.create());
    }

    private void showVoiceSkipDialog() {
        if (getParentActivity() == null) {
            return;
        }
        final int[] steps = new int[]{5, 10, 15};
        CharSequence[] choices = new CharSequence[]{
                SaragramStrings.format("voice_skip_seconds_fmt", 5),
                SaragramStrings.format("voice_skip_seconds_fmt", 10),
                SaragramStrings.format("voice_skip_seconds_fmt", 15)
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("voice_skip_step"));
        builder.setItems(choices, (dialog, which) -> {
            if (which >= 0 && which < steps.length) {
                SaragramConfig.setVoiceSkipSeconds(steps[which]);
                listView.adapter.update(true);
            }
        });
        showDialog(builder.create());
    }

    private String getAutoSigModeLabel() {
        switch (SaragramConfig.getAutoSignatureMode()) {
            case SaragramConfig.AUTO_SIG_CHANNELS:
                return SaragramStrings.get("auto_sig_channels");
            case SaragramConfig.AUTO_SIG_ALL:
                return SaragramStrings.get("auto_sig_all");
            default:
                return SaragramStrings.get("auto_sig_off");
        }
    }

    private void showAutoSigModeDialog() {
        if (getParentActivity() == null) return;
        CharSequence[] items = new CharSequence[]{
                SaragramStrings.get("auto_sig_off"),
                SaragramStrings.get("auto_sig_channels"),
                SaragramStrings.get("auto_sig_all")
        };
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("auto_sig_title"));
        b.setItems(items, (d, which) -> {
            SaragramConfig.setAutoSignatureMode(which);
            listView.adapter.update(true);
            if (which != SaragramConfig.AUTO_SIG_OFF && SaragramConfig.getAutoSignatureText().isEmpty()) {
                showAutoSigTextDialog();
            }
        });
        showDialog(b.create());
    }

    private void showAutoSigTextDialog() {
        if (getParentActivity() == null) return;
        android.widget.FrameLayout container = new android.widget.FrameLayout(getParentActivity());
        android.widget.EditText input = new android.widget.EditText(getParentActivity());
        input.setSingleLine(true);
        input.setHint(SaragramStrings.get("auto_sig_text_hint"));
        input.setText(SaragramConfig.getAutoSignatureText());
        input.setTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack));
        input.setHintTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextHint));
        container.addView(input, org.telegram.ui.Components.LayoutHelper.createFrame(
                org.telegram.ui.Components.LayoutHelper.MATCH_PARENT,
                org.telegram.ui.Components.LayoutHelper.WRAP_CONTENT, 0, 24, 8, 24, 0));

        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("auto_sig_text_title"));
        b.setView(container);
        b.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            SaragramConfig.setAutoSignatureText(input.getText() != null ? input.getText().toString().trim() : "");
            listView.adapter.update(true);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        showDialog(b.create());
    }

    private String getQuickActionLabel() {
        switch (SaragramConfig.getChatQuickAction()) {
            case SaragramConfig.QUICK_ACTION_GHOST: return SaragramStrings.get("qa_ghost");
            case SaragramConfig.QUICK_ACTION_VOICE_CHANGER: return SaragramStrings.get("qa_voice_changer");
            case SaragramConfig.QUICK_ACTION_BOOKMARKS: return SaragramStrings.get("qa_bookmarks");
            case SaragramConfig.QUICK_ACTION_SAVED: return SaragramStrings.get("qa_saved");
            case SaragramConfig.QUICK_ACTION_QUICK_REPLIES: return SaragramStrings.get("qa_quick_replies");
            case SaragramConfig.QUICK_ACTION_AUTO_READ: return SaragramStrings.get("qa_auto_read");
            default: return SaragramStrings.get("qa_off");
        }
    }

    private void showQuickActionDialog() {
        if (getParentActivity() == null) return;
        CharSequence[] items = new CharSequence[]{
                SaragramStrings.get("qa_off"),
                SaragramStrings.get("qa_ghost"),
                SaragramStrings.get("qa_voice_changer"),
                SaragramStrings.get("qa_bookmarks"),
                SaragramStrings.get("qa_saved"),
                SaragramStrings.get("qa_quick_replies"),
                SaragramStrings.get("qa_auto_read")
        };
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("chat_quick_action_title"));
        b.setItems(items, (d, which) -> {
            SaragramConfig.setChatQuickAction(which);
            listView.adapter.update(true);
        });
        showDialog(b.create());
    }
}
