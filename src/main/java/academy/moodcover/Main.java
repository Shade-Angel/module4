package academy.moodcover;

import academy.moodcover.model.AffineParams;
import academy.moodcover.model.FunctionConfig;
import academy.moodcover.model.Palette;
import academy.moodcover.model.Preset;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.Render;
import java.util.List;

/** Точка входа в MoodCover. */
public final class Main {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int ITERATIONS = 5000;
    private static final int THREADS = 1;
    private static final long SEED = 42L;
    private static final String OUTPUT = "output.png";
    private static final double AFFINE_SCALE = 0.5;
    private static final double AFFINE_OFFSET = 0.0;
    private static final double SWIRL_WEIGHT = 1.0;
    private static final double SINUSOIDAL_WEIGHT = 0.8;

    private Main() {}

    public static void main(String[] args) {
        RenderConfig config = new RenderConfig(
                WIDTH,
                HEIGHT,
                ITERATIONS,
                THREADS,
                SEED,
                OUTPUT,
                List.of(
                        new FunctionConfig(
                                "swirl",
                                SWIRL_WEIGHT,
                                new AffineParams(
                                        AFFINE_SCALE,
                                        AFFINE_OFFSET,
                                        AFFINE_OFFSET,
                                        AFFINE_OFFSET,
                                        AFFINE_SCALE,
                                        AFFINE_OFFSET)),
                        new FunctionConfig(
                                "sinusoidal",
                                SINUSOIDAL_WEIGHT,
                                new AffineParams(
                                        AFFINE_SCALE,
                                        AFFINE_OFFSET,
                                        AFFINE_OFFSET,
                                        AFFINE_OFFSET,
                                        AFFINE_SCALE,
                                        AFFINE_OFFSET))),
                Palette.WARM,
                Preset.CHILL);

        Render.render(config);
        System.out.println("Изображение сохранено в " + config.output());
    }
}
