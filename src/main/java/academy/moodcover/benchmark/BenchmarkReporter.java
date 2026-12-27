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
        sb.append("# Отчёт производительности \n\n");
        sb.append("## Конфигурация \n");
        sb.append(" - Длина = ").append(config.width()).append("\n");
        sb.append(" - Высота = ").append(config.height()).append("\n");
        sb.append(" - Количество итераций = ").append(config.iterations()).append("\n");
        sb.append(" - Сид = ").append(config.seed()).append("\n");
        sb.append(" - Сохранено = ").append(config.output()).append("\n\n");
        sb.append("## Результаты").append("\n\n");
        sb.append("| Потоки  | Время (мс) | Ускорение |").append("\n");
        sb.append("|---------|------------|-----------|\n");

        for (BenchmarkResult result : res) {
            sb.append(String.format("| %-7d | %-10d | %-9.2f |\n", result.threads(), result.times(), result.speed()));
        }

        try {
            Files.writeString(output, sb.toString());
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при записи отчёта - ", e);
        }
    }
}
