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
    private Route activeRoute;

    //top elements
    private JLabel header;

    //middle elements
    private JScrollPane listPane;
    private JList<String> routeList;
    private DefaultListModel<String> listModel;

    //bottom elements
    private JLabel footer;

    public RoutePanel(Gui parent){
        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        this.parent = parent;

        //rightBar is broken into three vertical sections:
        this.header = new JLabel("Once you search for a journey, the route will be displayed here."); // two search bars to select start and finish stations
        this.header.setFont(bodyFont);

        this.listPane = listPaneSetup(); // a list of stations in the middle
        
        this.footer = new JLabel("Once you search for a journey, extra details will be displayed here."); // a button select the bottom
        this.footer.setFont(bodyFont);

        setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));

        //there may be a better method to do so, but the following dimensions ensure that the 
        //stationsList always fills the screen (vertically), and searchBars + routePrefs are just
        //pushed to the smallest they can
        header.setPreferredSize(new Dimension(200, 300));
        listPane.setPreferredSize(new Dimension(500, 1000000));
        footer.setPreferredSize(new Dimension(500, 100));

        add(header);
        add(listPane);
        add(footer);
    }

    private JScrollPane listPaneSetup(){
        listModel = new DefaultListModel<String>();
        listModel.addElement("bingo");

        routeList = new JList<String>(listModel);
        routeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        routeList.setFont(bodyFont);

        JScrollPane pane = new JScrollPane(routeList);
        return pane;
    }

    public void updateInfo(Route r){
        listModel.clear();
        updateInfoPart(r, r.end);
        header.setText("Journey from "+r.start.getName()+" to "+r.end.getName());
        footer.setText("Duration: "+r.duration+" minutes with "+r.changeovers+" changeover(s)");
    }

    private void updateInfoPart(Route r, Vertex fromStation){
        if (r.get(fromStation) != null)
            updateInfoPart(r, r.get(fromStation));
        listModel.addElement(" - "+fromStation.getName());
        //System.out.println(" - "+ fromStation.getName());
    }
/*
    public void printRoute(Route route){
        printRoutePart(route, route.end);
    }

    //only called from printRoute -> just done recursively to flip the way it prints the stations
    private void printRoutePart(Route r, Vertex fromStation){
        if (r.get(fromStation) != null)
            printRoutePart(r, r.get(fromStation));
        System.out.println(" - "+ fromStation.getName());
    }
*/




}
