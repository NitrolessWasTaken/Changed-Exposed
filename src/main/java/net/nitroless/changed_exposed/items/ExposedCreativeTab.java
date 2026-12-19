package net.nitroless.changed_exposed.items;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.nitroless.changed_exposed.ChangedExposed;
import net.nitroless.changed_exposed.blocks.ExposedBlocks;

public class ExposedCreativeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ChangedExposed.MODID);

    public static final RegistryObject<CreativeModeTab> EXPOSED = CREATIVE_MODE_TABS
            .register("changed_exposed", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ExposedBlocks.WALL_WHITE_DECAYED.get()))
                    .title(Component.translatable("changed_exposed.creative.title"))
                    .displayItems((parameters, output) -> {
                        // output.accept(ExposedItems.PENISBALLS.get());

                        output.accept(ExposedBlocks.WALL_WHITE_DECAYED.get());
                    })
                    .build()
            );

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
