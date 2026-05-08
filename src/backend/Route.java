import java.util.HashMap;
import java.util.ArrayList;

/**
 * A Route is a singly linked list, implemented as a HashMap mapping one Vertex(station) to the next.
 * It also contains extra attributes to embed/retreive extra information about the route.
*/
public class Route extends HashMap<Vertex, Vertex>{

    /**
     * The first vertex (station) in the route
     */
    public Vertex start;

    /**
     * The final vertex (station) in the route
     */
    public Vertex end;

    /**
     * The total duration of the route from start to finish (in practice, the total edge weights of all edges in this route).
     */
    public Float duration;

    /**
     * The total amount of line changes required to traverse this route from start to end.
     */
    public int changeovers;

    /**
     * Initialise a route with a starting size (helpful for preventing) having to rebuild it.
     *
     * @param size the initial size of the route
     */
    public Route(int size){
        super(size);
    }

    /**
     * Swap the way the route can be traversed from end->start to start->end by replacing all
     * mappings.
     */
    public void setPositiveTraversal(){
        ArrayList<Vertex>temp = new ArrayList<Vertex>();

        Vertex activeVertex = this.end;             //traverse the route backwards from end to start
        while (activeVertex!=this.start){           //adding elements to temp as you go
            temp.add(activeVertex);
            activeVertex = get(activeVertex);
        }
        temp.add(activeVertex);

        clear();                                    //empty this whole HashMap

        Vertex nextVertex;                          //add each mapping back
        for(int i = temp.size()-1;i>0;i--){         //but this time they will be reversed
            activeVertex=temp.get(i);
            nextVertex=temp.get(i-1);
            put(activeVertex,nextVertex);
        }

    }
}
