package net.nitroless.changed_exposed.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncDebugBools {
    private final boolean cured_state;
    private final boolean light_protected;
    private final boolean heavy_protected;

    public SyncDebugBools(boolean cured_state, boolean light_protected, boolean heavy_protected) {
        this.cured_state = cured_state;
        this.light_protected = light_protected;
        this.heavy_protected = heavy_protected;
    }

    public SyncDebugBools(FriendlyByteBuf buf) {
        this.cured_state = buf.readBoolean();
        this.light_protected = buf.readBoolean();
        this.heavy_protected = buf.readBoolean();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(cured_state);
        buf.writeBoolean(light_protected);
        buf.writeBoolean(heavy_protected);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            DebugDataClientHolder.setCured(this.cured_state);
            DebugDataClientHolder.setLightProtected(this.light_protected);
            DebugDataClientHolder.setHeavyProtected(this.heavy_protected);
        });
        context.setPacketHandled(true);
        return true;
    }
}
