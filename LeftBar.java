import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

class LeftBar extends JPanel{

    private Box searchBars;
    private JScrollPane stationsList;
    private Box routePrefs;

    private String[] stations;

    public LeftBar(String[] stations){
        this.stations = stations;

        //LeftBar is broken into three vertical sections:
        Box searchBars = searchBarsSetup(); // two search bars to select start and finish stations
        JScrollPane stationsList = stationsListSetup(); // a list of stations in the middle
        Box routePrefs = routePrefsSetup(); // a button select the bottom

        setLayout(new BoxLayout(this,1)); //why can't i use Y_AXIS const? ->> just error atm
        add(searchBars);
        add(stationsList);
        add(routePrefs);

    }

    private Box searchBarsSetup(){

        JTextField s1 = new JTextField(20); 
        JTextField s2 = new JTextField(20); 

        Box box = Box.createVerticalBox();
        box.add(s1);
        box.add(s2);

        return box;
    }


    private JScrollPane stationsListSetup(){
        JList l  = new JList(stations);
        JScrollPane pane = new JScrollPane(l);
        return pane;
    }

    private Box routePrefsSetup(){
        //route preferences (radiobuttons)
        JRadioButton b1 = new JRadioButton("Fastest route");
        JRadioButton b2 = new JRadioButton("Least changeovers");

        ButtonGroup bg = new ButtonGroup();
        bg.add(b1);
        bg.add(b2);
        b1.setSelected(true); // set top option to selected by default

        Box box = Box.createVerticalBox();
        box.add(b1);
        box.add(b2);

        //
        return box;
    }

}


