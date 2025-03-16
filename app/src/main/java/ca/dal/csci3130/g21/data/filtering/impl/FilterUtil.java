package ca.dal.csci3130.g21.data.filtering.impl;


import com.google.android.gms.maps.model.LatLng;

public class FilterUtil {

    private FilterUtil() {

    }

    private static final double EARTH_RADIUS_KM = 6371;

    /**
     * Calculate the distance between two latitude/longitude pairs, in kilometers
     *
     * @param posA point A
     * @param posB point B
     * @return the distance between the points in kilometers
     */
    public static double distanceKm(LatLng posA, LatLng posB) {
        double dLat = degreesToRadians(posB.latitude - posA.latitude);
        double dLong = degreesToRadians(posB.longitude - posA.longitude);

        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(degreesToRadians(posA.latitude)) * Math.cos(degreesToRadians(posB.latitude)) *
                        Math.sin(dLong/2) * Math.sin(dLong/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        return EARTH_RADIUS_KM * c;
    }

    private static double degreesToRadians(double degrees) {
        return degrees * (3.14159 / 180.0);
    }
}
