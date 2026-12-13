package com.spendly.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.spendly.R;
import com.spendly.Transaction;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactions;
    private Map<Integer, String> categoryNames = new HashMap<>();
    private final OnTransactionActionListener listener;
    private final Context context;

    public interface OnTransactionActionListener {
        void onEditTransaction(Transaction transaction);
        void onDeleteTransaction(Transaction transaction);
    }

    public TransactionAdapter(OnTransactionActionListener listener, Context context) {
        this.listener = listener;
        this.context = context;
    }

    public void setCategoryNames(Map<Integer, String> categoryNames) {
        this.categoryNames = categoryNames != null ? categoryNames : new HashMap<>();
    }

    public void updateTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        holder.bind(transactions.get(position));
    }

    @Override
    public int getItemCount() {
        return transactions != null ? transactions.size() : 0;
    }

    public class TransactionViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvTitle;
        private final TextView tvMeta;
        private final TextView tvAmount;
        private final TextView tvType;
        private final TextView btnEditItem;
        private final TextView btnDeleteItem;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvType = itemView.findViewById(R.id.tvType);
            btnEditItem = itemView.findViewById(R.id.btnEditItem);
            btnDeleteItem = itemView.findViewById(R.id.btnDeleteItem);
        }

        public void bind(Transaction transaction) {
            tvTitle.setText(transaction.getTitle());
            tvAmount.setText(transaction.getAmountWithSignFormatted());

            boolean isIncome = transaction.getType() == Transaction.TYPE_INCOME;
            int colorRes = isIncome ? R.color.spendly_income : R.color.spendly_expense;
            tvAmount.setTextColor(ContextCompat.getColor(context, colorRes));
            tvType.setText(isIncome ? "Income" : "Expense");

            String catName = categoryNames.getOrDefault(transaction.getCategoryId(), "General");
            String dateText = "—";
            if (transaction.getDate() > 0) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                dateText = sdf.format(new Date(transaction.getDate()));
            }
            String meta = catName + " • " + transaction.getPaymentMethodLabel() + " • " + dateText;
            if (transaction.getNotes() != null && !transaction.getNotes().trim().isEmpty()) {
                meta += "\n" + transaction.getNotes().trim();
            }
            tvMeta.setText(meta);

            btnEditItem.setOnClickListener(v -> {
                if (listener != null) listener.onEditTransaction(transaction);
            });
            btnDeleteItem.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteTransaction(transaction);
            });
        }
    }
}
