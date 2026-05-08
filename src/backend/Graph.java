import java.util.*;

/**
* The Graph class represents a weighted, undirected graph that
* stores verticies of type Vertex. It is implemented using an adjacency matrix.
*/ 
public class Graph{

    //Chosen to use adjacency matrix -> slower to build and add nodes, but
    //for user experience, will be more efficient once loaded
    // - querying will take O(1) instead of adjacency list's O(n)

    private String name;
    private int vertexCount = 0;
    private ArrayList<ArrayList<Float>> graph;
    private HashMap<Integer, Vertex> verticies;

    /**
    * Class constructor - initialises an empty graph (0 verticies and 0 edges).
    *
    * @param graphName the name of the graph
    */
    public Graph(String graphName){
        this.name = graphName;
        this.verticies = new HashMap<Integer, Vertex>();
        graph = new ArrayList<ArrayList<Float>>();
    }

    /**
    * Gets the name of the graph.
    *
    * @return the name of this graph
    */
    public String getName(){
        return name;
    }

    /**
    * Adds a vertex to the graph.
    *
    * @param v the vertex to be added to the graph
    */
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

    /**
    * Removes a vertex (and all associated edges) from the graph.
    *
    * @param v the vertex you would like to remove from the graph
    */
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

    /**
    * Identifies how many verticies this graph has.
    *
    * @return the amount of verticies added to the graph
    */
    public int getVertexCount(){
        return this.vertexCount;
    }

    /**
    * Returns an iterable Collection of all the verticies added to this graph.
    *
    * @return a Collection of all verticies that belong to this graph
    */
    public Collection<Vertex> getVerticies(){
        return verticies.values();
    }

    /**
    * Adds a weighted edge to the graph between two verticies - this graph is
    * undirected, so from and to verticies can be reverses with same result.
    *
    * @param weight the edge weight you would like the edge to have
    * @param from the first vertex you would like the edge to be connected to
    * @param to the second vertex you would like the edge to be connected to
    */
    public void addEdge(Float weight, Vertex from, Vertex to){
        graph.get(from.getIndex(this)).set(to.getIndex(this),weight);
        graph.get(to.getIndex(this)).set(from.getIndex(this),weight);
    }

    /**
    * Remove edge between two verticies. Due to the implementation, this is the same as addEdge(0f, from, to).
    *
    * @param from the first vertex the edge you would like to remove is connected to
    * @param to the second vertex the edge you would like to remove is connected to
    */
    public void removeEdge(Vertex from, Vertex to){
        graph.get(from.getIndex(this)).set(to.getIndex(this),0f);
        graph.get(to.getIndex(this)).set(from.getIndex(this),0f);
    }

    /**
    * Identifies the weight of an edge connecting two verticies: 0 if no edge is present.
    *
    * @param from the first vertex the edge connects to
    * @param to the second vertex the edge connects to
    * @return the weight of the edge - 0 if not present.
    */
    public Float getEdge(Vertex from, Vertex to){
        return graph.get(from.getIndex(this)).get(to.getIndex(this));
    }

    /**
    * Identifies if two verticies are adjacent/neighbours (connected by an edge) - 
    * as this graph is unweighted, from and to can be reversed for the same result.
    *
    * @param from the first vertex the edge connects
    * @param to the second vertex the edge connects
    * @return true if verticies are connected, false if not
    */
    public boolean adjacent(Vertex from, Vertex to){
        try{
            if ((0f!=graph.get(to.getIndex(this)).get(from.getIndex(this))) || (0f!=graph.get(from.getIndex(this)).get(to.getIndex(this))))
                return true;
        } catch (NullPointerException e){ // if the vertices can't be found at all
            return false;  // then it'll also be false
        }
        return false;
    }

    /**
    * Prints information about the graph to console including vertex count, all added verticies and the complete edge adjacency matrix.
    */
    public void print(){
        System.out.printf("Amount of added verticies %d\n", graph.size());

        System.out.println("Graph Verticies:");
        for (int i = 0 ;i<this.vertexCount;i++)
            System.out.println(" - "+verticies.get(i)+" - index: "+i+" - "+verticies.get(i).getName());

        System.out.println("Graph edges matrix:");
        for (int i = 0 ; i<vertexCount ;i++){
            for (int j = 0 ; j<vertexCount ;j++)
                System.out.printf("%f, ", graph.get(i).get(j));
            System.out.printf("\n");
        }
    }

    /**
     * Checks whether a station is a 'leaf'/'the end of a line' (has only 1 neighbour in total) within this graph
     * @param vertex station to be checked
     * @return true if station is a leaf, false if it is not/cannot be identified
     */
    public boolean isLeaf(Vertex vertex){
        Vertex allowedNeighbour = new Vertex("placeholder");
        int neighbourCount = 0;
        for (Vertex v: getVerticies())
            if (adjacent(vertex,v)){
                if (neighbourCount == 0){
                    allowedNeighbour = vertex;
                    neighbourCount++;
                } else if (vertex == allowedNeighbour)
                    ;
                else 
                    return false;
            }
        if (neighbourCount != 1) 
            return false;
        return true;
    }

}
