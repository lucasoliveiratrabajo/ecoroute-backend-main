package ECORoutePES22.ECORoute.service;

import ECORoutePES22.ECORoute.model.Localitzacio;
import ECORoutePES22.ECORoute.model.TMBService.BusStop;
import ECORoutePES22.ECORoute.model.TMBService.Station;
import ECORoutePES22.ECORoute.model.TMBService.TmbGeoResponse;
import ECORoutePES22.ECORoute.model.TMBService.BusGeoResponse;
import ECORoutePES22.ECORoute.repository.TMB.BusStopRepository;
import ECORoutePES22.ECORoute.repository.TMB.StationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import ECORoutePES22.ECORoute.model.TMBService.IBusResponse;
import ECORoutePES22.ECORoute.model.TMBService.IBusResponse.IBusInfo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Collections;

@Service
public class StationService {

    private final StationRepository stationRepository;
    private final BusStopRepository busStopRepository;

    private final RestTemplate restTemplate;

    @Autowired
    public StationService(
            StationRepository stationRepository,
            BusStopRepository busStopRepository,
            RestTemplateBuilder restTemplateBuilder
    )
    {
        this.stationRepository = stationRepository;
        this.busStopRepository = busStopRepository;
        this.restTemplate = restTemplateBuilder.build();
    }

    //change this into application.properties
    private final String app_id = "6f6e4c40";
    private final String app_key = "9cc891e05a33542f7c248a700576235b";

    private final String METRO_API_URL = "https://api.tmb.cat/v1/transit/estacions?app_id=" + app_id + "&app_key=" + app_key;
    private final String BUS_API_URL = "https://api.tmb.cat/v1/transit/parades?app_id=" + app_id + "&app_key=" + app_key;
    private final String TMB_API_URL = "https://api.tmb.cat/v1/ibus/stops/{stopId}?app_id=" + app_id + "&app_key=" + app_key;

    // ---  Metro  ---
    @Transactional
    public void updateStations() {
        TmbGeoResponse response = restTemplate.getForObject(METRO_API_URL, TmbGeoResponse.class);

        if (response == null || response.getFeatures() == null) {
            System.out.println("No Metro data received.");
            return;
        }

        for (TmbGeoResponse.Feature feature : response.getFeatures()) {
            TmbGeoResponse.Properties props = feature.getProperties();
            TmbGeoResponse.Geometry geo = feature.getGeometry();

            if (props == null || props.getIdEstacio() == null) continue;

            Station station = stationRepository.findByStationId(props.getIdEstacio())
                    .orElse(new Station());

            station.setStationId(props.getIdEstacio());
            station.setName(props.getNomEstacio());
            station.setPictoUrl(props.getPicto());
            station.setLastUpdated(LocalDateTime.now());

            if (geo != null && geo.getCoordinates() != null && geo.getCoordinates().size() >= 2) {
                station.setLongitude(geo.getCoordinates().get(0));
                station.setLatitude(geo.getCoordinates().get(1));
            }

            stationRepository.save(station);
        }
        System.out.println("Metro stations updated successfully!");
    }

    @Transactional
    public List<Long> getStationIdInRadius(int radiusM, Localitzacio center) {
        double centerLat = center.getLatitud();
        double centerLon = center.getLongitud();
        List<Long> stationIds = stationRepository.findStationIdsInRadius(centerLat, centerLon, (double) radiusM);
        return stationIds;
    }

    public List<Station> getStationsFromList (List<Long> stationIds) {
        return stationRepository.findAllById(stationIds);
    }

    public Station getClosestStationInRadius(double latitude, double longitude, int radiusM) {
        return stationRepository.findClosestStationInRadius(latitude, longitude, radiusM).orElse(null);
    }

    @Transactional
    public List<Station> getMatchingStation(String name) {
        return stationRepository.findTop50ByNameContainingIgnoreCase(name);
    }


    // ---  Bus  ---
    public List<IBusInfo> getBusArrivals(String stopId) {
        try {
            // Check if stopId is valid
            if (stopId == null || stopId.isEmpty()) {
                return Collections.emptyList();
            }

            // Construct the URL
            String url = TMB_API_URL
                    .replace("{stopId}", stopId);
                   // .replace("{appId}", app_id)
                   // .replace("{appKey}", app_key);

            // Make the request
            IBusResponse response = restTemplate.getForObject(url, IBusResponse.class);

            if (response != null && response.getData() != null) {
                return response.getData().getIbus();
            }
        } catch (Exception e) {
            System.err.println("Error fetching iBus data: " + e.getMessage());
            // Optionally rethrow or handle specific exceptions
        }
        return Collections.emptyList();
    }

    @Transactional
    public void updateBusStops() {
        BusGeoResponse response = restTemplate.getForObject(BUS_API_URL, BusGeoResponse.class);

        if (response == null || response.getFeatures() == null) {
            System.out.println("No Bus data received.");
            return;
        }

        for (BusGeoResponse.BusFeature feature : response.getFeatures()) {
            BusGeoResponse.BusProperties props = feature.getProperties();
            BusGeoResponse.Geometry geo = feature.getGeometry();

            if (props == null || props.getIdParada() == null) continue;

            BusStop busStop = busStopRepository.findByStopId(props.getIdParada())
                    .orElse(new BusStop());

            busStop.setStopId(props.getIdParada());
            busStop.setName(props.getNomParada());
            busStop.setAddress(props.getAdreca());
            busStop.setLastUpdated(LocalDateTime.now());

            if (geo != null && geo.getCoordinates() != null && geo.getCoordinates().size() >= 2) {
                busStop.setLongitude(geo.getCoordinates().get(0));
                busStop.setLatitude(geo.getCoordinates().get(1));
            }

            busStopRepository.save(busStop);
        }
        System.out.println("Bus stops updated successfully!");
    }

    @Transactional
    public List<Long> getSBusStopsIdInRadius(int radiusM, Localitzacio center) {
        double centerLat = center.getLatitud();
        double centerLon = center.getLongitud();
        List<Long> stopIds = busStopRepository.findStopIdsInRadius(centerLat, centerLon, (double) radiusM);
        return stopIds;
    }

    public List<BusStop> getBusStopsFromList (List<Long> busStopIds) {
        return busStopRepository.findAllById(busStopIds);
    }

    public BusStop getClosestBusStopInRadius(double latitude, double longitude, int radiusM) {
        return busStopRepository.findClosestBusStopInRadius(latitude, longitude, radiusM).orElse(null);
    }

    @Transactional
    public List<BusStop> getMatchingBusStops(String name) {
        return busStopRepository.findTop50ByNameContainingIgnoreCase(name);
    }
}
