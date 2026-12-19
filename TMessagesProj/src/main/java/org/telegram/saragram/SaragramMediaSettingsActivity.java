package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/**
 * Category 5: Audio, Voice & Media Settings (Studio Stereo Opus, Voice Changer, Voice Controls,
 * Local GIFs, Equalizer, Sleep Timer, Download/Upload Speed Boost, and Video options).
 */
public class SaragramMediaSettingsActivity extends UniversalFragment {

    private static final int REQ_DOWNLOAD_FOLDER = 7630;

    private static final int ID_VOICE_QUALITY = 1;
    private static final int ID_VOICE_CHANNELS = 2;
    private static final int ID_VOICE_SAMPLE_RATE = 3;
    private static final int ID_CLEAN_MIC = 4;
    private static final int ID_RNNOISE = 5;
    private static final int ID_LEGACY_RECORDER = 6;
    private static final int ID_VOICE_CHANGER = 7;
    private static final int ID_VOICE_CHANGER_MENU = 8;
    private static final int ID_VOICE_TRIMMER = 9;
    private static final int ID_VOICE_QUEUE_BEEPS = 10;
    private static final int ID_SCREEN_OFF_REC = 11;
    private static final int ID_VOICE_AB_LOOP = 12;

    private static final int ID_VOICE_SKIP = 20;
    private static final int ID_VOICE_SPEEDS = 21;
    private static final int ID_PRECISION_SPEEDS = 211;
    private static final int ID_VOICE_BOOST = 22;
    private static final int ID_AUDIO_OUTPUT = 23;
    private static final int ID_EQUALIZER = 24;
    private static final int ID_SLEEP_TIMER = 25;
    private static final int ID_DISABLE_PROX = 26;
    private static final int ID_DISABLE_NEXT_VOICE = 27;
    private static final int ID_HEADSET_PAUSE = 28;
    private static final int ID_REAR_ROUND = 29;
    private static final int ID_DONT_PAUSE_MUSIC = 30;
    private static final int ID_SAVE_VOICE_DOWNLOADS = 31;

    private static final int ID_DL_BOOST = 40;
    private static final int ID_UL_BOOST = 41;
    private static final int ID_SHOW_PROGRESS_PCT = 42;
    private static final int ID_SHOW_SPEED_METER = 43;
    private static final int ID_SEND_HQ_PHOTOS = 44;
    private static final int ID_KEEP_FILENAME = 45;
    private static final int ID_CUSTOM_DL_FOLDER = 46;
    private static final int ID_LOCAL_GIFS_ENABLED = 461;
    private static final int ID_LOCAL_GIFS_EMOJI = 47;
    private static final int ID_OPEN_LOCAL_GIFS = 48;
    private static final int ID_REMEMBER_VID_SPEED = 49;
    private static final int ID_VID_GESTURES = 50;
    private static final int ID_UNLIMITED_ZOOM = 51;
    private static final int ID_DISABLE_VID_AUTOPLAY = 52;
    private static final int ID_EXPORT_VOICE_NAME = 53;

    private static final int ID_V21_SKIP_SILENCE = 611;
    private static final int ID_V21_AUDIO_TIMESTAMPS = 612;
    private static final int ID_V21_EXTRACT_AUDIO = 613;
    private static final int ID_V21_MEDIA_TO_GIF = 614;
    private static final int ID_V21_REVERSE_IMG = 615;
    private static final int ID_V21_MANUAL_COMPRESSOR = 616;
    private static final int ID_V21_ENHANCED_MINI_BAR = 617;
    private static final int ID_V21_MEDIA_PLAYLIST = 619;
    private static final int ID_V21_QUICK_VOICE_TILE = 620;
    private static final int ID_V21_CHANNEL_SUBFOLDER = 646;
    private static final int ID_V211_DL_DONE_BEEP = 833;
    private static final int ID_V211_VID_TO_AUDIO = 834;
    private static final int ID_V211_INDEP_PITCH = 835;
    private static final int ID_V211_CH_MUSIC_PLAYER = 836;
    private static final int ID_V211_MEDIA_COMPRESS = 837;
    private static final int ID_V211_PHOTO_STICKER = 838;
    private static final int ID_V211_VOICE_ROUND = 839;
    private static final int ID_V211_MIC_SOURCE = 840;
    private static final int ID_V211_VOICE_AUTOGAIN = 841;
    private static final int ID_V211_DL_QUEUE_WIFI = 843;
    private static final int ID_V211_DL_QUEUE_OPEN = 8431;
    private static final int ID_V211_MP3_TAG_EDIT = 844;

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
        return SaragramStrings.get("cat_media_audio");
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(SaragramStrings.get("sec_voice_media")));
        items.add(UItem.asButton(ID_VOICE_QUALITY, SaragramStrings.get("voice_quality"), SaragramVoiceQuality.getCurrentLabel()));
        items.add(UItem.asButton(ID_VOICE_CHANNELS, SaragramStrings.get("voice_channel_mode"), SaragramVoiceQuality.getChannelModeLabel()));
        items.add(UItem.asButton(ID_VOICE_SAMPLE_RATE, SaragramStrings.get("voice_sample_rate"), SaragramVoiceQuality.getSampleRateLabel()));
        items.add(UItem.asCheck(ID_CLEAN_MIC, SaragramStrings.get("clean_mic_source")).setChecked(SaragramConfig.isCleanMicSource()));
        items.add(UItem.asCheck(ID_RNNOISE, SaragramStrings.get("voice_noise_suppression")).setChecked(SaragramConfig.isVoiceNoiseSuppression()));
        items.add(UItem.asCheck(ID_LEGACY_RECORDER, SaragramStrings.get("use_legacy_voice_recorder")).setChecked(SaragramConfig.isUseLegacyVoiceRecorder()));
        items.add(UItem.asButton(ID_VOICE_CHANGER, SaragramStrings.get("voice_changer"), SaragramVoiceChanger.getModeLabel(SaragramConfig.getVoiceChangerMode())));
        items.add(UItem.asCheck(ID_VOICE_CHANGER_MENU, SaragramStrings.get("show_voice_changer_menu")).setChecked(SaragramConfig.isShowVoiceChangerInMenu()));
        items.add(UItem.asCheck(ID_VOICE_TRIMMER, SaragramStrings.get("v2_voice_trimmer")).setChecked(SaragramConfig.isVoiceTrimmerEnabled()));
        items.add(UItem.asCheck(ID_SCREEN_OFF_REC, SaragramStrings.get("v2_screen_off_rec")).setChecked(SaragramConfig.isScreenOffVoiceRecording()));

        items.add(UItem.asButton(ID_VOICE_SKIP, SaragramStrings.get("voice_skip_step"), SaragramStrings.format("voice_skip_seconds_fmt", SaragramConfig.getVoiceSkipSeconds())));
        items.add(UItem.asCheck(ID_VOICE_SPEEDS, SaragramStrings.get("extended_voice_speeds")).setChecked(SaragramConfig.isExtendedVoiceSpeedsEnabled()));
        items.add(UItem.asCheck(ID_PRECISION_SPEEDS, SaragramStrings.get("precision_speeds")).setChecked(SaragramConfig.isPrecisionPlaybackSpeeds()));
        items.add(UItem.asCheck(ID_VOICE_AB_LOOP, SaragramStrings.get("v2_voice_ab_loop")).setChecked(SaragramConfig.isVoiceAbLoopEnabled()));
        items.add(UItem.asCheck(ID_VOICE_QUEUE_BEEPS, SaragramStrings.get("v2_voice_queue_beeps")).setChecked(SaragramConfig.isVoiceQueueBeepsEnabled()));
        items.add(UItem.asCheck(ID_VOICE_BOOST, SaragramStrings.get("voice_volume_boost")).setChecked(SaragramConfig.isVoiceVolumeBoost()));
        items.add(UItem.asButton(ID_AUDIO_OUTPUT, SaragramStrings.get("voice_output_mode"), getAudioOutLabel()));
        items.add(UItem.asButton(ID_EQUALIZER, SaragramStrings.get("equalizer_title"), SaragramEqualizer.getCurrentLabel()));
        items.add(UItem.asButton(ID_SLEEP_TIMER, SaragramStrings.get("sleep_timer_title"), SaragramSleepTimer.getStatusLabel()));
        items.add(UItem.asCheck(ID_DISABLE_PROX, SaragramStrings.get("disable_proximity")).setChecked(SaragramConfig.isDisableProximitySensor()));
        items.add(UItem.asCheck(ID_DISABLE_NEXT_VOICE, SaragramStrings.get("disable_next_voice_autoplay")).setChecked(SaragramConfig.isDisableNextVoiceAutoplay()));
        items.add(UItem.asCheck(ID_HEADSET_PAUSE, SaragramStrings.get("headset_auto_pause")).setChecked(SaragramConfig.isHeadsetAutoPauseEnabled()));
        items.add(UItem.asCheck(ID_SAVE_VOICE_DOWNLOADS, SaragramStrings.get("show_save_voice_downloads")).setChecked(SaragramConfig.isShowSaveVoiceDownloads()));
        items.add(UItem.asCheck(ID_EXPORT_VOICE_NAME, SaragramStrings.get("export_voice_custom_name")).setChecked(SaragramConfig.isExportVoiceCustomName()));
        items.add(UItem.asCheck(ID_REAR_ROUND, SaragramStrings.get("rear_camera_round_video")).setChecked(SaragramConfig.isRearCameraRoundVideo()));
        items.add(UItem.asCheck(ID_DONT_PAUSE_MUSIC, SaragramStrings.get("dont_pause_music_video")).setChecked(SaragramConfig.isDontPauseMusicOnVideo()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_speed_media")));
        items.add(UItem.asCheck(ID_DL_BOOST, SaragramStrings.get("download_speed_boost")).setChecked(SaragramConfig.isDownloadSpeedBoostEnabled()));
        items.add(UItem.asCheck(ID_UL_BOOST, SaragramStrings.get("upload_speed_boost")).setChecked(SaragramConfig.isUploadSpeedBoostEnabled()));
        items.add(UItem.asCheck(ID_SHOW_PROGRESS_PCT, SaragramStrings.get("show_progress_percent")).setChecked(SaragramConfig.isShowProgressPercent()));
        items.add(UItem.asCheck(ID_SHOW_SPEED_METER, SaragramStrings.get("show_transfer_speed")).setChecked(SaragramConfig.isShowTransferSpeed()));
        items.add(UItem.asCheck(ID_SEND_HQ_PHOTOS, SaragramStrings.get("send_hq_photos")).setChecked(SharedConfig.photoHighQualityDefault));
        items.add(UItem.asCheck(ID_KEEP_FILENAME, SaragramStrings.get("keep_original_filename")).setChecked(SaragramConfig.isKeepOriginalFilename()));
        String dlDirLabel = SaragramConfig.getCustomDownloadDirLabel();
        items.add(UItem.asButton(
                ID_CUSTOM_DL_FOLDER,
                SaragramStrings.get("custom_download_dir"),
                (dlDirLabel == null || dlDirLabel.isEmpty()) ? SaragramStrings.get("custom_download_dir_default") : dlDirLabel
        ));
        items.add(UItem.asCheck(ID_LOCAL_GIFS_ENABLED, SaragramStrings.get("local_gifs_enabled")).setChecked(SaragramConfig.isLocalGifsEnabled()));
        items.add(UItem.asCheck(ID_LOCAL_GIFS_EMOJI, SaragramStrings.get("local_gifs_in_emoji")).setChecked(SaragramConfig.isLocalGifsInEmojiEnabled()));
        items.add(UItem.asButton(ID_OPEN_LOCAL_GIFS, SaragramStrings.get("local_gifs_title"), String.valueOf(SaragramLocalGifsManager.getAll().size())));
        items.add(UItem.asCheck(ID_REMEMBER_VID_SPEED, SaragramStrings.get("remember_video_speed")).setChecked(SaragramConfig.isRememberVideoSpeed()));
        items.add(UItem.asCheck(ID_VID_GESTURES, SaragramStrings.get("video_swipe_gestures")).setChecked(SaragramConfig.isVideoSwipeGestures()));
        items.add(UItem.asCheck(ID_UNLIMITED_ZOOM, SaragramStrings.get("unlimited_photo_zoom")).setChecked(SaragramConfig.isUnlimitedPhotoZoom()));
        items.add(UItem.asCheck(ID_DISABLE_VID_AUTOPLAY, SaragramStrings.get("disable_video_gif_autoplay")).setChecked(SaragramConfig.isDisableVideoGifAutoplay()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_v21_pro")));
        items.add(UItem.asCheck(ID_V21_SKIP_SILENCE, SaragramStrings.get("v21_skip_silence")).setChecked(SaragramConfig.isSkipSilenceEnabled()));
        items.add(UItem.asCheck(ID_V21_AUDIO_TIMESTAMPS, SaragramStrings.get("v21_audio_timestamps")).setChecked(SaragramConfig.isAudioTimestampsEnabled()));
        items.add(UItem.asCheck(ID_V21_EXTRACT_AUDIO, SaragramStrings.get("v21_extract_audio")).setChecked(SaragramConfig.isVideoToAudioEnabled()));
        items.add(UItem.asCheck(ID_V21_MEDIA_TO_GIF, SaragramStrings.get("v21_media_to_gif_sticker")).setChecked(SaragramConfig.isQuickGifStickerMakerEnabled()));
        items.add(UItem.asCheck(ID_V21_REVERSE_IMG, SaragramStrings.get("v21_reverse_img_search")).setChecked(SaragramConfig.isReverseImageSearchEnabled()));
        items.add(UItem.asCheck(ID_V21_MANUAL_COMPRESSOR, SaragramStrings.get("v21_manual_compressor")).setChecked(SaragramConfig.isManualMediaCompressorEnabled()));
        items.add(UItem.asCheck(ID_V21_ENHANCED_MINI_BAR, SaragramStrings.get("v21_enhanced_mini_bar")).setChecked(SaragramConfig.isEnhancedMiniAudioBarEnabled()));
        items.add(UItem.asCheck(ID_V21_MEDIA_PLAYLIST, SaragramStrings.get("v21_media_playlist")).setChecked(SaragramConfig.isChannelMusicPlaylistEnabled()));
        items.add(UItem.asCheck(ID_V21_QUICK_VOICE_TILE, SaragramStrings.get("v21_quick_voice_tile")).setChecked(SaragramConfig.isQuickVoiceTileEnabled()));
        items.add(UItem.asCheck(ID_V21_CHANNEL_SUBFOLDER, SaragramStrings.get("v21_channel_subfolder")).setChecked(SaragramConfig.isChannelSubfolderSaveEnabled()));

        items.add(UItem.asHeader(SaragramStrings.get("sec_v211_ultra")));
        items.add(UItem.asCheck(ID_V211_DL_DONE_BEEP, SaragramStrings.get("v211_dl_done_beep"))
                .setChecked(SaragramConfig.isDownloadCompleteBeepEnabled()));
        items.add(UItem.asCheck(ID_V211_VID_TO_AUDIO, SaragramStrings.get("v211_vid_to_audio"))
                .setChecked(SaragramConfig.isVideoToAudioExtractEnabled()));
        items.add(UItem.asButton(ID_V211_INDEP_PITCH, SaragramStrings.get("v211_indep_pitch"),
                SaragramConfig.isIndependentSpeedPitchEnabled() ? (SaragramConfig.getPlaybackPitchFactor() + "x") : "1.0x"));
        items.add(UItem.asCheck(ID_V211_CH_MUSIC_PLAYER, SaragramStrings.get("v211_ch_music_player"))
                .setChecked(SaragramConfig.isChannelMusicPlayerEnabled()));
        items.add(UItem.asButton(ID_V211_MEDIA_COMPRESS, SaragramStrings.get("v211_media_compress"),
                SaragramConfig.isSmartMediaCompressorEnabled() ? (SaragramConfig.getMediaCompressQuality() + "%") : SaragramStrings.get("proxy_mode_off")));
        items.add(UItem.asCheck(ID_V211_PHOTO_STICKER, SaragramStrings.get("v211_photo_sticker"))
                .setChecked(SaragramConfig.isPhotoToStickerMakerEnabled()));
        items.add(UItem.asCheck(ID_V211_VOICE_ROUND, SaragramStrings.get("v211_voice_round_conv"))
                .setChecked(SaragramConfig.isVoiceRoundConverterEnabled()));
        items.add(UItem.asButton(ID_V211_MIC_SOURCE, SaragramStrings.get("v211_mic_source"),
                SaragramMediaUltraTools.getMicSourceLabel(SaragramConfig.getVoiceMicSourceMode())));
        items.add(UItem.asCheck(ID_V211_VOICE_AUTOGAIN, SaragramStrings.get("v211_voice_autogain"))
                .setChecked(SaragramConfig.isVoiceAutoGainBoostEnabled()));
        items.add(UItem.asCheck(ID_V211_DL_QUEUE_WIFI, SaragramStrings.get("v211_dl_queue_wifi"))
                .setChecked(SaragramConfig.isNightWifiDownloadQueueEnabled()));
        if (SaragramConfig.isNightWifiDownloadQueueEnabled()) {
            items.add(UItem.asButton(ID_V211_DL_QUEUE_OPEN, SaragramStrings.get("v211_dl_queue_open")));
        }
        items.add(UItem.asCheck(ID_V211_MP3_TAG_EDIT, SaragramStrings.get("v211_mp3_tag_editor"))
                .setChecked(SaragramConfig.isMp3TagEditorEnabled()));
    }

    private String getAudioOutLabel() {
        switch (SaragramConfig.getVoiceOutputMode()) {
            case SaragramConfig.VOICE_OUT_SPEAKER:
                return SaragramStrings.get("vout_speaker");
            case SaragramConfig.VOICE_OUT_EARPIECE:
                return SaragramStrings.get("vout_earpiece");
            default:
                return SaragramStrings.get("vout_auto");
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_VOICE_QUALITY: {
                if (getParentActivity() == null) return;
                CharSequence[] opts = {
                        SaragramStrings.get("vq_standard"),
                        SaragramStrings.get("vq_hd"),
                        SaragramStrings.get("vq_studio"),
                        SaragramStrings.get("vq_ultra"),
                        SaragramStrings.get("vq_master"),
                        SaragramStrings.get("vq_max")
                };
                new AlertDialog.Builder(getParentActivity()).setTitle(SaragramStrings.get("voice_quality"))
                        .setItems(opts, (d, w) -> { SaragramConfig.setVoiceQualityMode(w); refresh(); }).show();
                return;
            }
            case ID_VOICE_CHANNELS: {
                if (getParentActivity() == null) return;
                CharSequence[] opts = {
                        SaragramStrings.get("vch_auto"),
                        SaragramStrings.get("vch_stereo"),
                        SaragramStrings.get("vch_mono")
                };
                new AlertDialog.Builder(getParentActivity()).setTitle(SaragramStrings.get("voice_channel_mode"))
                        .setItems(opts, (d, w) -> { SaragramConfig.setVoiceChannelMode(w); refresh(); }).show();
                return;
            }
            case ID_VOICE_SAMPLE_RATE: {
                if (getParentActivity() == null) return;
                CharSequence[] opts = {"48000 Hz (48 kHz)", "24000 Hz (24 kHz)", "16000 Hz (16 kHz)"};
                int[] vals = {48000, 24000, 16000};
                new AlertDialog.Builder(getParentActivity()).setTitle(SaragramStrings.get("voice_sample_rate"))
                        .setItems(opts, (d, w) -> { SaragramConfig.setVoiceSampleRate(vals[w]); refresh(); }).show();
                return;
            }
            case ID_CLEAN_MIC: SaragramConfig.setCleanMicSource(!SaragramConfig.isCleanMicSource()); refresh(); return;
            case ID_RNNOISE: SaragramConfig.setVoiceNoiseSuppression(!SaragramConfig.isVoiceNoiseSuppression()); refresh(); return;
            case ID_LEGACY_RECORDER: SaragramConfig.setUseLegacyVoiceRecorder(!SaragramConfig.isUseLegacyVoiceRecorder()); refresh(); return;
            case ID_VOICE_CHANGER: SaragramVoiceChanger.showPickerDialog(getParentActivity(), this, this::refresh); return;
            case ID_VOICE_CHANGER_MENU: SaragramConfig.setShowVoiceChangerInMenu(!SaragramConfig.isShowVoiceChangerInMenu()); refresh(); return;
            case ID_VOICE_TRIMMER: SaragramConfig.setVoiceTrimmerEnabled(!SaragramConfig.isVoiceTrimmerEnabled()); refresh(); return;
            case ID_VOICE_QUEUE_BEEPS: SaragramConfig.setVoiceQueueBeepsEnabled(!SaragramConfig.isVoiceQueueBeepsEnabled()); refresh(); return;
            case ID_SCREEN_OFF_REC: SaragramConfig.setScreenOffVoiceRecording(!SaragramConfig.isScreenOffVoiceRecording()); refresh(); return;
            case ID_VOICE_AB_LOOP: SaragramConfig.setVoiceAbLoopEnabled(!SaragramConfig.isVoiceAbLoopEnabled()); refresh(); return;
            case ID_VOICE_SKIP: {
                if (getParentActivity() == null) return;
                int[] steps = {5, 10, 15, 30};
                CharSequence[] opts = new CharSequence[steps.length];
                for (int i = 0; i < steps.length; i++) opts[i] = SaragramStrings.format("voice_skip_seconds_fmt", steps[i]);
                new AlertDialog.Builder(getParentActivity()).setTitle(SaragramStrings.get("voice_skip_step"))
                        .setItems(opts, (d, w) -> { SaragramConfig.setVoiceSkipSeconds(steps[w]); refresh(); }).show();
                return;
            }
            case ID_VOICE_SPEEDS: SaragramConfig.setExtendedVoiceSpeedsEnabled(!SaragramConfig.isExtendedVoiceSpeedsEnabled()); refresh(); return;
            case ID_PRECISION_SPEEDS: SaragramConfig.setPrecisionPlaybackSpeeds(!SaragramConfig.isPrecisionPlaybackSpeeds()); refresh(); return;
            case ID_VOICE_BOOST: SaragramConfig.setVoiceVolumeBoost(!SaragramConfig.isVoiceVolumeBoost()); refresh(); return;
            case ID_AUDIO_OUTPUT: {
                if (getParentActivity() == null) return;
                CharSequence[] opts = {
                        SaragramStrings.get("vout_auto"),
                        SaragramStrings.get("vout_speaker"),
                        SaragramStrings.get("vout_earpiece")
                };
                new AlertDialog.Builder(getParentActivity()).setTitle(SaragramStrings.get("voice_output_mode"))
                        .setItems(opts, (d, w) -> { SaragramConfig.setVoiceOutputMode(w); refresh(); }).show();
                return;
            }
            case ID_EQUALIZER: SaragramEqualizer.showEqualizerDialog(getParentActivity(), this, this::refresh); return;
            case ID_SLEEP_TIMER: SaragramSleepTimer.showPickerDialog(getParentActivity(), this, this::refresh); return;
            case ID_DISABLE_PROX: SaragramConfig.setDisableProximitySensor(!SaragramConfig.isDisableProximitySensor()); refresh(); return;
            case ID_DISABLE_NEXT_VOICE: SaragramConfig.setDisableNextVoiceAutoplay(!SaragramConfig.isDisableNextVoiceAutoplay()); refresh(); return;
            case ID_HEADSET_PAUSE: SaragramConfig.setHeadsetAutoPauseEnabled(!SaragramConfig.isHeadsetAutoPauseEnabled()); refresh(); return;
            case ID_SAVE_VOICE_DOWNLOADS: SaragramConfig.setShowSaveVoiceDownloads(!SaragramConfig.isShowSaveVoiceDownloads()); refresh(); return;
            case ID_EXPORT_VOICE_NAME: SaragramConfig.setExportVoiceCustomName(!SaragramConfig.isExportVoiceCustomName()); refresh(); return;
            case ID_REAR_ROUND: SaragramConfig.setRearCameraRoundVideo(!SaragramConfig.isRearCameraRoundVideo()); refresh(); return;
            case ID_DONT_PAUSE_MUSIC: SaragramConfig.setDontPauseMusicOnVideo(!SaragramConfig.isDontPauseMusicOnVideo()); refresh(); return;
            case ID_DL_BOOST: SaragramConfig.setDownloadSpeedBoostEnabled(!SaragramConfig.isDownloadSpeedBoostEnabled()); refresh(); return;
            case ID_UL_BOOST: SaragramConfig.setUploadSpeedBoostEnabled(!SaragramConfig.isUploadSpeedBoostEnabled()); refresh(); return;
            case ID_SHOW_PROGRESS_PCT: SaragramConfig.setShowProgressPercent(!SaragramConfig.isShowProgressPercent()); refresh(); return;
            case ID_SHOW_SPEED_METER: SaragramConfig.setShowTransferSpeed(!SaragramConfig.isShowTransferSpeed()); refresh(); return;
            case ID_SEND_HQ_PHOTOS:
                SharedConfig.photoHighQualityDefault = !SharedConfig.photoHighQualityDefault;
                ApplicationLoader.applicationContext
                        .getSharedPreferences("mainconfig", Activity.MODE_PRIVATE)
                        .edit()
                        .putBoolean("photoHighQualityDefault", SharedConfig.photoHighQualityDefault)
                        .apply();
                refresh();
                return;
            case ID_KEEP_FILENAME: SaragramConfig.setKeepOriginalFilename(!SaragramConfig.isKeepOriginalFilename()); refresh(); return;
            case ID_CUSTOM_DL_FOLDER: {
                try {
                    Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
                    startActivityForResult(i, REQ_DOWNLOAD_FOLDER);
                } catch (Exception ignore) {
                }
                return;
            }
            case ID_LOCAL_GIFS_ENABLED: SaragramConfig.setLocalGifsEnabled(!SaragramConfig.isLocalGifsEnabled()); refresh(); return;
            case ID_LOCAL_GIFS_EMOJI:
                SaragramConfig.setLocalGifsInEmojiEnabled(!SaragramConfig.isLocalGifsInEmojiEnabled());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);
                refresh();
                return;
            case ID_OPEN_LOCAL_GIFS: presentFragment(new SaragramLocalGifsActivity()); return;
            case ID_REMEMBER_VID_SPEED: SaragramConfig.setRememberVideoSpeed(!SaragramConfig.isRememberVideoSpeed()); refresh(); return;
            case ID_VID_GESTURES: SaragramConfig.setVideoSwipeGestures(!SaragramConfig.isVideoSwipeGestures()); refresh(); return;
            case ID_UNLIMITED_ZOOM: SaragramConfig.setUnlimitedPhotoZoom(!SaragramConfig.isUnlimitedPhotoZoom()); refresh(); return;
            case ID_DISABLE_VID_AUTOPLAY: SaragramConfig.setDisableVideoGifAutoplay(!SaragramConfig.isDisableVideoGifAutoplay()); refresh(); return;
            case ID_V21_SKIP_SILENCE: SaragramConfig.setSkipSilenceEnabled(!SaragramConfig.isSkipSilenceEnabled()); refresh(); return;
            case ID_V21_AUDIO_TIMESTAMPS: SaragramConfig.setAudioTimestampsEnabled(!SaragramConfig.isAudioTimestampsEnabled()); refresh(); return;
            case ID_V21_EXTRACT_AUDIO: SaragramConfig.setVideoToAudioEnabled(!SaragramConfig.isVideoToAudioEnabled()); refresh(); return;
            case ID_V21_MEDIA_TO_GIF: SaragramConfig.setQuickGifStickerMakerEnabled(!SaragramConfig.isQuickGifStickerMakerEnabled()); refresh(); return;
            case ID_V21_REVERSE_IMG: SaragramConfig.setReverseImageSearchEnabled(!SaragramConfig.isReverseImageSearchEnabled()); refresh(); return;
            case ID_V21_MANUAL_COMPRESSOR: SaragramConfig.setManualMediaCompressorEnabled(!SaragramConfig.isManualMediaCompressorEnabled()); refresh(); return;
            case ID_V21_ENHANCED_MINI_BAR: SaragramConfig.setEnhancedMiniAudioBarEnabled(!SaragramConfig.isEnhancedMiniAudioBarEnabled()); refresh(); return;
            case ID_V21_MEDIA_PLAYLIST: SaragramConfig.setChannelMusicPlaylistEnabled(!SaragramConfig.isChannelMusicPlaylistEnabled()); refresh(); return;
            case ID_V21_QUICK_VOICE_TILE: SaragramConfig.setQuickVoiceTileEnabled(!SaragramConfig.isQuickVoiceTileEnabled()); refresh(); return;
            case ID_V21_CHANNEL_SUBFOLDER: SaragramConfig.setChannelSubfolderSaveEnabled(!SaragramConfig.isChannelSubfolderSaveEnabled()); refresh(); return;
            case ID_V211_DL_DONE_BEEP: SaragramConfig.setDownloadCompleteBeepEnabled(!SaragramConfig.isDownloadCompleteBeepEnabled()); refresh(); return;
            case ID_V211_VID_TO_AUDIO: SaragramConfig.setVideoToAudioExtractEnabled(!SaragramConfig.isVideoToAudioExtractEnabled()); refresh(); return;
            case ID_V211_INDEP_PITCH: SaragramMediaUltraTools.showPitchControlDialog(getParentActivity(), this::refresh); return;
            case ID_V211_CH_MUSIC_PLAYER: SaragramConfig.setChannelMusicPlayerEnabled(!SaragramConfig.isChannelMusicPlayerEnabled()); refresh(); return;
            case ID_V211_MEDIA_COMPRESS: SaragramMediaUltraTools.showMediaCompressorSettingsDialog(getParentActivity(), this::refresh); return;
            case ID_V211_PHOTO_STICKER: SaragramConfig.setPhotoToStickerMakerEnabled(!SaragramConfig.isPhotoToStickerMakerEnabled()); refresh(); return;
            case ID_V211_VOICE_ROUND: SaragramConfig.setVoiceRoundConverterEnabled(!SaragramConfig.isVoiceRoundConverterEnabled()); refresh(); return;
            case ID_V211_MIC_SOURCE: SaragramMediaUltraTools.showMicSourcePickerDialog(getParentActivity(), this::refresh); return;
            case ID_V211_VOICE_AUTOGAIN: SaragramConfig.setVoiceAutoGainBoostEnabled(!SaragramConfig.isVoiceAutoGainBoostEnabled()); refresh(); return;
            case ID_V211_DL_QUEUE_WIFI: SaragramConfig.setNightWifiDownloadQueueEnabled(!SaragramConfig.isNightWifiDownloadQueueEnabled()); refresh(); return;
            case ID_V211_DL_QUEUE_OPEN: SaragramMediaUltraTools.showDownloadQueueDialog(getParentActivity()); return;
            case ID_V211_MP3_TAG_EDIT: SaragramConfig.setMp3TagEditorEnabled(!SaragramConfig.isMp3TagEditorEnabled()); refresh(); return;
            default: return;
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
        if (requestCode == REQ_DOWNLOAD_FOLDER && resultCode == Activity.RESULT_OK && data != null && data.getData() != null && getParentActivity() != null) {
            Uri tree = data.getData();
            try {
                getParentActivity().getContentResolver().takePersistableUriPermission(
                        tree, Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            } catch (Throwable ignore) {
            }
            String label = tree.getLastPathSegment();
            SaragramConfig.setCustomDownloadDir(tree.toString(), label != null ? label : "Custom");
            SaragramUi.showBulletinSafe(this, R.raw.contact_check, SaragramStrings.get("save"));
            refresh();
        }
    }
}
