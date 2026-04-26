import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner; 
import java.util.ArrayList;
import java.util.*;


public class StationMap{

    private ArrayList<Vertex> stations;
    private ArrayList<Graph> colouredLines;

    private int processCsv(File f){
        try (Scanner fileReader = new Scanner(f)){
            Graph currentLine = new Graph("NULL");
            while(fileReader.hasNextLine()){
                String line = fileReader.nextLine();
                String[] csvLinePart = new String[3];

                //Separate out each field of csv file for easier use later.
                //Stores each field as string in csvLinePart array.
                int fromIndex = 0;
                int toIndex = line.indexOf(',');
                for (int i = 0 ; i<3 ; i++){
                    if (fromIndex==toIndex)
                        csvLinePart[i]=null;
                    else
                        csvLinePart[i] = line.substring(fromIndex, toIndex);
                    fromIndex=toIndex+1; //update fromIndex and toIndex for next time round the loop
                    if (i<1)
                        toIndex=line.indexOf(',',fromIndex);
                    else
                        toIndex=line.length();
                }

                //if line is in the form string,null,null, then string will be the name of a colouredLine
                // -> add new graph to colouredLines called string
                if (csvLinePart[1]==null && csvLinePart[2]==null){
                    currentLine = new Graph(csvLinePart[0]);
                    colouredLines.add(currentLine);
                    //printColouredLines();
                    //System.out.println("current line is:"+ currentLine.getName());
                } 

                //otherwise then the line will be holding place & edge weight data
                //NOTE: any line that is not in for string,null,null, will be assumed to hold data
                //consider change this in the future to prevent errors on, for example, blank lines
                //being added to the csv
                else{
                    if (currentLine.getName().compareTo("NULL")!=0){ // currentLine begins with default name "NULL"
                        // -> this if() will not run if data is trying to be added, but not yet assigned to a colouredLine (graph)

                        Vertex station1 = new Vertex(csvLinePart[0]);
                        Vertex station2 = new Vertex(csvLinePart[1]);

                        //If a vertex with matching name as station1/2 is not already present in StationMap's
                        //station arraylist, then add station1/2 to station, but if one is, change station1/2
                        //to equal that vertex.
                        if (getStationWithName(station1.getName())==null)
                            stations.add(station1);
                        else
                            station1 = getStationWithName(station1.getName());
                        if (getStationWithName(station2.getName())==null)
                            stations.add(station2);
                        else
                            station2 = getStationWithName(station2.getName());

                        //Then, check if station 1 & 2 are elements of the currentLine graph.
                        //if they are not, add them
                        //
                        //isMemberOf() has time complexity O(1)
                        if (!station1.isMemberOf(currentLine))
                            currentLine.addVertex(station1);
                        if (!station2.isMemberOf(currentLine))
                            currentLine.addVertex(station2);

                        //Then add an edge to the currentLine between the stations.
                        currentLine.addEdge(Float.parseFloat(csvLinePart[2]),station1,station2);
                    }
                }
            }
            return 0;
        }
        catch (FileNotFoundException ex){
            System.out.println("File not found");
            return -1;
        }
    }

    public StationMap(String filePath) {
        stations = new ArrayList<Vertex>();
        colouredLines = new ArrayList<Graph>();

        File mapData = new File(filePath);
        processCsv(mapData);

        //printStations();

        //for (Graph g : colouredLines)
            //g.print();
    }

    public void printStations(){
        for (Vertex s : stations)
            System.out.println(s.getName());
    }

    public void printColouredLines(){
        for (Graph g : this.colouredLines)
            System.out.println(g.getName());
    }

    public Vertex getStationWithName(String stationName){
        for (int i = 0 ; i<stations.size(); i++){
            if(0==stations.get(i).getName().compareTo(stationName)){
                //System.out.println("getStation("+stationName+") returns station with name:"+stations.get(i).getName());
                return stations.get(i);
            }
        }
        return null;
    }

    public void shortestPath(String fromStationName, String toStationName){

        Float VERYFARAWAY = 99999999f;
        Float CHANGEOVERTIME= 2f;

        Vertex fromStation = this.getStationWithName(fromStationName);
        Vertex toStation = this.getStationWithName(toStationName);
        Vertex activeVertex = fromStation;
        Graph activeLine = new Graph("Placeholder - to be destroyed");

        HashMap<Vertex,Boolean> visited = new HashMap<Vertex,Boolean>(stations.size());
        for (Vertex v : stations)
            visited.put(v,false);
        visited.put(fromStation, true);

        HashMap<Vertex,Float> distanceToSource = new HashMap<Vertex,Float>(stations.size());
        for (Vertex v : stations)
            distanceToSource.put(v,VERYFARAWAY);
        distanceToSource.put(fromStation, 0f);

        HashMap<Vertex,Vertex> previousVertex = new HashMap<Vertex,Vertex>(stations.size());

        System.out.println("activeVertex.getName() = "+activeVertex.getName());
        //Vertex[] previousVertex = new Vertex[stations.size()];
        //activeNode = unvisited node with least dist to source

        while (activeVertex != toStation){
        //for (int i = 0;i<2;i++){
            // update distance to unvisited neighbours
            for (Graph g: activeVertex.getParentGraphs()){ // for each graph the active vertex is a member of
                for (Vertex v: g.getVerticies()){ // and for each vertex of that graph
                    if (g.adjacent(activeVertex,v) && !visited.get(v)){ // if that vertex is adjacent to the active vertex AND unvisited
                        //if the current distanceToSource value for that vertex is higher than the new one we've jsut discovered,
                        if (distanceToSource.get(v)>distanceToSource.get(activeVertex)+g.getEdge(activeVertex,v)){
                            //then replace it with the new one
                            if (g!=activeLine){
                                Vertex changeLinePlaceholder = new Vertex(" ** Change to "+ g.getName() +" line. **");
                                previousVertex.put(v,changeLinePlaceholder);
                                previousVertex.put(changeLinePlaceholder,activeVertex);
                                distanceToSource.put(v,distanceToSource.get(activeVertex)+g.getEdge(activeVertex,v)+CHANGEOVERTIME);
                                //System.out.println("line change!");
                            } else {
                                previousVertex.put(v,activeVertex);
                                distanceToSource.put(v,distanceToSource.get(activeVertex)+g.getEdge(activeVertex,v));
                            }
                        }
                    }
                }

            }
            //then visit the node with the smallest distance to source among unvisited nodes (and is adjacent?)
            Float smallestYet = VERYFARAWAY;
            for (Graph g: colouredLines){
                for (Vertex v : g.getVerticies()){
                    if (distanceToSource.get(v)<smallestYet && !visited.get(v)) {  // not yet checking if adjacent
                        smallestYet = distanceToSource.get(v);
                        activeVertex = v;
                        //System.out.println("from "+activeLine.getName());
                        activeLine = g;
                        //System.out.println("to "+activeLine.getName());
                    }
                }
            }
            visited.put(activeVertex,true);
        }

        System.out.println("Journey takes "+distanceToSource.get(activeVertex)+" minutes.");

        printRoute(previousVertex, fromStation, toStation);
    }

    //could remove from station input by getting info straight from previousVertex
    private void printRoute(HashMap<Vertex,Vertex> previousVertex, Vertex fromStation, Vertex toStation){
        if (toStation!=fromStation)
            printRoute(previousVertex, fromStation, previousVertex.get(toStation));
        System.out.println(" - "+ toStation.getName());
    }
}


