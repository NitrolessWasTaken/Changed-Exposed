package net.nitroless.changed_exposed.data.datagen;

import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;
import net.nitroless.changed_exposed.blocks.ExposedBlocks;

import java.util.Set;

public class BlockLootTables extends BlockLootSubProvider {
    public BlockLootTables() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
        this.dropSelf(ExposedBlocks.WALL_WHITE_DECAYED.get());
        // this.add();
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ExposedBlocks.BLOCKS.getEntries().stream().map(RegistryObject::get)::iterator;
    }
}
