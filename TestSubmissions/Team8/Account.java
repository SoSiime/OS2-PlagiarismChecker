/**
 * Simple account class (my own work!)
 */
public class Account {
    private double money;      // current money
    private String name;
    private int ops;

    // constructor
    public Account(String name, double start) {
        this.name = name;
        this.money = start;
        this.ops = 0;
    }

    public double getMoney() {
        return money;
    }

    /* take money out */
    public boolean take(double x) {
        if (x > money) {
            System.out.println("Insufficient funds");
            return false;
        }
        money -= x;
        ops++;
        return true;
    }

    // put money in
    public void put(double x) {
        if (x <= 0) {
            System.out.println("Invalid deposit");
            return;
        }
        money += x;
        ops++;
    }

    public static void main(String[] args) {
        Account a = new Account("Ali", 500);
        a.put(250);
        a.take(100);
        a.take(5000);
        System.out.println(a.name + " has " + a.getMoney());
    }
}
