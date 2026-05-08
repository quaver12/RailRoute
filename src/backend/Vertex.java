import java.lang.String;
import java.util.HashMap;
import java.util.Set;

/**
* The Vertex class represents one vertex of a graph using an adjacency matrix
* implementation. A vertex can be added to multiple graphs at the same time.
* A graph implementation will need to call addIndex() whenever a vertex is being added to
* it's adjacency matrix and removeIndex() whenever a vertex is removed from it's matrix
* to ensure information held by the graph and vertex stay synced.
*/
public class Vertex{

    private String name;
    private HashMap<Graph, Integer> graphIndicies;

    /**
    * Constructs a vertex with the given name - the vertex will begin
    * without being a member of any graph.
    *
    * @param vertexName The name of the vertex being created.
    */
    public Vertex(String vertexName){
        this.name = vertexName;
        this.graphIndicies = new HashMap<>();
    }

    /**
    * Returns the name of this vertex
    *
    * @return the name of the vertex
    */
    public String getName(){
        return this.name;
    }

    /**
    * If this vertex has been added to the Graph g, this method is used to
    * get the location index of this vertex in Graph g's adjacency matrix -
    * this method is necessary to retrieve information about what edges this vertex has - 
    * it will return null if vertex not present in graph.
    *
    * @param g the graph you would like this vertex's index for.
    * @return the location index of this vertex in that graph's adjacency matrix. null if not present
    */
    public int getIndex(Graph g){
        return this.graphIndicies.get(g);
    }

    /**
    * This method records the index location of this vertex within a graph's
    * adjacency matrix, for future retreival with vertex.getIndex() - 
    * this should be called by the graph whenever this vertex is added to it.
    *
    * @param g the graph this vertex is being added to
    * @param i the index of this vertex in the graph's adjacency matrix
    */
    public void addIndex(Graph g, int i){
        this.graphIndicies.put(g, i);
    }

    /**
    * This method removes any data held by this vertex about a graph - 
    * this should be called by the graph when remove this vertex from it.
    *
    * @param g the graph this vertex is being removed from
    */
    public void removeIndex(Graph g){
        this.graphIndicies.remove(g);
    }

    /**
    * Method to check if this vertex is present in a graph.
    *
    * @param g the graph you would like to know if contains this vertex
    * @return true if this vertex is an element of Graph g, false if not.
    */
    public boolean isMemberOf(Graph g){
        return this.graphIndicies.containsKey(g);
    }

    /**
    * Identifies which graphs this vertex is a member of - returns a set
    * containing each graph that it is.
    *
    * @return Set containing each graph this vertex has been added to
    */
    public Set<Graph> getParentGraphs(){
        return this.graphIndicies.keySet();
    }
}
