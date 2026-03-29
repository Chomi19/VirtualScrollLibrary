package VirtualScrollLibrary;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.time.OffsetDateTime;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DatabaseManagerTest {

    private static String testUsername;
    private static String testPassword;
    private static int testAccountID;
    private static String testFirstName = "TestFirst";
    private static String testLastName = "TestLast";
    private static String testEmail;
    private static String testPhone = "1234567890";
    
    private static String testUsername2;
    private static int testAccountID2;
    
    @BeforeAll
    public static void setupTestData() {
        System.setProperty("test.mode", "true");

        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        testUsername = "testuser_" + uniqueID;
        testUsername2 = "testuser2_" + uniqueID;
        testPassword = "TestPassword123!";
        testEmail = "test_" + uniqueID + "@example.com";
    }

    @AfterAll
    public static void cleanupTestData() {
        if (testAccountID > 0) {
            DatabaseManager.removeAccount(testAccountID);
        }
        if (testAccountID2 > 0) {
            DatabaseManager.removeAccount(testAccountID2);
        }
    }

    @Test
    @Order(1)
    public void testDecrypt() throws Exception {
        String original = "testPassword";
        SecretKeySpec secretKey = new SecretKeySpec("errno999po63ert3".getBytes(), "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encrypted = cipher.doFinal(original.getBytes("UTF-8"));
        String encryptedString = Base64.getEncoder().encodeToString(encrypted);
        
        String decrypted = DatabaseManager.decrypt(encryptedString);
        assertEquals(original, decrypted);
    }

    @Test
    @Order(2)
    public void testCreateAccount() {
        boolean result = DatabaseManager.createAccount(testUsername, Account.hashPassword(testPassword), testFirstName, testLastName, testPhone, testEmail
        );
        
        assertTrue(result);
        
        testAccountID = Integer.parseInt(DatabaseManager.getAccountID(testUsername));
        assertTrue(testAccountID > 0);
    }

    @Test
    @Order(3)
    public void testCreateAccountDuplicateUsername() {
        assertThrows(DatabaseManager.DatabaseException.class, () -> {
            DatabaseManager.createAccount(testUsername, Account.hashPassword(testPassword),"Another", "User", "9876543210", "different@example.com"
            );
        });
    }

    @Test
    @Order(4)
    public void testGetAccountID() {
        String accountID = DatabaseManager.getAccountID(testUsername);
        assertEquals(String.valueOf(testAccountID), accountID);
    }

    @Test
    @Order(5)
    public void testGetAccountIDNonExistent() {
        String accountID = DatabaseManager.getAccountID("nonexistent_user_12345");
        assertNull(accountID);
    }

    @Test
    @Order(6)
    public void testGetAccountDetails() {
        String firstName = DatabaseManager.getAccountDetails(testUsername, "first_name");
        assertEquals(testFirstName, firstName);
        
        String lastName = DatabaseManager.getAccountDetails(testUsername, "last_name");
        assertEquals(testLastName, lastName);

        String phone = DatabaseManager.getAccountDetails(testUsername, "phone");
        assertEquals(testPhone, phone);
        
        String email = DatabaseManager.getAccountDetails(testUsername, "email");
        assertEquals(testEmail, email);
    }

    @Test
    @Order(7)
    public void testGetFullAccount() {
        Account account = DatabaseManager.getFullAccount(testUsername);
        
        assertNotNull(account);
        assertEquals(testUsername, account.getUsername());
        assertEquals(testFirstName, account.getFirstName());
        assertEquals(testLastName, account.getLastName());
        assertEquals(testEmail, account.getEmail());
        assertEquals(testPhone, account.getPhone());
        assertEquals(0, account.getUploadCount());
    }

    @Test
    @Order(8)
    public void testCheckCredentialsValid() {
        boolean result = DatabaseManager.checkCredentials(testUsername, testPassword);
        assertTrue(result);
    }

    @Test
    @Order(9)
    public void testCheckCredentialsInvalidPassword() {
        boolean result = DatabaseManager.checkCredentials(testUsername, "wrongpassword");
        assertFalse(result);
    }

    @Test
    @Order(10)
    public void testCheckCredentialsNonExistentUser() {
        boolean result = DatabaseManager.checkCredentials("nonexistent_user", "anypassword");
        assertFalse(result);
    }

    @Test
    @Order(11)
    public void testEditAccount() {
        String newEmail = "newemail_" + String.valueOf(System.currentTimeMillis() % 1000000) + "@example.com";
        boolean result = DatabaseManager.editAccount(testAccountID, "email", newEmail);
        
        assertTrue(result);
        
        String updatedEmail = DatabaseManager.getAccountDetails(testUsername, "email");
        assertEquals(newEmail, updatedEmail);
    }

    @Test
    @Order(12)
    public void testEditAccountNonExistent() {
        boolean result = DatabaseManager.editAccount(999999, "email", "test@example.com");
        assertFalse(result);
    }

    @Test
    @Order(13)
    public void testEditAccountDuplicateUsername() {
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        testUsername2 = "testuser2_" + uniqueID;
        DatabaseManager.createAccount(testUsername2,Account.hashPassword("password"), "Test2","User2","1111111111","test2_" + uniqueID + "@example.com"
        );
        testAccountID2 = Integer.parseInt(DatabaseManager.getAccountID(testUsername2));
        
        assertThrows(DatabaseManager.DatabaseException.class, () -> {
            DatabaseManager.editAccount(testAccountID2, "username", testUsername);
        });
    }

    @Test
    @Order(14)
    public void testGetAllAccountsAscending() {
        ArrayList<Account> accounts = DatabaseManager.getAllAccounts("username", true);
        assertNotNull(accounts);
        assertTrue(accounts.size() > 0);
        
        boolean foundTestAccount = false;
        for (Account account : accounts) {
            if (account.getUsername().equals(testUsername)) {
                foundTestAccount = true;
                break;
            }
        }
        assertTrue(foundTestAccount, "Test account should be in the results");
    }

    @Test
    @Order(15)
    public void testCheckUploaderIDValid() {
        boolean result = DatabaseManager.checkUploaderId(testAccountID);
        assertTrue(result);
    }

    @Test
    @Order(16)
    public void testCheckUploaderIDInvalid() {
        boolean result = DatabaseManager.checkUploaderId(-1);
        assertFalse(result);
    }

    @Test
    @Order(17)
    public void testAddScroll() {
        String scrollName = "TestScroll_" + String.valueOf(System.currentTimeMillis() % 1000000);
        byte[] contents = "Test scroll contents".getBytes();
        
        assertDoesNotThrow(() -> {
            DatabaseManager.addScroll(scrollName, testAccountID, contents);
        });
    }

    @Test
    @Order(18)
    public void testGetMyScrolls() {
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "S.scroll_id", true);
        assertNotNull(scrolls);
        assertTrue(scrolls.size() == 1);
    }

    @Test
    @Order(19)
    public void testGetAllScrollsDescending() {
        ArrayList<Scroll> scrolls = DatabaseManager.getAllScrolls("S.scroll_id", false);
        assertNotNull(scrolls);
        assertTrue(scrolls.size() > 0);
    }

    @Test
    @Order(20)
    public void testGetScrollDetails() {
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "S.scroll_id", true);
        if (scrolls.size() > 0) {
            int scrollID = scrolls.get(0).getScrollID();
            Scroll scroll = DatabaseManager.getScrollDetails(scrollID);
            
            assertNotNull(scroll);
            assertEquals(scrollID, scroll.getScrollID());
            assertEquals(testAccountID, scroll.getUploaderID());
        }
    }

    @Test
    @Order(21)
    public void testGetScrollDetailsNonExistent() {
        Scroll scroll = DatabaseManager.getScrollDetails(999999);
        assertNull(scroll);
    }

    @Test
    @Order(22)
    public void testGetFilteredScrollsByName() {
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "S.scroll_id", true);
        if (scrolls.size() > 0) {
            String scrollName = scrolls.get(0).getScrollName();
            ArrayList<Scroll> filtered = DatabaseManager.getFilteredScrolls("S.name", "=", scrollName, "S.scroll_id", true);
            assertNotNull(filtered);
            assertTrue(filtered.size() > 0);
        }
    }

    @Test
    @Order(23)
    public void testGetFilteredScrollsByUploadDate() {
        OffsetDateTime today = OffsetDateTime.now().toLocalDate().atStartOfDay(OffsetDateTime.now().getOffset()).toOffsetDateTime();
        
        String todayString = today.toString();
        
        ArrayList<Scroll> filtered = DatabaseManager.getFilteredScrolls("S.upload_timestamp", ">=", todayString, "S.scroll_id", true);
        
        assertNotNull(filtered);
        assertTrue(filtered.size() > 0, "At least one scroll (test scroll) should have been uploaded today");
        
        boolean foundTestScroll = false;
        for (Scroll scroll : filtered) {
            if (scroll.getUploaderID() == testAccountID) {
                foundTestScroll = true;
                assertTrue(scroll.getUploadDate().toLocalDate().isEqual(today.toLocalDate()));
                break;
            }
        }
        assertTrue(foundTestScroll, "Test account's scroll should be in today's uploads");
    }

    @Test
    @Order(24)
    public void testGetFilteredScrollsByUploaderID() {
        ArrayList<Scroll> filtered = DatabaseManager.getFilteredScrolls("uploader_id", "=", String.valueOf(testAccountID), "S.scroll_id", true);
        assertNotNull(filtered);
        assertTrue(filtered.size() > 0);
    }

    @Test
    @Order(25)
    public void testGetFilteredScrollsByDownloads() {
        ArrayList<Scroll> filtered = DatabaseManager.getFilteredScrolls("downloads", "=", "0", "S.scroll_id", true);
        assertNotNull(filtered);
        assertTrue(filtered.size() > 0);
    }

    @Test
    @Order(26)
    public void testAddDownloadLog() {
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "S.scroll_id", true);
        if (scrolls.size() > 0) {
            Scroll scroll = scrolls.get(0);
            boolean result = DatabaseManager.addDownloadLog(scroll.getScrollID(),scroll.getScrollName(),testAccountID
            );
            assertTrue(result);
        }
    }

    @Test
    @Order(27)
    public void testUpdateScrollName() {
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "S.scroll_id", true);
        if (scrolls.size() > 0) {
            Scroll scroll = scrolls.get(0);
            String newName = "UpdatedName_" + String.valueOf(System.currentTimeMillis() % 1000000);
            DatabaseManager.updateScrollName(newName, testAccountID, scroll.getScrollID());
            
            String confirmName = DatabaseManager.getScrollDetails(scroll.getScrollID()).getScrollName();
            assertEquals(newName, confirmName);
        }
    }

    @Test
    @Order(28)
    public void testUpdateScrollContents() {
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "S.scroll_id", true);
        if (scrolls.size() > 0) {
            Scroll scroll = scrolls.get(0);
            byte[] newContents = "Updated contents".getBytes();
        
            DatabaseManager.updateScrollContents(newContents, testAccountID, scroll.getScrollID());
            byte[] confirmContents = DatabaseManager.getScrollDetails(scroll.getScrollID()).getContents();
            assertArrayEquals(newContents, confirmContents);
        }
    }

    @Test
    @Order(29)
    public void testGetScrollsAdmin() {
        ArrayList<Scroll> scrolls = DatabaseManager.getScrollsAdmin("latest.scroll_id", true);
        assertNotNull(scrolls);
    }

    @Test
    @Order(30)
    public void testDeleteScrolls() {
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "S.scroll_id", true);
        if (scrolls.size() > 0) {
            Scroll scroll = scrolls.get(0);
            
            assertDoesNotThrow(() -> {
                DatabaseManager.deleteScrolls(scroll.getScrollID(), testAccountID);
            });
            
            Scroll deletedScroll = DatabaseManager.getScrollDetails(scroll.getScrollID());
            assertNull(deletedScroll);
        }
    }

    @Test
    @Order(31)
    public void testRemoveAccount() {
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        String tempUsername = "temp_delete_" + uniqueID;
        
        DatabaseManager.createAccount(tempUsername, Account.hashPassword("password"), "Temp", "User", "9999999999", "temp_" + uniqueID + "@example.com"
        );
        
        int tempAccountID = Integer.parseInt(DatabaseManager.getAccountID(tempUsername));

        DatabaseManager.addScroll("TempScroll", tempAccountID, "temp contents".getBytes());
        
        boolean result = DatabaseManager.removeAccount(tempAccountID);
        assertTrue(result);
        
        String deletedAccountID = DatabaseManager.getAccountID(tempUsername);
        assertNull(deletedAccountID);
    }

    @Test
    @Order(32)
    public void testRemoveAccountNonExistent() {
        boolean result = DatabaseManager.removeAccount(999999);
        assertFalse(result);
    }

}