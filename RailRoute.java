import java.io.File;
import java.io.FileNotFoundException;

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
public class RailRoute {

    /**
    * main method
    *
    * @param args input arguments
    */
    public static void main (String[] args) {
        //verify file input
        File dataFile = new File("Metrolink_times_linecolour.csv");

        RouteApp r = new RouteApp(dataFile);
    }

}
