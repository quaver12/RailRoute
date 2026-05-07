import java.io.File;
import java.util.*;

public class RouteApp{

    public StationMap activeMap;
    public Gui mapGui;

    public RouteApp(File mapFile){
        activeMap = new StationMap(mapFile);
        mapGui = new Gui(activeMap, this);

    }

    public void fastestPathSearch(){
        Vertex fromStation = activeMap.getStationWithName(mapGui.getFromSearchField());
        Vertex toStation = activeMap.getStationWithName(mapGui.getToSearchField());

        try{
            Route route = activeMap.searchPath(StationMap.FASTEST,fromStation, toStation);
            displayRouteInfo(route);
        } catch (StationClosureException se){
            System.out.println("Cannot search: "+se.getMessage());
        } catch (NoValidRouteException re){
            System.out.println("Cannot find valid route: "+re.getMessage());
        }

        //activeMap.printRoute(route);
    }

    public void leastChangesSearch(){
        Vertex fromStation = activeMap.getStationWithName(mapGui.getFromSearchField());
        Vertex toStation = activeMap.getStationWithName(mapGui.getToSearchField());

        try{
            Route route = activeMap.searchPath(StationMap.LEASTCHANGES,fromStation, toStation);
            displayRouteInfo(route);
        } catch (StationClosureException se){
            System.out.println("Cannot search: "+se.getMessage());
        } catch (NoValidRouteException re){
            System.out.println("Cannot find valid route: "+re.getMessage());
        }

        //activeMap.printRoute(route);
    }

    public void displayRouteInfo (Route r){
        mapGui.rightBar.updateInfo(r);
        mapGui.mapPane.highlightRoute(r);
    }

    public void closeStation (Vertex v){
        mapGui.mapPane.closeStation(v);
        activeMap.closeStation(v);
        mapGui.bottomBar.closeStation(v);
    }

    public void reopenStation(Vertex v){
        mapGui.mapPane.reopenStation(v);
        activeMap.reopenStation(v);
        mapGui.bottomBar.reopenStation(v);
    }

}
