import java.util.*;

public class GraphAlgorithms {

    // Task 1 & Task 2: Graph representation using adjacency list

    static Map<String, List<String>> buildGraph() {
        Map<String, List<String>> graph = new LinkedHashMap<>();
        graph.put("A", Arrays.asList("C", "B", "D"));
        graph.put("B", Arrays.asList("A", "C", "E", "G"));
        graph.put("C", Arrays.asList("A", "B", "D"));
        graph.put("D", Arrays.asList("C", "A"));
        graph.put("E", Arrays.asList("G", "F", "B"));
        graph.put("F", Arrays.asList("G", "E"));
        graph.put("G", Arrays.asList("F", "B"));
        return graph;
    }

    // Task 1: Depth First Search (DFS) — iterative with stack

    static void dfs(Map<String, List<String>> graph, String source) {
        System.out.println("=== TASK 1: Depth First Search (DFS) from source: " + source + " ===");

        Set<String> visited = new LinkedHashSet<>();
        Deque<String> stack = new ArrayDeque<>();

        stack.push(source);
        System.out.println("Initial stack: [" + source + "]");
        System.out.println();

        int step = 1;
        while (!stack.isEmpty()) {
            String node = stack.pop();

            if (visited.contains(node)) {
                System.out.println("Step " + step + ": Pop " + node + " → already visited, skip");
                step++;
                continue;
            }

            visited.add(node);
            System.out.print("Step " + step + ": Visit " + node);

            List<String> neighbors = graph.getOrDefault(node, Collections.emptyList());
            // Push neighbors in reverse order so that first neighbor is processed first
            List<String> toAdd = new ArrayList<>();
            for (String neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    toAdd.add(neighbor);
                }
            }
            // Push in reverse so leftmost (first in list) is on top
            Collections.reverse(toAdd);
            for (String n : toAdd) {
                stack.push(n);
            }

            System.out.print(" | Neighbors: " + neighbors);
            System.out.print(" | Added to stack: " + toAdd);
            System.out.print(" | Stack now: " + stack);
            System.out.println(" | Visited: " + visited);
            step++;
        }

        System.out.println();
        System.out.println("DFS visit order: " + visited);
        System.out.println();
    }

    // Task 2: Breadth First Search (BFS) — using queue

    static void bfs(Map<String, List<String>> graph, String source) {
        System.out.println("=== TASK 2: Breadth First Search (BFS) from source: " + source + " ===");

        Set<String> visited = new LinkedHashSet<>();
        Queue<String> queue = new LinkedList<>();

        visited.add(source);
        queue.add(source);
        System.out.println("Initial queue: [" + source + "]");
        System.out.println();

        int step = 1;
        while (!queue.isEmpty()) {
            String node = queue.poll();
            System.out.print("Step " + step + ": Dequeue " + node);

            List<String> neighbors = graph.getOrDefault(node, Collections.emptyList());
            List<String> addedToQueue = new ArrayList<>();

            for (String neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                    addedToQueue.add(neighbor);
                }
            }

            System.out.print(" | Neighbors: " + neighbors);
            System.out.print(" | Enqueued: " + addedToQueue);
            System.out.print(" | Queue now: " + queue);
            System.out.println(" | Visited: " + visited);
            step++;
        }

        System.out.println();
        System.out.println("BFS visit order: " + visited);
        System.out.println();
    }

    // Task 4: Dijkstra's Shortest Path Algorithm
    // Scottish road network: Edinburgh → Dundee

    static void dijkstra() {
        System.out.println("=== TASK 4: Dijkstra's Shortest Path — Edinburgh to Dundee ===");
        System.out.println();

        // Build weighted graph
        // Edges: Glasgow-Perth=N/A, Glasgow-Stirling=50, Glasgow-Edinburgh=70
        //        Stirling-Perth=40, Stirling-Edinburgh=50
        //        Perth-Dundee=60, Perth-Edinburgh=100
        Map<String, Map<String, Integer>> wGraph = new LinkedHashMap<>();

        addEdge(wGraph, "Glasgow",   "Stirling",  50);
        addEdge(wGraph, "Glasgow",   "Edinburgh", 70);
        addEdge(wGraph, "Stirling",  "Glasgow",   50);
        addEdge(wGraph, "Stirling",  "Perth",     40);
        addEdge(wGraph, "Stirling",  "Edinburgh", 50);
        addEdge(wGraph, "Edinburgh", "Glasgow",   70);
        addEdge(wGraph, "Edinburgh", "Stirling",  50);
        addEdge(wGraph, "Edinburgh", "Perth",     100);
        addEdge(wGraph, "Perth",     "Stirling",  40);
        addEdge(wGraph, "Perth",     "Edinburgh", 100);
        addEdge(wGraph, "Perth",     "Dundee",    60);
        addEdge(wGraph, "Dundee",    "Perth",     60);

        String source = "Edinburgh";
        String target = "Dundee";

        // dist map
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        Set<String> settled = new HashSet<>();

        for (String node : wGraph.keySet()) {
            dist.put(node, Integer.MAX_VALUE);
            prev.put(node, null);
        }
        dist.put(source, 0);

        // Priority queue: (distance, node)
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        List<String> nodes = new ArrayList<>(wGraph.keySet());
        Map<String, Integer> nodeIndex = new HashMap<>();
        for (int i = 0; i < nodes.size(); i++) nodeIndex.put(nodes.get(i), i);

        pq.offer(new int[]{0, nodeIndex.get(source)});

        System.out.println("Initial distances: " + source + "=0, all others=∞");
        System.out.println();

        int step = 1;
        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int d = curr[0];
            String u = nodes.get(curr[1]);

            if (settled.contains(u)) continue;
            settled.add(u);

            System.out.println("Step " + step + ": Process node " + u + " (dist=" + d + ")");

            Map<String, Integer> neighbors = wGraph.getOrDefault(u, Collections.emptyMap());
            for (Map.Entry<String, Integer> entry : neighbors.entrySet()) {
                String v = entry.getKey();
                int weight = entry.getValue();
                if (!settled.contains(v)) {
                    int newDist = dist.get(u) + weight;
                    System.out.print("   Edge " + u + " → " + v + " (w=" + weight
                            + "): " + dist.get(u) + " + " + weight + " = " + newDist);
                    if (newDist < dist.get(v)) {
                        dist.put(v, newDist);
                        prev.put(v, u);
                        pq.offer(new int[]{newDist, nodeIndex.get(v)});
                        System.out.println(" → UPDATE dist[" + v + "] = " + newDist);
                    } else {
                        System.out.println(" → no improvement (current=" + dist.get(v) + ")");
                    }
                }
            }

            System.out.println("   Current distances: " + dist);
            System.out.println();
            step++;
        }

        // Reconstruct path
        List<String> path = new ArrayList<>();
        String cur = target;
        while (cur != null) {
            path.add(0, cur);
            cur = prev.get(cur);
        }

        System.out.println("=== RESULT ===");
        System.out.println("Shortest path from " + source + " to " + target + ": " + path);
        System.out.println("Total distance: " + dist.get(target) + " miles");
    }

    static void addEdge(Map<String, Map<String, Integer>> graph, String from, String to, int weight) {
        graph.computeIfAbsent(from, k -> new LinkedHashMap<>()).put(to, weight);
    }

    // Main

    public static void main(String[] args) {
        Map<String, List<String>> graph = buildGraph();

        System.out.println("Graph adjacency list:");
        for (Map.Entry<String, List<String>> entry : graph.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue());
        }
        System.out.println();

        // Task 1: DFS
        dfs(graph, "A");

        // Task 2: BFS
        bfs(graph, "A");

        // Task 4: Dijkstra
        dijkstra();
    }
}
