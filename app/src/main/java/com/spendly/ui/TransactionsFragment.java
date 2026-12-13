package com.spendly.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.spendly.R;
import com.spendly.Repository;
import com.spendly.Transaction;
import com.spendly.Category;
import com.spendly.SavingsGoal;
import com.spendly.RecurringBill;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class TransactionsFragment extends Fragment implements TransactionAdapter.OnTransactionActionListener {

    private Repository repository;
    private TransactionAdapter adapter;
    private List<Transaction> allTransactions;
    private List<Category> allCategories;

    // UI Components
    private EditText etTransactionTitle;
    private EditText etTransactionAmount;
    private Spinner spTransactionType;
    private Spinner spCategory;
    private Spinner spPaymentMethod;
    private TextView tvTransactionDate;
    private EditText etNotes;

    private long selectedTransactionId = 0;
    private int selectedType = Transaction.TYPE_INCOME;
    private int selectedCategoryId = 1;
    private int selectedPaymentMethod = Transaction.PAYMENT_CASH;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transactions, container, false);

        // Initialize repository
        repository = new Repository(requireContext());

        // Initialize UI components
        initComponents(view);

        // Load data
        loadCategories();
        loadTransactions();

        // Set up click listeners
        setupClickListeners();

        return view;
    }

    private void initComponents(View view) {
        etTransactionTitle = view.findViewById(R.id.etTransactionTitle);
        etTransactionAmount = view.findViewById(R.id.etTransactionAmount);
        spTransactionType = view.findViewById(R.id.spTransactionType);
        spCategory = view.findViewById(R.id.spCategory);
        spPaymentMethod = view.findViewById(R.id.spPaymentMethod);
        tvTransactionDate = view.findViewById(R.id.tvTransactionDate);
        etNotes = view.findViewById(R.id.etNotes);

        RecyclerView rvTransactions = view.findViewById(R.id.rvTransactions);
        adapter = new TransactionAdapter(this, requireContext());
        rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTransactions.setAdapter(adapter);

        // Set up date click
        tvTransactionDate.setOnClickListener(v -> showDatePicker());
    }

    private void setupClickListeners() {
        // Add transaction button
        Button btnAddTransaction = view.findViewById(R.id.btnAddTransaction);
        btnAddTransaction.setOnClickListener(v -> addTransaction());

        // Delete all transactions (for testing)
        Button btnDeleteAll = view.findViewById(R.id.btnDeleteAll);
        btnDeleteAll.setOnClickListener(v -> {
            repository.deleteTransaction(0); // This needs a proper implementation
            loadTransactions();
        });
    }

    private void loadCategories() {
        allCategories = repository.getAllCategories();
        if (allCategories.isEmpty()) {
            // Add default categories
            Category incomeCat = new Category();
            incomeCat.setName("Income");
            incomeCat.setResId(android.R.color.holo_green_light);
            incomeCat.setType("income");
            repository.addCategory(incomeCat);

            Category expenseCat = new Category();
            expenseCat.setName("Expenses");
            expenseCat.setResId(android.R.color.holo_red_light);
            expenseCat.setType("expense");
            repository.addCategory(expenseCat);
        }

        // Set up category spinner
        String[] categoryNames = allCategories.stream()
                .map(Category::getName)
                .toArray(String[]::new);
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, categoryNames);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        // Set selection based on current transaction type
        if (selectedType == Transaction.TYPE_INCOME) {
            spCategory.setSelection(0); // First category is Income
        } else {
            spCategory.setSelection(1); // Second category is Expenses
        }
    }

    private void loadTransactions() {
        allTransactions = repository.getAllTransactions();
        adapter.updateTransactions(allTransactions);
    }

    private void addTransaction() {
        String title = etTransactionTitle.getText().toString().trim();
        String amountStr = etTransactionAmount.getText().toString().trim();

        if (title.isEmpty()) {
            etTransactionTitle.setError("Title required");
            return;
        }

        if (amountStr.isEmpty()) {
            etTransactionAmount.setError("Amount required");
            return;
        }

        long amount = Long.parseLong(amountStr) * 100; // Convert to paise

        Transaction transaction = new Transaction();
        transaction.setTitle(title);
        transaction.setAmountPaise(amount);
        transaction.setType(selectedType);
        transaction.setCategoryId(selectedCategoryId);
        transaction.setPaymentMethod(selectedPaymentMethod);
        transaction.setNotes(etNotes.getText().toString().trim());

        // Set date to now
        long now = System.currentTimeMillis();
        transaction.setDate(now);
        transaction.setCreatedAt(new java.util.Date(now);

        repository.addTransaction(transaction);

        // Clear form
        etTransactionTitle.setText("");
        etTransactionAmount.setText("");
        // Reset type to Income
        selectedType = Transaction.TYPE_INCOME;
        loadTransactions();

        Toast.makeText(requireContext(), "Transaction added successfully", Toast.LENGTH_SHORT).show();
    }

    private void showDatePicker() {
        // Simple date picker implementation
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        int year = calendar.get(java.util.Calendar.YEAR);
        int month = calendar.get(java.util.Calendar.MONTH);
        int day = calendar.get(java.util.Calendar.DAY_OF_MONTH);

        // In a real app, use DatePickerDialog
        tvTransactionDate.setText(
                String.format("%04d-%02d-%02d", year, month + 1, day));
    }

    // OnTransactionActionListener implementation
    @Override
    public void onEditTransaction(Transaction transaction) {
        // Populate form with transaction data for editing
        etTransactionTitle.setText(transaction.getTitle());
        etTransactionAmount.setText(formatAmount(transaction.getAmountPaise()));
        selectedType = transaction.getType();
        selectedCategoryId = transaction.getCategoryId();
        selectedPaymentMethod = transaction.getPaymentMethod();
        selectedTransactionId = transaction.getId();

        // Update type spinner
        if (selectedType == Transaction.TYPE_INCOME) {
            // Set to income
        } else {
            // Set to expense
        }

        // Update date
        if (transaction.getDate() > 0) {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTimeInMillis(transaction.getDate());
            tvTransactionDate.setText(
                    String.format("%04d-%02d-%02d",
                            cal.get(java.util.Calendar.YEAR),
                            cal.get(java.util.Calendar.MONTH) + 1,
                            cal.get(java.util.Calendar.DAY_OF_MONTH)));
        }
    }

    @Override
    public void onDeleteTransaction(Transaction transaction) {
        repository.deleteTransaction(transaction.getId());
        loadTransactions();
        Toast.makeText(requireContext(), "Transaction deleted", Toast.LENGTH_SHORT).show();
    }

    private String formatAmount(long amountPaise) {
        if (amountPaise % 100 == 0) {
            return String.valueOf(amountPaise / 100);
        } else {
            return String.format(Locale.getDefault(), "%.2f", amountPaise / 100.0);
        }
    }
}