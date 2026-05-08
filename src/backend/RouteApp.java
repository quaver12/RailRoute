import java.io.File;
import java.util.*;

public class RouteApp{

    public StationMap activeMap;
    public Gui mapGui;

    public RouteApp(){
        activeMap = new StationMap();            // construct the StationMap, ready for user to load data into
        mapGui = new Gui(activeMap, this);       // begin the GUI
    }

    public RouteApp(File f){
        activeMap = new StationMap();            // construct the StationMap, ready for user to load data into
        mapGui = new Gui(activeMap, this);       // begin the GUI
        openMapData(f);
    }

    public void openMapData(File f){
        switch(activeMap.processCsv(f)) {
          case 0:
            mapGui.makePopup("File read in successfully!");
            break;
          case 1:
            mapGui.makePopup("File read in, but some data may have been lost.");
            break;
          case -1:
            mapGui.makePopup("Unable to process that file.");
            return;
        }

        mapGui.loadMap(activeMap);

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
