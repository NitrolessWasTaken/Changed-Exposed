package net.nitroless.changed_exposed.data.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.nitroless.changed_exposed.ChangedExposed;

import java.util.concurrent.CompletableFuture;

// https://www.youtube.com/watch?v=enzKJWq0vNI
@Mod.EventBusSubscriber(modid = ChangedExposed.MODID,  bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGens {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput packOutput = gen.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        gen.addProvider(event.includeServer(), new RecipeGen(packOutput));
        gen.addProvider(event.includeServer(), LootTableGen.create(packOutput));

        BlockTagGen blockTagGen = gen.addProvider(event.includeServer(), new BlockTagGen(packOutput, lookupProvider, existingFileHelper));
        gen.addProvider(event.includeServer(), new ItemTagGen(packOutput, lookupProvider, blockTagGen.contentsGetter(), existingFileHelper));

        gen.addProvider(event.includeClient(), new BlockStateGen(packOutput, existingFileHelper));
        gen.addProvider(event.includeClient(), new ItemModelGen(packOutput, existingFileHelper));
    }
}
