import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.beans.EventHandler;


    // LeftBar Todos:
//  - actually make it work when you press search
//  - have "search destination..." be different colour?
//  - private/public perms?

class SearchPanel extends JPanel implements ActionListener, FocusListener, KeyListener, MouseListener{

    public Gui parent;
    private static String fontName = "Arial";
    private static int fontSize = 30;
    private String[] stations;
    private int currentPathPref; //0 for fastest route, 1 for least changeovers

    //top elements
    private Box searchBars;
    private JTextField searchField1;
    private JTextField searchField2;
    private boolean sf1Editted;
    private boolean sf2Editted;
    private JTextField activeSearchField;
    private Color activeSearchFieldColour; // change colour in constructor

    //middle elements
    private JScrollPane listPane;
    private JList<String> stationsList;
    private DefaultListModel<String> listModel;
    private String listSelection;

    //bottom elements
    private Box routePrefs;
    private JRadioButton rb1;
    private JRadioButton rb2;
    private JButton searchB;

    public SearchPanel(String[] stations, Gui parent){
        this.parent = parent;

        activeSearchFieldColour = new Color(201,229,252);
        this.stations = stations;
        Arrays.sort(this.stations); // make sure in alphabetical

        //LeftBar is broken into three vertical sections:
        this.searchBars = searchBarsSetup(); // two search bars to select start and finish stations
        this.listPane = listPaneSetup(); // a list of stations in the middle
        this.routePrefs = routePrefsSetup(); // a button select the bottom

        setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));

        //there may be a better method to do so, but the following dimensions ensure that the 
        //stationsList always fills the screen (vertically), and searchBars + routePrefs are just
        //pushed to the smallest they can
        searchBars.setPreferredSize(new Dimension(500, 100));
        listPane.setPreferredSize(new Dimension(500, 1000000));
        routePrefs.setPreferredSize(new Dimension(500, 100));

        add(searchBars);
        add(listPane);
        add(routePrefs);
    }


    private Box searchBarsSetup(){

        searchField1 = new JTextField(20); 
        searchField2 = new JTextField(20); 
        sf1Editted = false;
        sf2Editted = false;

        searchField1.setText("Search start..."); 
        searchField2.setText("Search destination..."); 

        activeSearchField = searchField1;

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        searchField1.setFont(bodyFont);
        searchField2.setFont(bodyFont);

        Box box = Box.createVerticalBox();
        box.add(searchField1);
        box.add(searchField2);

        //setup listeners
        searchField1.addFocusListener(this);
        searchField2.addFocusListener(this);

        searchField1.addKeyListener(this);
        searchField2.addKeyListener(this);

        return box;
    }

    private JScrollPane listPaneSetup(){

        listModel = new DefaultListModel<String>();

        //read data from array into the list model
        for (String s: stations)
            listModel.addElement(s);

        stationsList = new JList<String>(listModel);
        stationsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        stationsList.addKeyListener(this); // to register if "enter" key is pressed on a selection
        stationsList.addMouseListener(this); // to register if selection is clicked

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        stationsList.setFont(bodyFont);

        JScrollPane pane = new JScrollPane(stationsList);
        return pane;
    }

    private Box routePrefsSetup(){
        //route preferences (radiobuttons)
        rb1 = new JRadioButton("Fastest route");
        rb2 = new JRadioButton("Least changeovers");
        searchB = new JButton("Search...");

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        rb1.setFont(bodyFont);
        rb2.setFont(bodyFont);
        searchB.setFont(bodyFont);

        ButtonGroup bg = new ButtonGroup();
        bg.add(rb1);
        bg.add(rb2);

        rb1.setSelected(true); // set top option to selected by default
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

    // called by mouseListener and KeyListener to fill a search field
    // with the selected entry from the stationsList jList
    private void updateSearchFieldToSelection(){
        activeSearchField.setText(stationsList.getSelectedValue());
    }

    public String getFromSearchField(){
        return searchField1.getText();
    }

    public String getToSearchField(){
        return searchField2.getText();
    }

    private void highlightVerticiesMatchingSearchFields(){
        Vertex sF1Vertex = this.parent.parent.activeMap.getStationWithName(searchField1.getText());
        Vertex sF2Vertex = this.parent.parent.activeMap.getStationWithName(searchField2.getText());
        if (sF1Vertex != null){
            this.parent.mapPane.highlightVertex1(sF1Vertex);
            System.out.println("highlighted a vertex! (sf1)");
        }
        if (sF2Vertex != null){
            this.parent.mapPane.highlightVertex2(sF2Vertex);
            System.out.println("highlighted a vertex! (sf1)");
        }
    }



    @Override
    public void actionPerformed(ActionEvent e){

        if (e.getSource() == rb1)
            currentPathPref = 0;
        if (e.getSource() == rb2)
            currentPathPref = 1;
        if (e.getSource() == searchB){ // search has been clicked
            String fromStation = searchField1.getText();
            String toStation = searchField2.getText();

            if (currentPathPref==0)
                this.parent.parent.fastestPathSearch();
            if (currentPathPref==1)
                this.parent.parent.leastChangesSearch();
        }
    }

    //focusGained and Lost listeners highlight focussed search field
    @Override
    public void focusGained(FocusEvent e) {

        activeSearchField.setBackground(Color.WHITE);

        if (e.getSource()==searchField1)
            activeSearchField=searchField1;
        if (e.getSource()==searchField2)
            activeSearchField=searchField2;

        activeSearchField.setBackground(activeSearchFieldColour);
    }

    @Override
    public void focusLost(FocusEvent e) {
            /*
        if (e.getSource()==searchField1)
            searchField1.setBackground(Color.WHITE);
        if (e.getSource()==searchField2)
            searchField2.setBackground(Color.WHITE);
        */
    }

    @Override
    public void keyTyped(KeyEvent e) {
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
    public void keyReleased(KeyEvent e) {
        if (e.getSource() == stationsList)
                if (e.getKeyCode() == KeyEvent.VK_ENTER){
                    this.updateSearchFieldToSelection();  
                    this.highlightVerticiesMatchingSearchFields();
                    }


        // update jlist to reflect contents of activeSearchField
        if (e.getSource() ==activeSearchField){
            listModel.clear();
            for (String s: stations)
                if (s.toLowerCase().contains(activeSearchField.getText().toLowerCase()))
                    listModel.addElement(s);

            //after that, if search bar is empty add in the search reminder text
            if(0==activeSearchField.getText().compareTo("")){
                if (activeSearchField==searchField1){
                    activeSearchField.setText("Search start...");
                    sf1Editted = false;
                } else if (activeSearchField==searchField2){
                    activeSearchField.setText("Search destination...");
                    sf2Editted = false;
                    activeSearchField.setCaretPosition(0);
                }
            }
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
    public void mouseClicked(MouseEvent e){
        if (e.getSource() == stationsList)
            if (e.getClickCount() == 2){
                this.updateSearchFieldToSelection();
                this.highlightVerticiesMatchingSearchFields();
            }
    }

}
