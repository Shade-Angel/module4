package academy.moodcover.config;

import academy.moodcover.CliArgs;
import academy.moodcover.model.ConfigDto;
import academy.moodcover.model.Palette;
import academy.moodcover.model.Preset;
import academy.moodcover.model.RenderConfig;
import org.jspecify.annotations.Nullable;

public final class ConfigMerger {

    private static final int DEFAULT_WIDTH = 800;
    private static final int DEFAULT_HEIGHT = 600;
    private static final int DEFAULT_ITERATIONS = 5000;
    private static final int DEFAULT_THREADS = 1;
    private static final long DEFAULT_SEED = 42L;
    private static final String DEFAULT_OUTPUT = "output.png";
    private static final String DEFAULT_PALETTE = "warm";
    private static final String DEFAULT_PRESET = "chill";

    private ConfigMerger() {}

    public static RenderConfig merge(CliArgs cli, @Nullable ConfigDto dto) {
        int width = resolve(cli.getWidth(), dto != null ? dto.width() : null, DEFAULT_WIDTH);
        int height = resolve(cli.getHeight(), dto != null ? dto.height() : null, DEFAULT_HEIGHT);
        int iterations = resolve(cli.getIterations(), dto != null ? dto.iterations() : null, DEFAULT_ITERATIONS);
        int threads = resolve(cli.getThreads(), dto != null ? dto.threads() : null, DEFAULT_THREADS);
        long seed = resolve(cli.getSeed(), dto != null ? dto.seed() : null, DEFAULT_SEED);
        String output = resolve(cli.getOutput(), dto != null ? dto.output() : null, DEFAULT_OUTPUT);

        String paletteStr = resolve(cli.getPalette(), dto != null ? dto.palette() : null, DEFAULT_PALETTE);
        Palette palette = Palette.fromString(paletteStr);

        String presetStr = resolve(cli.getPreset(), dto != null ? dto.preset() : null, DEFAULT_PRESET);
        Preset preset = Preset.fromString(presetStr);

        return new RenderConfig(
                width,
                height,
                iterations,
                threads,
                seed,
                output,
                FunctionParser.parse(cli.getFunctions(), dto),
                palette,
                preset);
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
