import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BellmanFord {

    static final long INF = Long.MAX_VALUE / 4;

    static class Aresta {
        final int origem, destino, peso;

        Aresta(int origem, int destino, int peso) {
            this.origem = origem;
            this.destino = destino;
            this.peso = peso;
        }
    }

    static class Grafo {
        final String[] nomes;
        final List<Aresta> arestas = new ArrayList<>();

        Grafo(String... nomes) {
            this.nomes = nomes;
        }

        int n() {
            return nomes.length;
        }

        int indice(String nome) {
            for (int i = 0; i < nomes.length; i++) {
                if (nomes[i].equals(nome)) return i;
            }
            throw new IllegalArgumentException("vértice inexistente: " + nome);
        }

        void adicionarAresta(String origem, String destino, int peso) {
            arestas.add(new Aresta(indice(origem), indice(destino), peso));
        }
    }

    static class Resultado {
        final long[] dist;
        final int[] pai;
        final boolean cicloNegativo;

        Resultado(long[] dist, int[] pai, boolean cicloNegativo) {
            this.dist = dist;
            this.pai = pai;
            this.cicloNegativo = cicloNegativo;
        }

        boolean alcancavel(int v) {
            return dist[v] != INF;
        }

        List<Integer> caminho(int destino) {
            List<Integer> caminho = new ArrayList<>();
            if (!alcancavel(destino)) return caminho;
            for (int v = destino; v != -1; v = pai[v]) caminho.add(v);
            Collections.reverse(caminho);
            return caminho;
        }
    }

    static Resultado bellmanFord(Grafo g, int origem) {
        int n = g.n();
        long[] dist = new long[n];
        int[] pai = new int[n];
        for (int i = 0; i < n; i++) {
            dist[i] = INF;
            pai[i] = -1;
        }
        dist[origem] = 0;

        for (int passo = 1; passo < n; passo++) {
            boolean mudou = false;
            for (Aresta e : g.arestas) {
                if (dist[e.origem] != INF && dist[e.origem] + e.peso < dist[e.destino]) {
                    dist[e.destino] = dist[e.origem] + e.peso;
                    pai[e.destino] = e.origem;
                    mudou = true;
                }
            }
            if (!mudou) break;
        }

        boolean cicloNegativo = false;
        for (Aresta e : g.arestas) {
            if (dist[e.origem] != INF && dist[e.origem] + e.peso < dist[e.destino]) {
                cicloNegativo = true;
                break;
            }
        }
        return new Resultado(dist, pai, cicloNegativo);
    }

    static void executar(Grafo g, String nomeOrigem) {
        int origem = g.indice(nomeOrigem);
        Resultado r = bellmanFord(g, origem);

        System.out.println("Origem: " + nomeOrigem);
        if (r.cicloNegativo) {
            System.out.println("Ciclo negativo alcançável a partir da origem: caminhos mínimos não definidos.");
            return;
        }

        List<String> inalcancaveis = new ArrayList<>();
        for (int v = 0; v < g.n(); v++) {
            if (!r.alcancavel(v)) {
                inalcancaveis.add(g.nomes[v]);
                continue;
            }
            StringBuilder sb = new StringBuilder();
            for (int x : r.caminho(v)) {
                if (sb.length() > 0) sb.append(" -> ");
                sb.append(g.nomes[x]);
            }
            System.out.println("  " + g.nomes[v] + ": distância " + r.dist[v] + ", caminho " + sb);
        }
        if (inalcancaveis.isEmpty()) System.out.println("Vértices inalcançáveis: nenhum");
        else System.out.println("Vértices inalcançáveis: " + String.join(", ", inalcancaveis));
    }

    public static void main(String[] args) {
        Grafo g = new Grafo("A", "B", "C", "D", "E", "F");
        g.adicionarAresta("A", "B", 6);
        g.adicionarAresta("A", "C", 7);
        g.adicionarAresta("B", "C", 8);
        g.adicionarAresta("B", "D", 5);
        g.adicionarAresta("B", "E", -4);
        g.adicionarAresta("C", "D", -3);
        g.adicionarAresta("C", "E", 9);
        g.adicionarAresta("D", "B", -2);
        g.adicionarAresta("E", "D", 7);

        System.out.println("== Grafo do enunciado (com vértice F isolado) ==");
        executar(g, "A");

        Grafo h = new Grafo("A", "B", "C");
        h.adicionarAresta("A", "B", 1);
        h.adicionarAresta("B", "C", -2);
        h.adicionarAresta("C", "B", 1);

        System.out.println();
        System.out.println("== Grafo com ciclo negativo ==");
        executar(h, "A");
    }
}
