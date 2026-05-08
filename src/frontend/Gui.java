import javax.swing.*;
import java.awt.*;
//import java.util.*;

/**
 * The swing GUI front end of RailRoute - contains a left search panel for searching stations,
 * a right panel for seeing routes once calculated, and a centre pane for a graph visualiser.
 *
 * @param map the map to be visualised & interacted with
 * @parent the RouteApp that created this object
*/
public class Gui{

    public JFrame frame;
    public SearchPanel leftBar; //all of these extend JPanel
    public RoutePanel rightBar;
    public GraphPanel mapPane;
    public JPanel middleBar;
    public StationClosurePanel bottomBar;
    public TopMenuBar menuBar;

    public RouteApp parent; // useful when methods in this class want to call methods higher in the heirearchy


    /**
     * Initialise the gui and start a window with blank components (no map data).
     *
     * @param parent the object that created this Gui
     */
    public Gui(RouteApp parent){
        this.parent = parent;
        frame = new JFrame();
        JPanel fullPane= new JPanel();                          // to hold the three sub-panes
        fullPane.setLayout(new BorderLayout());

        leftBar = new SearchPanel(this);                         //holds the search bar & station list
        rightBar = new RoutePanel(this);                         //holds the route when the user searches for one
        middleBar = new JPanel();                                //holds the graph visuals and station closure info
        menuBar = new TopMenuBar(this);

        mapPane = new GraphPanel();
        bottomBar = new StationClosurePanel(this);

        middleBar.setLayout(new BorderLayout());
        middleBar.add(mapPane,BorderLayout.CENTER);
        middleBar.add(bottomBar,BorderLayout.PAGE_END);

        fullPane.add(leftBar,BorderLayout.LINE_START);          //sort out each pane's location
        fullPane.add(middleBar,BorderLayout.CENTER);
        fullPane.add(rightBar,BorderLayout.LINE_END);

        frame.setContentPane(fullPane);                         //package everything up & make visible
        frame.setTitle("RailRoute");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        frame.setJMenuBar(menuBar);
        frame.pack();
        frame.setVisible(true);
    }

    /**
     * Refresh each necessary part of the gui to show the map
     * @param map the map to display
     */
    public void loadMap(StationMap map){
        leftBar.loadMap(map);
        mapPane.drawMap(map);
        bottomBar.emptyStationClosures();
    }

    /**
     * Makes a small popup/alert message to provide information to the user.
     * @param messageIn the message to display
     */
    public void makePopup(String messageIn){
        JOptionPane alert = new JOptionPane();
        alert.showInternalMessageDialog(null, messageIn, "RailRoute", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Identifies the current contents of the top search
     * bar ("Search start..."): useful when search button is pressed.
     *
     * @return the contents of the 'from' search bar
     */
    public String getFromSearchField(){
        return leftBar.getFromSearchField();
    }

    /**
     * Identifies the current contents of the bottom search
     * bar ("Search destination..."): useful when search button is pressed.
     *
     * @return the contents of the 'to' search bar
     */
    public String getToSearchField(){
        return leftBar.getToSearchField();
    }

}
