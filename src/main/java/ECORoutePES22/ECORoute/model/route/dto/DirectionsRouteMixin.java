package ECORoutePES22.ECORoute.model.route.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.maps.model.EncodedPolyline;

@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class DirectionsRouteMixin {

    @JsonProperty("overviewPolyline")
    abstract EncodedPolyline getOverviewPolyline();
}
