package academy.moodcover.benchmark;

import academy.moodcover.model.RenderConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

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

    public static void writeHTMLReport(List<BenchmarkResult> res, RenderConfig config, Path output) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n");
        sb.append("<html lang='ru'>\n");
        sb.append("<head>\n");
        sb.append("    <meta name='author' content='Мухаметов Самат'>\n");
        sb.append("    <title>Отчёт по производительности</title>\n");
        sb.append("    <style>\n");
        sb.append("        body { font-family: Arial, sans-serif; margin: 40px; }\n");
        sb.append("        table { border-collapse: collapse; width: 50% }\n");
        sb.append("        th, tb { border: 1px solid #ddd; padding: 8px; text-align: left; }\n");
        sb.append("        th { background-color: #4caf50; color: white; } \n");
        sb.append("        tr:nth-child(even) { background-color: #f2f2f2; }\n");
        sb.append("    </style>\n");
        sb.append("</head>\n");
        sb.append("<body>\n");
        sb.append("    <h1>Отчёт производительности</h1>\n");
        sb.append("    <h2>Конфигурация</h2>\n");
        sb.append("    <ul>\n");
        sb.append("        <li>Ширина = ").append(config.width()).append("</li>\n");
        sb.append("        <li>Высота = ").append(config.height()).append("</li>\n");
        sb.append("        <li>Количество итераций = ")
                .append(config.iterations())
                .append("</li>\n");
        sb.append("        <li>Сид = ").append(config.seed()).append("</li>\n");
        sb.append("        <li>Сохранено = ").append(config.output()).append("</li>\n");
        sb.append("    </ul>\n");
        sb.append("    <h2>Результаты</h2>\n");
        sb.append("    <table>\n");
        sb.append("    <tr>\n");
        sb.append("        <th>Потоки</th><th>Время (мс)</th><th>Ускорение</th>\n");
        sb.append("    </tr>\n");

        for (BenchmarkResult result : res) {
            sb.append(String.format(
                    Locale.ROOT,
                    "   <tr><td>%d</td><td>%d</td><td>%.2f</td></tr>\n",
                    result.threads(),
                    result.times(),
                    result.speed()));
        }
        sb.append("    </table>\n");
        sb.append("</body>\n");
        sb.append("</html>\n");

        try {
            Files.writeString(output, sb.toString());
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при записи HTML-отчёта", e);
        }
    }
}
