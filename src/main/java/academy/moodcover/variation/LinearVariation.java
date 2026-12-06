package academy.moodcover.variation;

public final class LinearVariation implements Variation {
    @Override
    public double[] apply(double x, double y) {
        return new double[] {x, y};
    }
}
