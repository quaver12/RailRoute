import javax.swing.*;
import java.awt.*;

public class Gui{

    public Gui(){
        JFrame frame = new JFrame();

        JPanel fullPane = new JPanel();
        JPanel chooserPane= new JPanel();
        JPanel mapPane  = new JPanel();
        JPanel routePane = new JPanel();


        BorderLayout layout = new BorderLayout();

        //chooserPane
        //textfield
        //textfield
        //list
        //radiobuttons
        JRadioButton routePrefs = new JRadioButton();
        ButtonGroup G = new ButtonGroup();
        chooserPane.add("South", routePrefs);


        fullPane.setLayout(layout);
        fullPane.add("West", chooserPane);
        fullPane.add("Center", mapPane);
        fullPane.add("East", routePane);

        JButton b = new JButton("Press!"); 

        frame.setContentPane(fullPane);
        //chooserPane.add(b);
        frame.setTitle("Test");
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 

    }
}

