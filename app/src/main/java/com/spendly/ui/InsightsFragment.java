package com.spendly.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.spendly.R;
import com.spendly.RecurringBill;
import com.spendly.Repository;
import com.spendly.Transaction;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class InsightsFragment extends Fragment {

    private Repository repository;
    private View rootView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_insights, container, false);
        repository = new Repository(requireContext());
        refreshInsights();
        return rootView;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (repository != null && rootView != null) {
            refreshInsights();
        }
    }

    private void refreshInsights() {
        long totalIncome = repository.getTotalIncome();
        long totalExpenses = repository.getTotalExpenses();
        long savings = totalIncome - totalExpenses;

        TextView tvTotalIncome = rootView.findViewById(R.id.tvTotalIncome);
        TextView tvTotalExpenses = rootView.findViewById(R.id.tvTotalExpenses);
        TextView tvSavings = rootView.findViewById(R.id.tvSavings);
        TextView tvMonthEstimate = rootView.findViewById(R.id.tvMonthEstimate);

        tvTotalIncome.setText(repository.formatCurrency(totalIncome));
        tvTotalExpenses.setText(repository.formatCurrency(totalExpenses));
        tvSavings.setText("Net Savings: " + repository.formatCurrency(savings));
        tvSavings.setTextColor(ContextCompat.getColor(requireContext(),
                savings >= 0 ? R.color.spendly_income : R.color.spendly_expense));

        long estimate = repository.estimateEndOfMonthExpense();
        tvMonthEstimate.setText("Estimated month-end spend: " + repository.formatCurrency(estimate));

        SpendlyBarChartView chartOverview = rootView.findViewById(R.id.chartOverview);
        List<SpendlyBarChartView.BarEntry> overviewEntries = new ArrayList<>();
        overviewEntries.add(new SpendlyBarChartView.BarEntry("Income", totalIncome, R.color.spendly_income));
        overviewEntries.add(new SpendlyBarChartView.BarEntry("Expenses", totalExpenses, R.color.spendly_expense));
        overviewEntries.add(new SpendlyBarChartView.BarEntry("Savings", Math.max(0L, savings), R.color.spendly_sage_primary));
        chartOverview.setData(overviewEntries);

        setupMonthlyComparison();
        setupWeeklyTrend();
        setupCategoryBreakdown();
        setupSavingsTrend();
        setupUpcomingBills();
    }

    private void setupMonthlyComparison() {
        long currentMonthStart = repository.getCurrentMonthStart();
        long currentMonthEnd = repository.getCurrentMonthEnd();

        long currentSpending = 0;
        for (Transaction t : repository.getTransactionsInRange(currentMonthStart, currentMonthEnd)) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                currentSpending += Math.abs(t.getAmountPaise());
            }
        }

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(currentMonthStart);
        cal.add(Calendar.MONTH, -1);
        long prevMonthStart = cal.getTimeInMillis();
        long prevMonthEnd = currentMonthStart - 1;

        long prevSpending = 0;
        for (Transaction t : repository.getTransactionsInRange(prevMonthStart, prevMonthEnd)) {
            if (t.getType() == Transaction.TYPE_EXPENSE) {
                prevSpending += Math.abs(t.getAmountPaise());
            }
        }

        TextView tvMonthlyComparison = rootView.findViewById(R.id.tvMonthlyComparison);
        if (prevSpending == 0) {
            tvMonthlyComparison.setText("This month: " + repository.formatCurrency(currentSpending)
                    + " (no prior month data)");
        } else {
            double change = ((double) currentSpending - prevSpending) / prevSpending * 100.0;
            String direction = change >= 0 ? "increase" : "decrease";
            tvMonthlyComparison.setText(String.format(Locale.getDefault(),
                    "This month: %s (%.1f%% %s vs last month)",
                    repository.formatCurrency(currentSpending), Math.abs(change), direction));
        }
    }

    private void setupWeeklyTrend() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long endDate = cal.getTimeInMillis();

        cal.add(Calendar.DAY_OF_MONTH, -6);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long startDate = cal.getTimeInMillis();

        List<Transaction> weeklyTransactions = repository.getTransactionsInRange(startDate, endDate);
        long[] dayTotals = new long[7];
        String[] dayLabels = new String[7];
        SimpleDateFormat dayFmt = new SimpleDateFormat("EEE", Locale.getDefault());

        for (int i = 0; i < 7; i++) {
            Calendar dayCal = Calendar.getInstance();
            dayCal.setTimeInMillis(startDate);
            dayCal.add(Calendar.DAY_OF_MONTH, i);
            dayLabels[i] = dayFmt.format(dayCal.getTime());
        }

        long totalWeekly = 0;
        for (Transaction t : weeklyTransactions) {
            if (t.getType() == Transaction.TYPE_EXPENSE && t.getDate() >= startDate) {
                int dayIndex = (int) ((t.getDate() - startDate) / (24L * 60 * 60 * 1000));
                if (dayIndex >= 0 && dayIndex < 7) {
                    long amt = Math.abs(t.getAmountPaise());
                    dayTotals[dayIndex] += amt;
                    totalWeekly += amt;
                }
            }
        }

        TextView tvWeeklyTrend = rootView.findViewById(R.id.tvWeeklyTrend);
        tvWeeklyTrend.setText("Last 7 Days Spending (" + repository.formatCurrency(totalWeekly) + ")");

        SpendlyBarChartView chartWeekly = rootView.findViewById(R.id.chartWeekly);
        List<SpendlyBarChartView.BarEntry> weeklyEntries = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            weeklyEntries.add(new SpendlyBarChartView.BarEntry(dayLabels[i], dayTotals[i], R.color.spendly_sage_medium));
        }
        chartWeekly.setData(weeklyEntries);
    }

    private void setupCategoryBreakdown() {
        Map<String, Long> categorySpending = repository.getCategorySpendingAnalysis(
                repository.getCurrentMonthStart(), repository.getCurrentMonthEnd());

        TextView tvCategoryBreakdown = rootView.findViewById(R.id.tvCategoryBreakdown);
        TextView tvHighestCategories = rootView.findViewById(R.id.tvHighestCategories);
        SpendlyBarChartView chartCategory = rootView.findViewById(R.id.chartCategory);

        if (categorySpending.isEmpty()) {
            tvCategoryBreakdown.setText("No expense data available for this month.");
            tvHighestCategories.setText("Top Categories: No data yet.");
            chartCategory.setData(new ArrayList<>());
            return;
        }

        List<Map.Entry<String, Long>> sorted = new ArrayList<>(categorySpending.entrySet());
        sorted.sort((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()));

        List<SpendlyBarChartView.BarEntry> chartEntries = new ArrayList<>();
        StringBuilder breakdownSb = new StringBuilder();
        for (int i = 0; i < sorted.size(); i++) {
            Map.Entry<String, Long> entry = sorted.get(i);
            breakdownSb.append("• ").append(entry.getKey())
                    .append(": ").append(repository.formatCurrency(entry.getValue()));
            if (i < sorted.size() - 1) breakdownSb.append("\n");
            if (i < 5) {
                chartEntries.add(new SpendlyBarChartView.BarEntry(
                        entry.getKey(), entry.getValue(), R.color.spendly_sage_primary));
            }
        }
        chartCategory.setData(chartEntries);
        tvCategoryBreakdown.setText(breakdownSb.toString());

        StringBuilder topSb = new StringBuilder("Top Categories: ");
        for (int i = 0; i < Math.min(3, sorted.size()); i++) {
            Map.Entry<String, Long> e = sorted.get(i);
            topSb.append(e.getKey()).append(" (").append(repository.formatCurrency(e.getValue())).append(")");
            if (i < Math.min(3, sorted.size()) - 1) topSb.append(", ");
        }
        tvHighestCategories.setText(topSb.toString());
    }

    private void setupSavingsTrend() {
        long totalTarget = repository.getTotalTargetAmount();
        long totalCurrent = repository.getTotalCurrentAmount();

        TextView tvSavingsTrend = rootView.findViewById(R.id.tvSavingsTrend);
        if (totalTarget == 0) {
            tvSavingsTrend.setText("Savings Goals: None active");
        } else {
            double percentage = Math.min(100.0, (double) totalCurrent / totalTarget * 100.0);
            tvSavingsTrend.setText(String.format(Locale.getDefault(),
                    "Savings Goals: %s / %s (%.0f%%)",
                    repository.formatCurrency(totalCurrent),
                    repository.formatCurrency(totalTarget),
                    percentage));
        }
    }

    private void setupUpcomingBills() {
        List<RecurringBill> unpaidBills = repository.getUnpaidBills();
        TextView tvUpcomingBills = rootView.findViewById(R.id.tvUpcomingBills);
        if (unpaidBills.isEmpty()) {
            tvUpcomingBills.setText("Upcoming Bills: None unpaid");
        } else {
            long totalDue = 0;
            for (RecurringBill b : unpaidBills) totalDue += b.getAmountPaise();
            tvUpcomingBills.setText("Unpaid Bills: " + unpaidBills.size()
                    + " (" + repository.formatCurrency(totalDue) + " total)");
        }
    }
}
