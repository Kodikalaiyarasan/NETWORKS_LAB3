import java.util.*;

public class LR{

    static final int INF = (int) 1e7; // Equivalent to #define inf 10e6 (10^7)

    static class Node {
        int ver;
        int wei;

        Node(int ver, int wei) {
            this.ver = ver;
            this.wei = wei;
        }
    }

    static class PQElement implements Comparable<PQElement> {
        int dist;
        int ver;

        PQElement(int dist, int ver) {
            this.dist = dist;
            this.ver = ver;
        }

        @Override
        public int compareTo(PQElement other) {
            return Integer.compare(this.dist, other.dist);
        }
    }

    static class Graph {
        private final int order;
        private final List<List<Node>> arr;
        private final int[] visited;
        private final int[] prev;
        private final int[] dist;

        public Graph(int n) {
            this.order = n;
            this.arr = new ArrayList<>(order);
            for (int i = 0; i < order; i++) {
                arr.add(new LinkedList<>()); // Equivalent to list<node>
            }
            this.visited = new int[order];
            this.prev = new int[order];
            this.dist = new int[order];

            Arrays.fill(this.visited, 0);
            Arrays.fill(this.prev, -1);
            Arrays.fill(this.dist, INF);
        }


        public boolean addEdge(int u, int v, int w) {
            if (u < 0 || u >= order || v < 0 || v >= order || w<0) {
                return false;
            }
            arr.get(u).add(new Node(v, w));
            arr.get(v).add(new Node(u, w));
            
            return true;
        }

        public void printAdjList() {
            for (int i = 0; i < order; i++) {
                System.out.print(i + " -> ");
                for (Node it : arr.get(i)) {
                    System.out.print(it.ver + "(" + it.wei + ") -> ");
                }
                System.out.println("NULL");
            }
        }

        public void dijkstra(int start) {
            if (start < 0 || start >= order) {
                return;
            }

            Arrays.fill(visited, 0);
            Arrays.fill(prev, -1);
            Arrays.fill(dist, INF);

            dist[start] = 0;

            PriorityQueue<PQElement> pq = new PriorityQueue<>();
            pq.add(new PQElement(dist[start], start));

            while (!pq.isEmpty()){
                PQElement top = pq.poll();
                int v = top.ver;

                if (visited[v] == 1) {
                    continue;
                }

                visited[v] = 1;

                for (Node it : arr.get(v)) {
                    if (visited[it.ver] == 0 && (it.wei + dist[v] < dist[it.ver])) {
                        dist[it.ver] = it.wei + dist[v];
                        prev[it.ver] = v;
                        pq.add(new PQElement(dist[it.ver], it.ver));
                    }
                }
            }
        }

        public void printDijkstra() {
            for (int i = 0; i < order; i++) {
                System.out.println(i + " " + visited[i] + " " + dist[i] + " " + prev[i]);
            }
        }
    }

    public static void main(String[] args) {
        Graph g = new Graph(7);
        g.addEdge(0, 1, 4);
        g.addEdge(1, 2, 12);
        g.addEdge(3, 4, 20);
        g.addEdge(4, 2, 41);
        g.addEdge(1, 4, 73);
        g.addEdge(0, 2, 50);
        g.addEdge(6, 1, 17);
        g.addEdge(5, 6, 2);
        g.addEdge(5, 4, 4);
        g.addEdge(6, 0, 7);
        g.addEdge(6, 2, 5);

        g.printAdjList();
        g.dijkstra(2);
        System.out.println();
        g.printDijkstra();
    }
}