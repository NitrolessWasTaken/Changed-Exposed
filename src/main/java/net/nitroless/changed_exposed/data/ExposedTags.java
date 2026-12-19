package net.nitroless.changed_exposed.data;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.nitroless.changed_exposed.ChangedExposed;

// TODO: implement
// also maybe datagen
public class ExposedTags {
    public static class ItemTags {
        public static final TagKey<Item> LIGHT_PALE_PROTECTION = tag("light_pale_protection");
        public static final TagKey<Item> HEAVY_PALE_PROTECTION = tag("heavy_pale_protection");

        private static TagKey<Item> tag(String name) {
            return TagKey.create(Registries.ITEM, new ResourceLocation(ChangedExposed.MODID, name));
        }
    }

    public static class BlockTags {
        public static final TagKey<Block> LIGHT_PALE_EMITTER = tag("light_pale_emitter");
        public static final TagKey<Block> HEAVY_PALE_EMITTER = tag("heavy_pale_emitter");

        private static TagKey<Block> tag(String name) {
            return TagKey.create(Registries.BLOCK, new ResourceLocation(ChangedExposed.MODID, name));
        }
    }
}
