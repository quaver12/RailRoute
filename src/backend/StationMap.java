import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;


class NoValidRouteException extends Exception {
    public NoValidRouteException (String m) {
        super(m);  
    }
}


class StationClosureException extends Exception {
    public StationClosureException (String m) {
        super(m);  
    }
}


/**
* The StationMap class represents a map of train/tram stations. This map can contain multiple different tram/railway lines,
* and stations are able to be added to multiple lines at once. This class also has methods to compute different paths between
* the stations.
*/
public class StationMap{


    //constants for searchpath()
    public static Integer FASTEST = 0; 
    public static Integer LEASTCHANGES = 1;

    private int attemptsLeft;

    private ArrayList<Vertex> stations;
    private ArrayList<Graph> colouredLines;
    private ArrayList<Vertex> createdChangeOverVerticies;
    private ArrayList<Vertex> closedStations;

    /**
    * Class Constructor - takes the filepath to a .csv file and creates a map of stations and
    * train/tram lines connecting them.
    *
    * @param filePath the file path to the .csv to be imported into the StationMap
    */
    public StationMap() {
        stations = new ArrayList<Vertex>();
        colouredLines = new ArrayList<Graph>();
        closedStations = new ArrayList<Vertex>();
        createdChangeOverVerticies = new ArrayList<Vertex>();

        //used to identify extra info once a route has been calculated (e.g. shortestPath)
        //routeStart = new Vertex("routeStart");
        //routeEnd = new Vertex("routeEnd");
        //routeDuration = new Vertex("routeDuration");
        //routeDuration = new Vertex("routeChangeovers");

        //for future: should I do this using return codes, or should I be throwing exceptions?
        //
        /*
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

        */
        //printStations();
        //for (Graph g : colouredLines)
            //g.print();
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

    public boolean adjacent(Vertex v1, Vertex v2){
        for (Graph g: getColouredLines())
            if (g.adjacent(v1,v2))
                return true;
        return false;
    }

    public boolean isLeaf(Vertex vertex){
        Vertex allowedNeighbour = new Vertex("placeholder");
        int neighbourCount = 0;
        for (Graph g: colouredLines)
            for (Vertex v: g.getVerticies())
                if (g.adjacent(vertex,v)){
                    if (neighbourCount == 0){
                        allowedNeighbour = vertex;
                        neighbourCount++;
                    } else if (vertex == allowedNeighbour)
                        ;
                    else 
                        return false;
                }
        if (neighbourCount != 1) 
            return false;
        return true;
    }


    /**
    * Takes a .csv file input and processes it, identifying each station, edge, and coloured Line
    * in it and adding them to to this object (edge format in csv:"station1,station2,journey time"
    * - colouredLine fomat in csv: "colour,,").
    *
    * @param f the .csv file containing map data
    * @return 0 on success reading entire file, 1 if one or more lines of the csv have failed to be read in correctly, or -1 on fail
    */
    public int processCsv(File f){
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
    */
    public void printRoute(Route route){
        printRoutePart(route, route.end);
        System.out.println("Journey from "+route.start.getName()+" to "+route.end.getName());
        System.out.println("Duration: "+route.duration+" minutes with "+route.changeovers+" changeover(s)");
    }

    //only called from printRoute -> just done recursively to flip the way it prints the stations
    private void printRoutePart(Route r, Vertex fromStation){
        if (r.get(fromStation) != null)
            printRoutePart(r, r.get(fromStation));
        System.out.println(" - "+ fromStation.getName());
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

        System.out.println("gothere!");

        //finally, add extra information and data to the route hashmap
        route.start = fromStation;
        route.end = toStation;
        route.changeovers = calculateChangeovers(route);
        route.duration = distanceToSource.get(activeVertex) - ((route.changeovers+1)*lineChangePenalty);

        route.setPositiveTraversal(); // after doing dijkstra's the route will only be mapped to be traversable from end to start, so this reverses that
        return route;
    }

    public void closeStation(Vertex v){
        this.closedStations.add(v);
    }

    public void reopenStation(Vertex v){
        this.closedStations.remove(v);
    }

    //pretty sure this is hugely inefficent, but it should
    //only ever have to be ran once for each route being made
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
}


