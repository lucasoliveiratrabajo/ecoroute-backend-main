package ECORoutePES22.ECORoute.config;

import ECORoutePES22.ECORoute.model.route.dto.DirectionsRouteMixin;
import ECORoutePES22.ECORoute.model.route.dto.PolylineMixin;
import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.maps.model.DirectionsRoute;
import com.google.maps.model.EncodedPolyline;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.SerializationFeature;

@Configuration
public class JacksonConfig {

    @Bean
    public Hibernate6Module hibernate6Module() {
        Hibernate6Module module = new Hibernate6Module();
        return module;
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        Hibernate6Module hibernateModule = new Hibernate6Module();
        mapper.registerModule(hibernateModule);

        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.addMixIn(DirectionsRoute.class, DirectionsRouteMixin.class);
        mapper.addMixIn(EncodedPolyline.class, PolylineMixin.class); // Ensure this class is correct

        return mapper;
    }
}
