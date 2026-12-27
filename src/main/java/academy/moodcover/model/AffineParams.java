package academy.moodcover.model;

public record AffineParams(double a, double b, double c, double d, double e, double f) {
    public double transformX(double x, double y) {
        return a * x + b * y + c;
    }

    public double transformY(double x, double y) {
        return d * x + e * y + f;
    }
}
