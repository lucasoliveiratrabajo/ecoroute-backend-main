package ECORoutePES22.ECORoute.service;


import ECORoutePES22.ECORoute.Utils.JwtUtil;
import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.repository.UserRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.UUID;


@Service
public class GoogleAuthService {

    @Value("${google.clientId}")
    private String googleClientId;

    private final UserRepository userRepository; //temporal use service instead
    private final UserService userService;
    private final JwtUtil jwtUtil;

    @Autowired
    public GoogleAuthService(
            UserService userService,
            UserRepository userRepository,
            JwtUtil jwtUtil)
    {
        this.userService = userService;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public String loginWithGoogle(String token) throws GeneralSecurityException, IOException {
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                // Specify the CLIENT_ID of the app that accesses the backend:
                .setAudience(Collections.singletonList(googleClientId))
                .build();

        GoogleIdToken idToken = verifier.verify(token);

        if (idToken != null) {
            GoogleIdToken.Payload payload = idToken.getPayload();

            String email = payload.getEmail();
            String name = (String) payload.get("name");

            //Check if user exists in DB
            User user = userRepository.findById(email).orElse(null);

            if (user == null) {
                //If not, register them automatically
                user = createGoogleUser(email, name);
            }

            //Generate your custom JWT
            return jwtUtil.generateToken(user);
        } else {
            throw new IllegalArgumentException("Invalid Google ID token.");
        }
    }

    private User createGoogleUser(String email, String name) {
        String baseUsername = name != null ? name.replace(" ", "") : email.split("@")[0];
        String uniqueUsername = baseUsername + "_" + UUID.randomUUID().toString().substring(0, 4);
        //dummypassword is not used for login
        String dummyPassword = UUID.randomUUID().toString();

        User newUser = new User(email, uniqueUsername, dummyPassword);
        return userRepository.save(newUser);
    }
}
