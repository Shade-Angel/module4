package academy.moodcover.render;

import academy.moodcover.model.FunctionConfig;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.variation.Variation;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class PointGenerationTask {
    private static final int START_ITERATIONS = 20;
    private final RenderConfig config;
    private final int iterations;
    private final long seed;

    public PointGenerationTask(RenderConfig config, int iterations, long seed) {
        this.config = config;
        this.iterations = iterations;
        this.seed = seed;
    }

    public List<Point> generate() {
        List<Variation> variations = VariationFactory.createAll(config.functions());
        Random random = new Random(seed);
        double x = 0.0;
        double y = 0.0;

        for (int i = 0; i < START_ITERATIONS; i++) {
            int funcIndex = selectFunction(config.functions(), random);
            double[] transformed = applyFunction(config.functions().get(funcIndex), variations.get(funcIndex), x, y);
            x = transformed[0];
            y = transformed[1];
        }

        List<Point> points = new ArrayList<>(iterations);
        for (int i = 0; i < iterations; i++) {
            int funcIndex = selectFunction(config.functions(), random);
            double[] transformed = applyFunction(config.functions().get(funcIndex), variations.get(funcIndex), x, y);
            x = transformed[0];
            y = transformed[1];
            points.add(new Point(x, y, funcIndex));
        }

        return points;
    }

    private static int selectFunction(List<FunctionConfig> functions, Random rand) {
        double totalWeight = 0.0;
        for (FunctionConfig f : functions) {
            totalWeight += f.weight();
        }
        double r = rand.nextDouble() * totalWeight;
        double currWeight = 0.0;

        for (int i = 0; i < functions.size(); i++) {
            currWeight += functions.get(i).weight();
            if (r <= currWeight) {
                return i;
            }
        }
        return functions.size() - 1;
    }

    private static double[] applyFunction(FunctionConfig func, Variation variant, double x, double y) {
        double ax = func.affine().transformX(x, y);
        double ay = func.affine().transformY(x, y);
        return variant.apply(ax, ay);
    }
}
