import java.io.File;
import java.util.*;

public class RouteApp{

    public StationMap activeMap;
    public Gui mapGui;

    private ArrayList<Vertex> closedStations;

    public RouteApp(File mapFile){
        closedStations = new ArrayList<Vertex>();
        activeMap = new StationMap(mapFile);
        mapGui = new Gui(activeMap, this);

    }

    public void fastestPathSearch(){
        Vertex fromStation = activeMap.getStationWithName(mapGui.getFromSearchField());
        Vertex toStation = activeMap.getStationWithName(mapGui.getToSearchField());

        Route route = activeMap.searchPath(StationMap.FASTEST,fromStation, toStation);

        //activeMap.printRoute(route);
        displayRouteInfo(route);
    }

    public void leastChangesSearch(){
        Vertex fromStation = activeMap.getStationWithName(mapGui.getFromSearchField());
        Vertex toStation = activeMap.getStationWithName(mapGui.getToSearchField());

        Route route = activeMap.searchPath(StationMap.LEASTCHANGES,fromStation, toStation);

        //activeMap.printRoute(route);
        displayRouteInfo(route);
    }

    public void displayRouteInfo (Route r){
        mapGui.rightBar.updateInfo(r);
        mapGui.mapPane.highlightRoute(r);
    }

    public void closeStation (Vertex v){
        this.closedStations.add(v);
        mapGui.mapPane.closeStation(v);
    }

}
