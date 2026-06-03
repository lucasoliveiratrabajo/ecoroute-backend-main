package ECORoutePES22.ECORoute.controller;

import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService)
    {
        this.userService = userService;
    }

    @Operation(
            summary = "Legacy. DO NOT USE THIS."
    )
    @Transactional(rollbackFor = Exception.class)
    @PostMapping
    public ResponseEntity<?> createNewUser(@RequestParam String email, @RequestParam String username, @RequestParam String password) {
        try {
            return userService.createUser(email,username,password);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/get")
    public ResponseEntity<?> getUser(@RequestParam String email) {
        return userService.getUser(email);
    }

    @GetMapping("/get-self") // Get de les dades de l'usuari que fa la crida
    public ResponseEntity<?> getSelf(HttpServletRequest request) {
        return userService.getSelf(request);
    }

    @GetMapping("/get-team")
    public ResponseEntity<?> getTeamUser(HttpServletRequest request) {
        try {
            return userService.getTeamUser(request);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/get-gamepoints")
    public ResponseEntity<?> getGamepointsUser(HttpServletRequest request) {
        try {
            return userService.getGamepointsUser(request);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @GetMapping("/get-num-members")
    public ResponseEntity<?> getNumMembers(HttpServletRequest request) {
        return userService.getNumMembers(request);
    }

    @GetMapping("/all")
    public List<User> getAllUser() {
        return userService.getAll();
    }

    @Transactional(rollbackFor = Exception.class)
    @PatchMapping("/update-account")
    public ResponseEntity<String> editAccountInfo(HttpServletRequest request, @RequestBody User u) {
        try {
            return userService.editAccountInfo(request, u);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @PatchMapping("/change-password")
    public ResponseEntity<String> changePassword(HttpServletRequest request, @RequestBody String json) {
        try {
            ObjectMapper m = new ObjectMapper();
            JSONPasswordChange jpc = m.readValue(json, JSONPasswordChange.class);
            return userService.changePassword(request, jpc.getActual_password(), jpc.getNew_password());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @PatchMapping("/set-team")
    public ResponseEntity<String> setTeam(HttpServletRequest request, @RequestParam String nameT) {
        try {
            return userService.setTeam(request, nameT);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteUser(HttpServletRequest request, @RequestParam String password) {
        return userService.deleteUser(request, password);
    }

    // Custom JSON structure for password changes
    private static class JSONPasswordChange {

        private String actual_password;
        private String new_password;

        public JSONPasswordChange() {}

        public String getActual_password() { return actual_password; }
        public void setActual_password(String actual_password) { this.actual_password = actual_password; }

        public String getNew_password() { return new_password; }
        public void setNew_password(String new_password) { this.new_password = new_password; }

    }

}