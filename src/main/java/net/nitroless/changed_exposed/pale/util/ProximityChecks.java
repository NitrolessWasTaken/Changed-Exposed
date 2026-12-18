package net.nitroless.changed_exposed.pale.util;

import com.mojang.datafixers.util.Pair;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.nitroless.changed_exposed.ChangedExposedServerConfig;
import net.nitroless.changed_exposed.player.PlayerDataUtil;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntSupplier;

public class ProximityChecks {
    public static double range = ChangedExposedServerConfig.PALE_EFFECTIVITY_RANGE.get();

    // wow, what a disgusting set of lines of code that maybe works maybe doesnt
    // this started as one method returning a pair (lightAmount, heavyAmount)
    // which would have worked, but the way i brought over the original code did not
    // and then intellij suggested a very simple solution which is awesome
    // (as far as im aware the suggestions like auto complete and quick fix dont use ai)
    // anyways, the major difference is that instead of iterating through every nearby entity
    // and adding values for every condition passing entity
    // we just collect all nearby entities, filter them out and count them
    // and then only do one addition
    // the performance impact is probably insignificant either way tho
    // maybe if the bounding box was massive it would make a difference lmao
    // also im writing all this out because 1. im bored 2. im procrastinating 3. ill remember wtf is going on
    public static int entityProximityLightExposureAmount(Player player) {
        return (int)player.level().getEntitiesOfClass(LivingEntity.class, new AABB(player.blockPosition()).inflate(range, range/2, range)).stream().filter(LivingEntity -> LivingEntity.getType().is(ChangedTags.EntityTypes.PALE_SMALL_EXPOSURE)).count();
    }

    public static int entityProximityHeavyExposureAmount(Player player) {
        return (int)player.level().getEntitiesOfClass(LivingEntity.class, new AABB(player.blockPosition()).inflate(range, range/2, range)).stream().filter(LivingEntity -> LivingEntity.getType().is(ChangedTags.EntityTypes.PALE_LARGE_EXPOSURE)).count();
    }

    // TODO: guess
    public static int blockProximityLightExposureAmount(Player player) {

        return 0;
    }

    public static int blockProximityHeavyExposureAmount(Player player) {
        return 0;
    }

    // im cooking some BULLSHIT!!!!!
    public static Pair<Integer, Integer> playerProximityExposureAmount(Player player) {
        AtomicInteger amountLight = new AtomicInteger(0);
        AtomicInteger amountHeavy = new AtomicInteger(0);

        player.level().getEntitiesOfClass(Player.class, new AABB(player.blockPosition()).inflate(range, range/2, range)).forEach(thatPlayer -> {
            final int lightProtection = EquipmentChecks.countLightPaleProtection(thatPlayer);
            final int heavyProtection = EquipmentChecks.countHeavyPaleProtection(thatPlayer);
            if (player == thatPlayer) return;
            if (thatPlayer.isCreative() || thatPlayer.isSpectator()) return;

            int otherExposure = PlayerDataUtil.getExposure(thatPlayer);
            if (otherExposure >= ChangedExposedServerConfig.PALE_STAGE1_THRESHOLD.get() && heavyProtection == 0)
                amountLight.addAndGet(1);
            if (otherExposure >= ChangedExposedServerConfig.PALE_STAGE2_THRESHOLD.get() && heavyProtection == 0)
                amountLight.addAndGet(1);
            if (otherExposure >= ChangedExposedServerConfig.PALE_STAGE3_THRESHOLD.get())
                amountHeavy.addAndGet(1);
            if (otherExposure >= ChangedExposedServerConfig.PALE_TERMINAL_THRESHOLD.get())
                amountHeavy.addAndGet(1);

            amountLight.addAndGet(-lightProtection);
            amountHeavy.addAndGet(-heavyProtection);
        });

        if (amountLight.get() < 0)
            amountLight.set(0);
        if (amountHeavy.get() < 0)
            amountHeavy.set(0);

        return new Pair<>(amountLight.get(), amountHeavy.get());
    }
}
