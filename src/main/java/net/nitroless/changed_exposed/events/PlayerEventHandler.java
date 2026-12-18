package net.nitroless.changed_exposed.events;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.nitroless.changed_exposed.ChangedExposed;
import net.nitroless.changed_exposed.ChangedExposedServerConfig;
import net.nitroless.changed_exposed.player.PlayerDataProvider;
import net.nitroless.changed_exposed.player.PlayerDataUtil;

public class PlayerEventHandler {
    @Mod.EventBusSubscriber(modid = ChangedExposed.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class PlayerEvents {

        @SubscribeEvent
        public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                if (!event.getObject().getCapability(PlayerDataProvider.PLAYER_DATA).isPresent())
                    event.addCapability(new ResourceLocation(ChangedExposed.MODID, "player_data"), new PlayerDataProvider());
            }
        }
        @SubscribeEvent
        public static void onPlayerCloned(PlayerEvent.Clone event) {
            if (event.isWasDeath()) {
                event.getOriginal().getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(oldData -> {
                    event.getEntity().getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(newData -> {
                        newData.setCuredState(oldData.getCuredState());
                        if (!ChangedExposedServerConfig.PALE_CLEAR_ON_DEATH.get()) {
                            // coulda put it in one line but ew
                            final int amount = (int)(ChangedExposedServerConfig.PALE_REGRESS_ON_DEATH_AMOUNT.get()*20);
                            newData.setExposure(oldData.getExposure() - amount);
                        }
                    });
                });
            }
        }

        @SubscribeEvent
        public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                PlayerDataUtil.syncIntegers(serverPlayer);
                PlayerDataUtil.syncBooleans(serverPlayer);
            }
        }
    }
}
