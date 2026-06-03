package ECORoutePES22.ECORoute.controller;

import ECORoutePES22.ECORoute.model.Localitzacio;
import ECORoutePES22.ECORoute.model.Reports.*;
import ECORoutePES22.ECORoute.model.Reports.dto.CommentDTO;
import ECORoutePES22.ECORoute.model.Reports.dto.ReportDTO;
import ECORoutePES22.ECORoute.model.Reports.tags.ReportTag;
import ECORoutePES22.ECORoute.model.Reports.tags.TransportTag;
import ECORoutePES22.ECORoute.model.User;

import ECORoutePES22.ECORoute.service.UserService;
import io.swagger.v3.oas.annotations.Parameter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import ECORoutePES22.ECORoute.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.sql.Time;
import java.util.*;


@RestController
@RequestMapping("/api/report-test")
@Tag(name = "Report Test Controller", description = "Endpoints for testing report system for front end.")
public class ReportTestController {
    @Autowired
    ReportService reportService;

    @Autowired
    UserService userService;


    // ---------------------------- INDIVIDUAL REPORTS --------------------------- //



    @Operation(
            summary = "TEMPORTAL Register new report.",
            description = "DOES NOT REGISTER NEW REPORT." +
                    "Temporal endpoint, will check users and parameters, but it wont create report, just for testing." +
                    "Author (email), title, description, transport_tag, report_tag and localisation is required."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Register Successful"),
            @ApiResponse(responseCode = "404", description = "User with email does not exists."),
            @ApiResponse(responseCode = "403", description = "No token, forbidden."),
            @ApiResponse(responseCode = "400", description = "Bad Request, input format or parameter is wrong."),
            @ApiResponse(responseCode = "500", description = "Might be caused by non-compatible tag, please check for available tags.")
    })
    @PostMapping("/new")
    public ResponseEntity<?> createNewReportTest(@RequestBody ReportDTO reportDto) {
        // Create using DTO
        //initialise report
        Report newReport = new Report();
        newReport.setAuthor(userService.findByEmail(reportDto.getAuthor()));
        newReport.setTitle(reportDto.getTitle());
        newReport.setReport_tag(reportDto.getReportTag());
        newReport.setTransport_tag(reportDto.getTransportTag());
        newReport.setLocalitzacio(reportDto.getLocalitzacio());
        //temporal user check
        if (!userService.existsByEmail(newReport.getAuthor().getEmail())) {
            return ResponseEntity.notFound().build();
        }
        //save report
        //reportService.createNewReport(newReport, );
        //initialise report info
        ReportInfo reportInfo = new ReportInfo(reportDto.getInformation());
        //reportInfo.setId(newReport.getId()); this should not be needed after we it setup automatically
        //reportService.createNewReportInfo(reportInfo);

        return ResponseEntity.ok("OK Passed, report should be created.");
    }

    @GetMapping("/available-report-tags")
    public ResponseEntity<ReportTag[]> getReportTags() {
        return ResponseEntity.ok(ReportTag.values());
    }

    @GetMapping("/available-transport-tags")
    public ResponseEntity<TransportTag[]> getTransportTags() { return ResponseEntity.ok(TransportTag.values()); }

    // ---------------------------- REPORT INFO --------------------------- //
    @Operation(
            summary = "TEMPORTAL gets information of a report.",
            description = "DOES NOT CHECK DATA BASE. " +
                    "Temporal endpoint, will check only for the hardcoded id 10, 11, 20 and 21. "
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Action Successful"),
            @ApiResponse(responseCode = "404", description = "Report does not exists."),
            @ApiResponse(responseCode = "403", description = "No token, forbidden."),
            @ApiResponse(responseCode = "400", description = "Bad Request, input format or parameter is wrong.")
    })
    @GetMapping("/test/info/{id}") //id should go first, talk with Aina to before changing naming conventions
    public ResponseEntity<ReportInfo> getReportInfo(@Parameter(description = "Report identifier")@PathVariable Long id) {
        ReportInfo info = HARDCODED_INFO.get(id);

        if (info == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(info);
    }

    // ---------------------------- REPORT CLUSTER --------------------------- //


    @Operation(
            summary = "TEMPORTAL Get list of cluster of reports in a radius. ",
            description = "THESE REPORTS ARE HARDCODED DISTANCE CHECK IS NOT IMPLEMENTED. " +
                    "Temporal endpoint, will return 3 cluster of reports with 2 reports each. " +
                    "Radius and current Localitzacio (Note that is an struct) is required."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Action Successful"),
            @ApiResponse(responseCode = "403", description = "No token, forbidden."),
            @ApiResponse(responseCode = "400", description = "Bad Request, input format or parameter is wrong.")
    })
    @GetMapping("/find")
    public ResponseEntity<List<ReportCluster>> getReportRadiusTest(
            @RequestParam int radius,
            @RequestParam String longitud,
            @RequestParam String latitud)
    {
        List<ReportCluster> clusters = createHardcodedClusters();

        return ResponseEntity.ok(clusters);
    }

    // ---------------------------- REPORT COMMENTS --------------------------- //


    @GetMapping("/comments/{id}")
    public ResponseEntity<List<ReportComments>> getReportComments(@Parameter(
            //name = "id",
            description = "Report identifier."
            //example = "10"
    )@PathVariable Long id) {
        List<ReportComments> comments = HARDCODED_COMMENTS.get(id);

        if (comments == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(comments);
    }

    @Operation(
            summary = "TEMPORTAL creates comment.",
            description = "REPORT DOES NOT EXISTS ON DATABASE. " +
                    "Temporal endpoint, will check for report 10, 11, 20 and 21, however the user must exist on the DB."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Action Successful"),
            @ApiResponse(responseCode = "404", description = "Report or user does not exists."),
            @ApiResponse(responseCode = "403", description = "No token, forbidden."),
            @ApiResponse(responseCode = "400", description = "Bad Request, input format/parameter is wrong/missing.")
    })
    @PostMapping("/new_comment/{id}")
    public ResponseEntity<?> createComment(@Parameter(description = "Report identifier")@PathVariable Long id, @RequestBody CommentDTO commentDTO) {
        //check for harcoded IDs 10L, 11L, 20L and 21L
        //DTO already checks for not null comment
        if (id == null || (id != 10L && id != 11L && id != 20L && id != 21L)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: The report with the provided ID was not found.");
        }
        if (!userService.existsByEmail(commentDTO.getAuthor())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: User with the provided email was not found.");
        }
        if (commentDTO.getComment() == null || commentDTO.getComment().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: Comment is empty.");
        }
        return ResponseEntity.ok("OK passed. Comment should be created for the post with the id");
    }



    //------------------------------- HARDCODED METHODS FOR TESTING ----------//


    private List<ReportCluster> createHardcodedClusters() {

        // --- 1. Define Cluster IDs ---
        final Long CLUSTER_ID_A = 1L;
        final Long CLUSTER_ID_B = 2L;

        // --- 2. Create Location Objects ---
        Localitzacio locA1 = new Localitzacio("2.1730", "41.3850", "Cluster A - Rpt 1");
        Localitzacio locA2 = new Localitzacio("2.1732", "41.3851", "Cluster A - Rpt 2");
        Localitzacio locB1 = new Localitzacio("2.1740", "41.3860", "Cluster B - Rpt 1");
        Localitzacio locB2 = new Localitzacio("2.1742", "41.3861", "Cluster B - Rpt 2");

        // --- 3. Create Cluster Entities ---
        // The cluster location is the location of the first report (locA1 for A, locB1 for B)
        ReportCluster clusterA = new ReportCluster(locA1);
        clusterA.setId(CLUSTER_ID_A); // Set the ID for reference

        ReportCluster clusterB = new ReportCluster(locB1);
        clusterB.setId(CLUSTER_ID_B); // Set the ID for reference


        // --- 4. Create Report Entities ---
        // Use the Report(author, title, tag, localitzacio, clusterId) constructor
        User user = userService.findByEmail("test@gmail.com");
        Report reportA1 = new Report(user, "Pothole", ReportTag.Construction_work, TransportTag.Walking, locA1, clusterA);
        reportA1.setId(10L); // Set IDs for clarity

        Report reportA2 = new Report(user, "Bad pavement", ReportTag.Accident, TransportTag.Walking, locA2, clusterA);
        reportA2.setId(11L);

        Report reportB1 = new Report(user, "Busy bus stop", ReportTag.Late, TransportTag.Bus, locB1, clusterB);
        reportB1.setId(20L);

        Report reportB2 = new Report(user, "Bus running late", ReportTag.Congestion, TransportTag.Bus, locB2, clusterB);
        reportB2.setId(21L);


        // --- 5. Manual Assembly for Serialization (CRITICAL STEP) ---
        // Since ReportCluster doesn't have a DB mapping to reports, we set the transient list.

        // Cluster A Assembly
        List<Report> reportsA = Arrays.asList(reportA1, reportA2);
        clusterA.setReports(reportsA); // Populates the @Transient list

        // Cluster B Assembly
        List<Report> reportsB = Arrays.asList(reportB1, reportB2);
        clusterB.setReports(reportsB); // Populates the @Transient list


        // --- 6. Return the Clusters ---
        return Arrays.asList(clusterA, clusterB);
    }


    private static final Map<Long, ReportInfo> HARDCODED_INFO = createHardcodedInfo();

    private static Map<Long, ReportInfo> createHardcodedInfo() {
        Map<Long, ReportInfo> map = new HashMap<>();

        // Match these IDs to the reports you created in the previous hardcoded function
        // (Report A1 had ID 10, Report B1 had ID 20, etc.)

        Report rep10 = new Report();
        rep10.setId(10L);
        Report rep20 = new Report();
        rep20.setId(20L);

        // Report ID 10
        map.put(10L, new ReportInfo(
                rep10,
                "This is the detailed information for the Pothole report (ID 10). It is deeper than expected."
        ));

        // Report ID 20
        map.put(20L, new ReportInfo(
                rep20,
                "Detailed info for the Busy Bus Stop report (ID 20). The traffic light is broken here."
        ));

        return map;
    }

    private static final Map<Long, List<ReportComments>> HARDCODED_COMMENTS = createHardcodedComments();

    private static Map<Long, List<ReportComments>> createHardcodedComments() {
        Map<Long, List<ReportComments>> map = new HashMap<>();

        Date now = new Date();
        Time currentTime = new Time(now.getTime());

        Report rep10 = new Report();
        rep10.setId(10L);
        Report rep20 = new Report();
        rep20.setId(20L);

        // Comments for Report ID 10 (Pothole Report)
        List<ReportComments> comments10 = Arrays.asList(
                // Constructor: (reportId, publication_hour, publication_date, comment)
                new ReportComments(
                        rep10,
                        currentTime,
                        now,
                        "I saw this yesterday too, it's dangerous for cyclists."
                ),
                new ReportComments(
                        rep20,
                        currentTime,
                        now,
                        "Confirmed, reported to the city council."
                )
        );
        // Manually setting author ID for testing since constructor doesn't take it
        User user = new User();
        user.setEmail("test@gmail.com");
        comments10.get(0).setAuthor(user);
        comments10.get(1).setAuthor(user);

        // Comments for Report ID 20 (Busy Bus Stop Report)
        List<ReportComments> comments20 = Arrays.asList(
                new ReportComments(
                        rep20,
                        currentTime,
                        now,
                        "The bus is always delayed here during peak hours."
                )
        );
        comments20.get(0).setAuthor(user);

        map.put(10L, comments10);
        map.put(20L, comments20);

        return map;
    }

}