package net.nitroless.changed_exposed.network;

import net.ltxprogrammer.changed.Changed;
import net.minecraft.network.chat.Component;
import net.nitroless.changed_exposed.ChangedExposedServerConfig;

public class DebugDataClientHolder {
    private static int exposure;
    private static int regression;
    private static boolean cured_state;
    private static boolean light_protected;
    private static boolean heavy_protected;

    public static void setExposure(int exp) {
        DebugDataClientHolder.exposure = exp;
    }

    public static void setRegression(int reg) {
        DebugDataClientHolder.regression = reg;
    }

    public static void setCured(boolean cured) {
        DebugDataClientHolder.cured_state = cured;
    }

    public static void setLightProtected(boolean light) {
        DebugDataClientHolder.light_protected = light;
    }

    public static void setHeavyProtected(boolean heavy) {
        DebugDataClientHolder.heavy_protected = heavy;
    }

    public static int getExposure() {
        return exposure;
    }

    public static int getRegression() {
        return regression;
    }

    public static String getCuredState() {
        if  (cured_state) {return Component.translatable("changed_exposed.debug.hud.yes").getString();}
        return Component.translatable("changed_exposed.debug.hud.no").getString();
    }

    public static String getLightProtected() {
        if (light_protected) {return Component.translatable("changed_exposed.debug.hud.yes").getString();}
        return Component.translatable("changed_exposed.debug.hud.no").getString();
    }

    public static String getHeavyProtected() {
        if (heavy_protected) {return Component.translatable("changed_exposed.debug.hud.yes").getString();}
        return Component.translatable("changed_exposed.debug.hud.no").getString();
    }

    public static String isRegressing() {
        if (regression > 0) {return Component.translatable("changed_exposed.debug.hud.yes").getString();}
        return Component.translatable("changed_exposed.debug.hud.no").getString();
    }

    public static String getPaleStage() {
        // yandere dev type shit
        if (exposure > ChangedExposedServerConfig.PALE_INFECTED_THRESHOLD.get()*20) {
            if (exposure > ChangedExposedServerConfig.PALE_STAGE1_THRESHOLD.get()*20) {
                if (exposure > ChangedExposedServerConfig.PALE_STAGE2_THRESHOLD.get()*20) {
                    if (exposure > ChangedExposedServerConfig.PALE_STAGE3_THRESHOLD.get()*20) {
                       if (exposure > ChangedExposedServerConfig.PALE_TERMINAL_THRESHOLD.get()*20) {
                           return Component.translatable("changed_exposed.debug.hud.pale_stage.stage_terminal").getString();
                       }
                       return Component.translatable("changed_exposed.debug.hud.pale_stage.stage_3").getString();
                    }
                    return Component.translatable("changed_exposed.debug.hud.pale_stage.stage_2").getString();
                }
                return Component.translatable("changed_exposed.debug.hud.pale_stage.stage_1").getString();
            }
            return Component.translatable("changed_exposed.debug.hud.pale_stage.infected").getString();
        }
        return Component.translatable("changed_exposed.debug.hud.pale_stage.healthy").getString();
    }
}
