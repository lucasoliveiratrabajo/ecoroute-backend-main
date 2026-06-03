package ECORoutePES22.ECORoute.service;

import com.google.maps.DirectionsApi;
import com.google.maps.DirectionsApiRequest;
import com.google.maps.GeoApiContext;
import com.google.maps.GeocodingApi;
import com.google.maps.model.DirectionsResult;
import com.google.maps.model.GeocodingResult;
import com.google.maps.model.TransitMode;
import com.google.maps.model.TravelMode;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class GoogleMapsService {

    private final GeoApiContext context;

    public GoogleMapsService(GeoApiContext context) {
        this.context = context;
    }

    public GeocodingResult[] geocodeAddress(String address) throws Exception {
        return GeocodingApi.geocode(context, address).await();
    }
    public DirectionsResult computeRouteMetro(String origin, String destination) {
        try {
            Instant currentEpochTimeSeconds = Instant.ofEpochSecond(Instant.now().getEpochSecond());
            // 1. Start building the request using DirectionsApi

                DirectionsApiRequest request = DirectionsApi.newRequest(context)
                        .origin(origin) // Set the start location
                        .destination(destination) // Set the end location
                        .mode(TravelMode.TRANSIT) // Specify the travel mode
                        .transitMode(TransitMode.SUBWAY)
                        // Optional: Request traffic model for a more accurate duration
                        .departureTime(currentEpochTimeSeconds);
            request.alternatives(true);

                return request.await();

        } catch (Exception e) {
            // Handle API call exceptions (network issues, invalid key, etc.)
            System.err.println("Error calling Google Maps API: " + e.getMessage());
            // You should implement proper error handling and logging here
            return null;
        }
    }
    public DirectionsResult computeRouteBus(String origin, String destination) {
        try {
            Instant currentEpochTimeSeconds = Instant.ofEpochSecond(Instant.now().getEpochSecond());
            // 1. Start building the request using DirectionsApi

            DirectionsApiRequest request = DirectionsApi.newRequest(context)
                    .origin(origin) // Set the start location
                    .destination(destination) // Set the end location
                    .mode(TravelMode.TRANSIT) // Specify the travel mode
                    .transitMode(TransitMode.BUS)
                    // Optional: Request traffic model for a more accurate duration
                    .departureTime(currentEpochTimeSeconds);
            request.alternatives(true);

            return request.await();

        } catch (Exception e) {
            // Handle API call exceptions (network issues, invalid key, etc.)
            System.err.println("Error calling Google Maps API: " + e.getMessage());
            // You should implement proper error handling and logging here
            return null;
        }
    }
    public DirectionsResult computeRouteBicycling(String origin, String destination) {
        try {
            Instant currentEpochTimeSeconds = Instant.ofEpochSecond(Instant.now().getEpochSecond());
            // 1. Start building the request using DirectionsApi

            DirectionsApiRequest request = DirectionsApi.newRequest(context)
                    .origin(origin) // Set the start location
                    .destination(destination) // Set the end location
                    .mode(TravelMode.BICYCLING) // Specify the travel mode
                    // Optional: Request traffic model for a more accurate duration
                    .departureTime(currentEpochTimeSeconds);
            request.alternatives(true);

            return request.await();

        } catch (Exception e) {
            // Handle API call exceptions (network issues, invalid key, etc.)
            System.err.println("Error calling Google Maps API: " + e.getMessage());
            // You should implement proper error handling and logging here
            return null;
        }
    }
    public DirectionsResult computeRouteWalking(String origin, String destination) {
        try {
            Instant currentEpochTimeSeconds = Instant.ofEpochSecond(Instant.now().getEpochSecond());
            // 1. Start building the request using DirectionsApi

            DirectionsApiRequest request = DirectionsApi.newRequest(context)
                    .origin(origin) // Set the start location
                    .destination(destination) // Set the end location
                    .mode(TravelMode.WALKING) // Specify the travel mode
                    // Optional: Request traffic model for a more accurate duration
                    .departureTime(currentEpochTimeSeconds);
            request.alternatives(true);

            return request.await();

        } catch (Exception e) {
            // Handle API call exceptions (network issues, invalid key, etc.)
            System.err.println("Error calling Google Maps API: " + e.getMessage());
            // You should implement proper error handling and logging here
            return null;
        }
    }
    // Add more methods for different Google Maps API functionalities
}

/*
@Service
public class GoogleDirectionsService {

    private static final String DIRECTIONS_API_URL =
            "https://maps.googleapis.com/maps/api/directions/json";

    private final WebClient webClient;
    private final String apiKey;

    @Autowired
    public GoogleDirectionsService(RouteConfig config) {
        this.apiKey = config.getApiKey();
        this.webClient = WebClient.builder().baseUrl(DIRECTIONS_API_URL).build();
    }

    /**
     * Converts special characters to base ASCII equivalents for reliable API querying.
     *//*
    private String sanitizeInput(String input) {
        // Use an explicit chain of replacements for common Latin characters
        return input.toLowerCase()
                // Catalan/Spanish special characters:
                .replaceAll("ç", "c")
                .replaceAll("ñ", "n")
                // Accented vowels (covers most Spanish/Catalan marks)
                .replaceAll("[áàäâã]", "a")
                .replaceAll("[éèëê]", "e")
                .replaceAll("[íìïî]", "i")
                .replaceAll("[óòöôõ]", "o")
                .replaceAll("[úùüû]", "u")
                // Normalize multiple spaces and trim
                .replaceAll("\\s+", " ")
                .trim();
    }

    /**
     * Calculates a multimodal transit route, combining Metro and Bus, and including walking segments.
     * This method relies on Google's automatic routing for transit and walking transfers.
     *
     * @param origin The starting point.
     * @param destination The ending point.
     * @param language The preferred language for route instructions ('ca', 'es', 'en').
     * @return A structured DirectionsResponse.
     *//*
    public DirectionsResponse getMultimodalRouteDirections(String origin, String destination, String language) {

        // --- 1. Sanitize Input ---
        String sanitizedOrigin = sanitizeInput(origin);
        String sanitizedDestination = sanitizeInput(destination);

        // --- 2. Set Multimodal/Transit Parameters ---
        String mode = "transit";
        String transitModes = "subway|bus";
        long departureTime = Instant.now().getEpochSecond(); // Required for transit

        // --- 3. Build URI ---
        String uri = UriComponentsBuilder.fromUriString(DIRECTIONS_API_URL)
                .queryParam("origin", sanitizedOrigin)
                .queryParam("destination", sanitizedDestination)
                .queryParam("key", apiKey)

                .queryParam("mode", mode)
                .queryParam("transit_mode", transitModes) // Combines Metro and Bus
                .queryParam("departure_time", departureTime)

                .queryParam("region", "es")
                .queryParam("language", language)
                .encode()
                .toUriString();

        // --- 4. Execute API Call ---
        return executeDirectionsCall(uri);
    }

    /**
     * Calculates a route that forces a specific intermediate stop (waypoint).
     * This is used for complex multimodal requests, like cycling to a transit station.
     * The API automatically determines the best mode between Waypoints based on the primary mode set.
     * * @param origin The starting point (e.g., Home).
     * @param destination The final destination.
     * @param waypoint The intermediate point (e.g., Transit Station).
     * @param mode The primary mode for the overall journey (e.g., "BICYCLING" for the first leg).
     * @param language The preferred language.
     * @return A structured DirectionsResponse.
     *//*
    public DirectionsResponse getRouteWithWaypoint(String origin, String destination, String waypoint, String mode, String language) {

        // --- 1. Sanitize Input ---
        String sanitizedOrigin = sanitizeInput(origin);
        String sanitizedDestination = sanitizeInput(destination);
        String sanitizedWaypoint = sanitizeInput(waypoint);

        // --- 2. Mode and Waypoint Parameters ---
        // Waypoints must be encoded with 'via:' prefix for non-stop routing.
        String waypoints = "via:" + sanitizedWaypoint;

        // Set Departure Time only if the mode is TRANSIT, to get scheduled results.
        Long departureTime = null;
        if ("transit".equalsIgnoreCase(mode)) {
            departureTime = Instant.now().getEpochSecond();
        }

        // --- 3. Build URI ---
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(DIRECTIONS_API_URL)
                .queryParam("origin", sanitizedOrigin)
                .queryParam("destination", sanitizedDestination)
                .queryParam("key", apiKey)

                // CRITICAL: The waypoints parameter defines the intermediate stops.
                // The API calculates the route segments based on the overall 'mode' set.
                .queryParam("waypoints", waypoints)
                .queryParam("mode", mode)

                .queryParam("region", "es")
                .queryParam("language", language);

        if (departureTime != null) {
            builder.queryParam("departure_time", departureTime);
        }

        String uri = builder.encode().toUriString();

        // --- 4. Execute API Call ---
        return executeDirectionsCall(uri);
    }

    /**
     * Helper method to execute the WebClient call and handle errors.
     *//*
    private DirectionsResponse executeDirectionsCall(String uri) {
        try {
            Mono<DirectionsResponse> responseMono = webClient.get()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(DirectionsResponse.class);

            return responseMono.block();

        } catch (Exception e) {
            System.err.println("Error calling Google Directions API: " + e.getMessage());
            DirectionsResponse errorResponse = new DirectionsResponse();
            errorResponse.setStatus("REQUEST_ERROR");
            return errorResponse;
        }
    }
}*/