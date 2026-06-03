package ECORoutePES22.ECORoute.repository.Reports;

import ECORoutePES22.ECORoute.model.Reports.ReportTransport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReportTransportRepository extends JpaRepository<ReportTransport, Long> {
    List<ReportTransport> findByStationId(Long stationId);
    List<ReportTransport> findByBusStopId(Long busId);
}
