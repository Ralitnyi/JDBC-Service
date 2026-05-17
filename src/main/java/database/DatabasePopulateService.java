package database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabasePopulateService {
    public static void main(String[] args) {
        Connection conn = Database.getInstance().getConnection();
        Path path = Paths.get("sql", "populate_db.sql");

        try (Statement statement = conn.createStatement()) {
            String populate_sql = Files.readString(path);
            statement.execute(populate_sql);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read populate script", e);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute populate script", e);
        }
    }
}
