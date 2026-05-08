import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;

record Point(int x, int y) {}

/**
 * Graph plotting class for mapping raw information about graphs and vertices onto 2d space.
 */
public class GraphPlotter {

    private ArrayList<Graph> dedicatedRow;
    private ArrayList<ArrayList<Vertex>> grid;        //This grid will hold the final x,y mapping of each station
    private Vertex paddingtonStation;
    private StationMap map;

    /**
     * Takes a StationMap, and constructs GraphPlotter.grid based on that information.
     */
    public GraphPlotter(StationMap mapIn){

        paddingtonStation = new Vertex("x"); // "dummy" station, just to serve as padding for grid
        map = mapIn;

        grid = new ArrayList<ArrayList<Vertex>>();                        //this grid will hold the x&y location of each vertex: e.g.:
                                                                          //  x = dummy station(paddington)     s = a station
                                                                          // row: x x s x x x x x
                                                                          // row: s s x x x x x x 
                                                                          // row: x x s s x x x s
                                                                          // row: x x x s s s s x
 
        dedicatedRow = new ArrayList<Graph>();                            // keep track of which row belongs to which graph

        constructGrid();  // maps each station onto the grid based on nearby stations

    }

    private void constructGrid(){

        grid.add(new ArrayList<Vertex>());
        plotInitialRow(); // plot one initial row

        // My algorithm logic to take graphs and place each vertex onto a plane - takes advantage of the fact the graphs are lines and assumes that is the case.

        // step 1 sort and add   -> sort each graph into lists and add them as rows to the grid        
        // step 2 match and pad  -> match duplicate stations across rows & add padding so they are all in the same columns
        // step 3 eliminate bad  -> eliminate duplicate copies of stations -> keep only the station in the lowest row

        //---------------- STEP 1: sort and add -------------------

        for (Graph g:map.getColouredLines()){                                                       // for each graph present in the map
            if (!dedicatedRow.contains(g)){                                                         // if this graph has not yet been plotted
                for(ArrayList<Vertex>referenceRow: grid)                                            // for each already plotted graph (row list)
                    if (commonElementCount(referenceRow.toArray(),g.getVerticies().toArray())>=2){  // if that row and g have at least 2 elements in common
                        plotGraph(g,referenceRow);                                                  // plot graph in reference to that row
                        break;
                    }
            if (!dedicatedRow.contains(g)){                                                         // if this graph has still not been plotted
                 for(ArrayList<Vertex>referenceRow: grid)                                           // do above process again, but just settle for a
                    if (commonElementCount(referenceRow.toArray(),g.getVerticies().toArray())>=1){  // row with 1 element in common
                        plotGraph(g,referenceRow);
                        break;
                }
            }
            if (!dedicatedRow.contains(g))                                                          // if this graph has still not been plotted
                plotGraph(g,grid.get(0));                                                           // just plot it in relation to grid[0]
            }
        }
        //printGrid();

        //---------------- STEP 2: match and pad -------------------

        // add padding before & between stations
        for (ArrayList<Vertex> row1 : grid)
            for (int i=0 ;i<row1.size(); i++)
                for (ArrayList<Vertex> row2 : grid)
                    if (row2!=row1)
                        for (int j=0 ;j<row2.size(); j++)
                            if ((row1.get(i)==row2.get(j))&&row1.get(i)!=paddingtonStation)
                                if (j>i){
                                    int offset = (j-i);
                                    //add padding
                                    for(int n=0; n<offset; n++){
                                        row1.add(i,paddingtonStation);
                                    }
                                }

        // append extra padding to make all rows the same length  -> could be removed to save space? For the minute, helps clarity
        //
        int gridLength = 0;
        //
        for (ArrayList<Vertex>row: grid)                             // identify the longest row
            if (row.size() > gridLength)
                gridLength = row.size();

        int extraRequired;
        for (ArrayList<Vertex> row : grid){   
            extraRequired = (gridLength-row.size());                 //work out how much extra padding each row needs to match
            for(int i=0; i<extraRequired ; i++)                      //add padding
                row.add(row.size(),paddingtonStation); 
        }

        //System.out.println("gridLength = "+gridLength);
        //printGrid();


        //---------------- STEP 3: eliminate bad -------------------

        for (ArrayList<Vertex> row1 : grid)                                     //convert every duplicate element padding
            for (Vertex v1: row1)
                for (ArrayList<Vertex> row2 : grid)
                    if (row2!=row1)
                        for (int i=0 ;i<row2.size();i++)
                            if ((v1==row2.get(i))&&(v1!=paddingtonStation))
                                row2.set(i,paddingtonStation);

        //printGrid();


        //---------------- Secret extra step: elimintate entirely blank rows -------------------
        //
        ArrayList<ArrayList<Vertex>> emptyRows = new ArrayList<ArrayList<Vertex>>(grid.size());  // set every row to being empty initially
        for (int i = 0;i<grid.size();i++){         // emptyRows is a new array, but each element is a reference to a grid element
            emptyRows.add(grid.get(i));
        }

        for (ArrayList<Vertex>row :grid)   // remove every non-empty row from emptyRows
            for (Vertex v : row)
                if (v!=paddingtonStation){
                    emptyRows.remove(row);
                }

        for (ArrayList<Vertex>row : emptyRows){    // remove every row in emptyRows from grid
            grid.remove(row);
        }

        //printGrid();

    }

    private void plotGraph(Graph g, ArrayList<Vertex>referenceRow){
        grid.add(new ArrayList<Vertex>());
        ArrayList<Vertex> sortedList = getSortedListRelativeTo(g, referenceRow);

        dedicatedRow.add(g);

        int row = dedicatedRow.lastIndexOf(g);
        for(Vertex v:sortedList)
            grid.get(row).add(v);

    }

    /**
     * Get how many elements the grid contains vertically.
     * @return the height
     */
    public int getGridHeight(){
        return (grid.size());
    }
    
    /**
     * Get how many elements the plotted grid contains horizontally.
     * @return the width
     */
    public int getGridWidth(){
        return grid.get(0).size();
    }

    /**
     * Find the location of a vertex within the plotted grid
     * @return the x and y location of that vertex within the grid, or null if not present
     */
    public Point getPosition(Vertex v){
        for (int i=0;i<grid.size();i++)
            for (int j=0;j<grid.get(i).size();j++)
                if (grid.get(i).get(j)==v){
                    Point p = new Point(j,i);
                    return p;
            }
        return null;
    }

    // Returns the number of elements that are shared between object lists arr1&2
    private int commonElementCount(Object[] arr1, Object[] arr2){
        int count = 0;
        for(Object i : arr1)
            for(Object j : arr2)
                if(i==j)
                    count++;
        return count;
    }


    /**
     * Print the current grid to the console.
     */
    public void printGrid(){
        System.out.println("Key:");
        for (int i = 0 ; i<map.getStations().size();i++)
            System.out.println(" - "+i+" = "+map.getStations().get(i).getName());
        for (int i=grid.size()-1;i>=0;i--){
            for (Vertex v: grid.get(i)){
                if (v == paddingtonStation)
                    System.out.printf(" x,");
                else
                    System.out.printf("%s,",map.getStations().lastIndexOf(v));
            }
            System.out.println(" -- row "+i+": "+dedicatedRow.get(i).getName()+ " Length: "+grid.get(i).size());
        }
    }


    private void plotInitialRow(){
        int row = 0;
        Graph g = map.getColouredLines().get(0);

        Vertex leaf = new Vertex("");                                                   //identifies aleaf within the graph
        for (Vertex v: g.getVerticies())
            if (g.isLeaf(v)){
                leaf = v;
                break;
            }
        grid.get(row).add(leaf);
                                                                // add the next vertex -> just has to be adjacent and not already in the list
        for (int i = 0 ;i<g.getVerticies().size();i++)
            for (Vertex v: g.getVerticies())
                if (g.adjacent(grid.get(row).get(i),v)&&!grid.get(row).contains(v)){
                    grid.get(row).add(v);
                    break;
                }

        dedicatedRow.add(g);
        //graphLength += g.getVerticies().size();
    }

    /**
     * Assuming graph is a straight line, this method gets a sorted list of its vertices - 
     * it uses another sorted list as reference to estimate which direction the graph will face - 
     * does not guarantee a graph that is oriented the correct direction, but will always return a 
     * a sorted list.
     *
     * @param graphToSort a graph that is assumed to be a straight line
     * @param referenceList an already sorted list that the sort uses to orientate itself
     * @return a sorted list of the graph's vertex elements
     */
    public ArrayList<Vertex> getSortedListRelativeTo(Graph graphToSort, ArrayList<Vertex> referenceList){

        Vertex searchVert = new Vertex("");
        boolean foundLSV = false;

        //locate two vertices that both graphToSort & referenceList contain -> use these to decide direction of sortedList
        Vertex lesserSharedVert = new Vertex ("");
        Vertex greaterSharedVert = new Vertex ("");

        for (Vertex v: graphToSort.getVerticies())
            if(referenceList.contains(v)){
                lesserSharedVert=v;
                break;
            }
        for (Vertex v: graphToSort.getVerticies())
            if(referenceList.contains(v)&&v!=lesserSharedVert){
                greaterSharedVert=v;
                break;
            }

        //account for if they don't contain 2 elements
        //throw error if at least 2 points not shared?
 
        //ensure that greaterSharedVert has a higher x value in the reference list than the lesser shared vert
        int lesserSharedVertX = referenceList.indexOf(lesserSharedVert);
        int greaterSharedVertX = referenceList.indexOf(greaterSharedVert);
        if (lesserSharedVertX>greaterSharedVertX){
            Vertex temp = greaterSharedVert;
            greaterSharedVert=lesserSharedVert;
            lesserSharedVert=temp;
        }

        // WILL HAVE INTERESTING BEHAVIOUR IF SEARCH STARTS ON LEAF
        //now traverse from greaterSharedVert to a leaf
        searchVert = greaterSharedVert;                                    //start at greaterSharedVert
        ArrayList<Vertex> seen = new ArrayList<Vertex>();                  //keep track of which verticies have been searched
        seen.add(searchVert);                                              //
        while (!graphToSort.isLeaf(searchVert)){                           //
            for (Vertex v: graphToSort.getVerticies()){                    //for every vertex in graph graphToSort
                if (graphToSort.adjacent(v,searchVert)&&!seen.contains(v)){//find an adjacent vertex (to the current search vert) that you haven't yet seen
                    searchVert = v;                                        //move to that vertex
                    seen.add(searchVert);                                  //mark the newly visited vertex as seen
                    if (searchVert == lesserSharedVert)                    //and check if you passed lesserSharedVert during your travels
                        foundLSV = true;                                   //
                }
            }                                                              //on completetion we should now have a leaf, and know if we passed 
        }                                                                  //lesserShared vert on the way

        //System.out.println("a leaf was found("+searchVert.getName()+") foundVertex1Found = "+foundVertex1Found);
        Vertex westLeaf = new Vertex("");
        if(foundLSV)                                                   // if we did find the lesserSharedVert, then the leaf we've just
            westLeaf = searchVert;                                     // found is the west leaf
        else {                                                         // if we didn't pass the lesserSharedVert - the leaf we found must be the east leaf
            for (Vertex v: graphToSort.getVerticies())                 // so traverse the rest of the graph
                if (graphToSort.isLeaf(v)&&v!=searchVert){             // and find the only other leaf
                    westLeaf = v;                                      // we'll assume that's the west leaf
                    break;
            }
        }

        //Now traverse all of graphToSort from the west Leaf to another leaf, adding each vertex to the sorted graph
        //
        searchVert = westLeaf;                                             //start at westLeaf
        seen.clear();                                                      //keep track of which verticies have been searched (reduce reuse recyle)
        seen.add(searchVert);                                              //
        while (!graphToSort.isLeaf(searchVert)||(searchVert==westLeaf)){   //
            for (Vertex v: graphToSort.getVerticies()){                    //for every vertex in graph graphToSort
                if (graphToSort.adjacent(v,searchVert)&&!seen.contains(v)){//find an adjacent vertex (to the current search vert) that you haven't yet seen
                    searchVert = v;                                        //move to that vertex
                    seen.add(searchVert);                                  //mark the newly visited vertex as seen
                }
            }                                                              //on completetion seen should now = an ordered list of graphToSort
        }                                                                  //from west to east leaf

        return seen;
    }

}


