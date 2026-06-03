package ECORoutePES22.ECORoute.repository.route;

import ECORoutePES22.ECORoute.model.route.Subroute;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SubrouteRepository extends JpaRepository<Subroute, Long> {

    /**
     * Finds a Subroute based on all its unique identifying attributes (start location, end location, and transport mode).
     *
     * FIX: The JPQL query path must now reference the fields through the embedded objects
     * (e.g., 's.inici.latitud' instead of 's.iniciLatitud') to match the entity structure.
     *
     * @param iniciLatitud Latitude of the start point.
     * @param iniciLongitud Longitude of the start point.
     * @param iniciAdreça Address of the start point.
     * @param destiLatitud Latitude of the end point.
     * @param destiLongitud Longitude of the end point.
     * @param destiAdreça Address of the end point.
     * @param tipusTransport The mode of transport (e.g., "SUBWAY").
     * @return Optional containing the found Subroute, or empty if not found.
     */
    @Query("SELECT s FROM Subroute s WHERE " +
            // --- FIXED PATHS HERE (e.g., s.inici.latitud) ---
            "s.inici.latitud = :iniciLatitud AND s.inici.longitud = :iniciLongitud AND s.inici.adreça = :iniciAdreça AND " +
            "s.desti.latitud = :destiLatitud AND s.desti.longitud = :destiLongitud AND s.desti.adreça = :destiAdreça AND " +
            "s.tipusTransport = :tipusTransport")
    @QueryHints({
            @QueryHint(name = "org.hibernate.flushMode", value = "COMMIT")
    })
    Optional<Subroute> findByUniqueAttributes(
            @Param("iniciLatitud") String iniciLatitud,
            @Param("iniciLongitud") String iniciLongitud,
            @Param("iniciAdreça") String iniciAdreça,
            @Param("destiLatitud") String destiLatitud,
            @Param("destiLongitud") String destiLongitud,
            @Param("destiAdreça") String destiAdreça,
            @Param("tipusTransport") String tipusTransport
    );

    Subroute save(Subroute subroute);

    // Note: The actual method name might be complex if you're using different field names
    // (e.g., 'inici_adreça' in the SQL vs 'iniciAdreca' in Java). Adjust the method name
    // to match your entity field names exactly for Spring Data JPA to generate the query correctly.
}