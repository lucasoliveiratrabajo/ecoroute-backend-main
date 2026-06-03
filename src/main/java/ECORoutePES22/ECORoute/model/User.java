package ECORoutePES22.ECORoute.model;

//jakarta es para la persistencia
import ECORoutePES22.ECORoute.model.Reports.Report;
import ECORoutePES22.ECORoute.model.Reports.ReportComments;
import ECORoutePES22.ECORoute.model.route.UserRouteDateInstance;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.*;

/*
* Clase model user, es una representacio de la BD
* */
@Entity
@Table(name = "user_application_table") //nombre de la tabla, hacer diferentes para dev y user
public class User {

    @Id //define clave primaria
    private String email;

    @Column(nullable = false, unique = true, length = 128)
    private String username;

    @Column(nullable = false, length = 64)
    private String password;  // remember to store encrypted passwords

    @OneToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(referencedColumnName = "id")
    private Image image;

    @ManyToOne
    private Team team;

    @Column(nullable = false, updatable = false)
    @Temporal(TemporalType.DATE)
    private Date creationdate;

    @Temporal(TemporalType.DATE)
    private LocalDate lastNotificationDate;

    public User() {}
    public User(String email, String username, String password)
    {
        this.email = email;
        this.username = username;
        this.password = password;
        image = null;
        team = null;
        creationdate = new Date();
        lastNotificationDate = null;
        gamepoints = 0;
        completedroutes = 0;
        totaltraveltime = 0;
        totaltraveldistance = 0F;
        totalsavedemissions = 0F;
        reputation = 0;
        reports = new HashSet<Report>();
        reportComments = new HashSet<ReportComments>();
        routesTaken = new HashSet<UserRouteDateInstance>();
    }

    @Schema(hidden = true) //hides from swagger, authorities are not send!
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // You could map from a DB field or hardcode for now
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
    }

    //@Enumerated(EnumType.STRING)
    //private TypeLanguage language;

    @Column(nullable = false)
    private Integer gamepoints;

    @Column(nullable = false)
    private Integer completedroutes;

    @Column(nullable = false)
    private Integer totaltraveltime;

    @Column(nullable = false)
    private Float totaltraveldistance;

    @Column(nullable = false)
    private Float totalsavedemissions; // En grams, en principi

    @Column(nullable = false)
    private Integer reputation;

    @OneToMany(mappedBy = "author", cascade = CascadeType.REMOVE)
    private Set<Report> reports;

    @OneToMany(mappedBy = "author", cascade = CascadeType.REMOVE)
    private Set<ReportComments> reportComments;

    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE)
    private Set<UserRouteDateInstance> routesTaken;

    // Getters and setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Image getImage() { return image; }
    public void setImage(Image i) { image = i; }

    public Team getTeam() { return team; }
    public void setTeam(Team t) { team = t; }

    public Date getCreationdate() { return creationdate; }
    public void setCreationdate(Date creationdate) { this.creationdate = creationdate; }

    public LocalDate getLastNotificationDate() { return lastNotificationDate; }
    public void setLastNotificationDate(LocalDate lastNotificationDate) { this.lastNotificationDate = lastNotificationDate; }

    public Integer getGamepoints() { return gamepoints; }
    public void setGamepoints(Integer gamepoints) { this.gamepoints = gamepoints; }
    public void addGamepoints(Integer gamepoints) {this.gamepoints = this.gamepoints + gamepoints; }

    public Integer getCompletedroutes() { return completedroutes; }
    public void setCompletedroutes(Integer completedroutes) { this.completedroutes = completedroutes; }
    public void incCompletedroutes() {this.completedroutes = this.completedroutes + 1; }

    public Integer getTotaltraveltime() { return totaltraveltime; }
    public void setTotaltraveltime(Integer totaltraveltime) { this.totaltraveltime = totaltraveltime; }
    public void addTotalTraveltime(Integer totaltraveltime) {this.totaltraveltime = this.gamepoints + totaltraveltime; }

    public Float getTotaltraveldistance() { return totaltraveldistance; }
    public void setTotaltraveldistance(Float totaltraveldistance) { this.totaltraveldistance = totaltraveldistance; }
    public void addTotaltraveldistance(Float totaltraveldistance) { this.totaltraveldistance = this.totaltraveldistance + totaltraveldistance; }

    public Float getTotalsavedemissions() { return totalsavedemissions; }
    public void setTotalsavedemissions(Float totalsavedemissions) { this.totalsavedemissions = totalsavedemissions; }
    public void addTotalsavedemissions(Float totalsavedemissions) { this.totalsavedemissions = this.totalsavedemissions + totalsavedemissions; }

    public Integer getReputation() { return reputation; }
    public void setReputation(Integer reputation) { this.reputation = reputation; }

    public Set<Report> getReports() { return reports; }

    public Set<ReportComments> getReportComments() { return reportComments; }

    public Set<UserRouteDateInstance> getRoutesTaken() { return routesTaken; }

    public void addReport(Report r) { reports.add(r); }

    public void removeReport(Report r) { reports.remove(r); }

    public void addReportComment(ReportComments rc) { reportComments.add(rc); }

    public void removeReportComment(ReportComments rc) { reportComments.remove(rc); }

    public void addRouteTaken(UserRouteDateInstance urdi) { routesTaken.add(urdi); }

}