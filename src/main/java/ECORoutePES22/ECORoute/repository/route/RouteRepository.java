package ECORoutePES22.ECORoute.repository.route;

import ECORoutePES22.ECORoute.model.route.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    Route save(Route route);

    @Override
    List<Route> findAllById(Iterable<Long> strings);

    @Query("""
        SELECT r FROM Route r 
        WHERE r.inici.longitud = :inLon 
          AND r.inici.latitud = :inLat 
          AND r.inici.adreça = :inAdr 
          AND r.desti.longitud = :outLon 
          AND r.desti.latitud = :outLat 
          AND r.desti.adreça = :outAdr 
          AND r.canonicalModes = :modes
    """)
    Optional<Route> findByUniqueAttributes(
            @Param("inLon") String inLon,
            @Param("inLat") String inLat,
            @Param("inAdr") String inAdr,
            @Param("outLon") String outLon,
            @Param("outLat") String outLat,
            @Param("outAdr") String outAdr,
            @Param("modes") String modes
    );
}
