package academy.moodcover.config;

import academy.moodcover.CliArgs;
import academy.moodcover.model.ConfigDto;
import academy.moodcover.model.FunctionConfig;
import academy.moodcover.model.Palette;
import academy.moodcover.model.Preset;
import academy.moodcover.model.RenderConfig;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class ConfigMerger {

    private static final int DEFAULT_WIDTH = 1920;
    private static final int DEFAULT_HEIGHT = 1080;
    private static final int DEFAULT_ITERATIONS = 2500;
    private static final int DEFAULT_THREADS = 1;
    private static final long DEFAULT_SEED = 5L;
    private static final String DEFAULT_OUTPUT = "result.png";
    private static final String DEFAULT_PRESET = "chill";

    private ConfigMerger() {}

    public static RenderConfig merge(CliArgs cli, @Nullable ConfigDto dto) {
        int width = resolve(cli.getWidth(), dto != null ? dto.width() : null, DEFAULT_WIDTH);
        int height = resolve(cli.getHeight(), dto != null ? dto.height() : null, DEFAULT_HEIGHT);
        int iterations = resolve(cli.getIterations(), dto != null ? dto.iterations() : null, DEFAULT_ITERATIONS);
        int threads = resolve(cli.getThreads(), dto != null ? dto.threads() : null, DEFAULT_THREADS);
        long seed = resolve(cli.getSeed(), dto != null ? dto.seed() : null, DEFAULT_SEED);
        String output = resolve(cli.getOutput(), dto != null ? dto.output() : null, DEFAULT_OUTPUT);
        String presetStr = resolve(cli.getPreset(), dto != null ? dto.preset() : null, DEFAULT_PRESET);

        Preset preset = Preset.fromString(presetStr);
        Palette palette = resolvePalette(cli, dto, preset);
        List<FunctionConfig> functions = resolveFunctions(cli, dto, preset);

        return new RenderConfig(width, height, iterations, threads, seed, output, functions, palette, preset);
    }

    private static Palette resolvePalette(CliArgs cli, @Nullable ConfigDto dto, Preset preset) {
        String paletteStr = cli.getPalette();
        if (paletteStr == null && dto != null) {
            paletteStr = dto.palette();
        }
        return paletteStr != null ? Palette.fromString(paletteStr) : preset.getDefaultPalette();
    }

    private static List<FunctionConfig> resolveFunctions(CliArgs cli, @Nullable ConfigDto dto, Preset preset) {
        String cliFuncs = cli.getFunctions();
        if (cliFuncs == null && (dto == null || dto.functions() == null)) {
            cliFuncs = String.join(",", preset.getDefaultFunctions());
        }
        return FunctionParser.parse(cliFuncs, cli.getAffineParams(), dto);
    }

    private static <T> T resolve(@Nullable T cliValue, @Nullable T jsonValue, T defaultValue) {
        if (cliValue != null) {
            return cliValue;
        }
        if (jsonValue != null) {
            return jsonValue;
        }
        return defaultValue;
    }
}
