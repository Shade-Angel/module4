package academy.moodcover.render;

import academy.moodcover.model.RenderConfig;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.List;

public final class ImageBuilder {

    private static final double RATION = 0.05;
    private static final double MIN_RANGE = 1e-9;

    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;
    private static final int COLOR_MASK = 0xFF;
    private static final int MAX_COLOR_VALUE = 255;

    private static final float DEFAULT_SATURATION = 0.8f;
    private static final float DEFAULT_BRIGHTNESS = 0.9f;

    private static final int BOUNDS_MIN_X = 0;
    private static final int BOUNDS_MAX_X = 1;
    private static final int BOUNDS_MIN_Y = 2;
    private static final int BOUNDS_MAX_Y = 3;

    private ImageBuilder() {}

    public static BufferedImage build(RenderConfig config, List<Point> points) {
        int width = config.width();
        int height = config.height();

        double[] bounds = calculateBounds(points);
        double minX = bounds[BOUNDS_MIN_X];
        double maxX = bounds[BOUNDS_MAX_X];
        double minY = bounds[BOUNDS_MIN_Y];
        double maxY = bounds[BOUNDS_MAX_Y];

        double rangeX = Math.max(maxX - minX, MIN_RANGE);
        double rangeY = Math.max(maxY - minY, MIN_RANGE);

        minX -= rangeX * RATION;
        maxX += rangeX * RATION;
        minY -= rangeY * RATION;
        maxY += rangeY * RATION;

        rangeX = maxX - minX;
        rangeY = maxY - minY;

        int[] r = new int[width * height];
        int[] g = new int[width * height];
        int[] b = new int[width * height];
        int[] count = new int[width * height];

        int maxCount = 0;

        for (Point p : points) {
            int px = (int) ((p.x() - minX) / rangeX * (width - 1));
            int py = (int) ((p.y() - minY) / rangeY * (height - 1));

            px = Math.max(0, Math.min(width - 1, px));
            py = Math.max(0, Math.min(height - 1, py));

            int idx = py * width + px;
            count[idx]++;
            if (count[idx] > maxCount) {
                maxCount = count[idx];
            }

            int color = getColor(p.funcIndex(), config.functions().size());
            r[idx] += (color >> RED_SHIFT) & COLOR_MASK;
            g[idx] += (color >> GREEN_SHIFT) & COLOR_MASK;
            b[idx] += color & COLOR_MASK;
        }

        double logMax = Math.log1p(maxCount);
        int[] pixels = new int[width * height];

        for (int i = 0; i < pixels.length; i++) {
            if (count[i] > 0) {
                double intensity = Math.log1p(count[i]) / logMax;
                int avgR = Math.min(MAX_COLOR_VALUE, (int) (r[i] / (double) count[i] * intensity));
                int avgG = Math.min(MAX_COLOR_VALUE, (int) (g[i] / (double) count[i] * intensity));
                int avgB = Math.min(MAX_COLOR_VALUE, (int) (b[i] / (double) count[i] * intensity));
                pixels[i] = (avgR << RED_SHIFT) | (avgG << GREEN_SHIFT) | avgB;
            } else {
                pixels[i] = 0x000000;
            }
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, width, height, pixels, 0, width);
        return image;
    }

    private static double[] calculateBounds(List<Point> points) {
        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;

        for (Point p : points) {
            if (p.x() < minX) {
                minX = p.x();
            }

            if (p.x() > maxX) {
                maxX = p.x();
            }

            if (p.y() < minY) {
                minY = p.y();
            }

            if (p.y() > maxY) {
                maxY = p.y();
            }
        }

        return new double[] {minX, maxX, minY, maxY};
    }

    private static int getColor(int funcIndex, int totalFunc) {
        float hue = (float) funcIndex / totalFunc;
        return Color.HSBtoRGB(hue, DEFAULT_SATURATION, DEFAULT_BRIGHTNESS);
    }
}
