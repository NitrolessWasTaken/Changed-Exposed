package net.nitroless.changed_exposed.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.nitroless.changed_exposed.ChangedExposed;

public class DebugNetworkChannel {
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ChangedExposed.MODID, "debug"), () -> "1", "1"::equals, "1"::equals
    );

    private static int id = 0;
    private static int getId() {
        return id++;
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void register() {
        INSTANCE.messageBuilder(SyncDebugNumbers.class, getId(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncDebugNumbers::new)
                .encoder(SyncDebugNumbers::toBytes)
                .consumerMainThread(SyncDebugNumbers::handle)
                .add();

        INSTANCE.messageBuilder(SyncDebugBools.class, getId(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncDebugBools::new)
                .encoder(SyncDebugBools::toBytes)
                .consumerMainThread(SyncDebugBools::handle)
                .add();
    }
}
