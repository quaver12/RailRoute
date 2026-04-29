import javax.swing.*;
import java.awt.*;
import java.util.*;

public class Gui{

    public Gui(StationMap map){
        JFrame frame = new JFrame();

        JPanel fullPane = new JPanel();
        JPanel mapPane  = new JPanel();
        JPanel routePane = new JPanel();
        LeftBar chooserPane = new LeftBar(map.getStationNames());

        BorderLayout layout = new BorderLayout();

        //chooserPane
   
        fullPane.setLayout(layout);
        fullPane.add("West", chooserPane);
        fullPane.add("Center", mapPane);
        fullPane.add("East", routePane);

        JButton b = new JButton("Press!"); 

        frame.setContentPane(fullPane);
        //chooserPane.add(b);
        frame.setTitle("Test");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        frame.pack();
        frame.setVisible(true);

    }

}

