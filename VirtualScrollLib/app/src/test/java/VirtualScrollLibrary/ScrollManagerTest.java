package VirtualScrollLibrary;

import org.junit.jupiter.api.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ScrollManagerTest {

    private static int testUploaderId;
    private static int createdScrollId;
    private static final String TEST_SCROLL_NAME = "Test Scroll";
    private static final String UPDATED_SCROLL_NAME = "Updated Scroll";
    private static final byte[] INITIAL_CONTENT = "This is the initial content.".getBytes(StandardCharsets.UTF_8);
    private static final byte[] UPDATED_CONTENT = "This is the updated content.".getBytes(StandardCharsets.UTF_8);

    private static Connection sharedConn;

    @BeforeAll
    static void setupUploader() throws Exception {
        System.setProperty("test.mode", "true");
        testUploaderId = 185;  
        assertTrue(DatabaseManager.checkUploaderId(testUploaderId), 
            "Uploader ID must exist in the database.");

        sharedConn = DriverManager.getConnection(getUrl(), getUser(), getPass());
        sharedConn.setAutoCommit(false);
    }

    @AfterAll
    static void teardown() throws Exception {
        if (sharedConn != null && !sharedConn.isClosed()) {
            sharedConn.rollback();
            sharedConn.close();
        }
    }

    @Test
    @Order(1)
    void testAddScroll() throws Exception {
        assertDoesNotThrow(() -> {
            DatabaseManager.addScroll(TEST_SCROLL_NAME, testUploaderId, INITIAL_CONTENT);

            try (PreparedStatement ps = sharedConn.prepareStatement(
                    "SELECT scroll_id, name, uploader_id FROM scroll WHERE name = ? AND uploader_id = ?")) {
                ps.setString(1, TEST_SCROLL_NAME);
                ps.setInt(2, testUploaderId);
                ResultSet rs = ps.executeQuery();
                assertTrue(rs.next(), "Scroll should be inserted.");
                createdScrollId = rs.getInt("scroll_id");
                assertEquals(TEST_SCROLL_NAME, rs.getString("name"));
            }
        });
    }

    @Test
    @Order(2)
    void testUpdateScrollName() throws Exception {
        assumeTrue(createdScrollId > 0, "Scroll must exist from previous test.");

        assertDoesNotThrow(() -> {
            DatabaseManager.updateScrollName(UPDATED_SCROLL_NAME, testUploaderId, createdScrollId);

            try (PreparedStatement ps = sharedConn.prepareStatement(
                    "SELECT name FROM scroll WHERE scroll_id = ?")) {
                ps.setInt(1, createdScrollId);
                ResultSet rs = ps.executeQuery();
                assertTrue(rs.next());
                assertEquals(UPDATED_SCROLL_NAME, rs.getString("name"));
            }
        });
    }

    @Test
    @Order(3)
    void testUpdateScrollContents() throws Exception {
        assumeTrue(createdScrollId > 0, "Scroll must exist for update.");

        assertDoesNotThrow(() -> {
            DatabaseManager.updateScrollContents(UPDATED_CONTENT, testUploaderId, createdScrollId);

            try (PreparedStatement ps = sharedConn.prepareStatement(
                    "SELECT contents FROM scroll WHERE scroll_id = ?")) {
                ps.setInt(1, createdScrollId);
                ResultSet rs = ps.executeQuery();
                assertTrue(rs.next());
                assertArrayEquals(UPDATED_CONTENT, rs.getBytes("contents"));
            }
        });
    }

    @Test
    @Order(4)
    void testDeleteScrolls() throws Exception {
        assumeTrue(createdScrollId > 0, "Scroll must exist for deletion.");

        assertDoesNotThrow(() -> {
            DatabaseManager.deleteScrolls(createdScrollId, testUploaderId);

            try (PreparedStatement ps = sharedConn.prepareStatement(
                    "SELECT scroll_id FROM scroll WHERE scroll_id = ?")) {
                ps.setInt(1, createdScrollId);
                ResultSet rs = ps.executeQuery();
                assertFalse(rs.next(), "Scroll should be deleted.");
            }
        });
    }

    private static String getUrl() throws Exception {
        var x = DatabaseManager.class.getDeclaredField("URL");
        x.setAccessible(true);
        return (String) x.get(null);
    }

    private static String getUser() throws Exception {
        var x = DatabaseManager.class.getDeclaredField("USER");
        x.setAccessible(true);
        return (String) x.get(null);
    }

    private static String getPass() throws Exception {
        var x = DatabaseManager.class.getDeclaredField("PASS");
        x.setAccessible(true);
        return (String) x.get(null);
    }
}
