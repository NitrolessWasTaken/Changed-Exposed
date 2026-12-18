package net.nitroless.changed_exposed.pale;

import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.ltxprogrammer.changed.process.Pale;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.nitroless.changed_exposed.ChangedExposedServerConfig;
import net.nitroless.changed_exposed.pale.util.ProximityChecks;
import net.nitroless.changed_exposed.player.IPlayerData;
import net.nitroless.changed_exposed.player.PlayerDataProvider;
import net.nitroless.changed_exposed.pale.util.EquipmentChecks;
import net.nitroless.changed_exposed.player.PlayerDataUtil;

import java.util.concurrent.atomic.AtomicInteger;

import static net.ltxprogrammer.changed.process.Pale.getPaleExposure;
import static net.ltxprogrammer.changed.process.Pale.isCured;

public class PaleImproved {
    // now the fun part

    public static void tickRegression(Player player) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(regression -> {
            if (PlayerDataUtil.getRegression(player) > 0) {
                // unnecesarry variables but it makes things more readable
                final int regressionRegression = regression.getRegression();
                final int exposureRegression = regression.getExposure();
                regression.setRegression(regressionRegression - 1);
                regression.setExposure(exposureRegression - 1);
            }});
    }

    public static void curePale(Player player) {
        PlayerDataUtil.setCuredState(player, true);
        PlayerDataUtil.setExposure(player, -1);
    }

    public static void uncurePale(Player player) {
        PlayerDataUtil.setCuredState(player, false);
        PlayerDataUtil.setExposure(player, 0);
    }

    public static boolean tryCurePale(Player player) {
        int chance = ChangedExposedServerConfig.PALE_CURE_CHANCE.get();
        int roll = Math.toIntExact(Math.round(Math.random() * 100));

        if (roll < chance) {
            curePale(player);
            return true;
        }
        return false;
    }

    // not sure if i should do it like this yet
    // update: i have NO idea what i was trying to do here
    public static void checkAndTryToSendStatusMessage(Player player, int currentExposure, int previousExposure) {}

    public static void tickPaleButAwesome(Player player) {
        // return early if possible
        if (PlayerDataUtil.getCuredState(player))
            return;
        if (!player.level().getGameRules().getBoolean(ChangedGameRules.RULE_DO_PALE))
            return;
        if (player.isCreative() || player.isSpectator())
            return;



        // //////////////// //
        // set up variables //
        // //////////////// //
        final boolean isTransfurred = ProcessTransfur.isPlayerTransfurred(player);
        final boolean isLightProtected = EquipmentChecks.isLightPaleProtected(player);
        final boolean isHeavyProtected = EquipmentChecks.isHeavyPaleProtected(player);

        int lightEntityExposureAmount = ProximityChecks.entityProximityLightExposureAmount(player);
        int heavyEntityExposureAmount = ProximityChecks.entityProximityHeavyExposureAmount(player);
        int playerExposureAmount;

        final int PALE_INFECTED_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_INFECTED_THRESHOLD.get()*20);
        final int PALE_STAGE1_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_STAGE1_THRESHOLD.get()*20) + PALE_INFECTED_THRESHOLD;
        final int PALE_STAGE2_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_STAGE2_THRESHOLD.get()*20) + PALE_STAGE1_THRESHOLD;
        final int PALE_STAGE3_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_STAGE3_THRESHOLD.get()*20) + PALE_STAGE2_THRESHOLD;
        final int PALE_TERMINAL_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_TERMINAL_THRESHOLD.get()*20) + PALE_STAGE3_THRESHOLD;

        final int PALE_STAGE1_DMG_INTERVAL = (int)(ChangedExposedServerConfig.PALE_STAGE1_DMG_TIMER.get()*20);
        final int PALE_STAGE2_DMG_INTERVAL = (int)(ChangedExposedServerConfig.PALE_STAGE2_DMG_TIMER.get()*20);
        final int PALE_STAGE3_DMG_INTERVAL = (int)(ChangedExposedServerConfig.PALE_STAGE3_DMG_TIMER.get()*20);
        final int PALE_TERMINAL_DMG_INTERVAL = (int)(ChangedExposedServerConfig.PALE_TERMINAL_DMG_TIMER.get()*20);

        // i dont trust that there is no warning for slapping an integer into a float variable
        // im probably just schizo and java is smart tho
        final float PALE_STAGE1_DMG_AMOUNT = (float) ChangedExposedServerConfig.PALE_STAGE1_DMG.get();
        final float PALE_STAGE2_DMG_AMOUNT = (float) ChangedExposedServerConfig.PALE_STAGE2_DMG.get();
        final float PALE_STAGE3_DMG_AMOUNT = (float) ChangedExposedServerConfig.PALE_STAGE3_DMG.get();
        final float PALE_TERMINAL_DMG_AMOUNT = (float) ChangedExposedServerConfig.PALE_TERMINAL_DMG.get();

        AtomicInteger localExposure = new AtomicInteger(0);

        // saving last value before calculating new one
        // why? i dont remember
        PlayerDataUtil.setPreviousExposure(player, PlayerDataUtil.getExposure(player));



        // /////////////////////////////////////// //
        // calculate exposure from nearby entities //
        // /////////////////////////////////////// //
        player.level().getEntitiesOfClass(Player.class, new AABB(player.blockPosition()).inflate(2.5)).forEach(thatPlayer -> {
            if (player == thatPlayer) return;
            if (thatPlayer.isCreative() || thatPlayer.isSpectator()) return;

            // this part is unnecessary rn but ill keep it for now for later logic
//            if (livingEntity.getType().is(ChangedTags.EntityTypes.PALE_SMALL_EXPOSURE) && Pale.getPaleExposure(player) < 11800)
//                localExposure.addAndGet(isHeavyProtected || isLightProtected ? 0 : 1);
//            else if (livingEntity.getType().is(ChangedTags.EntityTypes.PALE_LARGE_EXPOSURE)) {
//                if (!isLightProtected && !isHeavyProtected)
//                    localExposure.addAndGet(2);
//                else if (Pale.getPaleExposure(player) < 11800) {// gas mask prevents threshold cross
//                    localExposure.addAndGet(1);
//                }
//            }
            int otherExposure = PlayerDataUtil.getExposure(thatPlayer);
            if (otherExposure < PALE_INFECTED_THRESHOLD)
                return;
            if (otherExposure >= PALE_STAGE1_THRESHOLD) {
                if (!isLightProtected && !isHeavyProtected)
                    localExposure.addAndGet(1);
                else if (PlayerDataUtil.getExposure(player) < PALE_INFECTED_THRESHOLD - 200) // gas mask prevents threshold cross
                    localExposure.addAndGet(1);
            }
            if (otherExposure >= PALE_STAGE2_THRESHOLD)
                localExposure.addAndGet(1);
            if (otherExposure >= PALE_STAGE3_THRESHOLD)
                localExposure.addAndGet(1);
        });



        // /////////////// //
        // update exposure //
        // /////////////// //
        int exposure = PlayerDataUtil.getExposure(player);
        int regression = PlayerDataUtil.getRegression(player);

        exposure += localExposure.getAcquire();
        if (exposure > 0 && isTransfurred)
            exposure--;
        if (exposure >= PALE_INFECTED_THRESHOLD && !isTransfurred && PlayerDataUtil.getRegression(player) == 0)
            exposure++;
        if (exposure > 0 && regression > 0) {
            exposure--;
            regression--;
        }

        if (exposure < 0)
            exposure = 0;

        PlayerDataUtil.setRegression(player, regression);
        PlayerDataUtil.setExposure(player, exposure);



        // //////////////////// //
        // tick & apply effects //
        // //////////////////// //
        // TODO: implement damage config values + review
        if (isTransfurred)
            return;

        if (exposure >= PALE_STAGE1_THRESHOLD && exposure < PALE_STAGE2_THRESHOLD) {
            if (exposure % PALE_STAGE1_DMG_INTERVAL < 5) {
                player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), PALE_STAGE1_DMG_AMOUNT);}}

        else if (exposure >= PALE_STAGE2_THRESHOLD && exposure < PALE_STAGE3_THRESHOLD) {
            if (exposure % PALE_STAGE2_DMG_INTERVAL < 5) {
                player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), PALE_STAGE2_DMG_AMOUNT);}}

        else if (exposure >= PALE_STAGE3_THRESHOLD && exposure < PALE_TERMINAL_THRESHOLD) {
            if (exposure % PALE_STAGE3_DMG_INTERVAL < 5) {
                player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), PALE_STAGE3_DMG_AMOUNT);}}

        else if (exposure >= PALE_TERMINAL_THRESHOLD) {
            if (exposure % PALE_TERMINAL_DMG_INTERVAL < 5) {
                player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), PALE_TERMINAL_DMG_AMOUNT);}}
    }
}
