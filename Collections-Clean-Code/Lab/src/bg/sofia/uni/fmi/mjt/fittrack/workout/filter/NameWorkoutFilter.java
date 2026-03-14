package bg.sofia.uni.fmi.mjt.fittrack.workout.filter;

import bg.sofia.uni.fmi.mjt.fittrack.workout.Workout;

public class NameWorkoutFilter implements  WorkoutFilter {
    private final String keyword;
    private final boolean caseSensitive;
    public NameWorkoutFilter(String keyword, boolean caseSensitive) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Keyword not correct");
        }
        this.keyword = keyword;
        this.caseSensitive = caseSensitive;
    }

    @Override
    public boolean matches(Workout workout) {
        String workoutName = workout.name();
        String matchingKeyword = this.keyword;
        if (!this.caseSensitive) {
            workoutName = workoutName.toLowerCase();
            matchingKeyword = matchingKeyword.toLowerCase();
        }

        return workoutName.contains(matchingKeyword);
    }
}
