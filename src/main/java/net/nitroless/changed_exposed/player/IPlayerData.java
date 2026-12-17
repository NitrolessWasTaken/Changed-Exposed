package net.nitroless.changed_exposed.player;

import net.minecraft.server.level.ServerPlayer;

public interface IPlayerData {
    int getExposure();
    void setExposure(int exposure);

    int getExposurePrev();
    void setExposurePrev(int exposurePrev);

    int getRegression();
    void setRegression(int regression);

    boolean getCuredState();
    void setCuredState(boolean isCured);

    boolean getLightProtected();
    void setLightProtected(boolean isLightProtected);

    boolean getHeavyProtected();
    void setHeavyProtected(boolean isHeavyProtected);
}
