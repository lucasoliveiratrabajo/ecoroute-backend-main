package ECORoutePES22.ECORoute.model.TMBService;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class TmbGeoResponse {
    private List<Feature> features;

    public List<Feature> getFeatures() { return features; }
    public void setFeatures(List<Feature> features) { this.features = features; }

    public static class Feature {
        private Geometry geometry;
        private Properties properties;

        public Geometry getGeometry() { return geometry; }
        public void setGeometry(Geometry geometry) { this.geometry = geometry; }

        public Properties getProperties() { return properties; }
        public void setProperties(Properties properties) { this.properties = properties; }
    }

    public static class Geometry {
        // GeoJSON standard: [longitude, latitude]
        private List<Double> coordinates;

        public List<Double> getCoordinates() { return coordinates; }
        public void setCoordinates(List<Double> coordinates) { this.coordinates = coordinates; }
    }

    public static class Properties {
        @JsonProperty("ID_ESTACIO")
        private Integer idEstacio;

        @JsonProperty("NOM_ESTACIO")
        private String nomEstacio;

        @JsonProperty("PICTO")
        private String picto;

        public Integer getIdEstacio() { return idEstacio; }
        public void setIdEstacio(Integer idEstacio) { this.idEstacio = idEstacio; }

        public String getNomEstacio() { return nomEstacio; }
        public void setNomEstacio(String nomEstacio) { this.nomEstacio = nomEstacio; }

        public String getPicto() { return picto; }
        public void setPicto(String picto) { this.picto = picto; }
    }
}
