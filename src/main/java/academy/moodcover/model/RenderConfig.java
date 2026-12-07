package academy.moodcover.model;

import java.util.List;

public record RenderConfig(
        int width,
        int height,
        int iterations,
        int threads,
        long seed,
        String output,
        List<FunctionConfig> functions,
        Palette palette,
        Preset preset) {
    public RenderConfig {
        if (width <= 0) {
            throw new IllegalArgumentException("width должна быть > 0");
        }
        if (height <= 0) {
            throw new IllegalArgumentException("height должна быть > 0");
        }
        if (iterations <= 0) {
            throw new IllegalArgumentException("iterations должна быть > 0");
        }
        if (threads <= 0) {
            throw new IllegalArgumentException("threads должна быть > 0");
        }
        if (output == null || !output.endsWith(".png")) {
            throw new IllegalArgumentException("output должен заканчиваться на .png");
        }
        if (functions == null || functions.isEmpty()) {
            throw new IllegalArgumentException("functions не может быть пустым");
        }
        if (palette == null) {
            throw new IllegalArgumentException("palette не может быть null");
        }
        if (preset == null) {
            throw new IllegalArgumentException("preset не может быть null");
        }
    }
}
