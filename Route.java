import java.util.HashMap;
import java.util.Map;

public class Route extends HashMap<Vertex, Vertex>{
    public Vertex start;
    public Vertex end;
    public Float duration;
    public int changeovers;

    public Route(int size){
        super(size);
    }
}
