public class Driver {
    public static void main (String[] args) {
        Graph<String> g = new Graph<String>();
        g.addVertex("Manchester");
        g.addVertex("London");
        g.addEdge(26,"Manchester","London");
        g.print();
    }
}
