package net.nitroless.changed_exposed.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class DebugPacketSlow {
    private final boolean cured_state;
    private final int light_protection_amount;
    private final int heavy_protection_amount;

    public DebugPacketSlow(boolean cured_state, int light_protection_amount, int heavy_protection_amount) {
        this.cured_state = cured_state;
        this.light_protection_amount = light_protection_amount;
        this.heavy_protection_amount = heavy_protection_amount;
    }

    public DebugPacketSlow(FriendlyByteBuf buf) {
        this.cured_state = buf.readBoolean();
        this.light_protection_amount = buf.readInt();
        this.heavy_protection_amount = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(cured_state);
        buf.writeInt(light_protection_amount);
        buf.writeInt(heavy_protection_amount);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            DebugDataClientHolder.setCured(this.cured_state);
            DebugDataClientHolder.setLightProtected(this.light_protection_amount);
            DebugDataClientHolder.setHeavyProtected(this.heavy_protection_amount);
        });
        context.setPacketHandled(true);
        return true;
    }
}
