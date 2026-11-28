package com.ict602.meowwoofmap.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.ict602.meowwoofmap.R;
import com.ict602.meowwoofmap.model.AnimalReport;

import java.util.HashMap;
import java.util.Map;

/**
 * Generates and caches distinct vector-based Google Map marker icons per report category.
 */
public final class MarkerIconHelper {

    private static final Map<String, BitmapDescriptor> CACHE = new HashMap<>();

    private MarkerIconHelper() {
    }

    public static BitmapDescriptor getMarkerIcon(@NonNull Context context, @NonNull String category) {
        BitmapDescriptor cached = CACHE.get(category);
        if (cached != null) {
            return cached;
        }

        @ColorRes int pinColorRes;
        @DrawableRes int iconRes;

        if (AnimalReport.CATEGORY_NEEDS_HELP.equals(category)) {
            pinColorRes = R.color.mw_destructive;
            iconRes = R.drawable.ic_cat_needs_help;
        } else if (AnimalReport.CATEGORY_FEEDING_SPOT.equals(category)) {
            pinColorRes = R.color.mw_accent;
            iconRes = R.drawable.ic_cat_feeding;
        } else {
            pinColorRes = R.color.mw_primary;
            iconRes = R.drawable.ic_cat_adoption;
        }

        float density = context.getResources().getDisplayMetrics().density;
        int widthPx = Math.round(40 * density);
        int heightPx = Math.round(48 * density);

        Bitmap bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        Drawable pinDrawable = ContextCompat.getDrawable(context, R.drawable.ic_map_pin_base);
        if (pinDrawable != null) {
            Drawable wrappedPin = DrawableCompat.wrap(pinDrawable).mutate();
            DrawableCompat.setTint(wrappedPin, ContextCompat.getColor(context, pinColorRes));
            wrappedPin.setBounds(0, 0, widthPx, heightPx);
            wrappedPin.draw(canvas);
        }

        Drawable innerDrawable = ContextCompat.getDrawable(context, iconRes);
        if (innerDrawable != null) {
            Drawable wrappedInner = DrawableCompat.wrap(innerDrawable).mutate();
            DrawableCompat.setTint(wrappedInner, Color.WHITE);
            int iconSize = Math.round(18 * density);
            int left = (widthPx - iconSize) / 2;
            int top = Math.round(10 * density);
            wrappedInner.setBounds(left, top, left + iconSize, top + iconSize);
            wrappedInner.draw(canvas);
        }

        BitmapDescriptor descriptor = BitmapDescriptorFactory.fromBitmap(bitmap);
        CACHE.put(category, descriptor);
        return descriptor;
    }
}
