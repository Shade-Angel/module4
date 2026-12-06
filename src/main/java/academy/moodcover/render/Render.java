package academy.moodcover.render;

import academy.moodcover.model.RenderConfig;
import java.awt.image.BufferedImage;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Render {
    private static final Logger LOG = LoggerFactory.getLogger(Render.class);

    private Render() {}

    public static void render(RenderConfig config) {
        LOG.info(
                "Рендер начался: {}x{}, итераций={}, seed={}",
                config.width(),
                config.height(),
                config.iterations(),
                config.seed());

        List<Point> points = PointGenerator.generate(config);
        BufferedImage image = ImageBuilder.build(config, points);
        ImageSaver.save(image, config.output());

        LOG.info("Изображение сохранено в - ", config.output());
    }
}
