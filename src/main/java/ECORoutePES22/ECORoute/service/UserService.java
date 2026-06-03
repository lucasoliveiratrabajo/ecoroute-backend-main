package ECORoutePES22.ECORoute.service;

import ECORoutePES22.ECORoute.ExceptionHandler.exception.NotFoundException;
import ECORoutePES22.ECORoute.Utils.JwtUtil;
import ECORoutePES22.ECORoute.controller.TeamController;
import ECORoutePES22.ECORoute.model.Image;
import ECORoutePES22.ECORoute.model.Team;
import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.repository.ImageRepository;
import ECORoutePES22.ECORoute.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final TeamController teamController;

    private final ImageRepository imageRepository;

    private final JwtUtil jwtUtil;

    @Autowired
    public UserService(UserRepository userRepository,
                       TeamController teamController,
                       ImageRepository imageRepository,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.teamController = teamController;
        this.imageRepository = imageRepository;
        this.jwtUtil = jwtUtil;
    }

    public ResponseEntity<?> createUser(String email, String username, String password) {
        if (userRepository.existsById(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("A user with this email has already been registered");
        }
        User newUser =  new User(email, username, password);
        userRepository.save(newUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(newUser);
    }

    public Optional<Object> findByUsername(String username) {
        return Optional.ofNullable(userRepository.findByUsername(username));
    }

    public User findByEmail(String email) {
        return userRepository.findById(email)
                .orElseThrow(() -> new NotFoundException("User not found with email: " + email));
    }

    public Optional<User> findByEmailSafe(String email) {
        return userRepository.findById(email);
    }

    public ResponseEntity<?> getUser(String email) {
        Optional<User> u = userRepository.findById(email);
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found with email: " + email);
        }
        return ResponseEntity.ok(u.get());
    }

    public ResponseEntity<?> getSelf(HttpServletRequest request) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        Optional<User> u = userRepository.findById(jwtUtil.extractEmail(token));
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        return ResponseEntity.ok(mountJSONUser(u.get()));
    }

    @NotNull
    private JSONUser mountJSONUser(@NotNull User u) {
        JSONUser jsonUser = new JSONUser();
        jsonUser.setEmail(u.getEmail());
        jsonUser.setUsername(u.getUsername());
        jsonUser.setPassword(u.getPassword());

        Image uImage = u.getImage();
        if (uImage != null) jsonUser.setImageId(uImage.getId());
        else jsonUser.setImageId(imageRepository.getDefaultImageId().getFirst());

        jsonUser.setCreationdate(u.getCreationdate());
        jsonUser.setCompletedroutes(u.getCompletedroutes());
        jsonUser.setTotaltraveltime(u.getTotaltraveltime());
        jsonUser.setTotaltraveldistance(u.getTotaltraveldistance());
        jsonUser.setTotalsavedemissions(u.getTotalsavedemissions());
        jsonUser.setPlantedtrees((u.getTotalsavedemissions()/1000000F)*38.5F);
        return jsonUser;
    }

    public ResponseEntity<?> getTeamUser(HttpServletRequest request) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        Optional<User> u = userRepository.findById(jwtUtil.extractEmail(token));
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        if (u.get().getTeam() == null) {
            return ResponseEntity.ok("This user is not part of any team");
        }
        return ResponseEntity.ok(u.get().getTeam());
    }

    public ResponseEntity<?> getGamepointsUser(HttpServletRequest request) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        Optional<User> u = userRepository.findById(jwtUtil.extractEmail(token));
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        return ResponseEntity.ok(u.get().getGamepoints());
    }

    public ResponseEntity<?> getNumMembers(HttpServletRequest request) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        Optional<User> u = userRepository.findById(jwtUtil.extractEmail(token));
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        Team t = u.get().getTeam();
        if (t == null) {
            return ResponseEntity.ok("Aquest usuari no pertany a cap equip");
        }
        int n = userRepository.countByTeam(t);
        return ResponseEntity.ok(n);
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    public ResponseEntity<String> editAccountInfo(HttpServletRequest request, User u) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        String emailU = jwtUtil.extractEmail(token);
        boolean found = userRepository.existsById(emailU);
        if (!found) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        int changes = 0;
        User user = userRepository.getReferenceById(emailU);
        if (u.getUsername() != null) {
            user.setUsername(u.getUsername());
            ++changes;
        }
        if (u.getGamepoints() != null) {
            user.setGamepoints(u.getGamepoints());
            ++changes;
        }
        if (u.getCompletedroutes() != null) {
            user.setCompletedroutes(u.getCompletedroutes());
            ++changes;
        }
        if (u.getTotaltraveltime() != null) {
            user.setTotaltraveltime(u.getTotaltraveltime());
            ++changes;
        }
        if (u.getTotaltraveldistance() != null) {
            user.setTotaltraveldistance(u.getTotaltraveldistance());
            ++changes;
        }
        if (u.getTotalsavedemissions() != null) {
            user.setTotalsavedemissions(u.getTotalsavedemissions());
            ++changes;
        }
        if (u.getReputation() != null) {
            user.setReputation(u.getReputation());
            ++changes;
        }
        return ResponseEntity.ok(changes + " field(s) updated");
    }

    public ResponseEntity<String> changePassword(HttpServletRequest request, String actual_password, String new_password) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        Optional<User> u = userRepository.findById(jwtUtil.extractEmail(token));
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        if (actual_password.isBlank() && new_password.isBlank()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You must enter both the password currently set for this account and the new password you wish to use to proceed");
        }
        if (actual_password.isBlank()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You must enter the password currently set for this account to proceed");
        }
        if (new_password.isBlank()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You must enter the new password you wish to use to proceed");
        }
        if (actual_password.equals(new_password)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Your new password must be different from your current one");
        }
        if (u.get().getPassword().equals(actual_password)) {
            u.get().setPassword(new_password);
            return ResponseEntity.ok("Password changed successfully");
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("The provided current password does not match the password set for this account");
    }

    public ResponseEntity<String> setTeam(HttpServletRequest request, String nameT) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        String emailU = jwtUtil.extractEmail(token);
        boolean foundU = userRepository.existsById(emailU);
        if (!foundU) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        ResponseEntity<?> re = teamController.getTeam(nameT);
        if (re.getBody() instanceof String) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Team not found with name: " + nameT);
        }
        User user = userRepository.getReferenceById(emailU);
        if (user.getTeam() != null) {
            if (user.getTeam().getName().equals(nameT)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("You are already a member of this team");
            } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("You are already a member of another team");
            }
        }
        user.setTeam((Team) re.getBody());
        return ResponseEntity.ok("You are now a member of team " + nameT);
    }

    public ResponseEntity<String> deleteUser(HttpServletRequest request, String password) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        Optional<User> u = userRepository.findById(jwtUtil.extractEmail(token));
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        if (password.isBlank()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Please enter the password set for this account to confirm its deletion");
        }
        if (!u.get().getPassword().equals(password)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("The provided password does not match the password set for this account");
        }
        userRepository.delete(u.get());
        return ResponseEntity.noContent().build();
    }

    public ResponseEntity<?> deleteUserByEmail(String email) {
        User user = userRepository.findById(email)
                .orElseThrow(() -> new NotFoundException("User not found with email: " + email));
        userRepository.delete(user);
        return ResponseEntity.ok().build();
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsById(email);
    }

    // Custom JSON structure containing User-related data
    private static class JSONUser {

        private String email;
        private String username;
        private String password;
        private Long imageId;
        private Date creationdate;
        private Integer completedroutes;
        private Integer totaltraveltime;
        private Float totaltraveldistance;
        private Float totalsavedemissions;
        private Float plantedtrees; // Mitjana d'arbres plantats en funcio de totalsavedemissions

        public JSONUser() {}

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public Long getImageId() { return imageId; }
        public void setImageId(Long imageId) { this.imageId = imageId; }

        public Date getCreationdate() { return creationdate; }
        public void setCreationdate(Date creationdate) { this.creationdate = creationdate; }

        public Integer getCompletedroutes() { return completedroutes; }
        public void setCompletedroutes(Integer completedroutes) { this.completedroutes = completedroutes; }

        public Integer getTotaltraveltime() { return totaltraveltime; }
        public void setTotaltraveltime(Integer totaltraveltime) { this.totaltraveltime = totaltraveltime; }

        public Float getTotaltraveldistance() { return totaltraveldistance; }
        public void setTotaltraveldistance(Float totaltraveldistance) { this.totaltraveldistance = totaltraveldistance; }

        public Float getTotalsavedemissions() { return totalsavedemissions; }
        public void setTotalsavedemissions(Float totalsavedemissions) { this.totalsavedemissions = totalsavedemissions; }

        public Float getPlantedtrees() { return plantedtrees; }
        public void setPlantedtrees(Float plantedtrees) { this.plantedtrees = plantedtrees; }

    }

}
