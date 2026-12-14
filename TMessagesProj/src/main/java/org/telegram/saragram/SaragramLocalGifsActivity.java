package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Local Unlimited Favorite GIFs Vault screen with live visual previews, phone-storage GIF/MP4 importer,
 * and 1-tap Cloud GIF copier. When opened from a chat (targetDialogId != 0), tapping any GIF sends it immediately.
 */
public class SaragramLocalGifsActivity extends BaseFragment {

    private static final int REQ_IMPORT_GIF = 7621;
    private static final int TYPE_ACTION = 0;
    private static final int TYPE_HEADER = 1;
    private static final int TYPE_GIF = 2;
    private static final int TYPE_EMPTY = 3;

    private final long targetDialogId;
    private List<SaragramLocalGifsManager.LocalGif> current = new ArrayList<>();
    private RecyclerListView listView;
    private GifAdapter adapter;

    public SaragramLocalGifsActivity() {
        this(0L);
    }

    public SaragramLocalGifsActivity(long targetDialogId) {
        this.targetDialogId = targetDialogId;
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(SaragramStrings.get("local_gifs_title"));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        listView.setVerticalScrollBarEnabled(false);
        adapter = new GifAdapter(context);
        listView.setAdapter(adapter);
        root.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        fragmentView = root;
        refresh();
        return fragmentView;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        current = SaragramLocalGifsManager.getAll();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void openImportPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/gif", "video/mp4"});
            startActivityForResult(intent, REQ_IMPORT_GIF);
        } catch (Throwable ignore) {
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
        if (requestCode == REQ_IMPORT_GIF && resultCode == Activity.RESULT_OK && data != null && data.getData() != null && getParentActivity() != null) {
            SaragramLocalGifsManager.importFromUri(getParentActivity(), this, data.getData(), this::refresh);
        }
    }

    private void confirmDelete(SaragramLocalGifsManager.LocalGif g) {
        if (!SaragramUi.isActivityUsable(getParentActivity()) || g == null) {
            return;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("local_gifs_remove_title"));
        b.setMessage(g.label);
        b.setPositiveButton(SaragramStrings.get("clear"), (d, w) -> {
            SaragramLocalGifsManager.remove(g.id);
            refresh();
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(getParentActivity(), this, b);
    }

    private void onGifSelected(SaragramLocalGifsManager.LocalGif g) {
        if (g == null) return;
        if (targetDialogId != 0) {
            SaragramLocalGifsManager.sendToDialog(currentAccount, targetDialogId, g, this);
            SaragramUi.showBulletinSafe(this, R.raw.contact_check, SaragramStrings.get("local_gifs_sent"));
            finishFragment();
        } else {
            confirmDelete(g);
        }
    }

    private class GifAdapter extends RecyclerListView.SelectionAdapter {
        private final Context context;

        GifAdapter(Context context) {
            this.context = context;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int t = holder.getItemViewType();
            return t == TYPE_ACTION || t == TYPE_GIF;
        }

        @Override
        public int getItemCount() {
            if (current.isEmpty()) {
                return 3; // import, copy cloud, empty
            }
            return 3 + current.size(); // import, copy cloud, header, gifs...
        }

        @Override
        public int getItemViewType(int position) {
            if (position == 0 || position == 1) return TYPE_ACTION;
            if (current.isEmpty()) return TYPE_EMPTY;
            if (position == 2) return TYPE_HEADER;
            return TYPE_GIF;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == TYPE_ACTION) {
                TextView tv = new TextView(context);
                tv.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4));
                tv.setTypeface(AndroidUtilities.bold());
                tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
                tv.setGravity((LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT) | Gravity.CENTER_VERTICAL);
                tv.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(14), AndroidUtilities.dp(20), AndroidUtilities.dp(14));
                tv.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                return new RecyclerListView.Holder(tv);
            }
            if (viewType == TYPE_HEADER || viewType == TYPE_EMPTY) {
                TextView tv = new TextView(context);
                tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText4));
                tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, viewType == TYPE_HEADER ? 13.5f : 14.5f);
                if (viewType == TYPE_HEADER) tv.setTypeface(AndroidUtilities.bold());
                tv.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
                tv.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(14), AndroidUtilities.dp(20), AndroidUtilities.dp(8));
                tv.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                return new RecyclerListView.Holder(tv);
            }
            GifRowView row = new GifRowView(context);
            row.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return new RecyclerListView.Holder(row);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            int type = holder.getItemViewType();
            if (type == TYPE_ACTION) {
                TextView tv = (TextView) holder.itemView;
                if (position == 0) {
                    tv.setText(SaragramStrings.get("local_gifs_import_gallery"));
                    tv.setOnClickListener(v -> openImportPicker());
                } else {
                    tv.setText(SaragramStrings.get("local_gifs_copy_cloud"));
                    tv.setOnClickListener(v -> SaragramLocalGifsManager.copyCloudGifs(getParentActivity(), SaragramLocalGifsActivity.this, currentAccount, SaragramLocalGifsActivity.this::refresh));
                }
                return;
            }
            if (type == TYPE_EMPTY) {
                ((TextView) holder.itemView).setText(SaragramStrings.get("local_gifs_empty"));
                return;
            }
            if (type == TYPE_HEADER) {
                ((TextView) holder.itemView).setText(SaragramStrings.format("local_gifs_count_fmt", current.size()));
                return;
            }
            int idx = position - 3;
            if (idx < 0 || idx >= current.size()) return;
            SaragramLocalGifsManager.LocalGif g = current.get(idx);
            GifRowView row = (GifRowView) holder.itemView;
            row.bind(g, targetDialogId != 0);
            row.setOnClickListener(v -> onGifSelected(g));
            row.setOnLongClickListener(v -> {
                confirmDelete(g);
                return true;
            });
            row.deleteButton.setOnClickListener(v -> confirmDelete(g));
        }
    }

    private static class GifRowView extends LinearLayout {
        final ImageView preview;
        final TextView titleView;
        final TextView subtitleView;
        final TextView deleteButton;
        private String boundPath;

        GifRowView(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));

            preview = new ImageView(context);
            preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
            preview.setClipToOutline(true);
            GradientDrawable phBg = new GradientDrawable();
            phBg.setCornerRadius(AndroidUtilities.dp(10));
            phBg.setColor(Theme.getColor(Theme.key_windowBackgroundGray));
            preview.setBackground(phBg);
            preview.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

            LinearLayout textCol = new LinearLayout(context);
            textCol.setOrientation(VERTICAL);
            textCol.setPadding(AndroidUtilities.dp(12), 0, AndroidUtilities.dp(12), 0);

            titleView = new TextView(context);
            titleView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
            titleView.setTypeface(AndroidUtilities.bold());
            titleView.setMaxLines(2);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            titleView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);

            subtitleView = new TextView(context);
            subtitleView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
            subtitleView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
            textCol.addView(titleView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            textCol.addView(subtitleView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

            deleteButton = new TextView(context);
            deleteButton.setText(SaragramStrings.isPersian() ? "حذف" : "Delete");
            deleteButton.setTextColor(Theme.getColor(Theme.key_text_RedRegular));
            deleteButton.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f);
            deleteButton.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8));

            LayoutParams thumbLp = new LayoutParams(AndroidUtilities.dp(74), AndroidUtilities.dp(74));
            LayoutParams textLp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            LayoutParams delLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);

            if (LocaleController.isRTL) {
                addView(deleteButton, delLp);
                addView(textCol, textLp);
                addView(preview, thumbLp);
            } else {
                addView(preview, thumbLp);
                addView(textCol, textLp);
                addView(deleteButton, delLp);
            }
        }

        void bind(SaragramLocalGifsManager.LocalGif g, boolean canSend) {
            boundPath = g.filePath;
            titleView.setText(g.label);
            String date = SaragramConfig.isJalaliEnabled() ? JalaliCalendar.formatDayMonth(g.savedAt) : "";
            String ext = g.filePath.toLowerCase(Locale.US).endsWith(".gif") ? "GIF" : "MP4 GIF";
            String actionHint = canSend
                    ? (SaragramStrings.isPersian() ? "برای ارسال لمس کنید" : "Tap to send")
                    : (SaragramStrings.isPersian() ? "پیش‌نمایش ذخیره محلی" : "Saved locally");
            subtitleView.setText(TextUtils.isEmpty(date) ? (ext + " · " + actionHint) : (ext + " · " + date + " · " + actionHint));
            setContentDescription(g.label + "، " + subtitleView.getText());
            deleteButton.setContentDescription((SaragramStrings.isPersian() ? "حذف گیف " : "Delete GIF ") + g.label);

            preview.setImageDrawable(null);
            boolean isAnimatedGifFile = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    && g.filePath.toLowerCase(Locale.US).endsWith(".gif");

            if (isAnimatedGifFile) {
                final String targetPath = g.filePath;
                Utilities.globalQueue.postRunnable(() -> {
                    Drawable anim = null;
                    try {
                        ImageDecoder.Source src = ImageDecoder.createSource(new File(targetPath));
                        anim = ImageDecoder.decodeDrawable(src, (decoder, info, source) -> {
                            int max = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
                            if (max > 220) {
                                decoder.setTargetSampleSize(Math.max(1, max / 220));
                            }
                        });
                    } catch (Throwable ignore) {
                    }
                    final Drawable finalDrawable = anim;
                    AndroidUtilities.runOnUIThread(() -> {
                        if (!TextUtils.equals(boundPath, targetPath)) return;
                        if (finalDrawable != null) {
                            preview.setImageDrawable(finalDrawable);
                            if (finalDrawable instanceof AnimatedImageDrawable) {
                                ((AnimatedImageDrawable) finalDrawable).start();
                            }
                        } else {
                            loadBitmapThumb(g);
                        }
                    });
                });
            } else {
                loadBitmapThumb(g);
            }
        }

        private void loadBitmapThumb(SaragramLocalGifsManager.LocalGif g) {
            final String targetPath = g.filePath;
            Bitmap cached = SaragramLocalGifsManager.getCachedThumb(targetPath);
            if (cached != null && !cached.isRecycled()) {
                preview.setImageBitmap(cached);
                return;
            }
            SaragramLocalGifsManager.loadThumbnailAsync(g, bmp -> {
                if (TextUtils.equals(boundPath, targetPath) && bmp != null && !bmp.isRecycled()) {
                    preview.setImageBitmap(bmp);
                }
            });
        }
    }
}
