package ua.lab11.db;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConnectionFactory {

    public static final Path DEFAULT_FILE =
            Path.of("resources", "db.properties");

    private final String url;
    private final String user;
    private final String password;

    private ConnectionFactory(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static ConnectionFactory fromFile(Path file) throws IOException {
        Properties props = new Properties();
        try (Reader reader =
                     Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            props.load(reader);
        }
        return new ConnectionFactory(
                required(props, "db.url"),
                required(props, "db.user"),
                props.getProperty("db.password", ""));
    }

    public static ConnectionFactory fromDefaultFile() throws IOException {
        return fromFile(DEFAULT_FILE);
    }

    private static String required(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Не задано параметр " + key);
        }
        return value.trim();
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String url() {
        return url;
    }

    public String databaseName() {
        int query = url.indexOf('?');
        String path = query < 0 ? url : url.substring(0, query);
        return path.substring(path.lastIndexOf('/') + 1);
    }

    public ConnectionFactory forDatabase(String database) {
        int slash = url.lastIndexOf('/');
        int query = url.indexOf('?', slash);
        String tail = query < 0 ? "" : url.substring(query);
        String base = url.substring(0, slash + 1);
        return new ConnectionFactory(base + database + tail, user, password);
    }

    @Override
    public String toString() {
        return "ConnectionFactory[" + url + ", user=" + user + "]";
    }
}
