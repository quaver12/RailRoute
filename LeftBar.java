import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

class LeftBar extends JPanel{
 //textfield
    //textfield
    //list
    //radiobuttons
    private JList stationsJList;
    private Box routePrefs;

    private String[] stations;

    public LeftBar(String[] stations){
        this.stations = stations;

        //top serach bar
        //stations list
        Box routePrefs = routePrefsSetup();
        JList stationsJList =  stationsJListSetup();

        add(routePrefs);
        add(stationsJList);


    }

    public JList stationsJListSetup(){

        JList list = new JList(stations);
        return list;
    }

    public Box routePrefsSetup(){
        //route preferences (radiobuttons)
        JRadioButton b1 = new JRadioButton("Fastest route");
        JRadioButton b2 = new JRadioButton("Least changeovers");

        ButtonGroup bg = new ButtonGroup();
        bg.add(b1);
        bg.add(b2);
        b1.setSelected(true); // set top option to selected by default

        Box box1 = Box.createVerticalBox();
        box1.add(b1);
        box1.add(b2);

        //
        return box1;
    }

}


