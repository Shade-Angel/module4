package academy.moodcover;

import academy.moodcover.model.AffineParams;
import academy.moodcover.model.FunctionConfig;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.Render;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Точка входа в MoodCover. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int ITERATIONS = 5000;
    private static final long SEED = 42L;
    private static final String OUTPUT = "result.png";
    private static final String FUNC_SWIRL = "swirl";
    private static final double SWIRL_WEIGHT = 1.0;
    private static final double FUNC_A = 0.5;
    private static final String FUNC_SINUSOIDAL = "sinusoidal";
    private static final double SINUSOIDAL_WEIGHT = 0.8;

    private Main() {}

    public static void main(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));

        RenderConfig config = new RenderConfig(
                WIDTH,
                HEIGHT,
                ITERATIONS,
                SEED,
                OUTPUT,
                List.of(
                        new FunctionConfig(
                                FUNC_SWIRL, SWIRL_WEIGHT, new AffineParams(FUNC_A, 0.0, 0.0, 0.0, FUNC_A, 0.0)),
                        new FunctionConfig(
                                FUNC_SINUSOIDAL,
                                SINUSOIDAL_WEIGHT,
                                new AffineParams(FUNC_A, 0.0, 0.0, 0.0, FUNC_A, 0.0))));

        Render.render(config);
        System.out.println("Готово: изображение сохранено в " + OUTPUT);
    }
}
