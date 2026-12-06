package academy.moodcover;

import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(mixinStandardHelpOptions = true)
public class CliArgs implements Callable<Integer> {

    @Nullable
    @Option(names = {"-w", "--width"})
    private Integer width;

    @Nullable
    @Option(names = {"-h", "--height"})
    private Integer height;

    @Nullable
    @Option(names = {"-i", "--iterations"})
    private Integer iterations;

    @Nullable
    @Option(names = {"-s", "--seed"})
    private Long seed;

    @Nullable
    @Option(names = {"-t", "--threads"})
    private Integer threads;

    @Nullable
    @Option(names = {"-o", "--output"})
    private String output;

    @Nullable
    @Option(names = {"--preset"})
    private String preset;

    @Nullable
    @Option(names = {"--palette"})
    private String palette;

    @Nullable
    @Option(names = {"-f", "--functions"})
    private String functions;

    @Nullable
    @Option(names = {"--affine-params"})
    private String affineParams;

    @Nullable
    @Option(names = {"-c", "--config"})
    private String config;

    @Nullable
    public Integer getWidth() {
        return width;
    }

    @Nullable
    public Integer getHeight() {
        return height;
    }

    @Nullable
    public Integer getIterations() {
        return iterations;
    }

    @Nullable
    public Long getSeed() {
        return seed;
    }

    @Nullable
    public Integer getThreads() {
        return threads;
    }

    @Nullable
    public String getOutput() {
        return output;
    }

    @Nullable
    public String getPreset() {
        return preset;
    }

    @Nullable
    public String getPalette() {
        return palette;
    }

    @Nullable
    public String getFunctions() {
        return functions;
    }

    @Nullable
    public String getAffineParams() {
        return affineParams;
    }

    @Nullable
    public String getConfig() {
        return config;
    }

    @Override
    public Integer call() {
        return 0;
    }
}
