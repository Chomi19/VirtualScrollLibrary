package VirtualScrollLibrary;

import java.util.ArrayList;
import java.util.List;

public class AccountManager{
    private List<Account> users = new ArrayList<>();

    public void addUser(Account user){
        for (Account u : users){
            if (u.getID() == user.getID()){
                System.out.println("User ID already exists: " + user.getID());
                return;
            }
        }
        users.add(user);
        System.out.println("User " + user + "successfully added with ID " + user.getID());

    }

    public void deleteUser(int userID) {
        Account toRemove = null;
        for (Account u : users) {
            if (u.getID() == userID) {
                toRemove = u;
                break;
            }
        }
    
        if (toRemove != null) {
            users.remove(toRemove);
            System.out.println("User " + userID + " successfully deleted!");
        } else {
            System.out.println("User with ID " + userID + " not found.");
        }
    }

    public void displayAllUsers(){
        if(users.isEmpty()){
            System.out.println("No users found in the system.");
            return;
        }

        System.out.println("=== List of Users ===");
        for(Account u : users){
            System.out.println("- " + u.getUsername() + " [" + u.getUserType() + "] (ID: " + u.getID() + ")");
        }
        System.out.println("=========================");
    }

    public Account findUserByID(int userID){
        for(Account u : users){
            if(u.getID() == userID){
                return u;
            }
        }
        return null;
    }
    
    public List<Account> getUsers(){
        return users;
    }
}