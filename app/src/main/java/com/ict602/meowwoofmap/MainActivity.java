package com.ict602.meowwoofmap;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.ict602.meowwoofmap.model.AnimalReport;
import com.ict602.meowwoofmap.ui.AboutFragment;
import com.ict602.meowwoofmap.ui.MapFragment;
import com.ict602.meowwoofmap.ui.ReportFragment;

/**
 * Main host activity managing the top app bar, Light Mode theme, and 3-tab bottom navigation.
 */
public class MainActivity extends AppCompatActivity {

    private MaterialToolbar topAppBar;
    private BottomNavigationView bottomNavigation;

    private int pendingFocusReportId = -1;
    private double pendingFocusLat = Double.NaN;
    private double pendingFocusLng = Double.NaN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        WindowInsetsControllerCompat insetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(true);

        setContentView(R.layout.activity_main);

        View rootView = findViewById(R.id.main);
        topAppBar = findViewById(R.id.top_app_bar);
        bottomNavigation = findViewById(R.id.bottom_navigation);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, 0);
            topAppBar.setPadding(
                    topAppBar.getPaddingLeft(),
                    systemBars.top,
                    topAppBar.getPaddingRight(),
                    topAppBar.getPaddingBottom()
            );
            bottomNavigation.setPadding(
                    bottomNavigation.getPaddingLeft(),
                    bottomNavigation.getPaddingTop(),
                    bottomNavigation.getPaddingRight(),
                    systemBars.bottom
            );
            return insets;
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_map) {
                MapFragment mapFragment = MapFragment.newInstance(
                        pendingFocusReportId,
                        pendingFocusLat,
                        pendingFocusLng
                );
                pendingFocusReportId = -1;
                pendingFocusLat = Double.NaN;
                pendingFocusLng = Double.NaN;
                showFragment(mapFragment, R.string.subtitle_map);
                return true;
            } else if (itemId == R.id.nav_report) {
                showFragment(new ReportFragment(), R.string.subtitle_report);
                return true;
            } else if (itemId == R.id.nav_about) {
                showFragment(new AboutFragment(), R.string.subtitle_about);
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_map);
        } else {
            updateToolbarSubtitle(bottomNavigation.getSelectedItemId());
        }
    }

    /**
     * Programmatically switch the active bottom navigation tab.
     */
    public void switchToTab(@IdRes int menuItemId) {
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(menuItemId);
        }
    }

    /**
     * Switch back to the Map tab and focus/open the InfoWindow of the newly submitted report.
     */
    public void onReportSubmitted(@Nullable AnimalReport createdReport) {
        if (createdReport != null) {
            pendingFocusReportId = createdReport.getId();
            pendingFocusLat = createdReport.getLatitude();
            pendingFocusLng = createdReport.getLongitude();
        } else {
            pendingFocusReportId = -1;
            pendingFocusLat = Double.NaN;
            pendingFocusLng = Double.NaN;
        }
        switchToTab(R.id.nav_map);
    }

    private void showFragment(@NonNull Fragment fragment, @StringRes int subtitleRes) {
        topAppBar.setSubtitle(subtitleRes);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void updateToolbarSubtitle(@IdRes int selectedId) {
        if (selectedId == R.id.nav_report) {
            topAppBar.setSubtitle(R.string.subtitle_report);
        } else if (selectedId == R.id.nav_about) {
            topAppBar.setSubtitle(R.string.subtitle_about);
        } else {
            topAppBar.setSubtitle(R.string.subtitle_map);
        }
    }
}
