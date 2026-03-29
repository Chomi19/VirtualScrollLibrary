package VirtualScrollLibrary;

import org.mindrot.jbcrypt.BCrypt;

public class Account {
    private int accountId;
    private String username;
    private String firstName;
    private String lastName;
    private String phone;
    private String email;
    private String passwordHash;
    private AccountType userType;
    private int uploadCount;

    // Constructor
    public Account(int accountId, String username, String firstName, String lastName,
                   String phone, String email, String userType, int uploadCount) {
        this.accountId = accountId;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.uploadCount = uploadCount;

        if (userType == null) {
            this.userType = AccountType.GENERAL;
        } else if (userType.equalsIgnoreCase("admin")) {
            this.userType = AccountType.ADMIN;
        } else if (userType.equalsIgnoreCase("guest")) {
            this.userType = AccountType.GUEST;
        } else {
            this.userType = AccountType.GENERAL;
        }
    }

    // Overloaded constructor for backward compatibility
    public Account(int accountId, String username, String firstName, String lastName,
                   String phone, String email, String plainPassword, AccountType userType, int uploadCount) {
        this(accountId, username, firstName, lastName, phone, email, userType.name().toLowerCase(), uploadCount);
        setPasswordHash(plainPassword); // Hash immediately on creation
    }

    // Password Hashing
    public static String hashPassword(String password) {
        String salt = BCrypt.gensalt(12);
        return BCrypt.hashpw(password, salt);
    }

    public void setPasswordHash(String plainPassword) {
        this.passwordHash = hashPassword(plainPassword);
    }

    public boolean verifyPassword(String password) {
        return BCrypt.checkpw(password, this.passwordHash);
    }

    public static boolean verifyPassword(String password, String passwordHash) {
        return BCrypt.checkpw(password, passwordHash);
    }

    // --- Getters and Setters ---
    public int getID() { return accountId; }
    public void setID(int accountId) { this.accountId = accountId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPassword(String newPassword) { this.passwordHash = hashPassword(newPassword); }

    public AccountType getUserType() { return userType; }
    public void setUserType(AccountType userType) { this.userType = userType; }

    public String getUserTypeString() { return userType.name().toLowerCase(); }

    public int getUploadCount() { return uploadCount; }
    public void setUploadCount(int uploadCount) { this.uploadCount = uploadCount; }

    // --- Display Helper ---
    public void displayInfo() {
        System.out.println("=========================================");
        System.out.println("Logged in as: " + username);
        System.out.println("User Type: " + userType);
        System.out.println("Uploads: " + uploadCount);
        System.out.println("=========================================");
    }

    @Override
    public String toString() {
        return "Account{" +
                "id=" + accountId +
                ", username='" + username + '\'' +
                ", name='" + firstName + " " + lastName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", userType='" + userType + '\'' +
                ", uploadCount=" + uploadCount +
                '}';
    }
}
