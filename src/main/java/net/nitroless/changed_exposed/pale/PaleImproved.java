package net.nitroless.changed_exposed.pale;

import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.nitroless.changed_exposed.ChangedExposedServerConfig;
import net.nitroless.changed_exposed.pale.util.ProximityChecks;
import net.nitroless.changed_exposed.pale.util.EquipmentChecks;
import net.nitroless.changed_exposed.player.PlayerDataUtil;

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

        int lightEntityExposureAmount = ProximityChecks.calculateNearbyEntityExposure(player).light();
        int heavyEntityExposureAmount = ProximityChecks.calculateNearbyEntityExposure(player).heavy();
        int lightBlockExposureAmount = ProximityChecks.calculateNearbyBlockExposure(player).light();
        int heavyBlockExposureAmount = ProximityChecks.calculateNearbyBlockExposure(player).heavy();
        int lightPlayerExposureAmount = ProximityChecks.calculateNearbyPlayerExposure(player).light();
        int heavyPlayerExposureAmount = ProximityChecks.calculateNearbyPlayerExposure(player).heavy();

        final int INFECTED_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_INFECTED_THRESHOLD.get()*20);

        // dont forget that i need this for threshold crossing messages!!
        PlayerDataUtil.setPreviousExposure(player, PlayerDataUtil.getExposure(player));

        // /////////////// //
        // update exposure //
        // /////////////// //
        int exposure = PlayerDataUtil.getExposure(player);
        int regression = PlayerDataUtil.getRegression(player);

        if (exposure > 0 && isTransfurred) // decrease if transfurred
            exposure--;
        if (exposure >= INFECTED_THRESHOLD && !isTransfurred && regression == 0) // increase if infected and not regressing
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
        // then save our values
        if (exposure < 0)
            exposure = 0;
        if (regression < 0)
            regression = 0;
        PlayerDataUtil.setRegression(player, regression);
        PlayerDataUtil.setExposure(player, exposure);



        // //////////////////// //
        // tick & apply effects //
        // //////////////////// //
        if (isTransfurred)
            return;

        final int STAGE1_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_STAGE1_THRESHOLD.get()*20);
        final int STAGE2_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_STAGE2_THRESHOLD.get()*20);
        final int STAGE3_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_STAGE3_THRESHOLD.get()*20);
        final int TERMINAL_THRESHOLD = (int)(ChangedExposedServerConfig.PALE_TERMINAL_THRESHOLD.get()*20);

        final int STAGE1_DMG_INTERVAL = (int)(ChangedExposedServerConfig.PALE_STAGE1_DMG_TIMER.get()*20);
        final int STAGE2_DMG_INTERVAL = (int)(ChangedExposedServerConfig.PALE_STAGE2_DMG_TIMER.get()*20);
        final int STAGE3_DMG_INTERVAL = (int)(ChangedExposedServerConfig.PALE_STAGE3_DMG_TIMER.get()*20);
        final int TERMINAL_DMG_INTERVAL = (int)(ChangedExposedServerConfig.PALE_TERMINAL_DMG_TIMER.get()*20);

        final float STAGE1_DMG_AMOUNT = ChangedExposedServerConfig.PALE_STAGE1_DMG.get();
        final float STAGE2_DMG_AMOUNT = ChangedExposedServerConfig.PALE_STAGE2_DMG.get();
        final float STAGE3_DMG_AMOUNT = ChangedExposedServerConfig.PALE_STAGE3_DMG.get();
        final float TERMINAL_DMG_AMOUNT = ChangedExposedServerConfig.PALE_TERMINAL_DMG.get();

        double REGRESSION_INTERVAL_MULT = ChangedExposedServerConfig.PALE_ACTIVE_REGRESSION_MULTIPLIER.get();
        if (regression > 0)
            REGRESSION_INTERVAL_MULT = 1;

        final DamageSource pale = ChangedDamageSources.PALE.source(player.level().registryAccess());

        // stage 1 effects
        if (exposure >= STAGE1_THRESHOLD && exposure < STAGE2_THRESHOLD) {
            if (exposure % STAGE1_DMG_INTERVAL*REGRESSION_INTERVAL_MULT < 5) {
                player.hurt(pale, STAGE1_DMG_AMOUNT);}}

        else if (exposure >= STAGE2_THRESHOLD && exposure < STAGE3_THRESHOLD) {
            if (exposure % STAGE2_DMG_INTERVAL*REGRESSION_INTERVAL_MULT < 5) {
                player.hurt(pale, STAGE2_DMG_AMOUNT);}}

        else if (exposure >= STAGE3_THRESHOLD && exposure < TERMINAL_THRESHOLD) {
            if (exposure % STAGE3_DMG_INTERVAL*REGRESSION_INTERVAL_MULT < 5) {
                player.hurt(pale, STAGE3_DMG_AMOUNT);}}

        else if (exposure >= TERMINAL_THRESHOLD) {
            if (exposure % TERMINAL_DMG_INTERVAL*REGRESSION_INTERVAL_MULT < 5) {
                player.hurt(pale, TERMINAL_DMG_AMOUNT);}}
    }
}
