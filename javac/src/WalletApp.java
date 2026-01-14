import Models.Operation;
import Models.OperationType;
import Services.*;
import Utils.*;

public class WalletApp {

    private static UserManager userM;
    private static WalletManager walletM;
    private static Authorization auth;
    private static boolean running;

    public static void main() {
        userM = new UserManager();
        userM.loadUsers();
        walletM = new WalletManager();
        walletM.loadWallets();
        auth = new Authorization(userM);
        running = true;

        System.out.println("\n=== УПРАВЛЕНИЕ ЛИЧНЫМИ ФИНАНСАМИ ===");

        while (running) {
            if (userM.getActiveUser() == null) {
                while (userM.getActiveUser() == null) {
                    printAuthMenu();
                }
            }
            if (walletM.getActiveWallet() == null) {
                walletM.setActiveWallet(userM.getActiveUser().getWallet());
            }
            printMainMenu();
        }
    }

    private static void printAuthMenu() {
        System.out.println("\n=== АВТОРИЗАЦИЯ ===");
        System.out.println("1. Создать пользователя");
        System.out.println("2. Войти под пользователем");
        System.out.println("0. Закрыть приложение");

        int option = Input.readInt("\nВыберите действие (1-3): ");

        switch(option) {
            case 1:
                auth.register(Input.readString("\nПридумайте логин: "),
                        Input.readString("Придумайте пароль: "));
                break;
            case 2:
                auth.login(Input.readString("\nВведите логин: "),
                        Input.readString("Введите пароль: "));
                break;
            case 0:
                userM.saveUsers();
                walletM.saveWallets();
                running = false;
                System.exit(0);
                break;
            default:
                System.out.println("\nНеверный выбор");
        }
    }

    private static void printMainMenu() {
        System.out.println("\n=== УПРАВЛЕНИЕ КОШЕЛЬКОМ ===");
        System.out.println("1. Общий баланс");
        System.out.println("2. Записать операцию");
        System.out.println("3. История операций");
        System.out.println("4. Доходы по категориям");
        System.out.println("5. Расходы по категориям");
        System.out.println("6. Баланс по выбранной категории");
        System.out.println("7. Добавить категорию");
        System.out.println("8. Настроить лимит на расходы");
        System.out.println("0. Выход");

        int option = Input.readInt("\nВыберите действие (1-8): ");
        String name;

        switch(option) {
            case 1:
                walletM.printTotalBalance();
                break;
            case 2:
                boolean correctOption = true;
                option = Input.readInt("\nВыберите тип операции (доходы (1) или расходы (2)): ");
                switch (option) {
                    case 1:
                        walletM.printCategoriesNames(OperationType.INCOME);
                        break;
                    case 2:
                        walletM.printCategoriesNames(OperationType.EXPENSE);
                        break;
                    default:
                        System.out.println("\nНеверный выбор");
                        correctOption = false;
                        break;
                }
                if (!correctOption) break;
                name = Input.readString("\nВыберите и введите имя категории (чтобы добавить без категории, отправьте пустое поле): ");
                double amount = Input.readInt("\nВведите сумму (положительное число): ");
                switch (option) {
                    case 1:
                        walletM.addOperation(name, new Operation(name, amount, OperationType.INCOME));
                        break;
                    case 2:
                        walletM.addOperation(name, new Operation(name, amount, OperationType.EXPENSE));
                        break;
                    default:
                        System.out.println("\nНеверный выбор");
                        break;
                }
                break;
            case 3:
                walletM.printOperationsHistory();
                break;
            case 4:
                walletM.printCategoriesBalance(OperationType.INCOME);
                break;
            case 5:
                walletM.printCategoriesBalance(OperationType.EXPENSE);
                break;
            case 6:
                System.out.println("\n=== ВСЕ КАТЕГОРИИ ===");
                walletM.printCategoriesNames(OperationType.INCOME);
                walletM.printCategoriesNames(OperationType.EXPENSE);
                walletM.printCategoryBalance(Input.readString("\nВведите имя категории: "));
                break;
            case 7:
                option = Input.readInt("\nВыберите тип категории (доходы (1) или расходы (2)): ");
                name = Input.readString("Придумайте имя категории: ");
                switch (option) {
                    case 1:
                        walletM.addCategory(name, OperationType.INCOME);
                        break;
                    case 2:
                        walletM.addCategory(name, OperationType.EXPENSE);
                        break;
                    default:
                        System.out.println("\nНеверный выбор");
                        break;
                }
                break;
            case 8:
                System.out.println("\n1. Создать лимит для категории");
                System.out.println("2. Изменить лимит");
                System.out.println("3. Удалить лимит");
                option = Input.readInt("\nВыберите действие (1-3): ");
                switch (option) {
                    case 1:
                        walletM.printCategoriesNames(OperationType.EXPENSE);
                        walletM.printBudgetNames();
                        walletM.createBudget(Input.readString("\nВыберите и введите имя категории: "),
                                Input.readInt("Введите лимит (положительное число): "));
                        break;
                    case 2:
                        walletM.printBudgetNames();
                        walletM.setBudgetLimit(Input.readString("\nВыберите и введите имя категории: "),
                                Input.readInt("Введите лимит (положительное число): "));
                        break;
                    case 3:
                        walletM.printBudgetNames();
                        walletM.deleteBudget(Input.readString("\nВыберите и введите имя категории: "));
                        break;
                    default:
                        System.out.println("\nНеверный выбор");
                        break;
                }
                break;
            case 0:
                walletM.removeActiveWallet();
                userM.removeActiveUser();
                break;
            default:
                System.out.println("\nНеверный выбор");
                break;
        }
    }
}
