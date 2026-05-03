package com.example.desktop.dao;

import com.example.desktop.model.Task;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskDAO {

    private static final String DB_URL = "jdbc:sqlite:taskmanager.db";

    public TaskDAO() {
        createTable();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void createTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS tasks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT,
                status TEXT NOT NULL DEFAULT 'TODO',
                priority TEXT DEFAULT 'MEDIUM',
                due_date TEXT,
                created_at TEXT NOT NULL
            )
            """;
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create table", e);
        }
    }

    public List<Task> findAll() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks ORDER BY created_at DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) tasks.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch tasks", e);
        }
        return tasks;
    }

    public Optional<Task> findById(long id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find task", e);
        }
        return Optional.empty();
    }

    public Task save(Task task) {
        if (task.getId() == null) return insert(task);
        return update(task);
    }

    private Task insert(Task task) {
        String sql = "INSERT INTO tasks (title, description, status, priority, due_date, created_at) VALUES (?,?,?,?,?,?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());
            ps.setString(3, task.getStatus().name());
            ps.setString(4, task.getPriority() != null ? task.getPriority().name() : "MEDIUM");
            ps.setString(5, task.getDueDate() != null ? task.getDueDate().toString() : null);
            ps.setString(6, LocalDateTime.now().toString());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) task.setId(keys.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert task", e);
        }
        return task;
    }

    private Task update(Task task) {
        String sql = "UPDATE tasks SET title=?, description=?, status=?, priority=?, due_date=? WHERE id=?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());
            ps.setString(3, task.getStatus().name());
            ps.setString(4, task.getPriority() != null ? task.getPriority().name() : "MEDIUM");
            ps.setString(5, task.getDueDate() != null ? task.getDueDate().toString() : null);
            ps.setLong(6, task.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update task", e);
        }
        return task;
    }

    public void delete(long id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete task", e);
        }
    }

    private Task mapRow(ResultSet rs) throws SQLException {
        return Task.builder()
                .id(rs.getLong("id"))
                .title(rs.getString("title"))
                .description(rs.getString("description"))
                .status(Task.TaskStatus.valueOf(rs.getString("status")))
                .priority(rs.getString("priority") != null
                        ? Task.Priority.valueOf(rs.getString("priority"))
                        : Task.Priority.MEDIUM)
                .dueDate(rs.getString("due_date") != null
                        ? LocalDateTime.parse(rs.getString("due_date"))
                        : null)
                .createdAt(rs.getString("created_at") != null
                        ? LocalDateTime.parse(rs.getString("created_at"))
                        : null)
                .build();
    }
}
