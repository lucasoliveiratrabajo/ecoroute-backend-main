package ECORoutePES22.ECORoute.service;

import ECORoutePES22.ECORoute.ExceptionHandler.exception.NotFoundException;
import ECORoutePES22.ECORoute.ExceptionHandler.exception.UnauthorisedException;
import ECORoutePES22.ECORoute.Utils.DistanceCalculator;
import ECORoutePES22.ECORoute.Utils.JwtUtil;
import ECORoutePES22.ECORoute.model.Localitzacio;
import ECORoutePES22.ECORoute.model.Reports.*;
import ECORoutePES22.ECORoute.model.Reports.dto.CommentDTO;
import ECORoutePES22.ECORoute.model.Reports.dto.ReportDTO;
import ECORoutePES22.ECORoute.model.Reports.response.ResponseReportInfo;
import ECORoutePES22.ECORoute.model.Reports.tags.ReportTag;
import ECORoutePES22.ECORoute.model.Reports.tags.TransportTag;
import ECORoutePES22.ECORoute.model.Reports.votes.VoteId;
import ECORoutePES22.ECORoute.model.TMBService.BusStop;
import ECORoutePES22.ECORoute.model.TMBService.Station;
import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.repository.Reports.*;
import com.google.maps.model.DirectionsStep;
import com.google.maps.model.LatLng;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;


@Service
public class ReportService {
    private final ReportRepository reportRepository;
    private final ReportClusterRepository reportClusterRepository;
    private final ReportCommentsRepository reportCommentsRepository;
    private final ReportInfoRepository reportInfoRepository;
    private final ReportTransportRepository reportTransportRepository;
    private final UserService userService;
    private final ReportVoteRepository reportVoteRepository;

    private static DistanceCalculator distanceCalculator;
    private final StationService stationService;

    private final RouteService routeService;

    private final JwtUtil jwtUtil;

    @Value("${jwt.reportRadiusDetection}")
    private int reportRadiusDetection;

    @Autowired
    public ReportService(
            ReportRepository reportRepository,
            ReportClusterRepository reportClusterRepository,
            ReportCommentsRepository reportCommentsRepository,
            ReportInfoRepository reportInfoRepository,
            UserService userService,
            StationService stationService,
            ReportTransportRepository reportTransportRepository,
            ReportVoteRepository reportVoteRepository,
            RouteService routeService,
            JwtUtil jwtUtil)
    {
        this.reportRepository = reportRepository;
        this.reportClusterRepository = reportClusterRepository;
        this.reportCommentsRepository = reportCommentsRepository;
        this.reportInfoRepository = reportInfoRepository;
        this.userService = userService;
        this.stationService = stationService;
        this.reportTransportRepository = reportTransportRepository;
        this.reportVoteRepository = reportVoteRepository;
        this.routeService = routeService;
        this.jwtUtil = jwtUtil;
    }

    // ---------------------------- INDIVIDUAL REPORTS --------------------------- //
    /* We have temporary disabled some report services

    public List<Report> getReportsByAuthor(String author) {
       return reportRepository.findByEmail(author);
    }


    public ResponseEntity<?> updateReportById(Long id, Report report) {
        return ResponseEntity.ok("tbd");
    }

    public ResponseEntity<?> existsReportById(Long id) {
        if (reportRepository.existsById(id)) {
            return ResponseEntity.ok().build();
        }
        else return ResponseEntity.notFound().build();
    }

    public ResponseEntity<?> upvoteReport(Long id) {
        Report rep = getReportById(id);
        return ResponseEntity.ok().build();
    }

     */

    //create report
    //1. check existing nearby clusters (30 meters), use getReportClustersRadius
    //2. check for predominant tags on clusters
    //3. check nearby transport (separated function transport tags should be sent from frontend) TBD
    //4. if no clusters create new cluster and asign the location.
    //5. create report and report info, it should auto link the key
    public ResponseEntity<?> createNewReport(HttpServletRequest request, ReportDTO reportDto) {
        //user validation -> en principi esta fet just a baix d'aquesta linia -Joel
        User user = extractUserAndValidateToken(request);

        Report report = new Report();
        report.setAuthor(user);
        report.setTitle(reportDto.getTitle());
        report.setReport_tag(reportDto.getReportTag());
        report.setTransport_tag(reportDto.getTransportTag());
        report.setLocalitzacio(reportDto.getLocalitzacio());

        //creating expanded info
        ReportInfo reportInfo = new ReportInfo();
        reportInfo.setInformation(reportDto.getInformation());

        // L'if d'aqui a sota en principi ja no cal per la validacio del user

        /* if (!userService.existsByEmail(report.getAuthor().getEmail())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User with email does not exist");
        } */

        //get nearby clusters
        ResponseEntity<List<ReportCluster>> responseClusters = getReportClustersRadius(reportRadiusDetection, report.getLocalitzacio());
        List<ReportCluster> clusters = responseClusters.getBody();
        //create new a cluster per tag? or multiple tags in one cluster?
        //second option, multi tag with dominant tag
        Report finalReport = report;
        if (clusters == null || clusters.isEmpty()) { //create cluster
            ReportCluster reportCluster = new ReportCluster(report.getLocalitzacio());
            createReportCluster(reportCluster);
            finalReport.setCluster(reportCluster);
        }
        else { //asign cluster
            //closest case
            ReportCluster closestCluster = null;
            double minDistance = Double.MAX_VALUE;

            //tag case
            ReportCluster bestCluster = null;
            ReportCluster maxTagCluster = null;
            long maxTagCount = -1;

            TransportTag tagTarget = report.getTransport_tag();

            for (ReportCluster cluster : clusters) {
                //proces distance
                double distance = distanceCalculator.calculateMeters(report.getLocalitzacio(), cluster.getLocalitzacio());
                if (distance < minDistance) {
                    minDistance = distance;
                    closestCluster = cluster;
                }

                //proces tag
                Map<TransportTag, Long> tagCount = cluster.getTransportTagCounts();
                if (tagCount != null && tagCount.containsKey(tagTarget)) {
                    long count = tagCount.get(tagTarget);
                    if (count > maxTagCount) {
                        maxTagCluster = cluster;
                        maxTagCount = count;
                    }
                }
            }
            if (maxTagCluster != null) {
                bestCluster = maxTagCluster;
            }
            else bestCluster = closestCluster;

            finalReport.setCluster(bestCluster);
        }
        // reportRepository.save(finalReport);
        finalReport.setInfo(createReportInfo(reportInfo, finalReport));
        if (finalReport.getTransport_tag().equals(TransportTag.valueOf("Metro"))) {
            setNearestStation(finalReport);
        }
        else if (finalReport.getTransport_tag().equals(TransportTag.valueOf("Bus"))) {
            setNearestBusStop(finalReport);
        }
        reportRepository.save(finalReport);
        user.addReport(finalReport);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Transactional
    public List<Report> getAllReports() {
        return reportRepository.findAll();
    }

    @Transactional
    public Report getReportById(Long id) {
        return reportRepository.findById(id).orElseThrow(() -> new NotFoundException("Report not found with id: " + id));
    }

    @Transactional
    public List<Report> getReportsByAuthor(String author) {
        User user = userService.findByEmail(author);
        return reportRepository.findByAuthor(user);
    }

    //if none set to null
    //im planning to modify this class to make the user choose the nearest one for themselves instead
    private void setNearestStation(Report report) {
        Station station = stationService.getClosestStationInRadius(report.getLocalitzacio().getLatitud(), report.getLocalitzacio().getLongitud(), reportRadiusDetection);
        ReportTransport reportTransport = new ReportTransport();
        reportTransport.setStation(station);
        reportTransport.setReport(report);
        //not using this if will crash it
        if (station != null) report.setTransport(reportTransport);
    }

    private void setNearestBusStop(Report report) {
        BusStop busStop = stationService.getClosestBusStopInRadius(report.getLocalitzacio().getLatitud(), report.getLocalitzacio().getLongitud(), reportRadiusDetection);
        ReportTransport reportTransport = new ReportTransport();
        reportTransport.setBusStop(busStop);
        reportTransport.setReport(report);
        if (busStop != null) report.setTransport(reportTransport);
    }

    public ResponseEntity<?> deleteReportByIdAdmin(Long id) {
        Optional<Report> r = reportRepository.findById(id);
        if (r.isPresent()) {
            r.get().getAuthor().removeReport(r.get());
            reportRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @Transactional
    public ResponseEntity<?> deleteReportById(HttpServletRequest request, Long id) {
        //check if report exists
        Report report = getReportById(id);

        String token = jwtUtil.extractToken(request);
        User user = extractUserAndValidateToken(request);
        //check if user is report owner and delete
        if (report.getAuthor().getEmail().equals(jwtUtil.extractEmail(token))) {
            reportRepository.deleteById(id);
            //check if cluster is present
            Long clusterId = report.getClusterId();
            if (clusterId != null) {
                //check if list of existing report by cluster id is null
                //if null delete cluster id
                Long remainingReports = reportRepository.countByCluster_id(clusterId);
                if (remainingReports == 0) {
                    reportClusterRepository.deleteById(clusterId);
                }
            }
            return ResponseEntity.ok().build();
        }
        else  {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User not author of report");
        }

    }

    public List<Report> getAll() {
        return reportRepository.findAll();
    }

    public void upvoteByEmail(String email) {

    }

    // ---------------------------- REPORT INFO --------------------------- //

    public ReportInfo createReportInfo(ReportInfo reportInfo, Report report) {
        ReportInfo finalReportInfo = reportInfo;
        finalReportInfo.setReport(report);
        // reportInfoRepository.save(finalReportInfo);
        // return ResponseEntity.ok().build();
        return finalReportInfo;
    }

    public ResponseReportInfo getReportInfoById(Long id) {
        ReportInfo reportInfo = reportInfoRepository.findById(id).orElseThrow(() -> new NotFoundException("Report not found with id: " + id));
        Report report = reportRepository.findById(id).orElseThrow(() -> new NotFoundException("Report not found with id: " + id));
        ResponseReportInfo responseReportInfo = new ResponseReportInfo(report, reportInfo);
        return responseReportInfo;
    }

    public ReportTransport getReportTransportByReportId (Long id) {
        return reportTransportRepository.findById(id).orElseThrow(() -> new NotFoundException("Report not found with id: " + id));
    }

    // ---------------------------- REPORT CLUSTER --------------------------- //

    //return empty list if nothing
    @Transactional
    public List<ReportCluster> getAllReportsClusters() {
        return reportClusterRepository.findAll();
    }

    public ResponseEntity<?> createReportCluster(ReportCluster reportCluster) {
        return ResponseEntity.ok(reportClusterRepository.save(reportCluster));
    }

    public ResponseEntity<?> deleteReportCluster(Long id) {
        if (reportClusterRepository.existsById(id)) {
            reportClusterRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Report not found with id: " + id);
    }

    //1. get all cluster on a radius
    //2. findByClusterIds on all reports, for the sake of optimisation, just one call with multiple clusterIds
    //3. Loop through all the reports returned and build the return body using the transient thingy
    @Transactional(readOnly = true)
    public ResponseEntity<List<ReportCluster>> getReportClustersRadius(int radiusM, Localitzacio center) {
        // Convert String inputs from Localitzacio to Double for the query
        double centerLat = center.getLatitud();
        double centerLon = center.getLongitud();
        //gets all clusterIds in a radius
        List<Long> clusterIds = reportClusterRepository.findClusterIdsInRadius(centerLat, centerLon, (double) radiusM);

        if (clusterIds.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }

        //building return body
        List<Report> allReports = reportRepository.findByCluster_IdIn(clusterIds);
        List<ReportCluster> clusters = reportClusterRepository.findAllById(clusterIds);
        Map<Long, List<Report>> reportsByClusterId = allReports.stream() //creates Map<Long (Cluster ID), List<Report>>
                .collect(Collectors.groupingBy(Report::getClusterId));
        for (ReportCluster cluster : clusters) {
            //get list of report by clusterId or empty default
            List<Report> associatedReports = reportsByClusterId.getOrDefault(
                    cluster.getId(),
                    Collections.emptyList());
            cluster.setReports(associatedReports);

            Map<ReportTag, Long> repcounts = associatedReports.stream()
                    .collect(Collectors.groupingBy(
                            Report::getReport_tag,
                            Collectors.counting()));
            cluster.setReportTagCounts(repcounts);

            Map<TransportTag, Long> transcounts = associatedReports.stream()
                    .collect(Collectors.groupingBy(
                            Report::getTransport_tag,
                            Collectors.counting()));
            cluster.setTransportTagCounts(transcounts);
        }
        return ResponseEntity.ok(clusters);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<List<Report>> getIndividualReportsRadius(int radiusM, Localitzacio center) {
        double centerLat = center.getLatitud();
        double centerLon = center.getLongitud();
        List<Report> reports = reportRepository.findReportsInRadius(centerLat, centerLon, (double) radiusM);
        //building return body
        for (Report report : reports) {
            ReportInfo reportInfo = reportInfoRepository.findById(report.getId()).orElse(null);
            reportInfo.setReport(report);
        }
        return ResponseEntity.ok(reports);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<List<ReportCluster>> getReportClustersRadiusQuick(int radiusM, Localitzacio center) {
        // Convert String inputs from Localitzacio to Double for the query
        double centerLat = center.getLatitud();
        double centerLon = center.getLongitud();
        //gets all clusterIds in a radius
        List<Long> clusterIds = reportClusterRepository.findClusterIdsInRadiusQuick(centerLat, centerLon, (double) radiusM);

        if (clusterIds.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }

        //building return body
        List<Report> allReports = reportRepository.findByCluster_IdIn(clusterIds);
        List<ReportCluster> clusters = reportClusterRepository.findAllById(clusterIds);
        Map<Long, List<Report>> reportsByClusterId = allReports.stream() //creates Map<Long (Cluster ID), List<Report>>
                .collect(Collectors.groupingBy(Report::getClusterId));
        for (ReportCluster cluster : clusters) {
            //get list of report by clusterId or empty default
            List<Report> associatedReports = reportsByClusterId.getOrDefault(
                    cluster.getId(),
                    Collections.emptyList());
            cluster.setReports(associatedReports);

            Map<ReportTag, Long> repcounts = associatedReports.stream()
                    .collect(Collectors.groupingBy(
                            Report::getReport_tag,
                            Collectors.counting()));
            cluster.setReportTagCounts(repcounts);

            Map<TransportTag, Long> transcounts = associatedReports.stream()
                    .collect(Collectors.groupingBy(
                            Report::getTransport_tag,
                            Collectors.counting()));
            cluster.setTransportTagCounts(transcounts);
        }
        return ResponseEntity.ok(clusters);
    }

    public List<ReportCluster> findClustersAlongStep(DirectionsStep step, double radiusMeters, String transportType) {
        // 1. Decode the step's polyline into a list of LatLng points
        // Assuming routeService.findReport(directionsStep) correctly decodes the polyline
        List<LatLng> points = routeService.findReport(step);

        if (points == null || points.size() < 2) {
            // A LineString requires at least two points
            return Collections.emptyList();
        }

        // 2. CRITICAL: Convert List<LatLng> into WKT LineString format: "LON LAT, LON LAT, ..."
        // PostGIS SRID 4326 expects Longitude (X) first, then Latitude (Y).
        String polylineWkt = points.stream()
                .map(p -> p.lng + " " + p.lat) // Longitude first!
                .collect(Collectors.joining(", "));

        // 3. Call the single, batch query in the repository
        List<Long> clusterIds = reportClusterRepository.findClusterIdsAlongRoute(polylineWkt, radiusMeters, transportType);

        // 4. Fetch the full cluster objects using findAllById (highly efficient batch fetch)
        if (clusterIds.isEmpty()) {
            return Collections.emptyList();
        }

        //building return body
        List<Report> allReports = reportRepository.findByCluster_IdIn(clusterIds);
        List<ReportCluster> clusters = reportClusterRepository.findAllById(clusterIds);
        Map<Long, List<Report>> reportsByClusterId = allReports.stream() //creates Map<Long (Cluster ID), List<Report>>
                .collect(Collectors.groupingBy(Report::getClusterId));
        for (ReportCluster cluster : clusters) {
            //get list of report by clusterId or empty default
            List<Report> associatedReports = reportsByClusterId.getOrDefault(
                    cluster.getId(),
                    Collections.emptyList());
            cluster.setReports(associatedReports);

            Map<ReportTag, Long> repcounts = associatedReports.stream()
                    .collect(Collectors.groupingBy(
                            Report::getReport_tag,
                            Collectors.counting()));
            cluster.setReportTagCounts(repcounts);

            Map<TransportTag, Long> transcounts = associatedReports.stream()
                    .collect(Collectors.groupingBy(
                            Report::getTransport_tag,
                            Collectors.counting()));
            cluster.setTransportTagCounts(transcounts);
        }
        return clusters;
    }


    // ---------------------------- REPORT COMMENTS --------------------------- //
    @Transactional
    public ResponseEntity<ReportComments> createReportComment(HttpServletRequest request, Long id, CommentDTO commentDTO) {
        User user = extractUserAndValidateToken(request);
        Report report = getReportById(id);
        String comment = commentDTO.getComment();

        ReportComments finalReportComments = new ReportComments();
        finalReportComments.setComment(comment);
        finalReportComments.setAuthor(user);
        finalReportComments.setReport(report);
        reportCommentsRepository.save(finalReportComments);
        report.addComment(finalReportComments); //pretty sure these are
        user.addReportComment(finalReportComments);
        return ResponseEntity.status(HttpStatus.CREATED).body(finalReportComments);
    }

    @Transactional(readOnly = true)
    public List<ReportComments> getReportCommentsByReportId(Long id) {
        if (!reportRepository.existsById(id)) {
            return Collections.emptyList();
        }

        return reportCommentsRepository.findByReportIdWithAuthor(id);
    }

    public ResponseEntity<?> deleteCommentById(HttpServletRequest request, Long id) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        if (!userService.existsByEmail(jwtUtil.extractEmail(token))) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        Optional<ReportComments> rc = reportCommentsRepository.findById(id);
        if (rc.isPresent()) {
            rc.get().getReport().removeComment(rc.get());
            rc.get().getAuthor().removeReportComment(rc.get());
            reportCommentsRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }


    // ------------------------- REPORT VOTES ---------------------------------

    public Integer getVotesByReportId(Long id) {
        return reportVoteRepository.getScoreByReportId(id);
    }

    public ResponseEntity<?> addVotesByReportId(HttpServletRequest request, Long id, Integer score) {
        //check if report exists
        if(!reportRepository.existsById(id)) return ResponseEntity.notFound().build();

        //validate token
        User user = extractUserAndValidateToken(request);

        //check if user already voted
        VoteId voteId = new VoteId(id, user.getEmail());
        ReportVote existingVote = reportVoteRepository.findById(voteId).orElse(null);

        //creating new vote
        if (existingVote == null) {
            ReportVote newVote = new ReportVote(id, user.getEmail(), score);
            reportVoteRepository.save(newVote);
            return ResponseEntity.status(HttpStatus.CREATED).body(getVotesByReportId(id));
        }
        //already existing vote with same value
        else if (existingVote.getValue().equals(score)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("User has already voted for report with id: " + id + " with value: " + score);
        }
        //already exaisting with different value
        else {
            existingVote.setValue(score);
            reportVoteRepository.save(existingVote);
            return ResponseEntity.status(HttpStatus.CREATED).body(getVotesByReportId(id));
        }
    }

    public ResponseEntity<?> deleteVotesByReportId(HttpServletRequest request, Long id) {
        if(!reportRepository.existsById(id)) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Report with id: " + id + " not found");
        //extract
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        //validate token
        User user = userService.findByEmail(jwtUtil.extractEmail(token));
        if (!jwtUtil.validateToken(token, user)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Expired token");
        }

        //check if user already voted
        VoteId voteId = new VoteId(id, user.getEmail());
        ReportVote existingVote = reportVoteRepository.findById(voteId).orElse(null);

        if (existingVote == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User has not voted this report yet");
        }
        else {
            reportVoteRepository.delete(existingVote);
            return ResponseEntity.status(HttpStatus.OK).body("Vote cleared successfully");
        }
    }

    // ------------------------ STATIONS ------------------------------

    public List<Report> getReportByMetroStationId(Long id) {
        List<ReportTransport> stations = reportTransportRepository.findByStationId(id);
        List<Report> reports = new ArrayList<>();

        for (ReportTransport rt : stations) {
            Report report = getReportById(rt.getId());
            reports.add(report);
        }
        return reports;
    }

    public List<Report> getReportByBusId(Long id) {
        List<ReportTransport> bus = reportTransportRepository.findByBusStopId(id);
        List<Report> reports = new ArrayList<>();

        for (ReportTransport rt : bus) {
            Report report = getReportById(rt.getId());
            reports.add(report);
        }
        return reports;
    }


    //------------------------ UTILS CLASS --------------------------- (Need to decouple as another service)
    public User extractUserAndValidateToken(HttpServletRequest request) {
        String token = jwtUtil.extractToken(request);
        //extract token
        if (token.isBlank()) {
            throw new UnauthorisedException("User token required");
        }
        //validate token
        User user = userService.findByEmail(jwtUtil.extractEmail(token));
        if (!jwtUtil.validateToken(token, user)) {
            throw new UnauthorisedException("Token Expired");
        }
        return user;
    }
}
