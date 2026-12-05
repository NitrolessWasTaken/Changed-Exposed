package net.nitroless.changed_exposed;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedExposed.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ChangedExposedClientConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue DEBUG_HUD;

    static {
        BUILDER.comment("Show the debug HUD.");
        BUILDER.comment("Server config value \"debug\" must be enabled.");
        BUILDER.comment("Don't enable unless specifically asked.");
        DEBUG_HUD = BUILDER.define("debug_hud", false);
    }

    static final ForgeConfigSpec SPEC = BUILDER.build();
}
