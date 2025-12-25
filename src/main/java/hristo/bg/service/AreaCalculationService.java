package hristo.bg.service;

public class AreaCalculationService {

    public boolean isHit(double x, double y, double r) {

        boolean inRectangle =
                x >= -r / 2.0 && x <= 0 &&
                        y >= -r      && y <= 0;

        boolean inQuarterCircle =
                x >= 0 && y <= 0 &&
                        (x * x + y * y <= r * r);

        boolean inTriangle =
                x >= 0 && y >= 0 &&
                        (x + 2 * y <= r);

        return inRectangle || inQuarterCircle || inTriangle;
    }
}
