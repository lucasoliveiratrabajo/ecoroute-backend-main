package ECORoutePES22.ECORoute.controller;

import ECORoutePES22.ECORoute.model.Team;
import ECORoutePES22.ECORoute.service.TeamService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService)
    {
        this.teamService = teamService;
    }

    @GetMapping("/get")
    public ResponseEntity<?> getTeam(@RequestParam String name) {
        return teamService.getTeam(name);
    }

    /*@GetMapping("/get-num-members")
    public ResponseEntity<Integer> getNumMembers(@RequestBody Team t) {
        return teamService.getNumMembers(t);
    }*/

    @GetMapping("/all")
    public List<Team> getAllTeam() {
        return teamService.getAll();
    }

    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/new")
    public ResponseEntity<?> createNewTeam(@RequestBody Team t) {
        try {
            return teamService.createTeam(t);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteTeam(@RequestParam String name) {
        return teamService.deleteTeam(name);
    }

}
