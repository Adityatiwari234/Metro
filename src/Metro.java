// ============================================================
//  METRO SYSTEM — Complete DSA Implementation in Java
//  Data Structures: Graph (Adjacency List), Min-Heap (PriorityQueue)
//  Algorithms: Dijkstra's Shortest Path, BFS, DFS
// ============================================================

import java.util.*;

public class Metro {

    // ─────────────────────────────────────────────────────────
    // 1. EDGE — represents a connection between two stations
    // ─────────────────────────────────────────────────────────
    static class Edge {
        String to;
        int    weight;
        String line;

        Edge(String to, int weight, String line) {
            this.to     = to;
            this.weight = weight;
            this.line   = line;
        }

        @Override
        public String toString() {
            return to + "(" + weight + "min," + line + ")";
        }
    }


    // 2. NODE — used inside the Min-Heap (Priority Queue)
    //    Comparable so Java's PriorityQueue keeps min-dist on top

    static class HeapNode implements Comparable<HeapNode> {
        String node;
        int    dist;

        HeapNode(String node, int dist) {
            this.node = node;
            this.dist = dist;
        }

        @Override
        public int compareTo(HeapNode other) {
            return Integer.compare(this.dist, other.dist); // min-heap
        }
    }

    // 3. DIJKSTRA RESULT — bundles dist

    static class DijkstraResult {
        Map<String, Integer> dist;
        Map<String, String>  prev;
        Map<String, String>  prevLine;

        DijkstraResult(Map<String, Integer> dist,
                       Map<String, String>  prev,
                       Map<String, String>  prevLine) {
            this.dist     = dist;
            this.prev     = prev;
            this.prevLine = prevLine;
        }
    }


    // 4. FARE RESULT — bundles ticket info

    static class FareResult {
        int          fare;
        int          travelTime;
        List<String> path;
        int          transfers;
        List<String> linesUsed;

        FareResult(int fare, int travelTime, List<String> path,
                   int transfers, List<String> linesUsed) {
            this.fare       = fare;
            this.travelTime = travelTime;
            this.path       = path;
            this.transfers  = transfers;
            this.linesUsed  = linesUsed;
        }
    }


    // 5. METRO GRAPH
    //    Weighted undirected graph using adjacency list
    //    Map<String, List<Edge>>

    static class MetroGraph {

        // Adjacency list: station -> list of edges
        private final Map<String, List<Edge>> adj   = new LinkedHashMap<>();
        // Station -> zone number
        private final Map<String, Integer>    zones = new HashMap<>();
        // Line name -> ordered list of stations
        private final Map<String, List<String>> lines = new LinkedHashMap<>();

        // Add a station node — O(1)
        void addStation(String name, int zone) {
            if (!adj.containsKey(name)) {
                adj.put(name, new ArrayList<>());
                zones.put(name, zone);
            }
        }

        // Add undirected weighted edge — O(1)
        void addEdge(String u, String v, int weight, String line) {
            adj.get(u).add(new Edge(v, weight, line));
            adj.get(v).add(new Edge(u, weight, line));
        }

        // Register a metro line
        void addLine(String name, List<String> stations) {
            lines.put(name, stations);
        }

        // Get neighbours of a station — O(degree)
        List<Edge> getNeighbours(String station) {
            return adj.getOrDefault(station, Collections.emptyList());
        }

        int stationCount() { return adj.size(); }

        int edgeCount() {
            int total = 0;
            for (List<Edge> edges : adj.values()) total += edges.size();
            return total / 2; // undirected, counted twice
        }


        // DIJKSTRA'S ALGORITHM
        // Time:  O((V + E) log V)  — Java PriorityQueue is a min-heap
        // Space: O(V)

        DijkstraResult dijkstra(String src) {
            Map<String, Integer> dist     = new HashMap<>();
            Map<String, String>  prev     = new HashMap<>();
            Map<String, String>  prevLine = new HashMap<>();
            Set<String>          visited  = new HashSet<>();

            // Initialise all distances to Integer.MAX_VALUE (infinity)
            for (String station : adj.keySet()) {
                dist.put(station, Integer.MAX_VALUE);
                prev.put(station, null);
            }
            dist.put(src, 0);

            // Java's PriorityQueue is a min-heap by default when given Comparable
            PriorityQueue<HeapNode> pq = new PriorityQueue<>();
            pq.offer(new HeapNode(src, 0));

            while (!pq.isEmpty()) {
                HeapNode curr = pq.poll();
                String node   = curr.node;
                int    d      = curr.dist;

                if (visited.contains(node)) continue; // stale entry
                visited.add(node);

                for (Edge edge : getNeighbours(node)) {
                    if (dist.get(node) == Integer.MAX_VALUE) continue;
                    int newDist = dist.get(node) + edge.weight;
                    if (newDist < dist.get(edge.to)) {
                        dist.put(edge.to, newDist);
                        prev.put(edge.to, node);
                        prevLine.put(edge.to, edge.line);
                        pq.offer(new HeapNode(edge.to, newDist));
                    }
                }
            }

            return new DijkstraResult(dist, prev, prevLine);
        }

        // Reconstruct path from dijkstra result — O(V)
        List<String> getPath(Map<String, String> prev, String src, String dst) {
            LinkedList<String> path = new LinkedList<>();
            String cur = dst;
            while (cur != null) {
                path.addFirst(cur);
                if (cur.equals(src)) break;
                cur = prev.get(cur);
            }
            if (path.isEmpty() || !path.getFirst().equals(src)) return null;
            return path;
        }

        // ─────────────────────────────────────────────────────
        // BFS — Breadth-First Search
        // Finds all stations reachable within maxDepth stops
        // Time:  O(V + E)
        // Space: O(V)
        // ─────────────────────────────────────────────────────
        Map<String, Integer> bfs(String src, int maxDepth) {
            Map<String, Integer> visited = new LinkedHashMap<>(); // station -> depth
            Queue<String> queue          = new LinkedList<>();
            Map<String, Integer> depth   = new HashMap<>();

            visited.put(src, 0);
            depth.put(src, 0);
            queue.offer(src);

            while (!queue.isEmpty()) {
                String node = queue.poll();
                int    d    = depth.get(node);

                if (d >= maxDepth) continue;

                for (Edge edge : getNeighbours(node)) {
                    if (!visited.containsKey(edge.to)) {
                        visited.put(edge.to, d + 1);
                        depth.put(edge.to, d + 1);
                        queue.offer(edge.to);
                    }
                }
            }
            return visited;
        }

        // ─────────────────────────────────────────────────────
        // DFS — Depth-First Search (iterative to avoid stack overflow)
        // Traverses all reachable stations
        // Time:  O(V + E)
        // Space: O(V)
        // ─────────────────────────────────────────────────────
        List<String> dfs(String src) {
            List<String>    order   = new ArrayList<>();
            Set<String>     visited = new LinkedHashSet<>();
            Deque<String>   stack   = new ArrayDeque<>();

            stack.push(src);

            while (!stack.isEmpty()) {
                String node = stack.pop();
                if (visited.contains(node)) continue;
                visited.add(node);
                order.add(node);

                // Push neighbours in reverse so left-most is processed first
                List<Edge> neighbours = getNeighbours(node);
                for (int i = neighbours.size() - 1; i >= 0; i--) {
                    String neighbour = neighbours.get(i).to;
                    if (!visited.contains(neighbour)) {
                        stack.push(neighbour);
                    }
                }
            }
            return order;
        }

        // Check full network connectivity — O(V + E)
        boolean isConnected() {
            if (adj.isEmpty()) return true;
            String src     = adj.keySet().iterator().next();
            List<String> visited = dfs(src);
            return visited.size() == adj.size();
        }

        // ─────────────────────────────────────────────────────
        // FARE CALCULATOR
        // Based on travel time slabs + line transfers
        // ─────────────────────────────────────────────────────
        FareResult calculateFare(String src, String dst) {
            DijkstraResult result = dijkstra(src);
            int travelTime = result.dist.getOrDefault(dst, Integer.MAX_VALUE);
            if (travelTime == Integer.MAX_VALUE) return null;

            List<String> path = getPath(result.prev, src, dst);
            if (path == null) return null;

            // Fare slabs (in minutes)
            int fare;
            if      (travelTime <= 5)  fare = 10;
            else if (travelTime <= 10) fare = 20;
            else if (travelTime <= 20) fare = 30;
            else if (travelTime <= 30) fare = 40;
            else                       fare = 50;

            // Lines used along the path
            List<String> linesUsed  = new ArrayList<>();
            Set<String>  uniqueLines = new LinkedHashSet<>();
            for (int i = 1; i < path.size(); i++) {
                String line = result.prevLine.get(path.get(i));
                if (line != null) {
                    linesUsed.add(line);
                    uniqueLines.add(line);
                }
            }
            int transfers = Math.max(0, uniqueLines.size() - 1);

            return new FareResult(fare, travelTime, path, transfers,
                    new ArrayList<>(uniqueLines));
        }

        // ─────────────────────────────────────────────────────
        // PRINT ADJACENCY LIST
        // ─────────────────────────────────────────────────────
        void printGraph() {
            System.out.println("\n═══════════════════════════════════════════════");
            System.out.println("  METRO GRAPH — Adjacency List");
            System.out.printf ("  Stations: %d  |  Edges: %d%n", stationCount(), edgeCount());
            System.out.println("═══════════════════════════════════════════════");
            for (Map.Entry<String, List<Edge>> entry : adj.entrySet()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < entry.getValue().size(); i++) {
                    if (i > 0) sb.append("  →  ");
                    sb.append(entry.getValue().get(i));
                }
                System.out.printf("  %-14s │  %s%n", entry.getKey(), sb);
            }
            System.out.println("═══════════════════════════════════════════════\n");
        }
    }

    // ─────────────────────────────────────────────────────────
    // 6. BUILD THE METRO NETWORK
    // ─────────────────────────────────────────────────────────
    static MetroGraph buildMetroNetwork() {
        MetroGraph metro = new MetroGraph();

        // Stations (name, zone)
        String[][] stations = {
                {"Airport","1"}, {"Central","1"}, {"Museum","2"},
                {"TechPark","2"}, {"EastEnd","3"}, {"WestGate","1"},
                {"Stadium","2"}, {"Market","2"}, {"University","2"},
                {"Harbor","3"}, {"Junction","1"}, {"Hub","2"}
        };
        for (String[] s : stations)
            metro.addStation(s[0], Integer.parseInt(s[1]));

        // Red Line (horizontal top)
        metro.addEdge("Airport",    "Central",     3, "Red");
        metro.addEdge("Central",    "Museum",      4, "Red");
        metro.addEdge("Museum",     "TechPark",    3, "Red");
        metro.addEdge("TechPark",   "EastEnd",     5, "Red");

        // Blue Line (horizontal bottom)
        metro.addEdge("WestGate",   "Stadium",     3, "Blue");
        metro.addEdge("Stadium",    "Market",      4, "Blue");
        metro.addEdge("Market",     "University",  3, "Blue");
        metro.addEdge("University", "Harbor",      5, "Blue");

        // Green Line (vertical left)
        metro.addEdge("Airport",    "WestGate",    6, "Green");
        metro.addEdge("Central",    "Junction",    4, "Green");
        metro.addEdge("Junction",   "Stadium",     4, "Green");

        // Amber Line (vertical right)
        metro.addEdge("TechPark",   "Hub",         4, "Amber");
        metro.addEdge("Hub",        "University",  4, "Amber");
        metro.addEdge("EastEnd",    "Harbor",      6, "Amber");

        // Purple Cross Link
        metro.addEdge("Junction",   "Hub",         5, "Purple");
        metro.addEdge("Museum",     "Market",      6, "Purple");

        // Line registry
        metro.addLine("Red",    Arrays.asList("Airport","Central","Museum","TechPark","EastEnd"));
        metro.addLine("Blue",   Arrays.asList("WestGate","Stadium","Market","University","Harbor"));
        metro.addLine("Green",  Arrays.asList("Airport","WestGate","Junction","Stadium"));
        metro.addLine("Amber",  Arrays.asList("TechPark","Hub","University","Harbor"));
        metro.addLine("Purple", Arrays.asList("Junction","Hub","Museum","Market"));

        return metro;
    }

    // ─────────────────────────────────────────────────────────
    // 7. DEMO — MAIN
    // ─────────────────────────────────────────────────────────
    public static void main(String[] args) {
        MetroGraph metro = buildMetroNetwork();

        // Print graph structure
        metro.printGraph();

        // ── A) Dijkstra: shortest paths from Airport ──
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("  A) DIJKSTRA — Shortest Paths from Airport");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        DijkstraResult res = metro.dijkstra("Airport");
        for (Map.Entry<String, Integer> entry : res.dist.entrySet()) {
            String station = entry.getKey();
            int    d       = entry.getValue();
            List<String> path = metro.getPath(res.prev, "Airport", station);
            String pathStr = (path != null) ? String.join(" → ", path) : "unreachable";
            System.out.printf("  Airport → %-12s | %3d min | %s%n", station, d, pathStr);
        }

        // ── B) Specific route + fare ──
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("  B) ROUTE + FARE — Airport → Harbor");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        FareResult ticket = metro.calculateFare("Airport", "Harbor");
        if (ticket != null) {
            System.out.println("  Path      : " + String.join(" → ", ticket.path));
            System.out.println("  Travel    : " + ticket.travelTime + " minutes");
            System.out.println("  Fare      : \u20B9" + ticket.fare);
            System.out.println("  Transfers : " + ticket.transfers);
            System.out.println("  Lines used: " + String.join(", ", ticket.linesUsed));
        }

        // ── C) BFS: fare zones from Central ──
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("  C) BFS — Stations within 3 stops of Central");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        Map<String, Integer> bfsResult = metro.bfs("Central", 3);
        Map<Integer, List<String>> byDepth = new TreeMap<>();
        for (Map.Entry<String, Integer> e : bfsResult.entrySet()) {
            byDepth.computeIfAbsent(e.getValue(), k -> new ArrayList<>()).add(e.getKey());
        }
        for (Map.Entry<Integer, List<String>> e : byDepth.entrySet()) {
            int    depth   = e.getKey();
            String plural  = depth == 1 ? "stop" : "stops";
            System.out.printf("  Zone %d (%d %s): %s%n",
                    depth, depth, plural, String.join(", ", e.getValue()));
        }

        // ── D) DFS: full traversal ──
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("  D) DFS — Full Network Traversal from WestGate");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        List<String> dfsOrder = metro.dfs("WestGate");
        System.out.println("  Order : " + String.join(" → ", dfsOrder));
        System.out.printf ("  Visited %d / %d stations%n", dfsOrder.size(), metro.stationCount());

        // ── E) Connectivity check ──
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("  E) CONNECTIVITY CHECK");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("  Network fully connected: " + metro.isConnected());

        // ── F) Sample fares table ──
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("  F) SAMPLE FARES TABLE");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        String[][] pairs = {
                {"Airport",   "Harbor"},
                {"WestGate",  "EastEnd"},
                {"Central",   "University"},
                {"Museum",    "Stadium"},
                {"Junction",  "Harbor"},
        };
        for (String[] pair : pairs) {
            FareResult t = metro.calculateFare(pair[0], pair[1]);
            if (t != null) {
                System.out.printf("  %-12s → %-12s | %3d min | \u20B9%d | %d transfer(s)%n",
                        pair[0], pair[1], t.travelTime, t.fare, t.transfers);
            }
        }

        System.out.println("\n  Done.\n");
    }
}
