package VirtualScrollLibrary;

import java.util.Scanner;
import VirtualScrollLibrary.DatabaseManager;
import java.io.Console;


public class LoginRegisterUI {

    private static Scanner sc = new Scanner(System.in);

    static void resetScanner() {
        if (sc != null) {
            sc.close();
        }
        sc = new Scanner(System.in);
    }

    public static void main(String[] args) {
        showWelcomeMenu();
    }

    public static void showWelcomeMenu() {
        
        Account account = null;
        boolean guestFlag = false;

        while (true) {
            System.out.println("Welcome to the Virtual Scroll Access Library!");
            System.out.println("--------------------------------------------");
            System.out.println("What would you like to do:");
            System.out.println("1. Log in as an existing user");
            System.out.println("2. Register a new account");
            System.out.println("3. Continue as a guest");
            System.out.println("4. Close Virtual Scroll Access Library");
            System.out.println("--------------------------------------------");
            System.out.print("Select option (Enter 1-4): ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    account = loginFlow(sc);
                    if (account != null) {
                        guestFlag = false;
                        showMainMenu(account, guestFlag);
                    }
                    break;

                case "2":
                    account = registerFlow(sc);
                    if (account != null) {
                        guestFlag = false;
                        showMainMenu(account, guestFlag);
                    }
                    break;

                case "3":
                    System.out.println("\nGuests are unable to download or upload scrolls.");
                    System.out.print("Are you sure you would like to continue as a guest (y/n)? ");
                    String confirm = sc.nextLine().trim().toLowerCase();
                    if (confirm.equals("y")) {
                        guestFlag = true;
                        account = LoginRegisterManager.guestAccess();
                        showMainMenu(account, guestFlag);
                    }
                    break;
                case "4":
                    System.out.println("Shutting down Virtual Scroll Access Library...");
                    return;
                default:
                    System.out.println("Invalid input. Please enter 1, 2, or 3.");
            }
        }
    }

    private static Account loginFlow(Scanner sc) {
        System.out.println("\nPlease enter your login credentials below...");
        System.out.print("Enter Username (Up to 20 characters): ");
        String username = sc.nextLine();
        Console console = System.console();
        String password = "";
        if (console!= null) {
            char[] passwordChars = console.readPassword("Enter Password: ");
            password = new String(passwordChars);
        } else {
            System.out.println("Password masking is not available in this environment. Your password will be visible in the CLI!");
            System.out.println("Launch the library with run.sh to include password masking");
            System.out.print("Enter Password: ");
            password = sc.nextLine();
        }


        Account account = LoginRegisterManager.login(username, password);
        if (account == null) {
            System.out.println("\nIncorrect Credentials:");
            System.out.println("Either your username or password were incorrect. Please try again.");
            return null;
        } else {
            return account;
        }
    }

    private static Account registerFlow(Scanner sc) {
        System.out.println("\nTo create a new account, we’ll need some information from you...");
        String firstName, lastName, email, phone, username, password;

        System.out.print("Enter First Name: ");
        firstName = sc.nextLine();
        System.out.print("Enter Last Name: ");
        lastName = sc.nextLine();

        // Email validation
        while (true) {
            System.out.print("Enter Email: ");
            email = sc.nextLine();
            if (!LoginRegisterManager.isValidEmail(email)) {
                System.out.println("Incorrect Email Format:");
                System.out.println("Your email must be formatted like (placeholder@placeholder.extension)");
                System.out.println("Please try again.");
            } else break;
        }

        // Phone validation
        while (true) {
            System.out.print("Enter Phone Number: ");
            phone = sc.nextLine();
            if (!LoginRegisterManager.isValidPhone(phone)) {
                System.out.println("Incorrect Phone Number Format:");
                System.out.println("Your phone number must be formatted like (+x xxx...)");
                System.out.println("Please try again.");
            } else break;
        }

        // Username + password loop (to allow re-entering username if taken)
        while (true) {
            System.out.print("Enter Username (Up to 20 characters): ");
            username = sc.nextLine();
            Console console = System.console();
            if (console!= null) {
                char[] passwordChars = console.readPassword("Enter Password: ");
                password = new String(passwordChars);
            } else {
                System.out.println("Password masking is not available in this environment. Your password will be visible in the CLI!");
                System.out.println("Launch the library with run.sh to include password masking");
                System.out.print("Enter Password: ");
                password = sc.nextLine();
            }

            if (!LoginRegisterManager.isValidPassword(password)) {
                System.out.println("Short Password:");
                System.out.println("Passwords must be at least 8 characters long.");
                System.out.println("Please try again.\n");
                continue;
            }

            if (LoginRegisterManager.isUsernameTaken(username)) {
                System.out.println("Taken Username:");
                System.out.println("The username " + username + " is taken, please try another.\n");
                continue;
            }

            break;
        }

        System.out.println("\nPlease confirm that you would like to create a new account: " + username);
        System.out.print("Confirm (y/n): ");
        String confirm = sc.nextLine().trim().toLowerCase();

        if (confirm.equals("y")) {
            Account newAcc = new Account(0, username, firstName, lastName, phone, email, "member", 0);
            boolean success = LoginRegisterManager.register(newAcc, password);
            if (success) {
                return newAcc; // jump directly to menu
            } else {
                System.out.println("Registration failed. Returning to main options...");
                return null;
            }
        } else {
            System.out.println("Returning to main options...\n");
            return null;
        }
    }

    private static void showMainMenu(Account account, boolean guestFlag) {
        if (!guestFlag) {
            account = DatabaseManager.getFullAccount(account.getUsername());
        }
    
        while (true) {
            System.out.println("\n--------------------------------------------");
            System.out.println("Welcome " + account.getUsername() + "! What would you like to do today?");
            System.out.println("--------------------------------------------");
            System.out.println("1. Browse Virtual Scroll Access Library");
            System.out.println("2. Log out");

            int optionNum = 2;

            if (!guestFlag) {
                System.out.println("3. View and manage account details");
                System.out.println("4. View and manage my scrolls");
                optionNum = 4;

                if ("admin".equalsIgnoreCase(account.getUserTypeString())) {
                    System.out.println("5. View and manage other accounts");
                    optionNum = 5;
                }
            }

            System.out.print("Select option (Enter 1-" + optionNum + "): ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    // --- JACK’S MODULE CALL ---
                    ScrollSearchUI.mainMenu(account);
                    break;

                case "2":
                    System.out.println("Logging out...");
                    return;

                case "3":
                    if (!guestFlag) {
                        manageAccountDetailsFlow(sc, account);
                    }
                    break;

                case "4":
                    if (!guestFlag) {
                        // --- SANJEEV’S MODULE CALL ---
                        ScrollManager.ScrollManagerUI(account);
                    }
                    break;

                case "5":
                    if (!guestFlag && "admin".equalsIgnoreCase(account.getUserTypeString())) {
                        // --- MITAR’S MODULE CALL ---
                        AccountUI.startAccountUI(account, guestFlag);
                    }
                    break;

                default:
                    System.out.println("Invalid input. Please enter a number between 1 and " + optionNum + ".");
            }
        }
    }

    public static void manageAccountDetailsFlow(Scanner sc, Account account) {
        while (true) {
            System.out.println("\nHere are the current account details:");
            System.out.println("Username - " + account.getUsername());
            System.out.println("First Name - " + account.getFirstName());
            System.out.println("Last Name - " + account.getLastName());
            System.out.println("Phone Number - " + account.getPhone());
            System.out.println("Email Address - " + account.getEmail());
            System.out.println("Account Type - " + account.getUserTypeString());
            System.out.println("--------------------------------------------");
            System.out.println("What would you like to change:");
            System.out.println("1. Username");
            System.out.println("2. First Name");
            System.out.println("3. Last Name");
            System.out.println("4. Phone Number");
            System.out.println("5. Email Address");
            System.out.println("6. Password");
            System.out.println("7. Return to menu");
            System.out.print("Select an option (Enter 1-7): ");

            String choice = sc.nextLine().trim();

            if (choice.equals("7")) return; // back to main menu

            String field = null;
            String newValue = null;

            switch (choice) {
                case "1": field = "username"; break;
                case "2": field = "first_name"; break;
                case "3": field = "last_name"; break;
                case "4": field = "phone"; break;
                case "5": field = "email"; break;
                case "6": field = "password"; break;
                default:
                    System.out.println("Invalid choice, try again.");
                    continue;
            }
            String prompt = "Please enter a new " + field.replace("_", " ") + ": ";
            Console console = System.console();
            if (field.equals("password")) {
                if (console!= null) {
                    char[] passwordChars = console.readPassword(prompt);
                    newValue = new String(passwordChars);
                } else {
                    System.out.println("Password masking is not available in this environment. Your password will be visible in the CLI!");
                    System.out.println("Launch the library with run.sh to include password masking");
                    System.out.print(prompt);
                    newValue = sc.nextLine();
                }
            } else {
                System.out.print(prompt);
                newValue = sc.nextLine().trim();
            }

            // Validation before updating
            boolean valid = true;
            switch (field) {
                case "email":
                    valid = LoginRegisterManager.isValidEmail(newValue);
                    if (!valid)
                        System.out.println("That is not a valid email. It must be in the form placeholder@domain.extension");
                    break;

                case "phone":
                    valid = LoginRegisterManager.isValidPhone(newValue);
                    if (!valid)
                        System.out.println("That is not a valid phone number. It must be in the form +x xxx...");
                    break;

                case "password":
                    valid = LoginRegisterManager.isValidPassword(newValue);
                    if (!valid)
                        System.out.println("Password must be at least 8 characters long.");
                    newValue = Account.hashPassword(newValue);
                    break;

                case "username":
                    if (LoginRegisterManager.isUsernameTaken(newValue)) {
                        valid = false;
                        System.out.println("The username " + newValue + " is already taken.");
                    }
                    break;
            }

            if (!valid) {
                System.out.println("Update failed. Please try again.");
                continue;
            }

            boolean success = DatabaseManager.editAccount(account.getID(), field, newValue);

            if (success) {
                System.out.println("User's " + field.replace("_", " ") + " has been updated successfully!");

                // Update in-memory Account object
                switch (field) {
                    case "username": account.setUsername(newValue); break;
                    case "first_name": account.setFirstName(newValue); break;
                    case "last_name": account.setLastName(newValue); break;
                    case "phone": account.setPhone(newValue); break;
                    case "email": account.setEmail(newValue); break;
                    case "password": /* nothing stored locally */ break;
                }
            } else {
                System.out.println("Update failed due to a database error. Please try again.");
            }
        }
    }
    
}
