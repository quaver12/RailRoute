import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;


    // LeftBar Todos:
//  - make list alphabetical?
//  - make list resize, not serach bar with window resize
//  - select one search bar at time
//  - you can click option in list
//
//  - "find journey" button


class LeftBar extends JPanel{

    private Box searchBars;
    private JScrollPane stationsList;
    private Box routePrefs;

    private static String fontName = "Arial";
    private static int fontSize = 30;

    //private Font bodyFont;

    private String[] stations;

    public LeftBar(String[] stations){

        this.stations = stations;

        //LeftBar is broken into three vertical sections:
        Box searchBars = searchBarsSetup(); // two search bars to select start and finish stations
        JScrollPane stationsList = stationsListSetup(); // a list of stations in the middle
        Box routePrefs = routePrefsSetup(); // a button select the bottom

        setLayout(new BoxLayout(this,1)); //why can't i use Y_AXIS const? ->> just error atm

        //there may be a better method to do so, but the following dimensions ensure that the 
        //stationsList always fills the screen (vertically), and searchBars + routePrefs are just
        //pushed to the smallest they can
        searchBars.setPreferredSize(new Dimension(500, 100));
        stationsList.setPreferredSize(new Dimension(500, 1000000));
        routePrefs.setPreferredSize(new Dimension(500, 100));

        add(searchBars);
        add(stationsList);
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
        //box.setPreferredSize(new Dimension(200, 50)); not working yet

        return box;
    }

    private JScrollPane stationsListSetup(){

        JList l  = new JList(stations);

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        l.setFont(bodyFont);

        JScrollPane pane = new JScrollPane(l);
        return pane;
    }

    private Box routePrefsSetup(){
        //route preferences (radiobuttons)
        JRadioButton b1 = new JRadioButton("Fastest route");
        JRadioButton b2 = new JRadioButton("Least changeovers");
        JButton searchB = new JButton("Search...");

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        b1.setFont(bodyFont);
        b2.setFont(bodyFont);
        searchB.setFont(bodyFont);

        ButtonGroup bg = new ButtonGroup();
        bg.add(b1);
        bg.add(b2);
        b1.setSelected(true); // set top option to selected by default

        Box radioButtons = Box.createVerticalBox();
        radioButtons.add(b1);
        radioButtons.add(b2);

        Box fullBox = Box.createHorizontalBox();
        fullBox.add(radioButtons);
        fullBox.add(searchB);

        return fullBox;
    }
}


