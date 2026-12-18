package net.nitroless.changed_exposed.mixin.changed.nerfs;

import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChangedEntity.class)
public class ChangedEntityMixin {
    @Inject(method = "setAttributes", at = @At("TAIL"), remap = false)
    private void setAttributes(AttributeMap attributes, CallbackInfo ci) {
        attributes.getInstance(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier("LATEX_NERF", 0.5, AttributeModifier.Operation.MULTIPLY_BASE));
        attributes.getInstance(Attributes.ATTACK_DAMAGE).setBaseValue(1.0F);
    }
}
