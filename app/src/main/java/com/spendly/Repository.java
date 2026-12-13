package com.spendly;

import android.content.Context;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Repository {
    private final SpendlyDatabase db;
    private final TransactionDao transactionDao;
    private final CategoryDao categoryDao;
    private final BudgetDao budgetDao;
    private final SavingsGoalDao savingsGoalDao;
    private final SavingsContributionDao savingsContributionDao;
    private final RecurringBillDao recurringBillDao;
    private final UserProfileDao userProfileDao;
    private final NotificationHistoryDao notificationHistoryDao;

    public Repository(Context context) {
        this(SpendlyDatabase.getInstance(context));
    }

    public Repository(SpendlyDatabase db) {
        this.db = db;
        this.transactionDao = db.transactionDao();
        this.categoryDao = db.categoryDao();
        this.budgetDao = db.budgetDao();
        this.savingsGoalDao = db.savingsGoalDao();
        this.savingsContributionDao = db.savingsContributionDao();
        this.recurringBillDao = db.recurringBillDao();
        this.userProfileDao = db.userProfileDao();
        this.notificationHistoryDao = db.notificationHistoryDao();
        ensureDefaults();
    }

    public SpendlyDatabase getDatabase() {
        return db;
    }

    public String formatCurrency(long amountPaise) {
        return CurrencyUtils.formatPaise(amountPaise);
    }

    private void ensureDefaults() {
        if (userProfileDao.getUserProfile() == null) {
            UserProfile profile = new UserProfile();
            profile.setId(1);
            profile.setName("User");
            profile.setMonthlyIncomePaise(0);
            profile.setThemePreference(0);
            userProfileDao.insert(profile);
        }
        if (categoryDao.getAllCategories().isEmpty()) {
            seedDefaultCategories();
        }
    }

    private void seedDefaultCategories() {
        categoryDao.insert(new Category("Salary", android.R.color.holo_green_dark, "income"));
        categoryDao.insert(new Category("Freelance", android.R.color.holo_green_light, "income"));
        categoryDao.insert(new Category("Investment", android.R.color.holo_blue_dark, "income"));
        categoryDao.insert(new Category("Other Income", android.R.color.holo_blue_light, "income"));

        categoryDao.insert(new Category("Food & Dining", android.R.color.holo_orange_dark, "expense"));
        categoryDao.insert(new Category("Transport", android.R.color.holo_blue_light, "expense"));
        categoryDao.insert(new Category("Shopping", android.R.color.holo_purple, "expense"));
        categoryDao.insert(new Category("Bills & Utilities", android.R.color.holo_red_light, "expense"));
        categoryDao.insert(new Category("Healthcare", android.R.color.holo_red_dark, "expense"));
        categoryDao.insert(new Category("Entertainment", android.R.color.holo_orange_light, "expense"));
        categoryDao.insert(new Category("Education", android.R.color.holo_blue_dark, "expense"));
        categoryDao.insert(new Category("Others", android.R.color.darker_gray, "expense"));
    }

    // User Profile operations
    public UserProfile getUserProfile() {
        UserProfile profile = userProfileDao.getUserProfile();
        if (profile == null) {
            profile = new UserProfile();
            userProfileDao.insert(profile);
        }
        return profile;
    }

    public void saveUserProfile(UserProfile profile) {
        if (profile == null) return;
        profile.setId(1);
        userProfileDao.insert(profile);
    }

    // Transaction operations
    public long addTransaction(Transaction transaction) {
        if (transaction == null) return -1;
        long now = System.currentTimeMillis();
        if (transaction.getDate() <= 0) {
            transaction.setDate(now);
        }
        if (transaction.getCreatedAt() == null) {
            transaction.setCreatedAt(new Date(transaction.getDate()));
        }
        transaction.setAmountPaise(Math.abs(transaction.getAmountPaise()));
        long id = transactionDao.insert(transaction);
        recalculateBudgetsForCurrentMonth();
        checkAndGenerateAlerts();
        return id;
    }

    public void editTransaction(Transaction original, Transaction updated) {
        if (updated == null) return;
        if (original != null && original.getId() > 0) {
            updated.setId(original.getId());
        }
        if (updated.getDate() <= 0) {
            updated.setDate(System.currentTimeMillis());
        }
        if (updated.getCreatedAt() == null) {
            updated.setCreatedAt(new Date(updated.getDate()));
        }
        updated.setAmountPaise(Math.abs(updated.getAmountPaise()));
        transactionDao.update(updated);
        recalculateBudgetsForCurrentMonth();
        checkAndGenerateAlerts();
    }

    public void deleteTransaction(int transactionId) {
        if (transactionId <= 0) return;
        transactionDao.deleteById(transactionId);
        recalculateBudgetsForCurrentMonth();
    }

    public void deleteAllTransactions() {
        transactionDao.deleteAll();
        recalculateBudgetsForCurrentMonth();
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
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTransactions();
        }
        return transactionDao.searchTransactions(keyword.trim());
    }

    public List<Transaction> getFilteredTransactions(String keyword, int typeFilter, int categoryIdFilter, long startDate, long endDate) {
        List<Transaction> base = (keyword != null && !keyword.trim().isEmpty())
                ? searchTransactions(keyword)
                : getAllTransactions();
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : base) {
            if (typeFilter != -1 && t.getType() != typeFilter) continue;
            if (categoryIdFilter > 0 && t.getCategoryId() != categoryIdFilter) continue;
            if (startDate > 0 && t.getDate() < startDate) continue;
            if (endDate > 0 && t.getDate() > endDate) continue;
            result.add(t);
        }
        return result;
    }

    public long getTotalIncome() {
        return transactionDao.getTotalAmountByType(Transaction.TYPE_INCOME);
    }

    public long getTotalExpenses() {
        return transactionDao.getTotalAmountByType(Transaction.TYPE_EXPENSE);
    }

    public long getCurrentMonthIncome() {
        return transactionDao.getTotalAmountByTypeInRange(Transaction.TYPE_INCOME, getCurrentMonthStart(), getCurrentMonthEnd());
    }

    public long getCurrentMonthExpenses() {
        return transactionDao.getTotalAmountByTypeInRange(Transaction.TYPE_EXPENSE, getCurrentMonthStart(), getCurrentMonthEnd());
    }

    // Category operations
    public long addCategory(Category category) {
        return categoryDao.insert(category);
    }

    public void deleteCategory(int categoryId) {
        categoryDao.deleteById(categoryId);
        transactionDao.deleteByCategory(categoryId);
        recalculateBudgetsForCurrentMonth();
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
        if (budget == null) return;
        Budget existing = budgetDao.getOverallBudget();
        long spent = getCurrentMonthExpenses();
        if (existing != null) {
            existing.setMonthlyLimitPaise(Math.max(0L, budget.getMonthlyLimitPaise()));
            existing.setSpentPaise(spent);
            existing.setMonthStart(getCurrentMonthStart());
            existing.setMonthEnd(getCurrentMonthEnd());
            budgetDao.insert(existing);
        } else {
            budget.setCategoryId(0);
            budget.setSpentPaise(spent);
            budget.setMonthStart(getCurrentMonthStart());
            budget.setMonthEnd(getCurrentMonthEnd());
            budgetDao.insert(budget);
        }
        checkAndGenerateAlerts();
    }

    public void saveCategoryBudget(int categoryId, long monthlyLimitPaise) {
        if (categoryId <= 0) return;
        Budget existing = budgetDao.getBudgetByCategory(categoryId);
        long spent = transactionDao.getTotalAmountByCategoryInRange(
                Transaction.TYPE_EXPENSE, categoryId, getCurrentMonthStart(), getCurrentMonthEnd());
        if (existing != null) {
            existing.setMonthlyLimitPaise(Math.max(0L, monthlyLimitPaise));
            existing.setSpentPaise(spent);
            existing.setMonthStart(getCurrentMonthStart());
            existing.setMonthEnd(getCurrentMonthEnd());
            budgetDao.insert(existing);
        } else {
            Budget budget = new Budget();
            budget.setCategoryId(categoryId);
            budget.setMonthlyLimitPaise(Math.max(0L, monthlyLimitPaise));
            budget.setSpentPaise(spent);
            budget.setMonthStart(getCurrentMonthStart());
            budget.setMonthEnd(getCurrentMonthEnd());
            budgetDao.insert(budget);
        }
        checkAndGenerateAlerts();
    }

    public void deleteBudget(int budgetId) {
        budgetDao.deleteById(budgetId);
    }

    public Budget getOverallBudget() {
        return budgetDao.getOverallBudget();
    }

    public Budget getBudgetByCategory(int categoryId) {
        return budgetDao.getBudgetByCategory(categoryId);
    }

    public void updateOverallBudget(Budget budget) {
        if (budget == null) return;
        budgetDao.updateBudget(budget.getId(), budget.getSpentPaise(), budget.getMonthlyLimitPaise());
    }

    public List<Budget> getAllBudgets() {
        return budgetDao.getAllBudgets();
    }

    public void recalculateBudgetsForCurrentMonth() {
        long start = getCurrentMonthStart();
        long end = getCurrentMonthEnd();
        List<Budget> budgets = budgetDao.getAllBudgets();
        for (Budget b : budgets) {
            long spent;
            if (b.getCategoryId() == 0) {
                spent = transactionDao.getTotalAmountByTypeInRange(Transaction.TYPE_EXPENSE, start, end);
            } else {
                spent = transactionDao.getTotalAmountByCategoryInRange(Transaction.TYPE_EXPENSE, b.getCategoryId(), start, end);
            }
            budgetDao.updateBudget(b.getId(), spent, b.getMonthlyLimitPaise());
        }
    }

    // Savings Goal operations
    public long saveSavingsGoal(SavingsGoal goal) {
        if (goal == null) return -1;
        return savingsGoalDao.insert(goal);
    }

    public void updateSavingsGoal(SavingsGoal goal) {
        if (goal == null) return;
        savingsGoalDao.updateGoal(
                goal.getId(),
                goal.getName(),
                goal.getTargetAmountPaise(),
                goal.getCurrentAmountPaise(),
                goal.getDeadline(),
                goal.isActive()
        );
    }

    public void deleteSavingsGoal(int goalId) {
        savingsContributionDao.deleteByGoalId(goalId);
        savingsGoalDao.deleteById(goalId);
    }

    public List<SavingsGoal> getAllGoals() {
        return savingsGoalDao.getAllGoals();
    }

    public SavingsGoal getGoal(int goalId) {
        return savingsGoalDao.getGoalById(goalId);
    }

    public long getTotalCurrentAmount() {
        return savingsGoalDao.getTotalCurrentAmount();
    }

    public long getTotalTargetAmount() {
        return savingsGoalDao.getTotalTargetAmount();
    }

    public void addContribution(SavingsContribution contribution) {
        if (contribution == null || contribution.getAmountPaise() <= 0) return;
        savingsContributionDao.insert(contribution);
        SavingsGoal goal = savingsGoalDao.getGoalById(contribution.getGoalId());
        if (goal != null) {
            long current = goal.getCurrentAmountPaise() + contribution.getAmountPaise();
            goal.setCurrentAmountPaise(current);
            savingsGoalDao.updateGoal(goal.getId(), goal.getName(), goal.getTargetAmountPaise(), current, goal.getDeadline(), goal.isActive());
            if (goal.isCompleted()) {
                addNotificationIfNew(
                        "Savings Goal Reached: " + goal.getName(),
                        "Congratulations! You reached your target of " + formatCurrency(goal.getTargetAmountPaise()) + ".",
                        NotificationHistory.TYPE_SAVINGS
                );
            }
        }
    }

    public List<SavingsContribution> getContributionsByGoal(int goalId) {
        return savingsContributionDao.getContributionsByGoal(goalId);
    }

    // Recurring Bill operations
    public long addRecurringBill(RecurringBill bill) {
        if (bill == null) return -1;
        long id = recurringBillDao.insert(bill);
        checkAndGenerateAlerts();
        return id;
    }

    public void updateRecurringBill(RecurringBill bill) {
        if (bill == null) return;
        recurringBillDao.update(bill);
    }

    public void deleteRecurringBill(int billId) {
        recurringBillDao.deleteById(billId);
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

    public void setBillPaidStatus(int billId, boolean paid) {
        recurringBillDao.markBillAsPaid(billId, paid);
    }

    public List<RecurringBill> getBillsByFrequency(int frequency) {
        return recurringBillDao.getBillsByFrequency(frequency);
    }

    public List<RecurringBill> getBillsInRange(long startDate, long endDate) {
        return recurringBillDao.getBillsInDateRange(startDate, endDate);
    }

    // Notification operations
    public long addNotification(NotificationHistory notification) {
        return notificationHistoryDao.insert(notification);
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

    public void clearAllNotifications() {
        notificationHistoryDao.clearAllNotifications();
    }

    public void checkAndGenerateAlerts() {
        Budget overall = getOverallBudget();
        if (overall != null && overall.getMonthlyLimitPaise() > 0) {
            if (overall.isOverBudget()) {
                addNotificationIfNew(
                        "Monthly Budget Exceeded",
                        "You have spent " + formatCurrency(overall.getSpentPaise()) +
                                " against your limit of " + formatCurrency(overall.getMonthlyLimitPaise()) + ".",
                        NotificationHistory.TYPE_OVERSPENDING
                );
            } else if (overall.isNearThreshold()) {
                addNotificationIfNew(
                        "Budget Warning (80%+ Used)",
                        String.format(java.util.Locale.US, "You have used %.1f%% of your monthly budget.", overall.getPercentageUsed()),
                        NotificationHistory.TYPE_BUDGET
                );
            }
        }

        List<Budget> allBudgets = getAllBudgets();
        for (Budget b : allBudgets) {
            if (b.getCategoryId() <= 0 || b.getMonthlyLimitPaise() <= 0) continue;
            Category cat = getCategory(b.getCategoryId());
            String catName = cat != null ? cat.getName() : "Category";
            if (b.isOverBudget()) {
                addNotificationIfNew(
                        catName + " Budget Exceeded",
                        "Spent " + formatCurrency(b.getSpentPaise()) + " of " + formatCurrency(b.getMonthlyLimitPaise()) + ".",
                        NotificationHistory.TYPE_OVERSPENDING
                );
            } else if (b.isNearThreshold()) {
                addNotificationIfNew(
                        catName + " Budget Warning",
                        String.format(java.util.Locale.US, "%.1f%% of %s budget used.", b.getPercentageUsed(), catName),
                        NotificationHistory.TYPE_BUDGET
                );
            }
        }

        long now = System.currentTimeMillis();
        long threeDaysLater = now + 3L * 24 * 60 * 60 * 1000;
        List<RecurringBill> unpaidBills = getUnpaidBills();
        for (RecurringBill bill : unpaidBills) {
            if (bill.getDueDate() <= threeDaysLater) {
                String status = bill.getDueDate() < now ? "Overdue Bill: " : "Upcoming Bill: ";
                addNotificationIfNew(
                        status + bill.getTitle(),
                        bill.getTitle() + " (" + bill.getAmountFormatted() + ") is due.",
                        NotificationHistory.TYPE_BILL
                );
            }
        }
    }

    private void addNotificationIfNew(String title, String message, int type) {
        List<NotificationHistory> unread = notificationHistoryDao.getUnreadNotifications();
        for (NotificationHistory n : unread) {
            if (title.equals(n.getTitle())) {
                return;
            }
        }
        NotificationHistory notification = new NotificationHistory();
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setTimestamp(System.currentTimeMillis());
        notification.setRead(false);
        notificationHistoryDao.insert(notification);
    }

    // Smart financial calculations

    /**
     * Calculate daily safe spending limit:
     * Remaining monthly budget / remaining days in month (inclusive of today).
     */
    public long calculateDailySpendingLimit() {
        Budget overallBudget = getOverallBudget();
        if (overallBudget == null || overallBudget.getMonthlyLimitPaise() <= 0) {
            return 0;
        }
        long spent = overallBudget.getSpentPaise();
        long limit = overallBudget.getMonthlyLimitPaise();
        long remaining = limit - spent;
        if (remaining <= 0) return 0;

        Calendar cal = Calendar.getInstance();
        int totalDaysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        int today = cal.get(Calendar.DAY_OF_MONTH);
        int remainingDays = totalDaysInMonth - today + 1;
        if (remainingDays <= 0) return 0;

        return remaining / remainingDays;
    }

    /**
     * Calculate monthly savings: Total income - total expenses
     */
    public long calculateMonthlySavings() {
        return getTotalIncome() - getTotalExpenses();
    }

    /**
     * Get category spending analysis for a date range.
     */
    public Map<String, Long> getCategorySpendingAnalysis(long startDate, long endDate) {
        Map<String, Long> categorySpending = new HashMap<>();
        List<Transaction> transactions = getTransactionsInRange(startDate, endDate);

        for (Transaction t : transactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                Category cat = getCategory(t.getCategoryId());
                String categoryName = cat != null ? cat.getName() : "Others";
                long current = categorySpending.containsKey(categoryName) ? categorySpending.get(categoryName) : 0L;
                categorySpending.put(categoryName, current + Math.abs(t.getAmountPaise()));
            }
        }
        return categorySpending;
    }

    /**
     * Detect unusual spending increase (>= 50% higher than previous month).
     */
    public boolean detectUnusualSpendingIncrease(long startDate, long endDate) {
        long currentSpending = 0;
        List<Transaction> currentTransactions = getTransactionsInRange(startDate, endDate);
        for (Transaction t : currentTransactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                currentSpending += Math.abs(t.getAmountPaise());
            }
        }

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(startDate);
        cal.add(Calendar.MONTH, -1);
        long prevStart = cal.getTimeInMillis();
        long prevEnd = startDate - 1;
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

        if (prevSpending == 0 && currentSpending > 0) {
            return true;
        }
        return prevSpending > 0 && currentSpending > prevSpending * 1.5;
    }

    /**
     * End-of-month expense estimate based on current month's average daily spending.
     */
    public long estimateEndOfMonthExpense() {
        long currentMonthStart = getCurrentMonthStart();
        long spendingSoFar = 0;
        List<Transaction> thisMonthTransactions = getTransactionsInRange(currentMonthStart, System.currentTimeMillis());
        for (Transaction t : thisMonthTransactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                spendingSoFar += Math.abs(t.getAmountPaise());
            }
        }

        Calendar cal = Calendar.getInstance();
        long daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        long daysPassed = cal.get(Calendar.DAY_OF_MONTH);

        if (daysPassed <= 0) return spendingSoFar;

        long avgDailySpending = spendingSoFar / daysPassed;
        long remainingDays = Math.max(0L, daysInMonth - daysPassed);

        return avgDailySpending * remainingDays + spendingSoFar;
    }

    public long getCurrentMonthStart() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public long getCurrentMonthEnd() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    public void resetAllData() {
        transactionDao.deleteAll();
        budgetDao.deleteAll();
        savingsContributionDao.deleteAll();
        savingsGoalDao.deleteAll();
        recurringBillDao.deleteAll();
        notificationHistoryDao.clearAllNotifications();
        userProfileDao.deleteAll();
        ensureDefaults();
    }
}
