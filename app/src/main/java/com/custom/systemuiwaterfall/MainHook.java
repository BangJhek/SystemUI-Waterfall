package com.custom.systemuiwaterfall;

import android.view.View;
import java.lang.reflect.Method;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    private static final int EXTRA_SIDE_PADDING_PX = 44;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!"com.android.systemui".equals(lpparam.packageName)) {
            return;
        }

        XposedHelpers.findAndHookMethod(
                "androidx.compose.ui.platform.AndroidComposeView",
                lpparam.classLoader,
                "onMeasure",
                int.class,
                int.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                        try {
                            View view = (View) param.getClass().getField("thisObject").get(param);
                            int measuredWidth = view.getMeasuredWidth();
                            int measuredHeight = view.getMeasuredHeight();

                            if (measuredWidth > 500) {
                                int newWidth = measuredWidth - (EXTRA_SIDE_PADDING_PX * 2);
                                Method setMeasuredDim = View.class.getDeclaredMethod(
                                        "setMeasuredDimension", int.class, int.class);
                                setMeasuredDim.setAccessible(true);
                                setMeasuredDim.invoke(view, newWidth, measuredHeight);
                                view.setTranslationX(EXTRA_SIDE_PADDING_PX);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
        );
    }
}
