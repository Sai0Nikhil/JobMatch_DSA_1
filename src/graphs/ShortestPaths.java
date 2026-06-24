package graphs;

import java.util.*;

/**
 * CO4 - ShortestPaths.java
 * Implements Dijkstra, Bellman-Ford, and Floyd-Warshall shortest path algorithms
 * for the JobMatch Intelligent Recruitment System.
 *
 * Mapped to JobMatch:
 *   Dijkstra       -> Single-source shortest path for career transitions.
 *   Bellman-Ford   -> Transition paths with skill synergy discounts (negative edge weights).
 *   Floyd-Warshall -> All-pairs shortest path transition map between all skills.
 *
 * Team: 2500030259-Gurucharan | 2500030370-Mastan | 2500030215-Rushmanth
 */
public class ShortestPaths {

    // Simple Edge representation for directed graph
    static class Edge {
        String src, dest;
        int weight;
        Edge(String src, String dest, int weight) {
            this.src = src; this.dest = dest; this.weight = weight;
        }
    }

    // A static set of predefined skills for path demonstrations
    private static final String[] SKILLS = {
        "Java", "Spring Boot", "Microservices", "Docker", "Kubernetes",
        "JavaScript", "TypeScript", "React", "Node.js", "SQL", "NoSQL", "Deep Learning"
    };

    // Directed adjacency list representation
    private static Map<String, List<Edge>> adjList = new HashMap<>();
    private static List<Edge> allEdges = new ArrayList<>();

    static {
        // Prepopulate career path graph
        for (String s : SKILLS) {
            adjList.put(s, new ArrayList<>());
        }
        
        // Positive weights represent difficulty or study hours required
        addEdge("Java", "Spring Boot", 20);
        addEdge("Spring Boot", "Microservices", 30);
        addEdge("Java", "Microservices", 60); // direct path but slower than step-by-step
        addEdge("Microservices", "Docker", 15);
        addEdge("Docker", "Kubernetes", 25);
        addEdge("JavaScript", "TypeScript", 10);
        addEdge("TypeScript", "React", 15);
        addEdge("JavaScript", "React", 20);
        addEdge("React", "Node.js", 25);
        addEdge("JavaScript", "Node.js", 30);
        addEdge("Node.js", "NoSQL", 15);
        addEdge("SQL", "NoSQL", 20);
        addEdge("NoSQL", "Docker", 20);
        addEdge("Java", "SQL", 15);
        addEdge("TypeScript", "Node.js", 15);
    }

    private static void addEdge(String src, String dest, int w) {
        Edge e = new Edge(src, dest, w);
        adjList.putIfAbsent(src, new ArrayList<>());
        adjList.putIfAbsent(dest, new ArrayList<>());
        adjList.get(src).add(e);
        allEdges.add(e);
    }

    // =========================================================================
    //  DIJKSTRA'S ALGORITHM (Single Source Shortest Path - Non-negative weights)
    // =========================================================================
    public static void demonstrateDijkstra(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO4 – Dijkstra Career Path Finder         ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        System.out.print("  Enter Starting Skill (e.g. Java, JavaScript): ");
        String start = matchSkill(sc.nextLine().trim());
        System.out.print("  Enter Target Role/Skill (e.g. Kubernetes, React): ");
        String target = matchSkill(sc.nextLine().trim());

        if (start == null || target == null) {
            System.out.println("  [!] Invalid start or target skill name.");
            return;
        }

        runDijkstra(start, target);
    }

    static class DijkstraNode implements Comparable<DijkstraNode> {
        String vertex;
        int dist;
        DijkstraNode(String v, int d) {
            this.vertex = v; this.dist = d;
        }
        @Override public int compareTo(DijkstraNode o) {
            return Integer.compare(this.dist, o.dist);
        }
    }

    private static void runDijkstra(String start, String target) {
        PriorityQueue<DijkstraNode> pq = new PriorityQueue<>();
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (String s : adjList.keySet()) {
            dist.put(s, Integer.MAX_VALUE);
        }

        dist.put(start, 0);
        pq.add(new DijkstraNode(start, 0));

        while (!pq.isEmpty()) {
            DijkstraNode curr = pq.poll();
            String u = curr.vertex;

            if (visited.contains(u)) continue;
            visited.add(u);

            if (u.equals(target)) break;

            for (Edge e : adjList.getOrDefault(u, new ArrayList<>())) {
                if (!visited.contains(e.dest)) {
                    int newDist = dist.get(u) + e.weight;
                    if (newDist < dist.get(e.dest)) {
                        dist.put(e.dest, newDist);
                        parent.put(e.dest, u);
                        pq.add(new DijkstraNode(e.dest, newDist));
                    }
                }
            }
        }

        if (dist.get(target) == Integer.MAX_VALUE) {
            System.out.println("\n  ✗ No career learning path from " + start + " to " + target);
        } else {
            List<String> path = new ArrayList<>();
            String step = target;
            while (step != null) {
                path.add(0, step);
                step = parent.get(step);
            }
            System.out.println("\n  ✓ Career Learning Path Found:");
            System.out.println("    " + String.join(" ➔ ", path));
            System.out.println("    Total estimated learning hours required: " + dist.get(target) + " hrs");
        }
    }


    // =========================================================================
    //  BELLMAN-FORD ALGORITHM (Single Source - Negative edges / Synergy discounts)
    // =========================================================================
    public static void demonstrateBellmanFord(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║      CO4 – Bellman-Ford Skill Synergy Finder     ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        
        System.out.print("  Enter Starting Skill (e.g. Java): ");
        String start = matchSkill(sc.nextLine().trim());
        System.out.print("  Enter Target Skill (e.g. Kubernetes): ");
        String target = matchSkill(sc.nextLine().trim());

        if (start == null || target == null) {
            System.out.println("  [!] Invalid skill name.");
            return;
        }

        // We will duplicate edges and add some synergy negative weights:
        // E.g. learning Docker after Microservices has a discount of -10 hours.
        List<Edge> edgesWithSynergy = new ArrayList<>(allEdges);
        // Let's modify a few edges to have negative values for synergy:
        for (int i = 0; i < edgesWithSynergy.size(); i++) {
            Edge old = edgesWithSynergy.get(i);
            if (old.src.equals("Microservices") && old.dest.equals("Docker")) {
                edgesWithSynergy.set(i, new Edge("Microservices", "Docker", -5)); // Discount!
            } else if (old.src.equals("TypeScript") && old.dest.equals("React")) {
                edgesWithSynergy.set(i, new Edge("TypeScript", "React", -8)); // Synergy!
            }
        }

        runBellmanFord(edgesWithSynergy, start, target);
    }

    private static void runBellmanFord(List<Edge> edges, String start, String target) {
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();

        for (String s : adjList.keySet()) {
            dist.put(s, 1000000); // represents infinity
        }
        dist.put(start, 0);

        int V = adjList.size();
        // Relax edges V-1 times
        for (int i = 1; i < V; i++) {
            for (Edge e : edges) {
                if (dist.get(e.src) != 1000000 && dist.get(e.src) + e.weight < dist.get(e.dest)) {
                    dist.put(e.dest, dist.get(e.src) + e.weight);
                    parent.put(e.dest, e.src);
                }
            }
        }

        // Check negative weight cycles
        boolean cycle = false;
        for (Edge e : edges) {
            if (dist.get(e.src) != 1000000 && dist.get(e.src) + e.weight < dist.get(e.dest)) {
                cycle = true;
                break;
            }
        }

        if (cycle) {
            System.out.println("\n  [!] Alert: Skill Network contains an infinite synergy loop (Negative Cycle)!");
            System.out.println("      Learning these skills would theoretically take negative infinite time!");
            return;
        }

        if (dist.get(target) == 1000000) {
            System.out.println("\n  ✗ No learning path from " + start + " to " + target);
        } else {
            List<String> path = new ArrayList<>();
            String step = target;
            while (step != null) {
                path.add(0, step);
                step = parent.get(step);
            }
            System.out.println("\n  ✓ Career Path Found with Synergies (Negative weights):");
            System.out.println("    " + String.join(" ➔ ", path));
            System.out.println("    Estimated net learning effort: " + dist.get(target) + " units");
        }
    }


    // =========================================================================
    //  FLOYD-WARSHALL ALGORITHM (All-Pairs Shortest Path)
    // =========================================================================
    public static void demonstrateFloydWarshall(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO4 – Floyd-Warshall All-Pairs Matrix     ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        int V = SKILLS.length;
        int[][] dist = new int[V][V];
        String[][] path = new String[V][V];

        // Initialize distance matrix
        for (int i = 0; i < V; i++) {
            for (int j = 0; j < V; j++) {
                if (i == j) {
                    dist[i][j] = 0;
                } else {
                    dist[i][j] = 1000000; // Infinity
                }
                path[i][j] = "";
            }
        }

        // Add edge weights
        for (Edge e : allEdges) {
            int uIdx = getSkillIdx(e.src);
            int vIdx = getSkillIdx(e.dest);
            if (uIdx != -1 && vIdx != -1) {
                dist[uIdx][vIdx] = e.weight;
            }
        }

        // Run Floyd-Warshall
        for (int k = 0; k < V; k++) {
            for (int i = 0; i < V; i++) {
                for (int j = 0; j < V; j++) {
                    if (dist[i][k] != 1000000 && dist[k][j] != 1000000
                            && dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                    }
                }
            }
        }

        // Display matrix (subset of skills to fit screen)
        System.out.println("\n  All-Pairs Shortest Paths Matrix (Units of learning hours):");
        System.out.println("  " + "─".repeat(80));
        System.out.print("  Skill      ");
        for (int i = 0; i < Math.min(6, V); i++) {
            System.out.printf("| %-10.10s ", SKILLS[i]);
        }
        System.out.println("|");
        System.out.println("  " + "─".repeat(80));
        
        for (int i = 0; i < Math.min(6, V); i++) {
            System.out.printf("  %-10.10s ", SKILLS[i]);
            for (int j = 0; j < Math.min(6, V); j++) {
                int d = dist[i][j];
                if (d == 1000000) {
                    System.out.printf("| %-10s ", "INF");
                } else {
                    System.out.printf("| %-10d ", d);
                }
            }
            System.out.println("|");
        }
        System.out.println("  " + "─".repeat(80));
    }


    // =========================================================================
    //  ALGORITHM COMPARISON BENCHMARK (Dijkstra vs Bellman-Ford vs Floyd-Warshall)
    // =========================================================================
    public static void compareAlgorithms() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║        CO4 – Shortest Path Algorithms Comparison ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        int iterations = 10000;
        String start = "Java";
        String target = "Kubernetes";

        System.out.println("  Running Dijkstra, Bellman-Ford, and Floyd-Warshall " + iterations + " times...");

        // Dijkstra's
        long t1 = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            runDijkstraDry(start, target);
        }
        long t2 = System.nanoTime();
        double dijkstraTime = (t2 - t1) / 1e6;

        // Bellman-Ford
        long t3 = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            runBellmanFordDry(allEdges, start, target);
        }
        long t4 = System.nanoTime();
        double bfTime = (t4 - t3) / 1e6;

        // Floyd-Warshall (Runs on the whole matrix, we run it fewer times because it is O(V^3))
        long t5 = System.nanoTime();
        for (int i = 0; i < iterations / 100; i++) {
            runFloydWarshallDry();
        }
        long t6 = System.nanoTime();
        double fwTime = ((t6 - t5) / 1e6) * 100; // Scaled to same iteration count

        System.out.println("\n  Performance Results (" + iterations + " runs):");
        System.out.println("  " + "─".repeat(50));
        System.out.printf("  %-25s : %10.2f ms   (Complexity: O((V+E) log V))%n", "Dijkstra's Algorithm", dijkstraTime);
        System.out.printf("  %-25s : %10.2f ms   (Complexity: O(V * E))%n", "Bellman-Ford Algorithm", bfTime);
        System.out.printf("  %-25s : %10.2f ms   (Complexity: O(V^3))%n", "Floyd-Warshall (scaled)", fwTime);
        System.out.println("  " + "─".repeat(50));
        System.out.println("\n  Conclusion: Dijkstra is best for single-source positive paths.");
        System.out.println("  Bellman-Ford is needed when negative edge weights (synergies) are present.");
        System.out.println("  Floyd-Warshall is efficient when we query paths between many different pairs.");
    }

    private static void runDijkstraDry(String start, String target) {
        PriorityQueue<DijkstraNode> pq = new PriorityQueue<>();
        Map<String, Integer> dist = new HashMap<>();
        for (String s : adjList.keySet()) dist.put(s, Integer.MAX_VALUE);
        dist.put(start, 0);
        pq.add(new DijkstraNode(start, 0));
        while (!pq.isEmpty()) {
            DijkstraNode curr = pq.poll();
            String u = curr.vertex;
            if (u.equals(target)) break;
            for (Edge e : adjList.getOrDefault(u, new ArrayList<>())) {
                int newDist = dist.get(u) + e.weight;
                if (newDist < dist.get(e.dest)) {
                    dist.put(e.dest, newDist);
                    pq.add(new DijkstraNode(e.dest, newDist));
                }
            }
        }
    }

    private static void runBellmanFordDry(List<Edge> edges, String start, String target) {
        Map<String, Integer> dist = new HashMap<>();
        for (String s : adjList.keySet()) dist.put(s, 1000000);
        dist.put(start, 0);
        int V = adjList.size();
        for (int i = 1; i < V; i++) {
            for (Edge e : edges) {
                if (dist.get(e.src) != 1000000 && dist.get(e.src) + e.weight < dist.get(e.dest)) {
                    dist.put(e.dest, dist.get(e.src) + e.weight);
                }
            }
        }
    }

    private static void runFloydWarshallDry() {
        int V = SKILLS.length;
        int[][] dist = new int[V][V];
        for (int i = 0; i < V; i++) {
            for (int j = 0; j < V; j++) {
                dist[i][j] = (i == j) ? 0 : 1000000;
            }
        }
        for (Edge e : allEdges) {
            int u = getSkillIdx(e.src);
            int v = getSkillIdx(e.dest);
            if (u != -1 && v != -1) dist[u][v] = e.weight;
        }
        for (int k = 0; k < V; k++) {
            for (int i = 0; i < V; i++) {
                for (int j = 0; j < V; j++) {
                    if (dist[i][k] != 1000000 && dist[k][j] != 1000000
                            && dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                    }
                }
            }
        }
    }


    // Helper methods
    private static String matchSkill(String input) {
        for (String s : SKILLS) {
            if (s.equalsIgnoreCase(input)) return s;
        }
        return null;
    }

    private static int getSkillIdx(String name) {
        for (int i = 0; i < SKILLS.length; i++) {
            if (SKILLS[i].equalsIgnoreCase(name)) return i;
        }
        return -1;
    }
}
