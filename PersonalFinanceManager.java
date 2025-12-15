import java.io.*;
import java.util.*;

class OverBudgetException extends Exception {
    public OverBudgetException(String msg) {
        super(msg);
    }
}

class InvalidCurrencyException extends Exception {
    public InvalidCurrencyException(String msg) {
        super(msg);
    }
}

abstract class Transaction {
    protected String date;
    protected String category;
    protected double amount;

    public Transaction(String date, String category, double amount) {
        this.date = date;
        this.category = category;
        this.amount = amount;
    }

    public String getDate() { return date; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }

    public abstract String getType();
}

class Income extends Transaction {
    public Income(String date, String category, double amount) {
        super(date, category, amount);
    }

    public String getType() {
        return "INCOME";
    }
}

class Expense extends Transaction {
    public Expense(String date, String category, double amount) {
        super(date, category, amount);
    }

    public String getType() {
        return "EXPENSE";
    }
}

public class PersonalFinanceManager {

    private static final String FILE = "transactions.csv";

    private List<Transaction> transactions = new ArrayList<>();
    private Map<String, Double> budgetMap = new HashMap<>();

    public PersonalFinanceManager() {
        loadTransactions();
    }

    private void loadTransactions() {
        File file = new File(FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                String type = p[0];
                String date = p[1];
                String cat = p[2];
                double amt = Double.parseDouble(p[3]);

                if (type.equals("INCOME"))
                    transactions.add(new Income(date, cat, amt));
                else
                    transactions.add(new Expense(date, cat, amt));
            }
        } catch (Exception e) {
            System.out.println("Error loading data.");
        }
    }

    private void saveTransaction(Transaction t) {
        try (FileWriter fw = new FileWriter(FILE, true)) {
            fw.write(t.getType() + "," + t.getDate() + "," +
                     t.getCategory() + "," + t.getAmount() + "\n");
        } catch (Exception e) {
            System.out.println("Error saving transaction.");
        }
    }

    public void addTransaction(boolean income, String date, String cat, double amt)
            throws InvalidCurrencyException, OverBudgetException {

        if (amt < 0)
            throw new InvalidCurrencyException("Amount cannot be negative");

        Transaction t = income ?
                new Income(date, cat, amt) :
                new Expense(date, cat, amt);

        transactions.add(t);
        saveTransaction(t);

        if (!income && budgetMap.containsKey(cat)) {
            double spent = totalByCategory(cat);
            if (spent > budgetMap.get(cat))
                throw new OverBudgetException("Budget exceeded for " + cat);
        }

        System.out.println("Transaction added successfully.");
    }

    public double totalIncome() {
        return transactions.stream()
                .filter(t -> t instanceof Income)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double totalExpense() {
        return transactions.stream()
                .filter(t -> t instanceof Expense)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double savingsRatio() {
        double income = totalIncome();
        if (income == 0) return 0;
        return (income - totalExpense()) / income;
    }

    public double totalByCategory(String cat) {
        return transactions.stream()
                .filter(t -> t.getCategory().equalsIgnoreCase(cat))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public void startCLI() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== PERSONAL FINANCE MANAGER ===");
            System.out.println("1. Add Income");
            System.out.println("2. Add Expense");
            System.out.println("3. View Transactions");
            System.out.println("4. Monthly Summary");
            System.out.println("5. Set Budget");
            System.out.println("6. Search by Category");
            System.out.println("0. Exit");
            System.out.print("Choose option: ");

            int ch = sc.nextInt();
            sc.nextLine();

            try {
                if (ch == 1 || ch == 2) {
                    System.out.print("Date (YYYY-MM-DD): ");
                    String date = sc.nextLine();
                    System.out.print("Category: ");
                    String cat = sc.nextLine();
                    System.out.print("Amount: ");
                    double amt = sc.nextDouble();

                    addTransaction(ch == 1, date, cat, amt);
                }
                else if (ch == 3) {
                    transactions.forEach(t ->
                            System.out.println(t.getType() + " | " +
                                    t.getDate() + " | " +
                                    t.getCategory() + " | " +
                                    t.getAmount()));
                }
                else if (ch == 4) {
                    System.out.println("Total Income  : " + totalIncome());
                    System.out.println("Total Expense : " + totalExpense());
                    System.out.println("Savings Ratio : " + savingsRatio());
                }
                else if (ch == 5) {
                    System.out.print("Category: ");
                    String cat = sc.nextLine();
                    System.out.print("Budget Amount: ");
                    double b = sc.nextDouble();
                    budgetMap.put(cat, b);
                    System.out.println("Budget set.");
                }
                else if (ch == 6) {
                    System.out.print("Category: ");
                    String cat = sc.nextLine();
                    System.out.println("Total Spent: " + totalByCategory(cat));
                }
                else if (ch == 0) {
                    System.out.println("Thank you!");
                    break;
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        sc.close();
    }

    public static void main(String[] args) {
        new PersonalFinanceManager().startCLI();
    }
}