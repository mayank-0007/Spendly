package com.spendly;

import android.content.Context;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.util.List;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RepositoryDatabaseTest {

    private SpendlyDatabase db;
    private Repository repository;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, SpendlyDatabase.class)
                .allowMainThreadQueries()
                .build();
        repository = new Repository(db);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void emptyState_returnsZeroTotalsWithoutErrors() {
        assertEquals(0L, repository.getTotalIncome());
        assertEquals(0L, repository.getTotalExpenses());
        assertEquals(0L, repository.calculateMonthlySavings());
        assertEquals(0L, repository.calculateDailySpendingLimit());
        assertTrue(repository.getAllTransactions().isEmpty());
        assertFalse(repository.getAllCategories().isEmpty());
        assertNotNull(repository.getUserProfile());
    }

    @Test
    public void transactionCrud_updatesTotalsBalanceAndSearch() {
        Transaction salary = new Transaction();
        salary.setTitle("Monthly Salary");
        salary.setAmountPaise(5000000); // ₹50,000
        salary.setType(Transaction.TYPE_INCOME);
        salary.setPaymentMethod(Transaction.PAYMENT_BANK_TRANSFER);
        repository.addTransaction(salary);

        Transaction groceries = new Transaction();
        groceries.setTitle("Organic Groceries");
        groceries.setAmountPaise(250050); // ₹2,500.50
        groceries.setType(Transaction.TYPE_EXPENSE);
        groceries.setPaymentMethod(Transaction.PAYMENT_UPI);
        long groceryId = repository.addTransaction(groceries);

        assertEquals(5000000L, repository.getTotalIncome());
        assertEquals(250050L, repository.getTotalExpenses());
        assertEquals(4749950L, repository.calculateMonthlySavings());

        List<Transaction> searchResults = repository.searchTransactions("Groceries");
        assertEquals(1, searchResults.size());
        assertEquals(250050L, searchResults.get(0).getAmountPaise());

        Transaction original = searchResults.get(0);
        Transaction updated = new Transaction();
        updated.setTitle("Organic Groceries Updated");
        updated.setAmountPaise(300000);
        updated.setType(Transaction.TYPE_EXPENSE);
        updated.setDate(original.getDate());
        repository.editTransaction(original, updated);

        assertEquals(300000L, repository.getTotalExpenses());
        assertEquals(4700000L, repository.calculateMonthlySavings());

        repository.deleteTransaction((int) groceryId);
        assertEquals(0L, repository.getTotalExpenses());
        assertEquals(5000000L, repository.calculateMonthlySavings());
    }

    @Test
    public void budgetAndDailyLimit_recalculateAndTriggerAlerts() {
        Budget budget = new Budget();
        budget.setMonthlyLimitPaise(1000000); // ₹10,000
        repository.saveOverallBudget(budget);

        assertTrue(repository.calculateDailySpendingLimit() > 0);

        Transaction spend = new Transaction();
        spend.setTitle("Shopping");
        spend.setAmountPaise(850000); // ₹8,500 (85%)
        spend.setType(Transaction.TYPE_EXPENSE);
        repository.addTransaction(spend);

        Budget updated = repository.getOverallBudget();
        assertNotNull(updated);
        assertEquals(850000L, updated.getSpentPaise());
        assertEquals(150000L, updated.getRemainingPaise());
        assertTrue(updated.isNearThreshold());
        assertFalse(repository.getUnreadNotifications().isEmpty());

        Transaction overspend = new Transaction();
        overspend.setTitle("Electronics");
        overspend.setAmountPaise(300000); // total 11,500 > 10,000
        overspend.setType(Transaction.TYPE_EXPENSE);
        repository.addTransaction(overspend);

        assertEquals(0L, repository.calculateDailySpendingLimit());
        assertTrue(repository.getOverallBudget().isOverBudget());
    }

    @Test
    public void savingsGoalsAndContributions_trackProgress() {
        SavingsGoal goal = new SavingsGoal();
        goal.setName("Laptop Fund");
        goal.setTargetAmountPaise(5000000); // ₹50,000
        long goalId = repository.saveSavingsGoal(goal);

        SavingsContribution c1 = new SavingsContribution();
        c1.setGoalId((int) goalId);
        c1.setAmountPaise(2000000); // ₹20,000
        repository.addContribution(c1);

        SavingsGoal loaded = repository.getGoal((int) goalId);
        assertNotNull(loaded);
        assertEquals(2000000L, loaded.getCurrentAmountPaise());
        assertEquals(40.0, loaded.getCompletionPercentage(), 0.001);
        assertEquals(3000000L, loaded.getRemainingPaise());
    }

    @Test
    public void recurringBills_andResetAllData_workCorrectly() {
        RecurringBill bill = new RecurringBill();
        bill.setTitle("Broadband");
        bill.setAmountPaise(99900);
        bill.setFrequency(RecurringBill.FREQUENCY_MONTHLY);
        bill.setDueDate(System.currentTimeMillis() + 24L * 60 * 60 * 1000); // tomorrow
        long billId = repository.addRecurringBill(bill);

        assertEquals(1, repository.getUnpaidBills().size());
        repository.markBillAsPaid((int) billId);
        assertEquals(0, repository.getUnpaidBills().size());

        repository.resetAllData();
        assertTrue(repository.getAllBills().isEmpty());
        assertTrue(repository.getAllTransactions().isEmpty());
        assertNotNull(repository.getUserProfile());
    }
}
