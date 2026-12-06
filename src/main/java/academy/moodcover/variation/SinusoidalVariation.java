package academy.moodcover.variation;

public final class SinusoidalVariation implements Variation {
    @Override
    public double[] apply(double x, double y) {
        return new double[] {Math.sin(x), Math.sin(y)};
    }
}
