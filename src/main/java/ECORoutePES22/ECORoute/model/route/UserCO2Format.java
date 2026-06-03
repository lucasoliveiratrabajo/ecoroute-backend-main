package ECORoutePES22.ECORoute.model.route;

import ECORoutePES22.ECORoute.model.Localitzacio;

import java.time.LocalDateTime;

public class UserCO2Format {

    private Float estalvico2;

    private Localitzacio iniciRuta;

    private Localitzacio finalRuta;

    private LocalDateTime data;

    public UserCO2Format(){};

    public UserCO2Format(Float estalvico2, Localitzacio iniciRuta, Localitzacio finalRuta, LocalDateTime data)
    {
        this.estalvico2 = estalvico2;
        this.iniciRuta = iniciRuta;
        this.finalRuta = finalRuta;
        this.data = data;
    }

    public Float getEstalvico2() {
        return estalvico2;
    }

    public void setEstalvico2(Float estalvico2) {
        this.estalvico2 = estalvico2;
    }

    public Localitzacio getIniciRuta() {
        return iniciRuta;
    }

    public void setIniciRuta(Localitzacio iniciRuta) {
        this.iniciRuta = iniciRuta;
    }

    public Localitzacio getFinalRuta() {
        return finalRuta;
    }

    public void setFinalRuta(Localitzacio finalRuta) {
        this.finalRuta = finalRuta;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }
}
