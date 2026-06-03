package ECORoutePES22.ECORoute.repository.Reports;

import ECORoutePES22.ECORoute.model.Reports.ReportComments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReportCommentsRepository extends JpaRepository<ReportComments, Long> {
    @Query("SELECT c FROM ReportComments c JOIN FETCH c.author WHERE c.report.id = :reportId")
    List<ReportComments> findByReportIdWithAuthor(@Param("reportId") Long reportId);
}
