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

import java.util.concurrent.atomic.AtomicInteger;

import static net.ltxprogrammer.changed.process.Pale.getPaleExposure;
import static net.ltxprogrammer.changed.process.Pale.isCured;

public class PaleImproved {

    public static int getExposure(Player player) {
        return player.getCapability(PlayerDataProvider.PLAYER_DATA).map(IPlayerData::getExposure).orElse(0);
    }

    public static int getPreviousExposure(Player player) {
        return player.getCapability(PlayerDataProvider.PLAYER_DATA).map(IPlayerData::getExposurePrev).orElse(0);
    }

    public static int getRegression(Player player) {
        return player.getCapability(PlayerDataProvider.PLAYER_DATA).map(IPlayerData::getRegression).orElse(0);
    }

    public static boolean getCuredState(Player player) {
        return player.getCapability(PlayerDataProvider.PLAYER_DATA).map(IPlayerData::getCuredState).orElse(false);
    }

    public static void setExposure(Player player, int amount) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(exposure -> {
            exposure.setExposure(amount);
        });
    }

    public static void setPreviousExposure(Player player, int amount) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(exposurePrev -> {
            exposurePrev.setExposurePrev(amount);
        });
    }

    public static void setRegression(Player player, int amount) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(regression -> {
            regression.setRegression(amount);
        });
    }

    public static void setCuredState(Player player, boolean result) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(curedState -> {
            curedState.setCuredState(result);
        });
    }

    // now the fun part

    public static void tickRegression(Player player) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(regression -> {
            if (getRegression(player) > 0) {
                // unnecesarry variables but it makes things more readable
                final int regressionRegression = regression.getRegression();
                final int exposureRegression = regression.getExposure();
                regression.setRegression(regressionRegression - 1);
                regression.setExposure(exposureRegression - 1);
            }});
    }

    public static void curePale(Player player) {setCuredState(player, true);}

    public static void uncurePale(Player player) {setCuredState(player, false);}

    public static boolean tryCurePale(Player player) {
        boolean result = false;
        int chance = ChangedExposedServerConfig.PALE_CURE_CHANCE.get();
        int roll = Math.toIntExact(Math.round(Math.random() * 100));

        if (roll < chance) {
            result = true;
            curePale(player);
        }
        return result;
    }

    // not sure if i should do it like this yet
    public static void checkAndTryToSendStatusMessage(Player player, int currentExposure, int previousExposure) {}

    public static void tickPaleButAwesome(Player player) {
        if (isCured(player))
            return;
        if (!player.level().getGameRules().getBoolean(ChangedGameRules.RULE_DO_PALE))
            return;
        if (player.isCreative() || player.isSpectator())
            return;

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

        // doing this early to save the last value
        // really hoping this works how i think it does
        setPreviousExposure(player, getExposure(player));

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
            int otherExposure = Pale.getPaleExposure(thatPlayer);
            if (otherExposure < PALE_INFECTED_THRESHOLD)
                return;
            if (otherExposure >= PALE_STAGE1_THRESHOLD) {
                if (!isLightProtected && !isHeavyProtected)
                    localExposure.addAndGet(1);
                else if (getPaleExposure(player) < PALE_INFECTED_THRESHOLD - 200) // gas mask prevents threshold cross
                    localExposure.addAndGet(1);
            }
            if (otherExposure >= PALE_STAGE2_THRESHOLD)
                localExposure.addAndGet(1);
            if (otherExposure >= PALE_STAGE3_THRESHOLD)
                localExposure.addAndGet(1);
        });

        int exposure = getPaleExposure(player);

        exposure += localExposure.getAcquire();
        if (exposure > 0 && isTransfurred)
            exposure--;
        if (exposure >= PALE_INFECTED_THRESHOLD && !isTransfurred)
            exposure++;


        Pale.setPaleExposure(player, exposure);

        if (ProcessTransfur.isPlayerTransfurred(player))
            return;

        // TODO: implement damage config values + review
        // VVV effects VVV
        if (exposure >= PALE_STAGE1_THRESHOLD && exposure < PALE_STAGE2_THRESHOLD) {
            if (exposure % PALE_STAGE1_DMG_INTERVAL < 5) { // 1 Heart per 5 minutes
                player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), PALE_STAGE1_DMG_AMOUNT);
            }
        } else if (exposure >= PALE_STAGE2_THRESHOLD && exposure < PALE_STAGE3_THRESHOLD) {
            if (exposure % PALE_STAGE2_DMG_INTERVAL < 5) { // 1 Heart per 2.5 minutes
                player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), PALE_STAGE2_DMG_AMOUNT);
            }
        } else if (exposure >= PALE_STAGE3_THRESHOLD && exposure < PALE_TERMINAL_THRESHOLD) {
            if (exposure % PALE_STAGE3_DMG_INTERVAL < 5) { // 1 Heart per 1 minute
                player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), PALE_STAGE3_DMG_AMOUNT);
            }
        } else if (exposure >= PALE_TERMINAL_THRESHOLD) {
            if (exposure % PALE_TERMINAL_DMG_INTERVAL < 5) { // 1 Heart per 10 seconds
                player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), PALE_TERMINAL_DMG_AMOUNT);
            }
        }

        if (ChangedExposedServerConfig.DEBUG.get()) {
            if (isCured(player))
                player.displayClientMessage(Component.translatable("changed_exposed.debug.cured"), true);
            else
                player.displayClientMessage(Component.literal(String.valueOf(exposure)), true);
        }
    }
}
