import java.io.File;


/**
 * A running instance of RouteApp holds the gui and all data 'StationMap' data to display on the gui
 */
public class RouteApp{

    public StationMap activeMap;
    public Gui mapGui;


    /**
     * Start a new, blank, RouteApp.
     */
    public RouteApp(){
        mapGui = new Gui(this);
    }

    /**
     * Start a new RouteApp and open File f on startup.
     *
     * @param f .csv containing map data to be loaded on startup
     *
     */
    public RouteApp(File f){
        mapGui = new Gui(this);
        importMapData(f);
    }

    /**
     * Import a .csv of map data into a RouteApp and load it onto the Gui.
     *
     * @param f file containing map data to be imported
     */
    public void importMapData(File f){

        activeMap = new StationMap();  // creating a new map instance helps when loading a new map after one has already been loaded
        try{
            switch(activeMap.processCsv(f)) { //processCsv has some return codes when not explicitly failing
              case 0:
                mapGui.makePopup("File read in successfully!");
                break;
              case 1:
                mapGui.makePopup("File read in, but some data may have been lost.");
                break;
            }
        } catch (WrongFileTypeException fe) {  // occurs when file passed in does not have .csv file suffix
            mapGui.makePopup(fe.getMessage());
        } catch (ReadFailException re){        // usually occurs if file cannot be found, or when an error occurs during line parsing
            mapGui.makePopup(re.getMessage());
        }

        mapGui.loadMap(activeMap);

    }


    /**
     * Complete a fastestPath search on the current loaded map, based on the contents 
     * of the search bars (on the top left search panel) and display the outputted route.
     */
    public void fastestPathSearch(){
        Vertex fromStation = activeMap.getStationWithName(mapGui.getFromSearchField());
        Vertex toStation = activeMap.getStationWithName(mapGui.getToSearchField());

        try{
            Route route = activeMap.searchPath(StationMap.FASTEST,fromStation, toStation);
            displayRouteInfo(route);
        } catch (StationClosureException se){
            mapGui.makePopup("Cannot search: "+se.getMessage());
        } catch (NoValidRouteException re){
            mapGui.makePopup("Cannot find valid route: "+re.getMessage());
        }
    }

    /**
     * Complete a least changes search on the current loaded map, based on the contents 
     * of the search bars (on the top left search panel) and display the outputted route.
     */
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


    /**
     * Updates all elements of the Gui with the details about Route r - that includes:
     *  - drawing the route onto the map
     *  - displaying the route stops and changes on the rightBar
     *
     * @param r the route being displayed
     */
    public void displayRouteInfo (Route r){
        mapGui.rightBar.updateInfo(r);
        mapGui.mapPane.highlightRoute(r);
    }


    /**
     * Mark a station as closed (this removes it from being able to be passed 
     * on a route) and update the Gui to display information about the closure.
     *
     * @param v station to be closed
     */
    public void closeStation (Vertex v){
        activeMap.closeStation(v);
        mapGui.mapPane.closeStation(v);
        mapGui.bottomBar.closeStation(v);
    }

    /**
     * Mark an existing closed station as no longer closed (enables it to be used
     * when calculating routes) and update the Gui to display information accordingly.
     *
     * @param v station to be reopened
     */
    public void reopenStation(Vertex v){
        activeMap.reopenStation(v);
        mapGui.mapPane.reopenStation(v);
        mapGui.bottomBar.reopenStation(v);
    }

}
