package ua.lab11.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ua.lab11.model.Department;

public final class DepartmentDao {

    private final Connection conn;

    public DepartmentDao(Connection conn) {
        this.conn = conn;
    }

    public List<Department> findAll() throws SQLException {
        List<Department> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id, name, phone FROM departments ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    public Optional<Department> findById(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id, name, phone FROM departments WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    private static Department map(ResultSet rs) throws SQLException {
        String phone = rs.getString("phone");
        return new Department(
                rs.getInt("id"),
                rs.getString("name").trim(),
                phone == null ? null : phone.trim());
    }
}
