package com.herspace.model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Holds all the information displayed on the Dashboard.
 *
 * The values are not stored here: they are calculated from the
 * data of the other pages every time the Dashboard opens:
 *   - Workouts page  -> workouts completed and today's workout
 *   - Nutrition page -> calories eaten
 *   - Goals page     -> the active goal and its progress
 * Only water is kept here, because it is logged from the Dashboard.
 *
 * Relationships between the model classes:
 *   DashboardData 1 ---- * DailyRecord  (the last 7 days)
 *   DashboardData 1 ---- 0..1 Workout   (today's workout)
 *   DashboardData 1 ---- 0..1 Goal      (the active goal)
 *
 * One shared instance is kept for the whole application run,
 * so the water entries stay when the user changes pages.
 */
public class DashboardData {

    // Daily water target used by the weekly summary (liters)
    public static final double DAILY_WATER_TARGET = 2.0;

    // Largest amount of water accepted in a single entry (liters)
    public static final double MAX_WATER_PER_ENTRY = 3.0;

    // Number of days shown in the weekly summary
    private static final int DAYS = 7;

    private static DashboardData instance;

    // One record per day, today is always the last one
    private final ObservableList<DailyRecord> weekRecords =
            FXCollections.observableArrayList();

    // Water logged from the Dashboard, saved per day
    private final Map<LocalDate, Double> waterByDay = new HashMap<>();

    // Today's workout from the Workouts page (null when none is planned)
    private final ObjectProperty<Workout> todayWorkout =
            new SimpleObjectProperty<>();
    private final BooleanProperty todayWorkoutDone =
            new SimpleBooleanProperty(false);

    // The goal shown on the Dashboard (null when there is no active goal)
    private final ObjectProperty<Goal> activeGoal =
            new SimpleObjectProperty<>();
    private final DoubleProperty goalProgress =
            new SimpleDoubleProperty(0);

    private final List<String> tips;
    private int currentTipIndex = 0;

    private DashboardData() {

        tips = Arrays.asList(
            "Stay consistent! Small daily efforts lead to big results.",
            "Drink a glass of water before every meal.",
            "Rest days are part of the plan, your muscles grow while you rest.",
            "Warm up for 5 minutes before you start any workout.",
            "Add protein to your breakfast to stay full for longer."
        );
    }

    // Returns the single shared Dashboard data object
    public static DashboardData getInstance() {
        if (instance == null) {
            instance = new DashboardData();
        }
        return instance;
    }

    // ===== Reading the data of the other pages =====

    /**
     * Recalculates every Dashboard value from the lists of the
     * Workouts, Nutrition and Goals pages.
     */
    public void refresh(List<Workout> workouts, List<Meal> meals,
                        List<Goal> goals) {

        LocalDate today = LocalDate.now();

        // Create the 7 day records the first time (or when the day changes)
        if (weekRecords.isEmpty() || !getToday().getDate().equals(today)) {
            weekRecords.setAll(
                IntStream.range(0, DAYS)
                    .mapToObj(i -> new DailyRecord(
                            today.minusDays(DAYS - 1 - i), 0, 0, 0))
                    .collect(Collectors.toList())
            );
        }

        // Fill each day with the real values
        weekRecords.forEach(record -> {

            LocalDate day = record.getDate();

            double calories = meals.stream()
                    .filter(m -> day.equals(m.getDate()))
                    .collect(Collectors.summingDouble(Meal::getCalories));

            long completed = workouts.stream()
                    .filter(w -> w.isCompleted() && day.equals(w.getDate()))
                    .count();

            record.setCalories((int) Math.round(calories));
            record.setWorkoutsCompleted((int) completed);
            record.setWaterLiters(waterByDay.getOrDefault(day, 0.0));
        });

        // Today's workout: a workout that is not done yet comes first
        Workout workout = workouts.stream()
                .filter(w -> today.equals(w.getDate()))
                .sorted(Comparator.comparing(Workout::isCompleted))
                .findFirst()
                .orElse(null);

        todayWorkout.set(workout);
        todayWorkoutDone.set(workout != null && workout.isCompleted());

        // Active goal: the unfinished goal with the closest deadline
        Goal goal = goals.stream()
                .filter(g -> !g.isCompleted())
                .min(Comparator.comparing(Goal::getDeadline))
                .orElse(null);

        activeGoal.set(goal);
        goalProgress.set(goal == null ? 0 : goal.getProgress());
    }

    // ===== Basic getters =====

    public ObservableList<DailyRecord> getWeekRecords() {
        return weekRecords;
    }

    // Today's record is always the last one in the list
    public DailyRecord getToday() {
        return weekRecords.get(weekRecords.size() - 1);
    }

    public ObjectProperty<Workout> todayWorkoutProperty() {
        return todayWorkout;
    }

    public BooleanProperty todayWorkoutDoneProperty() {
        return todayWorkoutDone;
    }

    public ObjectProperty<Goal> activeGoalProperty() {
        return activeGoal;
    }

    public DoubleProperty goalProgressProperty() {
        return goalProgress;
    }

    // ===== Actions =====

    /**
     * Adds water to today's record after validating the amount.
     *
     * @throws IllegalArgumentException if the amount is not valid
     */
    public void addWater(double liters) {

        if (liters <= 0 || liters > MAX_WATER_PER_ENTRY) {
            throw new IllegalArgumentException(
                "Water must be between 0.1 and " + MAX_WATER_PER_ENTRY + " L.");
        }

        DailyRecord today = getToday();
        double total = today.getWaterLiters() + liters;

        waterByDay.put(today.getDate(), total);
        today.setWaterLiters(total);
    }

    /**
     * Marks today's workout as completed. The same Workout object is
     * shown on the Workouts page, so it shows "Completed" there too.
     */
    public void completeTodayWorkout() {

        Workout workout = todayWorkout.get();

        if (workout == null || workout.isCompleted()) {
            return;
        }

        workout.setCompleted(true);
    }

    // Moves to the next tip and returns it
    public String nextTip() {
        currentTipIndex = (currentTipIndex + 1) % tips.size();
        return getCurrentTip();
    }

    public String getCurrentTip() {
        return tips.get(currentTipIndex);
    }

    // ===== Weekly statistics (streams + Collectors) =====

    // Total workouts done in the last 7 days
    public int getWeeklyWorkouts() {
        return weekRecords.stream()
                .collect(Collectors.summingInt(DailyRecord::getWorkoutsCompleted));
    }

    // Average calories per day, counting only the days with meals
    public double getAverageCalories() {
        return weekRecords.stream()
                .filter(r -> r.getCalories() > 0)
                .collect(Collectors.averagingInt(DailyRecord::getCalories));
    }

    // Total water drunk in the last 7 days
    public double getWeeklyWater() {
        return weekRecords.stream()
                .collect(Collectors.summingDouble(DailyRecord::getWaterLiters));
    }

    // Number of days where the water target was reached
    public long getDaysWaterTargetReached() {

        Map<Boolean, Long> split = weekRecords.stream()
                .collect(Collectors.partitioningBy(
                        r -> r.getWaterLiters() >= DAILY_WATER_TARGET,
                        Collectors.counting()));

        return split.get(true);
    }
}
