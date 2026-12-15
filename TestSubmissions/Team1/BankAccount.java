public class BankAccount {
    private double balance;
    private String owner;
    private int transactions;

    public BankAccount(String owner, double initial) {
        this.owner = owner;
        this.balance = initial;
        this.transactions = 0;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit");
            return;
        }
        balance += amount;
        transactions++;
    }

    public boolean withdraw(double amount) {
        if (amount > balance) {
            System.out.println("Insufficient funds");
            return false;
        }
        balance -= amount;
        transactions++;
        return true;
    }

    public double getBalance() {
        return balance;
    }

    public static void main(String[] args) {
        BankAccount acc = new BankAccount("Ali", 500);
        acc.deposit(250);
        acc.withdraw(100);
        acc.withdraw(5000);
        System.out.println(acc.owner + " has " + acc.getBalance());
    }
}
