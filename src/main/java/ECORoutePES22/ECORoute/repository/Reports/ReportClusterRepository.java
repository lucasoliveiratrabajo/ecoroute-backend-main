package ECORoutePES22.ECORoute.repository.Reports;

import ECORoutePES22.ECORoute.model.Reports.ReportCluster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/*
 * jpaRepository default functions:
 * saveAll(): Saves all given entities.
 * save()
 * getById(): Returns a reference to the entity by its ID.
 * flush(): Flushes all pending changes to the database.
 * saveAndFlush(): Saves an entity and flushes changes instantly.
 * deleteAllInBatch(): Deletes multiple entities in a single batch query.
 * deleteById()
 * */

@Repository
public interface ReportClusterRepository extends JpaRepository<ReportCluster, Long> {
    /*
    @Query(value = """
        SELECT c.id
        FROM report_cluster c
        WHERE (
            6371000 * acos(
                cos(radians(:centerLat)) * cos(radians(CAST(c.latitud AS double precision))) * cos(radians(CAST(c.longitud AS double precision)) - radians(:centerLon)) +
                sin(radians(:centerLat)) * sin(radians(CAST(c.latitud AS double precision)))
            )
        ) <= :radiusM
    """, nativeQuery = true)
    List<Long> findClusterIdsInRadius(
            @Param("centerLat") double centerLat,
            @Param("centerLon") double centerLon,
            @Param("radiusM") double radiusM
    );
*/
    @Query(value = """
    SELECT c.id
    FROM report_cluster c
    WHERE (
        6371000 * 2 * asin(sqrt(
            power(sin(radians((:centerLat - c.latitud) / 2)), 2) +
            cos(radians(:centerLat)) * cos(radians(c.latitud)) *
            power(sin(radians((:centerLon - c.longitud) / 2)), 2)
        ))
    ) <= :radiusM
""", nativeQuery = true)
    List<Long> findClusterIdsInRadius(
            @Param("centerLat") double centerLat,
            @Param("centerLon") double centerLon,
            @Param("radiusM") double radiusM
    );

    @Query(value = """
        SELECT rc.id
        FROM report_cluster rc
        WHERE ST_DWithin(
            rc.geom,
            ST_SetSRID(ST_MakePoint(?2, ?1), 4326)::geography,
            ?3 
        )""", nativeQuery = true)
    List<Long> findClusterIdsInRadiusQuick(
            @Param("centerLat") double centerLat, // Position 1 (?1)
            @Param("centerLon") double centerLon, // Position 2 (?2)
            @Param("radiusMeters") double radiusM // Position 3 (?3)
    );

    /**
     * Finds the IDs of report clusters that are within a specified radius (in meters)
     * of an entire route segment (LineString). This reduces thousands of queries to one.
     *
     * @param polylineWkt WKT representation of the route segment as a LINESTRING (e.g., "lon1 lat1, lon2 lat2, ...").
     * @param radiusMeters The search radius in meters.
     * @return List of ReportCluster IDs that fall within the buffered route segment.
     */
    /**
     * Finds the IDs of report clusters that are within a specified radius (in meters)
     * of an entire route segment (LineString).
     *
     * @param polylineWkt The WKT LineString representation in "LON LAT, LON LAT, ..." format.
     * @param radiusMeters The search radius in meters.
     * @param transportType The transport being searched.
     * @return List of ReportCluster IDs that fall within the buffered route segment.
     */
    @Query(value = """
SELECT
    rc.id AS cluster_id
FROM
    report_cluster rc
JOIN
    report_table r ON r.cluster_id = rc.id
WHERE
    ST_DWithin(
        rc.geom::geography,
        ST_GeomFromText('LINESTRING(' || :polylineWkt || ')', 4326)::geography,
        :radiusMeters
    )
    AND
    r.transport_tag = :user_transport_type
""", nativeQuery = true)
    List<Long> findClusterIdsAlongRoute(
            @Param("polylineWkt") String polylineWkt,
            @Param("radiusMeters") double radiusMeters,
            @Param("user_transport_type") String transportType
    );

    /**
     * **DIAGNOSTIC QUERY:** Calculates the minimum distance (in meters) from ANY
     * report cluster to the provided LineString. This helps confirm that the
     * coordinates are correctly formatted and projected.
     */
    @Query(value = """
        SELECT MIN(
            ST_Distance(
                rc.geom::geography,
                ST_GeomFromText('LINESTRING(' || :polylineWkt || ')', 4326)::geography
            )
        )
        FROM report_cluster rc
        """, nativeQuery = true)
    Double findMinDistanceFromAnyClusterToRoute(@Param("polylineWkt") String polylineWkt);
}
