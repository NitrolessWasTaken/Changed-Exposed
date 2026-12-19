package net.nitroless.changed_exposed.network;

import net.ltxprogrammer.changed.Changed;
import net.minecraft.network.chat.Component;
import net.nitroless.changed_exposed.ChangedExposedServerConfig;

// NOTE: this is data available to the client, networked from the server
// not to be confused with PlayerDataUtil

public class DebugDataClientHolder {
    private static int exposure;
    private static int regression;
    private static boolean cured_state;
    private static int light_protection_amount;
    private static int heavy_protection_amount;

    public static void setExposure(int exp) {DebugDataClientHolder.exposure = exp;}
    public static void setRegression(int reg) {DebugDataClientHolder.regression = reg;}
    public static void setCured(boolean cured) {DebugDataClientHolder.cured_state = cured;}
    public static void setLightProtected(int light) {DebugDataClientHolder.light_protection_amount = light;}
    public static void setHeavyProtected(int heavy) {DebugDataClientHolder.heavy_protection_amount = heavy;}

    public static int getExposure() {return exposure;}
    public static int getRegression() {return regression;}

    public static String getCuredState() {
        if  (cured_state) {return Component.translatable("changed_exposed.debug.hud.yes").getString();}
        return Component.translatable("changed_exposed.debug.hud.no").getString();
    }
    public static int getLightProtected() {return light_protection_amount;}
    public static int getHeavyProtected() {return heavy_protection_amount;}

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
                           return Component.translatable("changed_exposed.debug.hud.pale_stage.stage_terminal").getString();}
                       return Component.translatable("changed_exposed.debug.hud.pale_stage.stage_3").getString();}
                    return Component.translatable("changed_exposed.debug.hud.pale_stage.stage_2").getString();}
                return Component.translatable("changed_exposed.debug.hud.pale_stage.stage_1").getString();}
            return Component.translatable("changed_exposed.debug.hud.pale_stage.infected").getString();}
        return Component.translatable("changed_exposed.debug.hud.pale_stage.healthy").getString();
    }
}
