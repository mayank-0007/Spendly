package com.spendly.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.spendly.Budget;
import com.spendly.R;
import com.spendly.RecurringBill;
import com.spendly.Repository;
import com.spendly.Transaction;
import com.spendly.UserProfile;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private Repository repository;
    private TextView tvGreeting;
    private Button btnAlerts;
    private TextView tvTotalIncome;
    private TextView tvTotalExpenses;
    private TextView tvAvailableBalance;
    private TextView tvDailyLimit;
    private TextView tvMonthlySpending;
    private TextView tvRemainingBudget;
    private TextView tvTodaySpending;
    private TextView tvSavingsOverview;
    private TextView tvUpcomingBills;
    private TextView tvRecentTransactions;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        repository = new Repository(requireContext());

        tvGreeting = view.findViewById(R.id.tvGreeting);
        btnAlerts = view.findViewById(R.id.btnAlerts);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpenses = view.findViewById(R.id.tvTotalExpenses);
        tvAvailableBalance = view.findViewById(R.id.tvAvailableBalance);
        tvDailyLimit = view.findViewById(R.id.tvDailyLimit);
        tvMonthlySpending = view.findViewById(R.id.tvMonthlySpending);
        tvRemainingBudget = view.findViewById(R.id.tvRemainingBudget);
        tvTodaySpending = view.findViewById(R.id.tvTodaySpending);
        tvSavingsOverview = view.findViewById(R.id.tvSavingsOverview);
        tvUpcomingBills = view.findViewById(R.id.tvUpcomingBills);
        tvRecentTransactions = view.findViewById(R.id.tvRecentTransactions);

        btnAlerts.setOnClickListener(v ->
                AlertsDialogHelper.showAlertsDialog(requireContext(), repository, this::updateAlertBadge));

        loadData();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (repository != null) {
            loadData();
        }
    }

    private void loadData() {
        UserProfile userProfile = repository.getUserProfile();
        String name = (userProfile != null && userProfile.getName() != null && !userProfile.getName().trim().isEmpty())
                ? userProfile.getName() : "User";
        tvGreeting.setText("Hello, " + name);

        long totalIncome = repository.getTotalIncome();
        long totalExpenses = repository.getTotalExpenses();
        long availableBalance = totalIncome - totalExpenses;

        tvTotalIncome.setText(repository.formatCurrency(totalIncome));
        tvTotalExpenses.setText(repository.formatCurrency(totalExpenses));
        tvAvailableBalance.setText(repository.formatCurrency(availableBalance));

        long monthlySpending = repository.getCurrentMonthExpenses();
        tvMonthlySpending.setText(repository.formatCurrency(monthlySpending));

        long todaySpending = getTodaysSpending();
        tvTodaySpending.setText(repository.formatCurrency(todaySpending));

        Budget overallBudget = repository.getOverallBudget();
        if (overallBudget != null && overallBudget.getMonthlyLimitPaise() > 0) {
            long remaining = overallBudget.getRemainingPaise();
            if (remaining >= 0) {
                tvRemainingBudget.setText(repository.formatCurrency(remaining) + " remaining of " +
                        repository.formatCurrency(overallBudget.getMonthlyLimitPaise()));
                tvRemainingBudget.setTextColor(ContextCompat.getColor(requireContext(),
                        overallBudget.isNearThreshold() ? R.color.spendly_warning : R.color.spendly_income));
            } else {
                tvRemainingBudget.setText("Over budget by " + repository.formatCurrency(Math.abs(remaining)));
                tvRemainingBudget.setTextColor(ContextCompat.getColor(requireContext(), R.color.spendly_expense));
            }
            long dailyLimit = repository.calculateDailySpendingLimit();
            tvDailyLimit.setText("Daily safe spending limit: " + repository.formatCurrency(dailyLimit) + "/day");
        } else {
            tvRemainingBudget.setText("No monthly budget set");
            tvRemainingBudget.setTextColor(ContextCompat.getColor(requireContext(), R.color.spendly_text_secondary));
            tvDailyLimit.setText("Set a monthly budget in Plan tab for daily safe limit");
        }

        long totalSavingsCurrent = repository.getTotalCurrentAmount();
        long totalSavingsTarget = repository.getTotalTargetAmount();
        if (totalSavingsTarget > 0) {
            double percentage = Math.min(100.0, (double) totalSavingsCurrent / totalSavingsTarget * 100.0);
            tvSavingsOverview.setText(String.format(Locale.getDefault(),
                    "%s / %s (%.0f%%)",
                    repository.formatCurrency(totalSavingsCurrent),
                    repository.formatCurrency(totalSavingsTarget),
                    percentage));
        } else {
            tvSavingsOverview.setText("No active savings goals");
        }

        tvUpcomingBills.setText(getUpcomingBillsText());
        tvRecentTransactions.setText(getRecentTransactionsText());
        updateAlertBadge();
    }

    private void updateAlertBadge() {
        repository.checkAndGenerateAlerts();
        int unreadCount = repository.getUnreadNotifications().size();
        btnAlerts.setText("Alerts (" + unreadCount + ")");
    }

    private long getTodaysSpending() {
        long startOfDay = getStartOfDay();
        long endOfDay = startOfDay + 24L * 60 * 60 * 1000 - 1;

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
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private String getUpcomingBillsText() {
        List<RecurringBill> unpaidBills = repository.getUnpaidBills();
        if (unpaidBills.isEmpty()) {
            return "No upcoming unpaid bills";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM", Locale.getDefault());
        StringBuilder sb = new StringBuilder();
        int count = Math.min(3, unpaidBills.size());
        for (int i = 0; i < count; i++) {
            RecurringBill bill = unpaidBills.get(i);
            sb.append("• ").append(bill.getTitle())
                    .append(" (").append(bill.getAmountFormatted()).append(")")
                    .append(" — Due ").append(sdf.format(new Date(bill.getDueDate())));
            if (i < count - 1) sb.append("\n");
        }
        return sb.toString();
    }

    private String getRecentTransactionsText() {
        List<Transaction> all = repository.getAllTransactions();
        if (all.isEmpty()) {
            return "No transactions yet. Tap Transactions to add one.";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM", Locale.getDefault());
        StringBuilder sb = new StringBuilder();
        int count = Math.min(5, all.size());
        for (int i = 0; i < count; i++) {
            Transaction t = all.get(i);
            sb.append(t.getTitle())
                    .append("  •  ")
                    .append(t.getAmountWithSignFormatted())
                    .append("  (").append(sdf.format(new Date(t.getDate()))).append(")");
            if (i < count - 1) sb.append("\n");
        }
        return sb.toString();
    }
}
