package ECORoutePES22.ECORoute.service;

import ECORoutePES22.ECORoute.Utils.JwtUtil;
import ECORoutePES22.ECORoute.controller.TeamController;
import ECORoutePES22.ECORoute.model.Team;
import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.model.Zone;
import ECORoutePES22.ECORoute.repository.UserRepository;
import ECORoutePES22.ECORoute.repository.ZoneRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class ZoneService {

    private final ZoneRepository zoneRepository;

    private final TeamController teamController;

    private final NotificationService notificationService;

    private final UserRepository userRepository;

    private final JwtUtil jwtUtil;

    @Autowired
    public ZoneService(ZoneRepository zoneRepository,
                       TeamController teamController,
                       NotificationService notificationService,
                       UserRepository userRepository,
                       JwtUtil jwtUtil) {
        this.zoneRepository = zoneRepository;
        this.teamController = teamController;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    public ResponseEntity<String> initZones() {
        List<Team> lt = teamController.getAllTeam();
        if (lt.size() != 3) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("There must be 3 teams registered");
        }

        // Codi per a assignar monuments a 3 caselles aleatories

        /*List<Integer> li = new ArrayList<>();
        for (int i = 0; i < 3; ++i) {
            Integer randomNum = (int)(Math.random() * 179); // 0 to 178
            if (i > 0) {
                while (li.contains(randomNum)) ++randomNum;
                if (randomNum > 178) randomNum = randomNum - 179;
                li.add(randomNum);
            } else li.add(randomNum);
        }
        int team_index = 0;
        for (int i = 0; i < 179; ++i) {
            if (li.contains(i)) {
                zoneRepository.save(new Zone(i, lt.get(team_index)));
                ++team_index;
            } else zoneRepository.save(new Zone(i));
        }*/

        for (int i = 0; i < 179; ++i) {
            if (i == 50) {
                zoneRepository.save(new Zone(i, lt.get(lt.indexOf((Team) teamController.getTeam("LHorta").getBody()))));
            } else if (i == 104) {
                zoneRepository.save(new Zone(i, lt.get(lt.indexOf((Team) teamController.getTeam("SFamilia").getBody()))));
            } else if (i == 145) {
                zoneRepository.save(new Zone(i, lt.get(lt.indexOf((Team) teamController.getTeam("MNAC").getBody()))));
            } else zoneRepository.save(new Zone(i));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Zones initialized");
    }

    public ResponseEntity<String> buyZone(HttpServletRequest request, Integer id) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        Optional<User> u = userRepository.findById(jwtUtil.extractEmail(token));
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid token");
        }
        Optional<Zone> z = zoneRepository.findById(id);
        if (z.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid zone id");
        }
        if (u.get().getGamepoints() < Zone.getCost()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You do not have enough points");
        }
        if (z.get().getOwner() != null) {

            // CONTROL D'HORARI (No molestar de nit)
            LocalTime horaActual = LocalTime.now();
            if (!horaActual.isBefore(LocalTime.of(8, 00)) && !horaActual.isAfter(LocalTime.of(23, 00))) {

                List<User> lu = userRepository.findByTeamAndGamepointsGreaterThan(z.get().getOwner(), 100);

                for (User user : lu) {

                    // CONTROL DE FREQÜÈNCIA (Només 1 cop cada 24h / canvi de dia)
                    LocalDate avui = LocalDate.now();
                    if (avui.equals(user.getLastNotificationDate())) {
                        continue; // Saltem, aquest usuari ja ha rebut l'avís d'avui
                    }

                    // --- Si passa els filtres, ENVIEM ---
                    notificationService.sendNotification(jwtUtil.generateToken(user), "Your team is under attack!", "A rival team has conquered one of your zones, but you have enough points to reclaim it!");

                    // ACTUALITZEM LA MEMÒRIA
                    user.setLastNotificationDate(avui);
                    userRepository.save(user);

                }

            }

        }
        u.get().setGamepoints(u.get().getGamepoints() - Zone.getCost());
        z.get().setOwner(u.get().getTeam());
        return ResponseEntity.ok("You have bought zone " + id + " for your team!" + "\n" + "Remaining points: " + u.get().getGamepoints());
    }

    public Integer getCost() {
        return Zone.getCost();
    }

    public ResponseEntity<?> getZone(Integer id) {
        Optional<Zone> z = zoneRepository.findById(id);
        if (z.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid id");
        }
        return ResponseEntity.ok(z.get());
    }

    public ResponseEntity<List<Zone>> getUpdated(Date updated_from) {
        return ResponseEntity.ok(zoneRepository.findByLastUpdateGreaterThanEqual(updated_from));
    }

    public List<Zone> getAll() {
        return zoneRepository.findAll();
    }

}
