package ECORoutePES22.ECORoute.model.route;

import ECORoutePES22.ECORoute.model.Localitzacio;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "subroutes",
        uniqueConstraints = @UniqueConstraint(columnNames = {
                "subrute_inici_longitud",
                "subrute_inici_latitud",
                "subrute_inici_adreça",
                "subrute_desti_longitud",
                "subrute_desti_latitud",
                "subrute_desti_adreça",
                "tipusTransport"
        })
)
public class Subroute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer tempsTotal;

    //Changed from Float to Integer
    @Column(nullable = false)
    private Integer distancia;

    @Column
    private String htmlString;

    @Column
    private String maneuver;

    @ManyToMany(cascade = CascadeType.PERSIST)
    @JoinTable(
            name = "subroute_composition",

            joinColumns = @JoinColumn(name = "parent_subroute_id", referencedColumnName = "id"),

            inverseJoinColumns = @JoinColumn(name = "child_subroute_id", referencedColumnName = "id")
    )
    private List<Subroute> composatPer;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "longitud", column = @Column(name = "subrute_inici_longitud", length = 255, nullable = false)),
            @AttributeOverride(name = "latitud", column = @Column(name = "subrute_inici_latitud", length = 255, nullable = false)),
            @AttributeOverride(name = "adreça", column = @Column(name = "subrute_inici_adreça", length = 255, nullable = false))
    })
    private Localitzacio inici;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "longitud", column = @Column(name = "subrute_desti_longitud", length = 255, nullable = false)),
            @AttributeOverride(name = "latitud", column = @Column(name = "subrute_desti_latitud", length = 255, nullable = false)),
            @AttributeOverride(name = "adreça", column = @Column(name = "subrute_desti_adreça", length = 255, nullable = false))
    })
    private Localitzacio desti;

    @Column
    private String tipusTransport;

    @Column(columnDefinition = "TEXT")
    private String endocedPath;

    //SubrouteInfo store html and maneuver.

    public Subroute () {}

    public Subroute (SubrouteStruct s)
    {
        this.tempsTotal = Integer.parseInt(s.getSubrotueInfo().getFirst());
        this.distancia = Integer.parseInt(s.getSubrotueInfo().get(1));
        this.htmlString = s.getSubrotueInfo().get(3);
        this.maneuver = s.getSubrotueInfo().get(4);
        this.inici = new Localitzacio(s.getSubrotueInfo().get(5),
                s.getSubrotueInfo().get(6),
                "Not Used");
        this.desti = new Localitzacio(s.getSubrotueInfo().get(7),
                s.getSubrotueInfo().get(8),
                "Not Used");
        this.tipusTransport = s.getSubrotueInfo().get(2);
        this.composatPer = new ArrayList<>();
        if(s.getSubSubRoutes() != null)
        {
            s.getSubSubRoutes().forEach(step ->
            {
                this.composatPer.add(new Subroute(step));
            });
        }

        this.endocedPath = s.getSubrotueInfo().get(9);
    }

    public Float calcCO2()
    {
        Float calc = 0.1064F * this.distancia;
        if(!composatPer.isEmpty())
        {
            for(Subroute sbrt: composatPer)
            {
                calc += sbrt.calcCO2();
            }
        }
        else
        {
            if(this.tipusTransport.equals("SUBWAY"))
            {
                calc -= this.distancia*0.0237F;
                //https://www.sustainable-bus.com/electric-bus/tmb-barcelona-decarbonization-bus-fleet/#:~:text=TMB's%20commitment%20to%20reducing%20emissions,December%202020%20By%20Editorial%20Staff
            } else if (this.tipusTransport.equals("BUS")) {
                calc -= this.distancia*0.0753F;
                //https://cinea.ec.europa.eu/news-events/news/all-aboard-bus-better-life-2025-10-01_en#:~:text=Buses%20powered%20by%20methane%20gas,All%20rights%20reserved.
                //https://www.barcelona.cat/barcelona-pel-clima/en/news/metro-and-bus-services-prevent-16-tonnes-of-carbon-dioxide-emissions-daily-1553872#:~:text=For%20example%2C%20if%20all%20the,and%20196%20fully%20electric%20buses.
            } else if (this.tipusTransport.equals("BICYING")) {
                calc -= this.distancia * 0.0148F;
                //https://www.sustainable-bus.com/electric-bus/tmb-barcelona-decarbonization-bus-fleet/#:~:text=TMB's%20commitment%20to%20reducing%20emissions,December%202020%20By%20Editorial%20Staff
                //https://pmc.ncbi.nlm.nih.gov/articles/PMC3150633/#:~:text=The%20annual%20number%20of%20deaths,and%20reduce%20carbon%20dioxide%20emissions.
            }
        }
        return calc;
    }

    public Integer getTempsTotal()
    {
        return tempsTotal;
    }

    public Integer getDistancia()
    {
        return distancia;
    }

    public String getTipusTransport()
    {
        return tipusTransport;
    }

    public void setTipusTransport(String tipusTransport)
    {
        this.tipusTransport = tipusTransport;
    }

    public Localitzacio getInici()
    {
        return this.inici;
    }

    public Localitzacio getDesti()
    {
        return this.desti;
    }

    public List<Subroute> getComposatPer()
    {
        return this.composatPer;
    }
}
