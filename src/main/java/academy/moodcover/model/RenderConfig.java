package academy.moodcover.model;

import java.util.List;
import java.util.Objects;

public record RenderConfig(
        int width, int height, int iterations, long seed, String output, List<FunctionConfig> functions) {
    public RenderConfig {
        Objects.requireNonNull(output, "output не может быть null");
        Objects.requireNonNull(functions, "output не может быть null");

        if (width <= 0) {
            throw new IllegalArgumentException("width должна быть > 0");
        }

        if (height <= 0) {
            throw new IllegalArgumentException("height должна быть > 0");
        }

        if (iterations <= 0) {
            throw new IllegalArgumentException("iterations должна быть > 0");
        }

        if (!output.toLowerCase().endsWith(".png")) {
            throw new IllegalArgumentException("Формат входного файла должен быть .png");
        }

        if (functions.isEmpty()) {
            throw new IllegalArgumentException("Список функций не может быть пустым");
        }
    }
}
