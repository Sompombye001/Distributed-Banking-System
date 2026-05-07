import java.util.HashMap;
import java.util.Map;

public class Bank {
    private final Map<Integer, Account> accounts = new HashMap<>();

    public synchronized String createAccount(int id, String name, double balance) {
        if (accounts.containsKey(id)) return "Account already exists";
        accounts.put(id, new Account(id, name, balance));
        return "Account created";
    }

    public String deposit(int id, double amount) {
        Account acc = accounts.get(id);
        if (acc == null) return "Account not found";

        acc.lock.lock();
        try {
            acc.balance += amount;
            return "Deposited. Balance: " + acc.balance;
        } finally {
            acc.lock.unlock();
        }
    }

    public String withdraw(int id, double amount) {
        Account acc = accounts.get(id);
        if (acc == null) return "Account not found";

        acc.lock.lock();
        try {
            if (acc.balance < amount) return "Insufficient funds";
            acc.balance -= amount;
            return "Withdrawn. Balance: " + acc.balance;
        } finally {
            acc.lock.unlock();
        }
    }

    public String transfer(int from, int to, double amount) {
        Account a = accounts.get(from);
        Account b = accounts.get(to);

        if (a == null || b == null) return "Account not found";

        Account first = (from < to) ? a : b;
        Account second = (from < to) ? b : a;

        first.lock.lock();
        second.lock.lock();

        try {
            if (a.balance < amount) return "Insufficient funds";
            a.balance -= amount;
            b.balance += amount;
            return "Transfer successful";
        } finally {
            second.lock.unlock();
            first.lock.unlock();
        }
    }

    public String checkBalance(int id) {
        Account acc = accounts.get(id);
        if (acc == null) return "Account not found";
        return "Balance: " + acc.balance;
    }
    public String remoteTransfer1(
        int fromAccount,
        int toAccount,
        double amount,
        String remoteHost,
        int remotePort) {

    
    String withdrawResult = withdraw(fromAccount, amount);

    if (!withdrawResult.contains("successful")) {
        return "Transfer failed: Unable to withdraw";
    }


    String response = ServerCommunicator.sendMessage(
            remoteHost,
            remotePort,
            "REMOTE_DEPOSIT " + toAccount + " " + amount
    );

    
    if (response.equals("SERVER_UNAVAILABLE")) {

        
        deposit(fromAccount, amount);

        return "Transfer failed: Remote server unavailable";
    }

    
    return "Distributed transfer successful";
}
public String remoteTransfer(
    int fromAccount,
    int toAccount,
    double amount,
    String remoteHost,
    int remotePort) {

// Withdraw locally
String withdrawResult = withdraw(fromAccount, amount);

if (!withdrawResult.contains("successful")) {

    return "Transfer failed: Insufficient balance";
}

// Contact remote server
String response = ServerCommunicator.sendMessage(

        remoteHost,
        remotePort,
        "REMOTE_DEPOSIT " + toAccount + " " + amount
);

// Failure handling
if (response.equals("SERVER_UNAVAILABLE")) {

    // rollback
    deposit(fromAccount, amount);

    return "Transfer failed: Remote server unavailable";
}

return "Distributed transfer successful";
}

}