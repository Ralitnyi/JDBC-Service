package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {
    private static final String DEFAULT_URL = "jdbc:h2:file:~/my_db";
    private static final String URL_PROPERTY = "database.url";

    private final String url = System.getProperty(URL_PROPERTY, DEFAULT_URL);

    private final Connection connection;
    private static Database instance;

    private Database() {
        try {
            this.connection = DriverManager.getConnection(url, "sa", "");
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to connect to database", ex);
        }
    }

    public static synchronized Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    static synchronized void resetForTests() {
        if (instance != null) {
            try {
                instance.connection.close();
            } catch (SQLException ignored) {
                // test cleanup
            }
            instance = null;
        }
    }
}
