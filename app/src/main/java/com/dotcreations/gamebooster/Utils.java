package com.dotcreations.gamebooster;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.tasks.Task;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Utils {
    public static InterstitialAd mInterstitialAd;
    public static boolean isLoadingInterstitial = false;
    private static final List<Runnable> interstitialWaiters = new ArrayList<>();
    static AdRequest adRequest;

    public static void showReviewDialog(@NonNull Activity activity) {

        ReviewManager manager = ReviewManagerFactory.create(activity);

        Task<ReviewInfo> request = manager.requestReviewFlow();

        request.addOnCompleteListener(task -> {

            if (task.isSuccessful()) {

                ReviewInfo reviewInfo = task.getResult();

                Task<Void> flow = manager.launchReviewFlow(activity, reviewInfo);

                flow.addOnCompleteListener(task1 -> {
                    // Review flow completed
                });

            } else {

                // Optional: Open Play Store if review dialog couldn't be shown
                openPlayStore(activity);

            }

        });
    }

    private static void openPlayStore(Activity activity) {

        try {

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + activity.getPackageName())
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);

        } catch (Exception e) {

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + activity.getPackageName())
            );

            activity.startActivity(intent);

        }
    }
    public static void Load_AdmobInters(Activity activity, String adUnitId, final Runnable callback) {
        Load_AdmobInters((Context) activity, adUnitId, callback);
    }

    public static void Load_AdmobInters(Context context, String adUnitId, final Runnable callback) {
        if (context == null || adUnitId == null || adUnitId.isEmpty()) {
            if (callback != null) callback.run();
            return;
        }
        if (callback != null) {
            interstitialWaiters.add(callback);
        }
        // Already ready — do not waste a request.
        if (mInterstitialAd != null) {
            Log.d("Admob", "Interstitial already preloaded");
            notifyInterstitialWaiters();
            return;
        }
        if (isLoadingInterstitial) {
            Log.d("Admob", "Interstitial already loading");
            return;
        }

        isLoadingInterstitial = true;
        AdRequest request = new AdRequest.Builder().build();

        InterstitialAd.load(context, adUnitId, request, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                Utils.mInterstitialAd = interstitialAd;
                Utils.isLoadingInterstitial = false;
                Log.d("Admob", "Ad Loaded Successfully");
                notifyInterstitialWaiters();
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                Utils.mInterstitialAd = null;
                Utils.isLoadingInterstitial = false;
                Log.d("AdmobError", "Ad failed to load: " + loadAdError.getMessage());
                notifyInterstitialWaiters();
            }
        });
    }

    private static void notifyInterstitialWaiters() {
        if (interstitialWaiters.isEmpty()) return;
        List<Runnable> pending = new ArrayList<>(interstitialWaiters);
        interstitialWaiters.clear();
        for (Runnable waiter : pending) {
            waiter.run();
        }
    }

    public static String formatSize(long size) {
        if (size <= 0)
            return "";
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return new DecimalFormat("#,##0.#").format(size / Math.pow(1024, digitGroups)) + " " + units[digitGroups];
    }
    public static String getFileName(String  path) {
        String filename=path.substring(path.lastIndexOf("/")+1);
        return filename;
    }
    public static File[] getFileList(String str) {
        File file = new File(str);
        if (!file.isDirectory()) {
            return new File[0];
        }

        return file.listFiles();
    }
    public static boolean checkSelfPermission(Activity activity, String s) {
        if (isAndroid23()) {
            return ContextCompat.checkSelfPermission(activity, s) == 0;
        } else {
            return true;
        }
    }
    public static boolean isAndroid23() {
        return android.os.Build.VERSION.SDK_INT >=23;
    }

    public static String getFileTitle(String  path) {

//        String filename=path.substring(path.lastIndexOf("/")+1);
        String filename=path.substring(path.lastIndexOf("/")+1);
        return filename;


    }
    public static String getPathSave(Context c,String path){
        StringBuilder sbDirectory = new StringBuilder();
        sbDirectory.append(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS));
        sbDirectory.append(File.separator);
        sbDirectory.append(path);
        return  sbDirectory.toString();
    }

    public static String convertDuration(long m) {

        String hms = String.format("%02d:%02d",
                TimeUnit.MILLISECONDS.toMinutes(m),
                TimeUnit.MILLISECONDS.toSeconds(m) -
                        TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(m))
        );

        return hms;

    }


}
