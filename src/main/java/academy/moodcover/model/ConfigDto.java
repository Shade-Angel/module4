package academy.moodcover.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ConfigDto(
        Integer width,
        Integer height,
        Integer iterations,
        Long seed,
        Integer threads,
        String output,
        String preset,
        String palette,
        List<FunctionDto> functions,
        List<AffineParams> affineParams) {
    public record FunctionDto(String name, Double weight) {}
}
