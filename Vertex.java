import java.util.HashMap;
import java.util.Map;

public class Vertex{
    private String name;
    private HashMap<Graph, Integer> graphIndicies;

    public Vertex(String vertexName){
        this.name = vertexName;
        this.GraphIndicies = new HashMap<>();
    }

    public int getIndex(Graph g){
        return graphIndicies.get(Graph g);
    }
}
