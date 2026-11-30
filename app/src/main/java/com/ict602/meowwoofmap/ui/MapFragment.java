package com.ict602.meowwoofmap.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.ict602.meowwoofmap.MainActivity;
import com.ict602.meowwoofmap.R;
import com.ict602.meowwoofmap.model.AnimalReport;
import com.ict602.meowwoofmap.network.ApiClient;
import com.ict602.meowwoofmap.util.MarkerIconHelper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Displays the live Google Map with user's current GPS location and dynamic server markers.
 */
public class MapFragment extends Fragment implements OnMapReadyCallback {

    private static final double DEFAULT_LAT = 6.4472;
    private static final double DEFAULT_LNG = 100.2797;
    private static final float DEFAULT_ZOOM = 14f;
    private static final float USER_ZOOM = 15.5f;
    private static final float FOCUS_ZOOM = 16f;
    private static final float PLACE_SEARCH_ZOOM = 15f;
    private static final String FILTER_ALL = "All";

    private static final String ARG_FOCUS_ID = "arg_focus_id";
    private static final String ARG_FOCUS_LAT = "arg_focus_lat";
    private static final String ARG_FOCUS_LNG = "arg_focus_lng";

    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private CancellationTokenSource locationCancelToken;
    private ExecutorService searchGeocodeExecutor;

    private View layoutTopOverlay;
    private View layoutMapFabs;
    private EditText etMapSearch;
    private ImageButton btnMapSearchClear;
    private ProgressBar progressMap;
    private TextView tvMapStatus;
    private MaterialCardView cardMapError;
    private TextView tvMapError;

    private final List<AnimalReport> allReports = new ArrayList<>();
    private final List<LatLng> displayedMarkerPositions = new ArrayList<>();
    private String activeCategoryFilter = FILTER_ALL;
    private String activeSearchQuery = "";

    private int pendingFocusReportId = -1;
    private double pendingFocusLat = Double.NaN;
    private double pendingFocusLng = Double.NaN;

    public static MapFragment newInstance(int focusReportId, double focusLat, double focusLng) {
        MapFragment fragment = new MapFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_FOCUS_ID, focusReportId);
        args.putDouble(ARG_FOCUS_LAT, focusLat);
        args.putDouble(ARG_FOCUS_LNG, focusLng);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = getArguments();
        if (args != null) {
            pendingFocusReportId = args.getInt(ARG_FOCUS_ID, -1);
            pendingFocusLat = args.getDouble(ARG_FOCUS_LAT, Double.NaN);
            pendingFocusLng = args.getDouble(ARG_FOCUS_LNG, Double.NaN);
        }
    }

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (!isAdded()) {
                    return;
                }
                if (hasLocationPermission()) {
                    enableMyLocationAndCenter(true);
                } else {
                    Toast.makeText(
                            requireContext(),
                            R.string.map_location_permission_denied,
                            Toast.LENGTH_LONG
                    ).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        searchGeocodeExecutor = Executors.newSingleThreadExecutor();

        layoutTopOverlay = view.findViewById(R.id.layout_top_overlay);
        layoutMapFabs = view.findViewById(R.id.layout_map_fabs);
        etMapSearch = view.findViewById(R.id.et_map_search);
        btnMapSearchClear = view.findViewById(R.id.btn_map_search_clear);
        ImageButton btnMapSearchGo = view.findViewById(R.id.btn_map_search_go);

        progressMap = view.findViewById(R.id.progress_map);
        tvMapStatus = view.findViewById(R.id.tv_map_status);
        cardMapError = view.findViewById(R.id.card_map_error);
        tvMapError = view.findViewById(R.id.tv_map_error);

        MaterialButton retryButton = view.findViewById(R.id.btn_map_retry);
        FloatingActionButton fabMyLocation = view.findViewById(R.id.fab_my_location);
        FloatingActionButton fabRefresh = view.findViewById(R.id.fab_refresh);
        FloatingActionButton fabFitMarkers = view.findViewById(R.id.fab_fit_markers);
        FloatingActionButton fabReport = view.findViewById(R.id.fab_report);
        ChipGroup chipGroupFilter = view.findViewById(R.id.chip_group_filter);

        btnMapSearchGo.setOnClickListener(v -> performMapSearch());
        btnMapSearchClear.setOnClickListener(v -> {
            etMapSearch.setText("");
            hideKeyboard();
            activeSearchQuery = "";
            renderMarkers(false);
        });

        etMapSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean hasText = s != null && s.length() > 0;
                btnMapSearchClear.setVisibility(hasText ? View.VISIBLE : View.GONE);
                if (!hasText && !activeSearchQuery.isEmpty()) {
                    activeSearchQuery = "";
                    renderMarkers(false);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        etMapSearch.setOnEditorActionListener((v, actionId, event) -> {
            boolean isEnter = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_SEARCH || isEnter) {
                performMapSearch();
                return true;
            }
            return false;
        });

        retryButton.setOnClickListener(v -> loadReportsFromServer());
        fabRefresh.setOnClickListener(v -> loadReportsFromServer());
        fabFitMarkers.setOnClickListener(v -> fitAllMarkers());
        fabMyLocation.setOnClickListener(v -> handleMyLocationClick());
        fabReport.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_report);
            }
        });

        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chip_filter_needs_help) {
                activeCategoryFilter = AnimalReport.CATEGORY_NEEDS_HELP;
            } else if (checkedId == R.id.chip_filter_feeding) {
                activeCategoryFilter = AnimalReport.CATEGORY_FEEDING_SPOT;
            } else if (checkedId == R.id.chip_filter_adoption) {
                activeCategoryFilter = AnimalReport.CATEGORY_UP_FOR_ADOPTION;
            } else {
                activeCategoryFilter = FILTER_ALL;
            }
            renderMarkers(false);
        });

        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map_view);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        if (!isAdded()) {
            return;
        }
        googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(false);
        googleMap.getUiSettings().setCompassEnabled(true);
        googleMap.getUiSettings().setMapToolbarEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(false);

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                new LatLng(DEFAULT_LAT, DEFAULT_LNG),
                DEFAULT_ZOOM
        ));

        googleMap.setInfoWindowAdapter(new ReportInfoWindowAdapter());
        applyDynamicMapPadding();

        if (hasLocationPermission()) {
            enableMyLocationAndCenter(!hasPendingFocus());
        } else {
            requestLocationPermissions();
        }

        loadReportsFromServer();
    }

    private void applyDynamicMapPadding() {
        if (layoutTopOverlay == null || layoutMapFabs == null) {
            return;
        }
        layoutTopOverlay.post(() -> {
            if (!isAdded() || googleMap == null) {
                return;
            }
            float density = getResources().getDisplayMetrics().density;
            int topPadding = layoutTopOverlay.getHeight();
            int rightPadding = layoutMapFabs.getWidth() + Math.round(24 * density);
            int bottomPadding = Math.round(8 * density);
            googleMap.setPadding(0, topPadding, rightPadding, bottomPadding);
        });
    }

    private boolean hasPendingFocus() {
        return pendingFocusReportId > 0
                || (!Double.isNaN(pendingFocusLat) && !Double.isNaN(pendingFocusLng));
    }

    /**
     * Public helper so other tabs (e.g. ReportFragment) can trigger a live marker refresh.
     */
    public void refreshReports() {
        if (isAdded()) {
            loadReportsFromServer();
        }
    }

    private void loadReportsFromServer() {
        if (!isAdded()) {
            return;
        }
        progressMap.setVisibility(View.VISIBLE);
        tvMapStatus.setText(R.string.map_loading_reports);
        cardMapError.setVisibility(View.GONE);

        ApiClient.getInstance(requireContext()).fetchReports(new ApiClient.ReportsCallback() {
            @Override
            public void onSuccess(List<AnimalReport> reports) {
                if (!isAdded()) {
                    return;
                }
                progressMap.setVisibility(View.GONE);
                cardMapError.setVisibility(View.GONE);
                allReports.clear();
                allReports.addAll(reports);
                renderMarkers(false);
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded()) {
                    return;
                }
                progressMap.setVisibility(View.GONE);
                tvMapStatus.setText(allReports.isEmpty()
                        ? getString(R.string.map_empty_reports)
                        : getString(R.string.map_showing_count, allReports.size()));
                tvMapError.setText(errorMessage);
                cardMapError.setVisibility(View.VISIBLE);
            }
        });
    }

    private void renderMarkers(boolean focusFirstMatch) {
        if (googleMap == null || !isAdded()) {
            return;
        }

        googleMap.clear();
        displayedMarkerPositions.clear();
        int visibleCount = 0;
        Marker focusTarget = null;
        Marker firstVisibleMarker = null;
        String queryLower = activeSearchQuery.toLowerCase(Locale.ENGLISH);

        for (AnimalReport report : allReports) {
            if (!FILTER_ALL.equals(activeCategoryFilter)
                    && !activeCategoryFilter.equals(report.getCategory())) {
                continue;
            }
            if (!queryLower.isEmpty() && !matchesSearch(report, queryLower)) {
                continue;
            }

            LatLng position = new LatLng(report.getLatitude(), report.getLongitude());
            MarkerOptions options = new MarkerOptions()
                    .position(position)
                    .title(report.getCategory())
                    .snippet(report.getDescription())
                    .icon(MarkerIconHelper.getMarkerIcon(requireContext(), report.getCategory()));

                Marker marker = googleMap.addMarker(options);
                if (marker != null) {
                    marker.setTag(report);
                    displayedMarkerPositions.add(marker.getPosition());
                    visibleCount++;
                    if (firstVisibleMarker == null) {
                        firstVisibleMarker = marker;
                    }

                if (pendingFocusReportId > 0 && report.getId() == pendingFocusReportId) {
                    focusTarget = marker;
                } else if (focusTarget == null
                        && !Double.isNaN(pendingFocusLat)
                        && !Double.isNaN(pendingFocusLng)
                        && Math.abs(report.getLatitude() - pendingFocusLat) < 1e-5
                        && Math.abs(report.getLongitude() - pendingFocusLng) < 1e-5) {
                    focusTarget = marker;
                }
            }
        }

        if (focusTarget != null) {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                    focusTarget.getPosition(),
                    FOCUS_ZOOM
            ));
            focusTarget.showInfoWindow();
            pendingFocusReportId = -1;
            pendingFocusLat = Double.NaN;
            pendingFocusLng = Double.NaN;
        } else if (focusFirstMatch && firstVisibleMarker != null) {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                    firstVisibleMarker.getPosition(),
                    USER_ZOOM
            ));
            firstVisibleMarker.showInfoWindow();
        }

        if (visibleCount == 0) {
            tvMapStatus.setText(R.string.map_empty_reports);
        } else if (!queryLower.isEmpty()) {
            tvMapStatus.setText(getString(R.string.map_search_showing_matches, visibleCount));
        } else {
            tvMapStatus.setText(getString(R.string.map_showing_count, visibleCount));
        }
    }

    /**
     * Adjusts the map camera to display all currently filtered markers.
     */
    private void fitAllMarkers() {
        if (googleMap == null || !isAdded() || getView() == null) {
            return;
        }

        if (displayedMarkerPositions.isEmpty()) {
            Toast.makeText(
                    requireContext(),
                    R.string.map_fit_markers_empty,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        LatLngBounds.Builder builder = new LatLngBounds.Builder();

        for (LatLng position : displayedMarkerPositions) {
            builder.include(position);
        }

        LatLngBounds bounds = builder.build();

        // Handle a single marker or markers at identical coordinates.
        if (bounds.southwest.equals(bounds.northeast)) {
            googleMap.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                            bounds.southwest,
                            FOCUS_ZOOM
                    )
            );
            return;
        }

        // Ensure the map layout is ready before fitting the camera.
        View mapView = getView().findViewById(R.id.map_view);

        if (mapView == null || !mapView.isLaidOut()
                || mapView.getWidth() == 0
                || mapView.getHeight() == 0) {
            return;
        }

        int padding = Math.round(
                32 * getResources().getDisplayMetrics().density
        );

        googleMap.animateCamera(
                CameraUpdateFactory.newLatLngBounds(bounds, padding)
        );
    }

    private boolean matchesSearch(@NonNull AnimalReport report, @NonNull String queryLower) {
        return containsIgnoreCase(report.getLocationName(), queryLower)
                || containsIgnoreCase(report.getDescription(), queryLower)
                || containsIgnoreCase(report.getUsername(), queryLower)
                || containsIgnoreCase(report.getCategory(), queryLower);
    }

    private boolean containsIgnoreCase(@Nullable String value, @NonNull String queryLower) {
        return value != null && value.toLowerCase(Locale.ENGLISH).contains(queryLower);
    }

    private void performMapSearch() {
        if (!isAdded() || googleMap == null) {
            return;
        }
        hideKeyboard();

        String query = etMapSearch.getText() != null ? etMapSearch.getText().toString().trim() : "";
        if (query.isEmpty()) {
            activeSearchQuery = "";
            renderMarkers(false);
            return;
        }

        String queryLower = query.toLowerCase(Locale.ENGLISH);
        int matchingCount = 0;
        for (AnimalReport report : allReports) {
            boolean matchesCategory = FILTER_ALL.equals(activeCategoryFilter)
                    || activeCategoryFilter.equals(report.getCategory());
            if (matchesCategory && matchesSearch(report, queryLower)) {
                matchingCount++;
            }
        }

        if (matchingCount > 0) {
            activeSearchQuery = query;
            renderMarkers(true);
            return;
        }

        activeSearchQuery = "";
        renderMarkers(false);
        geocodePlaceSearch(query);
    }

    private void geocodePlaceSearch(@NonNull String query) {
        if (!isAdded() || !Geocoder.isPresent()) {
            Toast.makeText(
                    requireContext(),
                    getString(R.string.map_search_no_results, query),
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        progressMap.setVisibility(View.VISIBLE);
        Geocoder geocoder = new Geocoder(requireContext().getApplicationContext(), Locale.getDefault());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            geocoder.getFromLocationName(query, 1, addresses -> {
                if (!isAdded()) {
                    return;
                }
                requireActivity().runOnUiThread(() -> handleGeocodeSearchResult(query, addresses));
            });
        } else {
            searchGeocodeExecutor.execute(() -> {
                List<Address> addresses = null;
                try {
                    @SuppressWarnings("deprecation")
                    List<Address> resolved = geocoder.getFromLocationName(query, 1);
                    addresses = resolved;
                } catch (IOException ignored) {
                    // Handled as not found below.
                }
                List<Address> finalAddresses = addresses;
                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> handleGeocodeSearchResult(query, finalAddresses));
                }
            });
        }
    }

    private void handleGeocodeSearchResult(@NonNull String query, @Nullable List<Address> addresses) {
        if (!isAdded()) {
            return;
        }
        progressMap.setVisibility(View.GONE);
        if (googleMap == null || addresses == null || addresses.isEmpty()) {
            Toast.makeText(
                    requireContext(),
                    getString(R.string.map_search_no_results, query),
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Address address = addresses.get(0);
        LatLng target = new LatLng(address.getLatitude(), address.getLongitude());
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(target, PLACE_SEARCH_ZOOM));

        String label = !TextUtils.isEmpty(address.getFeatureName())
                ? address.getFeatureName()
                : query;
        tvMapStatus.setText(getString(R.string.map_search_moved_to_place, label));
    }

    private void hideKeyboard() {
        if (!isAdded() || etMapSearch == null) {
            return;
        }
        etMapSearch.clearFocus();
        InputMethodManager imm = (InputMethodManager) requireContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etMapSearch.getWindowToken(), 0);
        }
    }

    private void handleMyLocationClick() {
        if (hasLocationPermission()) {
            enableMyLocationAndCenter(true);
        } else {
            requestLocationPermissions();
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

    private void requestLocationPermissions() {
        locationPermissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }

    @SuppressLint("MissingPermission")
    private void enableMyLocationAndCenter(boolean animateCamera) {
        if (googleMap == null || !hasLocationPermission() || !isAdded()) {
            return;
        }

        googleMap.setMyLocationEnabled(true);

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (!isAdded() || googleMap == null) {
                return;
            }
            if (location != null) {
                if (animateCamera) {
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(location.getLatitude(), location.getLongitude()),
                            USER_ZOOM
                    ));
                }
                return;
            }

            if (locationCancelToken != null) {
                locationCancelToken.cancel();
            }
            locationCancelToken = new CancellationTokenSource();
            fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    locationCancelToken.getToken()
            ).addOnSuccessListener(freshLocation -> {
                if (!isAdded() || googleMap == null) {
                    return;
                }
                if (freshLocation != null && animateCamera) {
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(freshLocation.getLatitude(), freshLocation.getLongitude()),
                            USER_ZOOM
                    ));
                } else if (freshLocation == null) {
                    Toast.makeText(
                            requireContext(),
                            R.string.map_location_unavailable,
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (locationCancelToken != null) {
            locationCancelToken.cancel();
            locationCancelToken = null;
        }
        if (searchGeocodeExecutor != null) {
            searchGeocodeExecutor.shutdownNow();
            searchGeocodeExecutor = null;
        }
        googleMap = null;
        displayedMarkerPositions.clear();
    }

    /**
     * Custom InfoWindow displaying Category, Description, Reporter Name, Date Reported, and Location.
     */
    private class ReportInfoWindowAdapter implements GoogleMap.InfoWindowAdapter {

        @Nullable
        @Override
        public View getInfoWindow(@NonNull Marker marker) {
            if (!isAdded()) {
                return null;
            }
            Object tag = marker.getTag();
            if (!(tag instanceof AnimalReport)) {
                return null;
            }

            AnimalReport report = (AnimalReport) tag;
            View windowView = LayoutInflater.from(requireContext())
                    .inflate(R.layout.info_window_report, null);

            TextView tvCategory = windowView.findViewById(R.id.tv_info_category);
            TextView tvDescription = windowView.findViewById(R.id.tv_info_description);
            TextView tvLocation = windowView.findViewById(R.id.tv_info_location);
            TextView tvReporter = windowView.findViewById(R.id.tv_info_reporter);
            TextView tvDate = windowView.findViewById(R.id.tv_info_date);

            String category = report.getCategory();
            tvCategory.setText(category);

            if (AnimalReport.CATEGORY_NEEDS_HELP.equals(category)) {
                tvCategory.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), R.color.mw_destructive_container));
                tvCategory.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.mw_destructive_text));
            } else if (AnimalReport.CATEGORY_FEEDING_SPOT.equals(category)) {
                tvCategory.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), R.color.mw_accent_container));
                tvCategory.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.mw_feeding_text));
            } else {
                tvCategory.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), R.color.mw_primary_container));
                tvCategory.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.mw_adoption_text));
            }

            tvDescription.setText(report.getDescription());
            tvLocation.setText(report.getLocationName());
            tvReporter.setText(getString(R.string.info_reported_by, report.getUsername()));
            tvDate.setText(report.getFormattedDate());

            return windowView;
        }

        @Nullable
        @Override
        public View getInfoContents(@NonNull Marker marker) {
            return null;
        }
    }
}
