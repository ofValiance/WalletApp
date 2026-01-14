package Models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.Serializable;

public class Wallet implements Serializable {

    public static final String BASE_INCOME = "Доходы без категории";
    public static final String BASE_EXPENSE = "Расходы без категории";

    private final String owner;
    private double balance;
    private double allIncome;
    private double allExpenses;
    private List<Operation> operations;
    private List<String> categories;
    private Map<String, Category> incomes;
    private Map<String, Category> expenses;
    private Map<String, Budget> budgets;

    public Wallet(String owner) {
        this.owner = owner;
        this.balance = 0.0f;
        this.allIncome = 0.0f;
        this.allExpenses = 0.0f;
        this.operations = new ArrayList<>();
        this.categories = new ArrayList<>();
        this.categories.add(BASE_INCOME);
        this.categories.add(BASE_EXPENSE);
        this.incomes = new HashMap<>();
        this.incomes.put(BASE_INCOME, new Category(BASE_INCOME));
        this.expenses = new HashMap<>();
        this.expenses.put(BASE_EXPENSE, new Category(BASE_EXPENSE));
        this.budgets = new HashMap<>();
    }

    public String getOwner() { return owner; }

    public double getBalance() { return balance; }

    public void setBalance(double balance) { this.balance = balance; }

    public double getAllIncome() { return allIncome; }

    public void setAllIncome(double allIncome) { this.allIncome = allIncome; }

    public double getAllExpenses() { return allExpenses; }

    public void setAllExpenses(double allExpenses) { this.allExpenses = allExpenses; }

    public List<Operation> getOperations() { return operations; }

    public void addOperation(Operation operation) { this.operations.add(operation); }

    public List<String> getCategories() { return categories; }

    public void addCategory(String name) { this.categories.add(name); }

    public Map<String, Category> getIncomes() { return incomes; }

    public void addIncome(String name) { this.incomes.put(name, new Category(name)); }

    public Map<String, Category> getExpenses() { return expenses; }

    public void addExpense(String name) { this.expenses.put(name, new Category(name)); }

    public Map<String, Budget> getBudgets() { return budgets; }

    public void addBudget(String name) { this.budgets.put(name, new Budget(name)); }
}
