package Models;

import Models.Wallet;
import java.io.Serializable;

public class User implements Serializable {

    private String login;
    private String password;
    private final Wallet wallet;

    public User(String login, String password) {
        this.login = login;
        this.password = password;
        this.wallet = new Wallet(this.login);
    }

    public String getLogin() { return login; }

    public void setLogin(String login) { this.login = login; }

    public String getPassword() { return password; }

    public void setPassword(String password) { this.password = password; }

    public Wallet getWallet() { return wallet; }
}
