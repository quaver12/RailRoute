import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TopMenuBar extends JMenuBar{

    private JMenuItem mapImport;
    private JMenuItem walkImport;
    private JMenu file;

    public TopMenuBar(){

        file = new JMenu("File");
        Font f = new Font("Arial", Font.PLAIN, 30);

        mapImport = new JMenuItem("Import map data");
        walkImport = new JMenuItem("Import walking data");

        mapImport.setFont(f);
        walkImport.setFont(f);
        file.setFont(f);

        file.add(mapImport);
        file.add(walkImport);

        add(file);
    }
}
