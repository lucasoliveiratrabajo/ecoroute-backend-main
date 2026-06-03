package ECORoutePES22.ECORoute.model.Reports;

import ECORoutePES22.ECORoute.model.TMBService.BusStop;
import ECORoutePES22.ECORoute.model.TMBService.Station;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;

@Entity
@Table(name = "report_transport")
public class ReportTransport {

    @Id
    @Column(name = "report_id")
    private Long id;

    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(name = "report_id")
    @JsonIgnore
    private Report report;

    @ManyToOne
    @JoinColumn(name = "bus_stop_id")
    private BusStop busStop;

    @ManyToOne
    @JoinColumn(name = "station_id")
    private Station station;

    @JsonIgnore
    @AssertTrue(message = "Must have either BusStop or Station, not both")
    public boolean isValidLocation() {
        return (busStop != null && station == null) || (busStop == null && station != null);
    }

    public ReportTransport() {}

    public void setBusStop(BusStop busStop) {
        this.busStop = busStop;
    }

    public void setStation(Station station) {
        this.station = station;
    }

    public void setReport(Report report) {
        this.report = report;
    }

    @JsonProperty("BusStop")
    public BusStop getBusStop() {
        return busStop;
    }

    @JsonProperty("MetroStation")
    public Station getStation() {
        return station;
    }

    public Long getId() { return id; }
}
