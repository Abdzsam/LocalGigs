package ca.dal.csci3130.g21;

public class LocationData {
    private static double lat;
    private static double lon;

    public static void setLocation(double latitude,double longitude) {
        lat = latitude;
        lon = longitude;
    }

    public static double getLon() {
        return lon;
    }

    public static double getLat() {
        return lat;
    }
}
