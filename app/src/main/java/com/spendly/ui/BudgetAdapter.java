package com.spendly.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.spendly.R;
import com.spendly.Budget;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder> {

    private List<Budget> budgets;
    private Context context;

    public BudgetAdapter(Context context) {
        this.context = context;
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
        Budget budget = budgets.get(position);
        holder.bind(budget);
    }

    @Override
    public int getItemCount() {
        return budgets != null ? budgets.size() : 0;
    }

    public class BudgetViewHolder extends RecyclerView.ViewHolder {

        private TextView tvCategory;
        private TextView tvLimit;
        private TextView tvSpent;
        private TextView tvRemaining;
        private TextView tvPercentage;

        public BudgetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvLimit = itemView.findViewById(R.id.tvLimit);
            tvSpent = itemView.findViewById(R.id.tvSpent);
            tvRemaining = itemView.findViewById(R.id.tvRemaining);
            tvPercentage = itemView.findViewById(R.id.tvPercentage);
        }

        public void bind(Budget budget) {
            // Get category name or "Overall"
            String categoryName = "Overall";
            if (budget.getCategoryId() != 0) {
                // Look up category - simplified, would need category dao
                categoryName = "Category " + budget.getCategoryId();
            }

            tvCategory.setText(categoryName);
            tvLimit.setText("₹" + String.format("%.2f", budget.getMonthlyLimitPaise() / 100.0));
            tvSpent.setText("₹" + String.format("%.2f", budget.getSpentPaise() / 100.0));
            long remaining = budget.getRemainingPaise();
            tvRemaining.setText(remaining >= 0 ? "₹" + String.format("%.2f", remaining / 100.0) : "Over budget");
            
            double percentage = budget.getPercentageUsed();
            String pctText = percentage > 0 ? String.format("%.1f%%", percentage) : "0.0%";
            tvPercentage.setText(pctText);

            // Color coding
            if (budget.isOverBudget()) {
                tvPercentage.setTextColor(android.R.color.holo_red_dark);
            } else {
                tvPercentage.setTextColor(android.R.color.holo_green_dark);
            }
        }
    }
}