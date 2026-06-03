package ECORoutePES22.ECORoute.model;

import jakarta.persistence.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "teams")
public class Team {

    @Id
    @Column(length = 30, updatable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String color;

    // @OneToMany(mappedBy="owner")
    // @JoinColumn(name="owner_name")
    // private Set<Zone> zones;

    public Team() {}

    public Team(String name, String color) {
        this.name = name;
        this.color = color;
        // zones = Collections.synchronizedSet(new HashSet<>());
    }

    public String getName() { return name; }

    public String getColor() { return color; }

    // public Set<Zone> getZones() { return zones; }

}
