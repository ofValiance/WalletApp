package Services;

import Models.User;
import Models.Wallet;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class FileManager {

    private static final String DATA_DIR = "data/";

    static {
        new File(DATA_DIR).mkdirs();
    }

    public static void saveUsersData(Map<String, User> users) {
        String filename = DATA_DIR + "Users.ser";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(users);
            System.out.println("\nПользовательские данные сохранены");
        } catch (IOException e) {
            System.out.println("\nОшибка при сохранении данных пользователей: " + e.getMessage());
        }
    }

    public static Map<String, User> loadUsersData() {
        String filename = DATA_DIR + "Users.ser";
        Map<String, User> users = new HashMap<>();
        File file = new File(filename);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
                users = (Map<String, User>) ois.readObject();
                System.out.println("\nПользовательские данные загружены");
                return users;
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("\nОшибка при загрузке пользовательских данных: " + e.getMessage());
                return users;
            }
        }
        return users;
    }

    public static void saveWalletsData(Map<String, Wallet> wallets) {
        String filename = DATA_DIR + "Wallets.ser";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(wallets);
            System.out.println("\nДанные кошельков сохранены");
        } catch (IOException e) {
            System.out.println("\nОшибка при сохранении данных кошельков: " + e.getMessage());
        }
    }

    public static Map<String, Wallet> loadWalletsData() {
        String filename = DATA_DIR + "Users.ser";
        Map<String, Wallet> wallets = new HashMap<>();
        File file = new File(filename);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
                wallets = (Map<String, Wallet>) ois.readObject();
                System.out.println("\nДанные кошельков загружены");
                return wallets;
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("\nОшибка при загрузке данных кошельков: " + e.getMessage());
                return wallets;
            }
        }
        return wallets;
    }
}
