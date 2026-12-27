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
    private static final int AFFINE_PARAMS_COUNT = 6;
    private static final int IDX_A = 0;
    private static final int IDX_B = 1;
    private static final int IDX_C = 2;
    private static final int IDX_D = 3;
    private static final int IDX_E = 4;
    private static final int IDX_F = 5;

    private FunctionParser() {}

    private static AffineParams defaultAffine(int index, int total) {
        double angle = 2.0 * Math.PI * index / total;
        return new AffineParams(
                DEFAULT_AFFINE,
                DEFAULT_ZERO,
                DEFAULT_AFFINE * Math.cos(angle),
                DEFAULT_ZERO,
                DEFAULT_AFFINE,
                DEFAULT_AFFINE * Math.sin(angle));
    }

    public static List<FunctionConfig> parse(
            @Nullable String cliFunctions, @Nullable String cliAffine, @Nullable ConfigDto dto) {
        if (cliFunctions != null) {
            return parseCli(cliFunctions, cliAffine);
        }
        if (dto != null && dto.functions() != null) {
            if (dto.functions().isEmpty()) {
                throw new IllegalArgumentException("functions не может быть пустым");
            }
            return parseJson(dto);
        }
        return List.of(new FunctionConfig("swirl", DEFAULT_WEIGHT, defaultAffine(0, 1)));
    }

    private static List<FunctionConfig> parseCli(String cliFunctions, @Nullable String cliAffine) {
        if (cliFunctions.trim().isEmpty()) {
            throw new IllegalArgumentException("functions не может быть пустым");
        }

        String[] names = cliFunctions.split(",");
        List<FunctionConfig> result = new ArrayList<>();

        AffineParams cliAffineParams = parseCliAffine(cliAffine);

        for (int i = 0; i < names.length; i++) {
            AffineParams affine = cliAffineParams != null ? cliAffineParams : defaultAffine(i, names.length);
            result.add(new FunctionConfig(names[i].trim(), DEFAULT_WEIGHT, affine));
        }

        return result;
    }

    @Nullable
    private static AffineParams parseCliAffine(@Nullable String cliAffine) {
        if (cliAffine == null) {
            return null;
        }
        String[] parts = cliAffine.split(",");
        if (parts.length != AFFINE_PARAMS_COUNT) {
            throw new IllegalArgumentException("affine-params должен содержать 6 чисел");
        }
        try {
            return new AffineParams(
                    Double.parseDouble(parts[IDX_A].trim()),
                    Double.parseDouble(parts[IDX_B].trim()),
                    Double.parseDouble(parts[IDX_C].trim()),
                    Double.parseDouble(parts[IDX_D].trim()),
                    Double.parseDouble(parts[IDX_E].trim()),
                    Double.parseDouble(parts[IDX_F].trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Неверный формат affine-params");
        }
    }

    private static List<FunctionConfig> parseJson(ConfigDto dto) {
        List<FunctionConfig> result = new ArrayList<>();
        List<ConfigDto.FunctionDto> dtoFunctions = dto.functions();
        for (int i = 0; i < dtoFunctions.size(); i++) {
            ConfigDto.FunctionDto f = dtoFunctions.get(i);
            AffineParams affine =
                    (dto.affineParams() != null && i < dto.affineParams().size())
                            ? dto.affineParams().get(i)
                            : defaultAffine(i, dtoFunctions.size());
            double weight = f.weight() != null ? f.weight() : DEFAULT_WEIGHT;
            result.add(new FunctionConfig(f.name(), weight, affine));
        }
        return result;
    }
}
