
package com.herspace.controller;

import com.herspace.model.Workout;

import java.time.LocalDate;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class WorkoutsController {

    // References to the workout table and its columns in the FXML file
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

    // Shared ObservableList that stores all workout records
    // Changes to this list are automatically reflected in the TableView
    private static final ObservableList<Workout> workouts =
            FXCollections.observableArrayList();

    // Initializes the workout table when the page is loaded
    @FXML
    public void initialize() {

        // Connect each table column to its corresponding Workout property
        nameColumn.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("name"));

        typeColumn.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("type"));

        durationColumn.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("duration"));

        dateColumn.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("date"));

        // Display the workout status using the getStatus() method
        statusColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getStatus()));

        // Connect the ObservableList to the workout table
        workoutTable.setItems(workouts);
    }

    // Opens a dialog to enter and add a new workout
    @FXML
    private void handleAddWorkout() {

        Workout workout = showWorkoutDialog(null);

        // Add the workout only if the user saves the dialog
        if (workout != null) {
            workouts.add(workout);
            workoutTable.refresh();
        }
    }

    // Marks the selected workout as completed
    @FXML
    private void handleCompleteWorkout() {

        // Get the currently selected workout from the table
        Workout selected = workoutTable
                .getSelectionModel().getSelectedItem();

        // Check whether a workout has been selected
        if (selected == null) {
            showMessage("Please select a workout first.");
            return;
        }

        // Prevent completing the same workout more than once
        if (selected.isCompleted()) {
            showMessage("This workout is already completed.");
            return;
        }

        // Update the workout completion status
        selected.setCompleted(true);

        // Refresh the table to display the updated status
        workoutTable.refresh();
    }

    // Opens a dialog to edit the selected workout
    @FXML
    private void handleEditWorkout() {

        Workout selected = workoutTable
                .getSelectionModel().getSelectedItem();

        // Check whether a workout has been selected
        if (selected == null) {
            showMessage("Please select a workout to edit.");
            return;
        }

        // Open the dialog with the existing workout information
        Workout updated = showWorkoutDialog(selected);

        // Refresh the table if the workout was successfully updated
        if (updated != null) {
            workoutTable.refresh();
        }
    }

    // Deletes the selected workout after user confirmation
    @FXML
    private void handleDeleteWorkout() {

        Workout selected = workoutTable
                .getSelectionModel().getSelectedItem();

        // Check whether a workout has been selected
        if (selected == null) {
            showMessage("Please select a workout to delete.");
            return;
        }

        // Display a confirmation dialog before deleting the workout
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);

        confirm.setTitle("Delete Workout");
        confirm.setHeaderText("Delete selected workout?");
        confirm.setContentText("Are you sure you want to delete it?");

        // Remove the workout only if the user confirms the deletion
        if (confirm.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            workouts.remove(selected);
        }
    }

    // Creates a dialog for adding a new workout or editing an existing one
    private Workout showWorkoutDialog(Workout existing) {

        Dialog<ButtonType> dialog = new Dialog<>();

        // Set the dialog title based on the selected operation
        dialog.setTitle(
                existing == null ? "Add Workout" : "Edit Workout");

        dialog.setHeaderText(
                existing == null
                ? "Enter workout details"
                : "Update workout details");

        // Define the Save and Cancel buttons
        ButtonType saveButton =
                new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton, ButtonType.CANCEL);

        // Create input fields for workout information
        TextField nameField = new TextField();
        nameField.setPromptText("Workout name");

        // Provide predefined workout types
        ComboBox<String> typeBox = new ComboBox<>();

        typeBox.getItems().addAll(
                "Strength",
                "Cardio",
                "Yoga",
                "Flexibility",
                "Other"
        );

        typeBox.setPromptText("Select type");

        TextField durationField = new TextField();
        durationField.setPromptText("Duration in minutes");

        // Allow the user to select the workout date
        DatePicker datePicker = new DatePicker();

        datePicker.setValue(LocalDate.now());

        // If editing, fill the input fields with existing workout data
        if (existing != null) {

            nameField.setText(existing.getName());
            typeBox.setValue(existing.getType());
            durationField.setText(
                    String.valueOf(existing.getDuration()));
            datePicker.setValue(existing.getDate());
        }

        // Arrange all input fields in a GridPane layout
        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(12);

        grid.addRow(0, new Label("Name:"), nameField);
        grid.addRow(1, new Label("Type:"), typeBox);
        grid.addRow(2, new Label("Duration:"), durationField);
        grid.addRow(3, new Label("Date:"), datePicker);

        // Add the form to the dialog window
        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().setPrefWidth(400);

        // Return without saving if the user cancels the dialog
        if (dialog.showAndWait().orElse(ButtonType.CANCEL)
                != saveButton) {
            return null;
        }

        // Retrieve the values entered by the user
        String name = nameField.getText().trim();
        String type = typeBox.getValue();
        String durationText = durationField.getText().trim();
        LocalDate date = datePicker.getValue();

        // Validate that all required fields are filled
        if (name.isEmpty() || type == null
                || durationText.isEmpty() || date == null) {

            showMessage("Please fill in all fields.");
            return null;
        }

        try {

            // Convert the duration input from String to Integer
            int duration = Integer.parseInt(durationText);

            // Ensure that the workout duration is a positive number
            if (duration <= 0) {
                showMessage("Duration must be greater than zero.");
                return null;
            }

            // Create a new Workout object when adding a workout
            if (existing == null) {

                return new Workout(name, type, duration, date);

            } else {

                // Update the existing Workout object when editing
                existing.setName(name);
                existing.setType(type);
                existing.setDuration(duration);
                existing.setDate(date);

                return existing;
            }

        } catch (NumberFormatException e) {

            // Display an error if the duration is not a valid integer
            showMessage("Please enter a valid duration.");
            return null;
        }
    }

    // Displays an information alert to the user
    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Workouts");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
