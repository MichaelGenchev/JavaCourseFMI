package bg.sofia.uni.fmi.mjt.fittrack.workout.filter;

import bg.sofia.uni.fmi.mjt.fittrack.workout.Workout;

public class CaloriesWorkoutFilter implements WorkoutFilter{

    private final int min;
    private final int max;

    public CaloriesWorkoutFilter(int min, int max) {
        if (min > max || min < 0) {
            throw new IllegalArgumentException("Wrong min/max values");
        }
        this.min = min;
        this.max = max;
    }
    @Override
    public boolean matches(Workout workout) {
        return this.min <= workout.caloriesBurned() && workout.caloriesBurned() <= this.max;
    }
}
