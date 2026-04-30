import java.util.Scanner;
// Questions
// - this.exampleMethod() or exampleMethod() ?
// - should you wirte javadoc comments for private methods?
// - is my method (primary of storing a bunch of arrays/hashmaps of verticies & graphs) inefficient?
// - graph VertexCount - calculated or attribute

// TODOS
// - unify naming for
//  - coloured lines
//  - vertex -> station
// - change getRouteStart etc to not have getmethods?
// - Swing ui
// - evaulate big O of different methods?
// - adding better returning/tracking of errors
// - try throw exceptions?
// - change file read in from using error codes to using exceptions
// - reduce imports to only required packages


/**
* Driver
*/
public class RailRoute{

    /**
    * main method
    *
    * @param args input arguments
    */
    public static void main (String[] args) {

        StationMap ManchesterMap = new StationMap("Metrolink_times_linecolour.csv");
        Scanner userIn = new Scanner(System.in);
        Vertex from=null, to=null;

        Gui testGui = new Gui(ManchesterMap);

        /*
        //take start and finish user input & validate user input
        System.out.println("Please enter your starting station:");
        while(null==(from=ManchesterMap.getStationWithName(userIn.nextLine())))
            System.out.println("Station not found, please try again:");

        System.out.println("Please enter your final destination:");
        while(null==(to=ManchesterMap.getStationWithName(userIn.nextLine())))
            System.out.println("Station not found, please try again:");

        //compute a valid route using an algorithm
        //print the stops of the route
        ManchesterMap.printRoute(ManchesterMap.shortestPath(from,to));
        */

    }
}
