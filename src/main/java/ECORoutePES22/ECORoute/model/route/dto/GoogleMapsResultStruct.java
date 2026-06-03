package ECORoutePES22.ECORoute.model.route.dto;

import ECORoutePES22.ECORoute.model.Reports.ReportCluster;
import com.google.maps.model.DirectionsResult;

import java.util.List;

public class GoogleMapsResultStruct {
    private DirectionsResult metro;

    private List<List<ReportCluster>> reportClusterListMetro;

    private DirectionsResult bus;

    private List<List<ReportCluster>> reportClusterListBus;

    private DirectionsResult byci;

    private List<List<ReportCluster>> reportClusterListByci;

    private DirectionsResult walking;

    private List<List<ReportCluster>> reportClusterListWalking;
    
    public GoogleMapsResultStruct() {}

    public void setMetro(DirectionsResult metro) {
        this.metro = metro;
    }

    public DirectionsResult getMetro()
    {
        return this.metro;
    }

    public void setReportClusterListMetro(List<List<ReportCluster>> reportClusterList) { this.reportClusterListMetro = reportClusterList; }

    public List<List<ReportCluster>> getReportClusterListMetro()
    {
        return reportClusterListMetro;
    }

    public void setBus(DirectionsResult bus) {
        this.bus = bus;
    }

    public DirectionsResult getBus()
    {
        return this.bus;
    }

    public void setReportClusterListBus(List<List<ReportCluster>> reportClusterList) { this.reportClusterListBus = reportClusterList; }

    public List<List<ReportCluster>> getReportClusterListBus()
    {
        return reportClusterListBus;
    }

    public void setByci(DirectionsResult byci) {
        this.byci = byci;
    }

    public DirectionsResult getByci()
    {
        return this.byci;
    }

    public void setReportClusterListByci(List<List<ReportCluster>> reportClusterList) { this.reportClusterListByci = reportClusterList; }

    public List<List<ReportCluster>> getReportClusterListByci()
    {
        return reportClusterListByci;
    }

    public void setWalking(DirectionsResult walking) {
        this.walking = walking;
    }

    public DirectionsResult getWalking()
    {
        return this.walking;
    }

    public void setReportClusterListWalking(List<List<ReportCluster>> reportClusterList) { this.reportClusterListWalking = reportClusterList; }

    public List<List<ReportCluster>> getReportClusterListWalking()
    {
        return reportClusterListWalking;
    }
}
