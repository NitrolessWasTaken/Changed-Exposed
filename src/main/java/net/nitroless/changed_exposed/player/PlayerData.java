package net.nitroless.changed_exposed.player;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.INBTSerializable;
import net.nitroless.changed_exposed.network.NetworkChannel;
import net.nitroless.changed_exposed.network.SyncDebugBools;
import net.nitroless.changed_exposed.network.SyncDebugNumbers;

public class PlayerData implements IPlayerData, INBTSerializable<CompoundTag> {
    private int exposure;
    private int exposurePrev;
    private int regression;
    private boolean isCured;
    private boolean isLightProtected;
    private boolean isHeavyProtected;

    @Override
    public int getExposurePrev() {return exposurePrev;}
    @Override
    public int getExposure() {return exposure;}
    @Override
    public int getRegression() {return regression;}
    @Override
    public boolean getCuredState() {return isCured;}
    @Override
    public boolean getLightProtected() {return isLightProtected;}
    @Override
    public boolean getHeavyProtected() {return isHeavyProtected;}


    @Override
    public void setExposure(int exposure) {
        this.exposure = exposure;
    }
    @Override
    public void setExposurePrev(int exposurePrev) {
        this.exposurePrev = exposurePrev;
    }
    @Override
    public void setRegression(int regression) {
        this.regression = regression;
    }
    @Override
    public void setCuredState(boolean isCured) {
        this.isCured = isCured;
    }
    @Override
    public void setLightProtected(boolean isLightProtected) {
        this.isLightProtected = isLightProtected;
    }
    @Override
    public void setHeavyProtected(boolean isHeavyProtected) {
        this.isHeavyProtected = isHeavyProtected;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("exposure", this.exposure);
        tag.putInt("exposurePrev", this.exposurePrev);
        tag.putBoolean("isCured", this.isCured);
        tag.putBoolean("isLightProtected", this.isLightProtected);
        tag.putBoolean("isHeavyProtected", this.isHeavyProtected);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        this.exposure = nbt.getInt("exposure");
        this.exposurePrev = nbt.getInt("exposurePrev");
        this.isCured = nbt.getBoolean("isCured");
        this.isLightProtected = nbt.getBoolean("isLightProtected");
        this.isHeavyProtected = nbt.getBoolean("isHeavyProtected");
    }
}
