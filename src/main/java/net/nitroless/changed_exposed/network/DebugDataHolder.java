package net.nitroless.changed_exposed.network;

public class DebugDataHolder {
    private static int exposure;
    private static int regression;
    private static boolean cured_state;
    private static boolean light_protected;
    private static boolean heavy_protected;

    public static void setExposure(int exp) {
        DebugDataHolder.exposure = exp;
    }

    public static void setRegression(int reg) {
        DebugDataHolder.regression = reg;
    }

    public static void setCured(boolean cured) {
        DebugDataHolder.cured_state = cured;
    }

    public static void setLightProtected(boolean light) {
        DebugDataHolder.light_protected = light;
    }

    public static void setHeavyProtected(boolean heavy) {
        DebugDataHolder.heavy_protected = heavy;
    }

    public static int getExposure() {
        return exposure;
    }

    public static int getRegression() {
        return regression;
    }

    public static String getCuredState() {
        if  (cured_state) {return "Yes";}
        return "No";
    }

    public static String getLightProtected() {
        if (light_protected) {return "Yes";}
        return "No";
    }

    public static String getHeavyProtected() {
        if (heavy_protected) {return "Yes";}
        return "No";
    }

    public static String isRegressing() {
        if (regression > 0) {return "Yes";}
        return "No";
    }
}
