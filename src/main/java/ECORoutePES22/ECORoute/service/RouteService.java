package ECORoutePES22.ECORoute.service;

import ECORoutePES22.ECORoute.model.route.*;
import ECORoutePES22.ECORoute.repository.UserRepository;
import ECORoutePES22.ECORoute.repository.route.RouteRepository;
import ECORoutePES22.ECORoute.repository.route.SubrouteRepository;
import com.google.maps.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;

@Service
public class RouteService {

    private final GoogleMapsService mapsService;

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private SubrouteRepository subrouteRepository;

    @Autowired
    private UserRepository userRepository;

    // Constructor injection for all final dependencies
    public RouteService(GoogleMapsService mapsClient) {
        this.mapsService = mapsClient;
    }


    @Transactional
    public Route putExistingSubroutesInRoute(Route route) {
        Map<String, Subroute> localCache = new HashMap<>();
        List<Subroute> processedTopLevel = new ArrayList<>();

        // We must iterate through the route's segments and process them recursively
        for (Subroute subroute : route.getEsComposadaPer()) {
            processedTopLevel.add(processSubrouteRecursive(subroute, localCache));
        }

        route.getEsComposadaPer().clear();
        route.setEsComposadaPer(processedTopLevel);

        // Finally, handle the Route's own potential duplicate constraint
        return routeRepository.save(route);
    }

    private Subroute processSubrouteRecursive(Subroute subroute, Map<String, Subroute> localCache) {
        // 1. First, process all children (bottom-up approach)
        if (subroute.getComposatPer() != null && !subroute.getComposatPer().isEmpty()) {
            List<Subroute> processedChildren = new ArrayList<>();
            for (Subroute child : subroute.getComposatPer()) {
                processedChildren.add(processSubrouteRecursive(child, localCache));
            }
            subroute.getComposatPer().clear();
            subroute.getComposatPer().addAll(processedChildren);
        }

        // 2. Now process this specific subroute
        String sLat = truncateCoord(String.valueOf(subroute.getInici().getLatitud()));
        String sLng = truncateCoord(String.valueOf(subroute.getInici().getLongitud()));
        String sAddr = subroute.getInici().getAdreça(); // Note: Your constructor uses "Not Used"

        String dLat = truncateCoord(String.valueOf(subroute.getDesti().getLatitud()));
        String dLng = truncateCoord(String.valueOf(subroute.getDesti().getLongitud()));
        String dAddr = subroute.getDesti().getAdreça();

        String type = subroute.getTipusTransport();

        String cacheKey = sLat + "|" + sLng + "|" + sAddr + "|" + dLat + "|" + dLng + "|" + dAddr + "|" + type;

        // 3. Check local cache (memory)
        if (localCache.containsKey(cacheKey)) {
            return localCache.get(cacheKey);
        }

        // 4. Check Database
        Optional<Subroute> existing = subrouteRepository.findByUniqueAttributes(
                sLat, sLng, sAddr, dLat, dLng, dAddr, type
        );

        Subroute managed;
        if (existing.isPresent()) {
            managed = existing.get();
        } else {
            // Update values to canonical before saving
            subroute.getInici().setLatitud(Float.parseFloat(sLat));
            subroute.getInici().setLongitud(Float.parseFloat(sLng));
            // Important: Ensure this matches what your DB expects
            subroute.getInici().setAdreça(sAddr);

            subroute.getDesti().setLatitud(Float.parseFloat(dLat));
            subroute.getDesti().setLongitud(Float.parseFloat(dLng));
            subroute.getDesti().setAdreça(dAddr);

            managed = subrouteRepository.saveAndFlush(subroute);
        }

        localCache.put(cacheKey, managed);
        return managed;
    }


    /**
     * Stores a new Route object into the PostgreSQL database.
     * This method reuses existing Subroutes to prevent unique constraint violations.
     *
     * @param route The Route object to save.
     * @return The saved Route object (with its generated ID).
     */
    @Transactional // Ensures the database operation is atomic
    public Route saveNewRoute(Route route) throws Exception {
        try {
            // Now, when saving the route, Hibernate will use the managed entities
            routeRepository.save(route);
            return route;
        }
        // ... (Error handling remains the same)
        catch (NullPointerException e)
        {
            throw new RuntimeException("Failed to save route component: Critical field (like routeID or subrouteID) was NULL. Please check entity constructors and ensure all @EmbeddedId fields are initialized.", e);
        }
        catch (DataAccessException e) {
            // Get the root cause for the most specific database error
            Throwable rootCause = e.getRootCause() != null ? e.getRootCause() : e;

            // Log the detailed error for backend debugging
            System.err.println("Database save failed for Route: " + rootCause.getMessage());

            // Re-throw a specific error that the controller can use
            throw new RuntimeException("Persistence Error: Failed to save route. Cause: " + rootCause.getMessage(), e);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            throw e;
        }
    }

    @Transactional
    public Subroute saveNewSubroute(Subroute subroute)
    {
        try
        {
            // NOTE: This method is likely incorrect as JpaRepository.save() on RouteRepository
            // is likely not defined to save a Subroute object unless Subroute extends Route,
            // which is unlikely. Assuming you meant to call subrouteRepository.save(subroute):
            // return subrouteRepository.save(subroute);
            // However, since the lookup logic is in saveNewRoute, this method might be redundant
            // and is left untouched for now, but be aware of the RouteRepository.save(Subroute) call.
            return subrouteRepository.save(subroute);
        }
        catch (NullPointerException e)
        {
            throw new RuntimeException("Failed to save route component: Critical field (like routeID or subrouteID) was NULL. Please check entity constructors and ensure all @EmbeddedId fields are initialized.", e);
        }
        catch (DataAccessException e)
        {
            // Get the root cause for the most specific database error
            Throwable rootCause = e.getRootCause() != null ? e.getRootCause() : e;

            // Log the detailed error for backend debugging
            System.err.println("Database save failed for Subroute: " + rootCause.getMessage());

            // Re-throw a specific error that the controller can use
            throw new RuntimeException("Persistence Error: Failed to save route component. Cause: " + rootCause.getMessage(), e);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            throw e;
        }

    }

    public List<String> processRoute(DirectionsLeg firstLeg)
    {
        List<String> s = new ArrayList<>();


        String tempsTotal = String.valueOf(firstLeg.duration.inSeconds);
        s.add(tempsTotal);
        String distanciaTotal = String.valueOf(firstLeg.distance.inMeters);
        s.add(distanciaTotal);
        if(firstLeg.departureTime != null)
        {
            String horaSortida = String.valueOf(firstLeg.departureTime);
            s.add(horaSortida);
        }
        else
        {
            s.add(null);
        }
        if(firstLeg.departureTime != null)
        {
            String horaArribada = String.valueOf(firstLeg.arrivalTime);
            s.add(horaArribada);
        }
        else
        {
            s.add(null);
        }
        String longitudInici = String.valueOf(firstLeg.startLocation.lng);
        s.add(longitudInici);
        String latitudInici = String.valueOf(firstLeg.startLocation.lat);
        s.add(latitudInici);
        String adreçaInici = String.valueOf(firstLeg.startAddress);
        s.add(adreçaInici);

        String longitudDesti = String.valueOf(firstLeg.endLocation.lng);
        s.add(longitudDesti);
        String latitudDesti = String.valueOf(firstLeg.endLocation.lat);
        s.add(latitudDesti);
        String adreçaDesti = String.valueOf(firstLeg.endAddress);
        s.add(adreçaDesti);
        return s;
    }

    public List<SubrouteStruct> processSubRoute(DirectionsStep[] directionsStep)
    {
        List<SubrouteStruct> sl = new ArrayList<>();
        for (DirectionsStep step : directionsStep) {
            List<String> s = new ArrayList<>();
            s.add(String.valueOf(step.duration.inSeconds));
            s.add(String.valueOf(step.distance.inMeters));
            String travelMode = String.valueOf(step.travelMode);
            if(travelMode.equals("transit"))
            {
                s.add(String.valueOf(step.transitDetails.line.vehicle.type));
            }
            else
            {
                s.add(String.valueOf(step.travelMode.name()));
            }
            s.add(String.valueOf(step.htmlInstructions));
            s.add(step.maneuver);


            s.add(String.valueOf(step.startLocation.lng));
            s.add(String.valueOf(step.startLocation.lat));

            s.add(String.valueOf(step.endLocation.lng));
            s.add(String.valueOf(step.endLocation.lat));

            s.add(String.valueOf(step.polyline.getEncodedPath()));

            SubrouteStruct srs = new SubrouteStruct();
            srs.setSubrotueInfo(s);
            if(step.steps != null)
            {
                srs.setSubSubRoutes(processSubRoute(step.steps));
            }
            else
            {
                srs.setSubSubRoutes(null);
            }
            sl.add(srs);
        }
        return sl;
    }

    public Set<String> getLines(DirectionsStep[] directionsStep)
    {
        Set<String> lsln = new HashSet<>();
        for (DirectionsStep step : directionsStep) {
            String travelMode = String.valueOf(step.travelMode);
            if(travelMode.equals("transit"))
            {
                lsln.add(String.valueOf(step.transitDetails.line.shortName));
            }
        }

        return lsln;
    }

    private String truncateCoord(String coord) {
        // Find the index of the decimal point
        int decimalIndex = coord.indexOf('.');
        if (decimalIndex == -1) {
            return coord; // Not a float string, return as is
        }

        // Truncate to a maximum of 7 decimal places
        int maxIndex = decimalIndex + 8;
        if (coord.length() > maxIndex) {
            return coord.substring(0, maxIndex);
        }
        return coord;
    }

    /**
     * Helper to enforce consistent addressing for unique constraint.
     * Uses coordinates if the address is null or empty (like for walking steps).
     */
    private String getCanonicalAddress(String lng, String lat, String addressFromSubroute) {
        if (addressFromSubroute == null || addressFromSubroute.trim().isEmpty() || addressFromSubroute.equals("Not Used")) {
            // Use truncated coordinates as the canonical address string
            return "COORD:" + truncateCoord(lat) + "|" + truncateCoord(lng);
        }
        return addressFromSubroute;
    }

    public List<LatLng> findReport(DirectionsStep directionsStep)
    {
        return directionsStep.polyline.decodePath();
    }

    public List<Route> getRoutesByID(List<Long> strings)
    {
        return routeRepository.findAllById(strings);
    }

    public Optional<Route> findExistingRoute(Route route) {
        return routeRepository.findByUniqueAttributes(
                Float.toString(route.getInici().getLongitud()),
                Float.toString(route.getInici().getLatitud()),
                route.getInici().getAdreça(),
                Float.toString(route.getDesti().getLongitud()),
                Float.toString(route.getDesti().getLatitud()),
                route.getDesti().getAdreça(),
                route.getCanonicalModes() // Make sure you have a getter for this!
        );
    }

}