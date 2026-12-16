package com.creeperclient.movement;

import com.creeperclient.config.Setting;
import com.creeperclient.modules.Module;
import net.minecraft.client.Minecraft;

/**
 * Modo "Toggle": usa la opcion nativa de Minecraft "Sprint: Toggle" (sin interferir con otros mods).
 * Modo "Always": mantiene el sprint pulsado mientras avanzas.
 */
public final class ToggleSprintModule extends Module {
    private final Setting.Choice behavior = add(new Setting.Choice("behavior", "Behavior", 0, "Toggle key", "Always sprint"));

    private Boolean savedToggle;

    public ToggleSprintModule() {
        super("togglesprint", "Toggle Sprint", "Activa el sprint con un toque o lo mantiene automaticamente al avanzar.", Category.MECHANIC, false, false);
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!enabled() || mc.player == null) {
            return;
        }
        var options = mc.options;
        if (behavior.get() == 0) {
            if (savedToggle == null) {
                savedToggle = options.toggleSprint().get();
            }
            if (!options.toggleSprint().get()) {
                options.toggleSprint().set(true);
            }
        } else {
            restore(mc);
            if (options.keyUp.isDown() && !options.keyShift.isDown()) {
                options.keySprint.setDown(true);
            }
        }
    }

    @Override
    protected void onDisable() {
        restore(Minecraft.getInstance());
    }

    private void restore(Minecraft mc) {
        if (savedToggle != null && mc.options != null) {
            mc.options.toggleSprint().set(savedToggle);
        }
        savedToggle = null;
    }
}
