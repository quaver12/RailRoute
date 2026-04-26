import java.util.Scanner;

//fragen
//
// - this.exampleMethod() or exampleMethod() ?

public class Driver {
    public static void main (String[] args) {

        StationMap ManchesterMap = new StationMap("Metrolink_times_linecolour.csv");
        Scanner userIn = new Scanner(System.in);
        String fromIn=null;
        String toIn=null;

        System.out.println("Please enter your starting station.");
        while(null==ManchesterMap.getStationWithName(fromIn = userIn.nextLine())) {
            System.out.println("Station not found, please try again.");
        }

        System.out.println("Please enter your final destination.");
        while(null==ManchesterMap.getStationWithName(toIn = userIn.nextLine())) {
            System.out.println("Station not found, please try again.");
        }

        System.out.println("from: "+fromIn +" to: "+toIn);
        //ManchesterMap.shortestPath("Freehold","Rochdale Station");

        //take fromStation and toStation as user input
        //validate user input
        //compute a valid route using an algorithm
        //print the stops of the route
    }
}
