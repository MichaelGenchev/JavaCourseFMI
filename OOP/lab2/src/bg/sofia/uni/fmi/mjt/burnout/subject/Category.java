package bg.sofia.uni.fmi.mjt.burnout.subject;

public enum Category {

    MATH(0.2),
    PROGRAMMING(0.1),
    THEORY(0.15),
    PRACTICAL(0.05);

    private double relaxCoef;

    Category(double relaxCoef) {
        this.relaxCoef = relaxCoef;
    }

    public double getRelaxCoef() {
        return this.relaxCoef;
    }
}