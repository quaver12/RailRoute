import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;


public class StationClosurePanel extends JPanel implements MouseListener{

    public Gui parent;

    public ReopenStationPopup menu;

    private JScrollPane listPane;
    private JList<String> stationsList;
    private DefaultListModel<String> listModel;
    private String listSelection;

    public StationClosurePanel(Gui parent){
        this.parent = parent;

        String fontName = "Arial";
        int fontSize = 30;

        listModel = new DefaultListModel<String>();

        stationsList = new JList<String>(listModel);
        stationsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        stationsList.setLayoutOrientation(stationsList.HORIZONTAL_WRAP);
        stationsList.setVisibleRowCount(1);
        stationsList.addMouseListener(this);

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        stationsList.setFont(bodyFont);

        JScrollPane scrollPane = new JScrollPane(stationsList);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);


        Box labels = Box.createVerticalBox(); 
        JLabel label1 = new JLabel("Right click a station in left list to report");
        JLabel label2 = new JLabel("station closure or here to reopen it. Closures: ");
        label1.setFont(new Font(fontName, Font.PLAIN, fontSize-3));
        label2.setFont(new Font(fontName, Font.PLAIN, fontSize-3));
        labels.add(label1);
        labels.add(label2);

        setLayout(new BorderLayout());
        add(scrollPane,BorderLayout.CENTER);
        add(labels,BorderLayout.LINE_START);


    }

    public void emptyStationClosures(){
        listModel.clear();
    }

    public void closeStation(Vertex v){
        if(!listModel.contains(v.getName()))
            listModel.addElement(v.getName());
    }

    public void reopenStation(Vertex v){
        listModel.removeElement(v.getName());
    }

    public String getListEntryAt(int index){
        return listModel.getElementAt(index);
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
        if (SwingUtilities.isRightMouseButton(e)){                                              //if it was a right click
            int listEntryClicked = stationsList.locationToIndex(e.getPoint());
            menu = new ReopenStationPopup(this, listEntryClicked);                              //deploy the little pop up menu
            menu.show(stationsList,e.getX()+50,e.getY()-50);
        }
    }

}
