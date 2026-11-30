
import java.util.ArrayList;

public class Bank {
    private ArrayList<Account> accounts = new ArrayList<>();

    public Bank() {
        accounts.add(new Account(1001, "Aditya", 1234, 25000));
        accounts.add(new Account(1002, "Rahul", 4321, 15000));
    }

    public Account authenticate(int id, int pin) {
        for (Account account : accounts) {
            if (account.getAccountId() == id
                    && account.verifyPin(pin)) {
                return account;
            }
        }
        return null;
    }

    public Account findAccount(int id) {
        for (Account account : accounts) {
            if (account.getAccountId() == id) {
                return account;
            }
        }
        return null;
    }
}
