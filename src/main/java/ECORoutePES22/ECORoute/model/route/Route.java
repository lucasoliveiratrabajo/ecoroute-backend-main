package ECORoutePES22.ECORoute.model.route;


import ECORoutePES22.ECORoute.model.Localitzacio;
import jakarta.persistence.*;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "routes",
        uniqueConstraints = @UniqueConstraint(columnNames = {
                "inici_longitud",
                "inici_latitud",
                "inici_adreça",
                "desti_longitud",
                "desti_latitud",
                "desti_adreça",
                "canonical_transport_modes",
                "path_hash"
        })
)
public class Route {

    //Changed from int to long
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Changed from Time to Integer
    @Column(nullable = false)
    private Integer tempsTotal;

    private Boolean favorita;

    @Column(length = 255)
    private Float estalviEmissionsRuta;

    //Changed from Float to Integer
    @Column(nullable = false)
    private Integer distancia;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "longitud", column = @Column(name = "inici_longitud", length = 255, nullable = false)),
            @AttributeOverride(name = "latitud", column = @Column(name = "inici_latitud", length = 255, nullable = false)),
            @AttributeOverride(name = "adreça", column = @Column(name = "inici_adreça", length = 255, nullable = false))
    })
    private Localitzacio inici;

    @Embedded()
    @AttributeOverrides({
            @AttributeOverride(name = "longitud", column = @Column(name = "desti_longitud", length = 255, nullable = false)),
            @AttributeOverride(name = "latitud", column = @Column(name = "desti_latitud", length = 255, nullable = false)),
            @AttributeOverride(name = "adreça", column = @Column(name = "desti_adreça", length = 255, nullable = false))
    })
    private Localitzacio desti;

    @Column(name = "canonical_transport_modes", length = 500, nullable = false)
    private String canonicalModes;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "route_transport_modes", joinColumns = @JoinColumn(name = "route_id"))
    @Column(name = "transport_mode")
    private Set<String> tipusTransport = new java.util.HashSet<>();;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "route_transit_modes", joinColumns = @JoinColumn(name = "route_id"))
    @Column(name = "transit_mode")
    private Set<String> tipusTransit = new java.util.HashSet<>();;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "routecomposition",

            // --- 1. MAPPING TO ROUTEID (10 Columns) - ORDERED ALPHABETICALLY ---
            joinColumns = {
                    // 1-3. ruta_desti...
                    @JoinColumn(name = "route_id", referencedColumnName = "id")
            },

            // --- 2. MAPPING TO SUBROUTEID (7 Columns) ---
            inverseJoinColumns = {
                    @JoinColumn(name = "segment_id", referencedColumnName = "id")
            }
    )
    private List<Subroute> esComposadaPer;

    @Column(columnDefinition = "TEXT")
    private String encodedPath;

    public Route() {}

    public Route(List<String> s, List<SubrouteStruct> sl, Set<String> lsln) {

        List<String> allModes = new ArrayList<>();

        this.tempsTotal = Integer.parseInt(s.getFirst());
        this.distancia = Integer.parseInt(s.get(1));

        this.favorita = false;
        this.esComposadaPer = new ArrayList<>();
        this.tipusTransport = new java.util.HashSet<>();

        List<String> ls = new ArrayList<>();
        sl.forEach(steps -> {
            esComposadaPer.add(new Subroute(steps));
            if(steps.getSubrotueInfo().get(2) != null && !ls.contains(steps.getSubrotueInfo().get(2)))
            {
                this.tipusTransport.add(steps.getSubrotueInfo().get(2));
            }
        });
        this.inici = new Localitzacio(s.get(4), s.get(5),s.get(6));
        this.desti = new Localitzacio(s.get(7), s.get(8),s.get(9));
        allModes.addAll(this.tipusTransport);
        if(lsln != null)
        {
            this.tipusTransit = lsln;
        }
        else
        {
            this.tipusTransit = new HashSet<>();
        }
        allModes.addAll(this.tipusTransit);
        this.canonicalModes = createCanonicalKey(allModes);
    }

    public Float calcCO2()
    {
        Float calc = 0.F;
        for(Subroute sbrt : this.esComposadaPer)
        {
            calc += sbrt.calcCO2();
        }
        estalviEmissionsRuta = calc;
        return calc;
    }

    public Long getId()
    {
        return id;
    }

    public void setTempsTotal(Integer tempsTotal)
    {
        this.tempsTotal = tempsTotal;
    }

    public Integer getTempsTotal()
    {
        return tempsTotal;
    }

    public void setFavorita(Boolean favorita)
    {
        this.favorita = favorita;
    }

    public Boolean getFavorita()
    {
        return favorita;
    }

    public void setDistancia(Integer distancia)
    {
        this.distancia = distancia;
    }

    public Integer getDistancia()
    {
        return distancia;
    }

    public List<Subroute> getEsComposadaPer()
    {
        return esComposadaPer;
    }

    public Set<String> getTipusTransport()
    {
        return tipusTransport;
    }

    public void setTipusTransport(Set<String> tipusTransport)
    {
        this.tipusTransport = tipusTransport;
    }

    public Set<String> getTipusTransit()
    {
        return this.tipusTransit;
    }

    public void setTipusTransit(Set<String> lsln)
    {
        this.tipusTransit = lsln;
    }

    public void setEsComposadaPer(List<Subroute> esComposadaPer)
    {
        this.esComposadaPer = esComposadaPer;
    }

    public void setEstalviEmissionsRuta(Float estalviEmissionsRuta)
    {
        this.estalviEmissionsRuta = estalviEmissionsRuta;
    }

    public Float getEstalviEmissionsRuta()
    {
        if(estalviEmissionsRuta == null)
        {
          return calcCO2();
        }
        else {
            return this.estalviEmissionsRuta;
        }
    }

    public Localitzacio getInici() {
        return inici;
    }

    public void setInici(Localitzacio inici) {
        this.inici = inici;
    }

    public Localitzacio getDesti() {
        return desti;
    }

    public void setDesti(Localitzacio desti) {
        this.desti = desti;
    }

    public String getEncodedPath()
    {
        return this.encodedPath;
    }

    public void setEncodedPath(String encodedPath)
    {
        this.encodedPath = encodedPath;
    }

    private static String createCanonicalKey(List<String> modes) {
        if (modes == null || modes.isEmpty()) {
            return "";
        }
        // 1. Create a copy to avoid modifying the original list
        List<String> sortedModes = new ArrayList<>(modes);

        // 2. Sort the list alphabetically (e.g., ["WALKING", "BUS"] -> ["BUS", "WALKING"])
        java.util.Collections.sort(sortedModes);

        // 3. Join with a unique separator (e.g., "BUS|WALKING")
        return String.join("|", sortedModes);
    }

    public String getCanonicalModes() {
        return this.canonicalModes;
    }

    @Column(name = "path_hash", length = 64)
    private String pathHash;

    @PrePersist
    @PreUpdate
    public void updateHash() {
        if (this.encodedPath != null) {
            this.pathHash = generatePathHash(this.encodedPath);
        }
    }

    // Inside your constructor or a @PrePersist method:
    private String generatePathHash(String path) {
        if (path == null) return null;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(path.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating path hash", e);
        }
    }
}

