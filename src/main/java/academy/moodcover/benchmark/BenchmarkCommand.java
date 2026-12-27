package academy.moodcover.benchmark;

import academy.moodcover.CliArgs;
import academy.moodcover.config.ConfigMerger;
import academy.moodcover.model.ConfigDto;
import academy.moodcover.model.RenderConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "benchmark", description = "Запуск benchmark-теста для оценки многопоточности")
public final class BenchmarkCommand implements Runnable {

    @Nullable
    @Option(
            names = {"-c", "--config"},
            description = "Путь к JSON конфигурации")
    private String config;

    @Nullable
    @Option(
            names = {"--threads"},
            required = true,
            description = "Список чисел потоков через запятую, например: 1,2,4,8")
    private String threadsList;

    @Nullable
    @Option(
            names = {"-o", "--output"},
            required = true,
            description = "Путь к файлу отчёта")
    private String output;

    @Option(
            names = {"--html"},
            description = "Генерирует HTML отчёт")
    private boolean htmlReport;

    @Override
    public void run() {
        if (threadsList == null || output == null) {
            throw new IllegalArgumentException("threads и output обязательны");
        }

        ConfigDto dto = loadConfig();
        CliArgs baseCli = new CliArgs();
        RenderConfig baseConfig = ConfigMerger.merge(baseCli, dto);

        List<Integer> threadsToTest = parseThreadCounts(threadsList);
        if (!threadsToTest.contains(1)) {
            threadsToTest.add(0, 1);
        }

        List<BenchmarkResult> results = BenchmarkRunner.run(baseConfig, threadsToTest);
        if (htmlReport) {
            BenchmarkReporter.writeHTMLReport(results, baseConfig, Path.of(output));
        } else {
            BenchmarkReporter.writeReport(results, baseConfig, Path.of(output));
        }
        System.out.println("Benchmark отчёт сохранён в " + output);
    }

    @Nullable
    private ConfigDto loadConfig() {
        if (config == null) {
            return null;
        }
        try {
            return new ObjectMapper().readValue(new File(config), ConfigDto.class);
        } catch (IOException e) {
            throw new IllegalArgumentException("Ошибка чтения JSON: " + e.getMessage(), e);
        }
    }

    private List<Integer> parseThreadCounts(String threads) {
        List<Integer> counts = new ArrayList<>();
        for (String s : threads.split(",")) {
            counts.add(Integer.parseInt(s.trim()));
        }
        return counts;
    }
}
