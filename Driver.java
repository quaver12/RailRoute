public class Driver {
    public static void main (String[] args) {
        Graph g = new Graph();
        g.addVertex("Manchester");
        g.addVertex("London");
        g.addEdge(26,"Manchester","London");
        g.print();
    }
}
