package com.custom.systemuiwaterfall;

import android.view.View;
import android.view.View.MeasureSpec;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    // Tambahan jarak kiri-kanan di luar 41px bawaan (44px tambahan -> total ~85px dari tepi layar)
    private static final int EXTRA_SIDE_PADDING_PX = 44;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!"com.android.systemui".equals(lpparam.packageName)) {
            return;
        }

        // 1. Perkecil lebar kanvas AndroidComposeView sebelum Compose menghitung ukuran tile QS
        XposedHelpers.findAndHookMethod(
                "androidx.compose.ui.platform.AndroidComposeView",
                lpparam.classLoader,
                "onMeasure",
                int.class,
                int.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                        try {
                            View view = (View) param.getClass().getField("thisObject").get(param);
                            Object[] args = (Object[]) param.getClass().getField("args").get(param);
                            int widthSpec = (Integer) args[0];

                            int mode = MeasureSpec.getMode(widthSpec);
                            int width = MeasureSpec.getSize(widthSpec);

                            if (width > 500) {
                                int newWidth = width - (EXTRA_SIDE_PADDING_PX * 2);
                                args[0] = MeasureSpec.makeMeasureSpec(newWidth, mode);
                                view.setTranslationX(EXTRA_SIDE_PADDING_PX);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
        );
    }
}
