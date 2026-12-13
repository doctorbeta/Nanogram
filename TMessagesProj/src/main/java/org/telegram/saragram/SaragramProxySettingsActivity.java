package org.telegram.saragram;

import android.content.Context;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;

import org.telegram.messenger.NotificationCenter;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.ProxyListActivity;

import java.util.ArrayList;

public class SaragramProxySettingsActivity extends UniversalFragment implements NotificationCenter.NotificationCenterDelegate {

    private static final int ID_PROXY_MODE = 1;
    private static final int ID_PROXY_STATUS = 2;
    private static final int ID_FIND_NOW = 3;
    private static final int ID_FETCH_TG_CHANNELS = 7;
    private static final int ID_DISABLE_NOW = 4;
    private static final int ID_USE_TG_CHANNELS = 8;
    private static final int ID_TG_CHANNELS_LIST = 9;
    private static final int ID_CUSTOM_SOURCE = 5;
    private static final int ID_OPEN_LIST = 6;
    private static final int ID_V21_PROXY_FAILOVER = 641;
    private static final int ID_V21_PROXY_BENCHMARK = 6411;
    private static final int ID_V21_DC_MONITOR = 649;
    private static final int ID_V21_DC_MONITOR_NOW = 6491;

    private String liveStatusOverride;
    private boolean destroyed;

    @Override
    public boolean onFragmentCreate() {
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.proxySettingsChanged);
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        destroyed = true;
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.proxySettingsChanged);
        super.onFragmentDestroy();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.proxySettingsChanged && listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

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
        return SaragramStrings.get("cat_proxy");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(SaragramStrings.get("sec_proxy_mode")));
        items.add(UItem.asButton(ID_PROXY_MODE, SaragramStrings.get("proxy_mode"), getProxyModeLabel()));
        String statusText = !TextUtils.isEmpty(liveStatusOverride)
                ? liveStatusOverride
                : SaragramProxyManager.getCurrentSummary();
        items.add(UItem.asButton(ID_PROXY_STATUS, SaragramStrings.get("proxy_status_label"), statusText));
        items.add(UItem.asShadow(SaragramStrings.get("proxy_info_footer")));

        items.add(UItem.asHeader(SaragramStrings.get("sec_proxy_actions")));
        items.add(UItem.asButton(ID_FIND_NOW, SaragramStrings.get("proxy_find_now")));
        items.add(UItem.asButton(ID_FETCH_TG_CHANNELS, SaragramStrings.get("proxy_fetch_tg_channels")));
        items.add(UItem.asButton(ID_DISABLE_NOW, SaragramStrings.get("proxy_disable_now")));
        items.add(UItem.asCheck(ID_USE_TG_CHANNELS, SaragramStrings.get("proxy_use_tg_channels"))
                .setChecked(SaragramConfig.isProxyUseTelegramChannels()));
        String channels = SaragramConfig.getProxyTelegramChannels();
        String chLabel = TextUtils.isEmpty(channels)
                ? SaragramStrings.get("proxy_custom_source_unset")
                : (channels.length() > 26 ? channels.substring(0, 23) + "..." : channels);
        items.add(UItem.asButton(ID_TG_CHANNELS_LIST, SaragramStrings.get("proxy_tg_channels_list"), chLabel));
        String customUrl = SaragramConfig.getCustomProxySourceUrl();
        String customLabel = TextUtils.isEmpty(customUrl)
                ? SaragramStrings.get("proxy_custom_source_unset")
                : (customUrl.length() > 28 ? customUrl.substring(0, 25) + "..." : customUrl);
        items.add(UItem.asButton(ID_CUSTOM_SOURCE, SaragramStrings.get("proxy_custom_source"), customLabel));
        items.add(UItem.asButton(ID_OPEN_LIST, SaragramStrings.get("proxy_open_list")));

        items.add(UItem.asHeader(SaragramStrings.get("sec_v21_pro")));
        items.add(UItem.asCheck(ID_V21_PROXY_FAILOVER, SaragramStrings.get("v21_proxy_auto_failover"))
                .setChecked(SaragramConfig.isProxyAutoFailoverEnabled()));
        items.add(UItem.asButton(ID_V21_PROXY_BENCHMARK, SaragramStrings.get("v21_proxy_benchmark_now")));
        items.add(UItem.asCheck(ID_V21_DC_MONITOR, SaragramStrings.get("v21_dc_latency_monitor"))
                .setChecked(SaragramConfig.isDcLatencyMonitorEnabled()));
        items.add(UItem.asButton(ID_V21_DC_MONITOR_NOW, SaragramStrings.get("v21_dc_monitor_now")));
        items.add(UItem.asShadow(SaragramStrings.get("proxy_sources_info")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_PROXY_MODE:
                showProxyModeDialog();
                return;
            case ID_PROXY_STATUS:
            case ID_FIND_NOW:
                triggerManualScan();
                return;
            case ID_FETCH_TG_CHANNELS:
                triggerChannelScan();
                return;
            case ID_DISABLE_NOW:
                liveStatusOverride = null;
                SaragramProxyManager.disableProxy();
                listView.adapter.update(true);
                return;
            case ID_USE_TG_CHANNELS:
                SaragramConfig.setProxyUseTelegramChannels(!SaragramConfig.isProxyUseTelegramChannels());
                listView.adapter.update(true);
                return;
            case ID_TG_CHANNELS_LIST:
                showTelegramChannelsDialog();
                return;
            case ID_CUSTOM_SOURCE:
                showCustomSourceDialog();
                return;
            case ID_OPEN_LIST:
                presentFragment(new ProxyListActivity());
                return;
            case ID_V21_PROXY_FAILOVER:
                SaragramConfig.setProxyAutoFailoverEnabled(!SaragramConfig.isProxyAutoFailoverEnabled());
                listView.adapter.update(true);
                return;
            case ID_V21_PROXY_BENCHMARK:
                SaragramNetworkProTools.runLiveProxyBenchmark(getParentActivity(), this);
                return;
            case ID_V21_DC_MONITOR:
                SaragramConfig.setDcLatencyMonitorEnabled(!SaragramConfig.isDcLatencyMonitorEnabled());
                listView.adapter.update(true);
                return;
            case ID_V21_DC_MONITOR_NOW:
                SaragramNetworkProTools.showDatacenterMonitorDialog(getParentActivity(), this, currentAccount);
                return;
            default:
                return;
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private String getProxyModeLabel() {
        switch (SaragramConfig.getProxyMode()) {
            case SaragramConfig.PROXY_MODE_ALWAYS:
                return SaragramStrings.get("proxy_mode_always");
            case SaragramConfig.PROXY_MODE_OFF:
                return SaragramStrings.get("proxy_mode_off");
            default:
                return SaragramStrings.get("proxy_mode_smart");
        }
    }

    private void triggerManualScan() {
        SaragramProxyManager.findAndConnectBestProxy(currentAccount, true, (statusMessage, finished, connected) -> {
            if (destroyed) {
                return;
            }
            liveStatusOverride = finished && connected ? null : statusMessage;
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
    }

    private void triggerChannelScan() {
        SaragramProxyManager.fetchFromTelegramChannelsNow(currentAccount, (statusMessage, finished, connected) -> {
            if (destroyed) {
                return;
            }
            liveStatusOverride = finished && connected ? null : statusMessage;
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
    }

    private void showProxyModeDialog() {
        if (getParentActivity() == null) {
            return;
        }
        CharSequence[] choices = new CharSequence[]{
                SaragramStrings.get("proxy_mode_smart"),
                SaragramStrings.get("proxy_mode_always"),
                SaragramStrings.get("proxy_mode_off")
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(SaragramStrings.get("proxy_mode"));
        builder.setItems(choices, (dialog, which) -> {
            SaragramConfig.setProxyMode(which);
            liveStatusOverride = null;
            if (which == SaragramConfig.PROXY_MODE_OFF) {
                SaragramProxyManager.disableProxy();
            } else if (which == SaragramConfig.PROXY_MODE_ALWAYS) {
                triggerManualScan();
            }
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private void showTelegramChannelsDialog() {
        if (getParentActivity() == null) {
            return;
        }
        Context context = getParentActivity();
        FrameLayout container = new FrameLayout(context);
        EditText input = new EditText(context);
        SaragramUi.styleEditText(input, null);
        input.setSingleLine(false);
        input.setMaxLines(4);
        input.setHint(SaragramStrings.get("proxy_tg_channels_hint"));
        input.setText(SaragramConfig.getProxyTelegramChannels());
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        container.addView(input, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT,
                LayoutHelper.WRAP_CONTENT,
                0,
                24, 8, 24, 0
        ));

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("proxy_tg_channels_list"));
        builder.setView(container);
        builder.setPositiveButton(SaragramStrings.get("save"), (dialog, which) -> {
            SaragramConfig.setProxyTelegramChannels(input.getText() != null ? input.getText().toString() : "");
            listView.adapter.update(true);
        });
        builder.setNeutralButton(SaragramStrings.get("reset_default"), (dialog, which) -> {
            SaragramConfig.setProxyTelegramChannels(SaragramConfig.DEFAULT_PROXY_TG_CHANNELS);
            listView.adapter.update(true);
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        showDialog(builder.create());
    }

    private void showCustomSourceDialog() {
        if (getParentActivity() == null) {
            return;
        }
        Context context = getParentActivity();
        FrameLayout container = new FrameLayout(context);
        EditText input = new EditText(context);
        SaragramUi.styleEditText(input, null);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setHint(SaragramStrings.get("proxy_custom_source_hint"));
        input.setText(SaragramConfig.getCustomProxySourceUrl());
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        container.addView(input, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT,
                LayoutHelper.WRAP_CONTENT,
                0,
                24, 8, 24, 0
        ));

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("proxy_custom_source"));
        builder.setView(container);
        builder.setPositiveButton(SaragramStrings.get("save"), (dialog, which) -> {
            SaragramConfig.setCustomProxySourceUrl(input.getText() != null ? input.getText().toString() : "");
            listView.adapter.update(true);
        });
        builder.setNeutralButton(SaragramStrings.get("clear"), (dialog, which) -> {
            SaragramConfig.setCustomProxySourceUrl("");
            listView.adapter.update(true);
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        showDialog(builder.create());
    }
}
