package org.moi.googleads;

import android.app.Activity;
import android.content.res.Configuration;
import android.view.View;
import android.widget.FrameLayout;
import org.json.JSONException;
import org.json.JSONObject;
import org.moi.scheme.MoiView;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

/** One banner, owned by a keyed moi view. Only ready banners reserve a dock. */
public final class GoogleAds implements MoiView {
    private Activity activity;
    private FrameLayout frame;
    private Channel channel;
    private String unit;
    private long serial;
    private boolean closed, resumed, requested;

    @Override public View mount(Activity owner, Channel sink) {
        activity = owner;
        channel = sink;
        frame = new FrameLayout(owner);
        resize();
        channel.ready(false);
        return frame;
    }
    private void resize() {
        float density = frame.getResources().getDisplayMetrics().density;
        frame.setLayoutParams(new FrameLayout.LayoutParams(
            Math.round(320 * density), Math.round(50 * density)));
    }
    @Override public void configurationChanged(Configuration config) { resize(); }

    @Override public void update(String settings, boolean rtl) {
        try {
            JSONObject data = new JSONObject(settings);
            String next = data.getString("unit");
            long ticket = data.getLong("serial");
            if (next.trim().isEmpty()) { clear(); return; }
            if (!next.equals(unit)) {
                clear();
                unit = next;
                serial = ticket;
                requested = true;
            } else if (ticket > serial) {
                serial = ticket;
                if ("privacy".equals(data.getString("action"))) {
                    privacy();
                    return;
                }
                clear();
                requested = true;
            }
            start();
        } catch (JSONException ex) { fail("invalid-settings"); }
    }

    private void start() {
        if (closed || !resumed || !requested) return;
        requested = false;
        try { load(); }
        catch (RuntimeException ex) { fail("load-failed"); }
    }
    private void clear() {
        requested = false;
        channel.ready(false);
        frame.removeAllViews();
        release();
    }
    private void fail(String reason) {
        if (closed) return;
        clear();
        channel.emit("error", reason);
    }
    @Override public void close() {
        closed = true;
        resumed = false;
        clear();
        frame = null;
        activity = null;
    }

    private AdView banner;
    private ConsentInformation consent;
    private boolean checking, checked, formPending, initializing, initialized;

    @Override public void resume() {
        resumed = true;
        if (banner != null) banner.resume();
        start();
    }
    @Override public void pause() {
        resumed = false;
        if (banner != null) banner.pause();
    }

    private void privacy() {
        if (checking || !resumed || consent == null) {
            channel.emit("error", "privacy-unavailable");
            return;
        }
        clear();
        checking = true;
        UserMessagingPlatform.showPrivacyOptionsForm(activity, error -> {
            if (closed) return;
            checking = false;
            if (error != null) { fail("privacy-failed"); return; }
            consentResult();
        });
    }

    private void consentResult() {
        checked = true;
        boolean required = consent.getPrivacyOptionsRequirementStatus()
            == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED;
        channel.emit("privacy", required ? "required" : "not-required");
        if (!consent.canRequestAds()) { checked = false; fail("consent-required"); return; }
        requested = true;
        start();
    }

    private void load() {
        if (checking || initializing) { requested = true; return; }
        if (formPending) {
            formPending = false;
            checking = true;
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity, error -> {
                if (closed) return;
                checking = false;
                if (error != null) { fail("consent-form-failed"); return; }
                consentResult();
            });
            return;
        }
        if (!checked) {
            consent = UserMessagingPlatform.getConsentInformation(activity);
            checking = true;
            consent.requestConsentInfoUpdate(activity, new ConsentRequestParameters.Builder().build(),
                () -> {
                    if (closed) return;
                    checking = false;
                    formPending = requested = true;
                    start();
                }, error -> {
                    if (closed) return;
                    checking = false;
                    fail("consent-update-failed");
                });
            return;
        }
        if (!consent.canRequestAds()) { checked = false; fail("consent-required"); return; }
        if (!initialized) {
            initializing = true;
            MobileAds.initialize(activity.getApplicationContext(), status -> channel.onUi(() -> {
                initializing = false;
                initialized = requested = true;
                start();
            }));
            return;
        }
        AdView view = new AdView(activity);
        banner = view;
        view.setAdSize(AdSize.BANNER);
        view.setAdUnitId(unit);
        view.setAdListener(new AdListener() {
            @Override public void onAdLoaded() {
                if (banner != view) return;
                channel.ready(true);
                channel.emit("loaded", "");
            }
            @Override public void onAdImpression() {
                if (banner == view) channel.emit("impression", "");
            }
            @Override public void onAdClicked() {
                if (banner == view) channel.emit("clicked", "");
            }
            @Override public void onAdFailedToLoad(LoadAdError error) {
                if (banner == view) fail("banner-failed");
            }
        });
        frame.addView(view);
        view.loadAd(new AdRequest.Builder().build());
    }

    private void release() {
        AdView old = banner;
        banner = null;
        if (old != null) old.destroy();
    }
}
