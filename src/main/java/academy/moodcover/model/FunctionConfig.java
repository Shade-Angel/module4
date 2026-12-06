package academy.moodcover.model;

import java.util.Objects;

public record FunctionConfig(String name, double weight, AffineParams affine) {
    public FunctionConfig {
        Objects.requireNonNull(name, "name не может быть равен null");
        Objects.requireNonNull(affine, "affine не может быть равен null");
        if (weight <= 0) {
            throw new IllegalArgumentException("Weigth почем-то меньше или равен 0");
        }
    }
}
