//import java.io.IOException;

//fragen
//
// - this.exampleMethod() or exampleMethod() ?

public class Driver {
    public static void main (String[] args) {

        StationMap ManchesterMap = new StationMap("Metrolink_times_linecolour.csv");

        ManchesterMap.shortestPath("Sale","Newbold");

        //take fromStation and toStation as user input
        //validate user input
        //compute a valid route using an algorithm
        //print the stops of the route
    }
}
