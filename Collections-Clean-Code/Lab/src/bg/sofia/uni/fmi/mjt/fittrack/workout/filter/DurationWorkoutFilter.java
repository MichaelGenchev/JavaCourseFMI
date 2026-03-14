package bg.sofia.uni.fmi.mjt.fittrack.workout.filter;

import bg.sofia.uni.fmi.mjt.fittrack.workout.Workout;

public class DurationWorkoutFilter implements WorkoutFilter {

    private final int min;
    private final int max;

    public DurationWorkoutFilter(int min, int max) {
        if (min > max || min < 0 ) {
            throw new IllegalArgumentException("wrong min/max values");
        }

        this.min = min;
        this.max = max;
    }

    @Override
    public boolean matches(Workout workout) {
        return min <= workout.duration() && workout.duration()  <= max;
    }
}
