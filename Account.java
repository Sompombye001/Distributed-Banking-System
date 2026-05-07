import java.util.concurrent.locks.ReentrantLock;

public class Account {
    int id;
    String name;
    double balance;
    ReentrantLock lock = new ReentrantLock();

    public Account(int id, String name, double balance) {
        this.id = id;
        this.name = name;
        this.balance = balance;
    }
}