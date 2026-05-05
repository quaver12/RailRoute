import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;

public class GraphPlotter extends JPanel {


    ArrayList<Graph> dedicatedRow;
    ArrayList<ArrayList<Vertex>> grid;
    Vertex paddingtonStation;
    //int graphLength;
    StationMap map;
    //HashMap<Vertex, Boolean> plottedV;
    //HashMap<Graph, Boolean> plottedG;
    //HashMap<Vertex, Boolean> checkedV;


    public GraphPlotter(StationMap mapIn){

        paddingtonStation = new Vertex("x"); // "dummy" station, just to serve as padding for grid
        map = mapIn;

        grid = new ArrayList<ArrayList<Vertex>>();                                        //this grid will hold the x&y location of each vertex: e.g.:
                                                                                          //  x = dummy station(paddington) s = a station
                                                                                          // row: x x s x x x x x
                                                                                          // row: s s x x x x x x 
                                                                                          // row: x x s s x x x s
                                                                                          // row: x x x s s s s x
        dedicatedRow = new ArrayList<Graph>();                                            // keep track of which row belongs to which graph

        // Track which verticies have been plotted so far, and which graphs have been fully plotted so far
        //plottedV = new HashMap<Vertex, Boolean>();
        //for (Vertex v: map.getStations())
        //    plottedV.put(v,false);

        //plottedG = new HashMap<Graph, Boolean>();
        //for (Graph g: map.getColouredLines())
        //    plottedG.put(g,false);

        // Track which verticies have been checked by program (program will only stop when there are not unchecked verticies)
        //checkedV = new HashMap<Vertex, Boolean>();
        //for (Vertex v: map.getStations())
        //    checkedV.put(v,false);

        grid.add(new ArrayList<Vertex>());
        plotInitialRow(); // plot one initial row

        printGrid();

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
        printGrid();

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
        int gridLength = 0;                                      // identify the longest row
        //
        for (ArrayList<Vertex>row: grid)
            if (row.size() > gridLength)
                gridLength = row.size();

        int extraRequired;
        for (ArrayList<Vertex> row : grid){
            extraRequired = (gridLength-row.size());
            for(int i=0; i<extraRequired ; i++)
                row.add(row.size(),paddingtonStation);
        }

        System.out.println("gridLength = "+gridLength);
        printGrid();


        //---------------- STEP 3: eliminate bad -------------------

        for (ArrayList<Vertex> row1 : grid)
            for (Vertex v1: row1)
                for (ArrayList<Vertex> row2 : grid)
                    if (row2!=row1)
                        for (int i=0 ;i<row2.size();i++)
                            if ((v1==row2.get(i))&&(v1!=paddingtonStation))
                                row2.set(i,paddingtonStation);

        printGrid();

    }

    private void plotGraph(Graph g, ArrayList<Vertex>referenceRow){
        System.out.println("plotting graph");
        grid.add(new ArrayList<Vertex>());
        ArrayList<Vertex> sortedList = getSortedListRelativeTo(g, referenceRow);

        dedicatedRow.add(g);

        int row = dedicatedRow.lastIndexOf(g);
        for(Vertex v:sortedList)
            grid.get(row).add(v);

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

/*
    public int getX(Vertex v){
        for (ArrayList<Vertex> row: grid)
            for (int i=0;i<row.size();i++)
                if (row.get(i)==v){
                    return i;
                }
        return -1;
    }
    */

/*
    //private void plotGraph(Graph g, int row){
    private void plotGraph(Graph g, Vertex foundVertex1){

        // absolutely evil method, don't touch it

        if(plottedG.get(g))
            return;

        Vertex foundVertex2 = new Vertex("");
        int foundVertex1XVal;
        System.out.println("ran: plotGraph("+g.getName()+","+foundVertex1.getName()+")");

        //need to identify west leaf specifically ->> generally should help plot the map in visually the right way
        //firstly identify foundVertex1 x value <-- will use to compare further right
        //so traverse all plotted verticies for a vertext that both has a greater x value, and belongs to this graph
        //now we have two points, we can traverse from the new vertex (foundVertex2) to a leaf
        //if we did not pass through foundVertex1, then that is the east leaf
        //so traverse for a non-east leaf, leaf
        //either way, we have now found the west leaf (or if there was a problem, then we just use this anyway)
        
        Vertex searchVert = new Vertex("");
        ArrayList<Vertex> seen = new ArrayList<Vertex>();
        boolean foundVertex1Found = false;
        try { // try and identify a west leaf
    
            // identify foundvertex1 x value
            foundVertex1XVal = getX(foundVertex1);

            System.out.println("foundVertex1XVal = "+foundVertex1XVal);

            //identify a vertex with greater x value, belonging to this graph
            for (ArrayList<Vertex> row: grid)
                for (int i=0;i<row.size();i++)
                    if (g.getVerticies().contains(row.get(i))&&i>foundVertex1XVal)
                        foundVertex2 = row.get(i);

            System.out.println("foundVertex2 identified as: "+foundVertex2.getName());

            //need to account foudnvertex2
            //
            //traverse from foundVertex2 to a leaf
            //
            searchVert = foundVertex2;
            seen.add(searchVert);
            while (!g.isLeaf(searchVert)){
                for (Vertex v: g.getVerticies()){
                    if (g.adjacent(v,searchVert)&&!seen.contains(v)){
                        searchVert = v;
                        seen.add(searchVert);
                        if (searchVert == foundVertex1)
                            foundVertex1Found = true;
                    }
                }
            }

            System.out.println("a leaf was found("+searchVert.getName()+") foundVertex1Found = "+foundVertex1Found);
        } catch(Exception e){
            System.out.println("error in finding west leaf-will use any leaf");
        }

        Vertex westLeaf = new Vertex("");
        if(foundVertex1Found)
            westLeaf = searchVert;
        else { // traverse the rest of the list until you get a leaf that isn't the east leaf
            System.out.println("that was not the west leaf: converting to west leaf");
            for (Vertex v: g.getVerticies())
                if (g.isLeaf(v)&&v!=searchVert){
                    westLeaf = v;
                    break;
            }
        }
        
        System.out.println("plotGraph() ran succesffully -> West Leaf Identified as "+westLeaf.getName());

        //now we have the west leaf identified, we can finally begin to add the vertices of g to the array

        // create a new row for unplotted point to be added to IF ONE DOESNT ALREADY EXIST
        if (!dedicatedRow.contains(g)){
            dedicatedRow.add(g); 
            grid.add(new ArrayList<Vertex>());
        }
        int row = dedicatedRow.lastIndexOf(g);
        // and add the west leaf as element 0 IF IT HASNT BEEN PLOTTED
        if (!plottedV.get(westLeaf))
            grid.get(row).add(westLeaf);
        else
            grid.get(row).add(paddingtonStation); // if it is plotted, add padding

        seen.clear(); // reduce reuse recyle
        seen.add(westLeaf);

        searchVert = westLeaf;
        //then for each vertex in g (IN ORDER)
        for (int i = 0;i<g.getVerticies().size();i++){
            //locate the next adjacent & unseen vertex
            for (Vertex v: g.getVerticies())
                if(g.adjacent(searchVert,v)&&!seen.contains(v)){
                    searchVert = v;
                    break;
                } // TODO account for leaf?
            seen.add(searchVert);

            if(!plottedV.get(searchVert)){ // if it isn't plotted,add this vertex to grid row
                grid.get(row).add(searchVert);
            }else{ // if it is plotted, we may need to add some padding to make it look nice!
                System.out.println("may need to adjust whole grid row. Ich bin kaputt");
                System.out.println("current vert = "+searchVert.getName());
                //for (ArrayList<Vertex>test:grid)
                    //System.out.printf("%s",test.get(getX(searchVert)));
                System.out.println("searchVert x = "+i+" plotted x = "+getX(searchVert));

                if (i<getX(searchVert)){ // if this row is behind the plotted rows

                    int offset = (getX(searchVert)-i);
                    for (int j = 0 ; j<offset;j++){ // adjust this row
                        grid.get(row).add(0,paddingtonStation);
                        i++;
                    }

                }else if (i>getX(searchVert)){ // if the plotted rows are behind this row
                    int offset = i-getX(searchVert);
                    for (int j = 0 ; j< offset;j++) // adjust everysingle one of the plotted rows
                        for (ArrayList<Vertex> plottedRow: grid)
                            if (plottedRow!=grid.get(row))
                                plottedRow.add(0,paddingtonStation);
                }

                System.out.println("adjusted!");
                System.out.println("searchVert x = "+i+" plotted x = "+getX(searchVert));
            }
            plottedV.put(searchVert,true);
        }
        plottedG.put(g,true);

        for (ArrayList<Vertex>printRow:grid){
            System.out.println("NewGrid:");
            for (Vertex v: printRow)
                System.out.printf("%s, ",v.getName());
            System.out.println("");
        }

    }
*/

    /**
     * Assuming graph is a straight line, this method gets a sorted list of its vertices. 
     * It uses another sorted list as reference to estimate which direction the graph will face.
     * Does not guarantee a graph that is oriented the correct direction, but will always return a 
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
