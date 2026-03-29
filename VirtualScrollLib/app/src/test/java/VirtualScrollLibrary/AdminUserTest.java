package VirtualScrollLibrary;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import VirtualScrollLibrary.AccountManager;

import static org.junit.jupiter.api.Assertions.*;

public class AdminUserTest {

    private AccountManager manager;
    private AdminUser admin;
    private Account general;

    @BeforeEach
    void setup() {
        manager = new AccountManager();
        admin = new AdminUser(10, "master", "Admin", "User",
                "+61 400 000 010", "admin@test.com", "SuperSecure!");
        general = new Account(20, "general", "Gen", "User",
                "+61 400 000 020", "gen@test.com", "general", 1);
        manager.addUser(general);
    }

    @Test
    void testPromoteUser() {
        admin.promoteUser(manager, 20);
        assertEquals(AccountType.ADMIN, manager.findUserByID(20).getUserType());
    }

    @Test
    void testDeleteUser() {
        admin.deleteUser(manager, 20);
        assertNull(manager.findUserByID(20));
    }

    @Test
    void testViewAllUsersDoesNotCrash() {
        admin.viewAllUsers(manager);
        assertTrue(true); // simply ensures no exception
    }
}
