import java.util.HashMap;
import java.util.ArrayList;



/**
 * A Route contains mappings from one vertex, to the next, and from that one, to the next - so on and so forth.
 * It is in practice a singly linked list or verticies. It also contains extra attributes to embed/retreive extra information
 * about the route.
*/
public class Route extends HashMap<Vertex, Vertex>{
    public Vertex start;
    public Vertex end;
    public Float duration;
    public int changeovers;

    public Route(int size){
        super(size);
    }

    public void setPositiveTraversal(){
        ArrayList<Vertex>temp = new ArrayList<Vertex>();

        Vertex activeVertex = this.end;             //traverse the route backwards from end to start
        while (activeVertex!=this.start){           //adding elements to temp as you go
            System.out.println(activeVertex.getName());
            temp.add(activeVertex);
            activeVertex = get(activeVertex);
        }
        temp.add(activeVertex);
        System.out.println(activeVertex.getName());
        System.out.println("reversing");

        clear();                                    //empty this whole HashMap

        Vertex nextVertex;                          //add each mapping back
        for(int i = temp.size()-1;i>0;i--){//but this time they will be reversed
            System.out.println(activeVertex.getName());
            activeVertex=temp.get(i);
            nextVertex=temp.get(i-1);
            put(activeVertex,nextVertex);
        }

    }
}
