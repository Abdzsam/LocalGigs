package ca.dal.csci3130.g21.data.filtering.impl;


import com.google.android.gms.maps.model.LatLng;

public class FilterUtil {
    private static final double EARTH_RADIUS_KM = 6371;

    /**
     * Calculate the distance between two latitude/longitude pairs, in kilometers
     *
     * @param a point A
     * @param b point B
     * @return the distance between the points in kilometers
     */
    public static double distanceKm(LatLng a, LatLng b) {
        double dLat = degreesToRadians(b.latitude - a.latitude);
        double dLong = degreesToRadians(b.longitude - a.longitude);

        double A = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(degreesToRadians(a.latitude)) * Math.cos(degreesToRadians(b.latitude)) *
                        Math.sin(dLong/2) * Math.sin(dLong/2);
        double C = 2 * Math.atan2(Math.sqrt(A), Math.sqrt(1.0 - A));
        return EARTH_RADIUS_KM * C;
    }

    private static double degreesToRadians(double degrees) {
        return degrees * (3.14159 / 180.0);
    }
}
