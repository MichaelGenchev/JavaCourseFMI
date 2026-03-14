package bg.sofia.uni.fmi.mjt.fittrack.workout;

import bg.sofia.uni.fmi.mjt.fittrack.exception.InvalidWorkoutException;

public record StrengthWorkout(String name, int duration, int caloriesBurned, int difficulty) implements Workout {

    public StrengthWorkout{
        if (name == null || name.isBlank()) {
            throw new InvalidWorkoutException("Name cannot be null or blank");
        }

        if (duration <= 0) {
            throw new InvalidWorkoutException("Duration must be positive");
        }

        if (caloriesBurned <= 0) {
            throw new InvalidWorkoutException("Calories Burned must be positive");
        }

        if (difficulty < 1 || difficulty > 5) {
            throw new InvalidWorkoutException("Difficulty must be between 1 and 5");
        }
    }

    @Override
    public WorkoutType getType() {
        return WorkoutType.STRENGTH;
    }
}
