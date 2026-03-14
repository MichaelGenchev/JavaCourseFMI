package bg.sofia.uni.fmi.mjt.fittrack;

import bg.sofia.uni.fmi.mjt.fittrack.exception.OptimalPlanImpossibleException;
import bg.sofia.uni.fmi.mjt.fittrack.workout.Workout;
import bg.sofia.uni.fmi.mjt.fittrack.workout.WorkoutType;
import bg.sofia.uni.fmi.mjt.fittrack.workout.filter.WorkoutFilter;

import java.util.*;


public class FitPlanner implements FitPlannerAPI{
    private final List<Workout> workouts;
    private final EnumMap<WorkoutType, List<Workout>> workoutsByType = new EnumMap<>(WorkoutType.class);

    private static final Comparator<Workout> BY_CALORIES_DESC =
            Comparator.comparingInt(Workout::caloriesBurned).reversed();

    private static final Comparator<Workout> BY_DIFFICULTY_DESC =
            Comparator.comparingInt(Workout::difficulty).reversed();

    private static final Comparator<Workout> BY_CALORIES_THEN_BY_DIFFICULTY =
            BY_CALORIES_DESC.thenComparing(BY_DIFFICULTY_DESC);

    public FitPlanner(Collection<Workout> availableWorkouts) {
        if (availableWorkouts == null) {
            throw new IllegalArgumentException("Available workouts cannot be null");
        }

        this.workouts = new ArrayList<>(availableWorkouts);

        for (WorkoutType type : WorkoutType.values()) {
            workoutsByType.put(type, new ArrayList<>());
        }

        for (Workout w : availableWorkouts) {
            workoutsByType.get(w.getType()).add(w);
        }
    }

    @Override
    public List<Workout> findWorkoutsByFilters(List<WorkoutFilter> filters) {
        if (filters == null) {
            throw new IllegalArgumentException("Filters cannot be null");
        }

        List<Workout> result = new ArrayList<>();
        for (Workout workout : workouts) {
            boolean matchesAll = true;

            for (WorkoutFilter filter : filters) {
                if (!filter.matches(workout)) {
                    matchesAll = false;
                    break;
                }
            }
            if (matchesAll) {
                result.add(workout);
            }
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public List<Workout> generateOptimalWeeklyPlan(int totalMinutes) throws OptimalPlanImpossibleException {
        if (totalMinutes < 0) {
            throw new IllegalArgumentException("Total minutes must be positive");
        }
        if (totalMinutes == 0) {
            return List.of();
        }


        OptimalPlanDP result = getOptimalPlanDP(totalMinutes);

        if (result.dp()[result.N()][totalMinutes] == 0) {
            throw new OptimalPlanImpossibleException("Could not generate optimal plan");
        }

        return getWorkouts(totalMinutes, result.N(), result.dp());
    }

    private OptimalPlanDP getOptimalPlanDP(int totalMinutes) {
        int N = this.workouts.size();
        int[][] dp = new int[N + 1][totalMinutes + 1];

        for (int i = 1; i <= N; i++) {
            Workout workout = this.workouts.get(i - 1);

            for (int min = 0; min <= totalMinutes; min++) {
                dp[i][min] = dp[i - 1][min];

                if (workout.duration() <= min) {
                    dp[i][min] = Math.max(
                            dp[i][min],
                            workout.caloriesBurned() + dp[i - 1][min - workout.duration()]
                    );
                }
            }
        }
        return new OptimalPlanDP(N, dp);
    }

    private record OptimalPlanDP(int N, int[][] dp) {
    }

    private List<Workout> getWorkouts(int totalMinutes, int n, int[][] dp) {
        List<Workout> chosenItems = new ArrayList<>();
        int w = totalMinutes;

        for (int i = n; i > 0; i--) {

            if (dp[i][w] != dp[i - 1][w]) {

                Workout workout = this.workouts.get(i - 1);
                chosenItems.add(workout);

                w -= workout.duration();
            }
        }

        chosenItems.sort(BY_CALORIES_THEN_BY_DIFFICULTY);

        return chosenItems;
    }

    @Override
    public Map<WorkoutType, List<Workout>> getWorkoutsGroupedByType() {
        Map<WorkoutType, List<Workout>> result = new EnumMap<>(WorkoutType.class);

        for (var entry : workoutsByType.entrySet()) {
            result.put(entry.getKey(), List.copyOf(entry.getValue())); // unmodifiable copy
        }

        return Map.copyOf(result); // unmodifiable map
    }

    @Override
    public List<Workout> getWorkoutsSortedByCalories() {
        List<Workout> sorted = new ArrayList<>(workouts);

        sorted.sort(BY_CALORIES_DESC);

        return Collections.unmodifiableList(sorted);
    }

    @Override
    public List<Workout> getWorkoutsSortedByDifficulty() {
        List<Workout> sorted = new ArrayList<>(workouts);

        sorted.sort(BY_DIFFICULTY_DESC);

        return Collections.unmodifiableList(sorted);
    }

    @Override
    public Set<Workout> getUnmodifiableWorkoutSet() {
        return Set.copyOf(workouts);
    }
}
