package Services;

import Models.User;
import Services.FileManager;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class UserManager {

    private Map<String, User> users;
    private User activeUser;

    public UserManager() {
        this.users = new HashMap<>();
        this.users.put("test", new User("test", "test1234"));
        this.activeUser = null;
    }

    public Map<String, User> getUsers() { return users; }

    public User getUser(String login) { return users.get(login); }

    public void addUser(User user) { users.put(user.getLogin(), user); }

    public User getActiveUser() { return activeUser; }

    public void setActiveUser(User activeUser) {
        this.activeUser = activeUser;
        if (!users.containsKey(activeUser.getLogin())) {
            users.put(activeUser.getLogin(), activeUser);
        }
    }

    public void removeActiveUser() {
        activeUser = null;
    }

    public void loadUsers() {
        users = FileManager.loadUsersData();
    }

    public void saveUsers() {
        FileManager.saveUsersData(users);
    }

    public boolean checkLogin(String login) {
        return users.containsKey(login);
    }

    public boolean checkPassword(String login, String password) {
        return users.get(login).getPassword().equals(password);
    }
}
