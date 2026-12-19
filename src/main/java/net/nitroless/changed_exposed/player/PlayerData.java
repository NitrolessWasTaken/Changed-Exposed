package net.nitroless.changed_exposed.player;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;

public class PlayerData implements IPlayerData, INBTSerializable<CompoundTag> {
    private int exposure;
    private int exposurePrev;
    private int regression;
    private boolean isCured;
    private int lightProtectionAmount;
    private int heavyProtectionAmount;
    private int lightProtectionModifier;
    private int heavyProtectionModifier;

    @Override
    public int getExposurePrev() {return exposurePrev;}
    @Override
    public int getExposure() {return exposure;}
    @Override
    public int getRegression() {return regression;}
    @Override
    public boolean getCuredState() {return isCured;}
    @Override
    public int getLightProtection() {return lightProtectionAmount;}
    @Override
    public int getHeavyProtection() {return heavyProtectionAmount;}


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
    public void setLightProtection(int lightProtection) {
        this.lightProtectionAmount = lightProtection;
    }
    @Override
    public void setHeavyProtection(int heavyProtection) {
        this.heavyProtectionAmount = heavyProtection;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("exposure", this.exposure);
        tag.putInt("exposurePrev", this.exposurePrev);
        tag.putBoolean("isCured", this.isCured);
        tag.putInt("lightProtectionAmount", this.lightProtectionAmount);
        tag.putInt("heavyProtection", this.heavyProtectionAmount);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        this.exposure = nbt.getInt("exposure");
        this.exposurePrev = nbt.getInt("exposurePrev");
        this.isCured = nbt.getBoolean("isCured");
        this.lightProtectionAmount = nbt.getInt("lightProtectionAmount");
        this.heavyProtectionAmount = nbt.getInt("heavyProtectionAmount");
    }
}
