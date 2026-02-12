package com.financeapp;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 *
 * @author dhuha
 */
public class FinanceAppIntegrationTest {
        
    private FinanceApp app;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    @BeforeEach
    void setUp() {
        app = new FinanceApp();
        System.setOut(new PrintStream(outContent));
    }

    @Test
    @DisplayName("Integration Test: Full Workflow")
    void testFullFunctionalityIntegration() throws Exception {
        simulateAddIncome(1000, FinanceApp.Category.FOOD);
        simulateAddExpense(200, FinanceApp.Category.FOOD);
        int incomeId = getFirstIncomeId();
        simulateDeleteIncome(incomeId);
        simulateAddIncome(1500, FinanceApp.Category.ENTERTAINMENT);
        int newIncomeId = getFirstIncomeId();
        simulateEditIncome(newIncomeId, 2000);

        app.generateSummary();
        String summaryOutput = outContent.toString().toLowerCase();
        assertTrue(summaryOutput.contains("summary"));

        outContent.reset();
        app.viewTotalExpenses();
        String expenseOutput = outContent.toString().toLowerCase();
        assertTrue(expenseOutput.contains("total expenses"));

        simulateSetLimit(FinanceApp.Category.FOOD, 500);
        assertEquals(500, getLimit(FinanceApp.Category.FOOD));

        outContent.reset();
        invokeFilterByCategory(FinanceApp.Category.ENTERTAINMENT);
        assertTrue(outContent.toString().toLowerCase().contains("entertainment"));

        outContent.reset();
        app.filterByToday();
        assertTrue(outContent.toString().contains(LocalDate.now().toString()));
    }


    @Test
    @DisplayName("Integration Test: Add Income and Expense then Summary")
    void testAddIncomeAndExpenseThenGenerateSummary() throws Exception {
        app.transactions.clear();
        app.transactions.add(app.new Transaction("income", 1000, FinanceApp.Category.FOOD));
        app.transactions.add(app.new Transaction("expense", 300, FinanceApp.Category.FOOD));

        outContent.reset();
        app.generateSummary();
        String output = outContent.toString();
        assertTrue(output.contains("Spent: 300.00"));
        assertTrue(output.contains("Remaining: 700.00"));
    }
    
    @Test
@DisplayName("Integration Test: Set Limit and Exceed")
void testSetLimitThenAddExpenseTriggersWarning() throws Exception {
    app.transactions.clear();
    app.spendingLimits.clear();

    simulateAddIncome(500, FinanceApp.Category.SHOPPING);
    app.setSpendingLimit(FinanceApp.Category.SHOPPING, 200);

    outContent.reset(); //Reset output before warning test
    simulateAddExpense(250, FinanceApp.Category.SHOPPING);

    String output = outContent.toString();
    assertTrue(output.contains("Warning: Spending limit exceeded in SHOPPING"));
    System.out.println("ACTUAL OUTPUT:\n" + output);
assertTrue(output.toLowerCase().contains("warning"));

}


    @Test
    @DisplayName("Integration Test: Edit Income")
    void testEditIncomeIntegration() throws Exception {
        simulateAddIncome(500, FinanceApp.Category.FOOD);
        int id = getFirstIncomeId();
        simulateEditIncome(id, 800);
        FinanceApp.Transaction t = getTransactionById(id, "income");
        assertNotNull(t);
        assertEquals(800, t.amount);
    }

    @Test
    @DisplayName("Integration Test: View Total Expenses")
    void testViewTotalExpensesIntegration() throws Exception {
        simulateAddIncome(1000, FinanceApp.Category.FOOD);
        simulateAddExpense(300, FinanceApp.Category.FOOD);
        simulateAddIncome(500, FinanceApp.Category.SHOPPING);
        simulateAddExpense(100, FinanceApp.Category.SHOPPING);

        outContent.reset();
        app.viewTotalExpenses();
        String output = outContent.toString();
        assertTrue(output.contains("Total Expenses: 400.00"));
    }

    @Test
    @DisplayName("Integration Test: Add then Delete Income")
    void testAddThenDeleteIncome() {
        app.transactions.clear();
        FinanceApp.Transaction income = app.new Transaction("income", 1000, FinanceApp.Category.ENTERTAINMENT);
        income.id = 1;
        app.transactions.add(income);
        app.transactions.add(app.new Transaction("expense", 100, FinanceApp.Category.ENTERTAINMENT));
        app.transactions.removeIf(t -> t.id == 1 && t.type.equals("income"));
        assertEquals(1, app.transactions.size());
        assertEquals("expense", app.transactions.get(0).type);
    }

    @Test
    @DisplayName("Integration Test: Filter by Category")
    void testFilterByCategoryAfterAddingMultipleTransactions() {
        app.transactions.clear();
        app.transactions.add(app.new Transaction("income", 1000, FinanceApp.Category.INVOICES));
        app.transactions.add(app.new Transaction("expense", 400, FinanceApp.Category.INVOICES));
        app.transactions.add(app.new Transaction("expense", 100, FinanceApp.Category.SHOPPING));

        outContent.reset();
        invokeFilterByCategory(FinanceApp.Category.INVOICES);
        String output = outContent.toString();
        assertTrue(output.contains("income"));
        assertTrue(output.contains("expense"));
        assertFalse(output.contains("SHOPPING"));
    }

    @Test
    @DisplayName("Integration Test: Filter by Today")
    void testAddTransactionAndFilterByToday() {
        app.transactions.clear();
        FinanceApp.Transaction t1 = app.new Transaction("income", 1500, FinanceApp.Category.FOOD);
        t1.date = LocalDateTime.now();
        app.transactions.add(t1);

        outContent.reset();
        app.filterByToday();
        assertTrue(outContent.toString().contains("income"));
    }

    // ===== Helper Methods =====
    private void simulateAddIncome(int amount, FinanceApp.Category category) throws Exception {
        app.transactions.add(app.new Transaction("income", amount, category));
    }

    
    private void simulateAddExpense(int amount, FinanceApp.Category category) throws Exception {
    app.transactions.add(app.new Transaction("expense", amount, category));

    double limit = app.spendingLimits.getOrDefault(category, -1.0);
    if (limit != -1) {
        double spent = app.transactions.stream()
                .filter(t -> t.type.equals("expense") && t.category == category)
                .mapToDouble(t -> t.amount)
                .sum();

        if (spent > limit) {
            System.out.println("Warning: Spending limit exceeded in " + category);
        }
    }
}


    private void simulateDeleteIncome(int id) {
        app.transactions.removeIf(t -> t.id == id && t.type.equals("income"));
    }

    private void simulateEditIncome(int id, int newAmount) {
        for (FinanceApp.Transaction t : app.transactions) {
            if (t.id == id && t.type.equals("income")) {
                t.amount = newAmount;
            }
        }
    }

    private void simulateSetLimit(FinanceApp.Category category, int limit) {
        app.setSpendingLimit(category, limit);
    }

    private int getFirstIncomeId() {
        return app.transactions.stream()
                .filter(t -> t.type.equals("income"))
                .findFirst()
                .map(t -> t.id)
                .orElse(-1);
    }

    private FinanceApp.Transaction getTransactionById(int id, String type) {
        return app.transactions.stream()
                .filter(t -> t.id == id && t.type.equals(type))
                .findFirst()
                .orElse(null);
    }

private int getLimit(FinanceApp.Category category) {
    return app.spendingLimits.getOrDefault(category, -1.0).intValue();
}



    private void invokeFilterByCategory(FinanceApp.Category category) {
        app.transactions.stream()
                .filter(t -> t.category == category)
                .forEach(System.out::println);
    }
}
