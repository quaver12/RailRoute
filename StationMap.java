import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner; 
import java.util.ArrayList;

public class StationMap{

    private File mapData;
    private ArrayList<Vertex> stations;
    private ArrayList<Graph> colouredLines;

    public StationMap(String filePath) {
        stations = new ArrayList<Vertex>();
        colouredLines = new ArrayList<Graph>();

        mapData = new File(filePath);

        try (Scanner fileReader = new Scanner(mapData)){

            Graph currentLine = new Graph("NULL");

            while(fileReader.hasNextLine()){

                String line = fileReader.nextLine();

                //System.out.printf("%s\n",line.substring(0, 5));
                //System.out.printf("Read-in line is : %s\n",line);
                //System.out.printf("%d\n",line.indexOf(',',5));
                //System.out.printf("%s\n",line.substring(0, 5));

                String[] val = new String[3];

                int fromIndex = 0;
                int toIndex = line.indexOf(',');

                for (int i = 0 ; i<3 ; i++){
                    //System.out.printf("i = %d, fromIndex %d= and toIndex =%d\n",i,fromIndex,toIndex);

                    if (fromIndex==toIndex)
                        val[i]=null;
                     else
                        val[i] = line.substring(fromIndex, toIndex);

                    //System.out.printf("val[%d] = %s\n",i,val[i]);

                    //update fromIndex and toIndex for next time round
                    fromIndex=toIndex+1;
                    if (i<1)
                        toIndex=line.indexOf(',',fromIndex);
                    else
                        toIndex=line.length();
                }


                if (val[1]==null && val[2]==null){ //if line is in the form string,empty,empty
                    //add new graph to ColouredLines and name the line word
                    //System.out.println("adding new line");
                    currentLine = new Graph(val[0]);
                    colouredLines.add(currentLine);
                    //printColouredLines();
                    //System.out.println("current line is:"+ currentLine.getName());
                } 
                else{
                    //System.out.println("name of current line is" + currentLine.getName());
                    //System.out.println("comparing to null = "+currentLine.getName().compareTo("NULL"));
                    if (currentLine.getName().compareTo("NULL")!=0){

                        Vertex station1 = new Vertex(val[0]);
                        Vertex station2 = new Vertex(val[1]);

                        //add the stations + edge between stations to the graph
                        //current line is not going to contain station 1 -> i need to check if current line contains a vertex with matching name
                        //so I need to check if one of this attribute's stations with the matching name is a memember of currentline                       
                        //station1.getName()
                        //
                        //if (!station1.isMemberOf(currentLine)){
                        if (null!=this.getStation(station1.getName())){
                            if (this.getStation(station1.getName()).isMemberOf(currentLine)){
                                System.out.println(station1.getName()+" added to graph");
                                currentLine.addVertex(station1);
                            }
                        }
                        //if (!station2.isMemberOf(currentLine)){
                        if (null!=this.getStation(station2.getName())){
                            if (this.getStation(station2.getName()).isMemberOf(currentLine)){
                                System.out.println(station2.getName()+" added to graph");
                                currentLine.addVertex(station2);
                            }
                        }
                        currentLine.addEdge(Float.parseFloat(val[2]),station1,station2);

                        //add val[0] and [1] as stations if not already present in stations arraylist
                        if (!stationsContains(station1.getName())){
                        //if (!stationsContains(val[0])){
                            stations.add(station1);
                            //stations.add(new Vertex(val[0]);
                            //System.out.println(station1.getName()+" added to stations");
                        }
                        if (!stationsContains(station2.getName())){
                        //if (!stationsContains(val[1])){
                            stations.add(station2);
                           // stations.add(new Vertex(val[1]);
                            //System.out.println(station2.getName()+" added to stations");
                        }

                    }

                }

    

                //use String.indexOf(',')
                //and use public String substring(int beginIndex, int endIndex)
                //if line is in the form string,empty,empty
                //add new graph to ColouredLines and call the line word
                //if line is in the form string,string,float
                //add those strings as stations if not already present
                //add that as an edge between those stations
                //System.out.printf("%s and %s and %s",val[0],val[1],val[2]);
                //
            }
        }
        catch (FileNotFoundException ex){
            System.out.println("File not found");
        }
        printStations();

        for (Graph g : colouredLines)
            g.print();
    }

    public void printStations(){
        for (Vertex s : stations)
            System.out.println(s.getName());
    }

    public void printColouredLines(){
        for (Graph g : this.colouredLines)
            System.out.println(g.getName());
    }

    public Vertex getStation(String stationName){
        for (int i = 0 ; i<stations.size(); i++)
            if(0==stations.get(i).getName().compareTo(stationName))
                return stations.get(i);
        return null;
    }

    public boolean stationsContains(String stationName){
        for (Vertex s : stations)
            if (0==s.getName().compareTo(stationName))
                return true;
        return false;
    }
}
