package ECORoutePES22.ECORoute.model.Reports;

import ECORoutePES22.ECORoute.model.Localitzacio;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.sql.Time;
import java.util.Date;

import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "report_info_table")
public class ReportInfo {
    //key inherited from report
    @Id
    @Column(name = "report_id")
    private Long id;

    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(name = "report_id")
    @JsonIgnore
    private Report report;

    @Schema(hidden = true)
    @Temporal(TemporalType.TIME)
    private Date publication_hour;

    @Schema(hidden = true)
    @Temporal(TemporalType.DATE)
    private Date publication_date;

    @Column(columnDefinition = "TEXT")
    private String information;

//    @Schema(hidden = true)
//    private int votes;

    //lifespan 8 hours, delete automatically after set hours

    // --- Constructors ---
    public ReportInfo() {
        this.publication_hour = new Time(new Date().getTime());
        this.publication_date = new Date();
       // this.votes = 0;
    }

    public ReportInfo(Report report, String information) {
        this.report = report;
        this.information = information;
        this.publication_hour = new Time(new Date().getTime());
        this.publication_date = new Date();
       // this.votes = 0;
    }

    public ReportInfo(String information) {
        this.information = information;
        this.publication_hour = new Time(new Date().getTime());
        this.publication_date = new Date();
        //this.votes = 0;
    }



    // --- Getters and Setters ---
    @JsonIgnore
    public Long getReportId() { return id; }

    public Report getReport() { return report; }
    public void setReport(Report report) { this.report = report; }

    public String getInformation() { return information; }
    public void setInformation(String information) { this.information = information; }

    public Date getPublication_hour() { return publication_hour; }
    public void setPublication_hour(Date publication_hour) { this.publication_hour = publication_hour; }

    public Date getPublication_date() { return publication_date; }
    public void setPublication_date(Date publication_date) { this.publication_date = publication_date; }


//    public int getVotes() { return votes; }
//    public void setVotes(int votes) { this.votes = votes; }
//    public void setUpVote() {this.votes = this.votes + 1;}
//    public void setDownVote() {this.votes = this.votes - 1;}

}
