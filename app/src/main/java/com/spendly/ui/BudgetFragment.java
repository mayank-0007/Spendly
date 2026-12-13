package com.spendly.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.spendly.R;
import com.spendly.Repository;
import com.spendly.Budget;
import com.spendly.Category;
import com.spendly.Transaction;
import java.text.DecimalFormat;
import java.util.List;

public class BudgetFragment extends Fragment {

    private Repository repository;
    private BudgetAdapter budgetAdapter;
    private List<Budget> allBudgets;

    private EditText etMonthlyLimit;
    private TextView tvTotalSpent;
    private TextView tvRemaining;
    private TextView tvPercentage;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_budget, container, false);

        repository = new Repository(requireContext());

        initComponents(view);
        loadBudgets();

        return view;
    }

    private void initComponents(View view) {
        etMonthlyLimit = view.findViewById(R.id.etMonthlyLimit);
        Button btnSetBudget = view.findViewById(R.id.btnSetBudget);
        tvTotalSpent = view.findViewById(R.id.tvTotalSpent);
        tvRemaining = view.findViewById(R.id.tvRemaining);
        tvPercentage = view.findViewById(R.id.tvPercentage);

        RecyclerView rvBudgets = view.findViewById(R.id.rvBudgets);
        budgetAdapter = new BudgetAdapter(requireContext());
        rvBudgets.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(requireContext()));
        rvBudgets.setAdapter(budgetAdapter);

        btnSetBudget.setOnClickListener(v -> setMonthlyBudget());
    }

    private void setMonthlyBudget() {
        String limitStr = etMonthlyLimit.getText().toString().trim();
        if (limitStr.isEmpty()) {
            etMonthlyLimit.setError("Budget limit required");
            return;
        }

        long limitPaise = Long.parseLong(limitStr) * 100;

        Budget budget = new Budget();
        budget.setMonthlyLimitPaise(limitPaise);
        budget.setSpentPaise(0);
        budget.setCategoryId(0); // Overall budget
        budget.setMonthStart(java.util.Calendar.getInstance().getTimeInMillis());
        budget.setMonthEnd(calculateMonthEnd());

        repository.saveOverallBudget(budget);
        loadBudgets();

        etMonthlyLimit.setText("");
        Toast.makeText(requireContext(), "Monthly budget set successfully", Toast.LENGTH_SHORT).show();
    }

    private long calculateMonthEnd() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.DAY_OF_MONTH, calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH));
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 23);
        calendar.set(java.util.Calendar.MINUTE, 59);
        calendar.set(java.util.Calendar.SECOND, 59);
        calendar.set(java.util.Calendar.MILLISECOND, 999);
        return calendar.getTimeInMillis();
    }

    private void loadBudgets() {
        allBudgets = repository.getAllBudgets();
        budgetAdapter.updateBudgets(allBudgets);

        // Update summary views
        Budget overall = repository.getOverallBudget();
        if (overall != null) {
            tvTotalSpent.setText(repository.formatCurrency(overall.getSpentPaise()));
            long remaining = overall.getRemainingPaise();
            tvRemaining.setText(repository.formatCurrency(remaining) + " remaining");
            double percentage = overall.getPercentageUsed();
            tvPercentage.setText(String.format("%.1f%% used", percentage));
        }
    }
}