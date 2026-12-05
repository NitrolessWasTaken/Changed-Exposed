package net.nitroless.changed_exposed.hud;


import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.FastColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.nitroless.changed_exposed.ChangedExposed;
import net.nitroless.changed_exposed.ChangedExposedClientConfig;
import net.nitroless.changed_exposed.ChangedExposedServerConfig;

@Mod.EventBusSubscriber(modid = ChangedExposed.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DebugHUD {
    public static final IGuiOverlay DEBUG_HUD = (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.options.hideGui) return;
        if (!ChangedExposedClientConfig.DEBUG_HUD.get()) return;

        Component no_debug_translation = Component.translatable("changed_exposed.debug.hud.no_debug");
        Component no_debug_advice_translation = Component.translatable("changed_exposed.debug.hud.no_debug_advice");
        Component exposure_ticks_text_translation = Component.translatable("changed_exposed.debug.hud.exposure_ticks");
        Component exposure_seconds_text_translation = Component.translatable("changed_exposed.debug.hud.exposure_seconds");
        Component cured_state_text_translation = Component.translatable("changed_exposed.debug.hud.cured_state");
        Component light_protect_text_translation = Component.translatable("changed_exposed.debug.hud.light_protected");
        Component heavy_protect_text_translation = Component.translatable("changed_exposed.debug.hud.heavy_protected");

        String no_debug = no_debug_translation.getString();
        String no_debug_advice = no_debug_advice_translation.getString();
        String exposure_ticks_text = exposure_ticks_text_translation.getString();
        String exposure_seconds_text = exposure_seconds_text_translation.getString();
        String cured_state_text = cured_state_text_translation.getString();
        String light_protect_text = light_protect_text_translation.getString();
        String heavy_protect_text = heavy_protect_text_translation.getString();

        int exposure_ticks = 0;
        int value1 = exposure_ticks*100;
        int value2 = value1 / 20;
        double exposure_seconds = value2/100;
        String cured_state = "No";
        String light_protect = "No";
        String heavy_protect = "No";

        if (!ChangedExposedServerConfig.DEBUG.get()) {
            guiGraphics.drawString(mc.font, no_debug, 5, 5, 0xFFFF0000, true);
            guiGraphics.drawString(mc.font, no_debug_advice, 5, 15, 0xFFFF0000, true);
        }
        else {
            guiGraphics.fill(3,3,180,54,0x88000000);
            guiGraphics.drawString(mc.font, exposure_ticks_text + " " + exposure_ticks, 5, 5, 0xFFFFFFFF, true);
            guiGraphics.drawString(mc.font, exposure_seconds_text + " " + exposure_seconds, 5, 15, 0xFFFFFFFF, true);
            guiGraphics.drawString(mc.font, cured_state_text + " " + cured_state, 5, 25, 0xFFFFFFFF, true);
            guiGraphics.drawString(mc.font, light_protect_text + " " + light_protect, 5, 35, 0xFFFFFFFF, true);
            guiGraphics.drawString(mc.font, heavy_protect_text + " " + heavy_protect, 5, 45, 0xFFFFFFFF, true);
        }
    };

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        ChangedExposed.LOGGER.info("loading debug overlay");
        event.registerAboveAll("debug_hud", DEBUG_HUD);
    }
}
