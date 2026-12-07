package academy.moodcover.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.moodcover.model.AffineParams;
import academy.moodcover.model.FunctionConfig;
import academy.moodcover.model.Palette;
import academy.moodcover.model.Preset;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.Render;
import academy.moodcover.variation.LinearVariation;
import academy.moodcover.variation.SinusoidalVariation;
import academy.moodcover.variation.SphericalVariation;
import academy.moodcover.variation.SwirlVariation;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: однопоточный рендерер. */
@DisplayName("MR1. Рендерер")
class RendererTest {

    private static RenderConfig minConfig(String output, long seed) {
        return new RenderConfig(
                50,
                50,
                500,
                1,
                seed,
                output,
                List.of(
                        new FunctionConfig("swirl", 1.0, new AffineParams(0.5, 0.0, 0.1, 0.0, 0.5, 0.1)),
                        new FunctionConfig("sinusoidal", 0.5, new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0))),
                Palette.WARM,
                Preset.CHILL);
    }

    @Test
    @DisplayName("Аффинное преобразование считается по формуле на известных числах")
    void affineTransformMatchesFormula() {
        AffineParams params = new AffineParams(1.0, 2.0, 3.0, 4.0, 5.0, 6.0);
        double x = 10.0;
        double y = 20.0;
        assertEquals(53.0, params.transfromX(x, y), 1e-9);
        assertEquals(146.0, params.transfromY(x, y), 1e-9);
    }

    @Test
    @DisplayName("Каждая нелинейная трансформация даёт посчитанный вручную результат")
    void everyVariationMatchesExpectedPoint() {
        double x = 1.0;
        double y = 1.0;
        double[] linear = new LinearVariation().apply(x, y);
        assertEquals(1.0, linear[0], 1e-9);
        assertEquals(1.0, linear[1], 1e-9);

        double[] sinusoid = new SinusoidalVariation().apply(x, y);
        assertEquals(Math.sin(1.0), sinusoid[0], 1e-9);
        assertEquals(Math.sin(1.0), sinusoid[1], 1e-9);

        double[] spher = new SphericalVariation().apply(x, y);
        assertEquals(0.5, spher[0], 1e-9);
        assertEquals(0.5, spher[1], 1e-9);

        double[] swirl = new SwirlVariation().apply(x, y);
        double r2 = 2.0;
        double swirlX = x * Math.sin(r2) - y * Math.cos(r2);
        double swirlY = x * Math.cos(r2) + y * Math.sin(r2);
        assertEquals(swirlX, swirl[0], 1e-9);
        assertEquals(swirlY, swirl[1], 1e-9);
    }

    @Test
    @DisplayName("PNG создаётся, не пуст и совпадает по размеру с конфигом")
    void pngIsCreatedWithConfiguredSize(@TempDir Path tempDir) throws IOException {
        Path oPath = tempDir.resolve("test.png");
        RenderConfig config = minConfig(oPath.toString(), 42L);
        Render.render(config);
        assertThat(oPath.toFile()).exists().isNotEmpty();
        BufferedImage image = ImageIO.read(oPath.toFile());
        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(50);
        assertThat(image.getHeight()).isEqualTo(50);
    }

    @Test
    @DisplayName("Одинаковый конфиг, seed и число потоков дают одинаковый результат")
    void sameInputsProduceSameImage(@TempDir Path tempDir) throws IOException {
        Path out1 = tempDir.resolve("test1.png");
        Path out2 = tempDir.resolve("test2.png");
        RenderConfig config1 = minConfig(out1.toString(), 123L);
        RenderConfig config2 = minConfig(out2.toString(), 123L);
        Render.render(config1);
        Render.render(config2);
        BufferedImage img1 = ImageIO.read(out1.toFile());
        BufferedImage img2 = ImageIO.read(out2.toFile());
        int[] pixel1 = img1.getRGB(0, 0, img1.getWidth(), img1.getHeight(), null, 0, img1.getWidth());
        int[] pixel2 = img2.getRGB(0, 0, img2.getWidth(), img2.getHeight(), null, 0, img2.getWidth());
        assertArrayEquals(pixel1, pixel2);
    }

    @Test
    @DisplayName("Разный seed даёт разный результат")
    void differentSeedProducesDifferentImage(@TempDir Path tempDir) throws IOException {
        Path out1 = tempDir.resolve("testSeed1.png");
        Path out2 = tempDir.resolve("testSeed2.png");
        RenderConfig config1 = minConfig(out1.toString(), 42L);
        RenderConfig config2 = minConfig(out2.toString(), 43L);
        Render.render(config1);
        Render.render(config2);
        BufferedImage img1 = ImageIO.read(out1.toFile());
        BufferedImage img2 = ImageIO.read(out2.toFile());
        int[] pixel1 = img1.getRGB(0, 0, img1.getWidth(), img1.getHeight(), null, 0, img1.getWidth());
        int[] pixel2 = img2.getRGB(0, 0, img2.getWidth(), img2.getHeight(), null, 0, img2.getWidth());
        assertThat(pixel1).isNotEqualTo(pixel2);
    }
}
