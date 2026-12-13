package com.spendly.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.spendly.CurrencyUtils;
import com.spendly.R;
import com.spendly.SavingsGoal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SavingsGoalAdapter extends RecyclerView.Adapter<SavingsGoalAdapter.GoalViewHolder> {

    public interface OnGoalActionListener {
        void onContributeGoal(SavingsGoal goal);
        void onEditGoal(SavingsGoal goal);
        void onDeleteGoal(SavingsGoal goal);
    }

    private List<SavingsGoal> goals;
    private final Context context;
    private final OnGoalActionListener listener;

    public SavingsGoalAdapter(Context context, OnGoalActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void updateGoals(List<SavingsGoal> goals) {
        this.goals = goals;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GoalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_savings_goal, parent, false);
        return new GoalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GoalViewHolder holder, int position) {
        holder.bind(goals.get(position));
    }

    @Override
    public int getItemCount() {
        return goals != null ? goals.size() : 0;
    }

    public class GoalViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvGoalName;
        private final TextView tvGoalPct;
        private final ProgressBar pbGoal;
        private final TextView tvGoalAmounts;
        private final TextView tvGoalDeadline;
        private final TextView btnContributeGoal;
        private final TextView btnEditGoal;
        private final TextView btnDeleteGoal;

        public GoalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGoalName = itemView.findViewById(R.id.tvGoalName);
            tvGoalPct = itemView.findViewById(R.id.tvGoalPct);
            pbGoal = itemView.findViewById(R.id.pbGoal);
            tvGoalAmounts = itemView.findViewById(R.id.tvGoalAmounts);
            tvGoalDeadline = itemView.findViewById(R.id.tvGoalDeadline);
            btnContributeGoal = itemView.findViewById(R.id.btnContributeGoal);
            btnEditGoal = itemView.findViewById(R.id.btnEditGoal);
            btnDeleteGoal = itemView.findViewById(R.id.btnDeleteGoal);
        }

        public void bind(SavingsGoal goal) {
            tvGoalName.setText(goal.getName() + (goal.isCompleted() ? " ✓" : ""));
            double pct = goal.getCompletionPercentage();
            tvGoalPct.setText(String.format(Locale.getDefault(), "%.0f%%", pct));
            pbGoal.setProgress((int) Math.min(100, Math.round(pct)));

            tvGoalAmounts.setText("Saved " + CurrencyUtils.formatPaise(goal.getCurrentAmountPaise())
                    + " of " + CurrencyUtils.formatPaise(goal.getTargetAmountPaise())
                    + " • Remaining " + CurrencyUtils.formatPaise(goal.getRemainingPaise()));

            if (goal.getDeadline() > 0) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                tvGoalDeadline.setText("Target date: " + sdf.format(new Date(goal.getDeadline())));
            } else {
                tvGoalDeadline.setText("Target date: Not set");
            }

            btnContributeGoal.setOnClickListener(v -> { if (listener != null) listener.onContributeGoal(goal); });
            btnEditGoal.setOnClickListener(v -> { if (listener != null) listener.onEditGoal(goal); });
            btnDeleteGoal.setOnClickListener(v -> { if (listener != null) listener.onDeleteGoal(goal); });
        }
    }
}
