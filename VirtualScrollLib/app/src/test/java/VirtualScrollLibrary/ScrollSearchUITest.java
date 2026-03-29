package VirtualScrollLibrary;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.NoSuchElementException;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ScrollSearchUITest {

    private static String testUsername;
    private static String testPassword;
    private static int testAccountID;
    private static String testFirstName = "TestFirst";
    private static String testLastName = "TestLast";
    private static String testEmail;
    private static String testPhone = "1234567890";
    private static Account testAccount;

    private static int testScrollID;
    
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

        DatabaseManager.createAccount(testUsername, Account.hashPassword(testPassword),testFirstName, testLastName, testPhone, testEmail);      
            
        testAccount = DatabaseManager.getFullAccount(testUsername);
        testAccountID = testAccount.getID();
        
        DatabaseManager.addScroll("TestScroll_UI", testAccountID, "Test scroll content".getBytes());
        
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "S.scroll_id", true);
        if (scrolls.size() > 0) {
            testScrollID = scrolls.get(0).getScrollID();
        }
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
        ScrollSearchUI.resetScanner();
    }

    @Test
    @Order(1)
    public void testGetValidatedInputValid() {
        provideInput("2\n");
        int result = ScrollSearchUI.getValidatedInput("Enter number: ", 1, 5);
        assertEquals(2, result);
    }

    @Test
    @Order(2)
    public void testGetValidatedInputOutOfRangeThenValid() {
        provideInput("10\n3\n");
        int result = ScrollSearchUI.getValidatedInput("Enter number: ", 1, 5);
        assertEquals(3, result);
        assertTrue(outContent.toString().contains("Invalid option"));
    }

    @Test
    @Order(3)
    public void testGetValidatedInputNonNumericThenValid() {
        provideInput("abc\n3\n");
        int result = ScrollSearchUI.getValidatedInput("Enter number: ", 1, 5);
        assertEquals(3, result);
        assertTrue(outContent.toString().contains("Invalid input"));
    }

    @Test
    @Order(4)
    public void testFormatDateTime() {
        OffsetDateTime testTime = OffsetDateTime.of(2024, 3, 15, 14, 30, 0, 0, ZoneId.systemDefault().getRules().getOffset(OffsetDateTime.now().toInstant()));
        
        String formatted = ScrollSearchUI.formatDateTime(testTime);
        
        assertNotNull(formatted);
        assertTrue(formatted.contains("2024-03-15"));
        assertTrue(formatted.contains("14:30"));
        assertTrue(formatted.contains("UTC"));
    }

    @Test
    @Order(5)
    public void testViewAllScrollsSortByUsername() {
        provideInput("5\n2\n0\n");
        
        ScrollSearchUI.viewAllScrolls();
        
        String output = outContent.toString();
        assertTrue(output.contains("How would you like to sort scrolls"));
    }

    @Test
    @Order(6)
    public void testListScrollsEmpty() {
        ArrayList<Scroll> emptyList = new ArrayList<>();
        provideInput("0\n");
        
        ScrollSearchUI.listScrolls(emptyList, testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("no scrolls in the library"));
    }

    @Test
    @Order(7)
    public void testListScrollsWithReturn() {
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "S.scroll_id", true);
        provideInput("0\n");
        
        ScrollSearchUI.listScrolls(scrolls, testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Here are all of the scrolls"));
        assertTrue(output.contains("Returning to menu"));
    }

    @Test
    @Order(8)
    public void testViewAllScrollsSortByID() {
        provideInput("1\n1\n0\n");
        
        ScrollSearchUI.viewAllScrolls();
        
        String output = outContent.toString();
        assertTrue(output.contains("How would you like to sort scrolls"));
        assertTrue(output.contains("Ascending or descending"));
    }

    @Test
    @Order(9)
    public void testViewAllScrollsSortByName() {
        provideInput("2\n2\n0\n");
        
        ScrollSearchUI.viewAllScrolls();
        
        String output = outContent.toString();
        assertTrue(output.contains("How would you like to sort scrolls"));
    }

    @Test
    @Order(10)
    public void testViewAllScrollsSortByDownloads() {
        provideInput("3\n1\n0\n");
        
        ScrollSearchUI.viewAllScrolls();
        
        String output = outContent.toString();
        assertTrue(output.contains("How would you like to sort scrolls"));
    }

    @Test
    @Order(11)
    public void testViewAllScrollsSortByDate() {
        provideInput("4\n1\n0\n");
        
        ScrollSearchUI.viewAllScrolls();
        
        String output = outContent.toString();
        assertTrue(output.contains("How would you like to sort scrolls"));
    }

    @Test
    @Order(12)
    public void testSearchLibraryByScrollID() {
        provideInput("1\n1\n" + testScrollID + "\n1\n1\n0\n"); 
        
        ScrollSearchUI.searchLibrary();
        
        String output = outContent.toString();
        assertTrue(output.contains("What parameter would you like to filter by"));
        assertTrue(output.contains("How would you like to compare"));
    }

    @Test
    @Order(13)
    public void testSearchLibraryByUploaderID() {
        provideInput("2\n2\n" + testAccountID + "\n2\n1\n0\n"); 
        
        ScrollSearchUI.searchLibrary();
        
        String output = outContent.toString();
        assertTrue(output.contains("What parameter would you like to filter by"));
        assertTrue(output.contains("How would you like to compare"));
    }

    @Test
    @Order(14)
    public void testSearchLibraryByUsername() {
        provideInput("3\n3\n" + testUsername + "\n3\n1\n0\n"); 
        
        ScrollSearchUI.searchLibrary();
        
        String output = outContent.toString();
        assertTrue(output.contains("What parameter would you like to filter by"));
    }

    @Test
    @Order(15)
    public void testSearchLibraryByScrollName() {
        provideInput("4\n4\na\n4\n1\n0\n"); 
        
        ScrollSearchUI.searchLibrary();
        
        String output = outContent.toString();
        assertTrue(output.contains("What parameter would you like to filter by"));
    }

    @Test
    @Order(16)
    public void testSearchLibraryByUploadDate() {
        String today = java.time.LocalDate.now().toString();
        provideInput("5\n5\n" + today + "\n5\n2\n0\n"); 
        
        ScrollSearchUI.searchLibrary();
        
        String output = outContent.toString();
        assertTrue(output.contains("What parameter would you like to filter by"));
        assertTrue(output.contains("Please enter a date to compare to"));
    }

    @Test
    @Order(17)
    public void testSearchLibraryByDownloads() {
        provideInput("6\n5\n0\n6\n"); 
        
        ScrollSearchUI.searchLibrary();
        
        String output = outContent.toString();
        assertTrue(output.contains("What parameter would you like to filter by"));
        assertTrue(output.contains("Please enter a positive integer to compare to"));
    }

    @Test
    @Order(18)
    public void testSearchLibraryReturn() {
        provideInput("7\n");
        
        ScrollSearchUI.searchLibrary();
        
        String output = outContent.toString();
        assertTrue(output.contains("What parameter would you like to filter by"));
    }

    @Test
    @Order(19)
    public void testSearchLibraryInvalidDateThenValid() {
        String today = java.time.LocalDate.now().toString();
        provideInput("5\n3\ninvalid-date\n" + today + "\n1\n1\n0\n"); 
        
        ScrollSearchUI.searchLibrary();
        
        String output = outContent.toString();
        assertTrue(output.contains("Invalid date format"));
    }

    @Test
    @Order(20)
    public void testSearchLibraryReturnFromOperator() {
        provideInput("1\n6\n"); 
        
        ScrollSearchUI.searchLibrary();
        
        String output = outContent.toString();
        assertTrue(output.contains("How would you like to compare"));
    }

    @Test
    @Order(21)
    public void testMainMenuViewAllScrolls() {
        provideInput("1\n6\n3\n");
        
        ScrollSearchUI.mainMenu(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("What would you like to do"));
        assertTrue(output.contains("View all scrolls"));
    }

    @Test
    @Order(22)
    public void testMainMenuSearchLibrary() {
        provideInput("2\n7\n3\n");
        
        ScrollSearchUI.mainMenu(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("What would you like to do"));
        assertTrue(output.contains("Search the library"));
    }

    @Test
    @Order(23)
    public void testMainMenuReturn() {
        provideInput("3\n"); 
        
        ScrollSearchUI.mainMenu(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("What would you like to do"));
        assertTrue(output.contains("Returning to menu"));
    }

    @Test
    @Order(24)
    public void testViewScrollAsGuest() {
        Account guestAccount = new Account(0, "guest", "", "", "", "", "guest", 0);
        Scroll scroll = DatabaseManager.getScrollDetails(testScrollID);
        
        provideInput("1\n");
        
        ScrollSearchUI.viewScroll(scroll, guestAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Scroll ID"));
        assertTrue(output.contains("Scroll Name"));
        assertTrue(output.contains("TO DOWNLOAD THIS SCROLL PLEASE CREATE AN ACCOUNT"));
    }

    @Test
    @Order(25)
    public void testViewScrollAsNonOwnerDownload() {
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        String otherUsername = "other_user_" + uniqueID;
        DatabaseManager.createAccount(otherUsername,Account.hashPassword("pass"),"Other","User","9999999999","other_" + uniqueID + "@test.com"
        );
        int otherAccountID = Integer.parseInt(DatabaseManager.getAccountID(otherUsername));
        Account otherAccount = DatabaseManager.getFullAccount(otherUsername);
        
        Scroll scroll = DatabaseManager.getScrollDetails(testScrollID);
        
        provideInput("2\n"); 
        
        ScrollSearchUI.viewScroll(scroll, otherAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Would you like to download this scroll"));
        assertTrue(output.contains("Download scroll"));
        
        DatabaseManager.removeAccount(otherAccountID);
    }

    @Test
    @Order(26)
    public void testViewScrollAsOwnerDeleteAbort() {
        Scroll scroll = DatabaseManager.getScrollDetails(testScrollID);
        
        provideInput("3\n2\n");
        
        ScrollSearchUI.viewScroll(scroll, testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Are you sure you want to delete"));
        assertTrue(output.contains("Aborting scroll deletion"));
    }

    @Test
    @Order(27)
    public void testViewScrollAsOwnerDownload() {
        Scroll scroll = DatabaseManager.getScrollDetails(testScrollID);
        
        provideInput("1\n"); 
        
        ScrollSearchUI.viewScroll(scroll, testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Would you like to download this scroll"));
        assertTrue(output.contains("Download scroll"));
        assertTrue(output.contains("Edit scroll"));
        assertTrue(output.contains("Delete scroll"));
    }

    @Test
    @Order(28)
    public void testViewScrollAsOwnerEditName() {
        Scroll scroll = DatabaseManager.getScrollDetails(testScrollID);
        
        provideInput("2\n1\nNewScrollName\n"); 
        
        ScrollSearchUI.viewScroll(scroll, testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("What would you like to edit"));
        assertTrue(output.contains("Edit Scroll's Name"));
        assertTrue(output.contains("Enter the new name for your scroll"));
    }

    @Test
    @Order(29)
    public void testViewScrollAsOwnerEditContents() {
        Scroll scroll = DatabaseManager.getScrollDetails(testScrollID);
        
        provideInput("2\n2\nNew scroll contents here\n"); 
        
        ScrollSearchUI.viewScroll(scroll, testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("What would you like to edit"));
        assertTrue(output.contains("Edit Scroll's contents"));
        assertTrue(output.contains("Enter the new contents for your scroll"));
    }

    @Test
    @Order(30)
    public void testViewScrollAsOwnerEditReturn() {
        Scroll scroll = DatabaseManager.getScrollDetails(testScrollID);
        
        provideInput("2\n3\n"); 
        
        ScrollSearchUI.viewScroll(scroll, testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("What would you like to edit"));
        assertTrue(output.contains("Back to Scroll Manager"));
    }

    @Test
    @Order(31)
    public void testViewScrollAsOwnerReturn() {
        Scroll scroll = DatabaseManager.getScrollDetails(testScrollID);
        
        provideInput("4\n"); 

        ScrollSearchUI.viewScroll(scroll, testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Would you like to download this scroll"));
        assertTrue(output.contains("Return to options"));
    }
}
