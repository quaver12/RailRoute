import java.io.File;

public class RouteApp{

    public RouteApp(File mapFile){
        StationMap ManchesterMap = new StationMap(mapFile);
        Gui mapGui = new Gui(ManchesterMap, this);
    }

    public void fastestPathSearch(){
        System.out.println("shortestpathsearchgo");
    }

    public void leastRouteChangeoversSearch(){
        System.out.println("leastRouteChangeoversSearch");
    }


}
