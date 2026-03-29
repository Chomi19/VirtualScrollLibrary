package VirtualScrollLibrary;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.List;

import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;

public class AccountManagerTest {

    private AccountManager manager;
    private Account acc1;
    private Account acc2;

    @BeforeEach
    void setup() {
        manager = new AccountManager();
        acc1 = new Account(1, "user1", "John", "Smith",
                "+61 400 111 111", "john@test.com", "general", 1);
        acc2 = new Account(2, "user2", "Jane", "Doe",
                "+61 400 222 222", "jane@test.com", "general", 2);
    }

    @Test
    void testAddAccount() {
        manager.addUser(acc1);
        manager.addUser(acc2);
        List<Account> all = manager.getUsers();
        assertEquals(2, all.size());
    }

    @Test
    void testRemoveAccount() {
        manager.addUser(acc1);
        manager.addUser(acc2);
        manager.deleteUser(1);
        assertEquals(1, manager.getUsers().size());
    }

    @Test
    void testGetAccountById() {
        manager.addUser(acc1);
        Account found = manager.findUserByID(1);
        assertNotNull(found);
        assertEquals("user1", found.getUsername());
    }
}
