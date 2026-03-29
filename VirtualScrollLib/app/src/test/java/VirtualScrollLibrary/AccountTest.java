package VirtualScrollLibrary;

import org.junit.jupiter.api.Test;

import VirtualScrollLibrary.Account;
import VirtualScrollLibrary.AccountType;

import static org.junit.jupiter.api.Assertions.*;

public class AccountTest {

    @Test
    void testPasswordHashingAndVerification() {
        Account acc = new Account(1, "user1", "John", "Smith",
                "+61 400 000 001", "john@smith.com", "general", 0);
        acc.setPasswordHash("StrongPass123");
        assertTrue(acc.verifyPassword("StrongPass123"));
        assertFalse(acc.verifyPassword("WrongPass"));
    }

    @Test
    void testUserTypeAssignment() {
        Account admin = new Account(2, "admin", "Alice", "Admin",
                "+61 400 000 002", "admin@test.com", "admin", 5);
        assertEquals(AccountType.ADMIN, admin.getUserType());

        Account guest = new Account(3, "guest", "Bob", "Guest",
                "+61 400 000 003", "guest@test.com", "guest", 0);
        assertEquals(AccountType.GUEST, guest.getUserType());
    }

    @Test
    void testUploadCountGetterSetter() {
        Account acc = new Account(4, "uploader", "Jane", "Doe",
                "+61 400 000 004", "jane@test.com", "general", 2);
        acc.setUploadCount(5);
        assertEquals(5, acc.getUploadCount());
    }

    @Test
    void testToStringContainsFields() {
        Account acc = new Account(5, "sample", "Mark", "Lee",
                "+61 400 000 005", "mark@test.com", "general", 3);
        String s = acc.toString();
        assertTrue(s.contains("sample"));
        assertTrue(s.contains("mark@test.com"));
    }
}
