import java.util.*;

public class Graph{
    //Weighted, undirected graph that stores strings
    //is implemented using a adjacency matrix

    //Chosen to use adjacency matrix -> slower to build & add nodes, but
    //for user experience, will be more efficient once loaded
    // - querying will take O(1) instead of adjacency list's O(n)
    private Integer vertexCount = 0;
    //private ArrayList<T> verticies;
    private ArrayList<ArrayList<Integer>> graph;
/*j
    private Integer findVertexIndex(T vertex){
        //linear search
        //search verticies array for vertex& 
        //return the location index
        for (int i = 0 ; i < vertexCount; i++)
            if (vertex == this.verticies.get(i))
                return i;
        return -1;
    }
    */

    public Graph(){
        //verticies = new ArrayList<T>();
        graph = new ArrayList<ArrayList<Integer>>();
    }

    public void addVertex(Vertex v){
        this.vertexCount++;
        //verticies.add(vertex);
        //add extra column to each existing arraylist row (initialise with 0)
        for (int i=0; i<vertexCount-1;i++)
            graph.get(i).add(0);

        //then add extra row with size equal to updated vertexCount (initialise all elements to 0)
        graph.add(new ArrayList<Integer>(Collections.nCopies(vertexCount, 0)));
        v.addIndex(this, vertexCount);
    }

    public void removeVertex(Vertex v){
        int vertexIndex; 
        vertexIndex = v.getIndex(this);

        for (int i = 0 ; i<vertexCount ; i++)
            graph.get(i).remove(vertexIndex);
        graph.remove(vertexIndex);
        vertexCount--;
    }

    public void addEdge(Integer weight, Vertex from, Vertex to){
        graph.get(from.getIndex(this)).set(to.getIndex(this),weight);
        graph.get(to.getIndex(this)).set(from.getIndex(this),weight);
    }

    public void removeEdge(Vertex from, Vertex to){
        graph.get(from.getIndex(this)).set(to.getIndex(this),0);
        graph.get(to.getIndex(this)).set(from.getIndex(this),0);
    }
/*
    public boolean adjacent(T vertexFrom, T vertexTo){
        if ((0!=graph.get(findVertexIndex(vertexFrom)).get(findVertexIndex(vertexTo))) || (0!=graph.get(findVertexIndex(vertexTo)).get(findVertexIndex(vertexFrom))))
            return true;
        return false;
    }
    */

    public void print(){
        System.out.printf("size of array is %d\n", graph.size());

        //System.out.println("Graph Verticies:");
        //for (int i = 0 ; i<vertexCount ;i++)
            //System.out.println(" - "+ verticies.get(i));

        System.out.println("Graph edges matrix:");
        for (int i = 0 ; i<vertexCount ;i++){
            for (int j = 0 ; j<vertexCount ;j++){
                System.out.printf("%d, ", graph.get(i).get(j));
            }
            System.out.printf("\n");
        }
    }
}
