package database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitService {
    public static void main(String[] args) {
        Connection conn = Database.getInstance().getConnection();
        Path path = Paths.get("sql", "init_db.sql");

        try (Statement statement = conn.createStatement()) {
            String init_sql = Files.readString(path);
            statement.execute(init_sql);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read init script", e);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute init script", e);
        }
    }
}
