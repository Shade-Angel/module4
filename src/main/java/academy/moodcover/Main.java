package academy.moodcover;

import academy.moodcover.config.ConfigMerger;
import academy.moodcover.model.ConfigDto;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.Render;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import picocli.CommandLine;

/** Точка входа в MoodCover. */
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        CliArgs cli = new CliArgs();
        new CommandLine(cli).parseArgs(args);

        ConfigDto dto = null;
        if (cli.getConfig() != null) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                dto = mapper.readValue(new File(cli.getConfig()), ConfigDto.class);
            } catch (IOException e) {
                throw new IllegalArgumentException("Ошибка чтения JSON: " + e.getMessage());
            }
        }

        RenderConfig config = ConfigMerger.merge(cli, dto);

        Render.render(config);
        System.out.println("Изображение сохранено в " + config.output());
    }
}
