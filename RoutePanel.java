import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;


    // LeftBar Todos:
//  - actually make it work when you press search
//  - have "search destination..." be different colour?
//  - private/public perms?

class RoutePanel extends JPanel {

    public Gui parent;
    private static String fontName = "Arial";
    private static int fontSize = 30;
    private HashMap<Vertex,Vertex> route;

    //top elements
    private JLabel header;

    //middle elements
    private JScrollPane listPane;
    private JList<String> stationsList;
    private DefaultListModel<String> listModel;
    private String listSelection;

    //bottom elements
    private JLabel footer;

    public RoutePanel(Gui parent){
        this.parent = parent;

        //rightBar is broken into three vertical sections:
        this.header = headerSetup(); // two search bars to select start and finish stations
        //this.listPane = listPaneSetup(); // a list of stations in the middle
        //this.footer = footerSetup(); // a button select the bottom

        setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));

        //there may be a better method to do so, but the following dimensions ensure that the 
        //stationsList always fills the screen (vertically), and searchBars + routePrefs are just
        //pushed to the smallest they can
        header.setPreferredSize(new Dimension(500, 100));
        //listPane.setPreferredSize(new Dimension(500, 1000000));
        //footerSetup.setPreferredSize(new Dimension(500, 100));

        add(header);
        //add(listPane);
        //add(footerSetup);
    }


    private JLabel headerSetup(){
        //String text = "Journey from "+ route.get(this.parent.parent.activeMap.routeStart)+" to "+route.get(this.parent.parent.activeMap.routeEnd)+":";

        return new JLabel("text");
        //return new JLabel(text);
    }
/*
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

    private JLabel footerSetup(){





       return fullBox;
    }
*/
    public void updateInfo(){
    


    }
}
