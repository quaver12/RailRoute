public class Driver {
    public static void main (String[] args) {
        Graph<String> g = new Graph<String>();
        g.addVertex("Manchester");
        g.addVertex("London");
        g.addVertex("Glasgow");
        g.addEdge(26,"Manchester","London");
        g.addEdge(13,"Glasgow","London");
        g.print();
        g.removeVertex("London");
        g.print();
    }
}
