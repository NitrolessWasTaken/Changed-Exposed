package net.nitroless.changed_exposed.hud;


import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.nitroless.changed_exposed.ChangedExposed;
import net.nitroless.changed_exposed.ChangedExposedClientConfig;
import net.nitroless.changed_exposed.ChangedExposedServerConfig;
import net.nitroless.changed_exposed.network.DebugDataClientHolder;

@Mod.EventBusSubscriber(modid = ChangedExposed.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DebugHUD {
    public static final IGuiOverlay DEBUG_HUD = (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.options.hideGui) return;
        if (!ChangedExposedClientConfig.DEBUG_HUD.get()) return;

        String no_debug = Component.translatable("changed_exposed.debug.hud.no_debug").getString();
        String no_debug_advice = Component.translatable("changed_exposed.debug.hud.no_debug_advice").getString();
        String exposure_ticks_text = Component.translatable("changed_exposed.debug.hud.exposure_ticks").getString();
        String regression_ticks_text = Component.translatable("changed_exposed.debug.hud.regression_ticks").getString();
        String regression_state_text = Component.translatable("changed_exposed.debug.hud.regression_state").getString();
        String pale_stage_text = Component.translatable("changed_exposed.debug.hud.pale_stage").getString();
        String cured_state_text = Component.translatable("changed_exposed.debug.hud.cured_state").getString();
        String light_protect_text = Component.translatable("changed_exposed.debug.hud.light_protected").getString();
        String heavy_protect_text = Component.translatable("changed_exposed.debug.hud.heavy_protected").getString();

        int exposure_ticks = DebugDataClientHolder.getExposure();
        int regression_ticks = DebugDataClientHolder.getRegression();
        String regression_state = DebugDataClientHolder.isRegressing();
        String pale_stage = DebugDataClientHolder.getPaleStage();
        String cured_state = DebugDataClientHolder.getCuredState();
        String light_protect = DebugDataClientHolder.getLightProtected();
        String heavy_protect = DebugDataClientHolder.getHeavyProtected();

        if (!ChangedExposedServerConfig.DEBUG.get()) {
            guiGraphics.drawString(mc.font, no_debug, 5, 5, 0xFFFF0000, true);
            guiGraphics.drawString(mc.font, no_debug_advice, 5, 15, 0xFFFF0000, true);
        }

        else {
            guiGraphics.fill(3,3,140,75,0x88000000);
            guiGraphics.drawString(mc.font, exposure_ticks_text + " " + exposure_ticks, 5, 5, 0xFFFFFFFF, true);
            guiGraphics.drawString(mc.font, regression_ticks_text + " " + regression_ticks, 5, 15, 0xFFFFFFFF, true);
            guiGraphics.drawString(mc.font, regression_state_text + " " + regression_state, 5, 25, 0xFFFFFFFF, true);
            guiGraphics.drawString(mc.font, pale_stage_text + " " + pale_stage, 5, 35, 0xFFFFFFFF, true);
            guiGraphics.drawString(mc.font, cured_state_text + " " + cured_state, 5, 45, 0xFFFFFFFF, true);
            guiGraphics.drawString(mc.font, light_protect_text + " " + light_protect, 5, 55, 0xFFFFFFFF, true);
            guiGraphics.drawString(mc.font, heavy_protect_text + " " + heavy_protect, 5, 65, 0xFFFFFFFF, true);
        }
    };

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        ChangedExposed.LOGGER.info("loading debug overlay");
        event.registerAboveAll("debug_hud", DEBUG_HUD);
    }
}
