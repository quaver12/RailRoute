import java.io.File;
import java.util.*;

public class RouteApp{

    StationMap ManchesterMap;
    Gui mapGui;

    public RouteApp(File mapFile){
        ManchesterMap = new StationMap(mapFile);
        mapGui = new Gui(ManchesterMap, this);
    }

    public void fastestPathSearch(){
        Vertex fromStation = ManchesterMap.getStationWithName(mapGui.getFromSearchField());
        Vertex toStation = ManchesterMap.getStationWithName(mapGui.getToSearchField());

        HashMap<Vertex,Vertex> route = ManchesterMap.shortestPath(fromStation, toStation);
        ManchesterMap.printRoute(route);
    }

    public void leastRouteChangeoversSearch(){
        System.out.println("leastRouteChangeoversSearch");
    }


}
