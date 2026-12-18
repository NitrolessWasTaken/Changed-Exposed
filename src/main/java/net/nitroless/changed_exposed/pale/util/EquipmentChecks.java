package net.nitroless.changed_exposed.pale.util;

import net.ltxprogrammer.changed.data.AccessorySlots;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.nitroless.changed_exposed.data.ExposedTags;

public class EquipmentChecks {
    // TODO: test this
    public static int countLightPaleProtection(Player player) {
        int counter = 0;
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);

        if (helmet.is(ExposedTags.ItemTags.light_pale_protection))
            counter++;
        if (chestplate.is(ExposedTags.ItemTags.light_pale_protection))
            counter++;
        if (leggings.is(ExposedTags.ItemTags.light_pale_protection))
            counter++;
        if (boots.is(ExposedTags.ItemTags.light_pale_protection))
            counter++;

        // TODO: find a way to count instead of just check
        boolean accessories = AccessorySlots.isWearing(player, itemStack -> itemStack.is(ExposedTags.ItemTags.light_pale_protection));

        return counter;
    }

    public static int countHeavyPaleProtection(Player player) {
        int counter = 0;
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);

        if (helmet.is(ExposedTags.ItemTags.heavy_pale_protection))
            counter++;
        if (chestplate.is(ExposedTags.ItemTags.heavy_pale_protection))
            counter++;
        if (leggings.is(ExposedTags.ItemTags.heavy_pale_protection))
            counter++;
        if (boots.is(ExposedTags.ItemTags.heavy_pale_protection))
            counter++;

        // same here
        boolean accessories = AccessorySlots.isWearing(player, itemStack -> itemStack.is(ExposedTags.ItemTags.heavy_pale_protection));

        return counter;
    }
}
