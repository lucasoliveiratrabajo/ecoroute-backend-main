package ECORoutePES22.ECORoute.model.Reports;

import ECORoutePES22.ECORoute.model.Reports.tags.ReportTag;
import ECORoutePES22.ECORoute.model.Reports.tags.TransportTag;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import ECORoutePES22.ECORoute.model.Localitzacio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
@JsonPropertyOrder({ "id", "localitzacio", "reports" })
@Table(name = "report_cluster")
public class ReportCluster {
    @Schema(hidden = true)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "serial")
    private Long id;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "longitud", column = @Column(name = "longitud")),
            @AttributeOverride(name = "latitud", column = @Column(name = "latitud")),
            @AttributeOverride(name = "adreça", column = @Column(name = "addr")) //not necesary, we should create a new constructor
    })
    private Localitzacio localitzacio;

    @Transient
    private List<Report> reports = new ArrayList<>();

    @Transient
    private Map<ReportTag, Long> reportTagCounts;

    @Transient
    private Map<TransportTag, Long> transportTagCounts;

    // -----------

    public ReportCluster() {
    }

    public ReportCluster(Localitzacio localitzacio) {
        this.localitzacio = localitzacio;
    }

    @JsonProperty("ClusterId")
    public Long getId() {
        return id;
    }

    public Localitzacio getLocalitzacio() {
        return localitzacio;
    }

    //Use only for testing
    public void setId(Long id) {
        this.id = id;
    }

    @JsonProperty("reports")
    public List<Report> getReports() {
        return reports;
    }

    public void setReports(List<Report> reports) {
        this.reports = reports;
    }

    @JsonProperty("ReportTagCounts")
    public Map<ReportTag, Long> getReportTagCounts() {
        return reportTagCounts;
    }

    public void setReportTagCounts(Map<ReportTag, Long> reportTagCounts) {
        this.reportTagCounts = reportTagCounts;
    }

    @JsonProperty("TransportTagCounts")
    public Map<TransportTag, Long> getTransportTagCounts() {
        return transportTagCounts;
    }

    public void setTransportTagCounts(Map<TransportTag, Long> transportTagCounts) {
        this.transportTagCounts = transportTagCounts;
    }
}
    /*
    // Inside ReportCluster.java

import java.util.Map;
import jakarta.persistence.Transient;
// Assuming ReportTag is in the correct package

public class ReportCluster {
    // ... existing fields (id, localitzacio, reports list) ...

    @Transient // Tells JPA/Hibernate to ignore this field
    private Map<ReportTag, Long> tagCounts;

    // --- Getter and Setter for Jackson Serialization ---
    public Map<ReportTag, Long> getTagCounts() {
        return tagCounts;
    }

    public void setTagCounts(Map<ReportTag, Long> tagCounts) {
        this.tagCounts = tagCounts;
    }

    // ... rest of the class ...
}
     */

