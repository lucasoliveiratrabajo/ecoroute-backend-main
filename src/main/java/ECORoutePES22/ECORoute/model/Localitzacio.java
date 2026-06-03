package ECORoutePES22.ECORoute.model;

import jakarta.persistence.*;

public class Localitzacio {

    private Float longitud;

    private Float latitud;

    private String adreça;

    public Localitzacio() {}

    public Localitzacio(String longitud, String latitud, String adreça)
    {
        this.longitud = Float.parseFloat(longitud);
        this.latitud = Float.parseFloat(latitud);
        this.adreça = adreça;
    }

    public void setLongitud(Float longitud)
    {
        this.longitud = longitud;
    }

    public Float getLongitud()
    {
        return longitud;
    }

    public void setLatitud(Float latitud)
    {
        this.latitud = latitud;
    }

    public Float getLatitud()
    {
        return latitud;
    }

    public void setAdreça(String adreça)
    {
        this.adreça = adreça;
    }

    public String getAdreça()
    {
        return adreça;
    }
}
