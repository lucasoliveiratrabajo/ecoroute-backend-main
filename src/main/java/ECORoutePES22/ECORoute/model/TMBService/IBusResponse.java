package ECORoutePES22.ECORoute.model.TMBService;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IBusResponse {
    
    private IBusData data;

    public IBusData getData() {
        return data;
    }

    public void setData(IBusData data) {
        this.data = data;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class IBusData {
        private List<IBusInfo> ibus;

        public List<IBusInfo> getIbus() {
            return ibus;
        }

        public void setIbus(List<IBusInfo> ibus) {
            this.ibus = ibus;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class IBusInfo {
        private String line;
        
        @JsonProperty("routeId")
        private String routeId;
        
        @JsonProperty("t-in-min")
        private int tInMin;
        
        @JsonProperty("t-in-s")
        private int tInS;
        
        @JsonProperty("text-ca")
        private String textCa;
        
        private String destination;

        // Getters and Setters
        public String getLine() { return line; }
        public void setLine(String line) { this.line = line; }

        public String getRouteId() { return routeId; }
        public void setRouteId(String routeId) { this.routeId = routeId; }

        public int gettInMin() { return tInMin; }
        public void settInMin(int tInMin) { this.tInMin = tInMin; }

        public int gettInS() { return tInS; }
        public void settInS(int tInS) { this.tInS = tInS; }

        public String getTextCa() { return textCa; }
        public void setTextCa(String textCa) { this.textCa = textCa; }
        
        public String getDestination() { return destination; }
        public void setDestination(String destination) { this.destination = destination; }
    }
}