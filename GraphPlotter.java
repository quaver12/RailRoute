import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;

public class GraphPlotter extends JPanel {


    ArrayList<Graph> predominantLine;
    ArrayList<ArrayList<Vertex>> grid;
    StationMap map;
    HashMap<Vertex, Boolean> plottedV;
    HashMap<Graph, Boolean> plottedG;
    HashMap<Vertex, Boolean> checkedV;

    public GraphPlotter(StationMap mapIn){

        map = mapIn;
        predominantLine = new ArrayList<Graph>();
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

        //now take a plotted vertex
        for (Vertex v: map.getStations())
            if (plottedV.get(v)&&!checkedV.get(v))
                ;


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
        predominantLine.add(g);
        //mark each vertex in this graph as plotted
        for (Vertex v:grid.get(row)){
            System.out.println("- "+v.getName());
            plottedV.put(v,true);
        }
        plottedG.put(g,true);
    }

    private void addRowAbove(){


    }

}
