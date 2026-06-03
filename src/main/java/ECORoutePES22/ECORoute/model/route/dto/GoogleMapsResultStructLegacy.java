package ECORoutePES22.ECORoute.model.route.dto;

import ECORoutePES22.ECORoute.model.Reports.ReportCluster;
import com.google.maps.model.DirectionsResult;

import java.util.List;

public class GoogleMapsResultStructLegacy {
    private DirectionsResult metro;

    private DirectionsResult bus;

    private DirectionsResult bicycling;

    private DirectionsResult walking;


    public GoogleMapsResultStructLegacy() {}

    public void setMetro(DirectionsResult metro) {
        this.metro = metro;
    }

    public DirectionsResult getMetro()
    {
        return this.metro;
    }

    public void setBus(DirectionsResult bus) {
        this.bus = bus;
    }

    public DirectionsResult getBus()
    {
        return this.bus;
    }

    public void setBicycling(DirectionsResult bicycling) {
        this.bicycling = bicycling;
    }

    public DirectionsResult getBicycling()
    {
        return this.bicycling;
    }

    public void setWalking(DirectionsResult walking) {
        this.walking = walking;
    }

    public DirectionsResult getWalking()
    {
        return this.walking;
    }
}
