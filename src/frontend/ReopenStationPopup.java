import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * The small pop up that appears when you right click a station in the bottom bar
 */
public class ReopenStationPopup extends JPopupMenu implements MouseListener{

    private StationClosurePanel parent;
    private JLabel l;
    private int listEntryClicked;

    public ReopenStationPopup(StationClosurePanel parent, int listEntryClicked){
        this.listEntryClicked = listEntryClicked;
        this.parent = parent;

        l = new JLabel("Remove "+this.parent.getListEntryAt(this.listEntryClicked)+" from closed stations");
        l.setFont( new Font("Arial", Font.PLAIN, 25));

        addMouseListener(this);
        add(l);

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
        System.out.println("reopen station!");
        String stationName = parent.getListEntryAt(this.listEntryClicked);                     //get name of station to be closed
        Vertex station = this.parent.parent.parent.activeMap.getStationWithName(stationName);  //get the actual station vertex
        this.parent.parent.parent.reopenStation(station);                                       //close that station
        //System.out.println("closing "+stationName+":"+station);
        this.setVisible(false);
    }

}
