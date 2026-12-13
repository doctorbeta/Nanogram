package org.telegram.saragram;

import android.annotation.TargetApi;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import org.telegram.ui.LaunchActivity;

/**
 * Feature #20: Quick Settings Tile to open Saragram straight into Saved Messages for quick voice note capture.
 */
@TargetApi(Build.VERSION_CODES.N)
public class SaragramQuickVoiceTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        Tile tile = getQsTile();
        if (tile != null) {
            tile.setLabel(SaragramStrings.isPersian() ? "ویس سریع ساراگرام" : "Saragram Voice Note");
            tile.setState(SaragramConfig.isQuickVoiceTileEnabled() ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            tile.updateTile();
        }
    }

    @Override
    public void onClick() {
        super.onClick();
        try {
            Intent intent = new Intent(this, LaunchActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra("saragram_quick_voice_note", true);
            startActivityAndCollapse(intent);
        } catch (Throwable ignore) {
        }
    }
}
