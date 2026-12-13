package com.spendly.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import com.spendly.R;
import com.spendly.Repository;
import com.spendly.SpendlyDatabase;
import com.spendly.Transaction;
import com.spendly.UserProfile;
import com.spendly.Category;
import com.spendly.Budget;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private Repository repository;
    private TextView tvTotalIncome;
    private TextView tvTotalExpenses;
    private TextView tvAvailableBalance;
    private TextView tvRemainingBudget;
    private TextView tvTodaySpending;
    private TextView tvSavingsOverview;
    private TextView tvUpcomingBills;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Initialize repository
        repository = new Repository(requireContext());

        // Initialize views
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpenses = view.findViewById(R.id.tvTotalExpenses);
        tvAvailableBalance = view.findViewById(R.id.tvAvailableBalance);
        tvRemainingBudget = view.findViewById(R.id.tvRemainingBudget);
        tvTodaySpending = view.findViewById(R.id.tvTodaySpending);
        tvSavingsOverview = view.findViewById(R.id.tvSavingsOverview);
        tvUpcomingBills = view.findViewById(R.id.tvUpcomingBills);

        // Set up observers for data changes
        setupDataObservers();

        // Load initial data
        loadData();

        return view;
    }

    private void setupDataObservers() {
        // Observe user profile changes
        repository.getUserProfile().observe(getViewLifecycleOwner(), userProfile -> {
            // User profile updated - refresh data
            loadData();
        });

        // Observe transactions changes
        repository.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            loadData();
        });

        // Observe budget changes
        repository.getOverallBudget().observe(getViewLifecycleOwner(), budget -> {
            loadData();
        });

        // Observe savings goals
        repository.getAllGoals().observe(getViewLifecycleOwner(), goals -> {
            loadData();
        });
    }

    private void loadData() {
        // Get user profile
        UserProfile userProfile = repository.getUserProfile();
        if (userProfile != null) {
            long monthlyIncome = userProfile.getMonthlyIncomePaise();
            tvTotalIncome.setText(formatCurrency(monthlyIncome));
        }

        // Get total expenses
        long totalExpenses = repository.getTotalExpenses();
        tvTotalExpenses.setText(formatCurrency(totalExpenses));

        // Calculate available balance: income - expenses
        long availableBalance = totalExpenses > 0 ? 0 : -totalExpenses; // Simplified
        // Actually: balance = income - expenses
        long monthlyIncome = repository.getTotalIncome();
        availableBalance = monthlyIncome - totalExpenses;
        tvAvailableBalance.setText(formatCurrency(availableBalance));

        // Get overall budget and calculate remaining
        Budget overallBudget = repository.getOverallBudget();
        if (overallBudget != null) {
            long remaining = overallBudget.getRemainingPaise();
            tvRemainingBudget.setText(formatCurrency(remaining) + " remaining");
        } else {
            tvRemainingBudget.setText("₹0.00 remaining");
        }

        // Today's spending
        long todaySpending = getTodaysSpending();
        tvTodaySpending.setText(formatCurrency(todaySpending));

        // Savings overview
        long totalSavingsCurrent = repository.getTotalCurrentAmount();
        long totalSavingsTarget = repository.getTotalTargetAmount();
        if (totalSavingsTarget > 0) {
            double percentage = (double) totalSavingsCurrent / totalSavingsTarget * 100;
            tvSavingsOverview.setText(String.format(Locale.getDefault(), "Savings: ₹%.0f (%.0f%%)", totalSavingsCurrent / 100.0, percentage));
        } else {
            tvSavingsOverview.setText("No savings goals");
        }

        // Upcoming bills
        String upcomingBills = getUpcomingBillsText();
        tvUpcomingBills.setText(upcomingBills);
    }

    private long getTodaysSpending() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        long startOfDay = getStartOfDay();
        long endOfDay = startOfDay + 24 * 60 * 60 * 1000 - 1;

        List<Transaction> todayTransactions = repository.getTransactionsInRange(startOfDay, endOfDay);
        long total = 0;
        for (Transaction t : todayTransactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                total += Math.abs(t.getAmountPaise());
            }
        }
        return total;
    }

    private long getStartOfDay() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0);
        calendar.set(java.util.Calendar.MINUTE, 0);
        calendar.set(java.util.Calendar.SECOND, 0);
        calendar.set(java.util.Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private String getUpcomingBillsText() {
        List<RecurringBill> unpaidBills = repository.getUnpaidBills();
        if (unpaidBills.isEmpty()) {
            return "No upcoming bills";
        }

        StringBuilder sb = new StringBuilder();
        for (RecurringBill bill : unpaidBills) {
            sb.append(bill.getTitle())
              .append(" - ")
              .append(bill.getAmountFormatted())
              .append("\n");
        }
        return sb.toString().trim();
    }

    private String formatCurrency(long amountPaise) {
        if (amountPaise % 100 == 0) {
            return "₹" + (amountPaise / 100);
        } else {
            return "₹" + String.format(Locale.getDefault(), "%.2f", amountPaise / 100.0);
        }
    }
}