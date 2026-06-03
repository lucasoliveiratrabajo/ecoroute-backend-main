package ECORoutePES22.ECORoute.model.route.dto;

import ECORoutePES22.ECORoute.model.Reports.ReportCluster;
import com.google.maps.model.DirectionsResult;

import java.util.List;

public class GoogleMapsResultStructV2 {
    private DirectionsResult metro;

    private List<List<ReportCluster>> reportClusterListMetro;
    private List<Integer> PointsMetro;
    private List<Float> EstalviMetro;

    private DirectionsResult bus;

    private List<List<ReportCluster>> reportClusterListBus;
    private List<Integer> PointsBus;
    private List<Float> EstalviBus;

    private DirectionsResult byci;

    private List<List<ReportCluster>> reportClusterListByci;
    private List<Integer> PointsBicycle;
    private List<Float> EstalviBicycle;

    private DirectionsResult walking;

    private List<List<ReportCluster>> reportClusterListWalking;
    private List<Integer> PointsWalking;
    private List<Float> EstalviWalking;

    public GoogleMapsResultStructV2() {}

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

    public List<Integer> getPointsMetro() {
        return PointsMetro;
    }

    public void setPointsMetro(List<Integer> pointsMetro) {
        PointsMetro = pointsMetro;
    }

    public List<Integer> getPointsBus() {
        return PointsBus;
    }

    public void setPointsBus(List<Integer> pointsBus) {
        PointsBus = pointsBus;
    }

    public List<Integer> getPointsBicycle() {
        return PointsBicycle;
    }

    public void setPointsBicycle(List<Integer> pointsBicycle) {
        PointsBicycle = pointsBicycle;
    }

    public List<Integer> getPointsWalking() {
        return PointsWalking;
    }

    public void setPointsWalking(List<Integer> pointsWalking) {
        PointsWalking = pointsWalking;
    }

    public List<Float> getEstalviMetro() {
        return EstalviMetro;
    }

    public void setEstalviMetro(List<Float> estalviMetro) {
        EstalviMetro = estalviMetro;
    }

    public List<Float> getEstalviBus() {
        return EstalviBus;
    }

    public void setEstalviBus(List<Float> estalviBus) {
        EstalviBus = estalviBus;
    }

    public List<Float> getEstalviBicycle() {
        return EstalviBicycle;
    }

    public void setEstalviBicycle(List<Float> estalviBicycle) {
        EstalviBicycle = estalviBicycle;
    }

    public List<Float> getEstalviWalking() {
        return EstalviWalking;
    }

    public void setEstalviWalking(List<Float> estalviWalking) {
        EstalviWalking = estalviWalking;
    }
}
