import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;
import java.lang.reflect.*;
import java.awt.geom.*; // for affine transform

public class GraphPanel extends JPanel{

    GraphPlotter plotter;  // handles the logic of turning the graphs to points on a plane
    Dimension size;
    StationMap map;
    float offset = 1f;

    Vertex highlightedVertex1;
    Vertex highlightedVertex2;
    Route highlightedRoute;

    ArrayList<Vertex> closedStations;

    HashMap<Vertex,Point> vertPos; // hashmap of each vertex to an actual x y coodinate

    public GraphPanel(){
        size = this.getSize();
    }

    public void drawMap(StationMap map){
        this.map = map;

        plotter = new GraphPlotter(map);
        vertPos = new HashMap<Vertex,Point>();

        highlightedVertex1 = null;
        highlightedVertex2 = null;
        highlightedRoute = null;
        closedStations = new ArrayList<Vertex>();

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        try{
            calculatePositions();
            //drawSimpleEdges(g2d);
            drawColouredEdges(g2d);
            drawVerticies(g2d);

            drawHighlightedRoute(g2d);
            drawHighlightedVertices(g2d);
            drawClosedStations(g2d);
        } catch(NullPointerException ne){
            //System.out.println("unable to draw graph");
            g2d.setFont(new Font("Arial", Font.BOLD, 100));
            g2d.setColor(new Color(224,224,224));
            g2d.drawString("Unable to load map", getWidth()/2-490, getHeight()/2);
        }

        g2d.dispose();

    }


    private void calculatePositions(){
        Point p = new Point(0,0);
        int x=0 ,y=0;

        // calculate the x and y positions on the screen of every vertex
        for (Vertex v:map.getStations()){
            if((p = plotter.getPosition(v))!=null){
                //x = (int)((offset+p.x())/((float)plotter.getGridWidth())*(float)getWidth());
                //y = (int)((offset+p.y())/((float)plotter.getGridHeight())*(float)getHeight());
                x = (int)((offset+p.x())/(offset+(float)plotter.getGridWidth())*(float)getWidth());
                y = (int)((offset+p.y())/(offset+(float)plotter.getGridHeight())*(float)getHeight());
            }
            vertPos.put(v,new Point(x,y));
        }
    }

    private void drawVerticies(Graphics2D g2d){
        //System.out.println("drawingVerticies");
        int d=20;
        int vX=0;
        int vY=0;

        //AffineTransform at = new AffineTransform();
        //at.setToRotation(Math.toRadians(90), 80, 100);
        //g2.setTransform(at);

        g2d.setColor(Color.BLACK);
        //g2d.rotate(Math.toRadians(90), 100, 100); // so the 
        g2d.setFont(new Font("Arial", Font.BOLD, 24));

        for (Vertex v:map.getStations()){
            vX = vertPos.get(v).x();
            vY = vertPos.get(v).y();         // get x&y positions of station
            g2d.fillOval(vX-(d/2),vY-(d/2),d,d);                      // draw each station as a circle
            //
            drawVerticalString(g2d, v.getName(), vX+(d/2), vY-d);          // add the station name just above
            //g2d.drawString(v.getName(), vX-d, vY-d);          // add the station name just above
        }
        //g2d.rotate(Math.toRadians(90), 100, 100); // so the 
    }


    private void drawVerticalString(Graphics2D g2d, String s, int x, int y){
            AffineTransform saveTransform = g2d.getTransform(); // save the previous transform

            g2d.translate(x,y);              //transform and rotate the entire grid to where you want the text drawn
            g2d.rotate(-Math.PI / 2);

            g2d.drawString(s, 0, 0);         //0,0 will now be where you want the text drawn

            g2d.setTransform(saveTransform); // restore the previous transform
    }


    //simple color draw edges atm
    private void drawSimpleEdges(Graphics2D g2d){
        BasicStroke stroke = new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        g2d.setStroke(stroke);
        g2d.setColor(Color.GRAY);

        for(Graph l : map.getColouredLines())
            for(Vertex v1: l.getVerticies())
                for(Vertex v2: l.getVerticies())
                    if (l.adjacent(v1,v2))
                        g2d.drawLine(vertPos.get(v1).x(),vertPos.get(v1).y(),vertPos.get(v2).x(),vertPos.get(v2).y());
    }

    private void drawColouredEdges(Graphics2D g2d){
        float lineThickness = 10;
        BasicStroke stroke = new BasicStroke(lineThickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

        g2d.setStroke(stroke);
        //g2d.setColor(Color.GRAY);

        for (Vertex v1 : map.getStations())
            for (Vertex v2 : map.getStations())
                if(map.adjacent(v1,v2))
                    //drawSimpleLinesBetween(v1,v2,g2d);
                    drawColouredLinesBetween(g2d,v1,v2,lineThickness);

    }

    private void drawColouredLinesBetween(Graphics2D g2d, Vertex v1, Vertex v2, float lineThickness){

        ColorMatcher cm = new ColorMatcher();

        // identify the common graphs of both verticies
        ArrayList<Graph> commonGraphs = new ArrayList<Graph>();
        for(Graph g : v1.getParentGraphs())
            if (v2.isMemberOf(g))
                commonGraphs.add(g);

        //the y offset can now be calculated (the amount above / below the vertex point we'll start to draw the 1st line from)
        float yOffset = ((lineThickness/2)*(float)((commonGraphs.size()/2)-1));
        float v1Y = vertPos.get(v1).y()-yOffset;  // adjust the y cooordinates of v1&2, by the y offset
        float v2Y = vertPos.get(v2).y()-yOffset;

        for(int i = 0 ;i<commonGraphs.size(); i++){
            int newV1Y = (int) (v1Y+(i*lineThickness));    // then draw each line, but increase the y value by (lineThickness) 
            int newV2Y = (int) (v2Y+(i*lineThickness));    // each time you do

            g2d.setColor(cm.extractColor(commonGraphs.get(i).getName()));   //change colour depending on which graph is being drawn
            g2d.drawLine(vertPos.get(v1).x(),newV1Y,vertPos.get(v2).x(),newV2Y);

        }
    }

    private void drawSimpleLinesBetween(Graphics2D g2d, Vertex v1, Vertex v2){
        g2d.drawLine(vertPos.get(v1).x(),vertPos.get(v1).y(),vertPos.get(v2).x(),vertPos.get(v2).y());
    }

    private void drawHighlightedVertices(Graphics2D g2d){
        int d=30;
        int vX = 0 ;
        int vY = 0 ;
        //System.out.println("highlightVertex called!");
        Vertex v;

        g2d.setColor(Color.WHITE);

        if (null!=(v = highlightedVertex1)){
            vX = vertPos.get(v).x();
            vY = vertPos.get(v).y();
            g2d.fillOval(vX-(d/2),vY-(d/2),d,d);
        }
        if (null!=(v = highlightedVertex2)){
            vX = vertPos.get(v).x();
            vY = vertPos.get(v).y();
            g2d.setColor(Color.WHITE);
            g2d.fillOval(vX-(d/2),vY-(d/2),d,d);

        }

    }

    private void drawHighlightedRoute(Graphics2D g2d){
        drawHighlightedRoutePart(g2d,true);
        drawHighlightedRoutePart(g2d,false);
    }

    private void drawHighlightedRoutePart(Graphics2D g2d,boolean drawBorderOnly){

        int lineThickness = 25;

        BasicStroke stroke = new BasicStroke(lineThickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        BasicStroke bStroke = new BasicStroke(lineThickness+10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

        Color lineColor = Color.BLACK;
        Color border = Color.WHITE;

        ColorMatcher cm = new ColorMatcher();

        if(this.highlightedRoute==null)  //highlightedRoute be null when this class is constructed, 
            return;                      //so this ensures this method will not run the first time round
        Vertex v1 = highlightedRoute.start;
        Vertex v2 = highlightedRoute.get(v1);

        while (v1!=highlightedRoute.end){ // traverseing route
            try{
                if(drawBorderOnly){
                    g2d.setColor(border);                       //draw white line outline
                    g2d.setStroke(bStroke);
                    drawSimpleLinesBetween(g2d, v1, v2);
                } else{
                    g2d.setColor(lineColor);                    //then coloured inside
                    g2d.setStroke(stroke);
                    drawSimpleLinesBetween(g2d, v1, v2);
                }

                v1 = v2;
                v2 = highlightedRoute.get(v2);

            }catch(NullPointerException e){ // this will be thrown whenever the route entry is just a "change lines" label
                                            // which will have data about what colour the line should be.

                lineColor=cm.extractColor(v2.getName());
                v2 = highlightedRoute.get(v2); // skip v2 to the next entry and change the line colour
            }
        }

    }


    private void drawClosedStations(Graphics2D g2d){
        BasicStroke stroke = new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        g2d.setStroke(stroke);
        g2d.setColor(Color.RED);
        int crossSize = 10;
        int vX=0, vY=0;
        for (Vertex v : closedStations){
            vY = vertPos.get(v).y();
            vX = vertPos.get(v).x();
            g2d.drawLine(vX-crossSize,vY-crossSize,vX+crossSize,vY+crossSize);
            g2d.drawLine(vX-crossSize,vY+crossSize,vX+crossSize,vY-crossSize);
        }
    }


    public void highlightVertex1(Vertex v){
        highlightedVertex1 = v;
        repaint();
    }

    public void highlightVertex2(Vertex v){
        highlightedVertex2 = v;
        repaint();
    }

    public void highlightRoute(Route r){
        this.highlightedRoute = r;
        repaint();
    }

    public void closeStation(Vertex v){
        this.closedStations.add(v);
        repaint();
    }

    public void reopenStation(Vertex v){
        this.closedStations.remove(v);
        repaint();
    }
}
