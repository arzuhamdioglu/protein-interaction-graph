package Graphbionew;

import java.io.*;
import java.util.*;

public class BioGraph implements GraphADT {
    
    // Main data structure: Edge List (Required by the assignment instructions)
    private ArrayList<Edge> edges;
    
    // Map to store Proteins by ID for O(1) access time
    private HashMap<String, Protein> proteins;
    
    // Adjacency List: Helper structure to find neighbors quickly without looping through all edges
    private HashMap<String, List<Edge>> adj;

    public BioGraph() {
        this.edges = new ArrayList<>();
        this.proteins = new HashMap<>();
        this.adj = new HashMap<>();
    }

    @Override
    public void loadGraph(String linkFile, String infoFile, double threshold) {
        long t1 = System.currentTimeMillis();
        System.out.println("Loading graph from files (filtering by threshold)...");
        
        // Reset data structures to avoid duplicates if loaded multiple times
        proteins.clear();
        edges.clear();
        adj.clear();

        try {
            // STEP 1: Read the Info file first
            // We store info in a temporary map to look it up quickly when creating Protein objects
            HashMap<String, String> infoMap = new HashMap<>();
            BufferedReader br1 = new BufferedReader(new FileReader(infoFile));
            String line = br1.readLine(); // skip header
            while ((line = br1.readLine()) != null) {
                String[] parts = line.split("\t");
                if (parts.length >= 1) {
                    String val = parts.length > 1 ? parts[1] : "Unknown";
                    infoMap.put(parts[0], val);
                }
            }
            br1.close();

            // STEP 2: Read the Links file to build the graph
            BufferedReader br2 = new BufferedReader(new FileReader(linkFile));
            br2.readLine(); // skip header
            int count = 0;
            while ((line = br2.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length >= 3) {
                    String id1 = parts[0];
                    String id2 = parts[1];
                    double score = Double.parseDouble(parts[2]);

                    // Only add interaction if score is above the user-defined threshold
                    if (score >= threshold) {
                        
                        // Create vertices if they don't exist yet
                        if (!proteins.containsKey(id1)) {
                            String info = infoMap.getOrDefault(id1, "Unknown");
                            proteins.put(id1, new Protein(id1, info));
                            adj.put(id1, new ArrayList<>());
                        }
                        if (!proteins.containsKey(id2)) {
                            String info = infoMap.getOrDefault(id2, "Unknown");
                            proteins.put(id2, new Protein(id2, info));
                            adj.put(id2, new ArrayList<>());
                        }

                        Protein p1 = proteins.get(id1);
                        Protein p2 = proteins.get(id2);
                        
                        // Create edge and add to our data structures
                        Edge e = new Edge(p1, p2, score);
                        edges.add(e);         // Main list
                        adj.get(id1).add(e);  // Helper list for speed
                        count++;
                    }
                }
            }
            br2.close();
            
            long t2 = System.currentTimeMillis();
            System.out.println("Graph loaded successfully. Time: " + (t2 - t1) + " ms");
            System.out.println("Total Vertices: " + proteins.size());
            System.out.println("Total Edges: " + count);

        } catch (Exception e) {
            System.out.println("Error reading files: " + e.getMessage());
        }
    }

    @Override
    public void searchProtein(String pid) {
        // Fast lookup using HashMap
        if (proteins.containsKey(pid)) {
            System.out.println("Result: " + proteins.get(pid));
        } else {
            System.out.println("Protein ID not found in the graph.");
        }
    }

    @Override
    public boolean checkInteraction(String p1, String p2) {
        // Check neighbors of p1 in the adjacency list
        if (adj.containsKey(p1)) {
            for (Edge e : adj.get(p1)) {
                if (e.getDest().getId().equals(p2)) {
                    System.out.println("Interaction found! Confidence Score: " + e.getWeight());
                    return true;
                }
            }
        }
        System.out.println("No interaction between " + p1 + " and " + p2);
        return false;
    }

    // Shortest path (BFS - Unweighted)
    // BFS explores layer by layer, so it guarantees finding the path with minimum hops.
    @Override
    public void findShortestPath(String start, String end) {
        if (!proteins.containsKey(start) || !proteins.containsKey(end)) {
            System.out.println("One or both Protein IDs are invalid.");
            return;
        }

        Queue<String> vertexQueue = new LinkedList<>();
        HashSet<String> visited = new HashSet<>();
        // Keep track of parent nodes to reconstruct the path later
        HashMap<String, String> predecessors = new HashMap<>();

        vertexQueue.add(start);
        visited.add(start);
        
        boolean done = false;

        while (!done && !vertexQueue.isEmpty()) {
            String frontVertex = vertexQueue.poll();
            
            if (frontVertex.equals(end)) {
                done = true;
                break;
            }

            // Visit neighbors
            if (adj.containsKey(frontVertex)) {
                for (Edge e : adj.get(frontVertex)) {
                    String nextNeighbor = e.getDest().getId();
                    if (!visited.contains(nextNeighbor)) {
                        visited.add(nextNeighbor);
                        predecessors.put(nextNeighbor, frontVertex);
                        vertexQueue.add(nextNeighbor);
                    }
                }
            }
        }

        System.out.println("1. Shortest Path (BFS - Unweighted):");
        if (done) {
            printPath(predecessors, end, "Shortest");
        } else {
            System.out.println("No path found.");
        }
    }

    // Cheapest path (Weighted - Minimal Cost)
    @Override
    public void findCheapestPath(String start, String end) {
        if (!proteins.containsKey(start) || !proteins.containsKey(end)) return;

        // PriorityQueue orders nodes by cost (lower cost = higher priority)
        PriorityQueue<EntryPQ> priorityQueue = new PriorityQueue<>();
        
        HashSet<String> visited = new HashSet<>();
        HashMap<String, Double> pathCost = new HashMap<>();
        HashMap<String, String> predecessors = new HashMap<>();

        Protein origin = proteins.get(start);
        priorityQueue.add(new EntryPQ(origin, 0.0, null));
        
        boolean done = false;

        while (!done && !priorityQueue.isEmpty()) {
            EntryPQ frontEntry = priorityQueue.poll(); // Get node with min cost
            Protein frontVertex = frontEntry.vertex;
            
            if (!visited.contains(frontVertex.getId())) {
                visited.add(frontVertex.getId());
                
                pathCost.put(frontVertex.getId(), frontEntry.cost);
                if (frontEntry.predecessor != null) {
                    predecessors.put(frontVertex.getId(), frontEntry.predecessor.getId());
                }

                if (frontVertex.getId().equals(end)) {
                    done = true;
                } else {
                    // Relax edges
                    if (adj.containsKey(frontVertex.getId())) {
                        for (Edge e : adj.get(frontVertex.getId())) {
                            Protein nextNeighbor = e.getDest();
                            
                            if (!visited.contains(nextNeighbor.getId())) {
                                double weightOfEdge = e.getWeight();
                                double nextCost = weightOfEdge + frontEntry.cost;
                                priorityQueue.add(new EntryPQ(nextNeighbor, nextCost, frontVertex));
                            }
                        }
                    }
                }
            }
        }

        System.out.println("2. Cheapest Path (Weighted - Min Cost):");
        if (pathCost.containsKey(end)) {
            System.out.println("Total Cost: " + pathCost.get(end));
            printPath(predecessors, end, "Cheapest");
        } else {
            System.out.println("No path found.");
        }
    }

    // Most Confident Path (Shortest path with Max Confidence)
    // Assignment requirement: Prefer shorter path first, then higher score.
    @Override
    public void findMostConfidentPath(String start, String end) {
        if (!proteins.containsKey(start) || !proteins.containsKey(end)) return;

        Queue<String> q = new LinkedList<>();
        HashMap<String, Integer> dist = new HashMap<>();
        HashMap<String, Double> maxScore = new HashMap<>();
        HashMap<String, String> predecessors = new HashMap<>();

        q.add(start);
        dist.put(start, 0);      
        maxScore.put(start, 0.0); 

        while (!q.isEmpty()) {
            String u = q.poll();
            if (u.equals(end)) continue; 

            if (adj.containsKey(u)) {
                for (Edge e : adj.get(u)) {
                    String v = e.getDest().getId();
                    double w = e.getWeight();
                    
                    int d = dist.get(u) + 1;
                    double s = maxScore.get(u) + w;
                    
                    // Case 1: Found a shorter path (less hops)
                    if (!dist.containsKey(v) || d < dist.get(v)) {
                        dist.put(v, d);
                        maxScore.put(v, s);
                        predecessors.put(v, u);
                        q.add(v);
                    } 
                    // Case 2: Same distance, but better confidence score
                    else if (d == dist.get(v) && s > maxScore.get(v)) {
                        maxScore.put(v, s); 
                        predecessors.put(v, u);          
                    }
                }
            }
        }

        System.out.println("3. Most Confident Path (Max Confidence):");
        if (predecessors.containsKey(end)) {
            System.out.println("Total Score: " + maxScore.get(end)); 
            printPath(predecessors, end, "Confident");
        } else {
            System.out.println("No path found.");
        }
    }

    private void printPath(HashMap<String, String> map, String target, String type) {
        LinkedList<String> list = new LinkedList<>();
        String curr = target;
        // Backtrack to find the full path
        while (curr != null) {
            list.addFirst(curr);
            curr = map.get(curr); 
        }

        if (type.equals("Shortest")) {
            System.out.println("Path Length (Hop Count): " + (list.size() - 1));
        }

        int i = 1;
        for (String s : list) {
            System.out.println(i + "- " + s);
            i++;
        }
    }

    @Override
    public void calcMetrics() {
        int v = proteins.size();
        int e = edges.size();
        
        System.out.println("--- Graph Metrics ---");
        System.out.println("Vertex Count: " + v);
        System.out.println("Edge Count: " + e);

        // Average Degree = Total Edges / Total Vertices
        if (v > 0) {
            double avg = (double) e / v;
            System.out.printf(Locale.US, "Average Degree: %.2f\n", avg);
        }

        // Reciprocity: Ratio of mutual edges
        int mut = 0;
        for (Edge edge : edges) {
            String src = edge.getSource().getId();
            String dst = edge.getDest().getId();
            
            // Check if reverse edge exists
            if (adj.containsKey(dst)) {
                for (Edge rev : adj.get(dst)) {
                    if (rev.getDest().getId().equals(src)) {
                        mut++;
                        break;
                    }
                }
            }
        }
        
        double rec = (e == 0) ? 0 : (double) mut / e;
        System.out.printf(Locale.US, "Reciprocity: %.5f\n", rec);

        // Diameter: The longest shortest path in the graph
        // NOTE: Calculating diameter is O(V*(V+E)), so we skip for very large graphs
        if (v > 5000) {
            System.out.println("Diameter: Skipped (Graph is too large).");
        } else {
            System.out.println("Calculating diameter (this may take a while)...");
            int maxDia = 0;
            for (String pid : proteins.keySet()) {
                int d = getMaxDist(pid);
                if (d > maxDia) maxDia = d;
            }
            System.out.println("Diameter: " + maxDia);
        }
    }

    // BFS to find max distance from a start node (helper for Diameter)
    private int getMaxDist(String start) {
        if (!proteins.containsKey(start)) return 0;
        Queue<Protein> q = new LinkedList<>();
        HashMap<Protein, Integer> d = new HashMap<>();
        
        Protein s = proteins.get(start);
        q.add(s);
        d.put(s, 0);
        int max = 0;

        while (!q.isEmpty()) {
            Protein u = q.poll();
            int dist = d.get(u);
            if (dist > max) max = dist;

            if (adj.containsKey(u.getId())) {
                for (Edge edge : adj.get(u.getId())) {
                    Protein v = edge.getDest(); 
                    if (!d.containsKey(v)) {
                        d.put(v, dist + 1);
                        q.add(v);
                    }
                }
            }
        }
        return max;
    }

    @Override
    public void bfs(String start) {
        if (!proteins.containsKey(start)) {
            System.out.println("Start protein not found.");
            return;
        }
        System.out.println("BFS Traversal:");
        Queue<Protein> q = new LinkedList<>(); // Queue for FIFO order
        HashSet<String> vis = new HashSet<>();
        
        Protein s = proteins.get(start);
        q.add(s);
        vis.add(s.getId());
        
        int i = 1;
        while(!q.isEmpty()){
            Protein u = q.poll();
            System.out.println(i + ". " + u.getId());
            i++;
            
            if(adj.containsKey(u.getId())){
                for(Edge e : adj.get(u.getId())){
                    if(!vis.contains(e.getDest().getId())){
                        vis.add(e.getDest().getId());
                        q.add(e.getDest());
                    }
                }
            }
        }
    }

    @Override
    public void dfs(String start) {
        if (!proteins.containsKey(start)) return;
        System.out.println("DFS Traversal:");
        Stack<Protein> stk = new Stack<>(); // Stack for LIFO order
        HashSet<String> vis = new HashSet<>();
        
        Protein s = proteins.get(start);
        stk.push(s);
        
        int i = 1;
        while(!stk.isEmpty()){
            Protein u = stk.pop();
            if(!vis.contains(u.getId())){
                vis.add(u.getId());
                System.out.println(i + ". " + u.getId());
                i++;
                
                if(adj.containsKey(u.getId())){
                    List<Edge> nb = adj.get(u.getId());
                    // Reverse loop so neighbors are processed in consistent order with stack
                    for(int j = nb.size()-1; j >=0; j--){
                        Edge e = nb.get(j);
                        if(!vis.contains(e.getDest().getId())){
                            stk.push(e.getDest());
                        }
                    }
                }
            }
        }
    }
    
    // Priority Queue Entry Class 
    private class EntryPQ implements Comparable<EntryPQ> {
        Protein vertex;
        double cost;
        Protein predecessor;

        public EntryPQ(Protein vertex, double cost, Protein predecessor) {
            this.vertex = vertex;
            this.cost = cost;
            this.predecessor = predecessor;
        }

        @Override
        public int compareTo(EntryPQ other) {
            return Double.compare(this.cost, other.cost);
        }
    }
}