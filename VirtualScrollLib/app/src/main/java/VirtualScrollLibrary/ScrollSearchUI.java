package VirtualScrollLibrary;

import java.nio.charset.StandardCharsets;
import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.NoSuchElementException;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class ScrollSearchUI {

    public static Account account;

    private static Scanner scan = new Scanner(System.in);

    static void resetScanner() {
        if (scan != null) {
            scan.close();
        }
        scan = new Scanner(System.in);
    }

    public static void mainMenu(Account accountIn) {
        while (true) {
            account = accountIn;
            System.out.println("—--------------------------------------------");
            System.out.println("What would you like to do?");
            System.out.println();
            System.out.println("1. View all scrolls in the library");
            System.out.println("2. Search the library for specific scrolls");
            System.out.println("3. Return to menu");
            System.out.println("—--------------------------------------------");

            int option = getValidatedInput("Select option (Enter 1-3): ", 1, 3);

            System.out.println();

            switch (option) {
                case 1:
                    viewAllScrolls();
                    break;
                case 2:
                    searchLibrary();
                    break;
                case 3:
                    System.out.println("Returning to menu... ");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    public static void viewAllScrolls() {

        System.out.println("—--------------------------------------------");
        System.out.println("How would you like to sort scrolls:");
        System.out.println("1. ID");
        System.out.println("2. Name");
        System.out.println("3. Download Count");
        System.out.println("4. Upload Date");
        System.out.println("5. Uploader Username");
        System.out.println("6. Return to options");
        System.out.println("—--------------------------------------------");

        int sortInput = getValidatedInput("Select option (Enter 1-6): ", 1, 6);
        String orderBy = "";
        switch (sortInput) {
            case 1:
                orderBy = "S.scroll_id";
                break;
            case 2:
                orderBy = "name";
                break;
            case 3:
                orderBy = "downloads";
                break;
            case 4: 
                orderBy = "upload_timestamp";
                break;
            case 5:
                orderBy = "username";
                break;
            case 6:
                return;
        }

        System.out.println("—--------------------------------------------");
        System.out.println("Ascending or descending?");
        System.out.println("1. Ascending");
        System.out.println("2. Descending");
        System.out.println("—--------------------------------------------");

        int ascInput = getValidatedInput("Select option (Enter 1 or 2): ", 1, 2);
        boolean asc = false;

        switch (ascInput) {
            case 1:
                asc = true;
                break;
            case 2:
                asc = false;
                break;
        }

        ArrayList<Scroll> scrolls = DatabaseManager.getAllScrolls(orderBy, asc);
        
        listScrolls(scrolls, account);
    }

    public static void searchLibrary() {
        System.out.println("Search the library for specific scrolls");
        System.out.println("—--------------------------------------------");
        System.out.println("What parameter would you like to filter by?");
        System.out.println("1. Scroll ID");
        System.out.println("2. Uploader ID");
        System.out.println("3. Uploader Username");
        System.out.println("4. Scroll Name");
        System.out.println("5. Upload Date");
        System.out.println("6. Downloads");
        System.out.println("7. Return to options");
        System.out.println("—--------------------------------------------");

        int filterOption = getValidatedInput("Select option (Enter 1-7): ", 1, 7);
        String parameter = "";

        switch (filterOption) {
            case 1: 
                parameter = "S.scroll_id";
                break;
            case 2:
                parameter = "uploader_id";
                break;
            case 3:
                parameter = "username";
                break;
            case 4:
                parameter = "name";
                break;
            case 5:
                parameter = "S.upload_timestamp";
                break;
            case 6:
                parameter = "downloads";
                break;
            case 7:
                return;

        }
        String operator = "";
        System.out.println("—--------------------------------------------");
        System.out.println("How would you like to compare this parameter?");
        System.out.println("1. Less Than");
        System.out.println("2. Less Than or Equal To");
        System.out.println("3. Equal To");
        System.out.println("4. Greater Than or Equal To");
        System.out.println("5. Greater Than");
        System.out.println("6. Back to options");
        System.out.println("—--------------------------------------------");

        int selectOperator = getValidatedInput("Select option (Enter 1-6): ", 1, 6);
        switch (selectOperator) {
            case 1:
                operator = "<";
                break;
            case 2:
                operator = "<=";
                break;
            case 3:
                operator = "=";
                break;
            case 4:
                operator = ">=";
                break;
            case 5:
                operator = ">";
                break;
            case 6:
                return;
        }
        String compareTo = "";
        scan.nextLine();
        while (true) { 
            if (parameter.equals("S.scroll_id") || parameter.equals("uploader_id") || parameter.equals("downloads")) {
                int compareInt = getValidatedInput("Please enter a positive integer to compare to: ", 0, 1999999999);
                compareTo = Integer.toString(compareInt);
                break;
            } else if (parameter.equals("username") || parameter.equals("name")) {
                System.out.println("Please enter a alphanumeric value to compare to: ");
                compareTo = scan.nextLine();
                if (!compareTo.isEmpty()) {
                    break;
                }
            } else {
                System.out.print("Please enter a date to compare to (yyyy-MM-dd): ");
                String dateInput = scan.nextLine().trim();
                try {
                    java.time.LocalDate date = java.time.LocalDate.parse(dateInput);
                    OffsetDateTime timestamp = date.atStartOfDay(java.time.ZoneId.systemDefault()).toOffsetDateTime();
                    compareTo = timestamp.toString();
                    break;
                } catch (java.time.format.DateTimeParseException e) {
                    System.out.println("Invalid date format. Please enter date as yyyy-MM-dd.");
                }
            }
        }

        System.out.println("—--------------------------------------------");
        System.out.println("How would you like to sort scrolls:");
        System.out.println("1. ID");
        System.out.println("2. Name");
        System.out.println("3. Download Count");
        System.out.println("4. Upload Date");
        System.out.println("5. Uploader Username");
        System.out.println("6. Return to options");
        System.out.println("—--------------------------------------------");

        int sortInput = getValidatedInput("Select option (Enter 1-6): ", 1, 6);
        String orderBy = "";
        switch (sortInput) {
            case 1:
                orderBy = "S.scroll_id";
                break;
            case 2:
                orderBy = "name";
                break;
            case 3:
                orderBy = "downloads";
                break;
            case 4: 
                orderBy = "upload_timestamp";
                break;
            case 5:
                orderBy = "username";
                break;
            case 6:
                return;
        }

        System.out.println("—--------------------------------------------");
        System.out.println("Ascending or descending?");
        System.out.println("1. Ascending");
        System.out.println("2. Descending");
        System.out.println("—--------------------------------------------");

        int ascInput = getValidatedInput("Select option (Enter 1 or 2): ", 1, 2);
        boolean asc = false;

        switch (ascInput) {
            case 1:
                asc = true;
                break;
            case 2:
                asc = false;
                break;
        }
        
        ArrayList<Scroll> scrolls = DatabaseManager.getFilteredScrolls(parameter, operator, compareTo, orderBy, asc);

        listScrolls(scrolls, account);

    }

    public static int getValidatedInput(String prompt, int min, int max) {
        int input;
        while (true) {
            try {
                System.out.print(prompt);
                if (!scan.hasNext()) {
                    throw new NoSuchElementException();
                }
                input = scan.nextInt();
                if (input >= min && input <= max) {
                    return input;
                } else {
                    System.out.printf("Invalid option. Please enter a number between %d and %d.%n", min, max);
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a numeric value.");
                scan.nextLine(); 
            }
        }
    }

    public static void listScrolls(ArrayList<Scroll> scrolls, Account account){
        if (scrolls.isEmpty()) {
            System.out.println("It appears there are no scrolls in the library. Come back later!");
            return;
        }
        System.out.println("—--------------------------------------------");
        System.out.println("Here are all of the scrolls in the library:");
        System.out.printf(
            "%-4s %-4s | %-30s | %-20s | %-25s | %-5s%n",
            "#", "ID", "Name", "Uploader", "Upload Date", "Downloads"
        );

        int scrollNum = 0;
        for (Scroll scroll : scrolls) {
            scrollNum++;
            int scrollID = scroll.getScrollID();
            String scrollName = scroll.getScrollName();
            String uploadUsername = scroll.getUploaderName();
            String uploadDate = formatDateTime(scroll.getUploadDate());
            int downloads = scroll.getDownloadCount();
            System.out.printf(
            "%-4s %-4s | %-30s | %-20s | %-25s | %-5s%n",
            scrollNum + ".", scrollID, scrollName, uploadUsername, uploadDate, downloads);
        }
        System.out.println("—--------------------------------------------");

        int scrollSelect = getValidatedInput("Enter the scroll number you’d like to view (0 to return to options): ", 0, scrollNum);

        if (scrollSelect > 0 && scrollSelect <= scrollNum) {
            Scroll scroll = scrolls.get(scrollSelect-1);
            viewScroll(scroll, account);
        }
        System.out.println("Returning to menu...");
    }

    public static void viewScroll(Scroll scroll, Account account) {
        int id = scroll.getScrollID();
        String scrollName = scroll.getScrollName();
        String uploaderName = scroll.getUploaderName();
        String uploadDate = formatDateTime(scroll.getUploadDate());
        int uploaderID = scroll.getUploaderID();
        
        String contents = new String(scroll.getContents(), StandardCharsets.UTF_8);
        System.out.println("—--------------------------------------------");
        System.out.println("Scroll ID: " + id);
        System.out.println("Scroll Name: " + scrollName);
        System.out.println("Uploader Username: " + uploaderName);
        System.out.println("Upload Timestamp: " + uploadDate);
        System.out.println("Scroll Contents: " + contents);
        System.out.println("—--------------------------------------------");
        System.out.println("Would you like to download this scroll?");
        if (account.getUserTypeString().equals("guest")) {
            System.out.println("TO DOWNLOAD THIS SCROLL PLEASE CREATE AN ACCOUNT");
            System.out.println("1. Return to options");
            int option = getValidatedInput("Enter 1 to return to menu:  ", 1, 1);

        } else {
            if (uploaderID==account.getID()) {
                System.out.println("1. Download scroll");
                System.out.println("2. Edit scroll");
                System.out.println("3. Delete scroll");
                System.out.println("4. Return to options");      

                int option = getValidatedInput("Select option (Enter 1-4): ", 1, 4);   

                switch (option) {
                    case 1:
                        FileProcessor.createScroll(scrollName, scroll.getContents());
                        DatabaseManager.addDownloadLog(id, scrollName, uploaderID);
                        return;
                    case 2:
                        System.out.println("What would you like to edit? ");
                        System.out.println("—--------------------------------------------");
                        System.out.println(" Option 1: Edit Scroll's Name");
                        System.out.println(" Option 2: Edit Scroll's contents");
                        System.out.println(" Option 3: Back to Scroll Manager");
                        System.out.println("—--------------------------------------------");

                        int editMode = getValidatedInput("Select option (Enter 1-3): ", 1, 3);

                        switch (editMode) {
                            case 1:
                                while (true) {
                                    System.out.print("Enter the new name for your scroll: ");
                                    String newName = scan.nextLine();
                                    if (!newName.isBlank()) {
                                        DatabaseManager.updateScrollName(newName, uploaderID, id);
                                        return;
                                    } 
                                }
                            case 2:
                                while (true) {
                                    System.out.print("Enter the new contents for your scroll: ");
                                    String newContents = scan.nextLine();      
                                    if (!newContents.isBlank()) {
                                        byte[] newByteContents = newContents.getBytes(StandardCharsets.UTF_8);
                                        DatabaseManager.updateScrollContents(newByteContents, uploaderID, id);
                                        return;
                                    }   
                                }                            
                            case 3:
                                return;
                        }
                        return;
                    case 3:
                        System.out.println("Are you sure you want to delete this scroll permanently?");
                        System.out.println("1. Yes");
                        System.out.println("2. No");

                        int deleteInput = getValidatedInput("Select option (Enter 1 or 2): ", 1, 2);

                        switch (deleteInput) {
                            case 1:
                                DatabaseManager.deleteScrolls(id, uploaderID);
                                return;
                            case 2: 
                                System.out.println("Aborting scroll deletion");
                                return;
                        }
                    case 4:
                        return;
                }                      
            } else {
                System.out.println("1. Download scroll");
                System.out.println("2. Return to options");

                int option = getValidatedInput("Select option (Enter 1 or 2): ", 1, 2);

                switch (option) {
                    case 1:
                        FileProcessor.createScroll(scrollName, scroll.getContents());
                        DatabaseManager.addDownloadLog(id, scrollName, uploaderID);
                        return;
                    case 2:
                        return;
                }
            }

        }

    }

    public static String formatDateTime(OffsetDateTime timestamp) {
        timestamp = timestamp.atZoneSameInstant(ZoneId.systemDefault()).toOffsetDateTime();
        int minute = timestamp.getMinute();
        int hour = timestamp.getHour();
        int day = timestamp.getDayOfMonth();
        int month = timestamp.getMonthValue();
        int year = timestamp.getYear();
        String offset = timestamp.getOffset().getId();

        return String.format("%04d-%02d-%02d %02d:%02d UTC%s", year, month, day, hour, minute, offset);

    }
}
