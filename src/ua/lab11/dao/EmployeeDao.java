package ua.lab11.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ua.lab11.model.Employee;

public final class EmployeeDao {

    private static final String SELECT =
            "SELECT e.id, e.last_name, e.first_name, e.position, "
                    + "e.department_id, d.name AS department "
                    + "FROM employees e "
                    + "JOIN departments d ON d.id = e.department_id ";

    private final Connection conn;

    public EmployeeDao(Connection conn) {
        this.conn = conn;
    }

    public List<Employee> findAll() throws SQLException {
        try (PreparedStatement ps =
                     conn.prepareStatement(SELECT + "ORDER BY e.id")) {
            return list(ps);
        }
    }

    public List<Employee> findByDepartment(int departmentId)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                SELECT + "WHERE e.department_id = ? ORDER BY e.id")) {
            ps.setInt(1, departmentId);
            return list(ps);
        }
    }

    public Optional<Employee> findById(int id) throws SQLException {
        try (PreparedStatement ps =
                     conn.prepareStatement(SELECT + "WHERE e.id = ?")) {
            ps.setInt(1, id);
            List<Employee> found = list(ps);
            return found.isEmpty()
                    ? Optional.empty()
                    : Optional.of(found.get(0));
        }
    }

    public boolean delete(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM employees WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static List<Employee> list(PreparedStatement ps)
            throws SQLException {
        List<Employee> result = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Employee(
                        rs.getInt("id"),
                        rs.getString("last_name"),
                        rs.getString("first_name"),
                        rs.getString("position"),
                        rs.getInt("department_id"),
                        rs.getString("department").trim()));
            }
        }
        return result;
    }
}
