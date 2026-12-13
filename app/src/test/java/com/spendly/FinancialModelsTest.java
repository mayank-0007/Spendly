package com.spendly;

import org.junit.Test;
import java.util.Calendar;
import static org.junit.Assert.*;

public class FinancialModelsTest {

    @Test
    public void budget_handlesZeroDivisionAndThresholds() {
        Budget zeroBudget = new Budget();
        zeroBudget.setMonthlyLimitPaise(0);
        zeroBudget.setSpentPaise(5000);
        assertEquals(0.0, zeroBudget.getPercentageUsed(), 0.001);
        assertFalse(zeroBudget.isOverBudget());
        assertFalse(zeroBudget.isNearThreshold());

        Budget nearBudget = new Budget();
        nearBudget.setMonthlyLimitPaise(100000);
        nearBudget.setSpentPaise(85000);
        assertEquals(85.0, nearBudget.getPercentageUsed(), 0.001);
        assertEquals(15000L, nearBudget.getRemainingPaise());
        assertTrue(nearBudget.isNearThreshold());
        assertFalse(nearBudget.isOverBudget());

        Budget overBudget = new Budget();
        overBudget.setMonthlyLimitPaise(100000);
        overBudget.setSpentPaise(120000);
        assertTrue(overBudget.isOverBudget());
        assertFalse(overBudget.isNearThreshold());
        assertEquals(-20000L, overBudget.getRemainingPaise());
    }

    @Test
    public void savingsGoal_handlesZeroTargetAndCompletion() {
        SavingsGoal emptyGoal = new SavingsGoal();
        emptyGoal.setTargetAmountPaise(0);
        emptyGoal.setCurrentAmountPaise(5000);
        assertEquals(0.0, emptyGoal.getCompletionPercentage(), 0.001);
        assertFalse(emptyGoal.isCompleted());

        SavingsGoal goal = new SavingsGoal();
        goal.setTargetAmountPaise(100000);
        goal.setCurrentAmountPaise(40000);
        assertEquals(40.0, goal.getCompletionPercentage(), 0.001);
        assertEquals(60000L, goal.getRemainingPaise());
        assertFalse(goal.isCompleted());

        goal.setCurrentAmountPaise(150000);
        assertEquals(100.0, goal.getCompletionPercentage(), 0.001);
        assertEquals(0L, goal.getRemainingPaise());
        assertTrue(goal.isCompleted());
    }

    @Test
    public void recurringBill_frequencyAndNextDueDateWork() {
        RecurringBill bill = new RecurringBill();
        Calendar cal = Calendar.getInstance();
        cal.set(2026, Calendar.JANUARY, 15, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        bill.setDueDate(cal.getTimeInMillis());

        bill.setFrequency(RecurringBill.FREQUENCY_WEEKLY);
        assertEquals("Weekly", bill.getFrequencyText());
        assertEquals(R.string.frequency_weekly, RecurringBill.getFrequencyLabelResId(RecurringBill.FREQUENCY_WEEKLY));
        Calendar nextWeek = Calendar.getInstance();
        nextWeek.setTimeInMillis(bill.getNextDueDateMillis());
        assertEquals(22, nextWeek.get(Calendar.DAY_OF_MONTH));

        bill.setFrequency(RecurringBill.FREQUENCY_MONTHLY);
        assertEquals("Monthly", bill.getFrequencyText());
        Calendar nextMonth = Calendar.getInstance();
        nextMonth.setTimeInMillis(bill.getNextDueDateMillis());
        assertEquals(Calendar.FEBRUARY, nextMonth.get(Calendar.MONTH));

        bill.setFrequency(RecurringBill.FREQUENCY_YEARLY);
        assertEquals("Yearly", bill.getFrequencyText());
        Calendar nextYear = Calendar.getInstance();
        nextYear.setTimeInMillis(bill.getNextDueDateMillis());
        assertEquals(2027, nextYear.get(Calendar.YEAR));
    }

    @Test
    public void transaction_formatsSignAndPaymentLabels() {
        Transaction income = new Transaction();
        income.setType(Transaction.TYPE_INCOME);
        income.setAmountPaise(500000);
        income.setPaymentMethod(Transaction.PAYMENT_BANK_TRANSFER);
        assertEquals("+ ₹5,000", income.getAmountWithSignFormatted());
        assertEquals("Bank Transfer", income.getPaymentMethodLabel());

        Transaction expense = new Transaction();
        expense.setType(Transaction.TYPE_EXPENSE);
        expense.setAmountPaise(25075);
        expense.setPaymentMethod(Transaction.PAYMENT_UPI);
        assertEquals("- ₹250.75", expense.getAmountWithSignFormatted());
        assertEquals("UPI", expense.getPaymentMethodLabel());
    }
}
