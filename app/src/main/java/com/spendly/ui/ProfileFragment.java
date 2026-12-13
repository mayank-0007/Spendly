package com.spendly.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import com.spendly.CurrencyUtils;
import com.spendly.R;
import com.spendly.Repository;
import com.spendly.UserProfile;

public class ProfileFragment extends Fragment {

    private Repository repository;
    private UserProfile userProfile;

    private EditText etName;
    private EditText etMonthlyIncome;
    private RadioGroup rgTheme;
    private TextView tvCurrentIncome;
    private TextView tvCurrentSavings;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        repository = new Repository(requireContext());
        userProfile = repository.getUserProfile();

        initComponents(view);
        loadUserData();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (repository != null) {
            userProfile = repository.getUserProfile();
            loadUserData();
        }
    }

    private void initComponents(View view) {
        etName = view.findViewById(R.id.etName);
        etMonthlyIncome = view.findViewById(R.id.etMonthlyIncome);
        rgTheme = view.findViewById(R.id.rgTheme);
        tvCurrentIncome = view.findViewById(R.id.tvCurrentIncome);
        tvCurrentSavings = view.findViewById(R.id.tvCurrentSavings);

        Button btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        Button btnViewAlerts = view.findViewById(R.id.btnViewAlerts);
        Button btnAboutSpendly = view.findViewById(R.id.btnAboutSpendly);
        Button btnResetData = view.findViewById(R.id.btnResetData);

        btnSaveProfile.setOnClickListener(v -> saveProfile());
        btnViewAlerts.setOnClickListener(v ->
                AlertsDialogHelper.showAlertsDialog(requireContext(), repository, null));
        btnAboutSpendly.setOnClickListener(v -> showAboutDialog());
        btnResetData.setOnClickListener(v -> confirmResetData());
    }

    private void loadUserData() {
        if (userProfile != null) {
            etName.setText(userProfile.getName());
            etMonthlyIncome.setText(CurrencyUtils.formatPaiseForInput(userProfile.getMonthlyIncomePaise()));
            int themePref = userProfile.getThemePreference();
            if (themePref == 1) {
                rgTheme.check(R.id.rbThemeDark);
            } else if (themePref == 2) {
                rgTheme.check(R.id.rbThemeLight);
            } else {
                rgTheme.check(R.id.rbThemeDefault);
            }
            tvCurrentIncome.setText(repository.formatCurrency(userProfile.getMonthlyIncomePaise()));
        }
        tvCurrentSavings.setText(repository.formatCurrency(repository.calculateMonthlySavings()));
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String incomeStr = etMonthlyIncome.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Name required");
            return;
        }

        long monthlyIncomePaise = 0;
        if (!incomeStr.isEmpty()) {
            try {
                monthlyIncomePaise = CurrencyUtils.parseRupeesToPaise(incomeStr);
            } catch (NumberFormatException e) {
                etMonthlyIncome.setError("Invalid income amount");
                return;
            }
        }

        int themePreference = 0;
        int checkedId = rgTheme.getCheckedRadioButtonId();
        if (checkedId == R.id.rbThemeDark) {
            themePreference = 1;
        } else if (checkedId == R.id.rbThemeLight) {
            themePreference = 2;
        }

        if (userProfile == null) {
            userProfile = new UserProfile();
        }
        userProfile.setName(name);
        userProfile.setMonthlyIncomePaise(monthlyIncomePaise);
        userProfile.setThemePreference(themePreference);

        repository.saveUserProfile(userProfile);
        tvCurrentIncome.setText(repository.formatCurrency(monthlyIncomePaise));

        if (themePreference == 1) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else if (themePreference == 2) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }

        Toast.makeText(requireContext(), "Profile saved", Toast.LENGTH_SHORT).show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("About Spendly")
                .setMessage("Spendly — Smart Expense Tracker (v1.0)\n\n"
                        + "• Offline-first personal finance manager\n"
                        + "• Indian Rupee (₹) precision-safe paise accounting\n"
                        + "• Room SQLite local persistence\n"
                        + "• Budgets, Savings Goals, Recurring Bills & Insights")
                .setPositiveButton("OK", null)
                .show();
    }

    private void confirmResetData() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Reset All Data")
                .setMessage("This will permanently delete all transactions, budgets, savings goals, bills, and alerts. Continue?")
                .setPositiveButton("Reset", (d, w) -> {
                    repository.resetAllData();
                    userProfile = repository.getUserProfile();
                    loadUserData();
                    Toast.makeText(requireContext(), "All data has been reset", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
