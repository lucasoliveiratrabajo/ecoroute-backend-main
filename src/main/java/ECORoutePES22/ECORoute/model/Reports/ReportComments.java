package ECORoutePES22.ECORoute.model.Reports;

import ECORoutePES22.ECORoute.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.sql.Time;
import java.util.Date;

@Entity
@Table(name = "report_comments_table")
public class ReportComments {
    @Schema(hidden = true)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "serial")
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", referencedColumnName = "id", nullable = false)
    private Report report;

    @JsonProperty("reportId")
    public Long getReportId() { return this.report.getId(); }

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comment_author", referencedColumnName = "email", nullable = false)
    private User author;

    @JsonProperty("author")
    public String getAuthorEmail() { return author != null ? author.getEmail() : null; }

    @Schema(hidden = true)
    @Temporal(TemporalType.TIME)
    private Date publication_hour;

    @Schema(hidden = true)
    @Temporal(TemporalType.DATE)
    private Date publication_date;

    @Column(columnDefinition = "TEXT")
    private String comment;

    public ReportComments() {
        this.publication_hour = new Time(new Date().getTime());
        this.publication_date = new Date();
    }

    public ReportComments(Report report, Date publication_hour, Date publication_date, String comment) {
        this.report = report;
        this.publication_hour = new Time(new Date().getTime());
        this.publication_date = new Date();
        this.comment = comment;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Report getReport() { return report; }
    public void setReport(Report report) { this.report = report; }

    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }

    public Date getPublication_hour() { return publication_hour; }
    public Date getPublication_date() { return publication_date; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
