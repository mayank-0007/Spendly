package com.spendly.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.spendly.R;
import com.spendly.Repository;
import com.spendly.Transaction;
import com.spendly.Category;
import com.spendly.SavingsGoal;
import com.spendly.RecurringBill;
import java.util.*;
import java.text.DecimalFormat;

public class InsightsFragment extends Fragment {

    private Repository repository;
    private List<Transaction> allTransactions;
    private List<Category> allCategories;
    private List<SavingsGoal> allGoals;
    private List<RecurringBill> unpaidBills;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_insights, container, false);

        repository = new Repository(requireContext());

        // Load data
        allTransactions = repository.getAllTransactions();
        allCategories = repository.getAllCategories();
        allGoals = repository.getAllGoals();
        unpaidBills = repository.getUnpaidBills();

        // Set up insights UI
        setupInsightsViews(view);

        return view;
    }

    private void setupInsightsViews(View view) {
        // Income vs Expense summary
        long totalIncome = repository.getTotalIncome();
        long totalExpenses = repository.getTotalExpenses();
        long savings = totalIncome - totalExpenses;

        TextView tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        TextView tvTotalExpenses = view.findViewById(R.id.tvTotalExpenses);
        TextView tvSavings = view.findViewById(R.id.tvSavings);

        if (tvTotalIncome != null) tvTotalIncome.setText(repository.formatCurrency(totalIncome));
        if (tvTotalExpenses != null) tvTotalExpenses.setText(repository.formatCurrency(totalExpenses));
        if (tvSavings != null) tvSavings.setText(repository.formatCurrency(savings));

        // Category-wise expense breakdown
        setupCategoryBreakdown(view);

        // Monthly comparison
        setupMonthlyComparison(view);

        // Weekly spending trend
        setupWeeklyTrend(view);

        // Highest expense categories
        setupHighestCategories(view);

        // Savings trend
        setupSavingsTrend(view);

        // Upcoming bills
        setupUpcomingBills(view);
    }

    private void setupCategoryBreakdown(View view) {
        // Get category spending analysis
        java.util.Map<String, Long> categorySpending = repository.getCategorySpendingAnalysis(
                getCurrentMonthStart(), getCurrentMonthEnd());

        // Simple text representation
        TextView tvCategoryBreakdown = view.findViewById(R.id.tvCategoryBreakdown);
        if (tvCategoryBreakdown != null) {
            if (categorySpending.isEmpty()) {
                tvCategoryBreakdown.setText("No expense data available");
            } else {
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<String, Long> entry : categorySpending.entrySet()) {
                    sb.append(entry.getKey())
                      .append(": ")
                      .append(repository.formatCurrency(entry.getValue()))
                      .append("\n");
                }
                tvCategoryBreakdown.setText(sb.toString());
            }
        }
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

    private void setupMonthlyComparison(View view) {
        long currentMonthStart = getCurrentMonthStart();
        long currentMonthEnd = getCurrentMonthEnd();

        // Get current month spending
        long currentSpending = 0;
        List<Transaction> currentTransactions = repository.getTransactionsInRange(currentMonthStart, currentMonthEnd);
        for (Transaction t : currentTransactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                currentSpending += Math.abs(t.getAmountPaise());
            }
        }

        // Get previous month spending
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(currentMonthStart);
        cal.add(java.util.Calendar.MONTH, -1);
        long prevMonthStart = cal.getTimeInMillis();
        cal.setTimeInMillis(currentMonthEnd);
        cal.add(java.util.Calendar.MONTH, -1);
        long prevMonthEnd = cal.getTimeInMillis();

        long prevSpending = 0;
        List<Transaction> prevTransactions = repository.getTransactionsInRange(prevMonthStart, prevMonthEnd);
        for (Transaction t : prevTransactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                prevSpending += Math.abs(t.getAmountPaise());
            }
        }

        TextView tvMonthlyComparison = view.findViewById(R.id.tvMonthlyComparison);
        if (tvMonthlyComparison != null) {
            if (prevSpending == 0) {
                tvMonthlyComparison.setText("Previous month: No spending data");
            } else {
                double change = ((double) currentSpending - prevSpending) / prevSpending * 100;
                String direction = change >= 0 ? "increase" : "decrease";
                tvMonthlyComparison.setText(
                        String.format("This month: ₹%.0f (%.1f%% %s from last month)",
                                currentSpending / 100.0, Math.abs(change), direction));
            }
        }
    }

    private void setupWeeklyTrend(View view) {
        // Get last 7 days of spending
        java.util.Calendar cal = java.util.Calendar.getInstance();
        long endDate = cal.getTimeInMillis();
        cal.add(java.util.Calendar.DAY_OF_MONTH, -6);
        long startDate = cal.getTimeInMillis();

        List<Transaction> weeklyTransactions = repository.getTransactionsInRange(startDate, endDate);

        // Group by day
        java.util.Map<Long, Long> dailySpending = new java.util.HashMap<>();
        for (Transaction t : weeklyTransactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                long dayKey = t.getDate() / (24 * 60 * 60 * 1000);
                dailySpending.put(dayKey, dailySpending.getOrDefault(dayKey, 0L) + Math.abs(t.getAmountPaise()));
            }
        }

        // Display weekly trend
        TextView tvWeeklyTrend = view.findViewById(R.id.tvWeeklyTrend);
        if (tvWeeklyTrend != null) {
            if (weeklyTransactions.isEmpty()) {
                tvWeeklyTrend.setText("No weekly transaction data");
            } else {
                long totalWeekly = 0;
                for (Long amount : dailySpending.values()) {
                    totalWeekly += amount;
                }
                tvWeeklyTrend.setText(
                        "Weekly spending: ₹" + String.format("%.2f", totalWeekly / 100.0));
            }
        }
    }

    private void setupHighestCategories(View view) {
        java.util.Map<String, Long> categorySpending = repository.getCategorySpendingAnalysis(
                getCurrentMonthStart(), getCurrentMonthEnd());

        TextView tvHighestCategories = view.findViewById(R.id.tvHighestCategories);
        if (tvHighestCategories != null) {
            if (categorySpending.isEmpty()) {
                tvHighestCategories.setText("No category data available");
            } else {
                // Sort by spending
                List<Map.Entry<String, Long>> sorted = new java.util.ArrayList<>(categorySpending.entrySet());
                sorted.sort((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()));

                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < Math.min(sorted.size(), 3); i++) {
                    Map.Entry<String, Long> entry = sorted.get(i);
                    sb.append(entry.getKey())
                      .append(": ")
                      .append(repository.formatCurrency(entry.getValue()))
                      .append("\n");
                }
                tvHighestCategories.setText(sb.toString());
            }
        }
    }

    private void setupSavingsTrend(View view) {
        long totalTarget = repository.getTotalTargetAmount();
        long totalCurrent = repository.getTotalCurrentAmount();

        TextView tvSavingsTrend = view.findViewById(R.id.tvSavingsTrend);
        if (tvSavingsTrend != null) {
            if (totalTarget == 0) {
                tvSavingsTrend.setText("No savings goals configured");
            } else {
                double percentage = (double) totalCurrent / totalTarget * 100;
                tvSavingsTrend.setText(
                        String.format("Savings: ₹%.0f / ₹%.0f (%.0f%%)",
                                totalCurrent / 100.0, totalTarget / 100.0, percentage));
            }
        }
    }

    private void setupUpcomingBills(View view) {
        unpaidBills = repository.getUnpaidBills();

        TextView tvUpcomingBills = view.findViewById(R.id.tvUpcomingBills);
        if (tvUpcomingBills != null) {
            if (unpaidBills.isEmpty()) {
                tvUpcomingBills.setText("No upcoming bills");
            } else {
                StringBuilder sb = new StringBuilder();
                for (RecurringBill bill : unpaidBills) {
                    sb.append(bill.getTitle())
                      .append(" - ")
                      .append(bill.getAmountFormatted())
                      .append(" (")
                      .append(bill.getFrequencyText())
                      .append(")\n");
                }
                tvUpcomingBills.setText(sb.toString());
            }
        }
    }
}