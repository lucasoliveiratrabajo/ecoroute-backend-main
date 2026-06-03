package ECORoutePES22.ECORoute.model.route;

import java.util.List;

public class SubrouteStruct {
    private List<String> subrotueInfo;

    private List<SubrouteStruct> subSubRoutes;

    public void setSubrotueInfo(List<String> subrotueInfo) {
        this.subrotueInfo = subrotueInfo;
    }

    public List<String> getSubrotueInfo() {
        return this.subrotueInfo;
    }

    public void setSubSubRoutes(List<SubrouteStruct> subSubRoutes) {
        this.subSubRoutes = subSubRoutes;
    }

    public List<SubrouteStruct> getSubSubRoutes() {
        return this.subSubRoutes;
    }
}
