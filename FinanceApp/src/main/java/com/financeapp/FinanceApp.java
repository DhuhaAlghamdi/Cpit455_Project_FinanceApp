package com.financeapp;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
/**
 *
 * @author dhuha
 */
public class FinanceApp {

    public final List<Transaction> transactions = new ArrayList<>();
    public final Map<Category, Double> spendingLimits = new HashMap<>();
    public final Scanner scanner = new Scanner(System.in);


    //  functional requirements #1
    void addIncome() {
            
        double amount = readDouble("Enter income amount: ");
        Category category = readCategory();
        transactions.add(new Transaction("income", amount, category));
        System.out.println(" Income added.");
    }

    //  functional requirements #2
    public void addExpense() {
        double amount = readDouble("Enter expense amount: ");
        Category category = readCategory();

        double totalIncomeForCategory = getIncome(category);
        double totalExpenseForCategory = getExpenses(category);

        if (totalExpenseForCategory + amount > totalIncomeForCategory) {
            System.out.printf(" Not enough money in %s. Available: %.2f\n",
                    category, totalIncomeForCategory - totalExpenseForCategory);
            return;
        }

        if (spendingLimits.containsKey(category)) {
            double limit = spendingLimits.get(category);
            if (totalExpenseForCategory + amount > limit) {     //  functional requirements #8 :
                System.out.printf(" Warning: Spending limit exceeded in %s! Limit: %.2f | Current: %.2f\n",
                        category, limit, totalExpenseForCategory + amount);
            }
        }

        transactions.add(new Transaction("expense", amount, category));
        System.out.println(" Expense added.");
    }

    //  functional requirements #3
    public void deleteIncome() {
        showTransactions("income");
        int id = readInt("Enter ID of income to delete: ");

        for (Transaction t : transactions) {
            if (t.id == id && t.type.equals("income")) {
                double expensesForCategory = getExpenses(t.category);
                if (expensesForCategory >= t.amount) {
                    System.out.printf(" Cannot delete income. Expenses (%.2f) already equal or exceed this income in %s.\n",
                            expensesForCategory, t.category);
                    return;
                }
                transactions.remove(t);
                System.out.println(" Income deleted.");
                return;
            }
        }
        System.out.println(" Income with ID " + String.format("%03d", id) + " not found.");
    }

    //  functional requirements #4
    public void editIncome() {
        showTransactions("income");
        int id = readInt("Enter income ID to edit: ");
        for (Transaction t : transactions) {
            if (t.id == id && t.type.equals("income")) {
                double expensesForCategory = getExpenses(t.category);
                double remaining = t.amount - expensesForCategory;
                System.out.printf("Current income: %.2f | Spent: %.2f | Remaining: %.2f\n",
                        t.amount, expensesForCategory, remaining);

                double newAmount = readDouble("Enter new income amount: ");
                if (newAmount < expensesForCategory) {
                    System.out.printf(" Cannot set income to %.2f because expenses (%.2f) already exceed it in %s.\n",
                            newAmount, expensesForCategory, t.category);
                    return;
                }
                t.amount = newAmount;
                double newRemaining = t.amount - expensesForCategory;
                System.out.printf(" Income updated. New remaining: %.2f\n", newRemaining);
                return;
            }
        }
        System.out.println(" Income with ID " + String.format("%03d", id) + " not found.");
    }

    //  functional requirements #5
    public void generateSummary() {
        System.out.println("\n===== Summary =====");
        for (Transaction t : transactions) {
            if (t.type.equals("income")) {
                double spent = getExpenses(t.category);
                double remaining = t.amount - spent;
                System.out.printf("%s | Spent: %.2f | Remaining: %.2f\n", t, spent, remaining);
            } else {
                System.out.println(t);
            }
        }
    }

    //  functional requirements #6
    public void viewTotalExpenses() {
        double total = transactions.stream()
                .filter(t -> t.type.equals("expense"))
                .mapToDouble(t -> t.amount)
                .sum();
        System.out.printf(" Total Expenses: %.2f\n", total);
    }

    //  functional requirements #7
    public void setSpendingLimit() {
        Category category = readCategory();
        double limit = readDouble("Enter limit for " + category + ": ");
        spendingLimits.put(category, limit);
        System.out.println(" Limit set for " + category + " to " + limit);
    }

    //  functional requirements #8 p2
    public void setSpendingLimit(Category category, double limit) {
    spendingLimits.put(category, limit);
}

    //  functional requirements #9 p1
    public void filterByCategory() {
        Category category = readCategory();
        transactions.stream()
                .filter(t -> t.category == category)
                .forEach(t -> {
                    if (t.type.equals("income")) {
                        double spent = getExpenses(t.category);
                        double remaining = t.amount - spent;
                        System.out.printf("%s | Spent: %.2f | Remaining: %.2f\n", t, spent, remaining);
                    } else {
                        System.out.println(t);
                    }
                });
    }

    //  functional requirements #9 p2
    public void filterByToday() {
        LocalDateTime today = LocalDateTime.now();
        transactions.stream()
                .filter(t -> t.date.toLocalDate().equals(today.toLocalDate()))
                .forEach(System.out::println);
    }

    public void showTransactions(String type) {
        boolean found = false;
        for (Transaction t : transactions) {
            if (t.type.equals(type)) {
                System.out.println(t);
                found = true;
            }
        }
        if (!found) {
            System.out.println(" No " + type + " found.");
        }
    }

    private double getIncome(Category category) {
        return transactions.stream()
                .filter(t -> t.type.equals("income") && t.category == category)
                .mapToDouble(t -> t.amount)
                .sum();
    }

    private double getExpenses(Category category) {
        return transactions.stream()
                .filter(t -> t.type.equals("expense") && t.category == category)
                .mapToDouble(t -> t.amount)
                .sum();
    }

    private Category readCategory() {
        System.out.print("Enter category (" + Category.categoriesList() + "): ");
        Category category;
        while ((category = Category.fromString(scanner.next())) == null) {
            System.out.print(" Invalid. Try again: ");
        }
        return category;
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return scanner.nextDouble();
            } catch (InputMismatchException e) {
                System.out.print(" Invalid number. ");
                scanner.next();
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.print(" Invalid number. ");
                scanner.next();
            }
        }
    }
    
    
        public static void main(String[] args) {
        new FinanceApp().run();
    }

    enum Category {
        INVOICES, FOOD, SHOPPING, ENTERTAINMENT;

        public static Category fromString(String input) {
            input = input.toLowerCase();
            if (input.equals("invoices")) {
                return INVOICES;
            } else if (input.equals("food")) {
                return FOOD;
            } else if (input.equals("shopping")) {
                return SHOPPING;
            } else if (input.equals("entertainment")) {
                return ENTERTAINMENT;
            } else {
                return null;
            }
        }

        public static String categoriesList() {
            return "invoices, food, shopping, entertainment";
        }
    }

    public class Transaction {

        int idCounter = 1;
        int id;
        String type;
        double amount;
        Category category;
        LocalDateTime date;

        Transaction(String type, double amount, Category category) {
            this.id = idCounter++;
            this.type = type;
            this.amount = amount;
            this.category = category;
            this.date = LocalDateTime.now();
        }

        @Override
        public String toString() {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String formattedDateTime = date.format(formatter);
            return String.format("%03d - %s - %.2f - %s - %s",
                    id, type, amount, (category != null ? category : "N/A"), formattedDateTime);
        }
    }

    public void run() {
        while (true) {
            printMenu();
            int choice = readInt("Choose option: ");
            if (choice == 1) {
                addIncome();
            } else if (choice == 2) {
                addExpense();
            } else if (choice == 3) {
                deleteIncome();
            } else if (choice == 4) {
                editIncome();
            } else if (choice == 5) {
                generateSummary();
            } else if (choice == 6) {
                viewTotalExpenses();
            } else if (choice == 7) {
                setSpendingLimit();
            } else if (choice == 8) {
                filterByCategory();
            } else if (choice == 9) {
                filterByToday();
            } else if (choice == 0) {
                System.out.println("Bye .");
                return;
            } else {
                System.out.println(" Invalid choice.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n====== Finance App ======"
                + "\n 1. Add Income"
                + "\n 2. Add Expense"
                + "\n 3. Delete Income"
                + "\n 4. Edit Income"
                + "\n 5. Generate Monthly Summary"
                + "\n 6. View Total Expenses"
                + "\n 7. Set Spending Limit"
                + "\n 8. Filter by Category"
                + "\n 9. Filter by Today"
                + "\n 0. Exit");
    }

    

}
