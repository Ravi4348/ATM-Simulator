import java.util.*;


class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String msg) {
        super(msg);
    }
}

class Account {
    private final long accountNumber;
    private String holderName;
    private String pin; // keep as String for leading zeros
    private double balance;
    private final LinkedList<String> transactions; // recent transaction logs (most recent at front)
    private static final int MAX_TRANSACTIONS = 10; // keep last 10 transactions

    public Account(long accountNumber, String holderName, String pin, double initialBalance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.pin = pin;
        this.balance = initialBalance;
        this.transactions = new LinkedList<>();
        logTransaction(String.format("Account created with balance: %.2f", initialBalance));
    }

    // Encapsulation: only public getters/setters we want to expose
    public long getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public boolean checkPin(String attempt) {
        return this.pin.equals(attempt);
    }

    public void changePin(String oldPin, String newPin) throws SecurityException {
        if (!checkPin(oldPin)) throw new SecurityException("Old PIN does not match.");
        this.pin = newPin;
        logTransaction("PIN changed");
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive.");
        balance += amount;
        logTransaction(String.format("Deposit: +%.2f; New Balance: %.2f", amount, balance));
    }

    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal must be positive.");
        if (amount > balance) throw new InsufficientFundsException("Insufficient funds.");
        balance -= amount;
        logTransaction(String.format("Withdraw: -%.2f; New Balance: %.2f", amount, balance));
    }

    private void logTransaction(String note) {
        transactions.addFirst(String.format("%s | %s", new Date(), note));
        if (transactions.size() > MAX_TRANSACTIONS) transactions.removeLast();
    }

    public List<String> getMiniStatement(int n) {
        int limit = Math.min(n, transactions.size());
        return Collections.unmodifiableList(transactions.subList(0, limit));
    }

    // For admin/testing: pretty print account summary (not exposing PIN)
    public String summary() {
        return String.format("Acc: %d | Name: %s | Bal: %.2f", accountNumber, holderName, balance);
    }
}

public class ATMSimulator {
    private final Map<Long, Account> accounts = new HashMap<>();
    private final Scanner sc = new Scanner(System.in);

    public ATMSimulator() {
        seedSampleAccounts();
    }

    private void seedSampleAccounts() {
        // Pre-create some accounts so you can test quickly
        accounts.put(1001001L, new Account(1001001L, "Ravi Teja", "1234", 70000.00));
        accounts.put(1001002L, new Account(1001002L, "Anita Sharma", "4321", 15000.50));
        accounts.put(1001003L, new Account(1001003L, "John Doe", "0000", 250.75));
    }

    public void start() {
        System.out.println("=== Welcome to Simple ATM Simulator ===");
        boolean running = true;
        while (running) {
            System.out.println("\n1) Login\n2) Exit");
            System.out.print("Choose an option: ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1":
                    loginFlow();
                    break;
                case "2":
                    System.out.println("Thank you for using the ATM. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void loginFlow() {
        try {
            System.out.print("Enter account number: ");
            String accInput = sc.nextLine().trim();
            long accNo = Long.parseLong(accInput);
            Account acc = accounts.get(accNo);
            if (acc == null) {
                System.out.println("Account not found.");
                return;
            }
            System.out.print("Enter PIN: ");
            String pin = sc.nextLine().trim();
            if (!acc.checkPin(pin)) {
                System.out.println("Incorrect PIN.");
                return;
            }
            System.out.println("Login successful. Hello, " + acc.getHolderName() + "!");
            userMenu(acc);
        } catch (NumberFormatException nfe) {
            System.out.println("Invalid account number format.");
        }
    }

    private void userMenu(Account acc) {
        boolean session = true;
        while (session) {
            System.out.println("\n--- ATM Menu ---");
            System.out.println("1) Check Balance");
            System.out.println("2) Deposit");
            System.out.println("3) Withdraw");
            System.out.println("4) Mini-Statement");
            System.out.println("5) Change PIN");
            System.out.println("6) Logout");
            System.out.print("Choose an option: ");
            String opt = sc.nextLine().trim();
            try {
                switch (opt) {
                    case "1":
                        System.out.printf("Current Balance: %.2f%n", acc.getBalance());
                        break;
                    case "2":
                        handleDeposit(acc);
                        break;
                    case "3":
                        handleWithdraw(acc);
                        break;
                    case "4":
                        printMiniStatement(acc, 5);
                        break;
                    case "5":
                        handleChangePin(acc);
                        break;
                    case "6":
                        System.out.println("Logging out...");
                        session = false;
                        break;
                    default:
                        System.out.println("Invalid option. Try again.");
                }
            } catch (InsufficientFundsException ife) {
                System.out.println("Error: " + ife.getMessage());
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    private void handleDeposit(Account acc) {
        System.out.print("Enter amount to deposit: ");
        String amtStr = sc.nextLine().trim();
        try {
            double amt = Double.parseDouble(amtStr);
            acc.deposit(amt);
            System.out.printf("Deposited %.2f successfully.%n", amt);
        } catch (NumberFormatException nfe) {
            System.out.println("Invalid amount format.");
        } catch (IllegalArgumentException iae) {
            System.out.println("Error: " + iae.getMessage());
        }
    }

    private void handleWithdraw(Account acc) throws InsufficientFundsException {
        System.out.print("Enter amount to withdraw: ");
        String amtStr = sc.nextLine().trim();
        try {
            double amt = Double.parseDouble(amtStr);
            acc.withdraw(amt);
            System.out.printf("Withdrawn %.2f successfully.%n", amt);
        } catch (NumberFormatException nfe) {
            System.out.println("Invalid amount format.");
        }
    }

    private void printMiniStatement(Account acc, int lines) {
        List<String> ms = acc.getMiniStatement(lines);
        System.out.println("\n--- Mini-Statement (most recent first) ---");
        if (ms.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (String s : ms) {
            System.out.println(s);
        }
    }

    private void handleChangePin(Account acc) {
        System.out.print("Enter old PIN: ");
        String oldPin = sc.nextLine().trim();
        System.out.print("Enter new PIN (4 digits recommended): ");
        String newPin = sc.nextLine().trim();
        try {
            acc.changePin(oldPin, newPin);
            System.out.println("PIN changed successfully.");
        } catch (SecurityException se) {
            System.out.println("Error: " + se.getMessage());
        }
    }

    // Main: start ATM
    public static void main(String[] args) {
        ATMSimulator atm = new ATMSimulator();
        atm.start();
    }
}
