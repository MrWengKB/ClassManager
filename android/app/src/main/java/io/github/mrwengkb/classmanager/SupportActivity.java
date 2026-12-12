package io.github.mrwengkb.classmanager;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

/**
 * "Watch an ad to support the developer".
 * The website opens this screen with intent://support#Intent;scheme=classmanager;...
 * It loads one rewarded ad, shows it, and closes, which returns to the app.
 */
public class SupportActivity extends ComponentActivity {
    private boolean rewarded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Android 15+ draws apps edge-to-edge; do the same on older versions and
        // keep the content clear of the status and navigation bars.
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        LinearLayout view = loadingView();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        setContentView(view);

        MobileAds.setRequestConfiguration(new RequestConfiguration.Builder()
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                .build());
        MobileAds.initialize(this, status -> loadAd());
    }

    private LinearLayout loadingView() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(getColor(R.color.background));
        box.addView(new ProgressBar(this));
        TextView text = new TextView(this);
        text.setText(R.string.ad_loading);
        text.setTextColor(getColor(R.color.theme));
        text.setTextSize(16);
        text.setPadding(0, 32, 0, 0);
        box.addView(text);
        return box;
    }

    private void loadAd() {
        RewardedAd.load(this, getString(R.string.admob_rewarded_unit), new AdRequest.Builder().build(),
                new RewardedAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull RewardedAd ad) {
                        if (isFinishing()) return;
                        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() { done(); }

                            @Override
                            public void onAdFailedToShowFullScreenContent(@NonNull AdError e) { fail(); }
                        });
                        ad.show(SupportActivity.this, reward -> rewarded = true);
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError e) { fail(); }
                });
    }

    private void done() {
        if (rewarded) Toast.makeText(this, R.string.ad_thanks, Toast.LENGTH_LONG).show();
        finish();
    }

    private void fail() {
        Toast.makeText(this, R.string.ad_unavailable, Toast.LENGTH_LONG).show();
        finish();
    }
}
