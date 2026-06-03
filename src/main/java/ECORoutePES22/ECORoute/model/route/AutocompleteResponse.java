package ECORoutePES22.ECORoute.model.route;

import java.util.List;

/**
 * Root DTO for the Google Places Autocomplete JSON response.
 */
public class AutocompleteResponse {

    // The key array containing all suggestions
    private List<PlacePrediction> predictions;

    // The status of the request (e.g., "OK")
    private String status;

    // Default constructor
    public AutocompleteResponse() {}

    // --- Getters and Setters ---

    public List<PlacePrediction> getPredictions() {
        return predictions;
    }

    public void setPredictions(List<PlacePrediction> predictions) {
        this.predictions = predictions;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}