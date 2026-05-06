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

    //Graphics2D g2d;

    HashMap<Vertex,Point> vertPos; // hashmap of each vertex to an actual x y coodinate

    public GraphPanel(StationMap mapIn){

        plotter = new GraphPlotter(mapIn);
        map = mapIn;
        vertPos = new HashMap<Vertex,Point>();

        size = this.getSize();

        highlightedVertex1 = null;
        highlightedVertex2 = null;

    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);


        System.out.println("painting");
        Graphics2D g2d = (Graphics2D) g;

        calculatePositions();
        //drawSimpleEdges(g2d);
        drawColouredEdges(g2d);
        drawVerticies(g2d);

        drawHighlightedVertices(g2d);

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
        System.out.println("drawingVerticies");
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
            drawVerticalString(g2d, v.getName(), vX-d, vY-d);          // add the station name just above
            //g2d.drawString(v.getName(), vX-d, vY-d);          // add the station name just above
        }
        //g2d.rotate(Math.toRadians(90), 100, 100); // so the 
    }

    /*
    //https://docs.oracle.com/javase/tutorial/2d/advanced/transforming.html
    private void drawVerticalString(Graphics2D g2d, String s, int x, int y){
            System.out.println("drawVerticalString("+s+", "+x+", "+y);
            // this method is really inefficient and feels a bit hacy, but does get the job done
            // if I get more time, try and write a different one

            AffineTransform saveTransform = g2d.getTransform(); // save the previous transform
            AffineTransform rotateTransform = saveTransform.getQuadrantRotateInstance(3,x,y);

            g2d.setTransform(rotateTransform); // restore the previous transform
            //AffineTransform perpendicular = new AffineTransform();
            g2d.drawString(s, x, y+580);
            //g2d.drawString(s, x, y);
            g2d.setTransform(saveTransform); // restore the previous transform
    }
    */
    //https://docs.oracle.com/javase/tutorial/2d/advanced/transforming.html
    private void drawVerticalString(Graphics2D g2d, String s, int x, int y){
            //System.out.println("drawVerticalString("+s+", "+x+", "+y);
            // this method is really inefficient and feels a bit hacy, but does get the job done
            // if I get more time, try and write a different one

            AffineTransform saveTransform = g2d.getTransform(); // save the previous transform
            AffineTransform rotateTransform = new AffineTransform();
            rotateTransform.setToRotation(Math.toRadians(270), x, y);

            g2d.setTransform(rotateTransform); // restore the previous transform
            //AffineTransform perpendicular = new AffineTransform();
            g2d.drawString(s, x, y+580);
            //g2d.drawString(s, x, y);
            //g2d.drawString(s, x, y);
            g2d.setTransform(saveTransform); // restore the previous transform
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

    private void drawColouredEdges(Graphics2D g2d){
        float lineThickness = 10;
        BasicStroke stroke = new BasicStroke(lineThickness);

        g2d.setStroke(stroke);
        //g2d.setColor(Color.GRAY);

        for (Vertex v1 : map.getStations())
            for (Vertex v2 : map.getStations())
                if(map.adjacent(v1,v2))
                    //drawSimpleLinesBetween(v1,v2,g2d);
                    drawColouredLinesBetween(g2d,v1,v2,lineThickness);

    }

    private void drawColouredLinesBetween(Graphics2D g2d, Vertex v1, Vertex v2, float lineThickness){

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

            //change colour depending on which graph is being drawn?
            setBestMatchingColour(g2d, commonGraphs.get(i).getName());
            g2d.drawLine(vertPos.get(v1).x(),newV1Y,vertPos.get(v2).x(),newV2Y);

        }
    }


    private void setBestMatchingColour(Graphics2D g2d, String in){
        for (int i = 0 ; i<in.length() ; i++){
            try{
                Field field = Class.forName("java.awt.Color").getField(in.substring(i));
                Color color = (Color)field.get(null);
                g2d.setColor(color);
                return;
            } catch (Exception e) {
                ;
            } 
        g2d.setColor(Color.BLACK);
        }
    }

    private void drawSimpleLinesBetween(Graphics2D g2d, Vertex v1, Vertex v2){
        g2d.drawLine(vertPos.get(v1).x(),vertPos.get(v1).y(),vertPos.get(v2).x(),vertPos.get(v2).y());
    }

    private void drawHighlightedVertices(Graphics2D g2d){
        int d=30;
        int vX = 0 ;
        int vY = 0 ;
        g2d.setColor(Color.WHITE);
        System.out.println("highlightVertex called!");
        Vertex v;

        if (null!=(v = highlightedVertex1)){
            vX = vertPos.get(v).x();
            vY = vertPos.get(v).y();
            g2d.fillOval(vX-(d/2),vY-(d/2),d,d);
        }

        if (null!=(v = highlightedVertex2)){
            vX = vertPos.get(v).x();
            vY = vertPos.get(v).y();
            g2d.fillOval(vX-(d/2),vY-(d/2),d,d);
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


}
