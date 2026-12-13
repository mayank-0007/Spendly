package com.spendly.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.spendly.R;
import com.spendly.Transaction;
import java.text.DecimalFormat;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactions;
    private OnTransactionActionListener listener;
    private Context context;

    public interface OnTransactionActionListener {
        void onEditTransaction(Transaction transaction);
        void onDeleteTransaction(Transaction transaction);
    }

    public TransactionAdapter(OnTransactionActionListener listener, Context context) {
        this.listener = listener;
        this.context = context;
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
        Transaction transaction = transactions.get(position);
        holder.bind(transaction);
    }

    @Override
    public int getItemCount() {
        return transactions != null ? transactions.size() : 0;
    }

    public class TransactionViewHolder extends RecyclerView.ViewHolder {

        private TextView tvTitle;
        private TextView tvAmount;
        private TextView tvDate;
        private TextView tvType;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvType = itemView.findViewById(R.id.tvType);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onEditTransaction(transactions.get(position));
                }
            });
        }

        public void bind(Transaction transaction) {
            tvTitle.setText(transaction.getTitle());
            tvAmount.setText(transaction.getAmountFormatted());
            
            // Determine type text and color
            String typeText = transaction.getType() == Transaction.TYPE_INCOME 
                    ? "Income" : "Expense";
            tvType.setText(typeText);
            tvType.setTextColor(
                transaction.getType() == Transaction.TYPE_INCOME 
                    ? android.R.color.holo_green_light 
                    : android.R.color.holo_red_light);

            // Format date
            long date = transaction.getDate();
            if (date > 0) {
                java.util.Date d = new java.util.Date(date);
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault());
                tvDate.setText(sdf.format(d));
            } else {
                tvDate.setText("—");
            }
        }
    }
}