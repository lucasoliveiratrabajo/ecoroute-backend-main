package ECORoutePES22.ECORoute.Security;

import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.Utils.JwtUtil;
import ECORoutePES22.ECORoute.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class BearerTokenAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService; // or your UserRepository

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // DEBUG LINE: Check if the token is even being received
        System.out.println("--- Bearer Filter Check ---");
        System.out.println("Path: " + request.getRequestURI());
        System.out.println("Auth Header Received: " + (authHeader != null ? "YES" : "NO"));

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String accessToken = authHeader.substring(7);

            if (!accessToken.isBlank()) {
                String Email = jwtUtil.extractEmail(accessToken); //gets email from access token


                if (Email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    User user = userService.findByEmail(Email);

                    if (user != null && jwtUtil.validateToken(accessToken, user)) {
                        Authentication authentication =
                                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    } else {
                        throw new BadCredentialsException("Invalid JWT token or user details.");
                    }
                }
            }
        }

        System.out.println("User Authenticated in Context: " + (SecurityContextHolder.getContext().getAuthentication() != null ? "TRUE" : "FALSE"));
        System.out.println("---------------------------");

        filterChain.doFilter(request, response);
    }
}
