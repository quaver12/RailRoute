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
// - Swing ui
// - evaulate big O of different methods?
// - adding better returning/tracking of errors
// - try throw exceptions?
// - change file read in from using error codes to using exceptions
// - reduce imports to only required packages
// - create algorithm to display map of stations
// - complete leastchangeoverspath
// - set program "look and feel"
// - complete all javadoc comments


// BUGS
// - processcsv will fail if there are blank lines in csv
// - west didsbury to cemetary road -> displays "change to light blue line" twice --> should be fixed but test more
    // - audenshaw to wharfside has same issue
// - ashton moss to newbold has large decimal bug
// - selecting break it stop does in fact break it (no weight value iirc)
// - on initial execution, available stations is blank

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
        File dataFile;
        Scanner userInput = new Scanner(System.in);

        //get the csv file path -> either from input args or promt user
        if(args.length>0)
            fileName = args[0];
        else{
            System.out.println("Please enter file path to map data csv:");
            fileName = userInput.nextLine();
        }

        while (true){
            dataFile = new File(fileName);
            //verify that file's existence
            try (Scanner fileVerify = new Scanner(dataFile)){
                fileVerify.hasNextLine(); // check if FileNotFoundException is thrown
                break;
            }catch(FileNotFoundException e){
                System.out.println("File cannot be found, please enter file path again:");
                fileName = userInput.nextLine();
            }
        }
        RouteApp r = new RouteApp(dataFile);
    }
}








