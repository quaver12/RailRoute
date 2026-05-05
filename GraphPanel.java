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
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;

        calculatePositions();
        drawSimpleEdges(g2d);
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
    private void drawSimpleEdges(Graphics2D g2d){
        BasicStroke stroke = new BasicStroke(5);
        g2d.setStroke(stroke);
        g2d.setColor(Color.GRAY);

        for(Graph l : map.getColouredLines())
            for(Vertex v1: l.getVerticies())
                for(Vertex v2: l.getVerticies())
                    if (l.adjacent(v1,v2))
                        g2d.drawLine(vertPos.get(v1).x(),vertPos.get(v1).y(),vertPos.get(v2).x(),vertPos.get(v2).y());
    }

    private void drawColoredEdges(Graphics2D g2d){
        float lineThickness = 5;
        BasicStroke stroke = new BasicStroke(lineThickness);
                                                                                 //when drawing coloured lines between the stations we'll need to 
                                                                                 //offset the y value of the line a little amount to see each line being drawn
        int linesDrawn=0;

        g2d.setStroke(stroke);
        g2d.setColor(Color.GRAY);


        for (Vertex v1 : map.getStations()){
            int lineAmt = v1.getParentGraphs().size();
            float yOffset = ((lineThickness/2)*(float)((lineAmt/2)-1));
            for (Vertex v2 : map.getStations()){
                linesDrawn = 0;
                if (map.adjacent(v1,v2)){
                    float v1Y = vertPos.get(v1).y()-yOffset;
                    float v2Y = vertPos.get(v2).y()-yOffset;
                    int newV1Y = (int) (v1Y+(linesDrawn*lineThickness));
                    int newV2Y = (int) (v2Y+(linesDrawn*lineThickness));
                    g2d.drawLine(vertPos.get(v1).x(),newV1Y,vertPos.get(v2).x(),newV1Y);
                    linesDrawn++;
                }
            }
        }
/*

        for(Graph g : map.getColouredLines())
            for(Vertex v1: g.getVerticies()){
                int lineAmt = v1.getParentGraphs().size();
                yOffset = vertPos.get(v1).y()-((lineThickness/2)*((lineAmt/2)-1));
                for(Vertex v2: g.getVerticies()){
                    linesDrawn = 0;
                    if (g.adjacent(v1,v2)){

                        g2d.drawLine(vertPos.get(v1).x(),vertPos.get(v1).y(),vertPos.get(v2).x(),vertPos.get(v2).y());
                    }
                }
            }
        */
    }










}
