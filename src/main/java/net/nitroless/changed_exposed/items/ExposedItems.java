package net.nitroless.changed_exposed.items;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.nitroless.changed_exposed.ChangedExposed;

public class ExposedItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ChangedExposed.MODID);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
