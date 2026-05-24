package database;

import database.model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientService {

    private static final int NAME_MIN_LENGTH = 2;
    private static final int NAME_MAX_LENGTH = 1000;

    private final Connection conn = Database.getInstance().getConnection();

    public long create(String name) {
        String validatedName = validateName(name);

        try (PreparedStatement statement = conn.prepareStatement(
                "INSERT INTO client (name) VALUES (?)",
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, validatedName);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new RuntimeException("Failed to retrieve generated client id");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create client", e);
        }
    }

    public String getById(long id) {
        validateId(id);

        try (PreparedStatement statement = conn.prepareStatement(
                "SELECT name FROM client WHERE id = ?")) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("name");
                }
            }
            throw new IllegalArgumentException("Client not found with id: " + id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get client", e);
        }
    }

    public void setName(long id, String name) {
        validateId(id);
        String validatedName = validateName(name);

        try (PreparedStatement statement = conn.prepareStatement(
                "UPDATE client SET name = ? WHERE id = ?")) {
            statement.setString(1, validatedName);
            statement.setLong(2, id);

            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Client not found with id: " + id);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update client", e);
        }
    }

    public void deleteById(long id) {
        validateId(id);

        try (PreparedStatement statement = conn.prepareStatement(
                "DELETE FROM client WHERE id = ?")) {
            statement.setLong(1, id);

            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Client not found with id: " + id);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete client", e);
        }
    }

    public List<Client> listAll() {
        List<Client> clients = new ArrayList<>();

        try (PreparedStatement statement = conn.prepareStatement(
                "SELECT id, name FROM client ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                clients.add(new Client(
                        resultSet.getLong("id"),
                        resultSet.getString("name")));
            }
            return clients;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to list clients", e);
        }
    }

    private static void validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Client id must be positive: " + id);
        }
    }

    private static String validateName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Client name must not be null");
        }
        String trimmed = name.trim();
        if (trimmed.length() < NAME_MIN_LENGTH || trimmed.length() > NAME_MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Client name length must be between " + NAME_MIN_LENGTH
                            + " and " + NAME_MAX_LENGTH + " characters");
        }
        return trimmed;
    }
}
