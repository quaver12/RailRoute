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

    HashMap<Vertex,Point> vertPos; // hashmap of each vertex to an actual x y coodinate

    public GraphPanel(StationMap mapIn){
        plotter = new GraphPlotter(mapIn);
        map = mapIn;
        vertPos = new HashMap<Vertex,Point>();

        size = this.getSize();
        System.out.println("This graph panel has dimensions: "+getHeight()+"x"+getWidth());

    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;

        calculatePositions();
        //draw them onto the panel
        drawEdges(g2d);
        drawVerticies(g2d);
    }

    private void calculatePositions(){
        Point p = new Point(0,0);
        int x=0 ,y=0;

        // calculate the x and y positions on the screen of every vertex
        for (Vertex v:map.getStations()){
            if((p = plotter.getPosition(v))!=null){
                x = (int)((offset+p.x())/((2f*offset)+(float)plotter.getGridWidth())*(float)getHeight());
                y = (int)((offset+p.y())/((2f*offset)+(float)plotter.getGridHeight())*(float)getHeight());
            }
            vertPos.put(v,new Point(x,y));
        }
    }

    private void drawVerticies(Graphics2D g2d){
        g2d.setColor(Color.BLUE);
        int d = 20;
        for (Vertex v:map.getStations()){
            g2d.fillOval(vertPos.get(v).x()-(d/2),vertPos.get(v).y()-(d/2),d,d);
        }
    }


    //simple color draw edges atm
    private void drawEdges(Graphics2D g2d){
        BasicStroke stroke = new BasicStroke(5);
        g2d.setStroke(stroke);
        g2d.setColor(Color.GRAY);

        for(Graph l : map.getColouredLines())
            for(Vertex v1: l.getVerticies())
                for(Vertex v2: l.getVerticies())
                    if (l.adjacent(v1,v2))
                        g2d.drawLine(vertPos.get(v1).x(),vertPos.get(v1).y(),vertPos.get(v2).x(),vertPos.get(v2).y());
    }













}
