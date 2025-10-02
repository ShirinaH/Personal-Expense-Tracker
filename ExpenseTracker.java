import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ExpenseTracker {
    private static List<Expense> expenses = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static final String FILE_NAME = "expenses.txt";

    public static void main(String[] args) {
        loadExpenses(); // Load expenses from the file
        boolean running = true;
        while (running) {
            System.out.println("1. Add Expense  2. View Expenses  3. Monthly Report  4. Exit");
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            switch (choice) {
                case 1:
                    addExpense();
                    break;
                case 2:
                    viewExpenses();
                    break;
                case 3:
                    generateMonthlyReport();
                    break;
                case 4:
                    running = false;
                    saveExpenses(); // Save expenses to the file before exiting
                    break;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }

    // Add new expense
    private static void addExpense() {
        System.out.print("Enter date (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(scanner.nextLine(), DateTimeFormatter.ISO_LOCAL_DATE);
        System.out.print("Enter category: ");
        String category = scanner.nextLine();
        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // consume newline
        System.out.print("Enter description: ");
        String desc = scanner.nextLine();
        expenses.add(new Expense(date, category, amount, desc));
        System.out.println("Expense added!");
    }

    // View all expenses
    private static void viewExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses to display.");
            return;
        }
        for (Expense e : expenses) {
            System.out.println(e);
        }
    }

    // Generate report for a specific month
    private static void generateMonthlyReport() {
        System.out.print("Enter month (YYYY-MM): ");
        String month = scanner.nextLine();
        double total = expenses.stream()
                .filter(e -> e.getDate().toString().startsWith(month))
                .mapToDouble(Expense::getAmount)
                .sum();
        System.out.println("Total expenses for " + month + ": $" + total);
    }

    // Load expenses from the file
    private static void loadExpenses() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                LocalDate date = LocalDate.parse(data[0].trim());
                String category = data[1].trim();
                double amount = Double.parseDouble(data[2].trim().substring(1)); // Remove '$' symbol
                String description = data[3].trim();
                expenses.add(new Expense(date, category, amount, description));
            }
        } catch (IOException e) {
            System.out.println("No previous expenses found, starting fresh.");
        }
    }

    // Save expenses to the file
    private static void saveExpenses() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Expense e : expenses) {
                writer.println(e.getDate() + " | " + e.getCategory() + " | $" + e.getAmount() + " | " + e.getDescription());
            }
        } catch (IOException e) {
            System.out.println("Error saving expenses.");
        }
    }
}
