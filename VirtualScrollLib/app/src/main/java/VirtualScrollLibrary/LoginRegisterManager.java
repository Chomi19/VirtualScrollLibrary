package VirtualScrollLibrary;


// import java.sql.*;
import java.util.regex.Pattern;
import VirtualScrollLibrary.DatabaseManager;


public class LoginRegisterManager {

    
    /**
    private static final String DB_URL = "jdbc:postgresql://db.gfjaoworizddulthvsha.supabase.co:5432/postgres";
    private static final String USER = "postgres";
    private static final String PASS = "aXc136i43GjH2MyF";

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL driver not found.");
        }
    }
    */

    // --- LOGIN ---
    public static Account login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            System.out.println("Username or password cannot be empty.");
            return null;
        }
        try {
            // calls function that checks if credentials are valid in the DB
            boolean valid = DatabaseManager.checkCredentials(username, password);
            if (!valid) {
                System.out.println("Incorrect username or password.");
                return null;
            }

            // Gets full account info if credentials were valid
            Account acc = DatabaseManager.getFullAccount(username);
            if (acc != null) {
                System.out.println("Login successful! Welcome " + acc.getFirstName());
            }
            return acc;

        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
            return null;
        }
    }

    // --- REGISTER ---
    public static boolean register(Account acc, String password) {
        // Basic input validation
        if (!isValidEmail(acc.getEmail())) {
            System.out.println("Invalid email format.");
            return false;
        }
        if (!isValidPhone(acc.getPhone())) {
            System.out.println("Invalid phone number format.");
            return false;
        }
        if (!isValidPassword(password)) {
            System.out.println("Password must be at least 8 characters long.");
            return false;
        }

        if (acc.getFirstName() == null || acc.getFirstName().isBlank() || acc.getLastName() == null || acc.getLastName().isBlank()) {
            System.out.println("First and last name cannot be empty.");
            return false;
        }


        // Check if username already exists using DatabaseManager.getAccountDetails()
        if (DatabaseManager.getAccountDetails(acc.getUsername(), "username") != null) {
            System.out.println("Username already taken.");
            return false;
        }

        try {
            // call DatabaseManager.createAccount()
            password = Account.hashPassword(password);
            boolean created = DatabaseManager.createAccount(
                acc.getUsername(),
                password,
                acc.getFirstName(),
                acc.getLastName(),
                acc.getPhone(),
                acc.getEmail()
            );

            return true;

        } catch (Exception e) {
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }


    // --- CHECK IF USERNAME EXISTS ---
    public static boolean isUsernameTaken(String username) {
        return DatabaseManager.getAccountDetails(username.trim(), "username") != null;


        /**
        String sql = "SELECT username FROM account WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
            return true; // assume taken if DB fails
        }
            */
    }

    // --- VALIDATION HELPERS ---
    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        String emailRegex = "^[\\w._%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$";
        return Pattern.matches(emailRegex, email.trim());
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String phoneRegex = "^\\+?[0-9\\s]{5,20}$";
        return Pattern.matches(phoneRegex, phone.trim());
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 8;
    }

    // --- GUEST ACCESS ---
    public static Account guestAccess() {
        System.out.println("Guest mode enabled (view-only).");
        return new Account(0, "guest", "Guest", "", "", "", "guest", 0);
    }
}
