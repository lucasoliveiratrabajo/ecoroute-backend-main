package ECORoutePES22.ECORoute.model.route.dto;

import ECORoutePES22.ECORoute.model.Localitzacio;

public class OriDestRuta {
    private Localitzacio origen;

    private Localitzacio desti;

    public OriDestRuta(Localitzacio desti, Localitzacio origen)
    {
        this.origen = origen;
        this.desti = desti;
    }

    public Localitzacio getDesti() {
        return desti;
    }

    public Localitzacio getOrigen() {
        return origen;
    }

    public void setDesti(Localitzacio desti) {
        this.desti = desti;
    }

    public void setOrigen(Localitzacio origen) {
        this.origen = origen;
    }
}
