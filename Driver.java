public class Driver {
    public static void main (String[] args) {
        Graph g = new Graph("Pink Line");

        Vertex v1 = new Vertex("Manchester");
        Vertex v2 = new Vertex("London");
        Vertex v3 = new Vertex("Glasgow");
        Vertex v4 = new Vertex("Leeds");

        g.addVertex(v1);
        g.addVertex(v2);
        //g.addEdge(26,"Manchester","London");
        //g.addEdge(13,"Glasgow","London");
        g.print();
        //g.removeVertex("London");
        //g.print();
        g.removeVertex(v2);
        g.print();
        g.addVertex(v3);
        g.addVertex(v4);
        g.addEdge(3,v2,v3);
        g.print();
        g.removeVertex(v3);
        g.print();
    }
}
