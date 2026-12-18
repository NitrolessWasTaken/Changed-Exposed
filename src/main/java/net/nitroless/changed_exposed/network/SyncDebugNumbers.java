package net.nitroless.changed_exposed.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncDebugNumbers {
    private final int exposure;
    private final int regression;

    public SyncDebugNumbers(int exposure, int regression) {
        this.exposure = exposure;
        this.regression = regression;
    }

    public SyncDebugNumbers(FriendlyByteBuf buf) {
        this.exposure = buf.readInt();
        this.regression = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(exposure);
        buf.writeInt(regression);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            DebugDataClientHolder.setExposure(this.exposure);
            DebugDataClientHolder.setRegression(this.regression);
        });
        context.setPacketHandled(true);
        return true;
    }
}
