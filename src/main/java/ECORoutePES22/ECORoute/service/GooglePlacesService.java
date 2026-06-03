package ECORoutePES22.ECORoute.service;

import ECORoutePES22.ECORoute.config.RouteConfig;
import ECORoutePES22.ECORoute.model.route.AutocompleteResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.text.Normalizer;

/**
 * Service to interact with the Google Places Autocomplete API.
 * Now returns a structured AutocompleteResponse object instead of raw JSON string.
 */
@Service
public class GooglePlacesService {

    private static final String AUTOCOMPLETE_API_URL =
            "https://maps.googleapis.com/maps/api/place/autocomplete/json";

    private final WebClient webClient;
    private final String apiKey;

    // --- Constants for Barcelona Metropolitan Restriction ---
    // Center point of Barcelona (Plaça de Catalunya area)
    private static final String LOCATION_BARCELONA_CENTER = "41.3851,2.1734";
    // 30km radius, sufficient to cover the metropolitan area
    private static final String RADIUS_30KM = "30000";
    // Restrict results to Spain only
    private static final String COUNTRY_COMPONENT = "country:es";

    @Autowired
    public GooglePlacesService(RouteConfig config) {
        this.apiKey = config.getApiKey();
        this.webClient = WebClient.builder().baseUrl(AUTOCOMPLETE_API_URL).build();
    }

    /**
     * Calls the Google Places Autocomplete API and maps the result to the DTO structure.
     * @param input The text string to search for.
     //* @param sessionToken An identifier for a session of autocomplete requests.
     * @return A structured AutocompleteResponse containing a list of PlacePrediction objects.
     */
    public AutocompleteResponse getPlaceAutocompleteSuggestions(String input//, String sessionToken
                                                                ) {
// Use 'geocode' type to bias results toward specific addresses/geographic entities.
        String words = Normalizer.normalize(input, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", "");
        System.out.println(input);

        String uri = UriComponentsBuilder.fromUriString(AUTOCOMPLETE_API_URL)
                .queryParam("input", words)
                .queryParam("key", apiKey)
                .queryParam("language", "ca")
                //.queryParam("sessiontoken", sessionToken)

                // --- Barcelona Metropolitan Area Bias and Restriction ---
                .queryParam("location", LOCATION_BARCELONA_CENTER)
                .queryParam("radius", RADIUS_30KM)
                .queryParam("components", COUNTRY_COMPONENT)
                // --------------------------------------------------------

                .encode()
                .toUriString();

        try {
            Mono<AutocompleteResponse> responseMono = webClient.get()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(AutocompleteResponse.class);

            return responseMono.block();

        } catch (Exception e) {
            System.err.println("Error calling Google Places API: " + e.getMessage());
            AutocompleteResponse errorResponse = new AutocompleteResponse();
            errorResponse.setStatus("REQUEST_ERROR");
            return errorResponse;
        }
    }
}