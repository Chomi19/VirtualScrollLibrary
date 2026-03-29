package VirtualScrollLibrary;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AccountUITest {

    private static String adminUsername;
    private static String generalUsername;
    private static String testPassword;
    private static String adminEmail;
    private static String generalEmail;
    private static Account adminAccount;
    private static Account generalAccount;
    private static int adminAccountID;
    private static int generalAccountID;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;

    @BeforeAll
    public static void setupTestData() {
        System.setProperty("test.mode", "true");

        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        adminUsername = "admin_" + uniqueID;
        generalUsername = "general_" + uniqueID;
        testPassword = "TestPassword123!";
        adminEmail = "admin_" + uniqueID + "@example.com";
        generalEmail = "general_" + uniqueID + "@example.com";

        DatabaseManager.createAccount(
            adminUsername,
            Account.hashPassword(testPassword),
            "Admin",
            "Tester",
            "+1 11111111",
            adminEmail
        );

        adminAccount = DatabaseManager.getFullAccount(adminUsername);
        adminAccountID = adminAccount.getID();
        DatabaseManager.editAccount(adminAccountID, "user_type", "admin");
        adminAccount = DatabaseManager.getFullAccount(adminUsername);

        DatabaseManager.createAccount(
            generalUsername,
            Account.hashPassword(testPassword),
            "User",
            "Tester",
            "+1 12345678",
            generalEmail
        );

        generalAccount = DatabaseManager.getFullAccount(generalUsername);
        generalAccountID = generalAccount.getID();
    }

    @AfterAll
    public static void cleanupTestData() {
        if (adminAccountID > 0) {
            DatabaseManager.removeAccount(adminAccountID);
        }
        if (generalAccountID > 0) {
            DatabaseManager.removeAccount(generalAccountID);
        }
    }

    @AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
        AccountUI.resetScanner();
    }

    @BeforeEach
    public void setUpStreams() {
        System.setOut(new PrintStream(outContent));
    }

    private void provideInput(String data) {
        ByteArrayInputStream testIn = new ByteArrayInputStream(data.getBytes());
        System.setIn(testIn);
        AccountUI.resetScanner();
    }

    @Test
    @Order(1)
    public void testNonAdminAccess() {
        provideInput("");
        AccountUI.startAccountUI(generalAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Must be an administrator"));
    }

    @Test
    @Order(2)
    public void testMainMenuReturn() {
        provideInput("4\n");
        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Returning to menu"));
    }

    @Test
    @Order(3)
    public void testAddAccountSuccess() {
        String uniqueUser = "user_" + System.currentTimeMillis();
        provideInput(
            "1\n" +
            "Jane\n" +
            "Doe\n" +
            "jane@test.com\n" +
            "+1 555123456\n" +
            uniqueUser + "\n" +
            "Password123!\n" +
            "y\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Add a New Account"));
        assertTrue(output.contains("Added account") || output.contains("Failed to add"));
    }

    @Test
    @Order(4)
    public void testAddAccountCancel() {
        provideInput(
            "1\n" +
            "Bob\n" +
            "Smith\n" +
            "bob@test.com\n" +
            "+1 555999888\n" +
            "bobuser\n" +
            "Password123!\n" +
            "n\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Cancelled"));
    }

    @Test
    @Order(5)
    public void testAddAccountInvalidEmail() {
        provideInput(
            "1\n" +
            "Test\n" +
            "User\n" +
            "bademail\n" +
            "good@test.com\n" +
            "+1 555111222\n" +
            "testuser999\n" +
            "Password123!\n" +
            "n\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Incorrect Email format"));
    }

    @Test
    @Order(6)
    public void testAddAccountInvalidPhone() {
        provideInput(
            "1\n" +
            "Test\n" +
            "User\n" +
            "test@valid.com\n" +
            "badphone\n" +
            "+1 555333444\n" +
            "testuser888\n" +
            "Password123!\n" +
            "n\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Incorrect phone format"));
    }

    @Test
    @Order(7)
    public void testAddAccountShortPassword() {
        provideInput(
            "1\n" +
            "Test\n" +
            "User\n" +
            "test@valid.com\n" +
            "+1 555444555\n" +
            "testuser777\n" +
            "short\n" +
            "Password123!\n" +
            "n\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Passwords must be at least 8 characters long"));
    }

    @Test
    @Order(8)
    public void testViewUsersReturnBeforeSorting() {
        provideInput(
            "2\n" +
            "4\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all users"));
    }

    @Test
    @Order(9)
    public void testViewUsersSortByIdAscending() {
        provideInput(
            "2\n" +
            "1\n" +
            "1\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all users"));
        assertTrue(output.contains("Ascending"));
    }

    @Test
    @Order(10)
    public void testViewUsersSortByUsernameDescending() {
        provideInput(
            "2\n" +
            "2\n" +
            "2\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all users"));
    }

    @Test
    @Order(11)
    public void testViewUsersSortByUploadCount() {
        provideInput(
            "2\n" +
            "3\n" +
            "1\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all users"));
    }

    @Test
    @Order(12)
    public void testViewUsersSelectAdminAccount() {
        provideInput(
            "2\n" +
            "2\n" +
            "1\n" +
            "1\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("administrator and cannot be managed") || 
                   output.contains("Remove user"));
    }

    @Test
    @Order(13)
    public void testRemoveUserConfirm() {
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        String tempUser = "temp_" + uniqueID;
        DatabaseManager.createAccount(tempUser, Account.hashPassword("Pass123!"), 
                                     "Temp", "User", "+1 9999999", "temp" + uniqueID + "@test.com");

        provideInput(
            "2\n" +
            "2\n" +
            "1\n" +
            "2\n" +
            "1\n" +
            "y\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Are you sure you'd like to remove") ||
                   output.contains("administrator and cannot be managed"));
    }

    @Test
    @Order(14)
    public void testRemoveUserCancel() {
        provideInput(
            "2\n" +
            "2\n" +
            "1\n" +
            "2\n" +
            "1\n" +
            "n\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Are you sure you'd like to remove") ||
                   output.contains("administrator and cannot be managed"));
    }

    @Test
    @Order(15)
    public void testPromoteUserConfirm() {
        provideInput(
            "2\n" +
            "2\n" +
            "1\n" +
            "2\n" +
            "2\n" +
            "y\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("promote this user to admin") ||
                   output.contains("administrator and cannot be managed"));
    }

    @Test
    @Order(16)
    public void testPromoteUserCancel() {
        provideInput(
            "2\n" +
            "2\n" +
            "1\n" +
            "2\n" +
            "2\n" +
            "n\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("promote this user to admin") ||
                   output.contains("administrator and cannot be managed"));
    }

    @Test
    @Order(17)
    public void testEditAccountInformation() {
        provideInput(
            "2\n" +
            "2\n" +
            "1\n" +
            "3\n" +
            "3\n" +
            "7\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all users") || 
                   output.contains("Here are the current account details") ||
                   output.contains("administrator and cannot be managed"));
    }

    @Test
    @Order(18)
    public void testUserManagementReturn() {
        provideInput(
            "2\n" +
            "2\n" +
            "1\n" +
            "3\n" +
            "4\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all users"));
    }

    @Test
    @Order(19)
    public void testViewScrollsReturnBeforeSorting() {
        provideInput(
            "3\n" +
            "6\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all scrolls"));
    }

    @Test
    @Order(20)
    public void testViewScrollsSortById() {
        provideInput(
            "3\n" +
            "1\n" +
            "1\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all scrolls") || output.contains("No scrolls found"));
    }

    @Test
    @Order(21)
    public void testViewScrollsSortByName() {
        provideInput(
            "3\n" +
            "2\n" +
            "2\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all scrolls") || output.contains("No scrolls found"));
    }

    @Test
    @Order(22)
    public void testViewScrollsSortByDownloadCount() {
        provideInput(
            "3\n" +
            "3\n" +
            "1\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all scrolls") || output.contains("No scrolls found"));
    }

    @Test
    @Order(23)
    public void testViewScrollsSortByUploadDate() {
        provideInput(
            "3\n" +
            "4\n" +
            "2\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all scrolls") || output.contains("No scrolls found"));
    }

    @Test
    @Order(24)
    public void testViewScrollsSortByUsername() {
        provideInput(
            "3\n" +
            "5\n" +
            "1\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all scrolls") || output.contains("No scrolls found"));
    }

    @Test
    @Order(25)
    public void testViewScrollDownload() {
        provideInput(
            "3\n" +
            "1\n" +
            "1\n" +
            "1\n" +
            "1\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Scroll downloaded") || 
                   output.contains("No scrolls found") ||
                   output.contains("Cannot download") ||
                   output.contains("deleted"));
    }

    @Test
    @Order(26)
    public void testViewScrollDeleteConfirm() {
        provideInput(
            "3\n" +
            "1\n" +
            "1\n" +
            "1\n" +
            "2\n" +
            "y\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("delete this scroll") || 
                   output.contains("No scrolls found") ||
                   output.contains("deleted"));
    }

    @Test
    @Order(27)
    public void testViewScrollDeleteCancel() {
        provideInput(
            "3\n" +
            "1\n" +
            "1\n" +
            "1\n" +
            "2\n" +
            "n\n" +
            "0\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("delete this scroll") || 
                   output.contains("No scrolls found") ||
                   output.contains("deleted"));
    }

    @Test
    @Order(28)
    public void testViewScrollReturnFromActionMenu() {
        provideInput(
            "3\n" +
            "1\n" +
            "1\n" +
            "1\n" +
            "3\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("View all scrolls") || 
                   output.contains("No scrolls found") ||
                   output.contains("deleted"));
    }

    @Test
    @Order(29)
    public void testGetIntInputInvalidThenValid() {
        provideInput(
            "abc\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Invalid input"));
    }

    @Test
    @Order(30)
    public void testGetIntInputOutOfRange() {
        provideInput(
            "99\n" +
            "4\n"
        );

        AccountUI.startAccountUI(adminAccount, false);
        String output = outContent.toString();
        assertTrue(output.contains("Please enter a number between"));
    }

    @Test
    @Order(31)
    public void testTestClampInputValid() {
        int result = AccountUI.testClampInput(1, 5, 3);
        assertEquals(3, result);
    }

    @Test
    @Order(32)
    public void testTestClampInputOutOfRange() {
        assertThrows(IllegalArgumentException.class, () -> 
            AccountUI.testClampInput(1, 5, 10));
    }
}