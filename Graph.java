import java.util.*;
//import java.util.HashMap;
//import java.util.Map;



public class Graph{

    // rewriting to use vertex class is good BUT the graph will no longer know the names of the nodes it contains hm



    //Weighted, undirected graph that stores strings
    //is implemented using a adjacency matrix

    //Chosen to use adjacency matrix -> slower to build & add nodes, but
    //for user experience, will be more efficient once loaded
    // - querying will take O(1) instead of adjacency list's O(n)
    private String name;
    private int vertexCount = 0;
    private ArrayList<ArrayList<Float>> graph;
    private HashMap<Integer, Vertex> verticies;

    public Graph(String graphName){
        this.name = graphName;
        this.verticies = new HashMap<Integer, Vertex>();
        graph = new ArrayList<ArrayList<Float>>();
    }

    public String getName(){
        return name;
    }

    public void addVertex(Vertex v){
        this.vertexCount++;
        //add extra column to each existing arraylist row (initialise with 0)
        for (int i=0; i<vertexCount-1;i++)
            graph.get(i).add(0f);

        //then add extra row with size equal to updated vertexCount (initialise all elements to 0)
        graph.add(new ArrayList<Float>(Collections.nCopies(vertexCount, 0f)));
        v.addIndex(this, vertexCount-1);
        verticies.put(vertexCount-1,v);
    }

    public void removeVertex(Vertex v){
        int vertexIndex; 
        vertexIndex = v.getIndex(this);
        System.out.printf("Removing Vertex: index is %d\n",vertexIndex);

        for (int i = 0 ; i<vertexCount ; i++)
            graph.get(i).remove(vertexIndex);
        graph.remove(vertexIndex);
        verticies.remove(vertexIndex);
        vertexCount--;
    }

    public int getVertexCount(){
        return this.vertexCount;
    }

    public Collection<Vertex> getVerticies(){
        return verticies.values();
    }

    public void addEdge(Float weight, Vertex from, Vertex to){
        graph.get(from.getIndex(this)).set(to.getIndex(this),weight);
        graph.get(to.getIndex(this)).set(from.getIndex(this),weight);
    }

    public void removeEdge(Vertex from, Vertex to){
        graph.get(from.getIndex(this)).set(to.getIndex(this),0f);
        graph.get(to.getIndex(this)).set(from.getIndex(this),0f);
    }

    public Float getEdge(Vertex from, Vertex to){
        return graph.get(from.getIndex(this)).get(to.getIndex(this));
    }

    public boolean adjacent(Vertex from, Vertex to){
        if ((0f!=graph.get(to.getIndex(this)).get(from.getIndex(this))) || (0f!=graph.get(from.getIndex(this)).get(to.getIndex(this))))
            return true;
        return false;
    }

    public void print(){
        System.out.printf("size of array is %d\n", graph.size());

        System.out.println("Graph Verticies:");
        for (int i = 0 ;i<this.vertexCount;i++){
            System.out.println(" - "+verticies.get(i)+" - index: "+i+" - "+verticies.get(i).getName());
        }

        System.out.println("Graph edges matrix:");
        for (int i = 0 ; i<vertexCount ;i++){
            for (int j = 0 ; j<vertexCount ;j++){
                System.out.printf("%f, ", graph.get(i).get(j));
            }
            System.out.printf("\n");
        }
    }
}
