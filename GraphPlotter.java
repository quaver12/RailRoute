import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;

public class GraphPlotter extends JPanel {


    ArrayList<Graph> dedicatedRow;
    ArrayList<ArrayList<Vertex>> grid;
    StationMap map;
    HashMap<Vertex, Boolean> plottedV;
    HashMap<Graph, Boolean> plottedG;
    HashMap<Vertex, Boolean> checkedV;

    public GraphPlotter(StationMap mapIn){

        map = mapIn;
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
                    plotGraph(g);
                    }
            }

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
        //mark each vertex in this graph as plotted
        for (Vertex v:grid.get(row)){
            System.out.println("- "+v.getName());
            plottedV.put(v,true);
        }
        plottedG.put(g,true);
    }

    private void plotGraph(Graph g, int row){
        //row variable begins as the row that this graph is currently on, and may diverge to a different row
        //if the line needs to diverge

        //for (each unplotted vertex
        //add the next vertex -> just has to be adjacent and not already in the list
        for (int i = 0 ;i<g.getVerticies().size();i++)
            //locate a unplotted, adjacent (to existing plotted) vertex, not already in the list
            for (Vertex v: g.getVerticies())
                if (!plotted.get(v)&&g.adjacent(grid.get(row).get(i),v)&&!grid.get(row).contains(v)){ 
                    //if this graph doesn't have a dedicated row, add one
                    if (!dedicatedRow.contains(g)){
                        dedicatedRow.add(g);
                        row = dedicatedRow.lastIndexOf(g);
                        }
                    //then add the vertex to that dedicated row 
                grid.get(row).add(v);
                }

    }











}
