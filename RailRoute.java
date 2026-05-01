import java.io.File;
import java.io.FileNotFoundException;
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
public class RailRoute {

    /**
    * main method
    *
    * @param args input arguments
    */
    public static void main (String[] args) {
        String fileName;

        //get the csv file path -> either from input args or promt user
        if(args.length>0)
            fileName = args[0];
        else{
            Scanner userInput = new Scanner(System.in);
            System.out.println("Please enter file path to map data csv:");
            fileName = userInput.nextLine();
        }

        //verify that file's existence
        File dataFile = new File(fileName);
        try (Scanner fileVerify = new Scanner(dataFile)){
            fileVerify.hasNextLine(); // check if FileNotFoundException is thrown
            RouteApp r = new RouteApp(dataFile);

        }catch(FileNotFoundException e){
            System.out.println("File not found.");
        }
    }
}








