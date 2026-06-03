package ECORoutePES22.ECORoute.Utils;

import ECORoutePES22.ECORoute.model.Localitzacio;

public class DistanceCalculator {

    // Radius of the Earth in Kilometers (approximate mean radius)
    private static final int EARTH_RADIUS_KM = 6371;

    // Radius of the Earth in Meters (approximate mean radius)
    private static final double EARTH_RADIUS_M = 6371000.0;

    /**
     * Calculates the distance between two points (latitude and longitude) using the Haversine formula.
     * @param lat1 Latitude of the first point.
     * @param lon1 Longitude of the first point.
     * @param lat2 Latitude of the second point.
     * @param lon2 Longitude of the second point.
     * @return Distance in Kilometers (double).
     */
    public static double calculateKm(String lat1, String lon1, String lat2, String lon2) {
        return calculateHaversine(
                Double.parseDouble(lat1), Double.parseDouble(lon1),
                Double.parseDouble(lat2), Double.parseDouble(lon2),
                EARTH_RADIUS_KM
        );
    }

    /**
     * Calculates the distance between two Localitzacio objects in Meters.
     * @param p1 The first Localitzacio object.
     * @param p2 The second Localitzacio object.
     * @return Distance in Meters (double).
     */
    public static double calculateMeters(Localitzacio p1, Localitzacio p2) {
        return calculateHaversine(
                p1.getLatitud(), p1.getLongitud(),
                p2.getLatitud(), p2.getLongitud(),
                EARTH_RADIUS_M
        );
    }

    // --- Core Haversine Logic ---
    private static double calculateHaversine(double lat1, double lon1, double lat2, double lon2, double radius) {

        // Convert degrees to radians
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);

        // Haversine formula
        double a = Math.pow(Math.sin(dLat / 2), 2) +
                Math.pow(Math.sin(dLon / 2), 2) *
                        Math.cos(lat1Rad) *
                        Math.cos(lat2Rad);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // Distance = radius * c
        return radius * c;
    }
}