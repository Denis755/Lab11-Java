package ua.lab11.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import ua.lab11.model.Task;

public final class TaskDao {

    private static final String SELECT =
            "SELECT t.id, t.description, t.employee_id, "
                    + "e.last_name || ' ' || e.first_name AS employee "
                    + "FROM tasks t JOIN employees e ON e.id = t.employee_id ";

    private final Connection conn;

    public TaskDao(Connection conn) {
        this.conn = conn;
    }

    public List<Task> findAll() throws SQLException {
        try (PreparedStatement ps =
                     conn.prepareStatement(SELECT + "ORDER BY t.id")) {
            return list(ps);
        }
    }

    public List<Task> findByEmployee(int employeeId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                SELECT + "WHERE t.employee_id = ? ORDER BY t.id")) {
            ps.setInt(1, employeeId);
            return list(ps);
        }
    }

    public int add(int employeeId, String description) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO tasks (description, employee_id) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, description);
            ps.setInt(2, employeeId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static List<Task> list(PreparedStatement ps) throws SQLException {
        List<Task> result = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Task(
                        rs.getInt("id"),
                        rs.getString("description"),
                        rs.getInt("employee_id"),
                        rs.getString("employee")));
            }
        }
        return result;
    }
}
