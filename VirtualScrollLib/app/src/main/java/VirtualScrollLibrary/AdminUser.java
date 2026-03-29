package VirtualScrollLibrary;

public class AdminUser extends Account {
    
    public AdminUser(int accountId, String username, String firstName, String lastName,
    String phone, String email, String plainPassword){
        super(accountId, username, firstName, lastName, phone, email, plainPassword, AccountType.ADMIN, 0);
    }
    
    /**
     * View all users currently in the system.
     * @param users List of all users managed by the system.
     */
    public void viewAllUsers(AccountManager userManager) {
        System.out.println("Admin viewing all users...");
        userManager.displayAllUsers();
    }

    /**
     * Add a new user to the system.
     * @param newUser The user to be added.
     */
    public void addUser(AccountManager userManager, Account newUser) {
        System.out.println("Admin adding user: " + newUser.getUsername());
        userManager.addUser(newUser);
    }

    /**
     * Delete a user from the system by ID.
     * @param userId The unique identifier of the user to delete.
     */
    public void deleteUser(AccountManager userManager, int userId) {
        System.out.println("Admin deleting user with ID: " + userId);
        userManager.deleteUser(userId);
    }

    /**
     * Promote a general user to admin.
     * @param user The user to promote.
     */
    public void promoteUser(AccountManager userManager, int userId) {
        Account user = userManager.findUserByID(userId);
        if(user == null){
            System.out.println("User not found.");
            return;
        }

        if(user.getUserType() == AccountType.ADMIN){
            System.out.println("User is already an admin.");
            return;
        }

        user.setUserType(AccountType.ADMIN);
        System.out.println("User '" + user.getUsername() + "' promoted to ADMIN!");
    }
}