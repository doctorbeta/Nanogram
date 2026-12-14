package org.telegram.saragram;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.SendMessagesHelper;

/**
 * Receiver for Feature #1 (Recurring Scheduled Messages). Sends the configured message and re-arms the next cycle.
 */
public class SaragramRecurringMsgReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null || !SaragramConfig.isRecurringScheduledEnabled()) {
            return;
        }
        int id = intent.getIntExtra("id", 0);
        int acc = intent.getIntExtra("acc", 0);
        long did = intent.getLongExtra("did", 0L);
        String text = intent.getStringExtra("text");
        int days = Math.max(1, intent.getIntExtra("days", 1));
        if (did == 0 || TextUtils.isEmpty(text)) {
            return;
        }
        AndroidUtilities.runOnUIThread(() -> {
            try {
                String expanded = SaragramChatProTools.expandTemplateVariables(text, acc, did);
                SendMessagesHelper.getInstance(acc).sendMessage(
                        SendMessagesHelper.SendMessageParams.of(expanded, did)
                );
            } catch (Throwable ignore) {
            }
        });
        long nextTrigger = System.currentTimeMillis() + days * 24L * 60L * 60L * 1000L;
        SaragramChatProTools.armRecurringAlarm(context, id, acc, did, text, days, nextTrigger);
    }
}
