package academy.moodcover.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public final class ImageSaver {
    private ImageSaver() {}

    public static void save(BufferedImage image, String output) {
        Path path = Path.of(output);
        Path parent = path.getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new IllegalStateException("Не удалось создать папку в " + parent, e);
            }
            try {
                if (!ImageIO.write(image, "png", path.toFile())) {
                    throw new IllegalStateException("Не удалось записать в формате png");
                }
            } catch (IOException e) {
                throw new IllegalStateException("Не удалось сохранить изображение в " + output, e);
            }
        }
    }
}
