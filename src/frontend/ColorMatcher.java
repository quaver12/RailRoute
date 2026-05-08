import java.awt.Color;
import java.lang.String;
import java.util.HashMap;

/**
 * Helps for converting strings to Colors, and strings containing colors within them, to colors.
 */
public class ColorMatcher{

    private HashMap<String,Color> colorMap;

    /*
     *Class constructor
     */
    public ColorMatcher(){
        //I'm sure there hash got to be a better method of doing this, but I do not 
        //yet know how - this works and is better than a giant switch statement
        colorMap = new HashMap<String,Color>();
        colorMap.put("lightblue",new Color(148, 245, 252));
        colorMap.put("light_blue",new Color(148, 245, 252));
        colorMap.put("light blue",new Color(148, 245, 252));
        colorMap.put("lightgrey",Color.LIGHT_GRAY);
        colorMap.put("light_grey",Color.LIGHT_GRAY);
        colorMap.put("light grey",Color.LIGHT_GRAY);
        colorMap.put("dark blue",new Color(12, 6, 124));
        colorMap.put("dark_blue",new Color(12, 6, 124));
        colorMap.put("darkblue",new Color(12, 6, 124));
        colorMap.put("darkgrey",Color.DARK_GRAY);
        colorMap.put("dark_grey",Color.DARK_GRAY);
        colorMap.put("dark grey",Color.DARK_GRAY);
        colorMap.put("blue",Color.BLUE);
        colorMap.put("red",Color.RED);
        colorMap.put("yellow",Color.YELLOW);
        colorMap.put("black",Color.BLACK);
        colorMap.put("white",Color.WHITE);
        colorMap.put("green",Color.GREEN);
        colorMap.put("grey",Color.GRAY);
        colorMap.put("pink",Color.PINK);
        colorMap.put("orange",Color.ORANGE);
        colorMap.put("magenta",Color.MAGENTA);
        colorMap.put("purple",new Color(128,45,216));
        colorMap.put("cyan",Color.CYAN);
    }

    /**
     * Takes a string as input (e.g. "I would like pink please") and returns the
     * most appropriate Color from within it: e.g. pink
     *
     * @param s text to have colour information extracted from
     * @return a Color most suitable to the input string, or black if a colour can't be identified
     */
    public Color extractColor(String s){
        //System.out.println("Extracting colour from '"+s+"'");
        Color c;
        for (int i = 0 ; i<=s.length() ; i++)          // for each possible substring within the string
            for (int j = i+1 ; j<=s.length() ; j++)
                if((c=colorMap.get(s.toLowerCase().substring(i,j)))!=null)  //if possible, return the Color mapping of that string
                    return c;
        return Color.BLACK;
    }

}
