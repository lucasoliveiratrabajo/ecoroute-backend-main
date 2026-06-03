package ECORoutePES22.ECORoute.model.route.dto;


import java.time.LocalDate;

public class UserDailyEcoValues {

    private Float co2estalviat = 0.F;

    private Integer distanciaRegorreguda = 0;

    private Integer tempsTrajecte = 0;

    private Integer numRutes;

    public UserDailyEcoValues(){};

    public Float getCo2estalviat() {
        return co2estalviat;
    }

    public void setCo2estalviat(Float co2estalviat) {
        this.co2estalviat = co2estalviat;
    }

    public void addEstalvi(Float estalvi)
    {
        this.co2estalviat = this.co2estalviat + estalvi;
    }

    public Integer getDistanciaRegorreguda() {
        return distanciaRegorreguda;
    }

    public void setDistanciaRegorreguda(Integer distanciaRegorreguda) {
        this.distanciaRegorreguda = distanciaRegorreguda;
    }

    public void addDistancia(Integer distancia)
    {
        this.distanciaRegorreguda = this.distanciaRegorreguda + distancia;
    }

    public Integer getTempsTrajecte() {
        return tempsTrajecte;
    }

    public void setTempsTrajecte(Integer tempsTrajecte) {
        this.tempsTrajecte = tempsTrajecte;
    }

    public void addTemps(Integer temps)
    {
        this.tempsTrajecte = this.tempsTrajecte + temps;
    }

    public Integer getNumRutes() {
        return numRutes;
    }

    public void setNumRutes(Integer numRutes) {
        this.numRutes = numRutes;
    }
}
