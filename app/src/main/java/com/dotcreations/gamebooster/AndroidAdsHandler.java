package com.dotcreations.gamebooster;

import android.content.Context;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.View;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;

public class AndroidAdsHandler {

    /*********************************ADMOB ADS HANDLING******************************************/
/*
    public static void loadAdmobnativeAd(Context context, final LinearLayout linearLayout, String adMobNativeAdId, NativeAdView nativeAdView) {
        AdLoader.Builder builder = new AdLoader.Builder(context, adMobNativeAdId);
        builder.forNativeAd(nativeAd -> {
            populateUnifiedNativeAdView(nativeAd, nativeAdView);
            linearLayout.removeAllViews();
            linearLayout.removeView(nativeAdView);
            linearLayout.addView(nativeAdView);
        });
        AdLoader adLoader =
                builder.withAdListener(new AdListener() {
                            @Override
                            public void onAdFailedToLoad(LoadAdError loadAdError) {
                                linearLayout.setVisibility(View.GONE);
                                try {
                                } catch (Exception e) {
                                }
                            }

                            @Override
                            public void onAdLoaded() {
                                super.onAdLoaded();
                                linearLayout.setVisibility(View.VISIBLE);
                            }
                        })
                        .build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }
*/

    public static void loadAdMobAdaptiveBannerAd(Context context, FrameLayout adaptiveAdContainer, int adaptiveBannerHeight, String adMobAdaptiveBannerId, AdRequest adRequest) {
        AdView adaptiveAdView = new AdView(context);
        AdSize adSize = new AdSize(adaptiveBannerAdWidth(context), adaptiveBannerHeight);
        adaptiveAdView.setAdUnitId(adMobAdaptiveBannerId);
        adaptiveAdView.setAdSize(adSize);
        adaptiveAdContainer.addView(adaptiveAdView);
        adaptiveAdContainer.setVisibility(View.VISIBLE);
        adaptiveAdView.loadAd(adRequest);
    }

    private static AdView adaptiveBannerAdView(Context context, String adMobAdaptiveBannerId, int height) {
        AdView adaptiveBannerAd = new AdView(context);
        AdSize adSize = new AdSize(adaptiveBannerAdWidth(context), height);
        adaptiveBannerAd.setAdUnitId(adMobAdaptiveBannerId);
        adaptiveBannerAd.setAdSize(adSize);
        return adaptiveBannerAd;
    }

    private static int adaptiveBannerAdWidth(Context context) {
        AppCompatActivity activity = (AppCompatActivity) context;
        Display display = activity.getWindowManager().getDefaultDisplay();
        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);

        float widthPixels = outMetrics.widthPixels;
        float density = outMetrics.density;

        return (int) (widthPixels / density);
    }

/*
    private static void populateUnifiedNativeAdView(com.google.android.gms.ads.nativead.NativeAd nativeAd, NativeAdView adView) {
        // Set the media view.
        adView.setMediaView(adView.findViewById(R.id.ad_media));
        // Set other ad assets.
        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
        adView.setBodyView(adView.findViewById(R.id.ad_body));
        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
        adView.setIconView(adView.findViewById(R.id.ad_app_icon));
        adView.setPriceView(adView.findViewById(R.id.ad_price));
        adView.setStarRatingView(adView.findViewById(R.id.ad_stars));
        adView.setStoreView(adView.findViewById(R.id.ad_store));
        adView.setAdvertiserView(adView.findViewById(R.id.ad_advertiser));
        // The headline and mediaContent are guaranteed to be in every UnifiedNativeAd.
        ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());
        adView.getMediaView().setMediaContent(nativeAd.getMediaContent());
        // These assets aren't guaranteed to be in every UnifiedNativeAd, so it's important to
        // check before trying to display them.
        if (nativeAd.getBody() == null) {
            adView.getBodyView().setVisibility(View.INVISIBLE);
        } else {
            adView.getBodyView().setVisibility(View.VISIBLE);
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        }

        if (nativeAd.getCallToAction() == null) {
            adView.getCallToActionView().setVisibility(View.INVISIBLE);
        } else {
            adView.getCallToActionView().setVisibility(View.VISIBLE);
            ((TextView) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        }

        if (nativeAd.getIcon() == null) {
            adView.getIconView().setVisibility(View.GONE);
        } else {
            ((ImageView) adView.getIconView()).setImageDrawable(
                    nativeAd.getIcon().getDrawable());
            adView.getIconView().setVisibility(View.VISIBLE);
        }
        if (nativeAd.getPrice() == null) {
            adView.getPriceView().setVisibility(View.INVISIBLE);
        } else {
            adView.getPriceView().setVisibility(View.VISIBLE);
            ((TextView) adView.getPriceView()).setText(nativeAd.getPrice());
        }
        if (nativeAd.getStore() == null) {
            adView.getStoreView().setVisibility(View.INVISIBLE);
        } else {
            adView.getStoreView().setVisibility(View.VISIBLE);
            ((TextView) adView.getStoreView()).setText(nativeAd.getStore());
        }
        if (nativeAd.getStarRating() == null) {
            adView.getStarRatingView().setVisibility(View.INVISIBLE);
        } else {
            ((android.widget.RatingBar) adView.getStarRatingView())
                    .setRating(nativeAd.getStarRating().floatValue());
            adView.getStarRatingView().setVisibility(View.VISIBLE);
        }
        if (nativeAd.getAdvertiser() == null) {
            adView.getAdvertiserView().setVisibility(View.INVISIBLE);
        } else {
            ((TextView) adView.getAdvertiserView()).setText(nativeAd.getAdvertiser());
            adView.getAdvertiserView().setVisibility(View.VISIBLE);
        }
        // This method tells the Google Mobile Ads SDK that you have finished populating your
        // native ad view with this native ad.
        adView.setNativeAd(nativeAd);
    }
*/
}