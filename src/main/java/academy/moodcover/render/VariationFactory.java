package academy.moodcover.render;

import academy.moodcover.model.FunctionConfig;
import academy.moodcover.variation.HorseshoeVariation;
import academy.moodcover.variation.LinearVariation;
import academy.moodcover.variation.SinusoidalVariation;
import academy.moodcover.variation.SphericalVariation;
import academy.moodcover.variation.SwirlVariation;
import academy.moodcover.variation.Variation;
import java.util.List;

public final class VariationFactory {
    private VariationFactory() {}

    public static List<Variation> createAll(List<FunctionConfig> functions) {
        return functions.stream().map(f -> create(f.name())).toList();
    }

    public static Variation create(String name) {
        return switch (name.toLowerCase()) {
            case "linear" -> new LinearVariation();
            case "sinusoidal" -> new SinusoidalVariation();
            case "spherical" -> new SphericalVariation();
            case "swirl" -> new SwirlVariation();
            case "hourseshoe" -> new HorseshoeVariation();
            default -> throw new IllegalArgumentException("Была передана неизвестная трансформация" + name);
        };
    }
}
