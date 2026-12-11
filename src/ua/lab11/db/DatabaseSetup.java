package ua.lab11.db;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseSetup {

    private static final Path SCRIPT = Path.of("sql", "lab11.sql");

    private DatabaseSetup() {
    }

    public static void main(String[] args)
            throws IOException, SQLException {
        ConnectionFactory factory = ConnectionFactory.fromDefaultFile();
        String database = factory.databaseName();
        if (!database.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw new IllegalStateException(
                    "Недопустима назва бази даних: " + database);
        }
        ConnectionFactory admin = factory.forDatabase("postgres");
        try (Connection conn = admin.getConnection()) {
            if (exists(conn, database)) {
                System.out.println("База даних " + database + " вже існує");
            } else {
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("CREATE DATABASE " + database);
                }
                System.out.println("Створено базу даних " + database);
            }
        }
        String script = Files.readString(SCRIPT, StandardCharsets.UTF_8);
        int count = 0;
        try (Connection conn = factory.getConnection();
             Statement st = conn.createStatement()) {
            for (String sql : script.split(";")) {
                if (!sql.isBlank()) {
                    st.execute(sql);
                    count++;
                }
            }
        }
        System.out.println(
                "Виконано інструкцій зі скрипта " + SCRIPT + ": " + count);
    }

    private static boolean exists(Connection conn, String database)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM pg_database WHERE datname = ?")) {
            ps.setString(1, database);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
