import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TopMenuBar extends JMenuBar{

    private JMenuItem mapImport;
    private JMenuItem walkImport;
    private JMenu file;
    public Gui parent;

    public TopMenuBar(Gui parent){
        this.parent = parent;

        file = new JMenu("File");
        Font f = new Font("Arial", Font.PLAIN, 30);
        Font f2 = new Font("Arial", Font.PLAIN, 50);

        mapImport = new JMenuItem(new AbstractAction("Import map data") {
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                //chooser.setPreferredSize(new Dimension(1000,1000));
                //
                chooser.setFont(f2);

                int returnVal = chooser.showOpenDialog(null);
                if(returnVal == JFileChooser.APPROVE_OPTION) {
                    parent.parent.openMapData(chooser.getSelectedFile());
                }

            }
        });

        walkImport = new JMenuItem(new AbstractAction("Import walking data") {
            public void actionPerformed(ActionEvent e) {
                System.out.println("bam");
                // Button pressed logic goes here
            }
        });

        mapImport.setFont(f);
        walkImport.setFont(f);
        file.setFont(f);

        file.add(mapImport);
        file.add(walkImport);

        add(file);
    }
}
