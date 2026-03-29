package VirtualScrollLibrary;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ScrollManagerTestExtended {

    private static String testUsername;
    private static String testPassword;
    private static int testAccountID;
    private static String testFirstName = "TestFirst";
    private static String testLastName = "TestLast";
    private static String testEmail;
    private static String testPhone = "1234567890";
    private static Account testAccount;

    private static String uploadsPath;
    private static String downloadsPath;
    private static File uploadsDir;
    private static File downloadsDir;
    private static ArrayList<String> testFilesCreated = new ArrayList<>();
    
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;

    @BeforeAll
    public static void setupTestData() throws IOException {
        System.setProperty("test.mode", "true");

        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        testUsername = "testuser_" + uniqueID;
        testPassword = "TestPassword123!";
        testEmail = "test_" + uniqueID + "@example.com";

        DatabaseManager.createAccount(testUsername, Account.hashPassword(testPassword),testFirstName, testLastName, testPhone, testEmail);
            
        testAccount = DatabaseManager.getFullAccount(testUsername);
        testAccountID = testAccount.getID();
        
        String basePath = System.getProperty("user.dir");
        String uploadsRelPath = FileProcessor.determineDir("uploads");
        String downloadsRelPath = FileProcessor.determineDir("downloads");
        
        uploadsPath = basePath + File.separator + uploadsRelPath + File.separator;
        downloadsPath = basePath + File.separator + downloadsRelPath + File.separator;
        
        uploadsDir = new File(uploadsPath);
        downloadsDir = new File(downloadsPath);
        
        if (!uploadsDir.exists()) {
            uploadsDir.mkdirs();
        }
        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs();
        }
        
        File testFile = new File(uploadsPath + "test_upload.txt");
        Files.write(testFile.toPath(), "Test file content for upload".getBytes());
        testFilesCreated.add(uploadsPath + "test_upload.txt");
    }

    @AfterAll
    public static void cleanupTestData() {
        if (testAccountID > 0) {
            DatabaseManager.removeAccount(testAccountID);
        }
        
        for (String filePath : testFilesCreated) {
            File file = new File(filePath);
            if (file.exists()) {
                file.delete();
            }
        }
    }

    @BeforeEach
    public void setUpStreams() {
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
        System.setIn(originalIn);
        ScrollManager.resetScanner();
    }

    private void provideInput(String data) {
        ByteArrayInputStream testIn = new ByteArrayInputStream(data.getBytes());
        System.setIn(testIn);
        ScrollManager.resetScanner();
    }

    private static void createTestFile(String filename, byte[] content) throws IOException {
        File testFile = new File(uploadsPath + filename);
        Files.write(testFile.toPath(), content);
        testFilesCreated.add(uploadsPath + filename);
    }

    @Test
    @Order(1)
    public void testScrollManagerUIQuit() {
        provideInput("5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("SCROLL MANAGER"));
        assertTrue(output.contains("Exiting the Library"));
    }

    @Test
    @Order(2)
    public void testScrollManagerUIInvalidInputThenQuit() {
        provideInput("abc\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Invalid input. Please enter a number."));
        assertTrue(output.contains("Exiting the Library"));
    }

    @Test
    @Order(3)
    public void testAddNewScrollSuccess() {
        provideInput("1\ntest_upload.txt\nTestScroll_Added\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Please enter your file name with extensions"));
        assertTrue(output.contains("Please enter the name of your scroll"));
    }

    @Test
    @Order(4)
    public void testAddNewScrollFileNotFound() {
        provideInput("1\nnonexistent_file.txt\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("File not found try again :("));
    }

    @Test
    @Order(5)
    public void testViewMyScrolls() {
        DatabaseManager.addScroll("ViewTestScroll", testAccountID, "Test content".getBytes());
        
        provideInput("4\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Your Scrolls"));
        assertTrue(output.contains("The End"));
    }

    @Test
    @Order(6)
    public void testEditScrollNameSuccess() {
        DatabaseManager.addScroll("ScrollToRename", testAccountID, "Content".getBytes());
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "scroll_id", true);
        int scrollId = scrolls.get(scrolls.size() - 1).getScrollID();
        
        provideInput("2\n1\n" + scrollId + "\nRenamedScroll\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("EDIT SCROLL"));
        assertTrue(output.contains("Edit Scroll's Name"));
        assertTrue(output.contains("Your Scrolls"));
        assertTrue(output.contains("Please choose the scroll id of the scroll whose name you want to change"));
        assertTrue(output.contains("Please enter the new scroll name"));
    }

    @Test
    @Order(7)
    public void testEditScrollNameInvalidScrollID() {
        provideInput("2\n1\n999999\nNewName\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Invalid scroll id try again"));
    }

    @Test
    @Order(8)
    public void testEditScrollNameInvalidInput() {
        DatabaseManager.addScroll("ScrollForEdit", testAccountID, "Content".getBytes());
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "scroll_id", true);
        int scrollId = scrolls.get(scrolls.size() - 1).getScrollID();
        
        provideInput("2\n1\nabc\n" + scrollId + "\nValidName\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Invalid input. Please enter a number."));
    }

    @Test
    @Order(9)
    public void testEditScrollContentsSuccess() {
        DatabaseManager.addScroll("ScrollToEditContents", testAccountID, "Old content".getBytes());
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "scroll_id", true);
        int scrollId = scrolls.get(scrolls.size() - 1).getScrollID();
        
        provideInput("2\n2\n" + scrollId + "\nNew content here\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Edit Scroll's contents"));
        assertTrue(output.contains("Your Scrolls"));
        assertTrue(output.contains("Please choose the scroll id of the scroll whose contents you want to change"));
        assertTrue(output.contains("Please enter the new scroll contents"));
    }

    @Test
    @Order(10)
    public void testEditScrollContentsInvalidScrollID() {
        provideInput("2\n2\n999999\nNew content\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Invalid scroll id try again"));
    }

    @Test
    @Order(11)
    public void testEditScrollContentsInvalidInput() {
        DatabaseManager.addScroll("ScrollForContentEdit", testAccountID, "Content".getBytes());
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "scroll_id", true);
        int scrollId = scrolls.get(scrolls.size() - 1).getScrollID();
        
        provideInput("2\n2\nxyz\n" + scrollId + "\nNew content\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Invalid input. Please enter a number."));
    }

    @Test
    @Order(12)
    public void testEditScrollBackToMenu() {
        provideInput("2\n3\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("EDIT SCROLL"));
        assertTrue(output.contains("Back to Scroll Manager"));
    }

    @Test
    @Order(13)
    public void testRemoveScrollSuccess() {
        DatabaseManager.addScroll("ScrollToDelete", testAccountID, "Delete me".getBytes());
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "scroll_id", true);
        int scrollId = scrolls.get(scrolls.size() - 1).getScrollID();
        
        provideInput("3\n" + scrollId + "\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Your Scrolls"));
        assertTrue(output.contains("Please choose the scroll id of the scroll you want to delete"));
    }

    @Test
    @Order(14)
    public void testRemoveScrollInvalidScrollID() {
        provideInput("3\n999999\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Invalid scroll id try again"));
    }

    @Test
    @Order(15)
    public void testRemoveScrollInvalidInput() {
        DatabaseManager.addScroll("ScrollForDeleteTest", testAccountID, "Delete test".getBytes());
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "scroll_id", true);
        int scrollId = scrolls.get(scrolls.size() - 1).getScrollID();
        
        provideInput("3\nabc\n" + scrollId + "\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Invalid input. Please enter a number."));
    }

    @Test
    @Order(16)
    public void testMultipleOperationsSequence() {
        DatabaseManager.addScroll("MultiOpScroll", testAccountID, "Content".getBytes());
        ArrayList<Scroll> scrolls = DatabaseManager.getMyScrolls(testAccountID, "scroll_id", true);
        int scrollId = scrolls.get(scrolls.size() - 1).getScrollID();
        
        provideInput("4\n2\n1\n" + scrollId + "\nEditedName\n4\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Your Scrolls"));
        assertTrue(output.contains("Edit Scroll's Name"));
        assertTrue(output.contains("Exiting the Library"));
    }

    @Test
    @Order(17)
    public void testViewMyScrollsEmpty() {
        String uniqueID = String.valueOf(System.currentTimeMillis() % 1000000);
        String emptyUsername = "empty_" + uniqueID;
        DatabaseManager.createAccount(emptyUsername,Account.hashPassword("pass"),"Empty","User","0000000000", "empty_" + uniqueID + "@test.com"
        );
        Account emptyAccount = DatabaseManager.getFullAccount(emptyUsername);
        
        provideInput("4\n5\n");
        
        ScrollManager.ScrollManagerUI(emptyAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Your Scrolls"));
        assertTrue(output.contains("The End"));
        
        DatabaseManager.removeAccount(emptyAccount.getID());
    }

    @Test
    @Order(18)
    public void testEditMenuInvalidOption() {
        provideInput("2\nabc\n3\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("EDIT SCROLL"));
        assertTrue(output.contains("Invalid input. Please enter a number."));
    }

    @Test
    @Order(19)
    public void testAllMenuOptionsDisplay() {
        provideInput("5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("SCROLL MANAGER"));
        assertTrue(output.contains("Option 1: Add New Digital Scrolls"));
    }

    @Test
    @Order(20)
    public void testEditMenuOptionsDisplay() {
        provideInput("2\n3\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("EDIT SCROLL"));
        assertTrue(output.contains("Option 1: Edit Scroll's Name"));
    }

    @Test
    @Order(21)
    public void testScrollDisplayFormatting() {
        DatabaseManager.addScroll("FormatTestScroll", testAccountID, "Format test".getBytes());
        
        provideInput("4\n5\n");
        
        ScrollManager.ScrollManagerUI(testAccount);
        
        String output = outContent.toString();
        assertTrue(output.contains("Your Scrolls"));
    }
}