package Services;

import Models.*;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.HashMap;
import java.util.Map;

import static Models.Wallet.BASE_EXPENSE;
import static Models.Wallet.BASE_INCOME;

public class WalletManager {

    private Map<String, Wallet> wallets;
    private Wallet activeWallet;

    public WalletManager() {
        this.wallets = new HashMap<>();
        this.wallets.put("test", new Wallet("test"));
        this.activeWallet = null;
    }

    public Map<String, Wallet> getWallets() { return wallets; }

    public Wallet getWallet(String login) { return wallets.get(login); }

    public void addWallet(String login, Wallet wallet) { this.wallets.put(login, wallet); }

    public Wallet getActiveWallet() {
        return activeWallet;
    }

    public void setActiveWallet(Wallet activeWallet) {
        this.activeWallet = activeWallet;
        if (wallets.containsKey(activeWallet.getOwner())) {
            wallets.put(activeWallet.getOwner(), activeWallet);
        }
    }

    public void removeActiveWallet() {
        this.activeWallet = null;
    }

    public void loadWallets() {
        wallets = FileManager.loadWalletsData();
    }

    public void saveWallets() {
        FileManager.saveWalletsData(wallets);
    }

    public boolean checkCategoryName(String name) {
        return activeWallet.getCategories().contains(name);
    }

    public boolean checkCategoryByNameAndType(String name, OperationType type) {
        if (checkCategoryName(name)) {
            Map<String, Category> cats = getCategoriesByType(type);
            return cats.containsKey(name);
        }
        return false;
    }

    public Category getCategoryByNameAndType(String name, OperationType type) {
        if (checkCategoryName(name)) {
            Map<String, Category> cats = getCategoriesByType(type);
            return cats.get(name);
        }
        return null;
    }

    public Map<String, Category> getCategoriesByType(OperationType type) {
        Map<String, Category> cats = switch (type) {
            case INCOME -> activeWallet.getIncomes();
            case EXPENSE -> activeWallet.getExpenses();
        };
        return cats;
    }

    public void addCategory(String name, OperationType type) {
        if (validateInputName(name)) {
            if (!checkCategoryByNameAndType(name, type)) {
                activeWallet.addCategory(name);
                switch (type) {
                    case INCOME:
                        activeWallet.addIncome(name);
                        System.out.println("\nДобавлена категория доходов: " + name);
                        break;
                    case EXPENSE:
                        activeWallet.addExpense(name);
                        System.out.println("\nДобавлена категория расходов: " + name);
                        break;
                }
            } else {
                System.out.println("\nКатегория с таким именем уже существует");
            }
        } else {
            System.out.println("\nОшибка: имя категории должно содержать от 1 до 15 символов без кавычек");
        }
    }

    public boolean validateInputName(String name) {
        return name != null
                && (name.length() >= 1 && name.length() <= 15)
                && !name.contains("\"")
                && !name.contains("\'");
    }

    public void printOperationsHistory() {
        System.out.println("\n=== ИСТОРИЙ ОПЕРАЦИЙ ===");
        for (Operation operation : activeWallet.getOperations()) {
            System.out.print(operation.getDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")) + " ");
            switch (operation.getType()) {
                case INCOME:
                    System.out.println("+ " + operation.getAmount() + " (" + operation.getName() + ")");
                    break;
                case EXPENSE:
                    System.out.println("- " + operation.getAmount() + " (" + operation.getName() + ")");
                    break;
            }
        }
    }

    public void addOperation(String name, Operation operation) {
        Category cat = null;
        OperationType type = operation.getType();
        double amount = operation.getAmount();
        amount = Math.abs(amount);
        boolean uncategorized = name.isBlank();
        if (uncategorized) {
            if (type == OperationType.INCOME) {
                cat = getCategoryByNameAndType(BASE_INCOME, type);
                operation.setName(BASE_INCOME);
            } else {
                cat = getCategoryByNameAndType(BASE_EXPENSE, type);
                operation.setName(BASE_EXPENSE);
            }
            activeWallet.addOperation(operation);
            System.out.println("\n=== ОПЕРАЦИЯ УСПЕШНО ЗАПИСАНА ===");
            addToWalletBalance(cat, type, amount);
        } else if (checkCategoryName(name)) {
            cat = getCategoryByNameAndType(name, type);
            activeWallet.addOperation(operation);
            System.out.println("\n=== ОПЕРАЦИЯ УСПЕШНО ЗАПИСАНА ===");
            addToWalletBalance(cat, type, amount);
        } else {
            System.out.println("\nТакой категории не существует (операция не записана)");
        }
    }

    public void addToWalletBalance(Category category, OperationType type, double amount) {
        double newCatBalance = 0.0f;
        switch (type) {
            case INCOME:
                newCatBalance = category.getBalance() + amount;
                category.setBalance(newCatBalance);
                System.out.println("Новый баланс по категории " + category.getName() + ": " + category.getBalance());
                activeWallet.setAllIncome(activeWallet.getAllIncome() + amount);
                activeWallet.setBalance(activeWallet.getBalance() + amount);
                if (activeWallet.getBalance() < 0.0f) {
                    System.out.println("ВНИМАНИЕ! Расходы превысили доходы!");
                }
                System.out.println("Общий баланс кошелька: " + activeWallet.getBalance());
                break;
            case EXPENSE:
                newCatBalance = category.getBalance() + amount;
                category.setBalance(newCatBalance);
                System.out.println("Новый баланс по категории " + category.getName() + ": " + category.getBalance());
                activeWallet.setAllExpenses(activeWallet.getAllExpenses() + amount);
                activeWallet.setBalance(activeWallet.getBalance() - amount);
                if (activeWallet.getBalance() < 0.0f) {
                    System.out.println("ВНИМАНИЕ! Расходы превысили доходы!");
                }
                System.out.println("Общий баланс кошелька: " + activeWallet.getBalance());
                if (checkBudget(category.getName())) {
                    if (updateBudgetExcess(category.getName())) {
                        System.out.println("ВНИМАНИЕ! Лимит категории превышен на " + activeWallet.getBudgets().get(category.getName()).getExcess() + "!");
                    };
                    printCategoryBalance(category.getName());
                }
                break;
        }
    }

    public void printCategoriesNames(OperationType type) {
        String header = "";
        Map<String, Category> cats = new HashMap<>();
        switch (type) {
            case INCOME:
                cats = activeWallet.getIncomes();
                header = "\nКатегории доходов: ";
                break;
            case EXPENSE:
                cats = activeWallet.getExpenses();
                header = "\nКатегории расходов: ";
                break;
        }
        ;
        System.out.print(header);
        int numCats = cats.size();
        int i = 0;
        String separator = ", ";
        for (Map.Entry<String, Category> entry : cats.entrySet()) {
            if (i == numCats - 1) {
                separator = "";
            }
            System.out.print(entry.getValue().getName() + separator);
            i++;
        }
        System.out.println();
    }

    public void printCategoryBalance(String name) {
        if (checkCategoryName(name)) {
            if (checkCategoryByNameAndType(name, OperationType.INCOME)) {
                System.out.println(name + ": " + activeWallet.getIncomes().get(name).getBalance());
            } else {
                String limit;
                if (activeWallet.getBudgets().containsKey(name)) {
                    limit = " / " + activeWallet.getBudgets().get(name).getLimit();
                } else {
                    limit = "";
                }
                System.out.println(name + ": " + activeWallet.getExpenses().get(name).getBalance() + limit);
            }
        } else {
            System.out.println("\nТакой категории не существует");
        }
    }

    public void printCategoriesBalance(OperationType type) {
        String header = "";
        Map<String, Category> cats = new HashMap<>();
        switch (type) {
            case INCOME:
                cats = activeWallet.getIncomes();
                header = "\n=== КАТЕГОРИИ ДОХОДОВ ===";
                break;
            case EXPENSE:
                cats = activeWallet.getExpenses();
                header = "\n=== КАТЕГОРИИ РАСХОДОВ ===";
                break;
        }
        System.out.println(header);
        for (String name : cats.keySet()) {
            printCategoryBalance(name);
        }
    }

    public void printTotalBalance() {
        System.out.println("\n=== БАЛАНС КОШЕЛЬКА ===");
        System.out.println("Все доходы = " + activeWallet.getAllIncome());
        System.out.println("Все расходы = " + activeWallet.getAllExpenses());
        System.out.println("Общий баланс = " + activeWallet.getBalance());
    }

    public boolean checkBudget(String name) {
        return activeWallet.getBudgets().containsKey(name);
    }

    public void createBudget(String name, double limit) {
        if (!checkBudget(name)) {
            if (checkCategoryByNameAndType(name, OperationType.EXPENSE)) {
                activeWallet.addBudget(name);
                setBudgetLimit(name, limit);
            }
        } else {
            System.out.println("\nЛимит для этой категории уже установлен");
        }
    }

    public void setBudgetLimit(String name, double limit) {
        if (checkBudget(name)) {
            double newLimit = Math.abs(limit);
            Budget budget = activeWallet.getBudgets().get(name);
            budget.setLimit(newLimit);
            System.out.println("\n=== ЛИМИТ УСПЕШНО УСТАНОВЛЕН ===");
            if (updateBudgetExcess(name)) {
                System.out.println("ВНИМАНИЕ! Лимит категории превышен на " + budget.getExcess() + "!");
            }
            printCategoryBalance(name);
        } else {
            System.out.println("\nТакой категории не существует");
        }
    }

    private boolean updateBudgetExcess(String name) {
        Category budgetCat = getCategoryByNameAndType(name, OperationType.EXPENSE);
        Budget budget = activeWallet.getBudgets().get(name);
        double limit = activeWallet.getBudgets().get(name).getLimit();
        if (budgetCat.getBalance() > limit) {
            budget.setExcess(budgetCat.getBalance() - limit);
            budget.setIsExceeded(true);
            return true;
        } else {
            budget.setExcess(0.0f);
            budget.setIsExceeded(false);
            return false;
        }
    }

    public void deleteBudget(String name) {
        if (checkBudget(name)) {
            activeWallet.getBudgets().remove(name);
            System.out.println("\n=== ЛИМИТ УСПЕШНО УДАЛЕН ===");
        } else {
            System.out.println("\nДля этой категории не существует лимита");
        }
    }

    public void printBudgetNames() {
        int numCats = activeWallet.getBudgets().size();
        int i = 0;
        String separator = ", ";
        System.out.print("\nКатегории с установленными лимитами: ");
        for (Map.Entry<String, Budget> entry : activeWallet.getBudgets().entrySet()) {
            if (i == numCats - 1) {
                separator = "";
            }
            System.out.print(entry.getValue().getName() + ": " + entry.getValue().getLimit() + separator);
            i++;
        }
        System.out.println();
    }
}