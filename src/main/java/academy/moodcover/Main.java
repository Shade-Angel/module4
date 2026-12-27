package academy.moodcover;

import academy.moodcover.benchmark.BenchmarkCommand;
import academy.moodcover.config.ConfigMerger;
import academy.moodcover.model.ConfigDto;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.Render;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine;

/** Точка входа в MoodCover. */
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        CommandLine commandLine = new CommandLine(new CliArgs());
        commandLine.addSubcommand("benchmark", new BenchmarkCommand());
        CommandLine.ParseResult parseResult = commandLine.parseArgs(args);

        if (parseResult.isUsageHelpRequested()) {
            commandLine.usage(System.out);
            return;
        }

        if (parseResult.subcommand() != null
                && "benchmark".equals(parseResult.subcommand().commandSpec().name())) {
            commandLine.execute(args);
            return;
        }

        CliArgs cli = commandLine.getCommand();
        ConfigDto dto = loadConfig(cli);
        RenderConfig config = ConfigMerger.merge(cli, dto);

        Render.render(config);
        System.out.println("Изображение сохранено в " + config.output());
    }

    @Nullable
    private static ConfigDto loadConfig(CliArgs cli) {
        if (cli.getConfig() == null) {
            return null;
        }
        try {
            return new ObjectMapper().readValue(new File(cli.getConfig()), ConfigDto.class);
        } catch (IOException e) {
            throw new IllegalArgumentException("Ошибка чтения(неправильные комманды) " + e.getMessage(), e);
        }
    }
}
