import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Random;

public class Ordenacao_v2
{
    static final int[] TAMANHOS = {10, 100, 1000,10000,100000,1000000};
    static final String[] ORDENS = {"Crescente", "Decrescente", "Aleatorio", "Repetidos"};
    static final String[] ALGORITMOS = {"Bubble Sort", "Selection Sort", "Shell Sort", "Insertion Sort","Merge Sort", "Quick Sort", "Heap Sort", "Counting Sort", "Radix Sort", "Bucket Sort"};
    static final int REPETICOES = 30;
    static final int AQUECIMENTO = 3;
    static final int TAMANHO_PESADO = 100000;
    static final int REPETICOES_PESADO = 30;
    static final int TAMANHO_MAX_QUADRATICO = 100000;
    static final long SEMENTE = 42;
    static final String PASTA = "resultados";
    static final int[] TAMANHOS_TESTE = {1, 2, 3, 10, 11, 12, 13, 14, 15};

    // Uso:  java Ordenacao_v2          -> testes de corretude + experimento
    //       java Ordenacao_v2 teste    -> somente os testes de corretude
    public static void main(String[] args)
    {
        boolean aprovado = executarTestesCorretude();
        if (!aprovado)
        {
            System.out.println("\nTestes de corretude FALHARAM. Experimento cancelado.");
            return;
        }
        if (args.length > 0 && args[0].equals("teste"))
            return;   // só os testes

        System.out.println();
        executarExperimento();
    }

    public static void executar(int alg, Integer[] v)
    {
        switch (alg)
        {
            case 1: bubble(v);       break;
            case 2: selection(v);    break;
            case 3: shell(v);        break;
            case 4: insertion(v);    break;
            case 5: merge(v);        break;
            case 6: quick(v);        break;
            case 7: heapSort(v);     break;
            case 8: countingSort(v); break;
            case 9: radixSort(v);    break;
            case 10: bucketSort(v);  break;
        }
    }

    // Bubble (1), Selection (2) e Insertion (4) são O(n²)
    public static boolean ehQuadratico(int alg)
    {
        return alg == 1 || alg == 2 || alg == 4;
    }

    // ---------------------------------------------------------------
    // TESTES DE CORRETUDE
    //   Para cada algoritmo, cada ordem e cada tamanho de TAMANHOS_TESTE:
    //     1) o resultado está em ordem?              (estaOrdenado)
    //     2) tem exatamente os mesmos elementos?     (mesmosElementos)
    //   Devolve true somente se TODOS os testes passarem.
    // ---------------------------------------------------------------
    public static boolean executarTestesCorretude()
    {
        System.out.println("===== TESTES DE CORRETUDE =====");

        // Demonstração visual: vetor pequeno antes e depois, para conferir "a olho"
        demonstrar(3, 11);   // Aleatorio, tamanho ímpar
        demonstrar(4, 12);   // Repetidos, tamanho par

        int totalPorAlg = TAMANHOS_TESTE.length * ORDENS.length;
        boolean tudoOk = true;

        System.out.println("\n--- Resumo (" + totalPorAlg + " testes por algoritmo) ---");
        for (int alg = 1; alg <= ALGORITMOS.length; alg++)
        {
            int aprovados = 0;
            for (int n : TAMANHOS_TESTE)
            {
                for (int t = 0; t < ORDENS.length; t++)
                {
                    Integer[] original = gerarVetor(t + 1, n);
                    String erro = testarUm(alg, original);
                    if (erro == null)
                    {
                        aprovados++;
                    }
                    else
                    {
                        System.out.println("FALHA: " + ALGORITMOS[alg - 1] + " | " + ORDENS[t] + " | n=" + n + " | " + erro);
                        System.out.println("       entrada: " + Arrays.toString(original));
                    }
                }
            }
            boolean ok = (aprovados == totalPorAlg);
            System.out.printf("%-15s %2d/%d  %s%n", ALGORITMOS[alg - 1], aprovados, totalPorAlg, ok ? "OK" : "<-- FALHOU");
            if (!ok) tudoOk = false;
        }

        System.out.println(tudoOk
                ? "\nTodos os algoritmos passaram nos testes de corretude."
                : "\nATENÇÃO: há algoritmos com falha (veja as linhas FALHA acima).");
        return tudoOk;
    }

    // Roda um algoritmo numa cópia do vetor. Devolve null se passou, ou o motivo da falha.
    private static String testarUm(int alg, Integer[] original)
    {
        Integer[] copia = Arrays.copyOf(original, original.length);
        try
        {
            executar(alg, copia);
            if (!estaOrdenado(copia))
                return "resultado fora de ordem: " + Arrays.toString(copia);
            if (!mesmosElementos(original, copia))
                return "elementos diferentes da entrada: " + Arrays.toString(copia);
            return null;
        }
        catch (Exception | StackOverflowError e)
        {
            return "exceção: " + e;
        }
    }

    // Verdadeiro se 'a' e 'b' têm os mesmos valores, com as mesmas quantidades de cada um
    private static boolean mesmosElementos(Integer[] a, Integer[] b)
    {
        if (a.length != b.length) return false;

        HashMap<Integer, Integer> contagem = new HashMap<>();
        for (Integer x : a)
            contagem.merge(x, 1, Integer::sum);

        for (Integer x : b)
        {
            Integer c = contagem.get(x);
            if (c == null || c == 0) return false;   // valor a mais, ou repetido demais
            contagem.put(x, c - 1);
        }
        return true;   // mesmo tamanho e nenhum valor sobrando: contagens idênticas
    }

    private static void demonstrar(int tipo, int n)
    {
        Integer[] original = gerarVetor(tipo, n);
        System.out.println("\nDemonstração (" + ORDENS[tipo - 1] + ", n = " + n + (n % 2 == 0 ? ", par" : ", ímpar") + ")");
        System.out.println("Entrada: " + Arrays.toString(original));

        for (int alg = 1; alg <= ALGORITMOS.length; alg++)
        {
            String erro = testarUm(alg, original);
            Integer[] copia = Arrays.copyOf(original, n);
            String saida;
            try
            {
                executar(alg, copia);
                saida = Arrays.toString(copia);
            }
            catch (Exception | StackOverflowError e)
            {
                saida = "(exceção)";
            }
            System.out.printf("%-15s %s  %s%n", ALGORITMOS[alg - 1], saida, erro == null ? "OK" : "FALHOU");
        }
    }

    // ---------------------------------------------------------------
    // EXPERIMENTO COMPLETO
    //   para cada tamanho
    //     para cada ordem
    //       gera o vetor UMA vez (mesma entrada para todos os algoritmos)
    //       para cada algoritmo
    //         aquecimento (descartado) + N execuções medidas, cada uma em uma cópia
    // ---------------------------------------------------------------
    public static void executarExperimento()
    {
        long inicioTotal = System.nanoTime();
        System.out.println("Iniciando experimento... (pode demorar bastante)");
        aquecerJVM();

        new File(PASTA).mkdirs();
        int nAlg = ALGORITMOS.length;
        PrintWriter[] individuais = new PrintWriter[nAlg];   // um arquivo por algoritmo
        PrintWriter[] resumo = new PrintWriter[nAlg];        // um arquivo por algoritmo

        try
        {
            // Abre 2 arquivos por algoritmo: <nome>_individuais.csv e <nome>_resumo.csv
            for (int a = 0; a < nAlg; a++)
            {
                String base = PASTA + "/" + nomeArquivo(ALGORITMOS[a]);
                individuais[a] = new PrintWriter(new FileWriter(base + "_individuais.csv"));
                resumo[a] = new PrintWriter(new FileWriter(base + "_resumo.csv"));
                individuais[a].println("algoritmo,tamanho,ordem,repeticao,tempo_ns");
                resumo[a].println("algoritmo,tamanho,ordem,repeticoes,media_ns,mediana_ns,minimo_ns,maximo_ns,desvio_padrao_ns");
            }

            for (int n : TAMANHOS)
            {
                for (int t = 0; t < ORDENS.length; t++)
                {
                    String ordem = ORDENS[t];
                    Integer[] original = gerarVetor(t + 1, n);   // gerado fora da medição

                    for (int alg = 1; alg <= nAlg; alg++)
                    {
                        String nome = ALGORITMOS[alg - 1];
                        boolean quad = ehQuadratico(alg);

                        if (quad && n > TAMANHO_MAX_QUADRATICO)
                        {
                            System.out.printf("%-15s n=%-8d %-12s PULADO (O(n²) acima do limite)%n", nome, n, ordem);
                            continue;
                        }

                        boolean pesado = quad && n >= TAMANHO_PESADO;
                        int reps = pesado ? REPETICOES_PESADO : REPETICOES;
                        int aquec = pesado ? 1 : AQUECIMENTO;

                        // Aquecimento: resultados descartados
                        for (int a = 0; a < aquec; a++)
                        {
                            Integer[] c = Arrays.copyOf(original, n);
                            executar(alg, c);
                        }

                        // Execuções medidas
                        long[] tempos = new long[reps];
                        for (int r = 0; r < reps; r++)
                        {
                            Integer[] copia = Arrays.copyOf(original, n);   // cópia fora da medição

                            long inicio = System.nanoTime();
                            executar(alg, copia);
                            long fim = System.nanoTime();

                            tempos[r] = fim - inicio;
                            if (!estaOrdenado(copia))
                                System.out.println("ERRO: " + nome + " não ordenou corretamente (n=" + n + ", " + ordem + ")");

                            individuais[alg - 1].println(nome + "," + n + "," + ordem + "," + (r + 1) + "," + tempos[r]);
                        }
                        individuais[alg - 1].flush();

                        double soma = 0;
                        for (long x : tempos) soma += x;
                        double media = soma / reps;

                        long[] tempos_ordenados = tempos.clone();
                        Arrays.sort(tempos_ordenados);
                        double mediana = (reps % 2 == 0)
                                ? (tempos_ordenados[reps / 2 - 1] + tempos_ordenados[reps / 2]) / 2.0
                                : tempos_ordenados[reps / 2];

                        double somaQuad = 0;
                        for (int i = 0; i < reps; i++)
                        {
                            double distancia = tempos[i] - media;
                            double quadrado = distancia * distancia;
                            somaQuad = somaQuad + quadrado;
                        }
                        double variancia = 0;
                        if (reps > 1)
                        {
                            variancia = somaQuad / (reps - 1);
                        }
                        double desvio = Math.sqrt(variancia);

                        resumo[alg - 1].println(String.format(Locale.US, "%s,%d,%s,%d,%.1f,%.1f,%d,%d,%.1f",
                                nome, n, ordem, reps, media, mediana, tempos_ordenados[0], tempos_ordenados[reps - 1], desvio));
                        resumo[alg - 1].flush();

                        System.out.printf(Locale.US, "%-15s n=%-8d %-12s reps=%-3d média=%.3f ms%n",
                                nome, n, ordem, reps, media / 1_000_000.0);
                    }
                }
            }

            double minutos = (System.nanoTime() - inicioTotal) / 60_000_000_000.0;
            System.out.printf(Locale.US, "%nExperimento concluído em %.1f minutos.%n", minutos);
            System.out.println("CSVs gravados na pasta '" + PASTA + "' (2 arquivos por algoritmo).");
        }
        catch (IOException e)
        {
            System.out.println("Erro ao gravar os arquivos CSV: " + e.getMessage());
        }
        finally
        {
            for (int a = 0; a < nAlg; a++)
            {
                if (individuais[a] != null) individuais[a].close();
                if (resumo[a] != null) resumo[a].close();
            }
        }
    }
    private static String nomeArquivo(String nome)
    {
        return nome.toLowerCase().replace(' ', '_');
    }
    private static void aquecerJVM()
    {
        System.out.println("Aquecendo a JVM...");
        Integer[] base = gerarVetor(3, 5000);
        for (int rodada = 0; rodada < 5; rodada++)
            for (int alg = 1; alg <= ALGORITMOS.length; alg++)
                executar(alg, Arrays.copyOf(base, base.length));
    }

    public static Integer[] gerarVetor(int tipo, int n)
    {
        Integer[] v = new Integer[n];
        Random rnd = new Random(SEMENTE);
        for (int i = 0; i < n; i++)
        {
            switch (tipo)
            {
                case 1: v[i] = i; break;                          // crescente
                case 2: v[i] = n - i; break;                      // decrescente
                case 3: v[i] = rnd.nextInt(n * 10); break;        // aleatório
                case 4: v[i] = rnd.nextInt(Math.max(2, n / 10));  // muitos repetidos
                        break;
            }
        }
        return v;
    }

    public static <T extends Comparable<T>> boolean estaOrdenado(T[] v)
    {
        for (int i = 1; i < v.length; i++)
            if (v[i - 1].compareTo(v[i]) > 0)
                return false;
        return true;
    }
    public static <T extends Comparable<T>> void bubble(T[] vetor)
    {
        int n = vetor.length;
        boolean trocou = true;
        for (int i = 0; i < n - 1 && trocou; i++)
        {
            trocou = false;
            for (int j = 0; j < n - 1 - i; j++)
            {
                if (vetor[j].compareTo(vetor[j + 1]) > 0)
                {
                    T aux = vetor[j];
                    vetor[j] = vetor[j + 1];
                    vetor[j + 1] = aux;
                    trocou = true;
                }
            }
        }
    }

    public static <T extends Comparable<T>> void selection(T[] vetor)
    {
        int n = vetor.length;
        for (int i = 0; i < n - 1; i++)
        {
            int menor = i;
            for (int j = i + 1; j < n; j++)
            {
                if (vetor[j].compareTo(vetor[menor]) < 0)
                    menor = j;
            }
            T temp = vetor[menor];
            vetor[menor] = vetor[i];
            vetor[i] = temp;
        }
    }
    public static <T extends Comparable<T>> void shell(T[] vetor)
    {
        int n = vetor.length;
        int h = 1;
        while (h < n / 3)
            h = 3 * h + 1;

        while (h >= 1)
        {
            for (int i = h; i < n; i++)
            {
                T c = vetor[i];
                int j = i;
                while (j >= h && vetor[j - h].compareTo(c) > 0)
                {
                    vetor[j] = vetor[j - h];
                    j -= h;
                }
                vetor[j] = c;
            }
            h = h / 3;
        }
    }

    public static <T extends Comparable<T>> void insertion(T[] vetor)
    {
        int n = vetor.length;
        for (int i = 1; i < n; i++)
        {
            T aux = vetor[i];
            int j = i - 1;
            while (j >= 0 && vetor[j].compareTo(aux) > 0)
            {
                vetor[j + 1] = vetor[j];
                j--;
            }
            vetor[j + 1] = aux;
        }
    }

    // Merge Sort (top-down) com vetor auxiliar alocado uma única vez
    public static <T extends Comparable<T>> void merge(T[] vetor)
    {
        T[] aux = vetor.clone();
        mergeSort(vetor, aux, 0, vetor.length - 1);
    }

    private static <T extends Comparable<T>> void mergeSort(T[] v, T[] aux, int lo, int hi)
    {
        if (lo >= hi)
            return;
        int meio = lo + (hi - lo) / 2;
        mergeSort(v, aux, lo, meio);
        mergeSort(v, aux, meio + 1, hi);
        intercalar(v, aux, lo, meio, hi);
    }

    private static <T extends Comparable<T>> void intercalar(T[] v, T[] aux, int lo, int meio, int hi)
    {
        for (int k = lo; k <= hi; k++)
            aux[k] = v[k];

        int i = lo, j = meio + 1;
        for (int k = lo; k <= hi; k++)
        {
            if (i > meio)                               v[k] = aux[j++];
            else if (j > hi)                            v[k] = aux[i++];
            else if (aux[j].compareTo(aux[i]) < 0)      v[k] = aux[j++];
            else                                        v[k] = aux[i++]; // <= mantém estabilidade
        }
    }
    public static <T extends Comparable<T>> void quick(T[] vetor)
    {
        quickSort(vetor, 0, vetor.length - 1);
    }

    private static <T extends Comparable<T>> void quickSort(T[] v, int lo, int hi)
    {
        if (lo >= hi)
            return;
        T pivo = v[lo + (hi - lo) / 2];
        int i = lo, j = hi;
        while (i <= j)
        {
            while (v[i].compareTo(pivo) < 0) i++;
            while (v[j].compareTo(pivo) > 0) j--;
            if (i <= j)
            {
                T tmp = v[i];
                v[i] = v[j];
                v[j] = tmp;
                i++;
                j--;
            }
        }
        quickSort(v, lo, j);
        quickSort(v, i, hi);
    }

    public static <T extends Comparable<T>> void heapSort(T[] v)
    {
        T aux;
        int n = v.length;
        constroi_max_heap(v, n);
        for (int i = n - 1; i > 0; i--)
        {
            aux = v[0];
            v[0] = v[i];
            v[i] = aux;
            maximiza_heap(v, 0, i);
        }
    }

    private static <T extends Comparable<T>> void constroi_max_heap(T[] v, int n)
    {
        for (int i = (n / 2) - 1; i >= 0; i--)
        {
            maximiza_heap(v, i, n);
        }
    }

    private static <T extends Comparable<T>> void maximiza_heap(T[] v, int i, int tam_heap)
    {
        int esquerda = (2 * i) + 1;
        int direita = (2 * i) + 2;
        int maior = i;

        if (esquerda < tam_heap && v[esquerda].compareTo(v[maior]) > 0)
        {
            maior = esquerda;
        }

        if (direita < tam_heap && v[direita].compareTo(v[maior]) > 0)
        {
            maior = direita;
        }

        if (maior != i)
        {
            T temp = v[i];
            v[i] = v[maior];
            v[maior] = temp;
            maximiza_heap(v, maior, tam_heap);
        }
    }
    public static void countingSort(Integer[] A)
    {
        int n = A.length;
        if (n == 0) return;
        int k = maxNum(A);
        Integer[] B = new Integer[n];
        int[] C = new int[k + 1];
        for (int j = 0; j < n; j++)
        {
            C[A[j]] = C[A[j]] + 1;
        }
        for (int i = 1; i <= k; i++)
        {
            C[i] = C[i] + C[i - 1];
        }
        for (int j = n - 1; j >= 0; j--)
        {
            B[C[A[j]] - 1] = A[j];
            C[A[j]] = C[A[j]] - 1;
        }
        for (int i = 0; i < n; i++)
        {
            A[i] = B[i];
        }
    }

    public static void radixSort(Integer[] A)
    {
        int n = A.length;
        if (n == 0) return;
        int max = maxNum(A);

        for (int exp = 1; max / exp > 0; exp *= 10)
        {
            countingSortPorDigito(A, n, exp);
        }
    }
    private static void countingSortPorDigito(Integer[] A, int n, int exp)
    {
        Integer[] B = new Integer[n];
        int[] C = new int[10];   // dígitos de 0 a 9

        for (int j = 0; j < n; j++)
        {
            int digito = (A[j] / exp) % 10;
            C[digito] = C[digito] + 1;
        }

        for (int i = 1; i < 10; i++)
        {
            C[i] = C[i] + C[i - 1];
        }
        for (int j = n - 1; j >= 0; j--)
        {
            int digito = (A[j] / exp) % 10;
            B[C[digito] - 1] = A[j];
            C[digito] = C[digito] - 1;
        }

        for (int i = 0; i < n; i++)
        {
            A[i] = B[i];
        }
    }
    // Bucket Sort (inteiros NÃO NEGATIVOS, valores entre 0 e o maior elemento)
    //   1) cria n baldes, cada um cobrindo uma faixa igual de valores
    //   2) distribui cada elemento no seu balde
    //   3) ordena cada balde com Insertion Sort
    //   4) concatena os baldes em ordem
    //   Os baldes ficam contíguos num vetor auxiliar (contagem + somas acumuladas).
    public static void bucketSort(Integer[] A)
    {
        int n = A.length;
        if (n <= 1) return;

        int max = maxNum(A);
        int nb = n;                         // número de baldes
        long faixa = (long) max + 1;        // valores possíveis: 0 .. max

        int[] baldeDe = new int[n];
        int[] inicio = new int[nb + 1];
        for (int i = 0; i < n; i++)
        {
            int b = (int) ((long) A[i] * nb / faixa);
            baldeDe[i] = b;
            inicio[b + 1]++;
        }

        for (int b = 0; b < nb; b++)
            inicio[b + 1] += inicio[b];

        Integer[] B = new Integer[n];
        int[] proximo = Arrays.copyOf(inicio, nb);
        for (int i = 0; i < n; i++)
            B[proximo[baldeDe[i]]++] = A[i];

        for (int b = 0; b < nb; b++)
            insertionIntervalo(B, inicio[b], inicio[b + 1] - 1);

        for (int i = 0; i < n; i++)
            A[i] = B[i];
    }

    // Insertion Sort apenas no intervalo [lo, hi]
    private static void insertionIntervalo(Integer[] v, int lo, int hi)
    {
        for (int i = lo + 1; i <= hi; i++)
        {
            Integer aux = v[i];
            int j = i - 1;
            while (j >= lo && v[j] > aux)
            {
                v[j + 1] = v[j];
                j--;
            }
            v[j + 1] = aux;
        }
    }
    private static int maxNum(Integer[] v)
    {
        int max = v[0];
        for (int i = 1; i < v.length; i++)
        {
            if (v[i] > max)
            {
                max = v[i];
            }
        }
        return max;
    }
}