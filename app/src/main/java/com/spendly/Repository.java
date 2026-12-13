package com.spendly;

import android.content.ContentValues;
import android.content.Context;
import java.util.Date;
import java.util.List;
import androidx.annotation.NonNull;

public class Repository {
    private TransactionDao transactionDao;
    private CategoryDao categoryDao;
    private BudgetDao budgetDao;
    private SavingsGoalDao savingsGoalDao;
    private SavingsContributionDao savingsContributionDao;
    private RecurringBillDao recurringBillDao;
    private UserProfileDao userProfileDao;
    private NotificationHistoryDao notificationHistoryDao;

    public Repository(Context context) {
        SpendlyDatabase db = SpendlyDatabase.getInstance(context);
        this.transactionDao = db.transactionDao();
        this.categoryDao = db.categoryDao();
        this.budgetDao = db.budgetDao();
        this.savingsGoalDao = db.savingsGoalDao();
        this.savingsContributionDao = db.savingsContributionDao();
        this.recurringBillDao = db.recurringBillDao();
        this.userProfileDao = db.userProfileDao();
        this.notificationHistoryDao = db.notificationHistoryDao();
    }

    // User Profile operations
    public UserProfile getUserProfile() {
        return userProfileDao.getUserProfile();
    }

    public void saveUserProfile(UserProfile profile) {
        userProfileDao.insert(profile);
        // Also ensure there's always a profile with id=1
        if (profile.getId() != 1) {
            profile.setId(1);
            userProfileDao.updateUserProfile(profile.getName(), profile.getMonthlyIncomePaise() / 100, profile.getThemePreference());
        }
    }

    // Transaction operations
    public void addTransaction(Transaction transaction) {
        long now = new Date().getTime();
        transaction.setDate(now);
        transaction.setCreatedAt(new Date(transaction.getDate()));
        transactionDao.insert(transaction);
        // Update budget spending after adding transaction
        updateBudgetAfterTransaction(transaction);
    }

    public void editTransaction(Transaction original, Transaction updated) {
        // Remove old transaction's impact on budget
        updateBudgetAfterDeletion(original);
        // Add new transaction
        addTransaction(updated);
    }

    public void deleteTransaction(int transactionId) {
        Transaction t = transactionDao.getTransactionById(transactionId);
        if (t != null) {
            updateBudgetAfterDeletion(t);
            transactionDao.deleteById(transactionId);
        }
    }

    public List<Transaction> getAllTransactions() {
        return transactionDao.getAllTransactions();
    }

    public List<Transaction> getTransactionsByType(int type) {
        return transactionDao.getTransactionsByType(type);
    }

    public List<Transaction> getTransactionsInRange(long startDate, long endDate) {
        return transactionDao.getTransactionsBetween(startDate, endDate);
    }

    public List<Transaction> searchTransactions(String keyword) {
        return transactionDao.searchTransactions(keyword);
    }

    public long getTotalIncome() {
        return transactionDao.getTotalAmountByType(Transaction.TYPE_INCOME);
    }

    public long getTotalExpenses() {
        return transactionDao.getTotalAmountByType(Transaction.TYPE_EXPENSE);
    }

    // Category operations
    public void addCategory(Category category) {
        categoryDao.insert(category);
    }

    public void deleteCategory(int categoryId) {
        categoryDao.deleteById(categoryId);
        // Delete transactions with this category
        transactionDao.deleteByCategory(categoryId);
    }

    public List<Category> getAllCategories() {
        return categoryDao.getAllCategories();
    }

    public List<Category> getCategoriesByType(String type) {
        return categoryDao.getCategoriesByType(type);
    }

    public Category getCategory(int categoryId) {
        return categoryDao.getCategoryById(categoryId);
    }

    // Budget operations
    public void saveOverallBudget(Budget budget) {
        budget.setCategoryId(0); // 0 means overall budget
        budgetDao.insert(budget);
    }

    public Budget getOverallBudget() {
        return budgetDao.getOverallBudget();
    }

    public void updateOverallBudget spentLimit(Budget budget) {
        budgetDao.updateBudget(budget.getId(), budget.getSpentPaise(), budget.getMonthlyLimitPaise());
    }

    public List<Budget> getAllBudgets() {
        return budgetDao.getAllBudgets();
    }

    // Savings Goal operations
    public void saveSavingsGoal(SavingsGoal goal) {
        savingsGoalDao.insert(goal);
    }

    public List<SavingsGoal> getAllGoals() {
        return savingsGoalDao.getAllGoals();
    }

    public SavingsGoal getGoal(int goalId) {
        return savingsGoalDao.getGoalById(goalId);
    }

    public void addContribution(SavingsContribution contribution) {
        savingsContributionDao.insert(contribution);
        // Update the goal's current amount
        SavingsGoal goal = savingsGoalDao.getGoalById(contribution.getGoalId());
        if (goal != null) {
            long current = goal.getCurrentAmountPaise() + contribution.getAmountPaise();
            goal.setCurrentAmountPaise(current);
            savingsGoalDao.updateGoal(goal.getId(), goal.getName(), goal.getTargetAmountPaise(), current, goal.getDeadline(), goal.isActive());
        }
    }

    public List<SavingsContribution> getContributionsByGoal(int goalId) {
        return savingsContributionDao.getContributionsByGoal(goalId);
    }

    // Recurring Bill operations
    public void addRecurringBill(RecurringBill bill) {
        recurringBillDao.insert(bill);
    }

    public List<RecurringBill> getAllBills() {
        return recurringBillDao.getAllBills();
    }

    public List<RecurringBill> getUnpaidBills() {
        return recurringBillDao.getUnpaidBills();
    }

    public RecurringBill getBill(int billId) {
        return recurringBillDao.getBillById(billId);
    }

    public void markBillAsPaid(int billId) {
        recurringBillDao.markBillAsPaid(billId, true);
    }

    public List<RecurringBill> getBillsByFrequency(int frequency) {
        return recurringBillDao.getBillsByFrequency(frequency);
    }

    public List<RecurringBill> getBillsInRange(long startDate, long endDate) {
        return recurringBillDao.getBillsInDateRange(startDate, endDate);
    }

    // Notification operations
    public void addNotification(NotificationHistory notification) {
        notificationHistoryDao.insert(notification);
    }

    public List<NotificationHistory> getAllNotifications() {
        return notificationHistoryDao.getAllNotifications();
    }

    public List<NotificationHistory> getUnreadNotifications() {
        return notificationHistoryDao.getUnreadNotifications();
    }

    public void markNotificationRead(int id) {
        notificationHistoryDao.markNotificationAsRead(id, true);
    }

    // Smart financial calculations

    /**
     * Calculate daily safe spending limit:
     * Remaining monthly budget / remaining days in month
     */
    public long calculateDailySpendingLimit() {
        Budget overallBudget = getOverallBudget();
        long spent = overallBudget.getSpentPaise();
        long limit = overallBudget.getMonthlyLimitPaise();
        long remaining = limit - spent;

        // Calculate remaining days in current month
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.DAY_OF_MONTH, calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH));
        long endOfMonth = calendar.getTimeInMillis();

        calendar.setTimeInMillis(new Date().getTime());
        long remainingDays = (endOfMonth - new Date().getTime()) / (1000 * 60 * 60 * 24) + 1;

        if (remainingDays <= 0) return 0;
        if (remaining <= 0) return 0;

        return remaining / remainingDays;
    }

    /**
     * Calculate monthly savings: Total income - total expenses
     */
    public long calculateMonthlySavings() {
        long income = getTotalIncome();
        long expenses = getTotalExpenses();
        return income - expenses;
    }

    /**
     * Get category spending analysis
     */
    public java.util.Map<String, Long> getCategorySpendingAnalysis(long startDate, long endDate) {
        java.util.Map<String, Long> categorySpending = new java.util.HashMap<>();
        List<Transaction> transactions = getTransactionsInRange(startDate, endDate);

        for (Transaction t : transactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                Category cat = getCategory(t.getCategoryId());
                if (cat != null) {
                    String categoryName = cat.getName();
                    long current = categorySpending.getOrDefault(categoryName, 0L);
                    categorySpending.put(categoryName, current + Math.abs(t.getAmountPaise()));
                }
            }
        }
        return categorySpending;
    }

    /**
     * Detect unusual spending increase compared to previous month
     */
    public boolean detectUnusualSpendingIncrease(long startDate, long endDate) {
        // Get current month spending
        long currentSpending = 0;
        List<Transaction> currentTransactions = getTransactionsInRange(startDate, endDate);
        for (Transaction t : currentTransactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                currentSpending += Math.abs(t.getAmountPaise());
            }
        }

        // Get previous month spending
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(startDate);
        cal.add(java.util.Calendar.MONTH, -1);
        long prevStart = cal.getTimeInMillis();
        cal.setTimeInMillis(startDate);
        cal.add(java.util.Calendar.MONTH, 0);
        long prevEnd = cal.getTimeInMillis() - 1; // last day of previous month

        // Handle edge case where startDate is beginning of month
        if (prevEnd < prevStart) {
            prevEnd = prevStart;
        }

        List<Transaction> prevTransactions = getTransactionsInRange(prevStart, prevEnd);
        long prevSpending = 0;
        for (Transaction t : prevTransactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                prevSpending += Math.abs(t.getAmountPaise());
            }
        }

        // If previous month had no spending and current month has, it's unusual
        if (prevSpending == 0 && currentSpending > 0) {
            return true;
        }

        // If both have spending, check for significant increase (50% or more)
        if (prevSpending > 0 && currentSpending > prevSpending * 1.5) {
            return true;
        }

        return false;
    }

    /**
     * End-of-month expense estimate based on transaction history
     */
    public long estimateEndOfMonthExpense() {
        long currentMonthStart = getCurrentMonthStart();
        long currentMonthEnd = getCurrentMonthEnd();

        // Get spending from beginning of month to now
        long spendingSoFar = 0;
        List<Transaction> thisMonthTransactions = getTransactionsInRange(currentMonthStart, new Date().getTime());
        for (Transaction t : thisMonthTransactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                spendingSoFar += Math.abs(t.getAmountPaise());
            }
        }

        // Average daily spending
        long now = new Date().getTime();
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(now);
        long daysInMonth = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
        long daysPassed = cal.get(java.util.Calendar.DAY_OF_MONTH);

        if (daysPassed == 0) return spendingSoFar;

        long avgDailySpending = spendingSoFar / daysPassed;
        long remainingDays = daysInMonth - daysPassed;

        return avgDailySpending * remainingDays + spendingSoFar;
    }

    private long getCurrentMonthStart() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.DAY_OF_MONTH, 1);
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private long getCurrentMonthEnd() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.DAY_OF_MONTH, cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH));
        cal.set(java.util.Calendar.HOUR_OF_DAY, 23);
        cal.set(java.util.Calendar.MINUTE, 59);
        cal.set(java.util.Calendar.SECOND, 59);
        cal.set(java.util.Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    /**
     * Update budget spending after adding a transaction
     */
    private void updateBudgetAfterTransaction(Transaction transaction) {
        if (transaction.getType() == Transaction.TYPE_EXPENSE) {
            Budget overallBudget = budgetDao.getOverallBudget();
            if (overallBudget != null) {
                long newSpent = overallBudget.getSpentPaise() + Math.abs(transaction.getAmountPaise());
                budgetDao.updateBudget(overallBudget.getId(), newSpent, overallBudget.getMonthlyLimitPaise());
            }
        }
    }

    /**
     * Update budget spending after deleting a transaction
     */
    private void updateBudgetAfterDeletion(Transaction transaction) {
        if (transaction.getType() == Transaction.TYPE_EXPENSE) {
            Budget overallBudget = budgetDao.getOverallBudget();
            if (overallBudget != null) {
                long newSpent = Math.max(0, overallBudget.getSpentPaise() - Math.abs(transaction.getAmountPaise()));
                budgetDao.updateBudget(overallBudget.getId(), newSpent, overallBudget.getMonthlyLimitPaise());
            }
        }
    }
}