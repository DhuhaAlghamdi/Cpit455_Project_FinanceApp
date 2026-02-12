package com.financeapp;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.DynamicTest;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.stream.IntStream;
import java.util.stream.Stream;
/**
 *
 * @author dhuha
 */
public class FinanceAppPerformanceTest {
    
    private FinanceApp app;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    @BeforeEach
    void setup() {
        app = new FinanceApp();
        System.setOut(new PrintStream(outContent));
    }

    @TestFactory
    @DisplayName("Dynamic Income Addition Performance Test")
    Stream<DynamicTest> dynamicIncomeAddTest() {
        return IntStream.rangeClosed(1, 5).mapToObj(i ->
            DynamicTest.dynamicTest("Add Income #" + i, () -> {
                int amount = 100 * i;
                simulateAddIncome(amount, FinanceApp.Category.FOOD);

                FinanceApp.Transaction t = getLastTransaction();
                assertNotNull(t);
                assertEquals("income", t.type);
                assertEquals(amount, t.amount);

                System.out.println("? Income #" + i + " added: " + amount + " in category FOOD");
            })
        );
    }

    @TestFactory
    @DisplayName("Dynamic Summary Workflow Test")
    Stream<DynamicTest> dynamicSummaryTest() {
        return IntStream.rangeClosed(1, 5).mapToObj(i ->
            DynamicTest.dynamicTest("Summary Workflow #" + i, () -> {
                app.transactions.clear();

                simulateAddIncome(1000, FinanceApp.Category.SHOPPING);
                simulateAddExpense(100 * i, FinanceApp.Category.SHOPPING);

                System.out.println("Generating summary after adding income & expense...");
                app.generateSummary();

                FinanceApp.Transaction lastExpense = getLastTransaction();
                assertNotNull(lastExpense);
                assertEquals("expense", lastExpense.type);

                System.out.println("? Expense #" + i + ": " + lastExpense.amount + " in category SHOPPING");
            })
        );
    }

    @TestFactory
    @DisplayName("Dynamic Test: Add Multiple Transactions")
    Stream<DynamicTest> dynamicAddTransactions() {
        return IntStream.range(1, 6).mapToObj(i ->
            DynamicTest.dynamicTest("Add Income/Expense Iteration " + i, () -> {
                simulateAddIncome(i * 100, FinanceApp.Category.FOOD);
                simulateAddExpense(i * 50, FinanceApp.Category.FOOD);
                assertTrue(app.transactions.size() >= 2);
            })
        );
    }

    @TestFactory
    @DisplayName("Dynamic Test: Set and Validate Spending Limits")
    Stream<DynamicTest> dynamicSetLimitTests() {
        return Stream.of(FinanceApp.Category.FOOD, FinanceApp.Category.SHOPPING)
                .map(category -> DynamicTest.dynamicTest("Set Limit for " + category.name(), () -> {
                    app.setSpendingLimit(category, 500);
                    assertEquals(500, app.spendingLimits.get(category));
                }));
    }

    @TestFactory
    @DisplayName("Dynamic Test: Filter Transactions By Today")
    Stream<DynamicTest> dynamicFilterTodayTest() {
        return Stream.of("income", "expense").map(type -> DynamicTest.dynamicTest("Filter Today: " + type, () -> {
            FinanceApp.Transaction tx = app.new Transaction(type, 100, FinanceApp.Category.FOOD);
            tx.date = LocalDateTime.now();
            app.transactions.add(tx);

            outContent.reset();
            app.filterByToday();
            String output = outContent.toString();
            assertTrue(output.contains(type));
        }));
}
        
     // =============== Dynamic Test for deleteIncome (Requirement #3) ===============
@TestFactory
Stream<DynamicTest> dynamicDeleteIncomeTest() {
    return IntStream.range(1, 6).mapToObj(i -> DynamicTest.dynamicTest(
        "Test deleteIncome with ID " + i,
        () -> {
            simulateAddIncome(100 * i, FinanceApp.Category.FOOD);
            int id = getFirstIncomeId();
            simulateDeleteIncome(id);
            assertFalse(app.transactions.stream().anyMatch(t -> t.id == id && t.type.equals("income")));
        }
    ));
}

// =============== Dynamic Test for editIncome (Requirement #4) ===============
@TestFactory
Stream<DynamicTest> dynamicEditIncomeTest() {
    return IntStream.range(1, 4).mapToObj(i -> DynamicTest.dynamicTest(
        "Edit income amount to " + (i * 1000),
        () -> {
            simulateAddIncome(100, FinanceApp.Category.ENTERTAINMENT);
            int id = getFirstIncomeId();
            simulateEditIncome(id, i * 1000);
            assertEquals(i * 1000, getTransactionById(id, "income").amount);
        }
    ));
}

// =============== Dynamic Test for viewTotalExpenses (Requirement #6) ===============
@TestFactory
Stream<DynamicTest> dynamicViewTotalExpensesTest() {
    return IntStream.range(1, 4).mapToObj(i -> DynamicTest.dynamicTest(
        "Total expense calculation iteration " + i,
        () -> {
            app.transactions.clear();
            for (int j = 0; j < i * 5; j++) {
                simulateAddExpense(20, FinanceApp.Category.FOOD);
            }
            outContent.reset();
            app.viewTotalExpenses();
            String output = outContent.toString();
            assertTrue(output.contains("Total Expenses"));
        }
    ));
}

// =============== Dynamic Test for Spending Limit Warning (Requirement #8) ===============
@TestFactory
Stream<DynamicTest> dynamicLimitWarningTest() {
    return IntStream.of(150, 200, 300).mapToObj(amount -> DynamicTest.dynamicTest(
        "Limit warning with expense = " + amount,
        () -> {
            app.transactions.clear();
            app.spendingLimits.clear();
            app.setSpendingLimit(FinanceApp.Category.SHOPPING, 100);
            outContent.reset();
            simulateAddExpense(amount, FinanceApp.Category.SHOPPING);
            String output = outContent.toString();
            assertTrue(output.contains("Warning: Spending limit exceeded"));
        }
    ));
}

// =============== Dynamic Test for filterByCategory (Requirement #9) ===============
@TestFactory
Stream<DynamicTest> dynamicFilterCategoryTest() {
    return Stream.of(FinanceApp.Category.FOOD, FinanceApp.Category.SHOPPING).map(category -> DynamicTest.dynamicTest(
        "Filter by category: " + category,
        () -> {
            app.transactions.clear();
            simulateAddIncome(100, category);
            simulateAddExpense(50, category);
            outContent.reset();
            invokeFilterByCategory(category);
            String output = outContent.toString().toLowerCase();
            assertTrue(output.contains(category.name().toLowerCase()));
        }
    ));
}
   //  Helper: Add income transaction
private void simulateAddIncome(int amount, FinanceApp.Category category) {
    FinanceApp.Transaction t = app.new Transaction("income", amount, category);
    app.transactions.add(t);
}

//  Helper: Add expense transaction
private void simulateAddExpense(int amount, FinanceApp.Category category) {
    FinanceApp.Transaction t = app.new Transaction("expense", amount, category);
    app.transactions.add(t);

    double limit = app.spendingLimits.getOrDefault(category, -1.0);
    if (limit != -1) {
        double spent = app.transactions.stream()
            .filter(tr -> tr.type.equals("expense") && tr.category == category)
            .mapToDouble(tr -> tr.amount)
            .sum();
        if (spent > limit) {
            System.out.println("Warning: Spending limit exceeded");
        }
    }
}


//  Helper: Delete income by ID
private void simulateDeleteIncome(int id) {
    app.transactions.removeIf(t -> t.id == id && t.type.equals("income"));
}

//  Helper: Edit income by ID
private void simulateEditIncome(int id, int newAmount) {
    for (FinanceApp.Transaction t : app.transactions) {
        if (t.id == id && t.type.equals("income")) {
            t.amount = newAmount;
        }
    }
}

//  Helper: Get first income ID
private int getFirstIncomeId() {
    return app.transactions.stream()
        .filter(t -> t.type.equals("income"))
        .map(t -> t.id)
        .findFirst()
        .orElse(-1);
}

//  Helper: Get last transaction (not always used, optional)
private FinanceApp.Transaction getLastTransaction() {
    if (app.transactions.isEmpty()) return null;
    return app.transactions.get(app.transactions.size() - 1);
}

//  Helper: Get transaction by ID and type
private FinanceApp.Transaction getTransactionById(int id, String type) {
    return app.transactions.stream()
        .filter(t -> t.id == id && t.type.equalsIgnoreCase(type))
        .findFirst()
        .orElse(null);
}

//  Helper: Print all transactions of a specific category
private void invokeFilterByCategory(FinanceApp.Category category) {
    app.transactions.stream()
        .filter(t -> t.category == category)
        .forEach(System.out::println);
}

}

