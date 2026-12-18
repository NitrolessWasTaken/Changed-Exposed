package net.nitroless.changed_exposed.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.nitroless.changed_exposed.ChangedExposed;
import net.nitroless.changed_exposed.ChangedExposedServerConfig;
import net.nitroless.changed_exposed.network.DebugNetworkChannel;
import net.nitroless.changed_exposed.network.SyncDebugBools;
import net.nitroless.changed_exposed.network.SyncDebugNumbers;

// NOTE: this is data available to the server. the client cant see this.
// not to be confused with DebugDataClientHolder

public class PlayerDataUtil {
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
    public static boolean getLightProtection(Player player) {
        return player.getCapability(PlayerDataProvider.PLAYER_DATA).map(IPlayerData::getLightProtected).orElse(false);
    }
    public static boolean getHeavyProtection(Player player) {
        return player.getCapability(PlayerDataProvider.PLAYER_DATA).map(IPlayerData::getHeavyProtected).orElse(false);
    }

    public static void setExposure(Player player, int amount) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
            if (amount == data.getExposure()) return;
            data.setExposure(amount);
            if (player instanceof ServerPlayer serverPlayer && ChangedExposedServerConfig.DEBUG.get()) {
                syncIntegers(serverPlayer);
            }
        });
    }
    public static void setPreviousExposure(Player player, int amount) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
            if (amount == data.getExposurePrev()) return;
            data.setExposurePrev(amount);
        });
    }
    public static void setRegression(Player player, int amount) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
            if (amount == data.getRegression()) return;
            data.setRegression(amount);
            if (player instanceof ServerPlayer serverPlayer && ChangedExposedServerConfig.DEBUG.get()) {
                syncIntegers(serverPlayer);
            }
        });
    }
    public static void setCuredState(Player player, boolean result) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
            if (result == data.getCuredState()) return;
            data.setCuredState(result);
            if (player instanceof ServerPlayer serverPlayer && ChangedExposedServerConfig.DEBUG.get()) {
                syncBooleans(serverPlayer);
            }
        });
    }
    public static void setLightProtection(Player player, boolean result) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
            if (result == data.getLightProtected()) return;
            data.setLightProtected(result);
            if (player instanceof ServerPlayer serverPlayer && ChangedExposedServerConfig.DEBUG.get()) {
                syncBooleans(serverPlayer);
            }
        });
    }
    public static void setHeavyProtection(Player player, boolean result) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
            if (result == data.getHeavyProtected()) return;
            data.setHeavyProtected(result);
            if (player instanceof ServerPlayer serverPlayer && ChangedExposedServerConfig.DEBUG.get()) {
                syncBooleans(serverPlayer);
            }
        });
    }

    public static void addExposure(Player player, int amount) {
        int currentExposure = getExposure(player);
        setExposure(player, currentExposure + amount);
    }

    public static void addRegression(Player player, int amount) {
        int currentRegression = PlayerDataUtil.getRegression(player);
        setRegression(player, currentRegression + amount);
    }

    public static void removeExposure(Player player, int amount) {
        int currentExposure = getExposure(player);
        setExposure(player, currentExposure - amount);
    }

    public static void removeRegression(Player player, int amount) {
        int currentRegression = PlayerDataUtil.getRegression(player);
        setRegression(player, currentRegression - amount);
    }

    public static void syncIntegers(ServerPlayer player) {
        int exposure =  getExposure(player);
        int regression =  getRegression(player);
        DebugNetworkChannel.sendToPlayer(new SyncDebugNumbers(exposure, regression), player);
        if (ChangedExposedServerConfig.LOG_PACKETS.get())
            ChangedExposed.LOGGER.debug("Packet sent to " + player.getDisplayName().getString() + " containing values: " +  exposure + ", " + regression);
    }

    public static void syncBooleans(ServerPlayer player) {
        boolean cured = getCuredState(player);
        boolean lightProtected = getLightProtection(player);
        boolean heavyProtected = getHeavyProtection(player);
        DebugNetworkChannel.sendToPlayer(new SyncDebugBools(cured, lightProtected, heavyProtected), player);
        if (ChangedExposedServerConfig.LOG_PACKETS.get())
            ChangedExposed.LOGGER.debug("Packet sent to " + player.getDisplayName().getString() + " containing values: " + cured + ", " + lightProtected + ", " + heavyProtected);
    }
}
