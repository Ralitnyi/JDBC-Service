package database;

import database.model.Client;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientServiceTest {

    private static final String TEST_DB_URL = "jdbc:h2:mem:client_service_test;DB_CLOSE_DELAY=-1";

    private ClientService clientService;

    @BeforeAll
    static void initDatabase() {
        System.setProperty("database.url", TEST_DB_URL);
        Database.resetForTests();
        Flyway.configure()
                .dataSource(TEST_DB_URL, "sa", "")
                .locations("classpath:db/migration")
                .load()
                .migrate();
    }

    @AfterAll
    static void tearDownDatabase() {
        Database.resetForTests();
        System.clearProperty("database.url");
    }

    @BeforeEach
    void setUp() throws SQLException {
        clientService = new ClientService();
        try (Statement statement = Database.getInstance().getConnection().createStatement()) {
            statement.execute("DELETE FROM client");
        }
    }

    @Test
    void create_returnsGeneratedId() {
        long id = clientService.create("Acme Corp");

        assertTrue(id > 0);
        assertEquals("Acme Corp", clientService.getById(id));
    }

    @Test
    void create_trimsName() {
        long id = clientService.create("  Wayne Enterprises  ");

        assertEquals("Wayne Enterprises", clientService.getById(id));
    }

    @Test
    void setName_updatesClient() {
        long id = clientService.create("Old Name");

        clientService.setName(id, "New Name");

        assertEquals("New Name", clientService.getById(id));
    }

    @Test
    void deleteById_removesClient() {
        long id = clientService.create("To Delete");

        clientService.deleteById(id);

        assertThrows(IllegalArgumentException.class, () -> clientService.getById(id));
    }

    @Test
    void listAll_returnsAllClientsOrderedById() {
        long firstId = clientService.create("Alpha");
        long secondId = clientService.create("Beta");

        List<Client> clients = clientService.listAll();

        assertEquals(2, clients.size());
        assertEquals(new Client(firstId, "Alpha"), clients.get(0));
        assertEquals(new Client(secondId, "Beta"), clients.get(1));
    }

    @Test
    void create_rejectsNullName() {
        assertThrows(IllegalArgumentException.class, () -> clientService.create(null));
    }

    @Test
    void create_rejectsTooShortName() {
        assertThrows(IllegalArgumentException.class, () -> clientService.create("A"));
    }

    @Test
    void create_rejectsTooLongName() {
        String tooLong = "x".repeat(1001);
        assertThrows(IllegalArgumentException.class, () -> clientService.create(tooLong));
    }

    @Test
    void create_rejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> clientService.create("   "));
    }

    @Test
    void getById_rejectsNonPositiveId() {
        assertThrows(IllegalArgumentException.class, () -> clientService.getById(0));
        assertThrows(IllegalArgumentException.class, () -> clientService.getById(-1));
    }

    @Test
    void getById_throwsWhenClientNotFound() {
        assertThrows(IllegalArgumentException.class, () -> clientService.getById(999));
    }

    @Test
    void setName_rejectsInvalidName() {
        long id = clientService.create("Valid");

        assertThrows(IllegalArgumentException.class, () -> clientService.setName(id, "X"));
    }

    @Test
    void setName_rejectsNonPositiveId() {
        assertThrows(IllegalArgumentException.class, () -> clientService.setName(0, "Valid"));
    }

    @Test
    void setName_throwsWhenClientNotFound() {
        assertThrows(IllegalArgumentException.class, () -> clientService.setName(999, "Valid"));
    }

    @Test
    void deleteById_rejectsNonPositiveId() {
        assertThrows(IllegalArgumentException.class, () -> clientService.deleteById(0));
    }

    @Test
    void deleteById_throwsWhenClientNotFound() {
        assertThrows(IllegalArgumentException.class, () -> clientService.deleteById(999));
    }
}
