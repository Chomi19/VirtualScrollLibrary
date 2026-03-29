package VirtualScrollLibrary;
import java.util.*;
import java.io.Console;

public class AccountUI{
    private static Scanner scanner = new Scanner(System.in);
    private final AccountManager accountManager ;

    public static void resetScanner() {
        if (scanner != null) {
            scanner.close();
        }

        scanner= new Scanner(System.in);
    }

    public AccountUI(AccountManager accountManager){
        this.accountManager = accountManager;
    }

    public static void startAccountUI(Account currentAccount, boolean guestFlag){
        if (currentAccount.getUserTypeString().equals("admin")) {
            while(true){
                System.out.println("\n=== View and Manage Library Account ===");
                System.out.println("--------------------------------------------");
                System.out.println("1. Add new account");
                System.out.println("2. View all users");
                System.out.println("3. View scroll stats");
                System.out.println("4. Return to menu");
                System.out.println("\nSelect option (Enter 1-4): " );

                int choice = getIntInput(1, 4);

                if(choice == 1){
                    addNewAccount();
                }
                else if(choice == 2){
                    viewAllUsers();
                }
                else if(choice == 3){
                    viewAllScrolls();
                }
                else if(choice ==4){
                    System.out.println("Returning to menu...");
                    return;
                }
                else{
                    System.out.println("Invalid choice. Try again.");
                } 
            }
        } else {
            System.out.println("Must be an administrator to access this feature.");
        }
     }

        ///ADD NEW ACCOUNT
        private static void addNewAccount(){
            System.out.println("\n=== Add a New Account ===");
            System.out.println("To create a new account, we'll need some information from you...");
            
            System.out.println("Enter First Name: ");
            String firstName = scanner.nextLine().trim();

            System.out.println("Enter Last Name: ");
            String lastName = scanner.nextLine().trim();

            // EMAIL VALIDATION
            String email;
            while(true){
                System.out.println("Enter Email: ");
                email = scanner.nextLine().trim();
                if(LoginRegisterManager.isValidEmail(email)){
                    break;
                }
                else{
                    System.out.println("Incorrect Email format. Your email must be formatted like john.smith@placeholder.com");
                    System.out.println("Please try again.\n");
                }
            }
            
            //PHONE VALIDATION
            String phone;
            while(true){
                System.out.println("Enter Phone Number: ");
                phone = scanner.nextLine().trim();
                if(LoginRegisterManager.isValidPhone(phone)){
                    break;
                }
                else{
                    System.out.println("Incorrect phone format. Your phone number must be formatted like (+x xxx...)");
                    System.out.println("Please try again.\n");
                }
                }
            
            //USERNAME VALIDATION
            String username;
            while(true){
                System.out.println("Enter Username (Up to 20 characters): ");
                username = scanner.nextLine().trim();
                if(LoginRegisterManager.isUsernameTaken(username)){
                    System.out.println("The username " + username + " is taken, please try another.\n");
                }
                else{
                    break;
                }
            }

            //PASSWORD VALIDATION
            String password;
            while(true){
                Console console = System.console();
                password = "";
                if (console!= null) {
                    char[] passwordChars = console.readPassword("Enter Password: ");
                    password = new String(passwordChars);
                } else {
                    System.out.println("Password masking is not available in this environment. Your password will be visible in the CLI!");
                    System.out.println("Launch the library with run.sh to include password masking");
                    System.out.print("Enter Password: ");
                    password = scanner.nextLine();
                }
                if(!LoginRegisterManager.isValidPassword(password)){
                    System.out.println("Passwords must be at least 8 characters long.");
                    System.out.println("Please try again.\n");
                } 
                else {
                    break;
                }
            }

            //CONFIRMATION
            System.out.println("\nPlease confirm you'd like to create an account: "+username);
            System.out.println("Confirm (y/n): ");
            String confirm = scanner.nextLine().trim().toLowerCase();

            if(confirm.equals("y")){
                Account acc = new Account(0, username, firstName,lastName, phone, email, "general", 0);
                boolean success = LoginRegisterManager.register(acc, password);
                if(success){
                    System.out.println("Added account to library database.");
                }
                else{
                    System.out.println("Failed to add account.");
                }
            }
            else{
                System.out.println("Cancelled. Returning to main menu");
            }
            }

            // VIEW ALL USERS
        private static void viewAllUsers(){
            System.out.println("\nView all users");
            System.out.println("--------------------------------------------");
            System.out.println("How would you like to sort users:");
            System.out.println("1. ID");
            System.out.println("2. Username");
            System.out.println("3. Upload Count");
            System.out.println("4. Return");

            int sortChoice = getIntInput(1, 4);
            if(sortChoice == 4){return;}

            System.out.println("\nAscending or descending?");
            System.out.println("1. Ascending");
            System.out.println("2. Descending");
            boolean ascending = getIntInput(1, 2) == 1;

            String orderBy;
            if(sortChoice == 1){orderBy = "account_id";}
            else if(sortChoice == 2){orderBy = "username";}
            else if(sortChoice == 3){orderBy = "uploads";}
            else{return;}

            ArrayList<Account> accounts = DatabaseManager.getAllAccounts(orderBy, ascending);

            System.out.println("\n--------------------------------------------");
            System.out.printf("%-3s | %-5s | %-15s | %-12s | %-10s%n", "#",  "ID", "Username", "Uploads", "User Type");
            System.out.println("--------------------------------------------");

            for(int i = 0; i < accounts.size(); i++){
                Account acc = accounts.get(i);
                System.out.printf("%-3d | %-5d | %-20s | %-12d | %-10s%n", i+1, acc.getID(), acc.getUsername(), acc.getUploadCount(), acc.getUserType());
            }

            while(true){
                System.out.print("\nWhich user would you like to manage (Enter 0 to return): ");
                int choice = getIntInput(0, accounts.size());
                if(choice == 0){return;}

            if(choice > accounts.size()){
                System.out.println("Invalid user number.");
                continue;
            }

            Account selected = accounts.get(choice - 1);

            if(selected.getUserType() == AccountType.ADMIN){
                System.out.println("This user is an administrator and cannot be managed.");
                continue;
            }

            System.out.println("\n1. Remove user");
            System.out.println("2. Promote to admin");
            System.out.println("3. Edit account information");
            System.out.println("4. Return");
            int opt = getIntInput(1, 4);

            if(opt == 1){
                System.out.print("Are you sure you’d like to remove this user? (y/n): ");
                String confirm = scanner.nextLine().trim().toLowerCase();
                if(confirm.equals("y")){
                    boolean removed = DatabaseManager.removeAccount(selected.getID());
                    if(removed){System.out.println("User removed.");}
                    else{System.out.println("Failed to remove user.");}
                }
            } 
            else if(opt == 2){
                System.out.print("Are you sure you’d like to promote this user to admin? (y/n): ");
                String confirm = scanner.nextLine().trim().toLowerCase();
                if(confirm.equals("y")){
                    boolean promoted = DatabaseManager.editAccount(selected.getID(), "user_type", "admin");
                    if(promoted){System.out.println("User promoted to admin.");}
                    else{System.out.println("Promotion failed.");}
                }
            } 
            else if (opt == 3) {
                LoginRegisterUI.manageAccountDetailsFlow(scanner, selected);
                return;
            }
            else if(opt == 4){return;} 
            else{System.out.println("Invalid choice.");}
        }
    }

        // VIEW ALL SCROLLS
    private static void viewAllScrolls() {
        System.out.println("\nView all scrolls");
        System.out.println("--------------------------------------------");
        System.out.println("How would you like to sort scrolls:");
        System.out.println("1. ID");
        System.out.println("2. Name");
        System.out.println("3. Download Count");
        System.out.println("4. Upload Date");
        System.out.println("5. Uploader Username");
        System.out.println("6. Return");

        int sortOpt = getIntInput(1, 6);
        if(sortOpt == 6){return;}

        System.out.println("\nAscending or descending?");
        System.out.println("1. Ascending");
        System.out.println("2. Descending");
        boolean asc = getIntInput(1, 2) == 1;

        String orderBy;
        if(sortOpt == 1){orderBy = "scroll_id";}
        else if(sortOpt == 2){orderBy = "scroll_name";}
        else if(sortOpt == 3){orderBy = "downloads";}
        else if(sortOpt == 4){orderBy = "upload_timestamp";}
        else if(sortOpt == 5){orderBy = "username";}
        else{return;}

        System.out.println("\nGathering all scrolls...");
        ArrayList<Scroll> scrolls = DatabaseManager.getScrollsAdmin(orderBy, asc);

        if(scrolls == null || scrolls.isEmpty()){
            System.out.println("No scrolls found.");
            return;
        }

        System.out.println("\n--------------------------------------------");
        System.out.printf("%-3s | %-5s | %-25s | %-20s | %-10s | %-10s | %-15s%n",
                "#", "ID", "Name", "Uploader", "Uploads", "Downloads", "Upload Date");
        System.out.println("--------------------------------------------------------------------------------");

        for(int i = 0; i < scrolls.size(); i++){
            Scroll s = scrolls.get(i);
            System.out.printf("%-3d | %-5d | %-25s | %-20s | %-10d | %-10d | %-15s%n",
                    i+1,
                    s.getScrollID(),
                    s.getScrollName() != null ? s.getScrollName() : "{deleted}",
                    s.getUploaderName() != null ? s.getUploaderName() : "{deleted}",
                    s.getUploadCount(),
                    s.getDownloadCount(),
                    s.getUploadDate() != null ? s.getUploadDate().toLocalDate() : "-");
        }

        while(true){
            System.out.print("\nEnter scroll number to view (0 to return): ");
            int choice = getIntInput(0, scrolls.size());
            if(choice == 0){return;}

            if(choice > scrolls.size()){
                System.out.println("Invalid number. Try again.");
                continue;
            }

            Scroll selected = scrolls.get(choice - 1);

            if(selected.getScrollName() == null || selected.getScrollName().equals("{deleted}")){
                System.out.println("This scroll has been deleted. Contents unavailable.");
                continue;
            }

            System.out.println("\nScroll Name: " + selected.getScrollName());
            System.out.println("Scroll Contents (text):");
            System.out.println(new String(selected.getContents()));

            System.out.println("\n1. Download scroll");
            System.out.println("2. Delete scroll");
            System.out.println("3. Return");
            int action = getIntInput(1, 3);

            if(action == 1){
                if(selected.getContents() == null){
                    System.out.println("Cannot download deleted scroll.");
                } 
                else{
                    DatabaseManager.addDownloadLog(selected.getScrollID(), selected.getScrollName(), selected.getUploaderID());
                    System.out.println("Scroll downloaded.");
                }
            } 
            else if (action == 2){
                System.out.print("Are you sure you’d like to delete this scroll? (y/n): ");
                String confirm = scanner.nextLine().trim().toLowerCase();
                if(confirm.equals("y")){
                    DatabaseManager.deleteScrolls(selected.getScrollID(), selected.getUploaderID());
                    System.out.println("Scroll deleted.");
                }
            } 
            else if(action == 3){
                return;
            } 
            else{
                System.out.println("Invalid option.");
            }
        }
    }

    // HELPER
    private static int getIntInput(int min, int max) {
        int input = -1;
        boolean valid = false;
    
        while(!valid){
            try{
                input = Integer.parseInt(scanner.nextLine());
                if(input >= min && input <= max){
                    valid = true;
                }
                else{
                    System.out.print("Please enter a number between " + min + " and " + max + ": ");
                }
            } 
            catch(NumberFormatException e){
                System.out.print("Invalid input. Enter a number: ");
            }
        }
    
        return input;   
    }
    // Utility method for testing input range
    public static int testClampInput(int min, int max, int value) {
        if (value < min || value > max) {
            throw new IllegalArgumentException("Out of range");
        }
        return value;
    }

}







    
