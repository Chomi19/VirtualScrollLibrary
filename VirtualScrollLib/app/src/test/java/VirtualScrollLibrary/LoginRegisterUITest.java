package VirtualScrollLibrary;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LoginRegisterUITest {

    private static String testUsername;
    private static String testPassword;
    private static int testAccountID;
    private static String testFirstName = "TestFirst";
    private static String testLastName = "TestLast";
    private static String testEmail;
    private static String testPhone = "1234567890";
    private static Account testAccount;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;

    @BeforeAll
    public static void setupTestData() {
        System.setProperty("test.mode", "true");

        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        testUsername = "testuser_" + uniqueID;
        testPassword = "TestPassword123!";
        testEmail = "test_" + uniqueID + "@example.com";

        boolean created = DatabaseManager.createAccount(testUsername, Account.hashPassword(testPassword),testFirstName, testLastName, testPhone, testEmail
        );
        
        if (!created) {
            throw new RuntimeException("Failed to create test account");
        }         
            
        testAccount = DatabaseManager.getFullAccount(testUsername);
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

    private void provideInput(String data) {
        ByteArrayInputStream testIn = new ByteArrayInputStream(data.getBytes());
        System.setIn(testIn);
        LoginRegisterUI.resetScanner();
    }

    @Test
    @Order(1)
    public void testWelcomeMenuInvalidInputThenExit() {
        provideInput("invalid\n99\n4\n");
        
        LoginRegisterUI.showWelcomeMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("Welcome to the Virtual Scroll Access Library"));
        assertTrue(output.contains("Invalid input. Please enter 1, 2, or 3"));
        assertTrue(output.contains("Shutting down Virtual Scroll Access Library"));
    }

    @Test
    @Order(2)
    public void testWelcomeMenuGuestAccessFlow() {
        provideInput("3\nn\n3\ny\n2\n4\n");
        
        LoginRegisterUI.showWelcomeMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("Guests are unable to download or upload scrolls"));
        assertTrue(output.contains("Are you sure you would like to continue as a guest"));
        assertTrue(output.contains("Welcome guest"));
        assertTrue(output.contains("Browse Virtual Scroll Access Library"));
        assertFalse(output.contains("View and manage account details"));
        assertTrue(output.contains("Logging out"));
    }

    @Test
    @Order(3)
    public void testWelcomeMenuLoginSuccessAndFailure() {
        provideInput("1\nwronguser\nwrongpass\n1\n" + testUsername + "\n" + testPassword + "\n2\n4\n");
        
        LoginRegisterUI.showWelcomeMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("Please enter your login credentials"));
        assertTrue(output.contains("Incorrect Credentials"));
        assertTrue(output.contains("Either your username or password were incorrect"));
        assertTrue(output.contains("Welcome " + testUsername));
        assertTrue(output.contains("Logging out"));
    }

    @Test
    @Order(4)
    public void testWelcomeMenuRegisterWithEmailValidation() {
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        String newUsername = "newuser_" + uniqueID;
        String newEmail = "new_" + uniqueID + "@test.com";
        
        provideInput("2\nNewFirst\nNewLast\ninvalidemail\n" + newEmail + "\n+1 9876543210\n" + newUsername + "\nPassword123!\ny\n2\n4\n");
        
        LoginRegisterUI.showWelcomeMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("To create a new account"));
        assertTrue(output.contains("Incorrect Email Format"));
        assertTrue(output.contains("placeholder@placeholder.extension"));
        assertTrue(output.contains("Welcome " + newUsername));
        
        String accountIDStr = DatabaseManager.getAccountID(newUsername);
        if (accountIDStr != null) {
            DatabaseManager.removeAccount(Integer.parseInt(accountIDStr));
        }
    }

    @Test
    @Order(5)
    public void testWelcomeMenuRegisterWithPhoneValidation() {
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        String newUsername = "newuser2_" + uniqueID;
        String newEmail = "test2_" + uniqueID + "@test.com";
        
        provideInput("2\nFirst\nLast\n" + newEmail + "\ninvalidphone\n+1 1234567890\n" + newUsername + "\nPassword123!\ny\n2\n4\n");
        
        LoginRegisterUI.showWelcomeMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("Incorrect Phone Number Format"));
        assertTrue(output.contains("+x xxx..."));
        assertTrue(output.contains("Welcome " + newUsername));
        
        String accountIDStr = DatabaseManager.getAccountID(newUsername);
        if (accountIDStr != null) {
            DatabaseManager.removeAccount(Integer.parseInt(accountIDStr));
        }
    }

    @Test
    @Order(6)
    public void testWelcomeMenuRegisterWithPasswordAndUsernameValidation() {
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        String newUsername = "newuser3_" + uniqueID;
        String newEmail = "test3_" + uniqueID + "@test.com";
        
        provideInput("2\nFirst\nLast\n" + newEmail + "\n+1 1234567890\n" + newUsername + "\nshort\n" + testUsername + "\nPassword123!\n" + newUsername + "\nPassword123!\ny\n2\n4\n");
        
        LoginRegisterUI.showWelcomeMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("Short Password"));
        assertTrue(output.contains("Passwords must be at least 8 characters long"));
        assertTrue(output.contains("Taken Username"));
        assertTrue(output.contains("is taken, please try another"));
        assertTrue(output.contains("Welcome " + newUsername));
        
        String accountIDStr = DatabaseManager.getAccountID(newUsername);
        if (accountIDStr != null) {
            DatabaseManager.removeAccount(Integer.parseInt(accountIDStr));
        }
    }

    @Test
    @Order(7)
    public void testWelcomeMenuRegisterDecline() {
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        String newUsername = "newuser4_" + uniqueID;
        String newEmail = "test4_" + uniqueID + "@test.com";
        
        provideInput("2\nFirst\nLast\n" + newEmail + "\n+1 1234567890\n" + newUsername + "\nPassword123!\nn\n4\n");
        
        LoginRegisterUI.showWelcomeMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("Please confirm that you would like to create a new account"));
        assertTrue(output.contains("Returning to main options"));
    }

    @Test
    @Order(8)
    public void testMainMenuInvalidOptionThenLogout() {
        provideInput("1\n" + testUsername + "\n" + testPassword + "\n99\ninvalid\n2\n4\n");
        
        LoginRegisterUI.showWelcomeMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("Welcome " + testUsername));
        assertTrue(output.contains("Invalid input. Please enter a number between"));
        assertTrue(output.contains("Logging out"));
    }

    @Test
    @Order(9)
    public void testMainMenuManageAccount() {
        provideInput("1\n" + testUsername + "\n" + testPassword + "\n3\n7\n2\n4\n");
        
        LoginRegisterUI.showWelcomeMenu();
        
        String output = outContent.toString();
        assertTrue(output.contains("Here are the current account details"));
        assertTrue(output.contains("Username - " + testUsername));
    }

    @Test
    @Order(10)
    public void testManageAccountDetailsInvalidChoiceThenReturn() {
        provideInput("99\ninvalid\n7\n");
        
        LoginRegisterUI.manageAccountDetailsFlow(new java.util.Scanner(System.in), testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Here are the current account details"));
        assertTrue(output.contains("Invalid choice, try again"));
        assertTrue(output.contains("Return to menu"));
    }

    @Test
    @Order(11)
    public void testManageAccountDetailsUpdateFirstNameAndLastName() {
        provideInput("2\nNewFirstName\n3\nNewLastName\n7\n");
        
        LoginRegisterUI.manageAccountDetailsFlow(new java.util.Scanner(System.in), testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Please enter a new first name"));
        assertTrue(output.contains("first name has been updated successfully"));
        assertTrue(output.contains("Please enter a new last name"));
        assertTrue(output.contains("last name has been updated successfully"));
        assertEquals("NewFirstName", testAccount.getFirstName());
        assertEquals("NewLastName", testAccount.getLastName());
        
        DatabaseManager.editAccount(testAccountID, "first_name", testFirstName);
        DatabaseManager.editAccount(testAccountID, "last_name", testLastName);
        testAccount.setFirstName(testFirstName);
        testAccount.setLastName(testLastName);
    }

    @Test
    @Order(12)
    public void testManageAccountDetailsUpdatePhoneWithValidation() {
        String newPhone = "+1 9998887777";
        provideInput("4\ninvalidphone\n4\n" + newPhone + "\n7\n");
        
        LoginRegisterUI.manageAccountDetailsFlow(new java.util.Scanner(System.in), testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Please enter a new phone"));
        assertTrue(output.contains("That is not a valid phone number"));
        assertTrue(output.contains("+x xxx..."));
        assertTrue(output.contains("Update failed"));
        assertTrue(output.contains("phone has been updated successfully"));
        assertEquals(newPhone, testAccount.getPhone());
        
        DatabaseManager.editAccount(testAccountID, "phone", testPhone);
        testAccount.setPhone(testPhone);
    }

    @Test
    @Order(13)
    public void testManageAccountDetailsUpdateEmailWithValidation() {
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        String newEmail = "newemail_" + uniqueID + "@test.com";
        provideInput("5\ninvalidemail\n5\n" + newEmail + "\n7\n");
        
        LoginRegisterUI.manageAccountDetailsFlow(new java.util.Scanner(System.in), testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Please enter a new email"));
        assertTrue(output.contains("That is not a valid email"));
        assertTrue(output.contains("placeholder@domain.extension"));
        assertTrue(output.contains("Update failed"));
        assertTrue(output.contains("email has been updated successfully"));
        assertEquals(newEmail, testAccount.getEmail());
        
        DatabaseManager.editAccount(testAccountID, "email", testEmail);
        testAccount.setEmail(testEmail);
    }

    @Test
    @Order(14)
    public void testManageAccountDetailsUpdatePasswordWithValidation() {
        String newPassword = "NewPassword123!";
        provideInput("6\nshort\n6\n" + newPassword + "\n7\n");
        
        LoginRegisterUI.manageAccountDetailsFlow(new java.util.Scanner(System.in), testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Please enter a new password"));
        assertTrue(output.contains("Password must be at least 8 characters long"));
        assertTrue(output.contains("Update failed"));
        assertTrue(output.contains("password has been updated successfully"));
        
        DatabaseManager.editAccount(testAccountID, "password", Account.hashPassword(testPassword));
    }

    @Test
    @Order(15)
    public void testManageAccountDetailsUpdateUsernameWithValidation() {
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        String otherUsername = "other_" + uniqueID;
        String newUsername = "newusername_" + uniqueID;
        
        DatabaseManager.createAccount(otherUsername,Account.hashPassword("pass"),"Other","User","+1 9999999999","other_" + uniqueID + "@test.com");
        
        provideInput("1\n" + otherUsername + "\n1\n" + newUsername + "\n7\n");
        
        LoginRegisterUI.manageAccountDetailsFlow(new java.util.Scanner(System.in), testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Please enter a new username"));
        assertTrue(output.contains("is already taken"));
        assertTrue(output.contains("Update failed"));
        assertTrue(output.contains("username has been updated successfully"));
        assertEquals(newUsername, testAccount.getUsername());
        
        DatabaseManager.editAccount(testAccountID, "username", testUsername);
        testAccount.setUsername(testUsername);
        
        String accountIDStr = DatabaseManager.getAccountID(otherUsername);
        if (accountIDStr != null) {
            DatabaseManager.removeAccount(Integer.parseInt(accountIDStr));
        }
    }
}