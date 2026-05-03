package com.example.desktop.controller;

import com.example.desktop.model.Task;
import com.example.desktop.service.TaskService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private TableView<Task> taskTable;
    @FXML private TableColumn<Task, String> titleColumn;
    @FXML private TableColumn<Task, Task.TaskStatus> statusColumn;
    @FXML private TableColumn<Task, Task.Priority> priorityColumn;
    @FXML private TableColumn<Task, String> dueDateColumn;
    @FXML private TableColumn<Task, Void> actionsColumn;
    @FXML private ComboBox<String> filterComboBox;
    @FXML private Label totalLabel;
    @FXML private Label todoLabel;
    @FXML private Label inProgressLabel;
    @FXML private Label doneLabel;

    private final TaskService taskService = new TaskService();
    private final ObservableList<Task> taskList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupColumns();
        setupFilter();
        loadTasks();
    }

    private void setupColumns() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        priorityColumn.setCellValueFactory(new PropertyValueFactory<>("priority"));
        dueDateColumn.setCellValueFactory(new PropertyValueFactory<>("dueDate"));

        // Actions column with Edit/Delete buttons
        actionsColumn.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox hbox = new HBox(6, editBtn, deleteBtn);

            {
                editBtn.setOnAction(e -> handleEditTask(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> handleDeleteTask(getTableView().getItems().get(getIndex())));
                editBtn.getStyleClass().add("btn-small");
                deleteBtn.getStyleClass().addAll("btn-small", "btn-danger");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });

        taskTable.setItems(taskList);
    }

    private void setupFilter() {
        filterComboBox.setItems(FXCollections.observableArrayList("All", "To Do", "In Progress", "Done"));
        filterComboBox.setValue("All");
        filterComboBox.setOnAction(e -> applyFilter());
    }

    public void loadTasks() {
        taskList.setAll(taskService.getAllTasks());
        updateStatusBar();
    }

    private void applyFilter() {
        String filter = filterComboBox.getValue();
        List<Task> all = taskService.getAllTasks();
        List<Task> filtered = switch (filter) {
            case "To Do" -> all.stream().filter(t -> t.getStatus() == Task.TaskStatus.TODO).toList();
            case "In Progress" -> all.stream().filter(t -> t.getStatus() == Task.TaskStatus.IN_PROGRESS).toList();
            case "Done" -> all.stream().filter(t -> t.getStatus() == Task.TaskStatus.DONE).toList();
            default -> all;
        };
        taskList.setAll(filtered);
    }

    private void updateStatusBar() {
        List<Task> all = taskService.getAllTasks();
        totalLabel.setText("Total: " + all.size());
        todoLabel.setText("To Do: " + all.stream().filter(t -> t.getStatus() == Task.TaskStatus.TODO).count());
        inProgressLabel.setText("In Progress: " + all.stream().filter(t -> t.getStatus() == Task.TaskStatus.IN_PROGRESS).count());
        doneLabel.setText("Done: " + all.stream().filter(t -> t.getStatus() == Task.TaskStatus.DONE).count());
    }

    @FXML
    private void handleNewTask() {
        openTaskForm(null);
    }

    private void handleEditTask(Task task) {
        openTaskForm(task);
    }

    private void handleDeleteTask(Task task) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + task.getTitle() + "\"?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirm Delete");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                taskService.deleteTask(task.getId());
                loadTasks();
            }
        });
    }

    private void openTaskForm(Task task) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/TaskForm.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(task == null ? "New Task" : "Edit Task");
            dialog.setScene(new Scene(loader.load(), 420, 420));
            dialog.getScene().getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

            TaskFormController controller = loader.getController();
            controller.setDialogStage(dialog);
            controller.setTaskService(taskService);
            controller.setTask(task);
            controller.setOnSaved(this::loadTasks);

            dialog.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
