import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

/**
* The StationMap class represents a map of train/tram stations. This map can contain multiple different tram/railway lines,
* and stations are able to be added to multiple lines at once. This class also has methods to compute different paths between
* the stations.
*/
public class StationMap{

    private ArrayList<Vertex> stations;
    private ArrayList<Graph> colouredLines;
    private ArrayList<Vertex> createdChangeOverVerticies;

    private Vertex routeStart;
    private Vertex routeEnd;
    private Vertex routeDuration;
    private Vertex routeChangeovers;

    /**
    * Class Constructor - takes the filepath to a .csv file and creates a map of stations and
    * train/tram lines connecting them.
    *
    * @param filePath the file path to the .csv to be imported into the StationMap
    */
    public StationMap(String filePath) {
        stations = new ArrayList<Vertex>();
        colouredLines = new ArrayList<Graph>();
        createdChangeOverVerticies = new ArrayList<Vertex>();

        //used to identify extra info once a route has been calculated (e.g. shortestPath)
        //see getRouteStart() and shortestPath() methods for more info
        routeStart = new Vertex("routeStart");
        routeEnd = new Vertex("routeEnd");
        routeDuration = new Vertex("routeDuration");

        File mapData = new File(filePath);

        //for future: should I do this using return codes, or should I be throwing exceptions?
        switch(processCsv(mapData)) {
          case 0:
            System.out.println("File read in successfully!");
            break;
          case 1:
            System.out.println("File read in, but some data may have been lost.");
            break;
          case -1:
            System.out.println("Unable to process that file.");
            break;
        }
        //printStations();
        //for (Graph g : colouredLines)
            //g.print();
    }

    /**
    * Prints the names of all stations that have been added to the map to the console.
    */
    public void printStations(){
        for (Vertex s : stations)
            System.out.println(s.getName());
    }

    /**
    * Prints the names of all train/tram lines that have been added to the map to the console.
    */
    public void printColouredLines(){
        for (Graph g : this.colouredLines)
            System.out.println(g.getName());
    }

    /**
    * Searches this StationMap for a station with the name stationName and returns it.
    *
    * @param stationName the name of the station to be obtained
    * @return the station, or null if it cannot be found
    */
    public Vertex getStationWithName(String stationName){
        for (Vertex v: stations)
            if (0==v.getName().compareTo(stationName))
                return v;
        return null;
    }

    /**
    * Once a route has been calculated, searching the route HashMap for the return value of this
    * method will obtain the first station of that route.
    *
    * @return a vertex that will be mapped to the start station in a route
    */
    public Vertex getRouteStart(){
        return routeStart;
    }

    /**
    * Once a route has been calculated, searching the route HashMap for the return value of this
    * method will obtain the final station of that route.
    *
    * @return a vertex that will be mapped to the final station in a route
    */
    public Vertex getRouteEnd(){
        return routeEnd;
    }

    /**
    * Once a route has been calculated, searching the route HashMap for the return value of this
    * method will obtain a vertex with name = to the duration of the route (as a String).
    *
    * @return a vertex that will be mapped to a vertex in a route with name = duration of the route
    */
    public Vertex getRouteDuration(){
        return routeDuration;
    }

    /**
    * Once a route has been calculated, searching the route HashMap for the return value of this
    * method will obtain a vertex with name = to the number of line changes (as a String).
    *
    * @return a vertex that will be mapped to a vertex in a route with name = number of line changes
    */
    public Vertex getRouteChangeovers(){
        return routeChangeovers;
    }



    /**
    * Takes a .csv file input and processes it, identifying each station, edge, and coloured Line
    * in it and adding them to to this object (edge format in csv:"station1,station2,journey time"
    * - colouredLine fomat in csv: "colour,,").
    *
    * @param f the .csv file containing map data
    * @return 0 on success reading entire file, 1 if one or more lines of the csv have failed to be read in correctly, or -1 on fail
    */
    private int processCsv(File f){
        int returnCode = 0;
        try (Scanner fileReader = new Scanner(f)){


            Graph currentLine = new Graph("NULL");
            while(fileReader.hasNextLine()){
                String line = fileReader.nextLine();
                String[] csvLinePart = new String[3];

                //Separate out each field of csv file line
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

                //If the line is in the form string,null,null, then string will be assumed to be the
                //name of a colouredLine. Therefore, add new graph to colouredLine with that name
                if (csvLinePart[1]==null && csvLinePart[2]==null){
                    currentLine = new Graph(csvLinePart[0]);
                    colouredLines.add(currentLine);
                    //printColouredLines();
                    //System.out.println("current line is:"+ currentLine.getName());
                } 

                //If any line of the csv is not in the above format, it will then be assumed to hold data
                //about stations and the edges connected the station.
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
                        try{
                            currentLine.addEdge(Float.parseFloat(csvLinePart[2]),station1,station2);
                        } catch(NullPointerException ep){
                            returnCode = 1;
                        } catch(NumberFormatException en){
                            returnCode = 1;
                        }
                    }
                }
            }
            return returnCode;
        }
        catch (FileNotFoundException ex){
            System.out.println("File not found");
            return -1;
        }
    }

    /**
    * After calculating a route (eg shortestPath), this prints the route, inclduing all stations
    * and line changes.
    *
    * @param route the sequence of verticies, calculated by a pathfinding algorithm (eg shortestPath())
    * @param finalStation the final destination (vertex) of the route to be printed
    */
    public void printRoute(HashMap<Vertex,Vertex> route){
        printRoutePart(route, route.get(getRouteEnd()));
        System.out.println("Journey from "+route.get(getRouteStart()).getName()+" to "+route.get(getRouteEnd()).getName());
        System.out.println("Duration: "+route.get(getRouteDuration()).getName()+" minutes with "+route.get(getRouteChangeovers()).getName()+" change(s)");
    }

    //only called from printRoute -> just done recursively to flip the way it prints the stations
    private void printRoutePart(HashMap<Vertex,Vertex> r, Vertex fromStation){
        if (r.get(fromStation) != null)
            printRoutePart(r, r.get(fromStation));
        System.out.println(" - "+ fromStation.getName());
    }


    /**
    * Implements Dijkstra's algorithm to locate the shortest path between two stations; returns
    * HashMap representing singly linked list of the route - verticies with names "getToStation",
    * "getFromStation", and "getRouteDuration" will also be added to the keys of the hashmap, to
    * retrieve extra information
    *
    * @param fromStationName the name of the station you would like begin the path finder from
    * @param toStationName the name of the station you would like end the path finder at
    * @return a HashMap mapping each vertex to the vertex that comes before it in the route (also
    * contains line changes)
    */
    public HashMap<Vertex,Vertex> shortestPath(Vertex fromStation, Vertex toStation){

        Float VERYFARAWAY = 99999999f;
        Float CHANGEOVERTIME= 2f;

        Vertex activeVertex = fromStation;
        Graph activeLine = new Graph("Placeholder");

        HashMap<Vertex,Boolean> visited = new HashMap<Vertex,Boolean>(stations.size());
        for (Vertex v : stations)
            visited.put(v,false);
        visited.put(fromStation, true);

        HashMap<Vertex,Float> distanceToSource = new HashMap<Vertex,Float>(stations.size());
        for (Vertex v : stations)
            distanceToSource.put(v,VERYFARAWAY);
        distanceToSource.put(fromStation, 0f);

        //A trace of each stations that comes before one another used to print route upon algorithm completion.
        //Essentially a singly linked list -> hashmap takes vertex input and ouputs the vertex that came before
        //it in the route -> use that vertex as input the get the vertex that came before, etc. - until result = null
        HashMap<Vertex,Vertex> route = new HashMap<Vertex,Vertex>(stations.size());

        //execute Dijkstra's algorithm:
        while (activeVertex != toStation){
            // update distance to unvisited neighbours
            for (Graph g: activeVertex.getParentGraphs()) // for each graph the active vertex is a member of
                for (Vertex v: g.getVerticies()) // and for each vertex of that graph
                    if (g.adjacent(activeVertex,v) && !visited.get(v)) // if that vertex is adjacent to the active vertex AND unvisited
                        //if the current distanceToSource value for that vertex is higher than the new one we've jsut discovered,
                        if (distanceToSource.get(v)>distanceToSource.get(activeVertex)+g.getEdge(activeVertex,v)){
                            //then replace it with the new one
                            if (g!=activeLine){
                                //if a line change is found in the route, add a 'fake' station vertex so when each station is printed,
                                //the line changes will be too
                                Vertex changeLinePlaceholder = new Vertex(" ** Take the "+ g.getName() +" line **");
                                route.put(v,changeLinePlaceholder);
                                route.put(changeLinePlaceholder,activeVertex);
                                this.createdChangeOverVerticies.add(changeLinePlaceholder);
                                distanceToSource.put(v,distanceToSource.get(activeVertex)+g.getEdge(activeVertex,v)+CHANGEOVERTIME);
                            } else {
                                route.put(v,activeVertex);
                                distanceToSource.put(v,distanceToSource.get(activeVertex)+g.getEdge(activeVertex,v));
                            }
                        }

            //then visit the node with the smallest distance to source among unvisited nodes, ready to begin loop again
            //does not check if adjacent at the moment - consider if it should
            //also update activeLine if the colouredLine has changed
            Float smallestYet = VERYFARAWAY;
            for (Graph g: colouredLines)
                for (Vertex v : g.getVerticies())
                    if (distanceToSource.get(v)<smallestYet && !visited.get(v)) {  // not yet checking if adjacent
                        smallestYet = distanceToSource.get(v);
                        activeVertex = v;
                        activeLine = g;
                    }
            //finally, mark the newly visited vertex as such
            visited.put(activeVertex,true);
        }


        //finally, add extra information and data to the route hashmap
        route.put(getRouteStart(),fromStation);
        route.put(getRouteEnd(),toStation);
        route.put(getRouteDuration(), new Vertex(distanceToSource.get(activeVertex).toString()));

        route.put(getRouteChangeovers(), new Vertex(calculateChangeovers(route).toString()));

        //System.out.println("Journey from "+fromStation.getName()+" to "+toStation.getName());
        //System.out.println("Duration: "+distanceToSource.get(activeVertex)+" minutes");
        return route;
    }

    //pretty sure this is hugely inefficent, but it should
    //only ever have to be ran once for each route being made
    private Integer calculateChangeovers(HashMap<Vertex,Vertex> route){
        Integer changeovers = 0;
        Vertex activeVertex = route.get(getRouteEnd());
        while (route.get(activeVertex)!=null){
            //System.out.println("gothere");
            for (Vertex v: this.createdChangeOverVerticies)
                if (0==v.getName().compareTo(activeVertex.getName())){
                    changeovers++;
                break;
                }
            activeVertex = route.get(activeVertex);
        }
        return changeovers-1;
    }

    public void leastChangesPath(){



    }


}


