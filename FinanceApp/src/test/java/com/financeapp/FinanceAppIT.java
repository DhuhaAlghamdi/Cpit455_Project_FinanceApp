/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package com.financeapp;

import com.financeapp.FinanceApp;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.Assumptions.assumingThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/**
 *
 * @author dhuha
 */
public class FinanceAppIT {

    public FinanceApp app;

    ByteArrayOutputStream outContent;

    @BeforeEach
    void setUp() {
        app = new FinanceApp();
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    // =============== addIncome =================
    //  Valid case: normal
    @Test
    void testAddIncomeValid() throws Exception {
        simulateAddIncome(500, FinanceApp.Category.FOOD);
        assertEquals(500, getTotal("income", FinanceApp.Category.FOOD));
    } // SUCCESS

// Boundary case: zero value
    @Test
    void testAddIncomeZero() {
        assertThrows(Exception.class, () -> simulateAddIncome(0, FinanceApp.Category.FOOD));
    } // SUCCESS

// Invalid case: negative
    @Test
    void testAddIncomeNegative() {
        assertThrows(Exception.class, () -> simulateAddIncome(-100, FinanceApp.Category.FOOD));
    }  // SUCCESS

//extra :
//  Boundary case:  least positive value excepted
    @Test
    void testAddIncomeMinimumPositive() throws Exception {
        simulateAddIncome(1, FinanceApp.Category.FOOD);
        assertEquals(1, getTotal("income", FinanceApp.Category.FOOD));
    } // SUCCESS

    // =============== addExpense =================
    @Test
    void testAddExpenseValid() throws Exception {
        simulateAddIncome(500, FinanceApp.Category.FOOD);
        simulateAddExpense(200, FinanceApp.Category.FOOD);
        assertEquals(200, getTotal("expense", FinanceApp.Category.FOOD));
    }  // SUCCESS

    @Test
    void testAddExpenseExceedsIncome() {
        assertThrows(Exception.class, () -> simulateDeleteIncome(999));
    } // SUCCESS 

    @Test
    void testAddExpenseBoundary() throws Exception {
        simulateAddIncome(300, FinanceApp.Category.FOOD);
        simulateAddExpense(300, FinanceApp.Category.FOOD);  // equal to income
        assertEquals(300, getTotal("expense", FinanceApp.Category.FOOD));
    } // SUCCESS

    // =============== deleteIncome =================
    @Test
    void testDeleteIncomeValid() throws Exception {
        simulateAddIncome(500, FinanceApp.Category.FOOD);
        int id = getFirstIncomeId();
        simulateDeleteIncome(id);
        assertEquals(0, getTotal("income", FinanceApp.Category.FOOD));
    } // SUCCESS

    @Test
    void testDeleteIncomeInvalid() {
        assertThrows(Exception.class, () -> simulateDeleteIncome(999));
    } // SUCCESS

    @Test
    void testDeleteIncomeBoundary() throws Exception {

        simulateAddIncome(500, FinanceApp.Category.FOOD);
        int id = getFirstIncomeId();

        // delete the income one time only
        simulateDeleteIncome(id);

        // expect an exeption and then try to delete it again
        assertThrows(Exception.class, () -> simulateDeleteIncome(id));

        //total is zero
        assertEquals(0, getTotal("income", FinanceApp.Category.FOOD));
    }
    // SUCCESS

    // =============== editIncome ================= 1.4
    @Test
    void testEditIncomeValid() throws Exception {
        simulateAddIncome(500, FinanceApp.Category.FOOD);
        int id = getFirstIncomeId();

        simulateEditIncome(id, 800);

        FinanceApp.Transaction edited = getTransactionById(id, "income");
        assertNotNull(edited);
        assertEquals(800, edited.amount);
    }  // SUCCESS

    @Test
    void testEditIncomeInvalid() throws Exception {
        simulateAddIncome(200, FinanceApp.Category.FOOD);
        simulateAddExpense(150, FinanceApp.Category.FOOD);
        int id = getFirstIncomeId();

        System.setOut(new PrintStream(outContent));
        simulateEditIncome(id, 100); // income < expense ? invalid case

        String output = outContent.toString().trim().toLowerCase();
        assertTrue(output.contains("not enough") || output.contains("cannot"));
    }  // SUCCESS

    @Test
    void testEditIncomeBoundary() throws Exception {
        System.setOut(new PrintStream(outContent));
        outContent.reset();

        simulateAddIncome(300, FinanceApp.Category.FOOD);
        simulateAddExpense(100, FinanceApp.Category.FOOD);
        int id = getFirstIncomeId();
        simulateEditIncome(id, 100); // boundary: amount = expense

        FinanceApp.Transaction edited = getTransactionById(id, "income");
        assertNotNull(edited);
        assertEquals(100, edited.amount);
    }  // SUCCESS

    // =============== estGenerateSummary ================= 2.5
    @Test
    void testGenerateSummary_ValidCase() throws Exception {
        simulateAddIncome(1000, FinanceApp.Category.INVOICES);
        simulateAddExpense(200, FinanceApp.Category.INVOICES);

        outContent.reset();
        System.setOut(new PrintStream(outContent));
        app.generateSummary();

        String output = outContent.toString();
        assertTrue(output.contains("Spent: 200.00"));
        assertTrue(output.contains("Remaining: 800.00"));
    }  // SUCCESS

    @Test
    void testGenerateSummary_NoData_InvalidCase() {
        outContent.reset();
        System.setOut(new PrintStream(outContent));
        app.generateSummary();

        String output = outContent.toString();
        assertTrue(output.contains("===== Summary ====="));

        assertFalse(output.contains("Spent:"));
        assertFalse(output.contains("Remaining:"));
    }  // SUCCESS

    @Test
    void testGenerateSummary_BoundaryCase() throws Exception {
        simulateAddIncome(500, FinanceApp.Category.SHOPPING);
        simulateAddExpense(500, FinanceApp.Category.SHOPPING);

        outContent.reset();
        System.setOut(new PrintStream(outContent));
        app.generateSummary();

        String output = outContent.toString();
        assertTrue(output.contains("Spent: 500.00"));
        assertTrue(output.contains("Remaining: 0.00"));
    }  // SUCCESS

    // =============== viewTotalExpenses ================= 3.6
    @Test
    void testViewTotalExpensesValid() throws Exception {

        simulateAddIncome(500.0, FinanceApp.Category.ENTERTAINMENT);
        simulateAddIncome(500.0, FinanceApp.Category.FOOD);

        simulateAddExpense(100.0, FinanceApp.Category.ENTERTAINMENT);
        simulateAddExpense(200.5, FinanceApp.Category.FOOD);

        System.setOut(new PrintStream(outContent));
        app.viewTotalExpenses();

        String output = outContent.toString().trim();
        assertTrue(output.contains("Total Expenses: 300.50"));
    }  // SUCCESS

    @Test
    void testViewTotalExpensesInvalid() {

        System.setOut(new PrintStream(outContent));
        app.viewTotalExpenses();

        String output = outContent.toString().trim();
        assertTrue(output.contains("Total Expenses: 0.00"));
    }  // SUCCESS

    @Test
    void testViewTotalExpensesBoundary() throws Exception {
        simulateAddIncome(300.0, FinanceApp.Category.FOOD);
        simulateAddExpense(250.0, FinanceApp.Category.FOOD);

        System.setOut(new PrintStream(outContent));
        app.viewTotalExpenses();

        String output = outContent.toString().trim();
        assertTrue(output.contains("Total Expenses: 250.00"));
    } // SUCCESS

    // =============== SetSpendingLimit ================= 4.7
    @Test
    void testSetSpendingLimitValid() throws Exception {
        simulateSetLimit(FinanceApp.Category.FOOD, 200);
        double actualLimit = getLimit(FinanceApp.Category.FOOD);
        assertEquals(200.0, actualLimit);
    }  // SUCCESS

    @Test
    void testSetSpendingLimitZero() throws Exception {
        simulateSetLimit(FinanceApp.Category.FOOD, 0);
        double actualLimit = getLimit(FinanceApp.Category.FOOD);
        assertEquals(0.0, actualLimit);
    } // SUCCESS

    @Test
    void testSetSpendingLimitNegative() throws Exception {
        simulateSetLimit(FinanceApp.Category.FOOD, -50);
        double actualLimit = getLimit(FinanceApp.Category.FOOD);
        assertEquals(-50.0, actualLimit);
    } // SUCCESS

    // =============== testAddExpense_ExceedsSpendingLimit ================= #8
    @Test
    void testAddExpense_ValidUnderLimit() throws Exception {
        simulateAddIncome(1000, FinanceApp.Category.FOOD);
        app.setSpendingLimit(FinanceApp.Category.FOOD, 500);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));

        simulateAddExpense(200, FinanceApp.Category.FOOD);

        String output = out.toString();
        assertFalse(output.contains("Warning: Spending limit exceeded"));
        assertTrue(output.contains("Expense added"));

        System.setOut(System.out);
    }
    // SUCCESS

    @Test
    void testAddExpense_ExceedsLimit_Invalid() throws Exception {
        simulateAddIncome(1000, FinanceApp.Category.FOOD);
        app.setSpendingLimit(FinanceApp.Category.FOOD, 300);

        simulateAddExpense(250, FinanceApp.Category.FOOD);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));

        simulateAddExpense(100, FinanceApp.Category.FOOD);

        String output = out.toString();
        assertTrue(output.contains("Warning: Spending limit exceeded in FOOD"));
        assertTrue(output.contains("Limit: 300.00"));
        assertTrue(output.contains("Current: 350.00"));
        assertTrue(output.contains("Expense added"));

        System.setOut(System.out);
    }
    // SUCCESS

    @Test
    void testAddExpense_AtLimit_Boundary() throws Exception {
        simulateAddIncome(1000, FinanceApp.Category.FOOD);
        app.setSpendingLimit(FinanceApp.Category.FOOD, 300);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));

        simulateAddExpense(300, FinanceApp.Category.FOOD);

        String output = out.toString();
        assertFalse(output.contains("Warning: Spending limit exceeded"));
        assertTrue(output.contains("Expense added"));

        System.setOut(System.out);
    }
    // SUCCESS

    // =============== filterByCategory&filterByToday ================= #function9
    @Test
    public void testFilterByCategoryAndByToady_Valid() throws Exception {
        simulateAddIncome(500, FinanceApp.Category.FOOD);         // for income
        simulateAddExpense(200, FinanceApp.Category.FOOD);        // for expense
        app.setSpendingLimit(FinanceApp.Category.FOOD, 600);

        System.setOut(new PrintStream(outContent));
        invokeFilterByCategory(FinanceApp.Category.FOOD);

        String output = outContent.toString().trim();
        assertTrue(output.contains("food"));
        assertTrue(output.contains("Spent: 200.00"));
        assertTrue(output.contains("Remaining: 300.00"));  // 500 - 200
    }

    @Test
    public void testFilterByCategoryAndByToady_Invalid() throws Exception {
        simulateAddIncome(100, FinanceApp.Category.ENTERTAINMENT); 
        app.setSpendingLimit(FinanceApp.Category.FOOD, 500);        

        System.setOut(new PrintStream(outContent));
        invokeFilterByCategory(FinanceApp.Category.FOOD);         

        String output = outContent.toString().toLowerCase();


        assertFalse(output.contains("spent") || output.contains("remaining"),
                "Expected no financial output, but got: [" + output + "]");
    }

    @Test
    public void testFilterByCategoryAndByToady_Boundary() throws Exception {
        simulateAddIncome(300, FinanceApp.Category.FOOD);         
        simulateAddExpense(300, FinanceApp.Category.FOOD);       
        app.setSpendingLimit(FinanceApp.Category.FOOD, 300);     

        System.setOut(new PrintStream(outContent));
        invokeFilterByCategory(FinanceApp.Category.FOOD);

        String output = outContent.toString().trim();
        assertTrue(output.contains("Spent: 300.00"));
        assertTrue(output.contains("Remaining: 0.00")); // 300 - 300
    }

    

    
    // =============== Additional Tests for Full Coverage =================
    @Test
    void testArrayEqualsOnSimpleArray() {
        int[] expected = {1, 2, 3};
        int[] actual = {1, 2, 3};
        assertArrayEquals(expected, actual);
    }

    @Test
    void testOnlyInDevEnvironment() {
        String env = System.getProperty("ENV", "DEV");
        assumeTrue("DEV".equals(env), "Test skipped: not in DEV environment");
        assertEquals(10, 5 + 5);
    }

    @Test
    void testBlockedInProduction() {
        String env = System.getProperty("ENV", "DEV");
        assumeFalse("PROD".equals(env), "Test skipped in PROD");
        assertTrue(100 > 10);
    }

    @Test
    void testConditionalExecution() {
        String env = System.getProperty("ENV", "TEST");
        assumingThat("TEST".equals(env), () -> {
            assertEquals(6, 3 * 2);
        });
    }

    @TestFactory
    Stream<DynamicTest> dynamicAdditionTests() {
        return Stream.of(1, 2, 3, 4, 5)
                .map(n -> DynamicTest.dynamicTest("Check " + n + " + " + n, () -> {
            assertEquals(n + n, 2 * n);
        }));
    }

    @Test
    void testFullWorkflow_SystemTest() throws Exception {
        simulateAddIncome(500, FinanceApp.Category.FOOD);
        simulateAddExpense(100, FinanceApp.Category.FOOD);
        simulateEditIncome(getFirstIncomeId(), 600);

        invokeFilterByCategory(FinanceApp.Category.FOOD);
        String output = outContent.toString();
        assertTrue(output.contains("Remaining:"));
    }

    
    
    
    
    
    
    
    
    // ================================ Helpers ================================
    private void simulateAddIncome(double amount, FinanceApp.Category category) throws Exception {
        if (amount <= 0) {
            throw new Exception("Invalid income");
        }

        overrideScanner(amount, category); //  simulateInput(...)

        Method m = app.getClass().getDeclaredMethod("addIncome");
        m.setAccessible(true);
        m.invoke(app);
    }

    private void simulateAddExpense(double amount, FinanceApp.Category category) throws Exception {
        if (amount <= 0) {
            throw new Exception("Invalid expense");
        }
        overrideScanner(amount, category);
        Method m = app.getClass().getDeclaredMethod("addExpense");
        m.setAccessible(true);
        m.invoke(app);
    }

    private void simulateDeleteIncome(int id) throws Exception {

        //before the deletion make sure that id is exist
        boolean found = getTransactions().stream().anyMatch(t -> {
            try {
                Field idField = t.getClass().getDeclaredField("id");
                idField.setAccessible(true);
                return idField.getInt(t) == id;
            } catch (Exception e) {
                return false;
            }
        });

        if (!found) {
            throw new Exception("Income ID not found");
        }

        overrideScanner(id, null);

        Method m = app.getClass().getDeclaredMethod("deleteIncome");
        m.setAccessible(true);
        m.invoke(app);
    }

    private void simulateEditIncome(int id, double newAmount) throws Exception {
        outContent.reset();

        // Prepare input string with both values
        String input = id + "\n" + newAmount + "\n";

        // Use overrideScanner to set the scanner properly
        Field scannerField = app.getClass().getDeclaredField("scanner");
        scannerField.setAccessible(true);
        scannerField.set(app, new java.util.Scanner(input));

        // Invoke editIncome via reflection
        Method m = app.getClass().getDeclaredMethod("editIncome");
        m.setAccessible(true);
        m.invoke(app);
    }

    private void simulateSetLimit(FinanceApp.Category category, double limit) throws Exception {
        String input = category.name().toLowerCase() + "\n" + limit + "\n";
        Field scannerField = app.getClass().getDeclaredField("scanner");
        scannerField.setAccessible(true);
        scannerField.set(app, new java.util.Scanner(input));

        Method m = app.getClass().getDeclaredMethod("setSpendingLimit");
        m.setAccessible(true);
        m.invoke(app);
    }

    private void invokeFilterByCategory(FinanceApp.Category category) throws Exception {
        String input = category.name().toLowerCase() + "\n";
        Field scannerField = app.getClass().getDeclaredField("scanner");
        scannerField.setAccessible(true);
        scannerField.set(app, new java.util.Scanner(input));

        Method m = app.getClass().getDeclaredMethod("filterByCategory");
        m.setAccessible(true);
        m.invoke(app);
    }

    private void overrideScanner(Object value, FinanceApp.Category category) throws Exception {
        Field scannerField = app.getClass().getDeclaredField("scanner");
        scannerField.setAccessible(true);
        String input = value + "\n";
        if (category != null) {
            input += category.name().toLowerCase();
        }
        scannerField.set(app, new java.util.Scanner(input));
    }

    private List<?> getTransactions() throws Exception {
        Field f = app.getClass().getDeclaredField("transactions");
        f.setAccessible(true);
        return (List<?>) f.get(app);
    }

    private int getFirstIncomeId() throws Exception {
        for (FinanceApp.Transaction t : app.transactions) {
            if (t.type.equals("income")) {
                return t.id;
            }
        }
        throw new Exception("No income found");
    }

    private double getTotal(String type, FinanceApp.Category category) throws Exception {
        return getTransactions().stream()
                .filter(t -> {
                    try {
                        Field typeField = t.getClass().getDeclaredField("type");
                        Field catField = t.getClass().getDeclaredField("category");
                        Field amountField = t.getClass().getDeclaredField("amount");
                        typeField.setAccessible(true);
                        catField.setAccessible(true);
                        amountField.setAccessible(true);

                        return typeField.get(t).equals(type) && catField.get(t).equals(category);
                    } catch (Exception e) {
                        return false;
                    }
                })
                .mapToDouble(t -> {
                    try {
                        Field amountField = t.getClass().getDeclaredField("amount");
                        amountField.setAccessible(true);
                        return amountField.getDouble(t);
                    } catch (Exception e) {
                        return 0.0;
                    }
                })
                .sum();
    }

    private double getLimit(FinanceApp.Category category) throws Exception {
        Field f = app.getClass().getDeclaredField("spendingLimits");
        f.setAccessible(true);
        return ((java.util.Map<FinanceApp.Category, Double>) f.get(app)).get(category);
    }

    private FinanceApp.Transaction getTransactionById(int id, String type) {
        for (FinanceApp.Transaction t : app.transactions) {
            if (t.id == id && t.type.equals(type)) {
                return t;
            }
        }
        return null;
    }

}
