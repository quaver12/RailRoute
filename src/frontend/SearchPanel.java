import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.beans.EventHandler;

/**
 * A search panel contains 3 elements: search bars at the top for searching station names, a scrollable list in the middle to easily see possible stations, and a small selection of buttons at the bottom for selecting certain preferences about the route, and an all important search button.
 * It also implements event listeners so the elements are able to be interacted with, and interact with the rest of RailRoute.
 *
 */
public class SearchPanel extends JPanel implements ActionListener, FocusListener, KeyListener, MouseListener{
    // all event listeners can be found at the bottom of file


    /**
     * The Gui instance this object was created by. Useful for action listeners to talk different parts of RailRoute.
     */
    public Gui parent; 

    private static String fontName = "Arial";
    private static int fontSize = 30;
    private String[] stations;
    private int currentPathPref; //0 for fastest route, 1 for least changeovers

    //top elements
    private Box searchBars;
    private JTextField searchField1;//top searchbar
    private JTextField searchField2;//botton searchbar
    private boolean sf1Editted;
    private boolean sf2Editted;
    private JTextField activeSearchField;
    private Color activeSearchFieldColour; // change colour in constructor

    //middle elements
    private JScrollPane listPane;
    private JList<String> stationsList;
    private DefaultListModel<String> listModel;
    private String listSelection;

    public CloseStationPopup menu; // for handling rightclickign list -> to report station closure

    //bottom elements
    private Box routePrefs;
    private JRadioButton rb1;
    private JRadioButton rb2;
    private JButton searchB;


    /**
     * Creates all three elements of the search panel (search bars, list and buttons)
     *
     * @param stations the list of all station names (e.g. obtained by calling StationMap.getStationNames())
     * @param parent the Gui that created this object (helpful so user input with this Gui element can speak with the backend)
     */
    public SearchPanel(Gui parent){
        this.parent = parent;
        this.stations = new String[0];

        activeSearchFieldColour = new Color(201,229,252);
                                                //LeftBar is broken into three vertical sections:
        this.searchBars = searchBarsSetup();    // two search bars to select start and finish stations
        this.listPane = listPaneSetup();        // a list of stations in the middle
        this.routePrefs = routePrefsSetup();    // a button select the bottom

        setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));

        //there may be a better method to do so, but the following dimensions ensure that the 
        //stationsList always fills the screen (vertically), and searchBars + routePrefs are just
        //pushed to the smallest they can be
        this.searchBars.setPreferredSize(new Dimension(500, 100));
        this.listPane.setPreferredSize(new Dimension(500, 1000000));
        this.routePrefs.setPreferredSize(new Dimension(500, 100));

        add(searchBars);
        add(listPane);
        add(routePrefs);
    }

    /**
     * Load information about a new StationMap into the SearchPanel
     * @param map map to load
     */
    public void loadMap(StationMap map){
        this.stations = map.getStationNames();
        Arrays.sort(this.stations);             // make sure list stations appears alphabetical in scroll pane
        refreshList();
    }

    private Box searchBarsSetup(){                                  //top segment

        searchField1 = new JTextField(20); 
        searchField2 = new JTextField(20); 
        sf1Editted = false;                                         //false if user currently has entered no text into searchbar: key realsed&typed listeners
        sf2Editted = false;                                         //use to to know when to fill search bar with reminder text

        activeSearchField = searchField1;                           //so JList knows which search bar to edit when clicking on an entry

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        searchField1.setFont(bodyFont);
        searchField2.setFont(bodyFont);
 
        searchField1.setText("Search start...");                    //reminder text
        searchField2.setText("Search destination...");

        Box box = Box.createVerticalBox();                          //stack the search bars vertically
        box.add(searchField1);
        box.add(searchField2);

        //setup listeners
        searchField1.addFocusListener(this);                        //used to change which search bar is highlighted so it is clear to user
        searchField2.addFocusListener(this);                        //which one is currently being editted

        searchField1.addKeyListener(this);                          //used to update JList to match current search entry + filling search
        searchField2.addKeyListener(this);                          //fields with reminder text

        return box;
    }

    private JScrollPane listPaneSetup(){                            //middle segment

        listModel = new DefaultListModel<String>();                 //String[] stations (class attribute) already holds each of the stations
        for (String s: this.stations)                               // so listModel maintains which of those stations are currently being
            listModel.addElement(s);                                // displayed by the JList -> starts off containing all

        stationsList = new JList<String>(listModel);
        stationsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        stationsList.addKeyListener(this);                          // to register if "enter" key is pressed on a selection
        stationsList.addMouseListener(this);                        // to register if selection is clicked

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        stationsList.setFont(bodyFont);

        JScrollPane pane = new JScrollPane(stationsList);
        return pane;
    }

    private Box routePrefsSetup(){                                  //bottom third -> allows user to select route preferences + importantly the search button

        rb1 = new JRadioButton("Fastest route");                    //make buttons
        rb2 = new JRadioButton("Least changeovers");
        searchB = new JButton("Search...");

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        rb1.setFont(bodyFont);
        rb2.setFont(bodyFont);
        searchB.setFont(bodyFont);

        ButtonGroup bg = new ButtonGroup();                         //ensures that only 1 radio button can be on at a time
        bg.add(rb1);
        bg.add(rb2);

        rb1.setSelected(true);                                      // set top option to selected by default
        this.currentPathPref = 0;

        Box radioButtons = Box.createVerticalBox(); 
        radioButtons.add(rb1);
        radioButtons.add(rb2);

        Box fullBox = Box.createHorizontalBox();
        fullBox.add(radioButtons);
        fullBox.add(searchB);

        rb1.addActionListener(this);
        rb2.addActionListener(this);
        searchB.addActionListener(this);

        return fullBox;
    }

    /**
     *
     */
    public void refreshList(){
        searchField1.setText("");
        searchField1.setText("");
        listSyncToSearchField();
        searchField1.setText("Search start...");                    //reminder text
        searchField2.setText("Search destination...");
    }


    /**
     * Update the list to only contain elements that the active search field could be searching for.
     */
    public void listSyncToSearchField(){
        listModel.clear();                                                              //clear the JList model each time the user types a key
            for (String s: stations)
                if (s.toLowerCase().contains(activeSearchField.getText().toLowerCase()))    //refill it with every entry that could match the current 
                    listModel.addElement(s);                                                //searchField contents

            if(0==activeSearchField.getText().compareTo("")){                               //after that, if search bar is empty 
                if (activeSearchField==searchField1){                                       //then add back in the search reminder text
                    activeSearchField.setText("Search start...");
                    sf1Editted = false;                                                     //resetting editted variables
                } else if (activeSearchField==searchField2){
                    activeSearchField.setText("Search destination...");
                    sf2Editted = false;
                    activeSearchField.setCaretPosition(0);                                  //and the cursor position
                }
            }
    }

    // called by mouseListener and KeyListener to fill a search field
    // with the selected entry from the stationsList jList
    private void updateSearchFieldToSelection(){
        activeSearchField.setText(stationsList.getSelectedValue());
    }

    /**
     * Get the entry of the displayed JList closest to an index
     * @param index the location of the JList entry to get
     */
    public String getListEntryAt(int index){
        return listModel.getElementAt(index);
    }

    /**
     * Identifies the current contents of the top search
     * bar ("Search start..."): useful when search button is pressed.
     *
     * @return the contents of the 'from' search bar
     */
    public String getFromSearchField(){
        return searchField1.getText();
    }

    /**
     * Identifies the current contents of the bottom search
     * bar ("Search destination..."): useful when search button is pressed.
     *
     * @return the contents of the 'to' search bar
     */
    public String getToSearchField(){
        return searchField2.getText();
    }

    // if this is being used in parallel with a MapPanel for visually graphic a map,
    // this method will cause the map to highligh the vertices with names matching
    // the contents of the current searchField.
    //
    // might be worth adding error checking to see if the mapPane instance actually exists
    private void highlightVerticiesMatchingSearchFields(){
        //
        // ADD ERROR CHECKING HERE
        //
        //
        Vertex sF1Vertex = this.parent.parent.activeMap.getStationWithName(searchField1.getText());
        Vertex sF2Vertex = this.parent.parent.activeMap.getStationWithName(searchField2.getText());
        if (sF1Vertex != null){
            this.parent.mapPane.highlightVertex1(sF1Vertex);
        }
        if (sF2Vertex != null){
            this.parent.mapPane.highlightVertex2(sF2Vertex);
        }
    }

    // ------------------------------------------------------ EVENT LISTENERS ------------------------------------------------------

    @Override
    public void actionPerformed(ActionEvent e){      // handles search preference radiobuttons being selected & search button being clicked

        if (e.getSource() == rb1)                                   //"fastest route" being selected
            currentPathPref = 0;
        if (e.getSource() == rb2)                                   //"least changes" being selected
            currentPathPref = 1;
        if (e.getSource() == searchB){                              // search button being clicked
            if (currentPathPref==0)
                this.parent.parent.fastestPathSearch();                     // causes appropriate search method of RailApp to be called
            if (currentPathPref==1)
                this.parent.parent.leastChangesSearch();
        }
    }

    @Override
    public void focusGained(FocusEvent e) {                    // handles highlighting & un highlighting of appropriate searchField

        activeSearchField.setBackground(Color.WHITE);

        if (e.getSource()==searchField1)
            activeSearchField=searchField1;
        if (e.getSource()==searchField2)
            activeSearchField=searchField2;

        activeSearchField.setBackground(activeSearchFieldColour);
    }

    @Override // some overrides just necessary so I can implement the rest of the listener
    public void focusLost(FocusEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {             // handles deleting reminder text when user starts to type
        //
        // notable removes reminder text before the typed characters get added to the searchfields
        if (e.getSource()==searchField1&&!sf1Editted){
            searchField1.setText("");
            sf1Editted = true;
        }
        if (e.getSource()==searchField2&&!sf2Editted){
            searchField2.setText("");
            sf2Editted = true;
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
            }

    @Override
    public void keyReleased(KeyEvent e) {  // handles enter being pressed while using the JList & the JList shrinking to match the search field as user types
        if (e.getSource() == stationsList)
                if (e.getKeyCode() == KeyEvent.VK_ENTER){                          //(the same as double clicking)pressing enter while using the stations 
                    this.updateSearchFieldToSelection();                           //JList causes the active search field to fill with the enters selection
                    this.highlightVerticiesMatchingSearchFields();                 //causes the correct vertex to highlight on the visual map
                    }

        if (e.getSource() == activeSearchField){                                   // update jlist to reflect contents of activeSearchField
            listSyncToSearchField();
        }
    }

    @Override
    public void mousePressed(MouseEvent e){
    }
    @Override
    public void mouseReleased(MouseEvent e){
    }
    @Override
    public void mouseEntered(MouseEvent e){
    }
    @Override
    public void mouseExited(MouseEvent e){
    }

    @Override
    public void mouseClicked(MouseEvent e){                     //handles double clicking on a JList entry (does same as pressing enter)
        if (e.getSource() == stationsList)
            if (e.getClickCount() == 2){                                       //if it was a double click
                this.updateSearchFieldToSelection();                           //make the current search field match the double clicked selection
                this.highlightVerticiesMatchingSearchFields();                 //cause the correct vertex to highlight on the visual map
            }
            if (SwingUtilities.isRightMouseButton(e)){                         //if it was a right click
                int listEntryClicked = stationsList.locationToIndex(e.getPoint());
                //System.out.println(listEntryClicked);
                menu = new CloseStationPopup(this, listEntryClicked);                              //deploy the little pop up menu
                menu.show(stationsList,e.getX(),e.getY()+10);   
            }
    }
}
