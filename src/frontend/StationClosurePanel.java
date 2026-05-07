import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.*;


public class StationClosurePanel extends JPanel{

    private JScrollPane listPane;
    private JList<String> stationsList;
    private DefaultListModel<String> listModel;
    private String listSelection;

    public StationClosurePanel(){

        String fontName = "Arial";
        int fontSize = 30;

        listModel = new DefaultListModel<String>();
        listModel.addElement("bingo");
        listModel.addElement("testing");
        listModel.addElement("woo");

        stationsList = new JList<String>(listModel);
        stationsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        stationsList.setLayoutOrientation(stationsList.HORIZONTAL_WRAP);
        stationsList.setVisibleRowCount(1);

        Font bodyFont = new Font(fontName, Font.PLAIN, fontSize);
        stationsList.setFont(bodyFont);

        JScrollPane scrollPane = new JScrollPane(stationsList);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

        setLayout(new BorderLayout());
        add(scrollPane,BorderLayout.CENTER);

    }

}
