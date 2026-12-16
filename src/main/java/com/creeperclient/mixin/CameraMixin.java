package com.creeperclient.mixin;

import com.creeperclient.movement.FreelookModule;
import com.creeperclient.utilities.Hooks;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private float creeperclient$yaw(float yaw) {
        Hooks.cameraSeen = true;
        return FreelookModule.isActive() ? FreelookModule.yaw() : yaw;
    }

    @ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private float creeperclient$pitch(float pitch) {
        return FreelookModule.isActive() ? FreelookModule.pitch() : pitch;
    }
}
