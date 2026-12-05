package net.nitroless.changed_exposed.hud;


import net.minecraft.client.Minecraft;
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

        String no_debug = "Debug mode is not enabled on the server.";
        String line1 = "this is a test line";
        String line2 = "this is also a testline blblbllb";

        if (!ChangedExposedServerConfig.DEBUG.get()) {
            guiGraphics.fill(3,3,230,16,0x88000000);
            guiGraphics.drawString(mc.font, no_debug, 5, 5, 0xFFFF0000, true);
        }
        else {
            guiGraphics.fill(3,3,240,80,0x88000000);
            guiGraphics.drawString(mc.font, line1, 5, 5, 0xFFFFFFFF, true);
            guiGraphics.drawString(mc.font, line2, 5, 15, 0xFFFFFFFF, true);
        }
    };

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        ChangedExposed.LOGGER.info("loading debug overlay");
        event.registerAboveAll("debug_hud", DEBUG_HUD);
    }
}
