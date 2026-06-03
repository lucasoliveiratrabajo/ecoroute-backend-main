package ECORoutePES22.ECORoute.service;

import ECORoutePES22.ECORoute.controller.UserController;
import ECORoutePES22.ECORoute.model.Team;
import ECORoutePES22.ECORoute.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TeamService {

    private final TeamRepository teamRepository;

    // private final UserController userController;

    @Autowired
    public TeamService(TeamRepository teamRepository /*UserController userController*/) {
        this.teamRepository = teamRepository;
        // this.userController = userController;
    }

    public ResponseEntity<?> getTeam(String name) {
        Optional<Team> t = teamRepository.findById(name);
        if (t.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Team not found with name: " + name);
        }
        return ResponseEntity.ok(t.get());
    }

    /*public ResponseEntity<Integer> getNumMembers(Team t) {
        return userController.getNumMembers(t);
    }*/

    public List<Team> getAll() {
        return teamRepository.findAll();
    }

    public ResponseEntity<?> createTeam(Team t) {
        if (teamRepository.existsById(t.getName())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("A team with this name has already been registered");
        }
        if (getAll().size() == 3) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("There are already 3 teams registered");
        }
        teamRepository.save(t);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(t);
    }

    public ResponseEntity<String> deleteTeam(String name) {
        Optional<Team> t = teamRepository.findById(name);
        if (t.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Team not found with name: " + name);
        }
        teamRepository.delete(t.get());
        return ResponseEntity.noContent().build();
    }

}
