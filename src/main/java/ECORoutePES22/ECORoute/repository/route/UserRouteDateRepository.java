package ECORoutePES22.ECORoute.repository.route;

import ECORoutePES22.ECORoute.model.route.UserRouteDateInstance;
import ECORoutePES22.ECORoute.model.route.dto.DailyCo2UsageProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface UserRouteDateRepository extends JpaRepository<UserRouteDateInstance, Long> {

    List<UserRouteDateInstance> findAllByOrderByDateTimeDesc();

    List<UserRouteDateInstance> findByDateTimeBetweenOrderByDateTimeAsc(LocalDateTime startOfDay, LocalDateTime endOfDay);

    List<UserRouteDateInstance> findByUser_EmailOrderByDateTimeAsc(String userId);

    List<UserRouteDateInstance> findByUser_EmailAndDateTimeBetweenOrderByDateTimeAsc(String userId, LocalDateTime startOfDay, LocalDateTime endOfDay);

    List<UserRouteDateInstance> findTop7ByUser_EmailOrderByDateTimeDesc(String userEmail);

    // Projection interface for the query results
    interface DailyCo2UsageProjection {
        // Using String/java.sql.Date for the date column
        String getUsageDate();
        Double getTotalCo2();
    }

    /**
     * Retrieves the daily aggregated CO2 usage for a user over their entire activity window.
     * Days with no activity are reported with 0.0 CO2 usage.
     * FIX: Removed SQL comments and excessive whitespace to satisfy the JPA parser.
     */
    @Query(value = """
            WITH DailyUsage AS (
                SELECT
                    urdi.date_time::date AS search_date,
                    SUM(r.estalvi_emissions_ruta) AS total_co2
                FROM
                    user_taken_routes urdi
                JOIN
                    routes r ON urdi.route_id = r.id
                WHERE
                    urdi.user_email = :userEmail
                GROUP BY
                    search_date
            )
            SELECT
                ds.usage_date::date AS usageDate,
                COALESCE(du.total_co2, 0.0) AS totalCo2
            FROM
                generate_series(
                    (SELECT MIN(date_time)::date FROM user_taken_routes WHERE user_email = :userEmail),
                    (SELECT MAX(date_time)::date FROM user_taken_routes WHERE user_email = :userEmail),
                    '1 day'::interval
                ) AS ds(usage_date)
            LEFT JOIN
                DailyUsage du ON ds.usage_date::date = du.search_date
            ORDER BY
                ds.usage_date ASC
            """,
            nativeQuery = true)
    List<DailyCo2UsageProjection> findDailyCo2UsageByUserId(@Param("userEmail") String userId);

}