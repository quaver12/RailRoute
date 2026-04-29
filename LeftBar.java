import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;


    // LeftBar Todos:
//  - make list alphabetical?
//  - select one search bar at time
//  - you can click option in list


class LeftBar extends JPanel implements ActionListener {

    private static String fontName = "Arial";
    private static int fontSize = 30;

    private String[] stations;
    private int currentPathPref; //0 for fastest route, 1 for least changeovers

    private Box searchBars;

    private JScrollPane listPane;
    private JList stationsList;

    private Box routePrefs;
    private JRadioButton rb1;
    private JRadioButton rb2;
    private JButton searchB;


    //private Font bodyFont;


    public LeftBar(String[] stations){

        this.stations = stations;

        //LeftBar is broken into three vertical sections:
        this.searchBars = searchBarsSetup(); // two search bars to select start and finish stations
        this.listPane = listPaneSetup(); // a list of stations in the middle
        this.routePrefs = routePrefsSetup(); // a button select the bottom

        setLayout(new BoxLayout(this,1)); //why can't i use Y_AXIS const? ->> just error atm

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

        JTextField s1 = new JTextField(20); 
        JTextField s2 = new JTextField(20); 

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        s1.setFont(bodyFont);
        s2.setFont(bodyFont);

        Box box = Box.createVerticalBox();
        box.add(s1);
        box.add(s2);

        return box;
    }

    private JScrollPane listPaneSetup(){

        stationsList = new JList(stations);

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

    public void actionPerformed(ActionEvent e){

        if (e.getSource() == rb1)
            currentPathPref = 0;
        if (e.getSource() == rb2)
            currentPathPref = 1;
        if (e.getSource() == searchB)
            System.out.println("currentPathPref = "+currentPathPref);

    }

}


