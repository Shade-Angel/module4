package academy.moodcover.config;

import academy.moodcover.model.AffineParams;
import academy.moodcover.model.ConfigDto;
import academy.moodcover.model.FunctionConfig;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class FunctionParser {

    private static final double DEFAULT_WEIGHT = 1.0;
    private static final double DEFAULT_AFFINE = 0.5;
    private static final double DEFAULT_ZERO = 0.0;
    private static final AffineParams DEFAULT_PARAMS =
            new AffineParams(DEFAULT_AFFINE, DEFAULT_ZERO, DEFAULT_ZERO, DEFAULT_ZERO, DEFAULT_AFFINE, DEFAULT_ZERO);

    private FunctionParser() {}

    public static List<FunctionConfig> parse(@Nullable String cliFunctions, @Nullable ConfigDto dto) {
        if (cliFunctions != null) {
            return parseCli(cliFunctions);
        }
        if (dto != null && dto.functions() != null && !dto.functions().isEmpty()) {
            return parseJson(dto);
        }
        return List.of(new FunctionConfig("swirl", DEFAULT_WEIGHT, DEFAULT_PARAMS));
    }

    private static List<FunctionConfig> parseCli(String cliFunctions) {
        List<FunctionConfig> result = new ArrayList<>();
        for (String name : cliFunctions.split(",")) {
            result.add(new FunctionConfig(name.trim(), DEFAULT_WEIGHT, DEFAULT_PARAMS));
        }
        return result;
    }

    private static List<FunctionConfig> parseJson(ConfigDto dto) {
        List<FunctionConfig> result = new ArrayList<>();
        List<ConfigDto.FunctionDto> dtoFunctions = dto.functions();
        for (int i = 0; i < dtoFunctions.size(); i++) {
            ConfigDto.FunctionDto f = dtoFunctions.get(i);
            AffineParams affine =
                    (dto.affineParams() != null && i < dto.affineParams().size())
                            ? dto.affineParams().get(i)
                            : DEFAULT_PARAMS;
            double weight = f.weight() != null ? f.weight() : DEFAULT_WEIGHT;
            result.add(new FunctionConfig(f.name(), weight, affine));
        }
        return result;
    }
}
