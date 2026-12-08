import java.util.*;

public class TesteBTree {
    static int falhas = 0;
    static int total = 0;

    static void verifica(String descricao, Object esperado, Object obtido) {
        total++;
        boolean ok = esperado.equals(obtido);
        if (!ok) falhas++;
        System.out.println((ok ? "[OK]   " : "[FALHA] ") + descricao
                + (ok ? "" : "  esperado=" + esperado + " obtido=" + obtido));
    }

    static BTree montar(int t, int... chaves) {
        BTree b = new BTree(t);
        for (int k : chaves) b.insert(k);
        b.checkInvariants();
        return b;
    }

    public static void main(String[] args) {
        int[] graus = {2, 3, 5};

        for (int t : graus) {
            System.out.println("\n===== t = " + t + " =====");
            BTree b = montar(t, 50, 10, 70, 30, 90, 20, 60, 40, 80, 100, 5, 15, 25, 35, 45);

            verifica("vários [20,60]", Arrays.asList(20, 25, 30, 35, 40, 45, 50, 60), b.rangeList(20, 60));
            verifica("contagem [20,60]", 8, b.count(20, 60));

            verifica("um elemento [45,45]", Arrays.asList(45), b.rangeList(45, 45));
            verifica("um elemento [44,46]", Arrays.asList(45), b.rangeList(44, 46));
            verifica("contagem [45,45]", 1, b.count(45, 45));

            verifica("vazio [61,69]", Collections.emptyList(), b.rangeList(61, 69));
            verifica("contagem [61,69]", 0, b.count(61, 69));
            verifica("vazio abaixo [-50,0]", Collections.emptyList(), b.rangeList(-50, 0));
            verifica("vazio acima [200,300]", Collections.emptyList(), b.rangeList(200, 300));
            verifica("min > max", 0, b.count(60, 20));

            verifica("até o menor [Integer.MIN, 5]", Arrays.asList(5), b.rangeList(Integer.MIN_VALUE, 5));
            verifica("a partir do maior [100, MAX]", Arrays.asList(100), b.rangeList(100, Integer.MAX_VALUE));
            verifica("árvore inteira", 15, b.count(Integer.MIN_VALUE, Integer.MAX_VALUE));
            verifica("de min a max exatos [5,100]", 15, b.count(5, 100));

            BTree vazia = new BTree(t);
            verifica("árvore vazia: lista", Collections.emptyList(), vazia.rangeList(0, 100));
            verifica("árvore vazia: contagem", 0, vazia.count(0, 100));

            for (int k : new int[]{30, 50, 5, 100, 45}) b.remove(k);
            b.checkInvariants();
            verifica("após remoções [10,90]", Arrays.asList(10, 15, 20, 25, 35, 40, 60, 70, 80, 90), b.rangeList(10, 90));
            verifica("contagem após remoções [10,90]", 10, b.count(10, 90));

            for (int k : new int[]{10, 15, 20, 25, 35, 40, 60, 70, 80, 90}) b.remove(k);
            b.checkInvariants();
            verifica("árvore esvaziada por remoção", 0, b.count(Integer.MIN_VALUE, Integer.MAX_VALUE));
            verifica("árvore esvaziada isEmpty", true, b.isEmpty());
        }

        System.out.println("\n===== Teste aleatório (comparação com TreeSet) =====");
        Random rnd = new Random(42);
        for (int t : new int[]{2, 3, 4, 7, 16}) {
            BTree b = new BTree(t);
            TreeSet<Integer> ref = new TreeSet<>();
            boolean tudoOk = true;
            for (int op = 0; op < 5000 && tudoOk; op++) {
                int k = rnd.nextInt(500);
                if (rnd.nextInt(100) < 60) { b.insert(k); ref.add(k); }
                else                       { b.remove(k); ref.remove(k); }

                if (op % 50 == 0) {
                    b.checkInvariants();
                    int a = rnd.nextInt(520) - 10, c = rnd.nextInt(520) - 10;
                    int lo = Math.min(a, c), hi = Math.max(a, c);
                    List<Integer> esperado = new ArrayList<>(ref.subSet(lo, true, hi, true));
                    if (!esperado.equals(b.rangeList(lo, hi)) || esperado.size() != b.count(lo, hi)) {
                        tudoOk = false;
                        System.out.println("divergência em t=" + t + " op=" + op + " [" + lo + "," + hi + "]");
                    }
                }
            }
            verifica("aleatório t=" + t, true, tudoOk);
        }

        System.out.println("\nResultado: " + (total - falhas) + "/" + total + " testes passaram.");
    }
}
