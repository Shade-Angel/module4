package academy.moodcover.benchmark;

import academy.moodcover.model.RenderConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class BenchmarkReporter {
    private BenchmarkReporter() {}

    public static void writeReport(List<BenchmarkResult> res, RenderConfig config, Path output) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Отчёт производительности <br> <br>");
        sb.append("## Конфигурация <br> <br>");
        sb.append(" - Длина = ").append(config.width()).append("<br>");
        sb.append(" - Высота = ").append(config.height()).append("<br>");
        sb.append(" - Количетсво итераций = ").append(config.iterations()).append("<br>");
        sb.append(" - Сид = ").append(config.seed()).append("<br>");
        sb.append(" - Сохранено = ").append(config.output()).append("<br>");
        sb.append("## Результаты").append("\n\n");
        sb.append("| Потоки  | Время (мс) | Ускорение |\n").append("\n");
        sb.append("|---------|------------|-----------|\n");

        for (BenchmarkResult result : res) {
            sb.append(String.format("| %-9d | %-12d | %-11.2f |\n", result.threads(), result.times(), result.speed()));
        }

        try {
            Files.writeString(output, sb.toString());
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при записи отчёта - ", e);
        }
    }
}
