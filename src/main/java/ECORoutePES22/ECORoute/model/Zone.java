package ECORoutePES22.ECORoute.model;

import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "zones")
public class Zone {

    @Transient
    private static final Integer cost = 100; // el valor assignat es un placeholder

    @Id
    @Column(updatable = false)
    private Integer id;

    @ManyToOne
    private Team owner;

    @Column(nullable = false, updatable = false)
    private boolean monumentPresent; // si no hi ha monument = false, en cas contrari = true i owner != null

    @Column(nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastUpdate;

    public Zone() {}

    public Zone(Integer id) {
        this.id = id;
        owner = null;
        monumentPresent = false;
        lastUpdate = new Date();
    }

    public Zone(Integer id, Team t) {
        this.id = id;
        owner = t;
        monumentPresent = true;
        lastUpdate = new Date();
    }

    public static Integer getCost() { return cost; }

    public Integer getId() { return id; }

    public Team getOwner() { return owner; }

    public void setOwner(Team t) {
        owner = t;
        setLastUpdate();
    }

    public boolean getMonumentPresent() { return monumentPresent; }

    public Date getLastUpdate() { return lastUpdate; }

    public void setLastUpdate() { lastUpdate = new Date(); }

}
