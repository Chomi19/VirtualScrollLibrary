package VirtualScrollLibrary;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LoginRegisterManagerTest {

    private static String testUsername;
    private static String testPassword;
    private static int testAccountID;
    private static String testEmail;
    private static String testPhone = "+1 1234567890";

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeAll
    public static void setupTestData() {
        System.setProperty("test.mode", "true");
        
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        testUsername = "testuser_" + uniqueID;
        testPassword = "TestPassword123!";
        testEmail = "test_" + uniqueID + "@example.com";

        boolean created = DatabaseManager.createAccount(testUsername,Account.hashPassword(testPassword),"TestFirst","TestLast",testPhone,testEmail
        );
        
        if (!created) {
            throw new RuntimeException("Failed to create test account");
        }
        
        Account testAccount = DatabaseManager.getFullAccount(testUsername);
        testAccountID = testAccount.getID();
    }

    @AfterAll
    public static void cleanupTestData() {
        if (testAccountID > 0) {
            DatabaseManager.removeAccount(testAccountID);
        }
    }

    @BeforeEach
    public void setUpStreams() {
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
    }

    @Test
    @Order(1)
    public void testLoginNullUsername() {
        Account result = LoginRegisterManager.login(null, testPassword);
        
        assertNull(result);
        assertTrue(outContent.toString().contains("Username or password cannot be empty"));
    }


    @Test
    @Order(2)
    public void testLoginNullPassword() {
        Account result = LoginRegisterManager.login(testUsername, null);
        
        assertNull(result);
        assertTrue(outContent.toString().contains("Username or password cannot be empty"));
    }


    @Test
    @Order(3)
    public void testLoginIncorrectPassword() {
        Account result = LoginRegisterManager.login(testUsername, "WrongPassword123!");
        
        assertNull(result);
        assertTrue(outContent.toString().contains("Incorrect username or password"));
    }

    @Test
    @Order(4)
    public void testLoginNonExistentUser() {
        Account result = LoginRegisterManager.login("nonexistentuser", testPassword);
        
        assertNull(result);
        assertTrue(outContent.toString().contains("Incorrect username or password"));
    }

    @Test
    @Order(5)
    public void testRegisterInvalidEmail() {
        Account newAccount = new Account(0, "testuser", "First", "Last", testPhone, "invalidemail", "member", 0);
        boolean result = LoginRegisterManager.register(newAccount, "Password123!");
        
        assertFalse(result);
        assertTrue(outContent.toString().contains("Invalid email format"));
    }

    @Test
    @Order(6)
    public void testRegisterInvalidPhone() {
        Account newAccount = new Account(0, "testuser", "First", "Last", "badphone", "test@test.com", "member", 0);
        boolean result = LoginRegisterManager.register(newAccount, "Password123!");
        
        assertFalse(result);
        assertTrue(outContent.toString().contains("Invalid phone number format"));
    }

    @Test
    @Order(7)
    public void testRegisterShortPassword() {
        Account newAccount = new Account(0, "testuser", "First", "Last", testPhone, "test@test.com", "member", 0);
        boolean result = LoginRegisterManager.register(newAccount, "short");
        
        assertFalse(result);
        assertTrue(outContent.toString().contains("Password must be at least 8 characters long"));
    }

    @Test
    @Order(8)
    public void testRegisterBlankFirstName() {
        Account newAccount = new Account(0, "testuser", "", "Last", testPhone, "test@test.com", "member", 0);
        boolean result = LoginRegisterManager.register(newAccount, "Password123!");
        
        assertFalse(result);
        assertTrue(outContent.toString().contains("First and last name cannot be empty"));
    }

    @Test
    @Order(9)
    public void testRegisterBlankLastName() {
        Account newAccount = new Account(0, "testuser", "First", "", testPhone, "test@test.com", "member", 0);
        boolean result = LoginRegisterManager.register(newAccount, "Password123!");
        
        assertFalse(result);
        assertTrue(outContent.toString().contains("First and last name cannot be empty"));
    }

    @Test
    @Order(10)
    public void testRegisterDuplicateUsername() {
        Account newAccount = new Account(0, testUsername, "First", "Last", testPhone, "new@test.com", "member", 0);
        boolean result = LoginRegisterManager.register(newAccount, "Password123!");
        
        assertFalse(result);
        assertTrue(outContent.toString().contains("Username already taken"));
    }
}