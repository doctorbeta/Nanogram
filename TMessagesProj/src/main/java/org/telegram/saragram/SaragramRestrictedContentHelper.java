package org.telegram.saragram;

import android.content.Context;
import android.text.TextUtils;
import android.widget.Toast;

import org.telegram.messenger.AccountInstance;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.tgnet.TLRPC;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Opt-in (default OFF) helper enabling copy, save, screenshot, and local-copy re-sending
 * for messages in chats/channels with client-side content-saving restrictions (noforwards).
 */
public final class SaragramRestrictedContentHelper {

    private SaragramRestrictedContentHelper() {
    }

    public static boolean isMessageNoForwardsEffective(MessageObject msg) {
        if (SaragramConfig.isAllowRestrictedContent()) {
            return false;
        }
        return msg != null && msg.messageOwner != null && msg.messageOwner.noforwards;
    }

    public static boolean isMessageRestrictedRaw(int account, MessageObject msg) {
        if (msg == null || msg.messageOwner == null) {
            return false;
        }
        if (msg.messageOwner.noforwards) {
            return true;
        }
        return MessagesController.getInstance(account).isPeerNoForwardsRaw(msg.getDialogId());
    }

    public static boolean containsRestrictedMessage(int account, List<MessageObject> messages) {
        if (messages == null || messages.isEmpty()) {
            return false;
        }
        for (int i = 0; i < messages.size(); i++) {
            if (isMessageRestrictedRaw(account, messages.get(i))) {
                return true;
            }
        }
        return false;
    }

    public static int sendLocalCopies(
            SendMessagesHelper helper,
            int account,
            ArrayList<MessageObject> messages,
            long peer,
            boolean hideCaption,
            boolean notify,
            int scheduleDate,
            MessageObject replyToTopMsg
    ) {
        if (helper == null || messages == null || messages.isEmpty() || peer == 0) {
            return 0;
        }
        AccountInstance accountInstance = AccountInstance.getInstance(account);
        FileLoader fileLoader = FileLoader.getInstance(account);
        int sentCount = 0;
        int pendingDownloads = 0;

        for (int i = 0; i < messages.size(); i++) {
            MessageObject msg = messages.get(i);
            if (msg == null || msg.messageOwner == null) {
                continue;
            }
            String rawText = msg.messageOwner.message != null ? msg.messageOwner.message : "";
            String caption = hideCaption ? null : (TextUtils.isEmpty(rawText) ? null : rawText);
            ArrayList<TLRPC.MessageEntity> entities = null;
            if (!hideCaption && msg.messageOwner.entities != null && !msg.messageOwner.entities.isEmpty()) {
                entities = new ArrayList<>(msg.messageOwner.entities);
            }

            if (msg.isPhoto()) {
                File photoFile = resolvePhotoFile(fileLoader, msg);
                if (photoFile != null && photoFile.exists() && photoFile.length() > 0) {
                    SendMessagesHelper.prepareSendingPhoto(
                            accountInstance,
                            photoFile.getAbsolutePath(),
                            null,
                            peer,
                            null,
                            replyToTopMsg,
                            null,
                            caption,
                            entities,
                            null,
                            null,
                            0,
                            null,
                            notify,
                            scheduleDate,
                            0,
                            null
                    );
                    sentCount++;
                } else {
                    TLRPC.PhotoSize size = FileLoader.getClosestPhotoSizeWithSize(msg.photoThumbs, AndroidUtilities.getPhotoSize());
                    if (size != null) {
                        fileLoader.loadFile(ImageLocation.getForObject(size, msg.photoThumbsObject), msg, null, FileLoader.PRIORITY_HIGH, 1);
                    }
                    pendingDownloads++;
                }
            } else if (msg.getDocument() != null) {
                TLRPC.Document doc = msg.getDocument();
                File docFile = resolveDocumentFile(fileLoader, msg, doc);
                if (docFile != null && docFile.exists() && docFile.length() > 0) {
                    if (msg.isVideo() && !msg.isRoundVideo() && !msg.isGif()) {
                        SendMessagesHelper.prepareSendingVideo(
                                accountInstance,
                                docFile.getAbsolutePath(),
                                null,
                                null,
                                null,
                                peer,
                                null,
                                replyToTopMsg,
                                null,
                                null,
                                entities,
                                0,
                                null,
                                notify,
                                scheduleDate,
                                0,
                                false,
                                false,
                                caption,
                                null,
                                0,
                                0
                        );
                    } else {
                        String mime = !TextUtils.isEmpty(doc.mime_type) ? doc.mime_type : "application/octet-stream";
                        SendMessagesHelper.prepareSendingDocument(
                                accountInstance,
                                docFile.getAbsolutePath(),
                                docFile.getAbsolutePath(),
                                null,
                                caption,
                                mime,
                                peer,
                                null,
                                replyToTopMsg,
                                null,
                                null,
                                null,
                                notify,
                                scheduleDate,
                                null,
                                null,
                                false
                        );
                    }
                    sentCount++;
                } else {
                    fileLoader.loadFile(doc, msg, FileLoader.PRIORITY_HIGH, 0);
                    pendingDownloads++;
                }
            } else if (!TextUtils.isEmpty(rawText)) {
                ArrayList<TLRPC.MessageEntity> textEntities = msg.messageOwner.entities != null && !msg.messageOwner.entities.isEmpty()
                        ? new ArrayList<>(msg.messageOwner.entities)
                        : null;
                helper.sendMessage(SendMessagesHelper.SendMessageParams.of(
                        rawText,
                        peer,
                        null,
                        replyToTopMsg,
                        null,
                        true,
                        textEntities,
                        null,
                        null,
                        notify,
                        scheduleDate,
                        0,
                        null,
                        false
                ));
                sentCount++;
            }
        }

        if (pendingDownloads > 0) {
            final String notice = SaragramStrings.get("restricted_media_downloading");
            AndroidUtilities.runOnUIThread(() -> {
                Context ctx = ApplicationLoader.applicationContext;
                if (ctx != null) {
                    SaragramUi.showToastSafe(ctx, notice, android.widget.Toast.LENGTH_LONG);
                }
                SaragramAccessibility.announce(notice);
            });
        }
        return sentCount;
    }

    private static File resolvePhotoFile(FileLoader fileLoader, MessageObject msg) {
        if (!TextUtils.isEmpty(msg.messageOwner.attachPath)) {
            File f = new File(msg.messageOwner.attachPath);
            if (f.exists() && f.length() > 0) {
                return f;
            }
        }
        File byMsg = fileLoader.getPathToMessage(msg.messageOwner);
        if (byMsg != null && byMsg.exists() && byMsg.length() > 0) {
            return byMsg;
        }
        TLRPC.PhotoSize size = FileLoader.getClosestPhotoSizeWithSize(msg.photoThumbs, AndroidUtilities.getPhotoSize());
        if (size != null) {
            File bySize = fileLoader.getPathToAttach(size, true);
            if (bySize != null && bySize.exists() && bySize.length() > 0) {
                return bySize;
            }
        }
        return null;
    }

    private static File resolveDocumentFile(FileLoader fileLoader, MessageObject msg, TLRPC.Document doc) {
        if (!TextUtils.isEmpty(msg.messageOwner.attachPath)) {
            File f = new File(msg.messageOwner.attachPath);
            if (f.exists() && f.length() > 0) {
                return f;
            }
        }
        File byMsg = fileLoader.getPathToMessage(msg.messageOwner);
        if (byMsg != null && byMsg.exists() && byMsg.length() > 0) {
            return byMsg;
        }
        File byDoc = fileLoader.getPathToAttach(doc, true);
        if (byDoc != null && byDoc.exists() && byDoc.length() > 0) {
            return byDoc;
        }
        return null;
    }
}
