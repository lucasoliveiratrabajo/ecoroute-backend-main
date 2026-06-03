package ECORoutePES22.ECORoute;

import ECORoutePES22.ECORoute.service.GoogleMapsService;
import ECORoutePES22.ECORoute.service.RouteService;
import ECORoutePES22.ECORoute.repository.route.RouteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class RouteTest {

    @Autowired
    private GoogleMapsService googleMapsService;

    @Autowired
    private RouteService routeService;

    @Autowired
    private RouteRepository routeRepository;

    /*
    @Test
    public void testRouteGet() throws Exception
    {
        GoogleMapsResultStruct gmrs = new GoogleMapsResultStruct();
        gmrs.setMetro(googleMapsService.computeRouteMetro("Facultat d'informatica de Barcelona, UPC, Barcelona", "Plaça Catalunya, Barcelona"));

        assertNotNull(gmrs.getMetro());
        assertTrue(gmrs.getMetro().routes.length > 0);
        assertNull(gmrs.getBus());
        assertNull(gmrs.getBicycling());
        assertNull(gmrs.getWalking());

    }

    /*
    @Test
    public void testRouteSet() throws Exception
    {
        GoogleMapsResultStruct gmrs = new GoogleMapsResultStruct();
        gmrs.setMetro(googleMapsService.computeRouteMetro("Hospital Clinic, Barcelona", "Can Boixeres, Esplugues"));


        List<SubrouteStruct> sl = routeService.processSubRoute(gmrs.getMetro().routes[0].legs[0].steps);
        Set<String> lsln = routeService.getLines(gmrs.getMetro().routes[0].legs[0].steps);
        Route route = new Route(routeService.processRoute(gmrs.getMetro().routes[0].legs[0]), sl, lsln);
        Route savedRoute = null;
        savedRoute = assertDoesNotThrow(() -> {
            return routeService.saveNewRoute(route);
        });

        assertNotNull(savedRoute, "The saved route object should not be null.");
        assertNotNull(savedRoute.getId(), "The saved route must have a generated ID.");
        //assertEquals(Integer.valueOf(60), savedRoute.getTempsTotal(), "Total time should be correctly set.");
        assertTrue(savedRoute.getTipusTransport().contains("SUBWAY"));

        GoogleMapsResultStruct gmrs3 = new GoogleMapsResultStruct();
        gmrs3.setMetro(googleMapsService.computeRouteMetro("Hospital Clinic, Barcelona", "Plaça del sol nº 3, Esplugues del llobregat"));
        List<SubrouteStruct> sl3 = routeService.processSubRoute(gmrs3.getMetro().routes[0].legs[0].steps);
        Set<String> lsln3 = routeService.getLines(gmrs3.getMetro().routes[0].legs[0].steps);
        Route route3 = new Route(routeService.processRoute(gmrs3.getMetro().routes[0].legs[0]), sl3, lsln3);
        Route savedRoute3 = null;

        savedRoute3 = assertDoesNotThrow(() -> {
            return routeService.saveNewRoute(route3);
        });
        assertNotNull(savedRoute3, "The saved route object should not be null.");
        assertNotNull(savedRoute3.getId(), "The saved route must have a generated ID.");
        //assertEquals(Integer.valueOf(60), savedRoute2.getTempsTotal(), "Total time should be correctly set.");
        assertTrue(savedRoute3.getTipusTransport().contains("SUBWAY"));

        GoogleMapsResultStruct gmrs2 = new GoogleMapsResultStruct();
        gmrs2.setMetro(googleMapsService.computeRouteMetro("Hospital Clinic, Barcelona", "Can Boixeres, Esplugues"));


        List<SubrouteStruct> sl2 = routeService.processSubRoute(gmrs.getMetro().routes[0].legs[0].steps);
        Set<String> lsln2 = routeService.getLines(gmrs.getMetro().routes[0].legs[0].steps);
        Route route2 = new Route(routeService.processRoute(gmrs2.getMetro().routes[0].legs[0]), sl2, lsln2);

        routeRepository.flush();

        assertThrows(Exception.class, () -> {
            routeService.saveNewRoute(route2);
        });

    }
     */
}
