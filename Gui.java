import javax.swing.*;
import java.awt.*;
import java.util.*;

public class Gui{
    
    public SearchPanel leftBar;
    public RoutePanel rightBar;
    public GraphPanel mapPane;
    public RouteApp parent;

    public Gui(StationMap map, RouteApp parent){
        this.parent = parent;
        JFrame frame = new JFrame();

        JPanel fullPane= new JPanel();
        fullPane.setLayout(new BorderLayout());

        leftBar= new SearchPanel(map.getStationNames(),this);
        mapPane  = new GraphPanel(map);
        rightBar= new RoutePanel(this);

        //leftBar.setPreferredSize(new Dimension(500, 1100));
        //mapPane.setPreferredSize(new Dimension(200, 100));
        //rightBar.setPreferredSize(new Dimension(200, 100));

        fullPane.add(leftBar,BorderLayout.LINE_START);
        fullPane.add(mapPane,BorderLayout.CENTER);
        fullPane.add(rightBar,BorderLayout.LINE_END);

        frame.setContentPane(fullPane);
        //chooserPane.add(b);
        frame.setTitle("RailRoute");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        frame.pack();
        frame.setVisible(true);

        //mapPane.repaint();
    }

    public String getFromSearchField(){
        return leftBar.getFromSearchField();
    }

    public String getToSearchField(){
        return leftBar.getToSearchField();
    }

}
