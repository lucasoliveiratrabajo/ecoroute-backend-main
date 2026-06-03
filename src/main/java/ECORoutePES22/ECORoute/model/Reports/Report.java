package ECORoutePES22.ECORoute.model.Reports;

//jakarta es para la persistencia
import ECORoutePES22.ECORoute.Utils.ReportTagConverter;
import ECORoutePES22.ECORoute.Utils.TransportTagConverter;
import ECORoutePES22.ECORoute.model.Reports.tags.ReportTag;
import ECORoutePES22.ECORoute.model.Reports.tags.TransportTag;
import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.model.route.UserRouteDateInstance;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import ECORoutePES22.ECORoute.model.Localitzacio;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "report_table")
public class Report {
    @Schema(hidden = true)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "serial")
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author", referencedColumnName = "email", nullable = false)
    private User author;

    @Column(length = 255) //expand limit later
    private String title;

    @Column(name = "report_tag")
    @Convert(converter = ReportTagConverter.class)
    private ReportTag report_tag;

    @Column(name = "transport_tag")
    @Convert(converter = TransportTagConverter.class)
    private TransportTag transport_tag;

    //create this into database
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "longitud", column = @Column(name = "longitud")),
            @AttributeOverride(name = "latitud", column = @Column(name = "latitud")),
            @AttributeOverride(name = "adreça", column = @Column(name = "addr"))
    })
    private Localitzacio localitzacio;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cluster_id", referencedColumnName = "id", nullable = false)
    private ReportCluster cluster;

    @OneToOne(mappedBy = "report", cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    private ReportInfo info;

    //REDUNDAAAAAANT
    @JsonIgnore
    @OneToOne(mappedBy = "report", cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    private ReportTransport transport;

    @JsonIgnore
    @OneToMany(mappedBy = "report", cascade = CascadeType.REMOVE)
    private Set<ReportComments> comments;

    //lifespan 8 hours, delete automatically after set hours

    // --- Constructors ---
    public Report() {
    }

    //report with init
    public Report(User author, String title, ReportTag report_tag, TransportTag transport_tag, Localitzacio localitzacio, ReportCluster cluster) {
        this.author = author;
        this.title = title;
        this.report_tag = report_tag;
        this.transport_tag = transport_tag;
        this.localitzacio = localitzacio;
        this.cluster = cluster;
        transport = null;
        comments = new HashSet<ReportComments>();
    }

    // --- Custom Json ---

    @JsonProperty("author")
    public String getAuthorEmail() { return author != null ? author.getEmail() : null; }

    @JsonIgnore
    public Long getClusterId() { return cluster != null ? cluster.getId() : null; }

    // --- Getters and Setters ---

    @JsonProperty("ReportId")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public ReportTag getReport_tag() { return report_tag; }
    public void setReport_tag(ReportTag report_tag) { this.report_tag = report_tag; }

    public TransportTag getTransport_tag() { return transport_tag; }
    public void setTransport_tag(TransportTag transport_tag) { this.transport_tag = transport_tag; }

    public Localitzacio getLocalitzacio() {
        return localitzacio;
    }
    public void setLocalitzacio(Localitzacio localitzacio) {
        this.localitzacio = localitzacio;
    }

    public ReportCluster getCluster() { return this.cluster; }
    public void setCluster(ReportCluster cluster) { this.cluster = cluster; }

    public ReportInfo getInfo() { return this.info; }
    public void setInfo(ReportInfo ri) { info = ri; }

    public ReportTransport getTransport() { return this.transport; }
    public void setTransport(ReportTransport rt) { transport = rt; }

    public Set<ReportComments> getComments() { return this.comments; }

    public void addComment(ReportComments rc) { comments.add(rc); }

    public void removeComment(ReportComments rc) { comments.remove(rc); }

}
