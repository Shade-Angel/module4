package academy.moodcover.model;

import java.awt.Color;

public enum Palette {
    WARM("warm"),
    COLD("cold"),
    NEON("neon"),
    PASTEL("pastel"),
    MONO("mono");

    private static final float HUE_WARM_BASE = 0.05f;
    private static final float HUE_WARM_STEP = 0.1f;
    private static final float HUE_COLD_BASE = 0.5f;
    private static final float HUE_COLD_STEP = 0.2f;
    private static final float HUE_NEON_BASE = 0.8f;
    private static final float HUE_NEON_STEP = 0.15f;
    private static final float HUE_PASTEL_BASE = 0.1f;
    private static final float HUE_PASTEL_STEP = 0.05f;
    private static final float HUE_MONO = 0.0f;
    private static final float SAT_MONO = 0.0f;
    private static final float SAT_PASTEL = 0.4f;
    private static final float SAT_DEFAULT = 0.8f;
    private static final float BRI_MONO = 0.6f;
    private static final float BRI_DEFAULT = 0.9f;

    private final String name;

    Palette(String name) {
        this.name = name;
    }

    public Color getColor(int functionIndex, int totalFunctions) {
        if (totalFunctions <= 0) {
            throw new IllegalArgumentException("totalFunctions должна быть > 0");
        }
        if (functionIndex < 0 || functionIndex >= totalFunctions) {
            throw new IllegalArgumentException("functionIndex вне диапазона");
        }

        float hue =
                switch (this) {
                    case WARM -> HUE_WARM_BASE + HUE_WARM_STEP * functionIndex / totalFunctions;
                    case COLD -> HUE_COLD_BASE + HUE_COLD_STEP * functionIndex / totalFunctions;
                    case NEON -> HUE_NEON_BASE + HUE_NEON_STEP * functionIndex / totalFunctions;
                    case PASTEL -> HUE_PASTEL_BASE + HUE_PASTEL_STEP * functionIndex / totalFunctions;
                    case MONO -> HUE_MONO;
                };

        float saturation =
                switch (this) {
                    case MONO -> SAT_MONO;
                    case PASTEL -> SAT_PASTEL;
                    default -> SAT_DEFAULT;
                };

        float brightness = this == MONO ? BRI_MONO : BRI_DEFAULT;

        return Color.getHSBColor(hue, saturation, brightness);
    }

    public static Palette fromString(String name) {
        for (Palette palette : values()) {
            if (palette.name.equalsIgnoreCase(name)) {
                return palette;
            }
        }
        throw new IllegalArgumentException("Неизвестная палитра: " + name);
    }
}
