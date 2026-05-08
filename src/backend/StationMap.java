import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;


class WrongFileTypeException extends Exception {  //processCsv()
    public WrongFileTypeException (String m) {
        super(m);  
    }
}

class ReadFailException extends Exception {  //procesCsv()
    public ReadFailException (String m) {
        super(m);  
    }
}

class NoValidRouteException extends Exception {  //searchPath()
    public NoValidRouteException (String m) {
        super(m);  
    }
}

class StationClosureException extends Exception { //searchPath()
    public StationClosureException (String m) {
        super(m);  
    }
}


/**
* The StationMap class represents a map of train/tram stations. This map can contain multiple different tram/railway lines
* and stations are able to be added to multiple lines at once. This class includes methods for using stations and lines
* including importing them from files and calculating paths between stations.
*/
public class StationMap{

    /**
     * Constant to pass into StationMap.searchpath() to calculate the fastest route between stations
     */
    public static Integer FASTEST = 0; 

    /**
     * Constant to pass into StationMap.searchpath() to calculate the route with least changes between stations.
     */
    public static Integer LEASTCHANGES = 1;

    private int attemptsLeft;

    private ArrayList<Vertex> stations; // each station present
    private ArrayList<Graph> colouredLines; // each line is an individual graph, which are then (in practice) subgraphs to StationMap
    private ArrayList<Vertex> createdChangeOverVerticies; // used in the route calculating process to hold 'dummy' vertices with line change information
    private ArrayList<Vertex> closedStations; // a list of stations that cannot be visited when planning a route

    /**
     * Initialise a new StationMap object.
    */
    public StationMap() {
        stations = new ArrayList<Vertex>();
        colouredLines = new ArrayList<Graph>();
        closedStations = new ArrayList<Vertex>();
        createdChangeOverVerticies = new ArrayList<Vertex>();
    }

    /**
    * Get each station(vertex) that is present in this map
    *
    * @return a list of stations in this map
    */
    public ArrayList<Vertex> getStations(){
        return stations;
    }

    /**
    * Get the name of each stations that has been added to this map
    *
    * @return a list of all stations names in this map
    */
    public String[] getStationNames(){
        String[] arr = new String[stations.size()];
            for (int i=0 ; i<arr.length; i++)
                arr[i] = stations.get(i).getName();
        return arr;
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
    * Gets each line that has been added to the map. Lines are graphs that hold verticies(stations)
    */
    public ArrayList<Graph> getColouredLines(){
        return colouredLines;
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
     *  Checks whether two stations are adjacent in the Map - this method checks
     *  if they are adjacent across multiple lines, unlike Graph.adacent().
     *
     *  @param v1 station being checked
     *  @param v2 station being checked
     *  @return true if stations are adjacent, false if not (or if either station cannot be identified)
     *
     */
    public boolean adjacent(Vertex v1, Vertex v2){
        for (Graph g: getColouredLines())
            if (g.adjacent(v1,v2))
                return true;
        return false;
    }


    /**
     * Checks whether a station is a 'leaf'/'the end of a line' (has only 1 neighbour in total).
     * @param vertex station to be checked
     * @return true if station is a leaf, false if it is not/cannot be identified
     */
    public boolean isLeaf(Vertex vertex){
        //this could probably be re-written using StationMap.adjacent() instead of Graph.adjacent()
        //now that it exists
        Vertex allowedNeighbour = new Vertex("placeholder");  
        int neighbourCount = 0;                            // want to end up with only 1 neighbour
        for (Graph g: colouredLines)                       // checks every possible station
            for (Vertex v: g.getVerticies())
                if (g.adjacent(vertex,v)){                 // are the adjacent?
                    if (neighbourCount == 0){
                        allowedNeighbour = vertex;         // if they are, save that vertex
                        neighbourCount++;                  // and increment neighbourCount
                    } else if (vertex == allowedNeighbour) // accounts for seeing same vertex multiple times
                        ;
                    else 
                        return false;                      // drop out straight away if neighbourCount will exceed 1
                }
        if (neighbourCount != 1) 
            return false;
        return true;                                       // after all that if we're still here, vertex must be a leaf
    }

    /**
     * Add a station to the list of closed stations: these stations 
     * will be be permitted not be visited when calculating a route.
     *
     * @param v the station to be closed
     */
    public void closeStation(Vertex v){
        this.closedStations.add(v);
    }

    /**
     * Remove an existing closed stations from the closed stations list.
     *
     * @param v the station to be reopened
     */
    public void reopenStation(Vertex v){
        this.closedStations.remove(v);
    }


    /**
    * After calculating a route (eg shortestPath), this prints the route to the console inclduing all stations
    * and line changes.
    *
    * @param route the sequence of verticies, calculated by a pathfinding algorithm (eg shortestPath())
    */
    public void printRoute(Route route){
        printRoutePart(route, route.end);
        System.out.println("Journey from "+route.start.getName()+" to "+route.end.getName());
        System.out.println("Duration: "+route.duration+" minutes with "+route.changeovers+" changeover(s)");
    }
    //only called from printRoute -> just done recursively to flip the way it prints the stations if need be
    private void printRoutePart(Route r, Vertex fromStation){
        if (r.get(fromStation) != null)
            printRoutePart(r, r.get(fromStation));
        System.out.println(" - "+ fromStation.getName());
    }

    //this gets called by searchPath to embed extra data into a route
    //pretty sure this is hugely inefficent, but it should
    //only ever have to be ran once for each route being made
    //
    //returns the amount of line changes in a route
    //and -1 on failure
    private Integer calculateChangeovers(Route route){
        Integer changeovers = 0;
        Vertex activeVertex = route.end;
        while (route.get(activeVertex)!=null){
            for (Vertex v: this.createdChangeOverVerticies)
                if (0==v.getName().compareTo(activeVertex.getName())){
                    changeovers++;
                break;
                }
            activeVertex = route.get(activeVertex);
        }
        return changeovers-1;
    }

    /**
    * Takes a .csv file input and processes it, identifying each station, edge, and coloured Line
    * in it and adding them to to this object (edge format in csv:"station1,station2,journey time"
    * - colouredLine fomat in csv: "colour,,").
    *
    * @param f the .csv file containing map data
    * @return 0 on success reading entire file, 1 if one or more lines of the csv have failed to be read in correctly
    * @throws ReadFailException if unpassable error occurs during file read. use ReadFailException.getMessage() for more info about fail
    * @throws WrongFileTypeException if the file passed in is not of type .csv
    */
    public int processCsv(File f) throws ReadFailException, WrongFileTypeException {

        if (!f.getName().contains(".csv"))
            throw new WrongFileTypeException(f.getName()+" not of filetype: .csv");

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
        } catch (FileNotFoundException ex){
            throw new ReadFailException("File not found");
        } catch (IndexOutOfBoundsException ie){
            throw new ReadFailException("Error during line parsing: current map may be partially or incorrectly initialised.");
        }
    }

    /**
    * Implements Dijkstra's algorithm to locate the shortest path between two stations; returns
    * HashMap representing singly linked list of the route - routeEnd routeStart routeDuration and
    * routeChangeovers attributes from this class will also be added to the keys of the hashmap, to
    * retrieve extra information
    *
    * @param fromStation the station vertex you would like begin the path finder from
    * @param toStation the station vertex you would like end the path finder at
    * @return a HashMap mapping each vertex to the vertex that comes before it in the route (also
    * @throws StationClosureException when either entered vertex parameters are currently 'closed'
    * @throws NoValidRouteException when a valid route from fromStation to toStation cannot be found.
    * contains line changes)
    */
    public Route searchPath(Integer pathType, Vertex fromStation, Vertex toStation) throws StationClosureException, NoValidRouteException {

        // check if either input stations are closed
        if (closedStations.contains(fromStation)){
            System.out.println("Cannot compute path: "+ fromStation.getName()+" is currently closed");
            throw new StationClosureException(fromStation.getName()+" is currently closed");
        }
        if (closedStations.contains(toStation)){
            System.out.println("Cannot compute path: "+ toStation.getName()+" is currently closed");
            throw new StationClosureException(toStation.getName()+" is currently closed");
        }

        Float VERYFARAWAY = 99999999f;
        Float CHANGEOVERTIME= 2f;

        Integer lineChangePenalty = 99999*pathType; // if searching for the path with least changes,
        // apply a penalty to changing lines, during calculation (but then remove it at the end).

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
        //HashMap<Vertex,Vertex> route = new HashMap<Vertex,Vertex>(stations.size());
        Route route = new Route(stations.size());
        boolean validNeighbourFound;

        attemptsLeft=stations.size();

        //execute Dijkstra's algorithm:
        try{
            while (activeVertex != toStation){ // reset attempts ensures this does not get stuck in a loop

                if (--attemptsLeft <= 0)
                    throw new NoValidRouteException("Tried all available options");

                // update distance to unvisited neighbours
                validNeighbourFound = true;
                for (Graph g: activeVertex.getParentGraphs()){ // for each graph the active vertex is a member of
                    for (Vertex v: g.getVerticies()){ // and for each vertex of that graph
                        if (g.adjacent(activeVertex,v) && !visited.get(v) && !closedStations.contains(v)){ // if that vertex is adjacent to the active vertex AND unvisited AND that station is not closed
 
                            attemptsLeft=stations.size();   // reset search attempts
                            //
                            if (g==activeLine){//if no line change is requied
                            //if the current distanceToSource value for that vertex is higher than the new one we've jsut discovered,
                                Float newDistanceToSource = distanceToSource.get(activeVertex)+g.getEdge(activeVertex,v);
                                if (distanceToSource.get(v)>newDistanceToSource){
                                    //then replace it with the new one
                                    route.put(v,activeVertex);
                                    distanceToSource.put(v,newDistanceToSource);
                                }
                            } else {// if a line change is required
                                Float newDistanceToSource = distanceToSource.get(activeVertex)+g.getEdge(activeVertex,v)+CHANGEOVERTIME+lineChangePenalty;
                                if (distanceToSource.get(v)>newDistanceToSource){
                                    //if a line change is found in the route, add a 'fake' station vertex so when each station is printed,
                                    //the line changes will be too
                                    Vertex changeLinePlaceholder = new Vertex(" ** Take the "+ g.getName() +" line **");

                                    route.put(v,changeLinePlaceholder);
                                    route.put(changeLinePlaceholder,activeVertex);
                                    this.createdChangeOverVerticies.add(changeLinePlaceholder);
                                    distanceToSource.put(v,newDistanceToSource);
                                }
                            }
                        }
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

        }catch(NoValidRouteException ne){
                throw new NoValidRouteException("Cannot identify a valid unvisited neighbour of "+activeVertex.getName()+": "+ne.getMessage());
            }

        //finally, add extra information and data to the route hashmap
        route.start = fromStation;
        route.end = toStation;
        route.changeovers = calculateChangeovers(route);
        route.duration = distanceToSource.get(activeVertex) - ((route.changeovers+1)*lineChangePenalty);

        route.setPositiveTraversal(); // after doing dijkstra's the route will only be mapped to be traversable from end to start, so this reverses that
        return route;
    }
}
