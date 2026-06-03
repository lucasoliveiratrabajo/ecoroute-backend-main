package ECORoutePES22.ECORoute.repository.TMB;

import ECORoutePES22.ECORoute.model.Reports.ReportTransport;
import ECORoutePES22.ECORoute.model.TMBService.BusStop;
import ECORoutePES22.ECORoute.model.TMBService.Station;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StationRepository extends JpaRepository<Station, Long> {
    Optional<Station> findByStationId(Integer stationId);

    @Query(value = """
    SELECT s.id
    FROM stations s
    WHERE (
        6371000 * 2 * asin(sqrt(
            power(sin(radians((:centerLat - s.latitude) / 2)), 2) +
            cos(radians(:centerLat)) * cos(radians(s.latitude)) *
            power(sin(radians((:centerLon - s.longitude) / 2)), 2)
        ))
    ) <= :radiusM
""", nativeQuery = true)
    List<Long> findStationIdsInRadius(
            @Param("centerLat") double centerLat,
            @Param("centerLon") double centerLon,
            @Param("radiusM") double radiusM
    );

    @Query(value = """
    SELECT *
    FROM stations s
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
    Optional<Station> findClosestStationInRadius(
            @Param("centerLat") double centerLat,
            @Param("centerLon") double centerLon,
            @Param("radiusM") double radiusM
    );

    List<Station> findTop50ByNameContainingIgnoreCase(String partialName);

}
