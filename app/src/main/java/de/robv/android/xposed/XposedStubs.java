package de.robv.android.xposed;

import de.robv.android.xposed.callbacks.XC_LoadPackage;

public interface IXposedHookLoadPackage {
    void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable;
}

class XC_MethodHook {
    public static class MethodHookParam {
        public Object getResult() { return null; }
        public void setResult(Object result) {}
    }
    protected void afterHookedMethod(MethodHookParam param) throws Throwable {}
}

class XposedHelpers {
    public static void findAndHookMethod(String className, ClassLoader classLoader, String methodName, Object... parameterTypesAndCallback) {}
}
