package ECORoutePES22.ECORoute.controller;

import ECORoutePES22.ECORoute.model.Localitzacio;
import ECORoutePES22.ECORoute.model.Reports.*;
import ECORoutePES22.ECORoute.model.Reports.dto.CommentDTO;
import ECORoutePES22.ECORoute.model.Reports.dto.ReportDTO;
import ECORoutePES22.ECORoute.model.Reports.response.ResponseReportInfo;
import ECORoutePES22.ECORoute.model.Reports.tags.ReportTag;
import ECORoutePES22.ECORoute.model.Reports.tags.TransportTag;
import ECORoutePES22.ECORoute.model.User;

import ECORoutePES22.ECORoute.service.UserService;
import io.swagger.v3.oas.annotations.Parameter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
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

/*
upvote/downvote afecta a gamificacio i al temps de vida del report
formulari de google, per persones
visual gamificacio un poco mas xulo?
webApp directly from swagger/HTML stuff
idioma, 1 default 1 local default 1 optional to be downloaded
testing with NFRs!!
 */


@RestController
@RequestMapping("/api/report")
@Tag(name = "Report Controller", description = "Endpoints for report system.")
public class ReportController {
    @Autowired
    ReportService reportService;

    @Autowired
    UserService userService;

    @Autowired
    SimpMessagingTemplate messagingTemplate;

    // ---------------------------- INDIVIDUAL REPORTS --------------------------- //
    @Operation(
            summary = "Register new report.",
            description = "Tags are important, they are used for filtering report clusters. " +
                    "If a report is in a nearby cluster with matching tags it will asign it to that cluster, " +
                    "if not it will create a new one."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Register Successful"),
            @ApiResponse(responseCode = "400", description = "Bad Request, input format or parameter is wrong."),
            @ApiResponse(responseCode = "403", description = "No token or expired, forbidden."),
            @ApiResponse(responseCode = "404", description = "User with email does not exist."),
            @ApiResponse(responseCode = "500", description = "Might be caused by non-compatible tag, please check for available tags.")
    })
    @PostMapping("/new")
    @Transactional
    public ResponseEntity<?> createNewReport(HttpServletRequest request, @RequestBody ReportDTO reportDto) {
        return reportService.createNewReport(request, reportDto);
    }

    @GetMapping("/{id}/total-votes")
    @Transactional
    public Integer getVotes(@PathVariable Long id) {
        //return total number of votes
        return reportService.getVotesByReportId(id);
    }

    //returns number of total votes
    @PostMapping("/{id}/upvote")
    public ResponseEntity<?> upvoteReport(HttpServletRequest request, @PathVariable Long id) {
        return reportService.addVotesByReportId(request, id, 1);
    }

    @PostMapping("/{id}/downvote")
    public ResponseEntity<?> downvoteReport(HttpServletRequest request, @PathVariable Long id) {
        return reportService.addVotesByReportId(request, id, -1);
    }

    @DeleteMapping("/{id}/clear-vote")
    public ResponseEntity<?> clearVoteReport(HttpServletRequest request, @PathVariable Long id) {
        return reportService.deleteVotesByReportId(request, id);
    }

    @GetMapping("/available-report-tags")
    public ResponseEntity<ReportTag[]> getReportTags() {
        return ResponseEntity.ok(ReportTag.values());
    }

    @GetMapping("/available-transport-tags")
    public ResponseEntity<TransportTag[]> getTransportTags() { return ResponseEntity.ok(TransportTag.values()); }

    // Deixo aquesta definicio aqui per si de cas (esta definida a ReportService) -Joel
    // Igual que deleteReportById pero sense comprovacio d'usuari
    public ResponseEntity<?> deleteReportByIdAdmin(@PathVariable Long id) {
        return reportService.deleteReportByIdAdmin(id);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteReportById(HttpServletRequest request, @PathVariable Long id) {
        return reportService.deleteReportById(request, id);
    }

    // ---------------------------- REPORT INFO --------------------------- //

    @GetMapping("/{id}/info")
    public ResponseEntity<ResponseReportInfo> getReportInfo(@Parameter(description = "Report identifier")@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getReportInfoById(id));
    }

    @GetMapping("/{id}/linked-stations")
    public ResponseEntity<?>  getLinkedStations(@Parameter(description = "Report identifier")@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getReportTransportByReportId(id));
    }

    // ---------------------------- REPORT CLUSTER --------------------------- //
    //works
    @GetMapping("/find/")
    public ResponseEntity<?> getReportRadius(
            @RequestParam int radius,
            @RequestParam String longitud,
            @RequestParam String latitud,
            @RequestParam(required = false) String addr)
    {
        //clase A6 esquina rampa: 41.3892336686523, 2.1138022772289817
        Localitzacio loc = new Localitzacio(longitud, latitud, addr);
        return reportService.getReportClustersRadius(radius, loc);
        //return ResponseEntity.ok("OK");
    }

    @GetMapping("/find-individual/")
    public ResponseEntity<?> getIndividualReportRadius(
            @RequestParam int radius,
            @RequestParam String longitud,
            @RequestParam String latitud,
            @RequestParam(required = false) String addr)
    {
        Localitzacio loc = new Localitzacio(longitud, latitud, addr);
        
        return reportService.getIndividualReportsRadius(radius, loc);
        //return ResponseEntity.ok("OK");
    }

    // ---------------------------- REPORT COMMENTS --------------------------- //

    @PostMapping("/{id}/new-comment")
    @Transactional
    public ResponseEntity<?> createNewComment(
            HttpServletRequest request,
            @Parameter(description = "Report identifier")@PathVariable Long id,
            @RequestBody CommentDTO commentDTO)
    {
        return reportService.createReportComment(request, id, commentDTO);
    }

    //create comment using websocket
    @PostMapping("/{id}/ws/new-comment")
    @Transactional
    public ResponseEntity<?> createNewWsComment(
            HttpServletRequest request,
            @Parameter(description = "Report identifier") @PathVariable Long id,
            @RequestBody CommentDTO commentDTO) {

        ResponseEntity<?> response = reportService.createReportComment(request, id, commentDTO);

        if (response == null) {
            System.out.println("ERROR: reportService returned NULL.");
            return ResponseEntity.internalServerError().body("Service returned null");
        }

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            String destination = "/topic/reports/" + id + "/comments";
            messagingTemplate.convertAndSend(destination, response.getBody());
        }
        return response;
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<ReportComments>> getReportCommentsByReportId(
            @Parameter(description = "Report identifier")@PathVariable Long id)
    {
        return ResponseEntity.ok(reportService.getReportCommentsByReportId(id));
    }

    //need to add user check -> crec que ho he fet -Joel
    @DeleteMapping("/comment/{id}")
    @Transactional
    public ResponseEntity<?> deleteCommentById(HttpServletRequest request, Long id) {
        return reportService.deleteCommentById(request, id);
    }


    //------------------------------- HARDCODED METHODS FOR TESTING ----------//

}