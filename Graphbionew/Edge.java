package Graphbionew;

public class Edge {
    private Protein source;
    private Protein dest;
    private double weight;

    public Edge(Protein source, Protein dest, double weight) {
        this.source = source;
        this.dest = dest;
        this.weight = weight;
    }

    public Protein getSource() {
        return source;
    }

    public Protein getDest() {
        return dest;
    }

    public double getWeight() {
        return weight;
    }
}