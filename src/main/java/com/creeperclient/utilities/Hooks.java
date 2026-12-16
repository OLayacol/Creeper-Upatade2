package com.creeperclient.utilities;

/**
 * Indicadores de que los mixins realmente se ejecutaron. Si un hook nunca se activa en una version de
 * Minecraft, el modulo correspondiente se marca como NO DISPONIBLE en lugar de aparentar que funciona.
 */
public final class Hooks {
    public static volatile boolean fovSeen;
    public static volatile boolean turnSeen;
    public static volatile boolean cameraSeen;

    private Hooks() {
    }
}
