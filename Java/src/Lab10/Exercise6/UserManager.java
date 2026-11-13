package Lab10.Exercise6;

import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private final List<User> users;

    public UserManager() {
        users = new ArrayList<>();
    }

    public boolean addUser(User user) {
        if (findUserById(user.getId()) != null) {
            return false;
        }

        users.add(user);
        return true;
    }

    public User findUserById(int id) {
        for (User user : users) {
            if (user.getId() == id) {
                return user;
            }
        }

        return null;
    }

    public void displayUsers() {
        System.out.println("\nRegistered users:");

        if (users.isEmpty()) {
            System.out.println("No users registered");
            return;
        }

        for (User user : users) {
            System.out.println(user);
        }
    }
}