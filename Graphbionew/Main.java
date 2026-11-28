package Graphbionew;

import java.util.Scanner;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        
        GraphADT graph = new BioGraph();
        Scanner sc = new Scanner(System.in);
        
        boolean loop = true;
        
        System.out.println("--- CME2201 Assignment 2: Protein Interaction Graph ---");
        
        while (loop) {
            System.out.println("\nMENU OPTIONS:");
            System.out.println("1. Load Graph (Filter by Threshold)");
            System.out.println("2. Search Protein Information");
            System.out.println("3. Check Interaction Between Two Proteins");
            System.out.println("4. Find Paths (Shortest, Cheapest, Most Confident)");
            System.out.println("5. Calculate Graph Metrics");
            System.out.println("6. Graph Traversal (BFS & DFS)");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");
            
            int option = -1;
            try {
                String tmp = sc.nextLine();
                if(!tmp.isEmpty()) option = Integer.parseInt(tmp);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
                continue;
            }

            switch (option) {
                case 1:
                    System.out.print("Enter threshold value (e.g. 900): ");
                    try {
                        double th = Double.parseDouble(sc.nextLine());
                        graph.loadGraph("9606.protein.links.v12.0.txt", "9606.protein.info.v12.0.txt", th);
                    } catch (Exception e) {
                        System.out.println("Invalid input format.");
                    }
                    break;
                case 2:
                    System.out.print("Enter Protein ID: ");
                    String pid = sc.nextLine().trim(); 
                    graph.searchProtein(pid);
                    break;
                case 3:
                    System.out.print("First Protein ID: ");
                    String p1 = sc.nextLine().trim();
                    System.out.print("Second Protein ID: ");
                    String p2 = sc.nextLine().trim();
                    graph.checkInteraction(p1, p2);
                    break;
                case 4:
                    System.out.print("Start Node ID: ");
                    String start = sc.nextLine().trim();
                    System.out.print("Target Node ID: ");
                    String end = sc.nextLine().trim();
                    
                    System.out.println("\n--- Calculating Paths ---");
                    
                    // 1. Shortest
                    graph.findShortestPath(start, end);
                    System.out.println(); 
                    
                    // 2. Cheapest
                    graph.findCheapestPath(start, end);
                    System.out.println(); 
                    
                    // 3. Most Confident
                    graph.findMostConfidentPath(start, end);
                    break;
                case 5:
                    graph.calcMetrics();
                    break;
                case 6:
                    System.out.print("Start Node for Traversal: ");
                    String root = sc.nextLine().trim();
                    graph.bfs(root);
                    graph.dfs(root);
                    break;
                case 0:
                    loop = false;
                    System.out.println("Exiting program...");
                    break;
                default:
                    System.out.println("Invalid choice, please try again.");
            }
        }
        sc.close();
    }
}