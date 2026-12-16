package com.creeperclient.mixin;

import com.creeperclient.movement.FreelookModule;
import com.creeperclient.utilities.Hooks;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true, require = 0)
    private void creeperclient$freelookTurn(double yRot, double xRot, CallbackInfo ci) {
        if ((Object) this == Minecraft.getInstance().player) {
            Hooks.turnSeen = true;
            if (FreelookModule.handleTurn(yRot, xRot)) {
                ci.cancel();
            }
        }
    }
}
