
package com.herspace.controller;

import com.herspace.model.Workout;

import java.time.LocalDate;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class WorkoutDialogController {

    @FXML
    private TextField nameField;

    @FXML
    private ComboBox<String> typeBox;

    @FXML
    private Spinner<Integer> durationSpinner;

    @FXML
    private DatePicker datePicker;

    @FXML
    private Button saveButton;

    private Workout result;

    
    @FXML
private Label dialogTitle;
    
    
    // Initialize the input fields when the dialog opens
    @FXML
    public void initialize() {

        typeBox.getItems().addAll(
                "Strength",
                "Cardio",
                "Yoga",
                "Flexibility",
                "Other"
        );

        // Set the default workout duration
        durationSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(
                        1, 300, 30
                )
        );

        // Set today's date as the default date
        datePicker.setValue(LocalDate.now());
    }

    // Load existing workout data when editing
   
public void setWorkout(Workout workout) {

    if (workout != null) {

        // Change the dialog title when editing
        dialogTitle.setText("Edit Workout");
        saveButton.setText("Update Workout");

        nameField.setText(workout.getName());
        typeBox.setValue(workout.getType());

        durationSpinner.getValueFactory()
                .setValue(workout.getDuration());

        datePicker.setValue(workout.getDate());

    } else {

        dialogTitle.setText("Add Workout");
        saveButton.setText("Add Workout");
    }
}


    // Validate the input and save the workout
    @FXML
    private void handleSave() {

        String name = nameField.getText().trim();
        String type = typeBox.getValue();

        int duration = durationSpinner.getValue();

        LocalDate date = datePicker.getValue();

        // Check that all required fields are filled
        if (name.isEmpty() || type == null || date == null) {

            showMessage("Please fill in all fields.");
            return;
        }

        // Create a new workout object
        result = new Workout(name, type, duration, date);

        // Close the dialog after saving
        closeDialog();
    }

    // Close the dialog without saving
    @FXML
    private void handleCancel() {
        result = null;
        closeDialog();
    }

    // Return the saved workout to the main controller
    public Workout getResult() {
        return result;
    }

    // Close the current dialog window
    private void closeDialog() {

        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }

    // Display validation messages
    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("HERSPACE");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
