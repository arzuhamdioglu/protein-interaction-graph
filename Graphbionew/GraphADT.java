package Graphbionew;

public interface GraphADT {
    void loadGraph(String linkFile, String infoFile, double threshold);
    void searchProtein(String pid);
    boolean checkInteraction(String p1, String p2);
    
    void findShortestPath(String start, String end);
    void findCheapestPath(String start, String end);
    void findMostConfidentPath(String start, String end);
    
    void calcMetrics();
    void bfs(String start);
    void dfs(String start);
}