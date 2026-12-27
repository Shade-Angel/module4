package academy.moodcover.model;

import java.util.List;

public enum Preset {
    CHILL("chill", Palette.COLD, "sinusoidal,swirl"),
    ENERGY("energy", Palette.NEON, "swirl,horseshoe"),
    FOCUS("focus", Palette.PASTEL, "linear,sinusoidal"),
    PARTY("party", Palette.WARM, "horseshoe,swirl");

    private final String name;
    private final Palette defaultPalette;
    private final String defaultFunctions;

    Preset(String name, Palette defaultPalette, String defaultFunctions) {
        this.name = name;
        this.defaultPalette = defaultPalette;
        this.defaultFunctions = defaultFunctions;
    }

    public Palette getDefaultPalette() {
        return defaultPalette;
    }

    public List<String> getDefaultFunctions() {
        return List.of(defaultFunctions.split(","));
    }

    public static Preset fromString(String name) {
        for (Preset preset : values()) {
            if (preset.name.equalsIgnoreCase(name)) {
                return preset;
            }
        }
        throw new IllegalArgumentException("Неизвестный пресет: " + name);
    }
}
