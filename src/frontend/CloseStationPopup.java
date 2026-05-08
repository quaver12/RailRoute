import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;

public class CloseStationPopup extends JPopupMenu implements MouseListener{

    private SearchPanel parent;
    private JLabel l;
    private int listEntryClicked;

    public CloseStationPopup(SearchPanel parent, int listEntryClicked){
        this.listEntryClicked = listEntryClicked;
        this.parent = parent;

        l = new JLabel("Report "+parent.getListEntryAt(this.listEntryClicked)+" as closed");
        l.setFont( new Font("Arial", Font.PLAIN, 25));

        add(l);
        addMouseListener(this);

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
        //System.out.println(listEntryClicked+"clicked!");

        String stationName = parent.getListEntryAt(this.listEntryClicked);                     //get name of station to be closed
        Vertex station = this.parent.parent.parent.activeMap.getStationWithName(stationName);  //get the actual station vertex
        this.parent.parent.parent.closeStation(station);                                       //close that station
        //System.out.println("closing "+stationName+":"+station);
        this.setVisible(false);

    }

}
