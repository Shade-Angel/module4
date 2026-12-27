package academy.moodcover.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import academy.moodcover.Main;
import academy.moodcover.model.AffineParams;
import academy.moodcover.model.FunctionConfig;
import academy.moodcover.model.Palette;
import academy.moodcover.model.Preset;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.Render;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("MR3. Многопоточность и benchmark")
class MultithreadingTest {

    @TempDir
    Path tempDir;

    private static RenderConfig minConfig(String output, long seed, int threads) {
        return new RenderConfig(
                100,
                100,
                1000,
                threads,
                seed,
                output,
                List.of(
                        new FunctionConfig("swirl", 1.0, new AffineParams(0.5, 0.0, 0.1, 0.0, 0.5, 0.1)),
                        new FunctionConfig("sinusoidal", 0.5, new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0))),
                Palette.WARM,
                Preset.CHILL);
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    @DisplayName("Рендер на {0} потоках завершается успешно и даёт непустое изображение")
    void multithreadedRenderProducesNonEmptyImage(int threads) throws IOException {
        Path outPath = tempDir.resolve("test_mt_" + threads + ".png");
        RenderConfig config = minConfig(outPath.toString(), 42L, threads);

        assertThatCode(() -> Render.render(config)).doesNotThrowAnyException();
        assertThat(outPath.toFile()).exists().isNotEmpty();

        BufferedImage image = ImageIO.read(outPath.toFile());
        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(100);
        assertThat(image.getHeight()).isEqualTo(100);
    }

    @Test
    @DisplayName("Многопоточный рендер не приводит к исключениям конкурентного доступа")
    void noConcurrencyExceptions() {
        Path outPath = tempDir.resolve("test_concurrency.png");
        RenderConfig config = minConfig(outPath.toString(), 99L, 8);

        assertThatCode(() -> {
                    for (int i = 0; i < 5; i++) {
                        Render.render(config);
                    }
                })
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Одинаковые конфиг, seed и число потоков дают одинаковый результат")
    void resultIsReproducibleForFixedThreadCount() throws IOException {
        Path out1 = tempDir.resolve("test_repro1.png");
        Path out2 = tempDir.resolve("test_repro2.png");

        Render.render(minConfig(out1.toString(), 123L, 4));
        Render.render(minConfig(out2.toString(), 123L, 4));

        BufferedImage img1 = ImageIO.read(out1.toFile());
        BufferedImage img2 = ImageIO.read(out2.toFile());

        int[] pixel1 = img1.getRGB(0, 0, img1.getWidth(), img1.getHeight(), null, 0, img1.getWidth());
        int[] pixel2 = img2.getRGB(0, 0, img2.getWidth(), img2.getHeight(), null, 0, img2.getWidth());

        assertArrayEquals(pixel1, pixel2);
    }

    @Test
    @DisplayName("Benchmark-отчёт содержит строки для 1, 2, 4 и 8 потоков со временем и speedup")
    void benchmarkReportHasAllThreadCounts() throws Exception {
        Path configPath = tempDir.resolve("bench.json");
        Files.writeString(configPath, """
                {
                  "width": 100, "height": 100, "iterations": 500, "seed": 42,
                  "output": "dummy.png", "preset": "chill", "palette": "warm",
                  "functions": [{"name": "linear", "weight": 1.0}]
                }
                """);

        Path reportPath = tempDir.resolve("benchmark.md");
        Main.main(new String[] {
            "benchmark", "--config", configPath.toString(), "--threads", "1,2,4,8", "--output", reportPath.toString()
        });

        String report = Files.readString(reportPath);
        assertThat(report).contains("| 1 ").contains("| 2 ").contains("| 4 ").contains("| 8 ");
        assertThat(report).containsIgnoringCase("Время").containsIgnoringCase("Ускорение");
    }
}
