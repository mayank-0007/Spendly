package com.spendly.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.spendly.Budget;
import com.spendly.CurrencyUtils;
import com.spendly.R;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder> {

    public interface OnBudgetDeleteListener {
        void onDeleteBudget(Budget budget);
    }

    private List<Budget> budgets;
    private Map<Integer, String> categoryNames = new HashMap<>();
    private final Context context;
    private final OnBudgetDeleteListener deleteListener;

    public BudgetAdapter(Context context, OnBudgetDeleteListener deleteListener) {
        this.context = context;
        this.deleteListener = deleteListener;
    }

    public void setCategoryNames(Map<Integer, String> categoryNames) {
        this.categoryNames = categoryNames != null ? categoryNames : new HashMap<>();
    }

    public void updateBudgets(List<Budget> budgets) {
        this.budgets = budgets;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_budget, parent, false);
        return new BudgetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        holder.bind(budgets.get(position));
    }

    @Override
    public int getItemCount() {
        return budgets != null ? budgets.size() : 0;
    }

    public class BudgetViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvCategory;
        private final TextView tvLimit;
        private final TextView tvSpent;
        private final TextView tvRemaining;
        private final TextView tvPercentage;
        private final ProgressBar pbBudget;
        private final TextView btnDeleteBudget;

        public BudgetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvLimit = itemView.findViewById(R.id.tvLimit);
            tvSpent = itemView.findViewById(R.id.tvSpent);
            tvRemaining = itemView.findViewById(R.id.tvRemaining);
            tvPercentage = itemView.findViewById(R.id.tvPercentage);
            pbBudget = itemView.findViewById(R.id.pbBudget);
            btnDeleteBudget = itemView.findViewById(R.id.btnDeleteBudget);
        }

        public void bind(Budget budget) {
            String categoryName = budget.getCategoryId() == 0
                    ? "Overall Monthly Budget"
                    : categoryNames.getOrDefault(budget.getCategoryId(), "Category #" + budget.getCategoryId());

            tvCategory.setText(categoryName);
            tvLimit.setText("Limit: " + CurrencyUtils.formatPaise(budget.getMonthlyLimitPaise()));
            tvSpent.setText("Spent: " + CurrencyUtils.formatPaise(budget.getSpentPaise()));

            long remaining = budget.getRemainingPaise();
            if (remaining >= 0) {
                tvRemaining.setText(CurrencyUtils.formatPaise(remaining) + " remaining");
                tvRemaining.setTextColor(ContextCompat.getColor(context, R.color.spendly_income));
            } else {
                tvRemaining.setText("Over by " + CurrencyUtils.formatPaise(Math.abs(remaining)));
                tvRemaining.setTextColor(ContextCompat.getColor(context, R.color.spendly_expense));
            }

            double percentage = budget.getPercentageUsed();
            tvPercentage.setText(String.format(Locale.getDefault(), "%.1f%%", percentage));
            pbBudget.setProgress((int) Math.min(100, Math.round(percentage)));

            int pctColor = R.color.spendly_income;
            if (budget.isOverBudget()) pctColor = R.color.spendly_expense;
            else if (budget.isNearThreshold()) pctColor = R.color.spendly_warning;
            tvPercentage.setTextColor(ContextCompat.getColor(context, pctColor));

            btnDeleteBudget.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onDeleteBudget(budget);
            });
        }
    }
}
