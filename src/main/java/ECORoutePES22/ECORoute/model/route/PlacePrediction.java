package ECORoutePES22.ECORoute.model.route;

/**
 * Data Transfer Object (DTO) for a single place prediction (suggestion)
 * from the Google Places Autocomplete API.
 */
public class PlacePrediction {

    // The unique identifier for the place
    private String place_id;

    // The full, formatted description of the place (the suggestion text)
    private String description;

    // The main text portion of the suggestion (e.g., "Park Guell")
    private String structured_formatting_main_text;

    // The secondary text portion (e.g., "Barcelona, Spain")
    private String structured_formatting_secondary_text;

    // Default constructor
    public PlacePrediction() {}

    // --- Getters and Setters ---

    public String getPlace_id() {
        return place_id;
    }

    public void setPlace_id(String place_id) {
        this.place_id = place_id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Since the JSON structure is nested, we need to map it carefully.
    // For simplicity, we are assuming a mapping library (like Jackson) handles snake_case to camelCase conversion,
    // or you might use custom annotations like @JsonProperty if using Jackson.

    // Note: If you use Jackson, you'd typically rename these fields or use @JsonProperty
    // to map the nested 'structured_formatting' fields directly.
}