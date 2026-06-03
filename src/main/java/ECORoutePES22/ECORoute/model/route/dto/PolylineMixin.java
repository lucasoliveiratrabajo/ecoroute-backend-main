package ECORoutePES22.ECORoute.model.route.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Ignore all fields we don't handle (i.e., the library's internal ones)
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class PolylineMixin {

    // Inject the value into the constructor.
    // @JsonProperty MUST use the JSON field name: "encodedPath"
    // The parameter name 'path' is just a placeholder for the library's internal field.
    @JsonCreator
    public PolylineMixin(@JsonProperty("encodedPath") String path) {
        // Abstract constructor; forces Jackson to use this signature for creation.
    }
}
