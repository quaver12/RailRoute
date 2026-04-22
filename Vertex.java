import java.util.HashMap;
import java.util.Map;

public class Vertex{

    private String name;
    private HashMap<Graph, Integer> graphIndicies;

    public Vertex(String vertexName){
        this.name = vertexName;
        this.graphIndicies = new HashMap<>();
    }

    public String getName(){
        return this.name;
    }

    public Integer getIndex(Graph g){
        return this.graphIndicies.get(g);
    }

    public void addIndex(Graph g, int i){
        this.graphIndicies.put(g, i);
    }

    public void removeIndex(Graph g){
        this.graphIndicies.remove(g);
    }

    public boolean isMemberOf(Graph g){
        return this.graphIndicies.containsKey(g);
    }
}
