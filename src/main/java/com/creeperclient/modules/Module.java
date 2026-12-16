package com.creeperclient.modules;

import com.creeperclient.config.ConfigManager;
import com.creeperclient.config.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Base de todos los modulos: interruptor, ajustes y (de)serializacion. */
public abstract class Module {
    public enum Category { HUD, SERVER, MECHANIC }

    public final String id;
    public final String name;
    public final String description;
    public final Category category;
    public final boolean isNew;

    private final boolean defaultEnabled;
    private boolean enabled;
    private final List<Setting<?>> settings = new ArrayList<>();

    protected Module(String id, String name, String description, Category category, boolean isNew, boolean defaultEnabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.isNew = isNew;
        this.defaultEnabled = defaultEnabled;
        this.enabled = defaultEnabled;
    }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public List<Setting<?>> settings() {
        return Collections.unmodifiableList(settings);
    }

    public boolean enabled() {
        return enabled;
    }

    public void setEnabled(boolean value) {
        if (enabled == value) {
            return;
        }
        enabled = value;
        ConfigManager.markDirty();
        if (value) {
            onEnable();
        } else {
            onDisable();
        }
    }

    /** Para el cierre del juego: ejecuta onDisable() (restaura opciones) sin cambiar lo que se guarda en el perfil. */
    public void setEnabledSilently(boolean value) {
        if (enabled == value) {
            return;
        }
        enabled = value;
        if (!value) {
            onDisable();
        }
    }

    public void toggle() {
        if (unavailableReason() == null) {
            setEnabled(!enabled);
        }
    }

    /** Se llama en cada tick del cliente (esten activos o no). Los modulos comprueban enabled() ellos mismos. */
    public void onTick(Minecraft mc) {
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    /** Texto si el modulo no puede funcionar ahora mismo (por ejemplo un hook inactivo); null si esta disponible. */
    public String unavailableReason() {
        return null;
    }

    public void resetToDefaults() {
        for (Setting<?> s : settings) {
            s.reset();
        }
        setEnabled(defaultEnabled);
    }

    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("enabled", enabled);
        JsonObject s = new JsonObject();
        for (Setting<?> setting : settings) {
            s.add(setting.key, setting.toJson());
        }
        o.add("settings", s);
        writeExtra(o);
        return o;
    }

    public void fromJson(JsonObject o) {
        JsonElement en = o.get("enabled");
        if (en != null && en.isJsonPrimitive()) {
            setEnabled(en.getAsBoolean());
        }
        JsonElement se = o.get("settings");
        if (se != null && se.isJsonObject()) {
            JsonObject so = se.getAsJsonObject();
            for (Setting<?> setting : settings) {
                if (so.has(setting.key)) {
                    setting.fromJson(so.get(setting.key));
                }
            }
        }
        readExtra(o);
    }

    protected void writeExtra(JsonObject o) {
    }

    protected void readExtra(JsonObject o) {
    }
}
