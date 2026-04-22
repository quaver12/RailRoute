import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner; 
import java.util.ArrayList;

public class StationMap{

    private File mapData;
    private ArrayList<Vertex> Stations;
    private ArrayList<Graph> ColouredLines;

    public StationMap() {
        Stations = new ArrayList<Vertex>();
        ColouredLines = new ArrayList<Graph>();

        mapData = new File("Metrolink_times_linecolour.csv");

        try (Scanner fileReader = new Scanner(mapData)){
            while(fileReader.hasNextLine()){
                String line = fileReader.nextLine();
                System.out.println(line);
            }
        }
        catch (FileNotFoundException ex){
            System.out.println("File not found");
        }
    }
}
