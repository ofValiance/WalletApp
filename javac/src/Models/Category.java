package Models;

import java.io.Serializable;

public class Category implements Serializable {

    private String name;
    private double balance;

    public Category(String name) {
        this.name = name;
        this.balance = 0.0f;
    }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public double getBalance() { return balance; }

    public void setBalance(double balance) { this.balance = balance; }
}
