package com.spendly.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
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
import com.spendly.Category;
import com.spendly.CurrencyUtils;
import com.spendly.R;
import com.spendly.Repository;
import com.spendly.Transaction;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TransactionsFragment extends Fragment implements TransactionAdapter.OnTransactionActionListener {

    private Repository repository;
    private TransactionAdapter adapter;
    private List<Category> allCategories = new ArrayList<>();
    private List<Category> visibleFormCategories = new ArrayList<>();

    private TextView tvFormTitle;
    private EditText etTransactionTitle;
    private EditText etTransactionAmount;
    private Spinner spTransactionType;
    private Spinner spCategory;
    private Spinner spPaymentMethod;
    private TextView tvTransactionDate;
    private EditText etNotes;
    private Button btnAddTransaction;
    private Button btnCancelEdit;

    private EditText etSearch;
    private Spinner spFilterType;
    private Spinner spFilterCategory;
    private Spinner spFilterDate;
    private TextView tvEmptyTransactions;

    private Transaction editingTransaction = null;
    private long selectedDateMillis = System.currentTimeMillis();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transactions, container, false);
        repository = new Repository(requireContext());

        initComponents(view);
        setupSpinners();
        loadTransactions();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (repository != null) {
            loadCategoriesData();
            loadTransactions();
        }
    }

    private void initComponents(View view) {
        tvFormTitle = view.findViewById(R.id.tvFormTitle);
        etTransactionTitle = view.findViewById(R.id.etTransactionTitle);
        etTransactionAmount = view.findViewById(R.id.etTransactionAmount);
        spTransactionType = view.findViewById(R.id.spTransactionType);
        spCategory = view.findViewById(R.id.spCategory);
        spPaymentMethod = view.findViewById(R.id.spPaymentMethod);
        tvTransactionDate = view.findViewById(R.id.tvTransactionDate);
        etNotes = view.findViewById(R.id.etNotes);
        btnAddTransaction = view.findViewById(R.id.btnAddTransaction);
        btnCancelEdit = view.findViewById(R.id.btnCancelEdit);

        etSearch = view.findViewById(R.id.etSearch);
        spFilterType = view.findViewById(R.id.spFilterType);
        spFilterCategory = view.findViewById(R.id.spFilterCategory);
        spFilterDate = view.findViewById(R.id.spFilterDate);
        tvEmptyTransactions = view.findViewById(R.id.tvEmptyTransactions);

        RecyclerView rvTransactions = view.findViewById(R.id.rvTransactions);
        adapter = new TransactionAdapter(this, requireContext());
        rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTransactions.setAdapter(adapter);

        updateDateLabel();
        tvTransactionDate.setOnClickListener(v -> showDatePicker());
        btnAddTransaction.setOnClickListener(v -> saveTransaction());
        btnCancelEdit.setOnClickListener(v -> resetForm());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { loadTransactions(); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupSpinners() {
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, new String[]{"Income", "Expense"});
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTransactionType.setAdapter(typeAdapter);
        spTransactionType.setSelection(1); // Default to Expense
        spTransactionType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateFormCategoriesForType(position);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        ArrayAdapter<String> paymentAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Cash", "UPI", "Debit Card", "Credit Card", "Bank Transfer"});
        paymentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPaymentMethod.setAdapter(paymentAdapter);
        spPaymentMethod.setSelection(1); // Default UPI

        ArrayAdapter<String> filterTypeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, new String[]{"All Types", "Income", "Expense"});
        filterTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterType.setAdapter(filterTypeAdapter);

        ArrayAdapter<String> filterDateAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, new String[]{"All Dates", "Today", "Last 7 Days", "This Month"});
        filterDateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterDate.setAdapter(filterDateAdapter);

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadTransactions();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        };
        spFilterType.setOnItemSelectedListener(filterListener);
        spFilterDate.setOnItemSelectedListener(filterListener);
        spFilterCategory.setOnItemSelectedListener(filterListener);

        loadCategoriesData();
    }

    private void loadCategoriesData() {
        allCategories = repository.getAllCategories();
        Map<Integer, String> catMap = new HashMap<>();
        List<String> filterCatNames = new ArrayList<>();
        filterCatNames.add("All Categories");
        for (Category c : allCategories) {
            catMap.put(c.getId(), c.getName());
            filterCatNames.add(c.getName());
        }
        adapter.setCategoryNames(catMap);

        ArrayAdapter<String> filterCatAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, filterCatNames);
        filterCatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterCategory.setAdapter(filterCatAdapter);

        updateFormCategoriesForType(spTransactionType.getSelectedItemPosition());
    }

    private void updateFormCategoriesForType(int type) {
        String targetType = type == Transaction.TYPE_INCOME ? "income" : "expense";
        visibleFormCategories = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (Category c : allCategories) {
            if (targetType.equalsIgnoreCase(c.getType())) {
                visibleFormCategories.add(c);
                names.add(c.getName());
            }
        }
        if (visibleFormCategories.isEmpty()) {
            visibleFormCategories.addAll(allCategories);
            for (Category c : allCategories) names.add(c.getName());
        }
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, names);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(catAdapter);
    }

    private void loadTransactions() {
        String keyword = etSearch.getText().toString().trim();
        int typeFilterPos = spFilterType.getSelectedItemPosition();
        int typeFilter = -1;
        if (typeFilterPos == 1) typeFilter = Transaction.TYPE_INCOME;
        else if (typeFilterPos == 2) typeFilter = Transaction.TYPE_EXPENSE;

        int catFilterPos = spFilterCategory.getSelectedItemPosition();
        int categoryIdFilter = -1;
        if (catFilterPos > 0 && (catFilterPos - 1) < allCategories.size()) {
            categoryIdFilter = allCategories.get(catFilterPos - 1).getId();
        }

        long startDate = 0;
        long endDate = 0;
        int datePos = spFilterDate.getSelectedItemPosition();
        Calendar cal = Calendar.getInstance();
        if (datePos == 1) { // Today
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            startDate = cal.getTimeInMillis();
            endDate = startDate + 24L * 60 * 60 * 1000 - 1;
        } else if (datePos == 2) { // Last 7 Days
            endDate = System.currentTimeMillis();
            cal.add(Calendar.DAY_OF_MONTH, -6);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            startDate = cal.getTimeInMillis();
        } else if (datePos == 3) { // This Month
            startDate = repository.getCurrentMonthStart();
            endDate = repository.getCurrentMonthEnd();
        }

        List<Transaction> filtered = repository.getFilteredTransactions(
                keyword, typeFilter, categoryIdFilter, startDate, endDate);
        adapter.updateTransactions(filtered);
        tvEmptyTransactions.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void saveTransaction() {
        String title = etTransactionTitle.getText().toString().trim();
        String amountStr = etTransactionAmount.getText().toString().trim();

        if (title.isEmpty()) {
            etTransactionTitle.setError("Title required");
            return;
        }

        long amountPaise;
        try {
            amountPaise = CurrencyUtils.parseRupeesToPaise(amountStr);
            if (amountPaise <= 0) {
                etTransactionAmount.setError("Amount must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            etTransactionAmount.setError("Enter a valid amount");
            return;
        }

        int type = spTransactionType.getSelectedItemPosition() == 0
                ? Transaction.TYPE_INCOME : Transaction.TYPE_EXPENSE;
        int catPos = spCategory.getSelectedItemPosition();
        int categoryId = (catPos >= 0 && catPos < visibleFormCategories.size())
                ? visibleFormCategories.get(catPos).getId() : 1;
        int paymentMethod = Math.max(0, spPaymentMethod.getSelectedItemPosition());
        String notes = etNotes.getText().toString().trim();

        Transaction transaction = new Transaction();
        transaction.setTitle(title);
        transaction.setAmountPaise(amountPaise);
        transaction.setType(type);
        transaction.setCategoryId(categoryId);
        transaction.setPaymentMethod(paymentMethod);
        transaction.setNotes(notes);
        transaction.setDate(selectedDateMillis);
        transaction.setCreatedAt(new Date(selectedDateMillis));

        if (editingTransaction != null) {
            repository.editTransaction(editingTransaction, transaction);
            Toast.makeText(requireContext(), "Transaction updated", Toast.LENGTH_SHORT).show();
        } else {
            repository.addTransaction(transaction);
            Toast.makeText(requireContext(), "Transaction added", Toast.LENGTH_SHORT).show();
        }

        resetForm();
        loadTransactions();
    }

    private void resetForm() {
        editingTransaction = null;
        tvFormTitle.setText("Add Transaction");
        btnAddTransaction.setText("Add Transaction");
        btnCancelEdit.setVisibility(View.GONE);
        etTransactionTitle.setText("");
        etTransactionAmount.setText("");
        etNotes.setText("");
        selectedDateMillis = System.currentTimeMillis();
        updateDateLabel();
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(selectedDateMillis);
        new DatePickerDialog(requireContext(), (picker, year, month, dayOfMonth) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, dayOfMonth, 12, 0, 0);
            selectedDateMillis = chosen.getTimeInMillis();
            updateDateLabel();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        tvTransactionDate.setText(sdf.format(new Date(selectedDateMillis)));
    }

    @Override
    public void onEditTransaction(Transaction transaction) {
        editingTransaction = transaction;
        tvFormTitle.setText("Edit Transaction");
        btnAddTransaction.setText("Update");
        btnCancelEdit.setVisibility(View.VISIBLE);

        etTransactionTitle.setText(transaction.getTitle());
        etTransactionAmount.setText(CurrencyUtils.formatPaiseForInput(transaction.getAmountPaise()));
        etNotes.setText(transaction.getNotes());

        spTransactionType.setSelection(transaction.getType() == Transaction.TYPE_INCOME ? 0 : 1);
        updateFormCategoriesForType(transaction.getType());
        for (int i = 0; i < visibleFormCategories.size(); i++) {
            if (visibleFormCategories.get(i).getId() == transaction.getCategoryId()) {
                spCategory.setSelection(i);
                break;
            }
        }
        spPaymentMethod.setSelection(Math.min(4, Math.max(0, transaction.getPaymentMethod())));
        selectedDateMillis = transaction.getDate() > 0 ? transaction.getDate() : System.currentTimeMillis();
        updateDateLabel();
    }

    @Override
    public void onDeleteTransaction(Transaction transaction) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Transaction")
                .setMessage("Delete \"" + transaction.getTitle() + "\" (" + transaction.getAmountFormatted() + ")?")
                .setPositiveButton("Delete", (d, w) -> {
                    repository.deleteTransaction(transaction.getId());
                    if (editingTransaction != null && editingTransaction.getId() == transaction.getId()) {
                        resetForm();
                    }
                    loadTransactions();
                    Toast.makeText(requireContext(), "Transaction deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
