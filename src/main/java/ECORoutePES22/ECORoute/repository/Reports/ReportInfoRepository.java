package ECORoutePES22.ECORoute.repository.Reports;

import ECORoutePES22.ECORoute.model.Reports.ReportInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;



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
public interface ReportInfoRepository extends JpaRepository<ReportInfo, Long> {
}
