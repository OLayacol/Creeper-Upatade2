package com.creeperclient.mixin;

import com.creeperclient.combat.ZoomModule;
import com.creeperclient.utilities.Hooks;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void creeperclient$zoom(CallbackInfoReturnable<Float> cir) {
        Hooks.fovSeen = true;
        cir.setReturnValue(ZoomModule.applyFov(cir.getReturnValueF()));
    }
}
