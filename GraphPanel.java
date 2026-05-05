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

    public GraphPanel(StationMap mapIn){
        plotter = new GraphPlotter(mapIn);
        map = mapIn;

        size = this.getSize();
        System.out.println("This graph panel has dimensions: "+getHeight()+"x"+getWidth());

    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        Point p = new Point(0,0);
        float x=0f ,y=0f;

        for (Vertex v:map.getStations()){
            if((p = plotter.getPosition(v))!=null){
                x = (offset+p.x())/((2f*offset)+(float)plotter.getGridWidth())*(float)getHeight();
                y = (offset+p.y())/((2f*offset)+(float)plotter.getGridHeight())*(float)getHeight();
            }
            System.out.println("g2d.drawOval("+x+","+y+",30,30");
            g2d.drawOval((int)x,(int)y,15,15);
        }

    }

    public void redrawGraph(){
        repaint();
    }
}
