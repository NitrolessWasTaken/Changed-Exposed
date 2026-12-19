package net.nitroless.changed_exposed.pale.util;

import net.ltxprogrammer.changed.init.ChangedTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.nitroless.changed_exposed.ChangedExposedServerConfig;
import net.nitroless.changed_exposed.data.ExposedTags;
import net.nitroless.changed_exposed.player.PlayerDataUtil;

import java.util.concurrent.atomic.AtomicInteger;

public class ProximityChecks {
    public static double range = ChangedExposedServerConfig.PALE_EFFECTIVITY_RANGE.get();
    public record Exposures(int light, int heavy) {}
    public static AABB exposureRange(Player player) {
        return new AABB(player.blockPosition()).inflate(range, range/2, range);
    }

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
    public static Exposures calculateNearbyEntityExposure(Player player) {
        int light = 0;
        int heavy = 0;

        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, exposureRange(player))) {
            if (entity instanceof Player) continue;
            if (entity.getType().is(ChangedTags.EntityTypes.PALE_SMALL_EXPOSURE)) {
                light++;
            }
            if (entity.getType().is(ChangedTags.EntityTypes.PALE_LARGE_EXPOSURE)) {
                heavy++;
            }
        }

        return new Exposures(light, heavy);
    }

    // im cooking some BULLSHIT!!!!!
    public static Exposures calculateNearbyPlayerExposure(Player player) {
        int light = 0;
        int heavy = 0;

        for (Player otherPlayer : player.level().getEntitiesOfClass(Player.class, exposureRange(player))) {
            if (otherPlayer == player) continue;
            if (otherPlayer.isCreative() || otherPlayer.isSpectator()) continue;

            final int lightProtection = EquipmentChecks.countLightPaleProtection(otherPlayer);
            final int heavyProtection = EquipmentChecks.countHeavyPaleProtection(otherPlayer);
            final int otherExposure = PlayerDataUtil.getExposure(otherPlayer);

            if (otherExposure >= ChangedExposedServerConfig.PALE_INFECTED_THRESHOLD.get() && heavyProtection == 0) {
                light += 1;
            }
            if (otherExposure >= ChangedExposedServerConfig.PALE_STAGE1_THRESHOLD.get() && heavyProtection == 0) {
                light += 2;
            }
            if (otherExposure >= ChangedExposedServerConfig.PALE_STAGE2_THRESHOLD.get() && heavyProtection == 0) {
                light += 2;
                heavy += 1;
            }
            if (otherExposure >= ChangedExposedServerConfig.PALE_STAGE3_THRESHOLD.get()) {
                light += 2;
                heavy += 2;
            }
            if (otherExposure >= ChangedExposedServerConfig.PALE_TERMINAL_THRESHOLD.get()) {
                light += 3;
                heavy += 3;
            }

            light -= lightProtection;
            heavy -= heavyProtection;
        }


        if (light < 0)
            light = 0;
        if (heavy < 0)
            heavy = 0;

        return new Exposures(light, heavy);
    }

    public static Exposures calculateNearbyBlockExposure(Player player) {
        Level level = player.level();
        BlockPos blockPos = player.blockPosition();
        int localrange = (int)Math.ceil(range);

        int light = 0;
        int heavy = 0;

        for (BlockPos pos : BlockPos.betweenClosed(blockPos.offset(localrange, localrange/2, localrange), blockPos.offset(-localrange, -localrange/2, -localrange))) {
            if (level.isLoaded(pos)) {
                if (level.getBlockState(pos).is(ExposedTags.BlockTags.LIGHT_PALE_EMITTER))
                    light++;
                if (level.getBlockState(pos).is(ExposedTags.BlockTags.HEAVY_PALE_EMITTER))
                    heavy++;
            }
        }
        return new Exposures(light, heavy);
    }
}
