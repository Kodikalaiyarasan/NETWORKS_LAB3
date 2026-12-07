import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class DVR {
    static final int INF = 9999;

    static class Update {
        final int senderId;
        final int[] vector;
        Update(int senderId, int[] vector) { this.senderId = senderId; this.vector = vector.clone(); }
    }

    static class Router implements Runnable {
        final int id, n;
        final int[] directCost;
        final int[][] table; // guarded by 'this'
        final Map<Integer, BlockingQueue<Update>> neighbors = new ConcurrentHashMap<>();
        final BlockingQueue<Update> inbox = new LinkedBlockingQueue<>();
        final AtomicInteger inFlight;
        volatile boolean active = true;

        Router(int id, int n, int[] directCost, AtomicInteger inFlight) {
            this.id = id; this.n = n; this.directCost = directCost.clone();
            this.inFlight = inFlight;
            table = new int[n][n];
            for (int[] row : table) Arrays.fill(row, INF);
            table[id] = directCost.clone();
            table[id][id] = 0;
        }

        void link(int nb, BlockingQueue<Update> q) { neighbors.put(nb, q); }

        synchronized int[] snapshotRow() { return table[id].clone(); }

        void broadcast() {
            int[] vec = snapshotRow();
            for (BlockingQueue<Update> q : neighbors.values()) {
                inFlight.incrementAndGet();      // count BEFORE handing off
                q.offer(new Update(id, vec));
            }
        }

        public void run() {
            broadcast();
            while (active) {
                try {
                    Update u = inbox.poll(100, TimeUnit.MILLISECONDS);
                    if (u == null) continue;
                    process(u);                  // may itself call broadcast() -> more increments
                    inFlight.decrementAndGet();  // decrement LAST, after any re-broadcast
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        synchronized void process(Update u) {
            table[u.senderId] = u.vector.clone();
            boolean changed = false;
            for (int dest = 0; dest < n; dest++) {
                if (dest == id) continue;
                int best = directCost[dest];
                for (int nb : neighbors.keySet()) {
                    if (directCost[nb] != INF && table[nb][dest] != INF) {
                        best = Math.min(best, directCost[nb] + table[nb][dest]);
                    }
                }
                if (best != table[id][dest]) { table[id][dest] = best; changed = true; }
            }
            if (changed) broadcast();
        }

        synchronized void print() {
            System.out.println("Router " + id + ":");
            for (int[] row : table) {
                StringBuilder sb = new StringBuilder("  [ ");
                for (int v : row) sb.append(v >= INF ? " INF " : String.format("%4d ", v));
                sb.append("]");
                System.out.println(sb);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int[][] graph = {
            { 0, 2,7},
            {2,0,1},
            {7,1,0}
        };

        int n = graph.length;

        AtomicInteger inFlight = new AtomicInteger(0);
        Router[] routers = new Router[n];
        for (int i = 0; i < n; i++) routers[i] = new Router(i, n, graph[i], inFlight);
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                if (i != j && graph[i][j] != INF) routers[i].link(j, routers[j].inbox);

        Thread[] threads = new Thread[n];
        for (int i = 0; i < n; i++) {
            threads[i] = new Thread(routers[i], "Router-" + i);
            threads[i].start();
        }

        // Quiescent = no messages in flight for a few consecutive checks (debounce).
        int stableChecks = 0;
        while (stableChecks < 3) {
            Thread.sleep(150);
            stableChecks = (inFlight.get() == 0) ? stableChecks + 1 : 0;
        }

        for (Router r : routers) r.active = false;
        for (Thread t : threads) t.join();

        System.out.println("=== CONVERGED ===\n");
        for (Router r : routers) r.print();
    }
}


Exercise 1         Date: 08.12.2026 Design and Development of a Personal Portfolio Website Design and develop a responsive personal portfolio website using HTML, CSS and JavaScript to showcase your personal details, educational qualifications (10th and 12th standard), semester-wise GPA and CGPA (till 4th semester), technical skills, projects completed, internship experiences, certifications (NPTEL/Online courses), achievements, events participated/organized, specific roles in club activities, volunteering experience, and contact information. Ensure that the website has an attractive user interface, interactive features, and appropriate navigation. Also, consider the privacy and security of the personal information displayed on your website. 
