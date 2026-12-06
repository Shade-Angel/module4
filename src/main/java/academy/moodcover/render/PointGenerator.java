package academy.moodcover.render;

import academy.moodcover.model.FunctionConfig;
import academy.moodcover.model.RenderConfig;
import academy.moodcover.variation.Variation;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class PointGenerator {
    private static final int ITERATIONS = 20;

    private PointGenerator() {}

    public static List<Point> generate(RenderConfig config) {
        List<Variation> variations = VariationFactory.createAll(config.functions());
        Random random = new Random(config.seed());

        double x = 0.0;
        double y = 0.0;

        for (int i = 0; i < ITERATIONS; i++) {
            int funcIndex = selectFunction(config.functions(), random);
            double[] transformed = applyFunction(config.functions().get(funcIndex), variations.get(funcIndex), x, y);
            x = transformed[0];
            y = transformed[1];
        }

        List<Point> points = new ArrayList<>(config.iterations());
        for (int i = 0; i < config.iterations(); i++) {
            int funcIndex = selectFunction(config.functions(), random);
            double[] transformed = applyFunction(config.functions().get(funcIndex), variations.get(funcIndex), x, y);
            x = transformed[0];
            y = transformed[1];
            points.add(new Point(x, y, funcIndex));
        }
        return points;
    }

    private static int selectFunction(List<FunctionConfig> func, Random rand) {
        double total = 0.0;
        for (FunctionConfig f : func) {
            total += f.weight();
        }
        double r = rand.nextDouble() * total;
        double curr = 0.0;
        for (int i = 0; i < func.size(); i++) {
            curr += func.get(i).weight();
            if (r <= curr) {
                return i;
            }
        }
        return func.size() - 1;
    }

    private static double[] applyFunction(FunctionConfig func, Variation variant, double x, double y) {
        double ax = func.affine().transfromX(x, y);
        double ay = func.affine().transfromY(x, y);
        return variant.apply(ax, ay);
    }
}
