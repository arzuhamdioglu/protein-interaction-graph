# Protein-Protein Interaction (PPI) Network Analyzer

A Java application designed to represent and analyze **Protein-Protein Interaction (PPI)** networks using real biological data from the **STRING** database.

> *"Modeling cellular processes, disease mechanisms, and protein connectivity through directed, weighted graph analytics."*

---

## Project Overview

PPI networks represent proteins as vertices and their physical or functional interactions as directed edges weighted by confidence scores[cite: 17]. This project parses raw STRING dataset files, filters interactions dynamically based on a user-defined confidence threshold, and provides a suite of operations for protein lookup, interaction verification, pathfinding, and topological network analysis[cite: 8, 17].

---

## System Design & Data Structures

The software architecture follows Object-Oriented Programming (OOP) principles for modularity and reusability, centered around the `BioGraph` class implementing the `GraphADT` interface[cite: 17].

To balance strict data representation with runtime performance, the graph combines three structures:
* **Edge List (`ArrayList<Edge>`):** Serves as the primary graph storage, encapsulating the source protein, destination protein, and interaction confidence score[cite: 8, 17].
* **Auxiliary Adjacency List (`HashMap<String, List<Edge>>`):** Overcomes the $O(E)$ neighbor lookup bottleneck of a pure Edge List, enabling $O(1)$ average-time retrieval of outgoing edges to accelerate traversals and interaction checks[cite: 8, 17].
* **Protein Index (`HashMap<String, Protein>`):** Stores vertex objects by their unique String IDs for constant-time lookup[cite: 8, 17].

---

## Algorithms & Pathfinding

The system implements three distinct pathfinding strategies to analyze protein connectivity:

1. **Unweighted Shortest Path (Standard BFS)**
   Explores the graph layer by layer to guarantee the path with the minimum number of hops (edges) between two proteins, measuring topological distance regardless of edge weights[cite: 8, 18].
2. **Weighted Cheapest Path (Dijkstra's Algorithm)**
   Finds the path with the minimum cumulative edge weight using a `PriorityQueue` and a custom `EntryPQ` class that orders traversal candidates by total path cost[cite: 8, 18].
3. **Most Confident Path (Modified BFS)**
   Finds the shortest path in terms of hop count while prioritizing higher cumulative confidence scores whenever multiple paths of equal minimum length exist[cite: 8, 18]. Tracks both hop distance and accumulated score simultaneously, updating routes if an equally short path yields higher biological reliability[cite: 8, 18].

---

## Graph Metrics & Network Analysis

Beyond pathfinding, the application evaluates the overall topology of the filtered PPI network:
* **Average Degree:** Calculated as total edges divided by total vertices, reflecting network connectivity density[cite: 8, 19].
* **Reciprocity:** Measures the ratio of mutual interactions (where both $A \rightarrow B$ and $B \rightarrow A$ exist) by cross-checking reverse edges in the adjacency map[cite: 8, 19].
* **Graph Diameter:** Computes the longest shortest path across the network using all-pairs BFS ($O(V \cdot (V + E))$)[cite: 8, 19]. Because this operation is computationally intensive on dense graphs, an automatic safeguard skips diameter calculation when the filtered graph exceeds 5,000 vertices while computing it cleanly for higher-threshold subgraphs[cite: 8, 19].

---

## Tech Stack

* **Language:** Java[cite: 8, 17]
* **Design & Paradigms:** Object-Oriented Programming (OOP), Interface-driven ADT (`GraphADT`)[cite: 17]
* **Data Structures & Utilities:** Java Collections Framework (`ArrayList`, `HashMap`, `HashSet`, `LinkedList`, `PriorityQueue`, `Stack`), `BufferedReader` for file I/O[cite: 8]

---

## How to Run

1. Place all `.java` source files (`BioGraph.java`, `Edge.java`, `GraphADT.java`, `Main.java`, `Protein.java`) inside a `Graphbionew` package directory[cite: 8, 9, 10, 11, 12].
2. Place the STRING *Homo sapiens* v12.0 dataset files (`9606.protein.links.v12.0.txt` and `9606.protein.info.v12.0.txt`) in the project root directory[cite: 8, 11, 14].
3. Compile and run from the root directory:
   ```bash
   javac Graphbionew/*.java
   java Graphbionew.Main
