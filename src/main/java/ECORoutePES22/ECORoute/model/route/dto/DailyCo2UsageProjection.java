package ECORoutePES22.ECORoute.model.route.dto;

import java.time.LocalDate;
import java.math.BigDecimal;

/**
 * Projection for returning the daily total CO2 usage for a user.
 * This DTO is designed to map the results of the Native SQL query.
 */
public interface DailyCo2UsageProjection {

    // Maps the generated date (aliased as usageDate in the query)
    LocalDate getUsageDate();

    // Maps the total aggregated CO2 (aliased as totalCo2 in the query)
    BigDecimal getTotalCo2();
}