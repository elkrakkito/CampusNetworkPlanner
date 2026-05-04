// Author: Sebastian Pasara
// Course: CS2
// Semester: Fall 2025

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class CampusNetworkPlanner {

    private final int numConnections;
    private final String fileName;

    public CampusNetworkPlanner(int numConnections, String fileName) {
        this.numConnections = numConnections;
        this.fileName = fileName;
    }

    
    public String buildNetwork() {
        // Map campus name to integer ID 
        Map<String, Integer> campusId = new HashMap<>();

        // Read edges from file
        Edge[] edges = new Edge[numConnections];
        int edgeCount = 0;

        try (Scanner sc = new Scanner(new File(fileName))) {
            while (sc.hasNext() && edgeCount < numConnections) {
                String campusA = sc.next();
                if (!sc.hasNext()) {
                    break;
                }
                String campusB = sc.next();
                if (!sc.hasNextInt()) {
                    break;
                }
                int cost = sc.nextInt();

                int idA = getOrAssignId(campusId, campusA);
                int idB = getOrAssignId(campusId, campusB);

                // Store campus names 
                String left = campusA;
                String right = campusB;
                if (left.compareTo(right) > 0) {
                    String temp = left;
                    left = right;
                    right = temp;
                }

                edges[edgeCount] = new Edge(idA, idB, cost, left, right);
                edgeCount++;
            }
        } catch (FileNotFoundException e) {
            return "Error: Input file not found.";
        }

        // If fewer edges, trim the array
        if (edgeCount < edges.length) {
            edges = Arrays.copyOf(edges, edgeCount);
        }

        int vertexCount = campusId.size();

        // Kruskal's algorithm
        Arrays.sort(edges, (e1, e2) -> Integer.compare(e1.cost, e2.cost));

        // Disjoint Set Union
        int[] parent = new int[vertexCount];
        int[] rank = new int[vertexCount];
        for (int i = 0; i < vertexCount; i++) {
            parent[i] = i;
            rank[i] = 0;
        }

        List<Edge> selected = new ArrayList<>();
        int totalCost = 0;

        for (Edge e : edges) {
            int rootU = find(parent, e.u);
            int rootV = find(parent, e.v);

            if (rootU != rootV) {
                union(parent, rank, rootU, rootV);
                selected.add(e);
                totalCost += e.cost;

                if (selected.size() == vertexCount - 1) {
                    break;
                }
            }
        }

        // Sort edges lexicographically 
        selected.sort((e1, e2) -> {
            int cmp = e1.left.compareTo(e2.left);
            if (cmp != 0) {
                return cmp;
            }
            return e1.right.compareTo(e2.right);
        });

        // Build output string
        String lineSep = System.lineSeparator();
        StringBuilder sb = new StringBuilder();

        sb.append("Selected Connections:").append(lineSep);
        for (Edge e : selected) {
            sb.append(e.left)
              .append("---")
              .append(e.right)
              .append(" $")
              .append(e.cost)
              .append(lineSep);
        }

        sb.append(lineSep);
        sb.append("Total Cost: $").append(totalCost);

        return sb.toString();
    }

    // Helper to assign a new ID for a campus if it doesn't exist yet
    private int getOrAssignId(Map<String, Integer> campusId, String name) {
        Integer existing = campusId.get(name);
        if (existing != null) {
            return existing;
        }
        int newId = campusId.size();
        campusId.put(name, newId);
        return newId;
    }

    // Union-Find 
    private int find(int[] parent, int x) {
        if (parent[x] != x) {
            parent[x] = find(parent, parent[x]);
        }
        return parent[x];
    }

    // Union-Find
    private void union(int[] parent, int[] rank, int rootU, int rootV) {
        if (rank[rootU] < rank[rootV]) {
            parent[rootU] = rootV;
        } else if (rank[rootU] > rank[rootV]) {
            parent[rootV] = rootU;
        } else {
            parent[rootV] = rootU;
            rank[rootU]++;
        }
    }

    private static class Edge {
        int u;
        int v;
        int cost;
        String left;   // smaller campus name
        String right;  // larger campus name

        Edge(int u, int v, int cost, String left, String right) {
            this.u = u;
            this.v = v;
            this.cost = cost;
            this.left = left;
            this.right = right;
        }
    }
}
