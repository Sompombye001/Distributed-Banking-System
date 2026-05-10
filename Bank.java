import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class Bank {

    private final Map<Integer, Account> accounts = new HashMap<>();

    // =========================
    // CREATE ACCOUNT
    // =========================
    public synchronized String createAccount(
            int id,
            String name,
            double balance) {

        if (accounts.containsKey(id)) {
            return "Account already exists";
        }

        accounts.put(id, new Account(id, name, balance));

        return "Account created successfully";
    }

    // =========================
    // DEPOSIT
    // =========================
    public String deposit(int id, double amount) {

        Account acc = accounts.get(id);

        if (acc == null) {
            return "Account not found";
        }

        acc.lock.lock();

        try {

            acc.balance += amount;

            return "Deposit successful. Balance: " + acc.balance;

        } finally {

            acc.lock.unlock();
        }
    }

    // =========================
    // WITHDRAW
    // =========================
    public String withdraw(int id, double amount) {

        Account acc = accounts.get(id);

        if (acc == null) {
            return "Account not found";
        }

        acc.lock.lock();

        try {

            if (acc.balance < amount) {
                return "Insufficient funds";
            }

            acc.balance -= amount;

            return "Withdraw successful. Balance: " + acc.balance;

        } finally {

            acc.lock.unlock();
        }
    }

    // =========================
    // LOCAL TRANSFER
    // =========================
    public String transfer(
            int from,
            int to,
            double amount) {

        Account sender = accounts.get(from);
        Account receiver = accounts.get(to);

        if (sender == null || receiver == null) {
            return "Account not found";
        }

        // Deadlock prevention using lock ordering
        Account first = (from < to) ? sender : receiver;
        Account second = (from < to) ? receiver : sender;

        boolean firstLocked = false;
        boolean secondLocked = false;

        try {

            // Deadlock timeout handling
            firstLocked = first.lock.tryLock(5, TimeUnit.SECONDS);

            if (!firstLocked) {
                return "Transaction timeout";
            }

            secondLocked = second.lock.tryLock(5, TimeUnit.SECONDS);

            if (!secondLocked) {
                return "Transaction timeout";
            }

            // Transaction consistency
            if (sender.balance < amount) {
                return "Insufficient funds";
            }

            // Commit transaction
            sender.balance -= amount;
            receiver.balance += amount;

            return "Transfer successful";

        } catch (InterruptedException e) {

            return "Transaction interrupted";

        } finally {

            if (secondLocked) {
                second.lock.unlock();
            }

            if (firstLocked) {
                first.lock.unlock();
            }
        }
    }

    // =========================
    // CHECK BALANCE
    // =========================
    public String checkBalance(int id) {

        Account acc = accounts.get(id);

        if (acc == null) {
            return "Account not found";
        }

        return "Balance: " + acc.balance;
    }

    // =========================
    // TWO-PHASE COMMIT
    // DISTRIBUTED TRANSFER
    // =========================
    public String remoteTransfer(
            int fromAccount,
            int toAccount,
            double amount,
            String remoteHost,
            int remotePort) {

        Account sender = accounts.get(fromAccount);

        if (sender == null) {
            return "Source account not found";
        }

        sender.lock.lock();

        try {

            // =========================
            // PREPARE PHASE
            // =========================

            if (sender.balance < amount) {
                return "Insufficient funds";
            }

            String prepareResponse =
                    ServerCommunicator.sendMessage(

                            remoteHost,
                            remotePort,

                            "PREPARE "
                                    + toAccount + " "
                                    + amount
                    );

            if (!prepareResponse.equals("READY")) {

                return "Transaction aborted during PREPARE";
            }

            // =========================
            // LOCAL WITHDRAW
            // =========================

            sender.balance -= amount;

            // =========================
            // COMMIT PHASE
            // =========================

            String commitResponse =
                    ServerCommunicator.sendMessage(

                            remoteHost,
                            remotePort,

                            "COMMIT "
                                    + toAccount + " "
                                    + amount
                    );

            // =========================
            // ROLLBACK IF FAILURE
            // =========================

            if (!commitResponse.equals("COMMIT_OK")) {

                sender.balance += amount;

                return "Transaction rolled back";
            }

            return "Distributed transfer successful";

        } finally {

            sender.lock.unlock();
        }
    }

    // =========================
    // PREPARE TRANSACTION
    // =========================
    public String prepareTransaction(
            int accountId,
            double amount) {

        Account acc = accounts.get(accountId);

        if (acc == null) {
            return "ABORT";
        }

        return "READY";
    }

    // =========================
    // COMMIT TRANSACTION
    // =========================
    public String commitTransaction(
            int accountId,
            double amount) {

        return deposit(accountId, amount)
                .contains("successful")
                ? "COMMIT_OK"
                : "COMMIT_FAILED";
    }

    // =========================
    // ROLLBACK TRANSACTION
    // =========================
    public String rollbackTransaction(
            int fromAccount,
            double amount) {

        deposit(fromAccount, amount);

        return "ROLLBACK_SUCCESS";
    }
}