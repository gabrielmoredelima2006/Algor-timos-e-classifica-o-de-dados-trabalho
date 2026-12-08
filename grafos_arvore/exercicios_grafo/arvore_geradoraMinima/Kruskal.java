import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Kruskal {

    static class Aresta implements Comparable<Aresta> {
        final int u, v, custo;

        Aresta(int u, int v, int custo) {
            this.u = u;
            this.v = v;
            this.custo = custo;
        }

        public int compareTo(Aresta o) {
            return Integer.compare(this.custo, o.custo);
        }
    }

    static class UnionFind {
        private final int[] pai;
        private final int[] rank;

        UnionFind(int n) {
            pai = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) pai[i] = i;
        }

        int find(int x) {
            if (pai[x] != x) pai[x] = find(pai[x]);
            return pai[x];
        }

        boolean union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return false;
            if (rank[ra] < rank[rb]) {
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }
            pai[rb] = ra;
            if (rank[ra] == rank[rb]) rank[ra]++;
            return true;
        }
    }

    static class Grafo {
        final int n;
        final String[] nomes;
        final List<Aresta> arestas = new ArrayList<>();

        Grafo(String... nomes) {
            this.nomes = nomes;
            this.n = nomes.length;
        }

        void adicionarAresta(int u, int v, int custo) {
            arestas.add(new Aresta(u, v, custo));
        }
    }

    static List<Aresta> kruskal(Grafo g) {
        List<Aresta> ordenadas = new ArrayList<>(g.arestas);
        Collections.sort(ordenadas);

        UnionFind uf = new UnionFind(g.n);
        List<Aresta> agm = new ArrayList<>();

        for (Aresta e : ordenadas) {
            if (uf.union(e.u, e.v)) {
                agm.add(e);
                if (agm.size() == g.n - 1) break;
            }
        }
        return agm;
    }

    public static void main(String[] args) {
        Grafo g = new Grafo("A", "B", "C", "D", "E", "F");
        final int A = 0, B = 1, C = 2, D = 3, E = 4, F = 5;

        g.adicionarAresta(A, B, 4);
        g.adicionarAresta(A, C, 2);
        g.adicionarAresta(B, C, 1);
        g.adicionarAresta(B, D, 5);
        g.adicionarAresta(C, D, 8);
        g.adicionarAresta(C, E, 10);
        g.adicionarAresta(D, E, 2);
        g.adicionarAresta(D, F, 6);
        g.adicionarAresta(E, F, 3);

        List<Aresta> agm = kruskal(g);

        if (agm.size() != g.n - 1) {
            System.out.println("Grafo desconexo: não existe árvore geradora.");
            return;
        }

        int total = 0;
        System.out.println("Arestas selecionadas:");
        for (Aresta e : agm) {
            System.out.println("  " + g.nomes[e.u] + " - " + g.nomes[e.v] + " (custo " + e.custo + ")");
            total += e.custo;
        }
        System.out.println("Custo total: " + total);
    }
}
