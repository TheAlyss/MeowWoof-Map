package com.ict602.meowwoofmap.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.ict602.meowwoofmap.BuildConfig;
import com.ict602.meowwoofmap.MainActivity;
import com.ict602.meowwoofmap.R;
import com.ict602.meowwoofmap.model.AnimalReport;
import com.ict602.meowwoofmap.network.ApiClient;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fast + Smart crowdsourced reporting form capturing GPS, Geocoder address, and device info automatically.
 */
public class ReportFragment extends Fragment {

    private FusedLocationProviderClient fusedLocationClient;
    private CancellationTokenSource gpsCancelToken;
    private ExecutorService geocodeExecutor;

    private NestedScrollView scrollReport;
    private MaterialCardView cardSubmitError;
    private TextView tvSubmitError;

    private TextInputLayout tilReporterName;
    private TextInputEditText etReporterName;

    private MaterialCardView cardNeedsHelp;
    private MaterialCardView cardFeeding;
    private MaterialCardView cardAdoption;
    private TextView tvCategoryError;

    private ChipGroup chipGroupAnimalType;
    private TextInputLayout tilDescription;
    private TextInputEditText etDescription;

    private ProgressBar progressGps;
    private TextView tvLocationAddress;
    private TextView tvGpsCoords;
    private TextView tvGpsError;
    private MaterialButton btnRefreshGps;

    private TextView tvDeviceInfo;
    private ProgressBar progressSubmit;
    private MaterialButton btnSubmitReport;

    private String selectedCategory = null;
    private Double currentLatitude = null;
    private Double currentLongitude = null;
    private String currentLocationName = "";
    private String deviceInfoString = "";

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (!isAdded()) {
                    return;
                }
                if (hasLocationPermission()) {
                    fetchCurrentLocation();
                } else {
                    showGpsError(getString(R.string.report_gps_permission_needed));
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        geocodeExecutor = Executors.newSingleThreadExecutor();

        scrollReport = view.findViewById(R.id.scroll_report);
        cardSubmitError = view.findViewById(R.id.card_submit_error);
        tvSubmitError = view.findViewById(R.id.tv_submit_error);

        tilReporterName = view.findViewById(R.id.til_reporter_name);
        etReporterName = view.findViewById(R.id.et_reporter_name);

        cardNeedsHelp = view.findViewById(R.id.card_cat_needs_help);
        cardFeeding = view.findViewById(R.id.card_cat_feeding);
        cardAdoption = view.findViewById(R.id.card_cat_adoption);
        tvCategoryError = view.findViewById(R.id.tv_category_error);

        chipGroupAnimalType = view.findViewById(R.id.chip_group_animal_type);
        tilDescription = view.findViewById(R.id.til_description);
        etDescription = view.findViewById(R.id.et_description);

        progressGps = view.findViewById(R.id.progress_gps);
        tvLocationAddress = view.findViewById(R.id.tv_location_address);
        tvGpsCoords = view.findViewById(R.id.tv_gps_coords);
        tvGpsError = view.findViewById(R.id.tv_gps_error);
        btnRefreshGps = view.findViewById(R.id.btn_refresh_gps);

        tvDeviceInfo = view.findViewById(R.id.tv_device_info);
        progressSubmit = view.findViewById(R.id.progress_submit);
        btnSubmitReport = view.findViewById(R.id.btn_submit_report);

        deviceInfoString = buildDeviceInfo();
        tvDeviceInfo.setText(deviceInfoString);

        cardNeedsHelp.setOnClickListener(v -> selectCategory(AnimalReport.CATEGORY_NEEDS_HELP));
        cardFeeding.setOnClickListener(v -> selectCategory(AnimalReport.CATEGORY_FEEDING_SPOT));
        cardAdoption.setOnClickListener(v -> selectCategory(AnimalReport.CATEGORY_UP_FOR_ADOPTION));

        btnRefreshGps.setOnClickListener(v -> handleRefreshGpsClick());
        btnSubmitReport.setOnClickListener(v -> validateAndSubmit());

        if (hasLocationPermission()) {
            fetchCurrentLocation();
        } else {
            tvLocationAddress.setText(R.string.report_gps_permission_needed);
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void selectCategory(@NonNull String category) {
        selectedCategory = category;
        tvCategoryError.setVisibility(View.GONE);

        updateCategoryCardStyle(
                cardNeedsHelp,
                AnimalReport.CATEGORY_NEEDS_HELP.equals(category),
                R.color.mw_destructive,
                R.color.mw_destructive_container
        );
        updateCategoryCardStyle(
                cardFeeding,
                AnimalReport.CATEGORY_FEEDING_SPOT.equals(category),
                R.color.mw_accent,
                R.color.mw_accent_container
        );
        updateCategoryCardStyle(
                cardAdoption,
                AnimalReport.CATEGORY_UP_FOR_ADOPTION.equals(category),
                R.color.mw_primary,
                R.color.mw_primary_container
        );

        if (AnimalReport.CATEGORY_NEEDS_HELP.equals(category)) {
            tilDescription.setHelperText(getString(R.string.report_helper_needs_help));
        } else if (AnimalReport.CATEGORY_FEEDING_SPOT.equals(category)) {
            tilDescription.setHelperText(getString(R.string.report_helper_feeding_spot));
        } else {
            tilDescription.setHelperText(getString(R.string.report_helper_adoption));
        }
    }

    private void updateCategoryCardStyle(
            @NonNull MaterialCardView card,
            boolean isSelected,
            @ColorRes int selectedStrokeColor,
            @ColorRes int selectedBgColor
    ) {
        float density = getResources().getDisplayMetrics().density;
        if (isSelected) {
            card.setStrokeWidth(Math.round(2.5f * density));
            card.setStrokeColor(ContextCompat.getColor(requireContext(), selectedStrokeColor));
            card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), selectedBgColor));
        } else {
            card.setStrokeWidth(Math.round(1f * density));
            card.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.mw_outline));
            card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.mw_surface));
        }
    }

    private void handleRefreshGpsClick() {
        if (hasLocationPermission()) {
            fetchCurrentLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private boolean hasLocationPermission() {
        if (!isAdded()) {
            return false;
        }
        boolean fine = ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
        return fine || coarse;
    }

    @SuppressLint("MissingPermission")
    private void fetchCurrentLocation() {
        if (!isAdded() || !hasLocationPermission()) {
            return;
        }

        progressGps.setVisibility(View.VISIBLE);
        tvGpsError.setVisibility(View.GONE);
        tvLocationAddress.setText(R.string.report_gps_locating);

        if (gpsCancelToken != null) {
            gpsCancelToken.cancel();
        }
        gpsCancelToken = new CancellationTokenSource();

        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                gpsCancelToken.getToken()
        ).addOnSuccessListener(location -> {
            if (!isAdded()) {
                return;
            }
            if (location != null) {
                applyResolvedLocation(location.getLatitude(), location.getLongitude());
            } else {
                fallbackToLastLocation();
            }
        }).addOnFailureListener(e -> {
            if (isAdded()) {
                fallbackToLastLocation();
            }
        });
    }

    @SuppressLint("MissingPermission")
    private void fallbackToLastLocation() {
        if (!isAdded() || !hasLocationPermission()) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(lastLocation -> {
            if (!isAdded()) {
                return;
            }
            if (lastLocation != null) {
                applyResolvedLocation(lastLocation.getLatitude(), lastLocation.getLongitude());
            } else {
                progressGps.setVisibility(View.GONE);
                showGpsError(getString(R.string.report_gps_unavailable));
            }
        }).addOnFailureListener(e -> {
            if (!isAdded()) {
                return;
            }
            progressGps.setVisibility(View.GONE);
            showGpsError(getString(R.string.report_gps_unavailable));
        });
    }

    private void applyResolvedLocation(double lat, double lng) {
        currentLatitude = lat;
        currentLongitude = lng;
        progressGps.setVisibility(View.GONE);
        tvGpsError.setVisibility(View.GONE);
        tvGpsCoords.setText(String.format(Locale.ENGLISH, "Lat: %.5f, Lng: %.5f", lat, lng));

        currentLocationName = String.format(Locale.ENGLISH, "GPS: %.5f, %.5f", lat, lng);
        tvLocationAddress.setText(R.string.report_gps_ready);

        resolveAddressAsync(lat, lng);
    }

    private void resolveAddressAsync(double lat, double lng) {
        if (!isAdded() || !Geocoder.isPresent()) {
            return;
        }

        Geocoder geocoder = new Geocoder(requireContext().getApplicationContext(), Locale.getDefault());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            geocoder.getFromLocation(lat, lng, 1, addresses -> {
                String formatted = formatAddressList(addresses);
                if (formatted != null && isAdded()) {
                    requireActivity().runOnUiThread(() -> {
                        if (isAdded()) {
                            currentLocationName = formatted;
                            tvLocationAddress.setText(formatted);
                        }
                    });
                }
            });
        } else {
            geocodeExecutor.execute(() -> {
                try {
                    @SuppressWarnings("deprecation")
                    List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
                    String formatted = formatAddressList(addresses);
                    if (formatted != null && isAdded()) {
                        requireActivity().runOnUiThread(() -> {
                            if (isAdded()) {
                                currentLocationName = formatted;
                                tvLocationAddress.setText(formatted);
                            }
                        });
                    }
                } catch (IOException ignored) {
                    // Keep GPS coordinate fallback string when Geocoder is offline.
                }
            });
        }
    }

    @Nullable
    private String formatAddressList(@Nullable List<Address> addresses) {
        if (addresses == null || addresses.isEmpty()) {
            return null;
        }
        Address addr = addresses.get(0);
        List<String> parts = new ArrayList<>();

        String street = addr.getThoroughfare();
        if (TextUtils.isEmpty(street)) {
            street = addr.getFeatureName();
        }
        String locality = addr.getLocality();
        if (TextUtils.isEmpty(locality)) {
            locality = addr.getSubAdminArea();
        }
        String admin = addr.getAdminArea();

        if (!TextUtils.isEmpty(street)) {
            parts.add(street);
        }
        if (!TextUtils.isEmpty(locality) && !parts.contains(locality)) {
            parts.add(locality);
        }
        if (!TextUtils.isEmpty(admin) && !parts.contains(admin)) {
            parts.add(admin);
        }

        if (!parts.isEmpty()) {
            return TextUtils.join(", ", parts);
        }
        if (addr.getMaxAddressLineIndex() >= 0) {
            return addr.getAddressLine(0);
        }
        return null;
    }

    private void showGpsError(@NonNull String message) {
        progressGps.setVisibility(View.GONE);
        tvLocationAddress.setText(R.string.report_gps_unavailable);
        tvGpsError.setText(message);
        tvGpsError.setVisibility(View.VISIBLE);
    }

    private void validateAndSubmit() {
        tilReporterName.setError(null);
        tvCategoryError.setVisibility(View.GONE);
        tilDescription.setError(null);
        tvGpsError.setVisibility(View.GONE);
        cardSubmitError.setVisibility(View.GONE);

        String username = etReporterName.getText() != null
                ? etReporterName.getText().toString().trim()
                : "";
        String rawDescription = etDescription.getText() != null
                ? etDescription.getText().toString().trim()
                : "";

        boolean valid = true;
        View firstErrorView = null;

        if (username.length() < 2) {
            tilReporterName.setError(getString(R.string.error_username_required));
            firstErrorView = tilReporterName;
            valid = false;
        }

        if (selectedCategory == null) {
            tvCategoryError.setText(R.string.error_category_required);
            tvCategoryError.setVisibility(View.VISIBLE);
            if (firstErrorView == null) {
                firstErrorView = cardNeedsHelp;
            }
            valid = false;
        }

        if (rawDescription.length() < 5) {
            tilDescription.setError(getString(R.string.error_description_required));
            if (firstErrorView == null) {
                firstErrorView = tilDescription;
            }
            valid = false;
        }

        if (currentLatitude == null || currentLongitude == null) {
            tvGpsError.setText(R.string.error_gps_required);
            tvGpsError.setVisibility(View.VISIBLE);
            if (firstErrorView == null) {
                firstErrorView = btnRefreshGps;
            }
            valid = false;
        }

        if (!valid) {
            if (firstErrorView != null) {
                View target = firstErrorView;
                scrollReport.post(() -> scrollReport.smoothScrollTo(0, Math.max(0, target.getTop() - 24)));
            }
            return;
        }

        String finalDescription = applyAnimalTypePrefix(rawDescription);

        JSONObject payload = new JSONObject();
        try {
            payload.put("username", username);
            payload.put("category", selectedCategory);
            payload.put("description", finalDescription);
            payload.put("latitude", currentLatitude);
            payload.put("longitude", currentLongitude);
            payload.put("location_name", currentLocationName);
            payload.put("user_agent", deviceInfoString);
        } catch (JSONException e) {
            showSubmitError(getString(R.string.error_network_parse));
            return;
        }

        setSubmittingState(true);

        ApiClient.getInstance(requireContext()).submitReport(payload, new ApiClient.SubmitCallback() {
            @Override
            public void onSuccess(AnimalReport createdReport, String message) {
                if (!isAdded()) {
                    return;
                }
                setSubmittingState(false);
                clearFormInputs();
                Toast.makeText(
                        requireContext(),
                        R.string.report_submit_success,
                        Toast.LENGTH_LONG
                ).show();

                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).onReportSubmitted(createdReport);
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded()) {
                    return;
                }
                setSubmittingState(false);
                showSubmitError(errorMessage);
            }
        });
    }

    private String applyAnimalTypePrefix(@NonNull String rawDescription) {
        int checkedChipId = chipGroupAnimalType.getCheckedChipId();
        String prefix = "";
        if (checkedChipId == R.id.chip_animal_cat) {
            prefix = "[Cat] ";
        } else if (checkedChipId == R.id.chip_animal_dog) {
            prefix = "[Dog] ";
        } else if (checkedChipId == R.id.chip_animal_both) {
            prefix = "[Cat & Dog] ";
        }

        if (prefix.isEmpty() || rawDescription.startsWith("[")) {
            return rawDescription;
        }
        return prefix + rawDescription;
    }

    private void setSubmittingState(boolean submitting) {
        btnSubmitReport.setEnabled(!submitting);
        btnRefreshGps.setEnabled(!submitting);
        btnSubmitReport.setText(submitting ? R.string.report_btn_submitting : R.string.report_btn_submit);
        progressSubmit.setVisibility(submitting ? View.VISIBLE : View.GONE);
    }

    private void showSubmitError(@NonNull String errorMessage) {
        tvSubmitError.setText(errorMessage);
        cardSubmitError.setVisibility(View.VISIBLE);
        scrollReport.post(() -> scrollReport.smoothScrollTo(0, 0));
    }

    private void clearFormInputs() {
        etReporterName.setText("");
        etDescription.setText("");
        chipGroupAnimalType.clearCheck();
        selectedCategory = null;
        updateCategoryCardStyle(cardNeedsHelp, false, R.color.mw_destructive, R.color.mw_destructive_container);
        updateCategoryCardStyle(cardFeeding, false, R.color.mw_accent, R.color.mw_accent_container);
        updateCategoryCardStyle(cardAdoption, false, R.color.mw_primary, R.color.mw_primary_container);
        tilDescription.setHelperText(getString(R.string.report_helper_needs_help));
    }

    private String buildDeviceInfo() {
        String manufacturer = Build.MANUFACTURER != null ? Build.MANUFACTURER.trim() : "";
        String model = Build.MODEL != null ? Build.MODEL.trim() : "Android Device";

        String deviceName;
        if (!manufacturer.isEmpty()
                && !model.toLowerCase(Locale.ENGLISH).startsWith(manufacturer.toLowerCase(Locale.ENGLISH))) {
            String capMfg = manufacturer.substring(0, 1).toUpperCase(Locale.ENGLISH)
                    + manufacturer.substring(1);
            deviceName = capMfg + " " + model;
        } else {
            deviceName = model;
        }

        return deviceName + " (Android " + Build.VERSION.RELEASE + ") | MeowWoofMap/"
                + BuildConfig.VERSION_NAME;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (gpsCancelToken != null) {
            gpsCancelToken.cancel();
            gpsCancelToken = null;
        }
        if (geocodeExecutor != null) {
            geocodeExecutor.shutdownNow();
            geocodeExecutor = null;
        }
    }
}
