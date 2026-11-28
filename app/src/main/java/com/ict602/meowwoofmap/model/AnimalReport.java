package com.ict602.meowwoofmap.model;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Immutable data model representing a single stray animal report from the PHP/MySQL backend.
 */
public class AnimalReport {

    public static final String CATEGORY_NEEDS_HELP = "Needs Help";
    public static final String CATEGORY_FEEDING_SPOT = "Feeding Spot";
    public static final String CATEGORY_UP_FOR_ADOPTION = "Up for Adoption";

    private final int id;
    private final String username;
    private final String reportedAt;
    private final String userAgent;
    private final String locationName;
    private final double latitude;
    private final double longitude;
    private final String category;
    private final String description;

    public AnimalReport(
            int id,
            String username,
            String reportedAt,
            String userAgent,
            String locationName,
            double latitude,
            double longitude,
            String category,
            String description
    ) {
        this.id = id;
        this.username = username;
        this.reportedAt = reportedAt;
        this.userAgent = userAgent;
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.category = category;
        this.description = description;
    }

    public static AnimalReport fromJson(JSONObject obj) throws JSONException {
        return new AnimalReport(
                obj.optInt("id", 0),
                obj.optString("username", "Anonymous"),
                obj.optString("reported_at", ""),
                obj.optString("user_agent", ""),
                obj.optString("location_name", ""),
                obj.getDouble("latitude"),
                obj.getDouble("longitude"),
                obj.optString("category", CATEGORY_NEEDS_HELP),
                obj.optString("description", "")
        );
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getReportedAt() {
        return reportedAt;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public String getLocationName() {
        return locationName;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Format MySQL datetime ("yyyy-MM-dd HH:mm:ss") for friendly InfoWindow display.
     */
    public String getFormattedDate() {
        if (reportedAt == null || reportedAt.trim().isEmpty()) {
            return "-";
        }
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.ENGLISH);
        try {
            Date parsed = inputFormat.parse(reportedAt.trim());
            if (parsed != null) {
                return outputFormat.format(parsed);
            }
        } catch (ParseException ignored) {
            // Fall back to raw timestamp string if server format differs.
        }
        return reportedAt;
    }
}
