package ECORoutePES22.ECORoute.controller;

import ECORoutePES22.ECORoute.Utils.JwtUtil;
import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.model.route.Route;
import ECORoutePES22.ECORoute.model.route.UserRouteDateInstance;
import ECORoutePES22.ECORoute.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@Tag(name = "Admin_Class_Controller Controller", description = "Endpoints for front test using.")
public class Admin_Class_Controller {

    private final GoogleMapsService googleMapsService;

    private final RouteService routeService;
    private final GooglePlacesService placesService;
    private final DailyUserRouteService dailyUserRouteService;
    private final UserService userService;
    private final ReportService reportService;

    @Autowired
    private JwtUtil jw;

    @Autowired
    public Admin_Class_Controller(GoogleMapsService googleMapsService, RouteService routeService, GooglePlacesService placesService, DailyUserRouteService dailyUserRouteService, UserService userService, ReportService reportService) {
        this.googleMapsService = googleMapsService;
        this.routeService = routeService;
        this.placesService = placesService;
        this.dailyUserRouteService = dailyUserRouteService;
        this.userService = userService;
        this.reportService = reportService;
    }

    @PostMapping("/api0/setuser")
    public ResponseEntity<?> set_test_route_user(@RequestParam @DateTimeFormat(pattern = "yyyy-M-d HH:mm:ss.SSS") LocalDateTime date, @RequestParam String email, @RequestParam Long routeId)
    {
        List<Long> routeIdList = new ArrayList<>();
        routeIdList.add(routeId);
        List<Route> route = routeService.getRoutesByID(routeIdList);
        User user = userService.findByEmail(email);
        UserRouteDateInstance userRouteDateInstance = new UserRouteDateInstance(date, user, route.getFirst());
        dailyUserRouteService.save(userRouteDateInstance);
        return ResponseEntity.ok("Inserted user correctly");
    }
}
