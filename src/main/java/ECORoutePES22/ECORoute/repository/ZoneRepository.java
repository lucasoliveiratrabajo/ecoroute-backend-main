package ECORoutePES22.ECORoute.repository;

import ECORoutePES22.ECORoute.model.Zone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, Integer> {

    List<Zone> findByMonumentPresentTrue();

    List<Zone> findByLastUpdateGreaterThanEqual(Date updated_from);

}