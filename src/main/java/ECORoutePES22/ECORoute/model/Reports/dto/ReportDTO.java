package ECORoutePES22.ECORoute.model.Reports.dto;

import ECORoutePES22.ECORoute.model.Localitzacio;
import ECORoutePES22.ECORoute.model.Reports.tags.ReportTag;
import ECORoutePES22.ECORoute.model.Reports.tags.TransportTag;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/*
* DTO classes are used for creating objects on the endpoint
* allows users to input only those parameters that we want them to
* Is cleaner and in the swagger is much cleaner too
* */
public class ReportDTO {

    // These fields are the ONLY ones the client needs to provide.
    @NotBlank
    @Schema(example = "test@gmail.com")
    private String author;

    @NotBlank
    @Schema(example = "Pothole spotted at intersection")
    private String title;

    @Schema(example = "Information of the report")
    private String information;

    @NotNull
    @Schema(example = "Accident")
    private ReportTag reportTag;

    @NotNull
    @Schema(example = "Bus")
    private TransportTag transportTag;

    @NotNull
    private Localitzacio localitzacio; // Client must provide lat/lon/addr

    public ReportDTO() {}

    public ReportDTO(String author, String title, String information, ReportTag reportTag, TransportTag transportTag, Localitzacio localitzacio) {
        this.author = author;
        this.title = title;
        this.information = information;
        this.reportTag = reportTag;
        this.transportTag = transportTag;
        this.localitzacio = localitzacio;
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public ReportTag getReportTag() { return reportTag; }
    public void setReportTag(ReportTag reportTag) { this.reportTag = reportTag; }

    public TransportTag getTransportTag() { return transportTag; }
    public void setTransportTag(TransportTag transportTag) { this.transportTag = transportTag; }

    public String getInformation() { return information; }
    public void setInformation(String information) { this.information = information; }

    public Localitzacio getLocalitzacio() { return localitzacio; }

}
