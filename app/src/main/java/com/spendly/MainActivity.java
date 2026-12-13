package com.spendly;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavUI;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        navController = Navigation.findNavController(this, R.id.fragment_container);

        // Set up bottom navigation item selected listener
        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onItemSelected(@NonNull MenuItem item) {
                if (navController.getCurrentDestination() != null &&
                        navController.getCurrentDestination().getRoute().equals(item.getItemId())) {
                    return false; // Don't navigate to same destination
                }
                navController.navigate(item.getItemId());
                return true;
            }
        });

        // Set up navigation to handle up arrow and back stack
        NavigationUI.setupWithNavController(bottomNav, navController);

        // Set default selection (Home)
        // The NavController will handle the navigation
    }
}