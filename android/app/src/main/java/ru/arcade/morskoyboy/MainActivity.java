package ru.arcade.morskoyboy;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.getcapacitor.BridgeActivity;
import com.yandex.mobile.ads.banner.BannerAdEventListener;
import com.yandex.mobile.ads.banner.BannerAdSize;
import com.yandex.mobile.ads.banner.BannerAdView;
import com.yandex.mobile.ads.common.AdError;
import com.yandex.mobile.ads.common.AdRequest;
import com.yandex.mobile.ads.common.AdRequestConfiguration;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;
import com.yandex.mobile.ads.common.MobileAds;
import com.yandex.mobile.ads.rewarded.Reward;
import com.yandex.mobile.ads.rewarded.RewardedAd;
import com.yandex.mobile.ads.rewarded.RewardedAdEventListener;
import com.yandex.mobile.ads.rewarded.RewardedAdLoadListener;
import com.yandex.mobile.ads.rewarded.RewardedAdLoader;

public class MainActivity extends BridgeActivity {
    private static final String TAG = "PeriscopeAds";
    private static final String BANNER_AD_UNIT_ID = "demo-banner-yandex";
    private static final String REWARDED_AD_UNIT_ID = "demo-rewarded-yandex";

    private BannerAdView bannerAdView;
    private RewardedAdLoader rewardedAdLoader;
    private RewardedAd rewardedAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        hideSystemUI();

        try {
            WebView webView = getBridge().getWebView();
            if (webView != null) {
                webView.addJavascriptInterface(new YandexAdsBridge(), "YandexAdsNative");
            }
            MobileAds.initialize(this, () -> runOnUiThread(() -> {
                try {
                    setupBanner();
                    setupRewardedLoader();
                } catch (Throwable t) {
                    Log.e(TAG, "Ads setup error", t);
                }
            }));
        } catch (Throwable t) {
            Log.e(TAG, "MobileAds init error", t);
        }
    }

    private void setupBanner() {
        bannerAdView = new BannerAdView(this);
        bannerAdView.setAdUnitId(BANNER_AD_UNIT_ID);
        bannerAdView.setAdSize(BannerAdSize.fixedSize(this, 320, 50));

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        params.bottomMargin = (int) (8 * getResources().getDisplayMetrics().density);
        bannerAdView.setLayoutParams(params);
        bannerAdView.setVisibility(View.VISIBLE);

        bannerAdView.setBannerAdEventListener(new BannerAdEventListener() {
            @Override public void onAdLoaded() {
                runOnUiThread(() -> {
                    if (getBridge() != null && getBridge().getWebView() != null) {
                        getBridge().getWebView().evaluateJavascript(
                                "if(window.onYandexBannerLoaded) window.onYandexBannerLoaded();", null);
                    }
                });
            }
            @Override public void onAdFailedToLoad(@NonNull AdRequestError error) {
                Log.w(TAG, "Banner failed: " + error.getDescription());
            }
            @Override public void onAdClicked() {}
            @Override public void onLeftApplication() {}
            @Override public void onReturnedToApplication() {}
            @Override public void onImpression(@Nullable ImpressionData impressionData) {}
        });

        ViewGroup rootView = findViewById(android.R.id.content);
        if (rootView != null) {
            rootView.addView(bannerAdView);
            bannerAdView.loadAd(new AdRequest.Builder().build());
        }
    }

    private void setupRewardedLoader() {
        rewardedAdLoader = new RewardedAdLoader(this);
        rewardedAdLoader.setAdLoadListener(new RewardedAdLoadListener() {
            @Override public void onAdLoaded(@NonNull RewardedAd ad) { rewardedAd = ad; }
            @Override public void onAdFailedToLoad(@NonNull AdRequestError error) { rewardedAd = null; }
        });
        loadRewarded();
    }

    private void loadRewarded() {
        if (rewardedAdLoader != null) {
            rewardedAdLoader.loadAd(new AdRequestConfiguration.Builder(REWARDED_AD_UNIT_ID).build());
        }
    }

    public class YandexAdsBridge {
        @JavascriptInterface
        public void setBannerVisible(boolean visible) {
            runOnUiThread(() -> {
                if (bannerAdView != null) {
                    bannerAdView.setVisibility(visible ? View.VISIBLE : View.GONE);
                }
            });
        }

        @JavascriptInterface
        public void showRewarded() {
            runOnUiThread(() -> {
                if (rewardedAd != null) {
                    rewardedAd.setAdEventListener(new RewardedAdEventListener() {
                        @Override public void onAdShown() {}
                        @Override public void onAdFailedToShow(@NonNull AdError error) {
                            rewardedAd = null;
                            loadRewarded();
                        }
                        @Override public void onAdDismissed() {
                            rewardedAd = null;
                            loadRewarded();
                            hideSystemUI();
                        }
                        @Override public void onAdClicked() {}
                        @Override public void onAdImpression(@Nullable ImpressionData data) {}
                        @Override public void onRewarded(@NonNull Reward reward) {
                            if (getBridge() != null && getBridge().getWebView() != null) {
                                getBridge().getWebView().evaluateJavascript(
                                        "if(window.onYandexRewardEarned) window.onYandexRewardEarned();", null);
                            }
                        }
                    });
                    rewardedAd.show(MainActivity.this);
                } else {
                    if (getBridge() != null && getBridge().getWebView() != null) {
                        getBridge().getWebView().evaluateJavascript(
                                "if(window.onYandexRewardFallback) window.onYandexRewardFallback();", null);
                    }
                    loadRewarded();
                }
            });
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUI();
    }

    private void hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
            );
        }
    }
}
