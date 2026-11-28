
package com.herspace.controller;

import com.herspace.model.Workout;

import java.io.IOException;
import java.time.LocalDate;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.Scene;

import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.stage.Modality;
import javafx.stage.Stage;

public class WorkoutsController {

    @FXML
    private TableView<Workout> workoutTable;

    @FXML
    private TableColumn<Workout, String> nameColumn;

    @FXML
    private TableColumn<Workout, String> typeColumn;

    @FXML
    private TableColumn<Workout, Integer> durationColumn;

    @FXML
    private TableColumn<Workout, LocalDate> dateColumn;

    @FXML
    private TableColumn<Workout, String> statusColumn;

    // Shared workout list during the application session
    private static final ObservableList<Workout> workouts =
            FXCollections.observableArrayList();

    // Gives the Dashboard read access to the workouts list
    public static ObservableList<Workout> getWorkouts() {
        return workouts;
    }

    // Initialize the workout table
    @FXML
    public void initialize() {

        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("name"));

        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("type"));

        durationColumn.setCellValueFactory(
                new PropertyValueFactory<>("duration"));

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("date"));

        // Display the workout status as text
        statusColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getStatus()));

        workoutTable.setItems(workouts);

        workoutTable.setPlaceholder(
                new Label("No workouts added yet."));
    }

    // Open the dialog to add a new workout
    @FXML
    private void handleAddWorkout() {

        Workout newWorkout = openWorkoutDialog(null);

        if (newWorkout != null) {

            workouts.add(newWorkout);
            workoutTable.refresh();
        }
    }

    // Mark the selected workout as completed
    @FXML
    private void handleCompleteWorkout() {

        Workout selected = getSelectedWorkout();

        if (selected == null) {
            showMessage("Please select a workout first.");
            return;
        }

        if (selected.isCompleted()) {
            showMessage("This workout is already completed.");
            return;
        }

        selected.setCompleted(true);

        workoutTable.refresh();
    }

    // Open the dialog to edit the selected workout
    @FXML
    private void handleEditWorkout() {

        Workout selected = getSelectedWorkout();

        if (selected == null) {
            showMessage("Please select a workout to edit.");
            return;
        }

        Workout updated = openWorkoutDialog(selected);

        if (updated != null) {

            selected.setName(updated.getName());
            selected.setType(updated.getType());
            selected.setDuration(updated.getDuration());
            selected.setDate(updated.getDate());

            workoutTable.refresh();
        }
    }

    // Delete the selected workout after confirmation
    @FXML
    private void handleDeleteWorkout() {

        Workout selected = getSelectedWorkout();

        if (selected == null) {
            showMessage("Please select a workout to delete.");
            return;
        }

        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirm.setTitle("HERSPACE");
        confirm.setHeaderText("Delete Workout");
        confirm.setContentText(
                "Are you sure you want to delete this workout?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            workouts.remove(selected);
        }
    }

    // Get the currently selected workout from the table
    private Workout getSelectedWorkout() {

        return workoutTable.getSelectionModel()
                .getSelectedItem();
    }

    // Load and display the reusable workout input dialog
    private Workout openWorkoutDialog(Workout existing) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/herspace/view/WorkoutDialog.fxml"));

            Parent root = loader.load();

            WorkoutDialogController controller =
                    loader.getController();

            // Pass existing data when editing
            controller.setWorkout(existing);

            Stage stage = new Stage();

            stage.setTitle(
                    existing == null
                    ? "Add Workout"
                    : "Edit Workout");

            stage.setScene(new Scene(root));

            stage.initOwner(
                    workoutTable.getScene().getWindow());

            stage.initModality(Modality.WINDOW_MODAL);

            stage.setResizable(false);

            // Wait until the user closes the dialog
            stage.showAndWait();

            return controller.getResult();

        } catch (IOException e) {

            e.printStackTrace();

            showMessage("Unable to open the workout dialog.");

            return null;
        }
    }

    // Display information and error messages
    private void showMessage(String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION);

        alert.setTitle("HERSPACE");
        alert.setHeaderText(null);
        alert.setContentText(message);

        if (workoutTable.getScene() != null) {

            alert.initOwner(
                    workoutTable.getScene().getWindow());
        }

        alert.showAndWait();
    }
}
