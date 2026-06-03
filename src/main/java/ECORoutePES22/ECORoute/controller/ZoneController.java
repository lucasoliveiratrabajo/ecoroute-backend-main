package ECORoutePES22.ECORoute.controller;

import ECORoutePES22.ECORoute.model.Zone;
import ECORoutePES22.ECORoute.service.ZoneService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/zones")
public class ZoneController {

    private final ZoneService zoneService;

    public ZoneController(ZoneService zoneService)
    {
        this.zoneService = zoneService;
    }

    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/init")
    public ResponseEntity<String> initZones() {
        try {
            return zoneService.initZones();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @PatchMapping("/buy")
    public ResponseEntity<String> buyZone(HttpServletRequest request, @RequestParam Integer id) {
        try {
            return zoneService.buyZone(request, id);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/cost")
    public Integer getCost() {
        return zoneService.getCost();
    }

    @GetMapping("/get")
    public ResponseEntity<?> getZone(@RequestParam Integer id) {
        return zoneService.getZone(id);
    }

    @GetMapping("/get-updated")
    public ResponseEntity<?> getUpdated(@RequestParam String timestamp) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            Date updated_from = dateFormat.parse(timestamp);
            return zoneService.getUpdated(updated_from);
        } catch (ParseException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Invalid timestamp format. Supported format is yyyy-MM-dd HH:mm:ss.SSS");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/all")
    public List<Zone> getAllZone() {
        return zoneService.getAll();
    }

}
