package ECORoutePES22.ECORoute.repository.Reports;

import ECORoutePES22.ECORoute.model.Reports.ReportVote;
import ECORoutePES22.ECORoute.model.Reports.votes.VoteId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportVoteRepository extends JpaRepository<ReportVote, VoteId> {
    @Query("SELECT COALESCE(SUM(v.value), 0) FROM ReportVote v WHERE v.reportId = :reportId")
    Integer getScoreByReportId(@Param("reportId") Long reportId);
}
