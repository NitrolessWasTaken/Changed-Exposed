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
    // update again: i'll likely be using this to check when we crossed threshold boundaries and display messages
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
        final int lightProtectionAmount = EquipmentChecks.countLightPaleProtection(player);
        final int heavyProtectionAmount = EquipmentChecks.countHeavyPaleProtection(player);

        int lightEntityExposureAmount = ProximityChecks.entityProximityLightExposureAmount(player);
        int heavyEntityExposureAmount = ProximityChecks.entityProximityHeavyExposureAmount(player);
        int lightBlockExposureAmount = ProximityChecks.blockProximityLightExposureAmount(player);
        int heavyBlockExposureAmount = ProximityChecks.blockProximityHeavyExposureAmount(player);
        int lightPlayerExposureAmount = ProximityChecks.playerProximityExposureAmount(player).getFirst();
        int heavyPlayerExposureAmount = ProximityChecks.playerProximityExposureAmount(player).getSecond();

        final int PALE_INFECTED_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_INFECTED_THRESHOLD.get()*20);
        final int PALE_STAGE1_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_STAGE1_THRESHOLD.get()*20);
        final int PALE_STAGE2_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_STAGE2_THRESHOLD.get()*20);
        final int PALE_STAGE3_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_STAGE3_THRESHOLD.get()*20);
        final int PALE_TERMINAL_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_TERMINAL_THRESHOLD.get()*20);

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

        // dont forget that i need this for threshold crossing messages!!
        PlayerDataUtil.setPreviousExposure(player, PlayerDataUtil.getExposure(player));

        // /////////////// //
        // update exposure //
        // /////////////// //
        int exposure = PlayerDataUtil.getExposure(player);
        int regression = PlayerDataUtil.getRegression(player);

        if (exposure > 0 && isTransfurred) // decrease if transfurred
            exposure--;
        if (exposure >= PALE_INFECTED_THRESHOLD && !isTransfurred && regression == 0) // increase if infected and not regressing
            exposure++;
        if (exposure > 0 && regression > 0) { // decrease if regressing
            exposure--;
            regression--;
        }

        final int totalLightExposure = lightBlockExposureAmount+lightEntityExposureAmount+lightPlayerExposureAmount;
        final int totalHeavyExposure = heavyBlockExposureAmount+heavyEntityExposureAmount+heavyPlayerExposureAmount;

        if (heavyProtectionAmount == 0)
            exposure += totalLightExposure - lightProtectionAmount;
        exposure += totalHeavyExposure*2 - lightProtectionAmount - heavyProtectionAmount*2;


        // jump back to zero in case we end up in the negatives before saving the values
        if (exposure < 0)
            exposure = 0;
        if (regression < 0)
            regression = 0;
        PlayerDataUtil.setRegression(player, regression);
        PlayerDataUtil.setExposure(player, exposure);



        // //////////////////// //
        // tick & apply effects //
        // //////////////////// //
        // TODO: review, apply regression divider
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
