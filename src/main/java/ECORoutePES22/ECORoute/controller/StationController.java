package ECORoutePES22.ECORoute.controller;

import ECORoutePES22.ECORoute.model.Localitzacio;
import ECORoutePES22.ECORoute.model.Reports.Report;
import ECORoutePES22.ECORoute.model.TMBService.BusStop;
import ECORoutePES22.ECORoute.model.TMBService.Station;
import ECORoutePES22.ECORoute.service.ReportService;
import ECORoutePES22.ECORoute.service.StationService;
import ECORoutePES22.ECORoute.model.TMBService.IBusResponse.IBusInfo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
public class StationController {

    private final StationService stationService;
    private final ReportService reportService;

    public StationController(StationService stationService, ReportService reportService) {
        this.stationService = stationService;
        this.reportService = reportService;
    }

    @PostMapping("/metro/update")
    public ResponseEntity<String> triggerUpdate() {
        stationService.updateStations();
        return ResponseEntity.ok("Station update triggered.");
    }

    @GetMapping("/metro/find")
    public ResponseEntity<List<Station>> stationFind(
            @RequestParam int radius,
            @RequestParam String longitud,
            @RequestParam String latitud)
    {
        Localitzacio loc = new Localitzacio(longitud, latitud, null);
        List<Long> stationIds = stationService.getStationIdInRadius(radius, loc);
        List<Station> stations = stationService.getStationsFromList(stationIds);
        return ResponseEntity.ok(stations);
        //return ResponseEntity.ok(stationIds);
    }

    @GetMapping("/metro/search")
    public ResponseEntity<?> StationSearch(
            @RequestParam String name)
    {
        List<Station> stations = stationService.getMatchingStation(name);
        return ResponseEntity.ok(stations);
    }

    @GetMapping("/metro/{id}/reports")
    public ResponseEntity<List<Report>> getStationReports(@PathVariable Long id) {
        List<Report> reports = reportService.getReportByMetroStationId(id);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/bus/{stopId}/arrivals")
    public ResponseEntity<?> getBusArrivals(@PathVariable String stopId) {
        List<IBusInfo> arrivals = stationService.getBusArrivals(stopId);
        
        if (arrivals.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        
        return ResponseEntity.ok(arrivals);
    }


    @PostMapping("/bus/update")
    public ResponseEntity<String> triggerBusUpdate() {
        stationService.updateBusStops();
        return ResponseEntity.ok("Bus stops update triggered.");
    }


    @GetMapping("/bus/find")
    public ResponseEntity<?> busFind(
            @RequestParam int radius,
            @RequestParam String longitud,
            @RequestParam String latitud)
    {
        Localitzacio loc = new Localitzacio(longitud, latitud, null);
        List<Long> busIds = stationService.getSBusStopsIdInRadius(radius, loc);
        List<BusStop> busStops = stationService.getBusStopsFromList(busIds);
        return ResponseEntity.ok(busStops);
    }

    @GetMapping("/bus/search")
    public ResponseEntity<?> BusSearch(
            @RequestParam String name)
    {
        List<BusStop> busIds = stationService.getMatchingBusStops(name);
        return ResponseEntity.ok(busIds);
    }

    @GetMapping("/bus/{id}/reports")
    public ResponseEntity<List<Report>> getBusStopsReports(@PathVariable Long id) {
        List<Report> reports = reportService.getReportByBusId(id);
        return ResponseEntity.ok(reports);
    }

}
