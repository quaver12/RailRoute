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

                //System.out.printf("%s\n",line.substring(0, 5));
                System.out.printf("Read-in line is : %s\n",line);
                //System.out.printf("%d\n",line.indexOf(',',5));
                //System.out.printf("%s\n",line.substring(0, 5));

                String[] val = new String[3];

                int fromIndex = 0;
                int toIndex = line.indexOf(',');
                for (int i = 0 ; i<3 ; i++){
                    if (fromIndex==toIndex){
                        System.out.printf("nulled\n");
                        val[i]=null;
                    }
                    else{
                        //System.out.printf("substring(%d,%d)\n",fromIndex,toIndex);
                        val[i] = line.substring(fromIndex, toIndex);
                    }
                    fromIndex=toIndex+1;
                    System.out.printf("val[%d] = %s\n",i,val[i]);
                    if (i<1)
                        toIndex=line.indexOf(',',fromIndex);
                    else{
                        System.out.printf("got to if - \n");
                        toIndex=line.length();
                    }

                    System.out.printf("i = %d, fromIndex %d= and toIndex =%d\n\n",i,fromIndex,toIndex);

                }

                //use String.indexOf(',')
                //and use public String substring(int beginIndex, int endIndex)
                //if line is in the form string,empty,empty
                //add new graph to ColouredLines and call the line word
                //if line is in the form string,string,float
                //add those strings as stations if not already present
                //add that as an edge between those stations
                //System.out.printf("%s and %s and %s",val[0],val[1],val[2]);
            }
        }
        catch (FileNotFoundException ex){
            System.out.println("File not found");
        }
    }
}
