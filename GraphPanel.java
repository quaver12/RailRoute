import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;

public class GraphPanel extends JPanel{

    GraphPlotter plotter;  // handles the logic of turning the graphs to points on a plane
    Dimension size;
    StationMap map;
    float offset = 2f;

    HashMap<Vertex,Point> vertexLocations; // hashmap of each vertex to an actual x y coodinate

    public GraphPanel(StationMap mapIn){
        plotter = new GraphPlotter(mapIn);
        map = mapIn;
        vertexLocations = new HashMap<Vertex,Point>();

        size = this.getSize();
        System.out.println("This graph panel has dimensions: "+getHeight()+"x"+getWidth());

    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        Point p = new Point(0,0);
        int x=0 ,y=0;

        for (Vertex v:map.getStations()){
            if((p = plotter.getPosition(v))!=null){
                x = (int)((offset+p.x())/((2f*offset)+(float)plotter.getGridWidth())*(float)getHeight());
                y = (int)((offset+p.y())/((2f*offset)+(float)plotter.getGridHeight())*(float)getHeight());
            }
            vertexLocations.put(v,new Point(x,y));
        }

        for (Vertex v:map.getStations()){
            g2d.drawOval(vertexLocations.get(v).x(),vertexLocations.get(v).y(),15,15);
        }

    }

    public void redrawGraph(){
        repaint();
    }
}
