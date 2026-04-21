import java.util.*;

public class Graph{
    //Weighted, undirected graph that stores strings
    //is implemented using a adjacency matrix

    //Chosen to use adjacency matrix -> slower to build & add nodes, but
    //for user experience, will be more efficient once loaded
    // - querying will take O(1) instead of adjacency list's O(n)
    private Integer vertexCount = 0;
    private ArrayList<String> verticies;
    private ArrayList<ArrayList<Integer>> graph;

    private Integer findVertexIndex(String vertexName){
        //linear search
        //search verticies array for vertexName & 
        //return the location index
        for (int i = 0 ; i < vertexCount; i++)
            if (vertexName == this.verticies.get(i))
                return i;
        return -1;
    }

    public Graph(){
        verticies = new ArrayList<String>();
        graph = new ArrayList<ArrayList<Integer>>();
    }

    public void addVertex(String vertexName){
        this.vertexCount++;
        verticies.add(vertexName);

        //add extra column to each existing arraylist row (initialise with 0)
        for (int i=0; i<vertexCount-1;i++)
            graph.get(i).add(0);

        //then add extra row with size equal to updated vertexCount (initialise all elements to 0)
        graph.add(new ArrayList<Integer>(Collections.nCopies(vertexCount, 0)));
    }

    public void addEdge(Integer weight, String vertexFrom, String vertexTo){
        graph.get(findVertexIndex(vertexFrom)).set(findVertexIndex(vertexTo),weight);
        graph.get(findVertexIndex(vertexTo)).set(findVertexIndex(vertexFrom),weight);
    }

    public void print(){
        System.out.printf("size of array is %d\n", graph.size());

        System.out.println("Graph Verticies:");
        for (int i = 0 ; i<vertexCount ;i++)
            System.out.println(" - "+ verticies.get(i));

        System.out.println("Graph edges matrix:");
        for (int i = 0 ; i<vertexCount ;i++){
            for (int j = 0 ; j<vertexCount ;j++){
                System.out.printf("%d, ", graph.get(i).get(j));
            }
            System.out.printf("\n");
        }
    }


}
