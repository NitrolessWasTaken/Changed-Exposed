package net.nitroless.changed_exposed.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.nitroless.changed_exposed.ChangedExposed;
import net.nitroless.changed_exposed.ChangedExposedServerConfig;
import net.nitroless.changed_exposed.network.DebugNetworkChannel;
import net.nitroless.changed_exposed.network.DebugPacketSlow;
import net.nitroless.changed_exposed.network.DebugPacketFast;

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
    public static int getLightProtection(Player player) {
        return player.getCapability(PlayerDataProvider.PLAYER_DATA).map(IPlayerData::getLightProtection).orElse(0);
    }
    public static int getHeavyProtection(Player player) {
        return player.getCapability(PlayerDataProvider.PLAYER_DATA).map(IPlayerData::getHeavyProtection).orElse(0);
    }

    public static void setExposure(Player player, int amount) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
            if (amount == data.getExposure()) return;
            data.setExposure(amount);
            if (player instanceof ServerPlayer serverPlayer && ChangedExposedServerConfig.DEBUG.get()) {
                syncFast(serverPlayer);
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
                syncFast(serverPlayer);
            }
        });
    }
    public static void setCuredState(Player player, boolean result) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
            if (result == data.getCuredState()) return;
            data.setCuredState(result);
            if (player instanceof ServerPlayer serverPlayer && ChangedExposedServerConfig.DEBUG.get()) {
                syncSlow(serverPlayer);
            }
        });
    }
    public static void setLightProtection(Player player, int result) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
            if (result == data.getLightProtection()) return;
            data.setLightProtection(result);
            if (player instanceof ServerPlayer serverPlayer && ChangedExposedServerConfig.DEBUG.get()) {
                syncSlow(serverPlayer);
            }
        });
    }
    public static void setHeavyProtection(Player player, int result) {
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
            if (result == data.getHeavyProtection()) return;
            data.setHeavyProtection(result);
            if (player instanceof ServerPlayer serverPlayer && ChangedExposedServerConfig.DEBUG.get()) {
                syncSlow(serverPlayer);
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

    public static void syncFast(ServerPlayer player) {
        int exposure =  getExposure(player);
        int regression =  getRegression(player);
        DebugNetworkChannel.sendToPlayer(new DebugPacketFast(exposure, regression), player);
        if (ChangedExposedServerConfig.LOG_PACKETS.get())
            ChangedExposed.LOGGER.debug("Packet sent to " + player.getDisplayName().getString() + " containing values: " +  exposure + ", " + regression);
    }

    public static void syncSlow(ServerPlayer player) {
        boolean cured = getCuredState(player);
        int lightProtection = getLightProtection(player);
        int heavyProtection = getHeavyProtection(player);
        DebugNetworkChannel.sendToPlayer(new DebugPacketSlow(cured, lightProtection, heavyProtection), player);
        if (ChangedExposedServerConfig.LOG_PACKETS.get())
            ChangedExposed.LOGGER.debug("Packet sent to " + player.getDisplayName().getString() + " containing values: " + cured + ", " + lightProtection + ", " + heavyProtection);
    }
}
