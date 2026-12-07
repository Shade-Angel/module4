package academy.moodcover.model;

public enum Preset {
    CHILL("chill"),
    ENERGY("energy"),
    FOCUS("focus"),
    PARTY("party");

    private final String name;

    Preset(String name) {
        this.name = name;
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
