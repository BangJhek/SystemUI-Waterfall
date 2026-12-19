package de.robv.android.xposed;

public class XC_MethodHook {
    public static class MethodHookParam {
        public Object getResult() { return null; }
        public void setResult(Object result) {}
    }
    protected void afterHookedMethod(MethodHookParam param) throws Throwable {}
}
