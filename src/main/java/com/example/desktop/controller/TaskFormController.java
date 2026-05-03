package com.example.desktop.controller;

import com.example.desktop.model.Task;
import com.example.desktop.service.TaskService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ResourceBundle;

public class TaskFormController implements Initializable {

    @FXML private TextField titleField;
    @FXML private TextArea descriptionField;
    @FXML private ComboBox<Task.TaskStatus> statusCombo;
    @FXML private ComboBox<Task.Priority> priorityCombo;
    @FXML private DatePicker dueDatePicker;

    private Stage dialogStage;
    private TaskService taskService;
    private Task task;
    private Runnable onSaved;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        statusCombo.setItems(FXCollections.observableArrayList(Task.TaskStatus.values()));
        priorityCombo.setItems(FXCollections.observableArrayList(Task.Priority.values()));
        statusCombo.setValue(Task.TaskStatus.TODO);
        priorityCombo.setValue(Task.Priority.MEDIUM);
    }

    public void setTask(Task task) {
        this.task = task;
        if (task != null) {
            titleField.setText(task.getTitle());
            descriptionField.setText(task.getDescription());
            statusCombo.setValue(task.getStatus());
            priorityCombo.setValue(task.getPriority());
            if (task.getDueDate() != null) {
                dueDatePicker.setValue(task.getDueDate().toLocalDate());
            }
        }
    }

    @FXML
    private void handleSave() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showAlert("Title is required.");
            return;
        }

        LocalDateTime dueDate = dueDatePicker.getValue() != null
                ? dueDatePicker.getValue().atStartOfDay() : null;

        if (task == null) {
            Task newTask = taskService.createTask(title, descriptionField.getText(), priorityCombo.getValue());
            newTask.setStatus(statusCombo.getValue());
            newTask.setDueDate(dueDate);
            taskService.updateTask(newTask);
        } else {
            task.setTitle(title);
            task.setDescription(descriptionField.getText());
            task.setStatus(statusCombo.getValue());
            task.setPriority(priorityCombo.getValue());
            task.setDueDate(dueDate);
            taskService.updateTask(task);
        }

        if (onSaved != null) onSaved.run();
        dialogStage.close();
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private void showAlert(String message) {
        new Alert(Alert.AlertType.WARNING, message, ButtonType.OK).showAndWait();
    }

    public void setDialogStage(Stage stage) { this.dialogStage = stage; }
    public void setTaskService(TaskService service) { this.taskService = service; }
    public void setOnSaved(Runnable onSaved) { this.onSaved = onSaved; }
}
