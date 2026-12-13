package com.spendly.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.spendly.Budget;
import com.spendly.Category;
import com.spendly.CurrencyUtils;
import com.spendly.R;
import com.spendly.RecurringBill;
import com.spendly.Repository;
import com.spendly.SavingsContribution;
import com.spendly.SavingsGoal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BudgetFragment extends Fragment
        implements BudgetAdapter.OnBudgetDeleteListener,
        SavingsGoalAdapter.OnGoalActionListener,
        RecurringBillAdapter.OnBillActionListener {

    private Repository repository;

    private MaterialButton btnTabBudgets;
    private MaterialButton btnTabGoals;
    private MaterialButton btnTabBills;
    private LinearLayout sectionBudgets;
    private LinearLayout sectionGoals;
    private LinearLayout sectionBills;

    // Budgets
    private BudgetAdapter budgetAdapter;
    private EditText etMonthlyLimit;
    private ProgressBar pbOverallBudget;
    private TextView tvTotalSpent;
    private TextView tvRemaining;
    private TextView tvPercentage;
    private TextView tvBudgetWarning;
    private Spinner spBudgetCategory;
    private EditText etCategoryBudgetLimit;
    private TextView tvEmptyBudgets;
    private List<Category> expenseCategories = new ArrayList<>();

    // Goals
    private SavingsGoalAdapter goalAdapter;
    private TextView tvGoalFormTitle;
    private EditText etGoalName;
    private EditText etGoalTarget;
    private TextView tvGoalDeadlinePicker;
    private Button btnSaveGoal;
    private Button btnCancelGoalEdit;
    private TextView tvEmptyGoals;
    private SavingsGoal editingGoal = null;
    private long goalDeadlineMillis = 0L;

    // Bills
    private RecurringBillAdapter billAdapter;
    private EditText etBillTitle;
    private EditText etBillAmount;
    private TextView tvBillDueDatePicker;
    private Spinner spBillType;
    private Spinner spBillFrequency;
    private Spinner spBillPaymentMethod;
    private TextView tvEmptyBills;
    private long billDueDateMillis = System.currentTimeMillis();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_budget, container, false);
        repository = new Repository(requireContext());

        initComponents(view);
        loadAllData();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (repository != null) {
            loadAllData();
        }
    }

    private void initComponents(View view) {
        btnTabBudgets = view.findViewById(R.id.btnTabBudgets);
        btnTabGoals = view.findViewById(R.id.btnTabGoals);
        btnTabBills = view.findViewById(R.id.btnTabBills);
        sectionBudgets = view.findViewById(R.id.sectionBudgets);
        sectionGoals = view.findViewById(R.id.sectionGoals);
        sectionBills = view.findViewById(R.id.sectionBills);

        btnTabBudgets.setOnClickListener(v -> switchSection(0));
        btnTabGoals.setOnClickListener(v -> switchSection(1));
        btnTabBills.setOnClickListener(v -> switchSection(2));

        // Budgets
        etMonthlyLimit = view.findViewById(R.id.etMonthlyLimit);
        Button btnSetBudget = view.findViewById(R.id.btnSetBudget);
        pbOverallBudget = view.findViewById(R.id.pbOverallBudget);
        tvTotalSpent = view.findViewById(R.id.tvTotalSpent);
        tvRemaining = view.findViewById(R.id.tvRemaining);
        tvPercentage = view.findViewById(R.id.tvPercentage);
        tvBudgetWarning = view.findViewById(R.id.tvBudgetWarning);
        spBudgetCategory = view.findViewById(R.id.spBudgetCategory);
        etCategoryBudgetLimit = view.findViewById(R.id.etCategoryBudgetLimit);
        Button btnSetCategoryBudget = view.findViewById(R.id.btnSetCategoryBudget);
        tvEmptyBudgets = view.findViewById(R.id.tvEmptyBudgets);

        RecyclerView rvBudgets = view.findViewById(R.id.rvBudgets);
        budgetAdapter = new BudgetAdapter(requireContext(), this);
        rvBudgets.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBudgets.setAdapter(budgetAdapter);

        btnSetBudget.setOnClickListener(v -> setMonthlyBudget());
        btnSetCategoryBudget.setOnClickListener(v -> setCategoryBudget());

        // Goals
        tvGoalFormTitle = view.findViewById(R.id.tvGoalFormTitle);
        etGoalName = view.findViewById(R.id.etGoalName);
        etGoalTarget = view.findViewById(R.id.etGoalTarget);
        tvGoalDeadlinePicker = view.findViewById(R.id.tvGoalDeadlinePicker);
        btnSaveGoal = view.findViewById(R.id.btnSaveGoal);
        btnCancelGoalEdit = view.findViewById(R.id.btnCancelGoalEdit);
        tvEmptyGoals = view.findViewById(R.id.tvEmptyGoals);

        RecyclerView rvGoals = view.findViewById(R.id.rvGoals);
        goalAdapter = new SavingsGoalAdapter(requireContext(), this);
        rvGoals.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvGoals.setAdapter(goalAdapter);

        tvGoalDeadlinePicker.setOnClickListener(v -> pickGoalDeadline());
        btnSaveGoal.setOnClickListener(v -> saveGoal());
        btnCancelGoalEdit.setOnClickListener(v -> resetGoalForm());

        // Bills
        etBillTitle = view.findViewById(R.id.etBillTitle);
        etBillAmount = view.findViewById(R.id.etBillAmount);
        tvBillDueDatePicker = view.findViewById(R.id.tvBillDueDatePicker);
        spBillType = view.findViewById(R.id.spBillType);
        spBillFrequency = view.findViewById(R.id.spBillFrequency);
        spBillPaymentMethod = view.findViewById(R.id.spBillPaymentMethod);
        Button btnAddBill = view.findViewById(R.id.btnAddBill);
        tvEmptyBills = view.findViewById(R.id.tvEmptyBills);

        RecyclerView rvBills = view.findViewById(R.id.rvBills);
        billAdapter = new RecurringBillAdapter(requireContext(), this);
        rvBills.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBills.setAdapter(billAdapter);

        setupBillSpinners();
        updateBillDueDateLabel();
        tvBillDueDatePicker.setOnClickListener(v -> pickBillDueDate());
        btnAddBill.setOnClickListener(v -> addBill());
    }

    private void switchSection(int index) {
        sectionBudgets.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        sectionGoals.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        sectionBills.setVisibility(index == 2 ? View.VISIBLE : View.GONE);

        styleTabButton(btnTabBudgets, index == 0);
        styleTabButton(btnTabGoals, index == 1);
        styleTabButton(btnTabBills, index == 2);
    }

    private void styleTabButton(MaterialButton btn, boolean active) {
        int bg = active ? R.color.spendly_sage_primary : R.color.spendly_sage_light;
        int fg = active ? R.color.spendly_text_on_primary : R.color.spendly_sage_dark;
        btn.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), bg));
        btn.setTextColor(ContextCompat.getColor(requireContext(), fg));
    }

    private void setupBillSpinners() {
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, new String[]{"Bill", "Subscription"});
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBillType.setAdapter(typeAdapter);

        ArrayAdapter<String> freqAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, new String[]{"Weekly", "Monthly", "Yearly"});
        freqAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBillFrequency.setAdapter(freqAdapter);
        spBillFrequency.setSelection(1);

        ArrayAdapter<String> payAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Cash", "UPI", "Debit Card", "Credit Card", "Bank Transfer"});
        payAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBillPaymentMethod.setAdapter(payAdapter);
        spBillPaymentMethod.setSelection(1);
    }

    private void loadAllData() {
        repository.recalculateBudgetsForCurrentMonth();
        loadCategoriesForBudget();
        loadBudgets();
        loadGoals();
        loadBills();
    }

    private void loadCategoriesForBudget() {
        List<Category> all = repository.getAllCategories();
        Map<Integer, String> map = new HashMap<>();
        expenseCategories = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (Category c : all) {
            map.put(c.getId(), c.getName());
            if ("expense".equalsIgnoreCase(c.getType())) {
                expenseCategories.add(c);
                names.add(c.getName());
            }
        }
        budgetAdapter.setCategoryNames(map);
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, names);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBudgetCategory.setAdapter(catAdapter);
    }

    private void setMonthlyBudget() {
        String limitStr = etMonthlyLimit.getText().toString().trim();
        long limitPaise;
        try {
            limitPaise = CurrencyUtils.parseRupeesToPaise(limitStr);
            if (limitPaise <= 0) {
                etMonthlyLimit.setError("Budget must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            etMonthlyLimit.setError("Enter a valid amount");
            return;
        }

        Budget budget = new Budget();
        budget.setMonthlyLimitPaise(limitPaise);
        budget.setCategoryId(0);
        repository.saveOverallBudget(budget);
        etMonthlyLimit.setText("");
        loadBudgets();
        Toast.makeText(requireContext(), "Monthly budget saved", Toast.LENGTH_SHORT).show();
    }

    private void setCategoryBudget() {
        if (expenseCategories.isEmpty()) return;
        String limitStr = etCategoryBudgetLimit.getText().toString().trim();
        long limitPaise;
        try {
            limitPaise = CurrencyUtils.parseRupeesToPaise(limitStr);
            if (limitPaise <= 0) {
                etCategoryBudgetLimit.setError("Limit must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            etCategoryBudgetLimit.setError("Enter a valid amount");
            return;
        }

        int pos = spBudgetCategory.getSelectedItemPosition();
        if (pos >= 0 && pos < expenseCategories.size()) {
            int categoryId = expenseCategories.get(pos).getId();
            repository.saveCategoryBudget(categoryId, limitPaise);
            etCategoryBudgetLimit.setText("");
            loadBudgets();
            Toast.makeText(requireContext(), "Category budget saved", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadBudgets() {
        List<Budget> allBudgets = repository.getAllBudgets();
        budgetAdapter.updateBudgets(allBudgets);
        tvEmptyBudgets.setVisibility(allBudgets.isEmpty() ? View.VISIBLE : View.GONE);

        Budget overall = repository.getOverallBudget();
        if (overall != null && overall.getMonthlyLimitPaise() > 0) {
            tvTotalSpent.setText("Spent: " + repository.formatCurrency(overall.getSpentPaise()));
            long remaining = overall.getRemainingPaise();
            if (remaining >= 0) {
                tvRemaining.setText("Remaining: " + repository.formatCurrency(remaining));
                tvRemaining.setTextColor(ContextCompat.getColor(requireContext(), R.color.spendly_income));
            } else {
                tvRemaining.setText("Over: " + repository.formatCurrency(Math.abs(remaining)));
                tvRemaining.setTextColor(ContextCompat.getColor(requireContext(), R.color.spendly_expense));
            }
            double pct = overall.getPercentageUsed();
            tvPercentage.setText(String.format(Locale.getDefault(), "%.1f%%", pct));
            pbOverallBudget.setProgress((int) Math.min(100, Math.round(pct)));

            if (overall.isOverBudget()) {
                tvBudgetWarning.setVisibility(View.VISIBLE);
                tvBudgetWarning.setText("Alert: Monthly budget exceeded!");
                tvBudgetWarning.setTextColor(ContextCompat.getColor(requireContext(), R.color.spendly_expense));
            } else if (overall.isNearThreshold()) {
                tvBudgetWarning.setVisibility(View.VISIBLE);
                tvBudgetWarning.setText("Warning: You have used over 80% of your monthly budget.");
                tvBudgetWarning.setTextColor(ContextCompat.getColor(requireContext(), R.color.spendly_warning));
            } else {
                tvBudgetWarning.setVisibility(View.GONE);
            }
        } else {
            tvTotalSpent.setText("Spent: " + repository.formatCurrency(repository.getCurrentMonthExpenses()));
            tvRemaining.setText("Remaining: —");
            tvPercentage.setText("0.0%");
            pbOverallBudget.setProgress(0);
            tvBudgetWarning.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDeleteBudget(Budget budget) {
        repository.deleteBudget(budget.getId());
        loadBudgets();
        Toast.makeText(requireContext(), "Budget removed", Toast.LENGTH_SHORT).show();
    }

    // Savings Goals
    private void pickGoalDeadline() {
        Calendar cal = Calendar.getInstance();
        if (goalDeadlineMillis > 0) cal.setTimeInMillis(goalDeadlineMillis);
        new DatePickerDialog(requireContext(), (picker, year, month, dayOfMonth) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, dayOfMonth, 23, 59, 59);
            goalDeadlineMillis = chosen.getTimeInMillis();
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            tvGoalDeadlinePicker.setText(sdf.format(new Date(goalDeadlineMillis)));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveGoal() {
        String name = etGoalName.getText().toString().trim();
        String targetStr = etGoalTarget.getText().toString().trim();
        if (name.isEmpty()) {
            etGoalName.setError("Goal name required");
            return;
        }
        long targetPaise;
        try {
            targetPaise = CurrencyUtils.parseRupeesToPaise(targetStr);
            if (targetPaise <= 0) {
                etGoalTarget.setError("Target must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            etGoalTarget.setError("Enter a valid amount");
            return;
        }

        if (editingGoal != null) {
            editingGoal.setName(name);
            editingGoal.setTargetAmountPaise(targetPaise);
            editingGoal.setDeadline(goalDeadlineMillis);
            repository.updateSavingsGoal(editingGoal);
            Toast.makeText(requireContext(), "Goal updated", Toast.LENGTH_SHORT).show();
        } else {
            SavingsGoal goal = new SavingsGoal();
            goal.setName(name);
            goal.setTargetAmountPaise(targetPaise);
            goal.setDeadline(goalDeadlineMillis);
            repository.saveSavingsGoal(goal);
            Toast.makeText(requireContext(), "Savings goal created", Toast.LENGTH_SHORT).show();
        }
        resetGoalForm();
        loadGoals();
    }

    private void resetGoalForm() {
        editingGoal = null;
        tvGoalFormTitle.setText("Create Savings Goal");
        btnSaveGoal.setText("Save Goal");
        btnCancelGoalEdit.setVisibility(View.GONE);
        etGoalName.setText("");
        etGoalTarget.setText("");
        goalDeadlineMillis = 0L;
        tvGoalDeadlinePicker.setText("Set Deadline");
    }

    private void loadGoals() {
        List<SavingsGoal> goals = repository.getAllGoals();
        goalAdapter.updateGoals(goals);
        tvEmptyGoals.setVisibility(goals.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onContributeGoal(SavingsGoal goal) {
        EditText input = new EditText(requireContext());
        input.setHint("Contribution amount in ₹");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);

        new AlertDialog.Builder(requireContext())
                .setTitle("Contribute to " + goal.getName())
                .setView(input)
                .setPositiveButton("Add", (d, w) -> {
                    try {
                        long paise = CurrencyUtils.parseRupeesToPaise(input.getText().toString());
                        if (paise <= 0) {
                            Toast.makeText(requireContext(), "Enter amount > 0", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        SavingsContribution c = new SavingsContribution();
                        c.setGoalId(goal.getId());
                        c.setAmountPaise(paise);
                        repository.addContribution(c);
                        loadGoals();
                        Toast.makeText(requireContext(), "Contribution added", Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEditGoal(SavingsGoal goal) {
        editingGoal = goal;
        tvGoalFormTitle.setText("Edit Savings Goal");
        btnSaveGoal.setText("Update Goal");
        btnCancelGoalEdit.setVisibility(View.VISIBLE);
        etGoalName.setText(goal.getName());
        etGoalTarget.setText(CurrencyUtils.formatPaiseForInput(goal.getTargetAmountPaise()));
        goalDeadlineMillis = goal.getDeadline();
        if (goalDeadlineMillis > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            tvGoalDeadlinePicker.setText(sdf.format(new Date(goalDeadlineMillis)));
        } else {
            tvGoalDeadlinePicker.setText("Set Deadline");
        }
    }

    @Override
    public void onDeleteGoal(SavingsGoal goal) {
        repository.deleteSavingsGoal(goal.getId());
        if (editingGoal != null && editingGoal.getId() == goal.getId()) {
            resetGoalForm();
        }
        loadGoals();
        Toast.makeText(requireContext(), "Goal deleted", Toast.LENGTH_SHORT).show();
    }

    // Recurring Bills
    private void pickBillDueDate() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(billDueDateMillis);
        new DatePickerDialog(requireContext(), (picker, year, month, dayOfMonth) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, dayOfMonth, 12, 0, 0);
            billDueDateMillis = chosen.getTimeInMillis();
            updateBillDueDateLabel();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateBillDueDateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        tvBillDueDatePicker.setText(sdf.format(new Date(billDueDateMillis)));
    }

    private void addBill() {
        String title = etBillTitle.getText().toString().trim();
        String amountStr = etBillAmount.getText().toString().trim();
        if (title.isEmpty()) {
            etBillTitle.setError("Title required");
            return;
        }
        long amountPaise;
        try {
            amountPaise = CurrencyUtils.parseRupeesToPaise(amountStr);
            if (amountPaise <= 0) {
                etBillAmount.setError("Amount must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            etBillAmount.setError("Enter a valid amount");
            return;
        }

        RecurringBill bill = new RecurringBill();
        bill.setTitle(title);
        bill.setAmountPaise(amountPaise);
        bill.setType(spBillType.getSelectedItemPosition());
        bill.setFrequency(spBillFrequency.getSelectedItemPosition());
        bill.setPaymentMethod(spBillPaymentMethod.getSelectedItemPosition());
        bill.setDueDate(billDueDateMillis);
        bill.setPaid(false);

        repository.addRecurringBill(bill);
        etBillTitle.setText("");
        etBillAmount.setText("");
        loadBills();
        Toast.makeText(requireContext(), "Bill added", Toast.LENGTH_SHORT).show();
    }

    private void loadBills() {
        List<RecurringBill> bills = repository.getAllBills();
        billAdapter.updateBills(bills);
        tvEmptyBills.setVisibility(bills.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onTogglePaid(RecurringBill bill) {
        repository.setBillPaidStatus(bill.getId(), !bill.isPaid());
        loadBills();
    }

    @Override
    public void onDeleteBill(RecurringBill bill) {
        repository.deleteRecurringBill(bill.getId());
        loadBills();
        Toast.makeText(requireContext(), "Bill deleted", Toast.LENGTH_SHORT).show();
    }
}
