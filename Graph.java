import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

public class Graph{
    //Chosen to use adjacency matrix -> slower to build & add nodes, but
    //for user experience, will be more efficient once loaded
    // - querying will take O(1) instead of adjacency list's O(n)
    private int vertexCount;

    private Map<String, Integer> verticies = new HashMap<>();// use map to map name onto array index
    // Map<vertexName, index>

    private ArrayList<ArrayList<Integer>> edges = new ArrayList<>(vertexCount);

    public Graph(Integer size){
        this.vertexCount = size;
    }
}
