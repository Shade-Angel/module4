package academy.moodcover.variation;

public final class HorseshoeVariation implements Variation {
    @Override
    public double[] apply(double x, double y) {
        double r2 = x * x + y * y;
        if (r2 == 0.0) {
            return new double[] {0.0, 0.0};
        }
        double r = Math.sqrt(r2);
        return new double[] {(x * x - y * y) / 2, (2 * x * y) / r};
    }
}
