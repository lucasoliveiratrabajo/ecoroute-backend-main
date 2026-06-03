package ECORoutePES22.ECORoute.controller;

import ECORoutePES22.ECORoute.Utils.JwtUtil;
import ECORoutePES22.ECORoute.model.AuthDTO.GoogleTokenDto;
import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.repository.UserRepository;
import ECORoutePES22.ECORoute.service.GoogleAuthService;
import ECORoutePES22.ECORoute.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.Collections;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentificator Manager", description = "Endpoints for all authentification-related operations")
public class AuthController {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    @Autowired
    private GoogleAuthService googleAuthService;

    @Operation(
            summary = "User Log In",
            description = "Authentificates user via email and password, returns a token and user information. Email and password required."
            // no content required, its already on the parameter Request User
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Log In Successful",
                    content = @Content(mediaType = "application/json", //content type to show on swagger
                            schema = @Schema(implementation = AuthResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Bad Request"),
            @ApiResponse(responseCode = "409", description = "User not found or incorrect password")
    })
    //enter email and password, checks its ok
    //if its ok returns token and ok status
    @PostMapping("/login")
    public ResponseEntity<?> checkUser(@RequestBody User user)
    {
        // Validate basic input

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body("Email is required.");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body("Password is required.");
        }
        //check email exists
        if (!userRepository.existsById(user.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("User with this email does not exist");
        }

        User user1 = userService.findByEmail(user.getEmail());
        System.out.println("user password " + user.getPassword() + " user1 password: " + user1.getPassword());
        //check password, password is still no encrypted
        if (!user1.getPassword().equals(user.getPassword())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Incorrect password.");
        }

        AuthResponseToken response = new AuthResponseToken();
        response.setToken(jwtUtil.generateToken(user1));
        response.setMessage("Log in successful, generated new token.");
        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Register User",
            description = "Creates a new user in DB and returns token and user info. Email, username and password required."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Register Successful",
                    content = @Content(mediaType = "application/json", //content type to show on swagger
                            schema = @Schema(implementation = AuthResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Email, password or username was not entered.")
    })
    //"/api/auth/register"
    //registers a new user and sends a token
    //returns ok status and token
    @PostMapping("/register")
    public ResponseEntity<?> createUser(@RequestBody User user) {
        // Validate basic input
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body("Email is required.");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body("Password is required.");
        }
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            return ResponseEntity.badRequest().body("Username is required.");
        }

        // Check if user already exists
        if (userRepository.existsById(user.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("A user with this email already exists.");
        }
        //check if username exists
        if (userRepository.existsByUsername(user.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("A user with this username already exists.");
        }

        // Save user
        User savedUser = userRepository.save(new User(user.getEmail(), user.getUsername(), user.getPassword()));

        // Generate token for saved user
        String token = jwtUtil.generateToken(savedUser);

        // Return structured AuthResponse
        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setUser(savedUser);
        response.setMessage("Registration successful!");
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Log In using Google token",
            description = "Log In using google token previously generated from front end (important). It will then return a token for regular usage."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Log in Successful",
                    content = @Content(mediaType = "application/json", //content type to show on swagger
                            schema = @Schema(implementation = AuthResponse.class))
            ),
            @ApiResponse(responseCode = "401", description = "Invalid Google Token.")
    })
    @PostMapping("/google/login")
    public ResponseEntity<?> googleLogin(@RequestBody GoogleTokenDto request) {
        try {
            String jwt = googleAuthService.loginWithGoogle(request.getToken());
            String email = jwtUtil.extractEmail(jwt);
            System.out.println("email: " + email);
            GoogleAuthResponseToken response = new GoogleAuthResponseToken();
            response.setToken(jwt);
            response.setMessage("Google log in successful!");
            response.setEmail(email);
            //return ResponseEntity.ok(Collections.singletonMap("token", jwt));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace(); // Log error
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Google Token");
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(HttpServletRequest request) {
        String token = jwtUtil.extractToken(request);
        if (token == null) return ResponseEntity.badRequest().body("Token is required.");
        User user = userService.findByEmail(jwtUtil.extractEmail(token));
        if (jwtUtil.validateToken(token, user)) return ResponseEntity.ok("Token is valid: " + token + " user in session " + user.getEmail());
        else return  ResponseEntity.badRequest().body("Invalid token");
    }

    //class for authResponse
    public static class AuthResponse {
        private String token;
        private User user;
        private String message;

        public AuthResponse() {}

        public String getToken() { return token; }
        public User getUser() { return user; }
        public String getMessage() { return message; }

        public void setToken(String token) { this.token = token; }
        public void setUser(User user) { this.user = user; }
        public void setMessage(String message) { this.message = message; }
    }

    //class for AuthResponseToken
    public static class AuthResponseToken {
        private String token;
        private String message;

        public AuthResponseToken() {}

        public String getToken() { return token; }
        public String getMessage() { return message; }

        public void setToken(String token) { this.token = token; }
        public void setMessage(String message) { this.message = message; }
    }

    public static class GoogleAuthResponseToken {
        private String token;
        private String message;
        private String email;

        public GoogleAuthResponseToken() {}

        public String getToken() { return token; }
        public String getMessage() { return message; }
        public String getEmail() { return email; }

        public void setToken(String token) { this.token = token; }
        public void setMessage(String message) { this.message = message; }
        public void setEmail(String email) { this.email = email; }
    }

}

