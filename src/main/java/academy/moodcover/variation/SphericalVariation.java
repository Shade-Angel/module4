package academy.moodcover.variation;

public final class SphericalVariation implements Variation {
    @Override
    public double[] apply(double x, double y) {
        double r2 = x * x + y * y;
        if (r2 == 0.0) {
            return new double[] {0.0, 0.0};
        }
        return new double[] {x / r2, y / r2};
    }
}
