package com.spendly.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.spendly.R;
import com.spendly.Repository;
import com.spendly.UserProfile;
import com.spendly.Transaction;
import java.text.DecimalFormat;
import java.util.List;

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

    private void initComponents(View view) {
        etName = view.findViewById(R.id.etName);
        etMonthlyIncome = view.findViewById(R.id.etMonthlyIncome);
        rgTheme = view.findViewById(R.id.rgTheme);
        tvCurrentIncome = view.findViewById(R.id.tvCurrentIncome);
        tvCurrentSavings = view.findViewById(R.id.tvCurrentSavings);

        Button btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnSaveProfile.setOnClickListener(v -> saveProfile());

        Button btnResetData = view.findViewById(R.id.btnResetData);
        btnResetData.setOnClickListener(v -> resetData());
    }

    private void loadUserData() {
        if (userProfile != null) {
            etName.setText(userProfile.getName());
            etMonthlyIncome.setText(String.format("%.2f", userProfile.getMonthlyIncome()));
            // Set theme radio button
            int themePref = userProfile.getThemePreference();
            switch (themePref) {
                case 1:
                    rgTheme.check(R.id.rbThemeDark);
                    break;
                case 2:
                    rgTheme.check(R.id.rbThemeLight);
                    break;
                default:
                    rgTheme.check(R.id.rbThemeDefault);
                    break;
            }
            tvCurrentIncome.setText(repository.formatCurrency(userProfile.getMonthlyIncomePaise()));
        }
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String incomeStr = etMonthlyIncome.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Name required");
            return;
        }

        long monthlyIncomePaise;
        try {
            double income = Double.parseDouble(incomeStr);
            monthlyIncomePaise = (long) (income * 100);
        } catch (NumberFormatException e) {
            etMonthlyIncome.setError("Invalid income amount");
            return;
        }

        int themePreference = 0;
        int checkedId = rgTheme.getCheckedRadioButtonId();
        if (checkedId == R.id.rbThemeDark) {
            themePreference = 1;
        } else if (checkedId == R.id.rbThemeLight) {
            themePreference = 2;
        }

        // Update user profile
        userProfile.setName(name);
        userProfile.setMonthlyIncomePaise(monthlyIncomePaise);
        userProfile.setThemePreference(themePreference);

        repository.saveUserProfile(userProfile);

        // Update UI
        tvCurrentIncome.setText(repository.formatCurrency(monthlyIncomePaise));

        Toast.makeText(requireContext(), "Profile saved successfully", Toast.LENGTH_SHORT).show();
    }

    private void resetData() {
        // Reset all data - this is a destructive operation
        // In a real app, this would show a confirmation dialog
        repository.getDatabase().destroyInstance();
        // Recreate database
        SpendlyDatabase db = SpendlyDatabase.getInstance(requireContext());
        
        // Reset user profile
        UserProfile defaultProfile = new UserProfile();
        defaultProfile.setName("User");
        defaultProfile.setMonthlyIncomePaise(0);
        defaultProfile.setThemePreference(0);
        repository.saveUserProfile(defaultProfile);

        Toast.makeText(requireContext(), "Data reset completed", Toast.LENGTH_SHORT).show();
    }
}