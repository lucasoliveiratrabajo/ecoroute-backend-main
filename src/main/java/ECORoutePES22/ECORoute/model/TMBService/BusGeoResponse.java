package ECORoutePES22.ECORoute.model.TMBService;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class BusGeoResponse {
    private List<BusFeature> features;

    public List<BusFeature> getFeatures() { return features; }
    public void setFeatures(List<BusFeature> features) { this.features = features; }

    public static class BusFeature {
        private Geometry geometry;
        private BusProperties properties;

        public Geometry getGeometry() { return geometry; }
        public void setGeometry(Geometry geometry) { this.geometry = geometry; }

        public BusProperties getProperties() { return properties; }
        public void setProperties(BusProperties properties) { this.properties = properties; }
    }

    public static class Geometry {
        private List<Double> coordinates; // [Lon, Lat]
        public List<Double> getCoordinates() { return coordinates; }
        public void setCoordinates(List<Double> coordinates) { this.coordinates = coordinates; }
    }

    public static class BusProperties {
        @JsonProperty("ID_PARADA")
        private Integer idParada;

        @JsonProperty("NOM_PARADA")
        private String nomParada;

        @JsonProperty("ADRECA")
        private String adreca;

        public Integer getIdParada() { return idParada; }
        public void setIdParada(Integer idParada) { this.idParada = idParada; }

        public String getNomParada() { return nomParada; }
        public void setNomParada(String nomParada) { this.nomParada = nomParada; }

        public String getAdreca() { return adreca; }
        public void setAdreca(String adreca) { this.adreca = adreca; }
    }
}
