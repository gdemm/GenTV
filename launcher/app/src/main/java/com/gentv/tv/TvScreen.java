package com.gentv.tv;

import android.app.Activity;
import android.app.Application;
import android.util.DisplayMetrics;
import me.jessyan.autosize.AutoSize;
import me.jessyan.autosize.AutoSizeConfig;
import me.jessyan.autosize.onAdaptListener;

/** One app-local scale for XML, programmatic views, text and dialogs on TV displays. */
final class TvScreen {
    // Big-font fork: a 1024x576 logical canvas scales text and controls 1.25x
    // versus the upstream 1280x720 design, keeping every proportion intact.
    static final int DESIGN_WIDTH = 1024;
    static final int DESIGN_HEIGHT = 576;

    private TvScreen() { }

    static void initialize(Application application) {
        AutoSize.checkAndInit(application);
        AutoSizeConfig.getInstance()
                .setDesignWidthInDp(DESIGN_WIDTH)
                .setDesignHeightInDp(DESIGN_HEIGHT)
                .setUseDeviceSize(true)
                .setExcludeFontScale(false)
                .setLog(BuildConfig.DEBUG)
                .setOnAdaptListener(new onAdaptListener() {
                    @Override public void onAdaptBefore(Object target, Activity activity) {
                        updateWindow(activity);
                    }

                    @Override public void onAdaptAfter(Object target, Activity activity) { }
                });
    }

    /** Main handles display configuration changes itself; refresh its scale before relayout. */
    static void adapt(Activity activity) {
        updateWindow(activity);
        AutoSize.autoConvertDensityOfGlobal(activity);
    }

    private static void updateWindow(Activity activity) {
        DisplayMetrics metrics = new DisplayMetrics();
        // Use the drawable UI area. Some 4K TVs only render apps at 1920x1080.
        activity.getWindowManager().getDefaultDisplay().getMetrics(metrics);
        if (metrics.widthPixels <= 0 || metrics.heightPixels <= 0) return;
        AutoSizeConfig.getInstance()
                .setScreenWidth(metrics.widthPixels)
                .setScreenHeight(metrics.heightPixels)
                .setBaseOnWidth(baseOnWidth(metrics.widthPixels, metrics.heightPixels));
    }

    /** Fit both dimensions: ultrawide TVs use height so controls cannot grow off screen. */
    static boolean baseOnWidth(int width, int height) {
        return width <= 0 || height <= 0 || (long) width * DESIGN_HEIGHT <= (long) height * DESIGN_WIDTH;
    }
}
