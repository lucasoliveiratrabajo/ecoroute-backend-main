package ECORoutePES22.ECORoute.model.route;

import ECORoutePES22.ECORoute.model.User; // Assuming the path to your User entity
import ECORoutePES22.ECORoute.model.route.Route; // Assuming the path to your Route entity
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "User_Taken_Routes")
public class UserRouteDateInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- RELATIONSHIP FIELD FOR ROUTE ---
    // Maps the 'route_id' column in the database to the Route entity
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    // --- RELATIONSHIP FIELD FOR USER ---
    // Maps the 'user_id' column in the database to the User entity
    // We assume the User entity has an ID field that matches the String type in the DB
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_email", nullable = false)
    private User user;

    private LocalDateTime dateTime;

    public UserRouteDateInstance() {
        this.dateTime = LocalDateTime.now();
    }

    // Constructor updated to take Entity objects instead of IDs
    public UserRouteDateInstance(Route route, User user) {
        this.route = route;
        this.user = user;
        this.dateTime = LocalDateTime.now();
    }

    public UserRouteDateInstance(LocalDateTime dateTime, User user, Route route)
    {
        this.dateTime = dateTime;
        this.user = user;
        this.route = route;
    }

    // --- Getters and Setters updated for Entity objects ---

    public Long getId() {
        return id;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getDateTime() {
        return this.dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public LocalDate getDate() {
        return this.dateTime.toLocalDate();
    }

    public void setDateTime() {
        dateTime = LocalDateTime.now();
    }

    // Note: toString() and equals/hashCode need to be updated to reference the entities
    // or, more safely, just their IDs to avoid issues with lazy loading and cycles.

    @Override
    public String toString() {
        // Safely reference IDs only
        return "RouteLogEntry{" +
                "id=" + id +
                ", userId='" + (user != null ? user.getEmail() : "null") + '\'' +
                ", routeId=" + (route != null ? route.getId() : "null") +
                ", dateTime=" + this.dateTime +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserRouteDateInstance that = (UserRouteDateInstance) o;
        // Use ID equality for safety
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        // Use ID for hash code
        return Objects.hash(id);
    }
}