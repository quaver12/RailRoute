import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

// KNOWN BUGS
// - processcsv will fail if there are blank lines in csv
// - some routes will display the same *change line* notice twice in a row
//     - west didsbury to cemetary road
//     - audenshaw to wharfside has same issue
// - using the route with least changes preference can result in the time having a large decimal
//     - ashton moss to newbold
// - whenever you load a map, the available stations is (usually) blank

/**
* RailRoute! Plan your trips around rail networks easiy.
*
* Just launch with 'java RailRoute' from the command line, or pass a .csv data file as parameter: 'java RailRoute map_data.csv'
*
*/
public class RailRoute {

    /**
    * Begin the RouteApp. Inputting a .csv filepath as parameter when launcing railroute
    * will open the app with that file loaded, or running without a parameter will just 
    * enter the default blank routeapp.
    *
    * @param args (optional) filepath to .csv containing map data
    */
    public static void main (String[] args) {
        RouteApp r;

        String fileName;
        File dataFile;
        Scanner userInput = new Scanner(System.in);

        if(args.length==0)
            r = new RouteApp();  // run routeapp normally
        else{
            // if user has ran RailRoute with a filepath parameter
            fileName = args[0]; //verify that file's existence
            dataFile = new File(fileName);
            try (Scanner fileVerify = new Scanner(dataFile)){
                fileVerify.hasNextLine(); // check if FileNotFoundException is thrown
                r = new RouteApp(dataFile); // launch routeapp & open that file from startup

            }catch(FileNotFoundException e){
                r = new RouteApp();// run routeapp normally
            }
        }
    }
}


