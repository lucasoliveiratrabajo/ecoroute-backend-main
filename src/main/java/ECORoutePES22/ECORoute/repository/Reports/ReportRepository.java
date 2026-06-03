package ECORoutePES22.ECORoute.repository.Reports;

import ECORoutePES22.ECORoute.model.Reports.Report;
import ECORoutePES22.ECORoute.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/*
* jpaRepository default functions:
* saveAll(): Saves all given entities.
* getById(): Returns a reference to the entity by its ID.
* flush(): Flushes all pending changes to the database.
* saveAndFlush(): Saves an entity and flushes changes instantly.
* deleteAllInBatch(): Deletes multiple entities in a single batch query.
* deleteById()
* */

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    //query for searching nearby stations

    boolean existsById(Long id);
    List<Report> findByCluster_IdIn(List<Long> clusterIds);
    List<Report> findByAuthor(User author);
    long countByCluster_id(Long cluster_id);

    @Query(value = """
        SELECT *
        FROM report_table r
        WHERE (
            6371000 * 2 * asin(sqrt(
                power(sin(radians((:centerLat - r.latitud) / 2)), 2) +
                cos(radians(:centerLat)) * cos(radians(r.latitud)) *
                power(sin(radians((:centerLon - r.longitud) / 2)), 2)
            ))
        ) <= :radiusM
    """, nativeQuery = true)
    List<Report> findReportsInRadius(
            @Param("centerLat") double centerLat,
            @Param("centerLon") double centerLon,
            @Param("radiusM") double radiusM
    );
}
