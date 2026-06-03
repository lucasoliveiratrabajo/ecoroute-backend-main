package ECORoutePES22.ECORoute.controller;

import ECORoutePES22.ECORoute.model.Reports.ReportCluster;
import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.model.route.*;
import ECORoutePES22.ECORoute.model.route.dto.*;
import ECORoutePES22.ECORoute.service.*;
import com.google.maps.model.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import org.hibernate.annotations.Array;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import ECORoutePES22.ECORoute.Utils.JwtUtil;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@Tag(name = "Route Controller", description = "Endpoints for all Google Maps API elements")
public class RouteController {

    private final GoogleMapsService googleMapsService;

    private final RouteService routeService;
    private final GooglePlacesService placesService;
    private final DailyUserRouteService dailyUserRouteService;
    private final UserService userService;
    private final ReportService reportService;

    @Autowired
    private JwtUtil jw;

    @Autowired
    public RouteController(GoogleMapsService googleMapsService, RouteService routeService, GooglePlacesService placesService, DailyUserRouteService dailyUserRouteService, UserService userService, ReportService reportService) {
        this.googleMapsService = googleMapsService;
        this.routeService = routeService;
        this.placesService = placesService;
        this.dailyUserRouteService = dailyUserRouteService;
        this.userService = userService;
        this.reportService = reportService;
    }

    @GetMapping("/api0/geocode")
    public GeocodingResult[] geocodeAddress(@RequestParam String address) throws Exception {
        return googleMapsService.geocodeAddress(address);
    }

    @GetMapping(value = "/api0/autocomplete")
    @Operation(
            summary = "Autocomplete user search",
            description = "Tries to complete the text input given by the user which is a location"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "The autocomplete search has been successfully made and has returned the results",
                    content = @Content(mediaType = "application/json",
                                        schema = @Schema(implementation = AutocompleteResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public AutocompleteResponse getAutocomplete(
            @RequestParam("input") String input//,
            //@RequestParam(value = "sessionToken", required = false) String sessionToken
                                                    ) {
        //String token = (sessionToken != null && !sessionToken.isEmpty()) ? sessionToken : "default-session-id";

        // The service now returns the structured object with the list of suggestions
        return placesService.getPlaceAutocompleteSuggestions(input//, token
        );
    }

    @GetMapping("/api0/findroutes")
    @Operation(
            summary = "Finds routes between an origin and destination.",
            description = "For a given origin and destination it calls the Google Maps Directions API and" +
                    "with each specified transport type and then returns the results in a list."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "The routes have been calculated correctly between the origin and destination",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = GoogleMapsResultStructLegacy.class))
            ),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<List<GoogleMapsResultStructLegacy>> findRoutesV0 (@RequestParam String origin, @RequestParam String destination, @RequestParam Integer boolInt) {
        GoogleMapsResultStructLegacy result = new GoogleMapsResultStructLegacy();
        if ((boolInt & 1L) != 0) {
            result.setMetro(googleMapsService.computeRouteMetro(origin, destination));
        } else {
            result.setMetro(null);
        }
        if ((boolInt & (1L << 1)) != 0) {
            result.setBus(googleMapsService.computeRouteBus(origin, destination));
        } else {
            result.setBus(null);
        }
        if ((boolInt & (1L << 2)) != 0) {
            result.setBicycling(googleMapsService.computeRouteBicycling(origin, destination));
        } else {
            result.setBicycling(null);
        }
        if ((boolInt & (1L << 3)) != 0) {
            result.setWalking(googleMapsService.computeRouteWalking(origin, destination));
        } else {
            result.setWalking(null);
        }
        List<GoogleMapsResultStructLegacy> gmrs = new ArrayList<>();
        gmrs.add(result);
        return ResponseEntity.ok(gmrs);
        //return googleMapsService.computeRouteBicycling(origin, destination);
    }

    @GetMapping("/api1/findroutes")
    @Operation(
            summary = "Finds routes between an origin and destination, calculating ecological impact and reports.",
            description = "For a given origin and destination, this endpoint calls the Google Maps Directions API for the " +
                    "specified transport modes (determined by the 'boolInt' bitmask). It returns a list containing a single " +
                    "GoogleMapsResultStruct object, which holds all route and clustered report data."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully calculated and returned all requested routes and associated report clusters.",
                    content = @Content(mediaType = "application/json",
                            // The return type is a List of GoogleMapsResultStruct
                            array = @ArraySchema(
                                    schema = @Schema(implementation = GoogleMapsResultStruct.class)
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters (origin/destination) or API error."),
            @ApiResponse(responseCode = "403", description = "Access denied (Invalid/Expired token)"),
            @ApiResponse(responseCode = "500", description = "Internal server error (e.g., Google Maps API failure)")
    })
    public ResponseEntity<?> findRoutesV1 (@RequestParam String origin, @RequestParam String destination, @RequestParam Integer boolInt) {
        GoogleMapsResultStruct result = new GoogleMapsResultStruct();
        if ((boolInt & 1L) != 0) {
            DirectionsResult directionsResult = googleMapsService.computeRouteMetro(origin, destination);
            final double SEARCH_RADIUS_METERS = 100.0; // Define radius once

            assert directionsResult.routes != null;
            result.setMetro(googleMapsService.computeRouteMetro(origin, destination));
            List<List<ReportCluster>> listReportCluster = new ArrayList<>();
            for (DirectionsRoute directionsRoute : directionsResult.routes) {
                for (DirectionsLeg directionsLegs : directionsRoute.legs) {

                    // Aggregate reports for the entire leg
                    List<ReportCluster> totalReportClusterList = new ArrayList<>();

                    for (DirectionsStep directionsStep : directionsLegs.steps) {

                        String transportType = String.valueOf(directionsStep.travelMode);
                        if(transportType.equals("TRANSIT"))
                        {
                            transportType = "Metro";
                        }
                        else
                        {
                            transportType = "Walking";
                        }
                        // --- OPTIMIZED CALL HERE ---
                        // This method now performs ONE database query per step,
                        // replacing potentially thousands of individual queries.
                        List<ReportCluster> stepClusters =
                                reportService.findClustersAlongStep(directionsStep, SEARCH_RADIUS_METERS, transportType);

                        totalReportClusterList.addAll(stepClusters);
                    }

                    // Set the aggregated list of unique clusters for the leg
                    listReportCluster.add(totalReportClusterList);
                }
                result.setReportClusterListMetro(listReportCluster);
            }
        }
        if ((boolInt & (1L << 1)) != 0) {
            DirectionsResult directionsResult = googleMapsService.computeRouteBus(origin, destination);
            final double SEARCH_RADIUS_METERS = 100.0; // Define radius once

            assert directionsResult.routes != null;
            result.setBus(googleMapsService.computeRouteBus(origin, destination));
            List<List<ReportCluster>> listReportCluster = new ArrayList<>();
            for (DirectionsRoute directionsRoute : directionsResult.routes) {

                for (DirectionsLeg directionsLegs : directionsRoute.legs) {

                    // Aggregate reports for the entire leg
                    List<ReportCluster> totalReportClusterList = new ArrayList<>();

                    for (DirectionsStep directionsStep : directionsLegs.steps) {

                        String transportType = String.valueOf(directionsStep.travelMode);
                        if(transportType.equals("TRANSIT"))
                        {
                            transportType = "Bus";
                        }
                        else
                        {
                            transportType = "Walking";
                        }
                        // --- OPTIMIZED CALL HERE ---
                        // This method now performs ONE database query per step,
                        // replacing potentially thousands of individual queries.
                        List<ReportCluster> stepClusters =
                                reportService.findClustersAlongStep(directionsStep, SEARCH_RADIUS_METERS, transportType);

                        totalReportClusterList.addAll(stepClusters);
                    }

                    // Set the aggregated list of unique clusters for the leg
                    listReportCluster.add(totalReportClusterList);

                }
                result.setReportClusterListBus(listReportCluster);
            }
        }
        if ((boolInt & (1L << 2)) != 0) {
            DirectionsResult directionsResult = googleMapsService.computeRouteBicycling(origin, destination);
            final double SEARCH_RADIUS_METERS = 100.0; // Define radius once

            assert directionsResult.routes != null;
            result.setByci(googleMapsService.computeRouteBicycling(origin, destination));
            List<List<ReportCluster>> listReportCluster = new ArrayList<>();
            for (DirectionsRoute directionsRoute : directionsResult.routes) {
                for (DirectionsLeg directionsLegs : directionsRoute.legs) {

                    // Aggregate reports for the entire leg
                    List<ReportCluster> totalReportClusterList = new ArrayList<>();

                    for (DirectionsStep directionsStep : directionsLegs.steps) {

                        String transportType = String.valueOf(directionsStep.travelMode);
                        if(transportType.equals("WALKING"))
                        {
                            transportType = "Walking";
                        }
                        else
                        {
                            transportType = "Bici";
                        }
                        // --- OPTIMIZED CALL HERE ---
                        // This method now performs ONE database query per step,
                        // replacing potentially thousands of individual queries.
                        List<ReportCluster> stepClusters =
                                reportService.findClustersAlongStep(directionsStep, SEARCH_RADIUS_METERS, transportType);

                        totalReportClusterList.addAll(stepClusters);
                    }

                    // Set the aggregated list of unique clusters for the leg
                    listReportCluster.add(totalReportClusterList);
                }
                result.setReportClusterListByci(listReportCluster);
            }
        }
        if ((boolInt & (1L << 3)) != 0) {
            DirectionsResult directionsResult = googleMapsService.computeRouteWalking(origin, destination);
            final double SEARCH_RADIUS_METERS = 100.0; // Define radius once

            assert directionsResult.routes != null;
            result.setWalking(googleMapsService.computeRouteWalking(origin, destination));
            List<List<ReportCluster>> listReportCluster = new ArrayList<>();
            for (DirectionsRoute directionsRoute : directionsResult.routes) {
                for (DirectionsLeg directionsLegs : directionsRoute.legs) {

                    // Aggregate reports for the entire leg
                    List<ReportCluster> totalReportClusterList = new ArrayList<>();

                    for (DirectionsStep directionsStep : directionsLegs.steps) {
                        // --- OPTIMIZED CALL HERE ---
                        // This method now performs ONE database query per step,
                        // replacing potentially thousands of individual queries.
                        List<ReportCluster> stepClusters =
                                reportService.findClustersAlongStep(directionsStep, SEARCH_RADIUS_METERS, "Walking");

                        totalReportClusterList.addAll(stepClusters);
                    }

                    // Set the aggregated list of unique clusters for the leg
                    listReportCluster.add(totalReportClusterList);
                }
                result.setReportClusterListWalking(listReportCluster);
            }
        }
        List<GoogleMapsResultStruct> gmrsl = new ArrayList<>();
        gmrsl.add(result);
        return ResponseEntity.ok(gmrsl);
        //return googleMapsService.computeRouteBicycling(origin, destination);
    }

    @GetMapping("/api2/findroutes")
    @Operation(
            summary = "Finds routes between an origin and destination, calculating ecological impact and reports.",
            description = "For a given origin and destination, this endpoint calls the Google Maps Directions API for the " +
                    "specified transport modes (determined by the 'boolInt' bitmask). It returns a list containing a single " +
                    "GoogleMapsResultStruct object, which holds all route and clustered report data."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully calculated and returned all requested routes and associated report clusters.",
                    content = @Content(mediaType = "application/json",
                            // The return type is a List of GoogleMapsResultStruct
                            array = @ArraySchema(
                                    schema = @Schema(implementation = GoogleMapsResultStructV2.class)
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters (origin/destination) or API error."),
            @ApiResponse(responseCode = "403", description = "Access denied (Invalid/Expired token)"),
            @ApiResponse(responseCode = "500", description = "Internal server error (e.g., Google Maps API failure)")
    })
    public ResponseEntity<?> findRoutesV2 (@RequestParam String origin, @RequestParam String destination, @RequestParam Integer boolInt) {
        GoogleMapsResultStructV2 result = new GoogleMapsResultStructV2();
        if ((boolInt & 1L) != 0) {
            DirectionsResult directionsResult = googleMapsService.computeRouteMetro(origin, destination);
            final double SEARCH_RADIUS_METERS = 100.0; // Define radius once

            assert directionsResult.routes != null;
            result.setMetro(googleMapsService.computeRouteMetro(origin, destination));
            List<List<ReportCluster>> listReportCluster = new ArrayList<>();
            List<Integer> punts = new ArrayList<>();
            List<Float> estalvi = new ArrayList<>();
            for (DirectionsRoute directionsRoute : directionsResult.routes) {
                for (DirectionsLeg directionsLegs : directionsRoute.legs) {

                    // Aggregate reports for the entire leg
                    List<ReportCluster> totalReportClusterList = new ArrayList<>();

                    for (DirectionsStep directionsStep : directionsLegs.steps) {

                        String transportType = String.valueOf(directionsStep.travelMode.name());
                        if(transportType.equals("TRANSIT"))
                        {
                            transportType = "Metro";
                        }
                        else
                        {
                            transportType = "Walking";
                        }
                        // --- OPTIMIZED CALL HERE ---
                        // This method now performs ONE database query per step,
                        // replacing potentially thousands of individual queries.
                        List<ReportCluster> stepClusters =
                                reportService.findClustersAlongStep(directionsStep, SEARCH_RADIUS_METERS, transportType);

                        totalReportClusterList.addAll(stepClusters);
                    }

                    // Set the aggregated list of unique clusters for the leg
                    listReportCluster.add(totalReportClusterList);
                }
                result.setReportClusterListMetro(listReportCluster);

                List<SubrouteStruct> sl = routeService.processSubRoute(directionsRoute.legs[0].steps);
                Set<String> lsln = routeService.getLines(directionsRoute.legs[0].steps);
                Route route = new Route(routeService.processRoute(directionsRoute.legs[0]), sl, lsln);
                route.calcCO2();
                estalvi.add(route.getEstalviEmissionsRuta());
                punts.add(Integer.valueOf((int) (route.getEstalviEmissionsRuta()*0.01F)));
            }
            result.setPointsMetro(punts);
            result.setEstalviMetro(estalvi);
        }
        if ((boolInt & (1L << 1)) != 0) {
            DirectionsResult directionsResult = googleMapsService.computeRouteBus(origin, destination);
            final double SEARCH_RADIUS_METERS = 100.0; // Define radius once

            assert directionsResult.routes != null;
            result.setBus(googleMapsService.computeRouteBus(origin, destination));
            List<List<ReportCluster>> listReportCluster = new ArrayList<>();
            List<Integer> punts = new ArrayList<>();
            List<Float> estalvi = new ArrayList<>();
            for (DirectionsRoute directionsRoute : directionsResult.routes) {

                for (DirectionsLeg directionsLegs : directionsRoute.legs) {

                    // Aggregate reports for the entire leg
                    List<ReportCluster> totalReportClusterList = new ArrayList<>();

                    for (DirectionsStep directionsStep : directionsLegs.steps) {

                        String transportType = String.valueOf(directionsStep.travelMode.name());
                        if(transportType.equals("TRANSIT"))
                        {
                            transportType = "Bus";
                        }
                        else
                        {
                            transportType = "Walking";
                        }
                        // --- OPTIMIZED CALL HERE ---
                        // This method now performs ONE database query per step,
                        // replacing potentially thousands of individual queries.
                        List<ReportCluster> stepClusters =
                                reportService.findClustersAlongStep(directionsStep, SEARCH_RADIUS_METERS, transportType);

                        totalReportClusterList.addAll(stepClusters);
                    }

                    // Set the aggregated list of unique clusters for the leg
                    listReportCluster.add(totalReportClusterList);

                }
                result.setReportClusterListBus(listReportCluster);

                List<SubrouteStruct> sl = routeService.processSubRoute(directionsRoute.legs[0].steps);
                Set<String> lsln = routeService.getLines(directionsRoute.legs[0].steps);
                Route route = new Route(routeService.processRoute(directionsRoute.legs[0]), sl, lsln);
                route.calcCO2();
                estalvi.add(route.getEstalviEmissionsRuta());
                punts.add(Integer.valueOf((int) (route.getEstalviEmissionsRuta()*0.01F)));
            }
            result.setPointsBus(punts);
            result.setEstalviBus(estalvi);
        }
        if ((boolInt & (1L << 2)) != 0) {
            DirectionsResult directionsResult = googleMapsService.computeRouteBicycling(origin, destination);
            final double SEARCH_RADIUS_METERS = 100.0; // Define radius once

            assert directionsResult.routes != null;
            result.setByci(googleMapsService.computeRouteBicycling(origin, destination));
            List<List<ReportCluster>> listReportCluster = new ArrayList<>();
            List<Integer> punts = new ArrayList<>();
            List<Float> estalvi = new ArrayList<>();
            for (DirectionsRoute directionsRoute : directionsResult.routes) {
                for (DirectionsLeg directionsLegs : directionsRoute.legs) {

                    // Aggregate reports for the entire leg
                    List<ReportCluster> totalReportClusterList = new ArrayList<>();

                    for (DirectionsStep directionsStep : directionsLegs.steps) {

                        String transportType = String.valueOf(directionsStep.travelMode.name());
                        if(transportType.equals("WALKING"))
                        {
                            transportType = "Walking";
                        }
                        else
                        {
                            transportType = "Bycicle";
                        }
                        // --- OPTIMIZED CALL HERE ---
                        // This method now performs ONE database query per step,
                        // replacing potentially thousands of individual queries.
                        List<ReportCluster> stepClusters =
                                reportService.findClustersAlongStep(directionsStep, SEARCH_RADIUS_METERS, transportType);

                        totalReportClusterList.addAll(stepClusters);
                    }

                    // Set the aggregated list of unique clusters for the leg
                    listReportCluster.add(totalReportClusterList);
                }
                result.setReportClusterListByci(listReportCluster);

                List<SubrouteStruct> sl = routeService.processSubRoute(directionsRoute.legs[0].steps);
                Set<String> lsln = routeService.getLines(directionsRoute.legs[0].steps);
                Route route = new Route(routeService.processRoute(directionsRoute.legs[0]), sl, lsln);
                route.calcCO2();
                estalvi.add(route.getEstalviEmissionsRuta());
                punts.add(Integer.valueOf((int) (route.getEstalviEmissionsRuta()*0.01F)));
            }
            result.setPointsBicycle(punts);
            result.setEstalviBicycle(estalvi);
        }
        if ((boolInt & (1L << 3)) != 0) {
            DirectionsResult directionsResult = googleMapsService.computeRouteWalking(origin, destination);
            final double SEARCH_RADIUS_METERS = 100.0; // Define radius once

            assert directionsResult.routes != null;
            result.setWalking(googleMapsService.computeRouteWalking(origin, destination));
            List<List<ReportCluster>> listReportCluster = new ArrayList<>();
            List<Integer> punts = new ArrayList<>();
            List<Float> estalvi = new ArrayList<>();
            for (DirectionsRoute directionsRoute : directionsResult.routes) {
                for (DirectionsLeg directionsLegs : directionsRoute.legs) {

                    // Aggregate reports for the entire leg
                    List<ReportCluster> totalReportClusterList = new ArrayList<>();

                    for (DirectionsStep directionsStep : directionsLegs.steps) {
                        // --- OPTIMIZED CALL HERE ---
                        // This method now performs ONE database query per step,
                        // replacing potentially thousands of individual queries.
                        List<ReportCluster> stepClusters =
                                reportService.findClustersAlongStep(directionsStep, SEARCH_RADIUS_METERS, "Walking");

                        totalReportClusterList.addAll(stepClusters);
                    }

                    // Set the aggregated list of unique clusters for the leg
                    listReportCluster.add(totalReportClusterList);
                }
                result.setReportClusterListWalking(listReportCluster);

                List<SubrouteStruct> sl = routeService.processSubRoute(directionsRoute.legs[0].steps);
                Set<String> lsln = routeService.getLines(directionsRoute.legs[0].steps);
                Route route = new Route(routeService.processRoute(directionsRoute.legs[0]), sl, lsln);
                route.calcCO2();
                estalvi.add(route.getEstalviEmissionsRuta());
                punts.add(Integer.valueOf((int) (route.getEstalviEmissionsRuta()*0.01F)));
            }
            result.setPointsWalking(punts);
            result.setEstalviWalking(estalvi);
        }
        List<GoogleMapsResultStructV2> gmrsl = new ArrayList<>();
        gmrsl.add(result);
        return ResponseEntity.ok(gmrsl);
        //return googleMapsService.computeRouteBicycling(origin, destination);
    }

    @PostMapping("/api0/saveroute")
    @Operation(
            summary = "Stores the given route into the database",
            description = "Stores the given route into the database maintaining the correct format and storing all appropriate information."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "The route has been stored correctly in the database",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Route.class))
            ),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized. User token required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Invalid token. User not found"),
            @ApiResponse(responseCode = "Err", description = "Primary key violation. Route already exists.")
    })
    @Transactional
    public ResponseEntity<?> SaveRoute(@RequestBody DirectionsResult selectedRoute, HttpServletRequest request)
    {
        Route route;
        try
        {
            String token = jw.extractToken(request);

            // Validacio del user ( ara (jw.extractEmail(token) == u.get().getEmail()) i (user == u.get())) -Joel

            if (token.isBlank()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("User token required");
            }
            Optional<User> u = userService.findByEmailSafe(jw.extractEmail(token));
            if (u.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Invalid token");
            }

            DirectionsRoute[] routes = selectedRoute.routes;
            if (routes != null && routes.length > 0) {
                DirectionsRoute firstRoute = routes[0];
                DirectionsLeg[] legs = firstRoute.legs;
                if (legs != null && legs.length > 0) {
                    List<SubrouteStruct> sl = routeService.processSubRoute(legs[0].steps);
                    Set<String> lsln = routeService.getLines(legs[0].steps);
                    route = new Route(routeService.processRoute(legs[0]), sl, lsln);
                    Optional<Route> r = routeService.findExistingRoute(route);
                    if (r.isEmpty()) {
                        route = routeService.putExistingSubroutesInRoute(route);
                        route.calcCO2();
                        route.setEncodedPath(String.valueOf(firstRoute.overviewPolyline.getEncodedPath()));
                        routeService.saveNewRoute(route);
                    }
                    else
                    {
                        route = r.get();
                    }
                    UserRouteDateInstance userRouteDateInstance = new UserRouteDateInstance(route, u.get());
                    dailyUserRouteService.save(userRouteDateInstance);

                    u.get().addTotaltraveldistance(Float.valueOf(route.getDistancia()));
                    u.get().addTotalsavedemissions(route.getEstalviEmissionsRuta());
                    u.get().addTotalTraveltime(route.getTempsTotal());
                    u.get().incCompletedroutes();
                    u.get().addGamepoints((int) (route.getEstalviEmissionsRuta()*0.01F));

                    return ResponseEntity.status(HttpStatus.CREATED)
                            .body(route);
                }
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        }
        return ResponseEntity.badRequest().build();
    }

    @Transactional
    @GetMapping("/api0/getestalvidia")
    public ResponseEntity<?> getEstalviDia(HttpServletRequest request)
    {
        String token = jw.extractToken(request);
        return ResponseEntity.ok(dailyUserRouteService.getEstalviCO2DiaUser(jw.extractEmail(token)));
    }

    @GetMapping("/api0/getestalvitotal")
    public ResponseEntity<?> getEstalviTotal(HttpServletRequest request)
    {
        String token = jw.extractToken(request);
        List<UserRouteDateInstance> lurdi = dailyUserRouteService.getEstalviCO2TotalUser(jw.extractEmail(token));
        List<String> strings = new ArrayList<>();
        Float calc = 0.F;
        for(UserRouteDateInstance route : lurdi)
        {
            calc += route.getRoute().calcCO2();
        }
        return ResponseEntity.ok(lurdi);
    }

    @GetMapping("/api0/getdiaryco2user")
    @Operation(
            summary = "Returns the daily savings of co2 of a user starting from their first instance.",
            description = "Returns a list of co2 savings and the date in which it occurred."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "The user exists and they've taken at least one route.",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DailyCo2UsageProjection.class))
            ),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<?> findUserco2Estalvi(HttpServletRequest request)
    {
        String token = jw.extractToken(request);
        return ResponseEntity.ok(dailyUserRouteService.co2Userestalvi(jw.extractEmail(token)));
    }

    @GetMapping("/api0/userrouteco2info")
    @Operation(
            summary = "Returns for each route the co2 saved, the start and end location, and the date.",
            description = "Returns for each route its relevant information so graphs can be displayed."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "The user exists and they've taken at least one route.",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserCO2Format.class))
            ),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<?> findUserRouteCO2Info(HttpServletRequest request)
    {
        String token = jw.extractToken(request);
        List<UserRouteDateInstance> result = dailyUserRouteService.co2UserInfo(jw.extractEmail(token));
        List<UserCO2Format> userCO2Formats = new ArrayList<>();
        for(UserRouteDateInstance urdi : result)
        {
            //possibly add date also with date time.
            userCO2Formats.add(new UserCO2Format(urdi.getRoute().getEstalviEmissionsRuta(), urdi.getRoute().getInici(), urdi.getRoute().getDesti(), urdi.getDateTime()));
        }
        return ResponseEntity.ok(userCO2Formats);
    }

    @GetMapping("/api0/gethistorial")
    public ResponseEntity<?> gethistorial(HttpServletRequest request)
    {
        String token = jw.extractToken(request);
        List <OriDestRuta> rutesRecents = (List<OriDestRuta>) dailyUserRouteService.getRecentuserRoutes(jw.extractEmail(token));
        return ResponseEntity.ok(rutesRecents);
    }
}
