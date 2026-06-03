package ECORoutePES22.ECORoute.repository.TMB;

import ECORoutePES22.ECORoute.model.Reports.ReportTransport;
import ECORoutePES22.ECORoute.model.TMBService.BusStop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusStopRepository extends JpaRepository<BusStop, Long> {
    Optional<BusStop> findByStopId(Integer stopId);

    @Query(value = """
    SELECT b.id
    FROM bus_stops b
    WHERE (
        6371000 * 2 * asin(sqrt(
            power(sin(radians((:centerLat - b.latitude) / 2)), 2) +
            cos(radians(:centerLat)) * cos(radians(b.latitude)) *
            power(sin(radians((:centerLon - b.longitude) / 2)), 2)
        ))
    ) <= :radiusM
""", nativeQuery = true)
    List<Long> findStopIdsInRadius(
            @Param("centerLat") double centerLat,
            @Param("centerLon") double centerLon,
            @Param("radiusM") double radiusM
    );

    @Query(value = """
    SELECT *
    FROM bus_stops s
    WHERE (
        6371000 * 2 * asin(sqrt(
            power(sin(radians((:centerLat - s.latitude) / 2)), 2) +
            cos(radians(:centerLat)) * cos(radians(s.latitude)) *
            power(sin(radians((:centerLon - s.longitude) / 2)), 2)
        ))
    ) <= :radiusM
    ORDER BY (
        6371000 * 2 * asin(sqrt(
            power(sin(radians((:centerLat - s.latitude) / 2)), 2) +
            cos(radians(:centerLat)) * cos(radians(s.latitude)) *
            power(sin(radians((:centerLon - s.longitude) / 2)), 2)
        ))
    ) ASC
    LIMIT 1
""", nativeQuery = true)
    Optional<BusStop> findClosestBusStopInRadius(
            @Param("centerLat") double centerLat,
            @Param("centerLon") double centerLon,
            @Param("radiusM") double radiusM
    );

    List<BusStop> findTop50ByNameContainingIgnoreCase(String partialName);
}
