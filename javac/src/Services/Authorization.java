package Services;

import Models.User;

public class Authorization {

    private UserManager userM;

    public Authorization(UserManager userManager) {
        this.userM = userManager;
    }

    public void register(String login, String password) {
        if (validateAuthInput(login, password)) {
            if (!userM.checkLogin(login)) {
                userM.addUser(new User(login, password));
                System.out.println("\nРегистрация завершена");
                login(login, password);
            } else {
                System.out.println("\nЭтот логин занят, придумайте другой");
            }
        }
    }

    public void login(String login, String password) {
        if (validateAuthInput(login, password)) {
            if (userM.checkLogin(login) && userM.checkPassword(login, password)) {
                userM.setActiveUser(userM.getUser(login));
                System.out.println("\nВы вошли под пользователем " + login);
            } else {
                System.out.println("\nНеверный логин или пароль");
            }
        }
    }

    public void logout() {
        userM.removeActiveUser();
        System.out.println("\nДанные сохранены");
    }

    public boolean validateLogin(String login) {
        return login != null
                && (login.length() >= 3 && login.length() <= 15)
                && !login.contains(" ")
                && !login.contains("\"")
                && !login.contains("\'");
    }

    public boolean validatePassword(String password) {
        return password != null
                && (password.length() >= 8 && password.length() <= 16)
                && !password.contains(" ")
                && !password.contains("\"")
                && !password.contains("\'");
    }

    public boolean validateAuthInput(String login, String password) {
        boolean vl = validateLogin(login);
        boolean vp = validatePassword(password);
        if (!vl) {
            System.out.println("\nОшибка: логин должен содержать от 3 до 15 символов без пробелов и кавычек");
        }
        if (!vp) {
            System.out.println("\nОшибка: пароль должен содержать от 8 до 16 символов без пробелов и кавычек");
        }
        return vl && vp;
    }
}
