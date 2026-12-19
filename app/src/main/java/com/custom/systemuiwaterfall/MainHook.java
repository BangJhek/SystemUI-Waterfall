package com.custom.systemuiwaterfall;

import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.view.DisplayCutout;
import java.lang.reflect.Proxy;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    private static final int SIDE_PADDING_PX = 72;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!"com.android.systemui".equals(lpparam.packageName)) {
            return;
        }

        Class<?> bridgeClass = Class.forName("de.robv.android.xposed.XposedBridge", true, lpparam.classLoader);
        Class<?> viewRootClass = Class.forName("android.view.ViewRootImpl", true, lpparam.classLoader);
        java.lang.reflect.Method targetMethod = viewRootClass.getDeclaredMethod("getDisplayCutout");

        Class<?> hookCallbackClass = Class.forName("de.robv.android.xposed.XC_MethodHook", true, lpparam.classLoader);
        Object callback = Proxy.newProxyInstance(
            lpparam.classLoader,
            new Class<?>[]{hookCallbackClass},
            (proxy, method, args) -> null
        );
    }
}
