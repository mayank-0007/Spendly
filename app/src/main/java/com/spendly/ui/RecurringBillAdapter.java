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
import com.spendly.RecurringBill;
import com.spendly.Transaction;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RecurringBillAdapter extends RecyclerView.Adapter<RecurringBillAdapter.BillViewHolder> {

    public interface OnBillActionListener {
        void onTogglePaid(RecurringBill bill);
        void onDeleteBill(RecurringBill bill);
    }

    private List<RecurringBill> bills;
    private final Context context;
    private final OnBillActionListener listener;

    public RecurringBillAdapter(Context context, OnBillActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void updateBills(List<RecurringBill> bills) {
        this.bills = bills;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recurring_bill, parent, false);
        return new BillViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BillViewHolder holder, int position) {
        holder.bind(bills.get(position));
    }

    @Override
    public int getItemCount() {
        return bills != null ? bills.size() : 0;
    }

    public class BillViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvBillTitle;
        private final TextView tvBillAmount;
        private final TextView tvBillMeta;
        private final TextView tvBillStatus;
        private final TextView btnTogglePaid;
        private final TextView btnDeleteBill;

        public BillViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBillTitle = itemView.findViewById(R.id.tvBillTitle);
            tvBillAmount = itemView.findViewById(R.id.tvBillAmount);
            tvBillMeta = itemView.findViewById(R.id.tvBillMeta);
            tvBillStatus = itemView.findViewById(R.id.tvBillStatus);
            btnTogglePaid = itemView.findViewById(R.id.btnTogglePaid);
            btnDeleteBill = itemView.findViewById(R.id.btnDeleteBill);
        }

        public void bind(RecurringBill bill) {
            tvBillTitle.setText(bill.getTitle());
            tvBillAmount.setText(bill.getAmountFormatted());
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            String dueStr = bill.getDueDate() > 0 ? sdf.format(new Date(bill.getDueDate())) : "Not set";
            tvBillMeta.setText(bill.getTypeText() + " • " + bill.getFrequencyText()
                    + " • " + Transaction.getPaymentMethodLabel(bill.getPaymentMethod())
                    + " • Due " + dueStr);

            if (bill.isPaid()) {
                tvBillStatus.setText("Paid");
                tvBillStatus.setTextColor(ContextCompat.getColor(context, R.color.spendly_income));
                btnTogglePaid.setText("Mark Unpaid");
            } else {
                tvBillStatus.setText("Unpaid");
                tvBillStatus.setTextColor(ContextCompat.getColor(context, R.color.spendly_warning));
                btnTogglePaid.setText("Mark Paid");
            }

            btnTogglePaid.setOnClickListener(v -> { if (listener != null) listener.onTogglePaid(bill); });
            btnDeleteBill.setOnClickListener(v -> { if (listener != null) listener.onDeleteBill(bill); });
        }
    }
}
