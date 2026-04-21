import java.util.ArrayList;

public class Graph{
    //Chosen to use adjacency matrix -> slower to build & add nodes, but
    //for user experience, will be more efficient once loaded
    // - querying will take O(1) instead of adjacency list's O(n)
    private Integer vertexCount = 0;
    private ArrayList<String> verticies = new ArrayList<String>();
    private ArrayList<ArrayList<Integer>> graph = new ArrayList<>();

    private Integer getVertexIndex(String vertexName){
        //search verticies array for vertexName & 
        //return the location index
        for (int i = 0 ; i < vertexCount; i++)
            if (vertexName == this.ArrayList[i])
                return i;
    }

    public Graph(){
    }

    public void addVertex(String vertexName){
        this.vertexCount++;
        verticies.add(vertexName);

        if (vertexCount == 1){
            // initialise graph arraylist
            graph = new ArrayList[1][1];
        }

        //add extra row to both arrays of graph?
    }

    public void addEdge(Integer weight, String vertexFrom, String vertexTo){
        this.graph[vertexFrom][vertexTo] = weight;
        this.graph[vertexTo][vertexFrom] = weight;
    };

    public void print(){
        for (int i = 0 ; i<=vertexCount ;i++){
            for (int j = 0 ; j<=vertexCount ;j++){
                System.out.printf("Hello World!", array[i][j]);
            }
            System.out.printf("\n");
        }
    }


}
