package ECORoutePES22.ECORoute.Security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

@Configuration
@EnableWebSecurity(debug = true) //remove on official deploy
public class SecurityConfig {

    @Autowired
    private BearerTokenAuthFilter bearerTokenAuthFilter;

    @Autowired
    private BearerTokenAuthenticationEntryPoint authEntryPoint;

    @org.springframework.beans.factory.annotation.Value("${admin.password}")
    private String adminPassword;

    //hard coded user for admin
    @Bean
    public InMemoryUserDetailsManager userDetailsService() {
        UserDetails admin = User.builder()
                .username("admin")
                .password("{noop}" + adminPassword)
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(admin);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF since we’re using token-based auth
                .csrf(AbstractHttpConfigurer::disable)

                // Make Spring Security stateless (no session cookies)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Define which endpoints are open vs protected
                //the ones defined on the requestMatchers are not protc
                .authorizeHttpRequests(request -> request
                        //admin url
                       // .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(
                                //  authentification endpoints
                                "/api/auth/**",

                                // POST endpoints
                                "/api/users",
                                "/api/teams/new",
                                "/api/zones/init",
                                "/api/images/upload",

                                // GET endpoints
                                "/api/ping",
                                "/api/users/get",
                                "/api/users/get-self",
                                "/api/users/get-team",
                                "/api/users/get-gamepoints",
                                "/api/users/get-num-members",
                                "/api/users/all",
                                "/api/teams/get",
                                /*"/api/teams/get-num-members",*/
                                "/api/teams/all",
                                "/api/zones/cost",
                                "/api/zones/get",
                                "/api/zones/get-updated",
                                "/api/zones/all",
                                "/api/images/download",

                                // PATCH endpoints
                                "/api/users/update-account",
                                "/api/users/change-password",
                                "/api/users/set-team",
                                "/api/zones/buy",

                                // DELETE endpoints
                                "/api/users/delete",
                                "/api/teams/delete",
                                "/api/images/delete",

                                //TMB station
                                "/api/stations/**",

                                // Swagger UI v3 (OpenAPI)
                                "/api/swagger-ui.html",
                                "/api/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/api/doc",
                                "/api0/saveroute",
                                "/api0/calcCO2",
                                "/autocomplete",
                                "/api0/getestalvidia",
                                "/api0/getestalvitotal",
                                "/api0/getdiaryco2user",
                                "/api0/userrouteco2info",
                                "/api0/gethistorial",
                                "/api2/findroutes",

                                //AdminUser
                                "/api0/setuser",

                                //web
                                "/admin/**",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/webjars/**",

                                //websocket
                                "/ws/**",

                                //testing
                                "/api/report/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                //we are doing this later
//                .formLogin(form -> form
//                        .loginPage("/login")
//                        .defaultSuccessUrl("/admin/dashboard", true)
//                        .permitAll()
//                )
//                .logout(logout -> logout.permitAll())

                .exceptionHandling(exception -> exception
                        // Configure the entry point for authentication errors (401)
                        .authenticationEntryPoint(authEntryPoint)
                )
                // Add your custom JWT filter
                .addFilterAfter(bearerTokenAuthFilter, BasicAuthenticationFilter.class);

        return http.build();
    }
}
