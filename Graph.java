import java.util.*;

public class Graph{

    // rewriting to use vertex class is good BUT the graph will no longer know the names of the nodes it contains hm



    //Weighted, undirected graph that stores strings
    //is implemented using a adjacency matrix

    //Chosen to use adjacency matrix -> slower to build & add nodes, but
    //for user experience, will be more efficient once loaded
    // - querying will take O(1) instead of adjacency list's O(n)
    private String name;
    private Integer vertexCount = 0;
    private ArrayList<ArrayList<Integer>> graph;

    public Graph(String graphName){
        this.name = graphName;
        graph = new ArrayList<ArrayList<Integer>>();
    }

    public String getName(){
        return name;
    }

    public void addVertex(Vertex v){
        this.vertexCount++;
        //add extra column to each existing arraylist row (initialise with 0)
        for (int i=0; i<vertexCount-1;i++)
            graph.get(i).add(0);

        //then add extra row with size equal to updated vertexCount (initialise all elements to 0)
        graph.add(new ArrayList<Integer>(Collections.nCopies(vertexCount, 0)));
        v.addIndex(this, vertexCount-1);
    }

    public void removeVertex(Vertex v){
        int vertexIndex; 
        vertexIndex = v.getIndex(this);
        System.out.printf("Removing Vertex: index is %d\n",vertexIndex);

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
