package net.nitroless.changed_exposed.blocks;

import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.nitroless.changed_exposed.ChangedExposed;
import net.nitroless.changed_exposed.items.ExposedItems;

import java.util.function.Supplier;

public class ExposedBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ChangedExposed.MODID);

    public static final RegistryObject<Block> WALL_WHITE_DECAYED;

    static {

        WALL_WHITE_DECAYED = registerBlock("decayed_white_wall", () -> new Block(BlockBehaviour.Properties
                .copy(ChangedBlocks.WALL_WHITE_CRACKED.get())
                .sound(SoundType.TUFF)));

    }


    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> blockRegistry = BLOCKS.register(name, block);
        registerBlockItem(name, blockRegistry);
        return blockRegistry;
    }
    private static <T extends Block>RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block) {
        return ExposedItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
