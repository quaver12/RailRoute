import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;

public class GraphPlotter extends JPanel {


    ArrayList<Graph> dedicatedRow;
    ArrayList<ArrayList<Vertex>> grid;
    Vertex PaddingtonStation;
    int graphLength;
    StationMap map;
    HashMap<Vertex, Boolean> plottedV;
    HashMap<Graph, Boolean> plottedG;
    HashMap<Vertex, Boolean> checkedV;


    public GraphPlotter(StationMap mapIn){
        PaddingtonStation = new Vertex(""); // "dummy" station, just to serve as padding for grid
        map = mapIn;
        graphLength = 0;
        dedicatedRow = new ArrayList<Graph>();
        grid = new ArrayList<ArrayList<Vertex>>();
        grid.add(new ArrayList<Vertex>()); // initialise only 1 row of grid to begin with

        // Track which verticies have been plotted so far, and which graphs have been fully plotted so far
        plottedV = new HashMap<Vertex, Boolean>();
        for (Vertex v: map.getStations())
            plottedV.put(v,false);

        plottedG = new HashMap<Graph, Boolean>();
        for (Graph g: map.getColouredLines())
            plottedG.put(g,false);

        // Track which verticies have been checked by program (program will only stop when there are not unchecked verticies)
        checkedV = new HashMap<Vertex, Boolean>();
        for (Vertex v: map.getStations())
            checkedV.put(v,false);

        plotInitialRow(); // plot one initial row

        //take a plotted & unchecked vertex
        for (Vertex v: map.getStations())
            if (plottedV.get(v)&&!checkedV.get(v)){
                //for each unplotted graph from that vertex
                for (Graph g: v.getParentGraphs())
                    if (!plottedG.get(g)){
                        //plot that graph
                        System.out.println("Plot that graph frfr");
                        plotGraph(g,v);
                        checkedV.put(v,true);
                    }
            }
        //repeat from that top for to here, until there are no plotted, unchecked vertices

    }

    private void plotInitialRow(){
        int row = 0;
        Graph g = map.getColouredLines().get(0);
        Vertex leaf = new Vertex("");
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
        graphLength += g.getVerticies().size();
        //mark each vertex in this graph as plotted
        for (Vertex v:grid.get(row)){
            System.out.println("- "+v.getName());
            plottedV.put(v,true);
        }
        plottedG.put(g,true);
    }


    public int getX(Vertex v){
        for (ArrayList<Vertex> row: grid)
            for (int i=0;i<row.size();i++)
                if (row.get(i)==v){
                    return i;
                }
        return -1;
    }


    //private void plotGraph(Graph g, int row){
    private void plotGraph(Graph g, Vertex foundVertex1){
        Vertex foundVertex2 = new Vertex("");
        int foundVertex1XVal;

        //need to identify west leaf specifically ->> generally should help plot the map in visually the right way
        //firstly identify foundVertex1 x value <-- will use to compare further right
        //so traverse all plotted verticies for a vertext that both has a greater x value, and belongs to this graph
        //now we have two points, we can traverse from the new vertex (foundVertex2) to a leaf
        //if we did not pass through foundVertex1, then that is the east leaf
        //so traverse for a non-east leaf, leaf
        //either way, we have now found the west leaf (or if there was a problem, then we just use this anyway)

        // identify foundvertex1 x value
        foundVertex1XVal = getX(foundVertex1);

        //identify a vertex with greater x value, belonging to this graph
        for (ArrayList<Vertex> row: grid)
            for (int i=0;i<row.size();i++)
                if (g.getVerticies().contains(row.get(i))&&i>foundVertex1XVal)
                    foundVertex2 = row.get(i);

        //traverse from foundVertex2 to a leaf
        boolean foundVertex1Found = false;
        Vertex searchVert = foundVertex2;
        ArrayList<Vertex> seen = new ArrayList<Vertex>();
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
        Vertex westLeaf = new Vertex("");
        if(foundVertex1Found)
            westLeaf = searchVert;
        else { // traverse the rest of the list until you git a leaf that isn't the east leaf
            for (Vertex v: g.getVerticies())
                if (g.isLeaf(v)&&v!=searchVert){
                    westLeaf = v;
                    break;
            }
        }
        System.out.println("plotGraph() ran succesffully -> West Leaf Identified as "+westLeaf.getName());


/*

        //identify a leaf of g
        Vertex leaf = new Vertex("");

        //row variable begins as the row that this graph is currently on, and may diverge to a different row
        //if the line needs to diverge
        int row = 0;
        //for (each unplotted vertex
        //add the next vertex -> just has to be adjacent and not already in the list
        for (int i = 0 ;i<g.getVerticies().size();i++)
            //locate a unplotted, adjacent (to existing plotted) vertex, not already in the list
            for (Vertex v: g.getVerticies())
                if (!plottedV.get(v)&&g.adjacent(grid.get(row).get(i),v)&&!grid.get(row).contains(v)){ 
                    //if this graph doesn't have a dedicated row, add one
                    if (!dedicatedRow.contains(g)){
                        dedicatedRow.add(g);
                        row = dedicatedRow.lastIndexOf(g);
                        }
                    //then add the vertex to that dedicated row 
                grid.get(row).add(v);
                }

        */

    }











}
