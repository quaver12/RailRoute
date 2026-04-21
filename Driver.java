public class Driver {
    public static void main (String[] args) {
        Graph g = new Graph();

        Vertex v1 = new Vertex("Manchester");
        Vertex v2 = new Vertex("London");

        g.addVertex(v1);
        g.addVertex(v2);
        //g.addEdge(26,"Manchester","London");
        //g.addEdge(13,"Glasgow","London");
        g.print();
        //g.removeVertex("London");
        //g.print();
    }
}
