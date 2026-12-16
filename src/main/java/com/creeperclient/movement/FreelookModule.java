package com.creeperclient.movement;

import com.creeperclient.CreeperClient;
import com.creeperclient.config.Setting;
import com.creeperclient.modules.Module;
import com.creeperclient.modules.ModuleManager;
import com.creeperclient.utilities.Hooks;
import com.creeperclient.utilities.Mc;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

/**
 * Freelook: mueve solo la camara; la orientacion real del jugador (la que se envia al servidor) no cambia,
 * asi que no se modifica ningun paquete ni se obtiene ventaja de red.
 */
public final class FreelookModule extends Module {
    private final Setting.Int sensitivity = add(new Setting.Int("sensitivity", "Sensitivity", 100, 20, 300, 10, "%"));
    private final Setting.Choice mode = add(new Setting.Choice("mode", "Key mode", 0, "Hold", "Toggle"));
    private final Setting.Bool thirdPerson = add(new Setting.Bool("thirdperson", "Switch to third person", true));

    private static boolean active;
    private static float camYaw;
    private static float camPitch;
    private boolean toggled;
    private CameraType previous;

    public FreelookModule() {
        super("freelook", "Freelook", "Mira alrededor con la camara sin girar a tu personaje.", Category.MECHANIC, true, false);
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!enabled()) {
            while (CreeperClient.keyFreelook.consumeClick()) {
                // vaciar pulsaciones pendientes
            }
            return;
        }
        boolean free = Mc.screen() == null && mc.player != null;
        boolean want;
        if (mode.get() == 0) {
            want = free && CreeperClient.keyFreelook.isDown();
        } else {
            while (CreeperClient.keyFreelook.consumeClick()) {
                toggled = !toggled;
            }
            want = free && toggled;
        }
        if (want && !active) {
            start(mc);
        } else if (!want && active) {
            stop(mc);
        }
    }

    private void start(Minecraft mc) {
        camYaw = mc.player.getYRot();
        camPitch = mc.player.getXRot();
        previous = mc.options.getCameraType();
        if (thirdPerson.get() && previous.isFirstPerson()) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else {
            previous = null;
        }
        active = true;
    }

    private void stop(Minecraft mc) {
        if (previous != null) {
            mc.options.setCameraType(previous);
            previous = null;
        }
        active = false;
        toggled = false;
    }

    @Override
    protected void onDisable() {
        if (active) {
            stop(Minecraft.getInstance());
        }
    }

    @Override
    public String unavailableReason() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && active && (!Hooks.turnSeen || !Hooks.cameraSeen)) {
            return "HOOK INACTIVO";
        }
        return null;
    }

    public static boolean isActive() {
        FreelookModule f = ModuleManager.get(FreelookModule.class);
        return active && f != null && f.enabled();
    }

    public static float yaw() {
        return camYaw;
    }

    public static float pitch() {
        return camPitch;
    }

    /** Llamado desde EntityMixin con el giro del raton. Devuelve true si se uso para la camara. */
    public static boolean handleTurn(double yRot, double xRot) {
        FreelookModule f = ModuleManager.get(FreelookModule.class);
        if (!active || f == null || !f.enabled()) {
            return false;
        }
        float s = f.sensitivity.get() / 100f * 0.15f;
        camYaw += (float) yRot * s;
        camPitch = Math.max(-90f, Math.min(90f, camPitch + (float) xRot * s));
        return true;
    }
}
