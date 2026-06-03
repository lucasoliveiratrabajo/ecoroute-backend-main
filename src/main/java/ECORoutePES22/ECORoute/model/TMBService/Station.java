package ECORoutePES22.ECORoute.model.TMBService;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "stations")
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "station_id", unique = true, nullable = false)
    private Integer stationId;

    @Column(name = "name")
    private String name;

    @Column(name = "picto_url")
    private String pictoUrl;

    private Double latitude;
    private Double longitude;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    // Constructors
    public Station() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getStationId() { return stationId; }
    public void setStationId(Integer stationId) { this.stationId = stationId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPictoUrl() { return pictoUrl; }
    public void setPictoUrl(String pictoUrl) { this.pictoUrl = pictoUrl; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}
