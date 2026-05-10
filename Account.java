import java.util.concurrent.locks.ReentrantLock;

public class Account {

    // =========================
    // ACCOUNT DETAILS
    // =========================
    int id;
    String name;
    double balance;

    // =========================
    // ACCOUNT LOCK
    // Used for thread safety
    // =========================
    ReentrantLock lock = new ReentrantLock();

    // =========================
    // CONSTRUCTOR
    // =========================
    public Account(
            int id,
            String name,
            double balance) {

        this.id = id;
        this.name = name;
        this.balance = balance;
    }

    // =========================
    // GET ACCOUNT ID
    // =========================
    public int getId() {

        return id;
    }

    // =========================
    // GET ACCOUNT NAME
    // =========================
    public String getName() {

        return name;
    }

    // =========================
    // GET BALANCE
    // =========================
    public double getBalance() {

        return balance;
    }

    // =========================
    // SET BALANCE
    // =========================
    public void setBalance(double balance) {

        this.balance = balance;
    }

    // =========================
    // STRING REPRESENTATION
    // =========================
    @Override
    public String toString() {

        return "Account{"
                + "id=" + id
                + ", name='" + name + '\''
                + ", balance=" + balance
                + '}';
    }
}