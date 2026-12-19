package net.nitroless.changed_exposed.data.datagen;

import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.nitroless.changed_exposed.ChangedExposed;

public class BlockStateGen extends BlockStateProvider {
    public BlockStateGen(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, ChangedExposed.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // directionalBlock();
    }
}
