package ECORoutePES22.ECORoute.model.Reports;

import ECORoutePES22.ECORoute.model.Reports.votes.VoteId;
import jakarta.persistence.*;

@Entity
@Table(name = "vote_table")
@IdClass(VoteId.class)
public class ReportVote {

    @Id
    @Column(name = "report_id")
    private Long reportId;

    @Id
    @Column(name = "author")
    private String author;

    @Column(name = "value")
    private Integer value; // 1 or -1

    // Constructors
    public ReportVote() {}

    public ReportVote(Long reportId, String author, Integer value) {
        this.reportId = reportId;
        this.author = author;
        this.value = value;
    }

    // Getters and Setters
    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public Integer getValue() { return value; }
    public void setValue(Integer value) { this.value = value; }
}
