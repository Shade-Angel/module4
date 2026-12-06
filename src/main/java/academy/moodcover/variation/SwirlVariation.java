package academy.moodcover.variation;

public final class SwirlVariation implements Variation {
    @Override
    public double[] apply(double x, double y) {
        double r2 = x * x + y * y;
        double sin = Math.sin(r2);
        double cos = Math.cos(r2);
        return new double[] {x * sin - y * cos, x * cos + y * sin};
    }
}
