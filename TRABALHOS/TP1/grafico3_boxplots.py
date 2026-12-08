import os

import matplotlib.pyplot as plt

from analise import individuais

PASTA_GRAFICOS = "graficos"
os.makedirs(PASTA_GRAFICOS, exist_ok=True)

# Tamanhos que terão boxplot (os que não existirem nos dados são ignorados)
TAMANHOS_BOXPLOT = [100, 10000, 100000, 1000000]

ORDENS = ["Crescente", "Decrescente", "Aleatorio", "Repetidos"]

# Mesmas cores dos gráficos anteriores
TODOS = ["Bubble Sort", "Selection Sort", "Insertion Sort",
         "Shell Sort", "Merge Sort", "Quick Sort", "Heap Sort",
         "Counting Sort", "Radix Sort", "Bucket Sort"]
CORES = plt.get_cmap("tab10").colors
ESTILO = {alg: CORES[i] for i, alg in enumerate(TODOS)}

algoritmos_nos_dados = set(individuais["algoritmo"].unique())


def formatar_n(n):
    return f"{int(n):,}".replace(",", ".")      # 100000 -> "100.000"


def desenhar_boxplots(n):
    dados_n = individuais[individuais["tamanho"] == n]
    if dados_n.empty:
        print(f"n = {formatar_n(n)}: sem dados nos CSVs, gráfico não gerado.")
        return

    # Só gera se o tamanho tiver as quatro ordens (evita painéis em branco)
    ordens_presentes = set(dados_n["ordem"].unique())
    if not set(ORDENS) <= ordens_presentes:
        faltando = ", ".join(sorted(set(ORDENS) - ordens_presentes))
        print(f"n = {formatar_n(n)}: faltam as ordens {faltando}; gráfico não gerado.")
        return

    fig, eixos = plt.subplots(2, 2, figsize=(14, 10), sharey=True)

    for eixo, ordem in zip(eixos.flat, ORDENS):
        d = dados_n[dados_n["ordem"] == ordem]

        # Ordena os algoritmos pela mediana (do mais rápido ao mais lento)
        medianas = d.groupby("algoritmo")["tempo_ms"].median().sort_values()
        algoritmos = list(medianas.index)
        dados = [d[d["algoritmo"] == a]["tempo_ms"].to_numpy() for a in algoritmos]
        posicoes = list(range(len(algoritmos)))

        caixas = eixo.boxplot(
            dados, positions=posicoes, widths=0.6, patch_artist=True,
            showmeans=True,                                   # losango = média
            meanprops=dict(marker="D", markerfacecolor="white",
                           markeredgecolor="black", markersize=5),
            medianprops=dict(color="black", linewidth=1.5),   # traço = mediana
            flierprops=dict(marker="o", markersize=3, alpha=0.6),  # outliers
        )
        for caixa, alg in zip(caixas["boxes"], algoritmos):
            caixa.set_facecolor(ESTILO[alg])
            caixa.set_edgecolor("black")

        eixo.set_xticks(posicoes)
        eixo.set_xticklabels(algoritmos, rotation=45, ha="right")
        eixo.set_yscale("log")
        eixo.set_title(f"Ordem: {ordem}")
        eixo.set_ylabel("Tempo por execução (ms)")
        eixo.grid(True, axis="y", which="both", alpha=0.3)
        eixo.set_axisbelow(True)

    fig.suptitle(f"Distribuição dos tempos por algoritmo (n = {formatar_n(n)})", fontsize=14)

    # Notas automáticas no rodapé
    notas = []

    # Quantas medições entraram em cada caixa (uma caixa = uma combinação algoritmo × ordem)
    por_caixa = dados_n.groupby(["algoritmo", "ordem"]).size().groupby("algoritmo").first()
    if por_caixa.nunique() > 1:
        partes = []
        for qtd in sorted(por_caixa.unique()):
            nomes = ", ".join(sorted(por_caixa[por_caixa == qtd].index))
            partes.append(f"{nomes}: {int(qtd)}")
        notas.append("Obs.: medições por caixa — " + "; ".join(partes) + ".")
    else:
        notas.append(f"Obs.: {int(por_caixa.iloc[0])} medições por caixa.")

    ausentes = sorted(algoritmos_nos_dados - set(dados_n["algoritmo"].unique()))
    if ausentes:
        notas.append(f"Obs.: {', '.join(ausentes)} não foram executados neste tamanho.")

    notas.append("Traço = mediana, losango branco = média, pontos = outliers.")
    fig.text(0.5, 0.01, "\n".join(notas), ha="center", fontsize=9)

    fig.tight_layout(rect=[0, 0.03 + 0.022 * len(notas), 1, 0.96])
    caminho = os.path.join(PASTA_GRAFICOS, f"grafico4_boxplot_{n}.png")
    fig.savefig(caminho, dpi=300)
    plt.close(fig)
    print(f"Gráfico salvo em: {caminho}")


for n in TAMANHOS_BOXPLOT:
    desenhar_boxplots(n)