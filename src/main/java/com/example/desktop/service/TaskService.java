package com.example.desktop.service;

import com.example.desktop.dao.TaskDAO;
import com.example.desktop.model.Task;
import java.util.List;
import java.util.Optional;

public class TaskService {

    private final TaskDAO taskDAO;

    public TaskService() {
        this.taskDAO = new TaskDAO();
    }

    public List<Task> getAllTasks() {
        return taskDAO.findAll();
    }

    public Optional<Task> getTaskById(long id) {
        return taskDAO.findById(id);
    }

    public Task createTask(String title, String description, Task.Priority priority) {
        Task task = Task.builder()
                .title(title)
                .description(description)
                .status(Task.TaskStatus.TODO)
                .priority(priority != null ? priority : Task.Priority.MEDIUM)
                .build();
        return taskDAO.save(task);
    }

    public Task updateTask(Task task) {
        return taskDAO.save(task);
    }

    public void deleteTask(long id) {
        taskDAO.delete(id);
    }

    public List<Task> getTasksByStatus(Task.TaskStatus status) {
        return taskDAO.findAll().stream()
                .filter(t -> t.getStatus() == status)
                .toList();
    }
}
