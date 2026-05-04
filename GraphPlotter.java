import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;

public class GraphPlotter extends JPanel {


    ArrayList<Graph> predominantLine;
    ArrayList<ArrayList<Vertex>> grid;

    public GraphPlotter(StationMap mapIn){

        predominantLine = new ArrayList<Graph>();
        grid = new ArrayList<ArrayList<Vertex>>();
        grid.add(new ArrayList<Vertex>()); // initialise only 1 row of grid to begin with

        int row = 0;
        for (Graph g: mapIn.getColouredLines()) {
            //find a leaf within that graph
            Vertex leaf = new Vertex("");
            for (Vertex v: g.getVerticies()){
                if (g.isLeaf(v)){
                    leaf = v;
                    break;
                }
            }
            grid.get(row).add(leaf);
            // add the next vertex -> just has to be adjacent and not already in the list
            for (int i = 0 ;i<g.getVerticies().size();i++){
                for (Vertex v: g.getVerticies()){
                    //System.out.println(g.adjacent(grid.get(row).get(i),v));
                    //System.out.println(g.adjacent(grid.get(row).get(i),v));
                    if (g.adjacent(grid.get(row).get(i),v)&&!grid.get(row).contains(v)){
                        grid.get(row).add(v);
                        break;
                    }
                }
            }

            for (Vertex v:grid.get(row))
                System.out.println("- "+v.getName());

            break;
        }
    }

}
