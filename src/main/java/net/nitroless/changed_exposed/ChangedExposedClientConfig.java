package net.nitroless.changed_exposed;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedExposed.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ChangedExposedClientConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue REDUCED_SCREEN_EFFECTS;
    public static final ForgeConfigSpec.BooleanValue DEBUG_HUD;

    static {
        BUILDER.comment("Server config value \"debug\" must be enabled.");
        DEBUG_HUD = BUILDER
            .comment("Show the debug HUD.")
            .comment("Server config value \"debug\" must be enabled.")
            .define("debugHUD", false);

        REDUCED_SCREEN_EFFECTS = BUILDER
            .comment("Reduces the visual effects Pale causes. (WIP)")
            .define("reducedScreenEffects", false);
    }

    static final ForgeConfigSpec SPEC = BUILDER.build();
}
