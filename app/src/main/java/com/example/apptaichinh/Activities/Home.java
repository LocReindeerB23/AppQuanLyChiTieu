package com.example.apptaichinh.Activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.apptaichinh.Fragments.AccountFragment;
import com.example.apptaichinh.Fragments.BudgetsFragment;
import com.example.apptaichinh.Fragments.CategoryFragment;
import com.example.apptaichinh.Fragments.ReportFragment;
import com.example.apptaichinh.Fragments.TransactionFragment;
import com.example.apptaichinh.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Home extends AppCompatActivity {
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Mặc định load TransactionFragment
        if (savedInstanceState == null) {
            loadFragment(new TransactionFragment());
            bottomNavigationView.setSelectedItemId(R.id.nav_transaction);
        }

        // Xử lý chuyển tab chuẩn xác theo menu ID
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_transaction) {
                selectedFragment = new TransactionFragment();
            } else if (itemId == R.id.nav_category) {
                selectedFragment = new CategoryFragment();
            } else if (itemId == R.id.nav_budget) {
                selectedFragment = new BudgetsFragment();
            } else if (itemId == R.id.nav_report) {
                selectedFragment = new ReportFragment();
            } else if (itemId == R.id.nav_settings) {
                selectedFragment = new AccountFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }
            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}