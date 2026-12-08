import os

import matplotlib.pyplot as plt
import numpy as np

from analise import individuais

PASTA_GRAFICOS = "graficos_apresentacao"
os.makedirs(PASTA_GRAFICOS, exist_ok=True)

ORDENS = ["Crescente", "Decrescente", "Aleatorio", "Repetidos"]

# Para gerar só algumas ordens, troque a lista. Ex.: ORDENS_APRESENTACAO = ["Aleatorio"]
ORDENS_APRESENTACAO = ORDENS

MOSTRAR_MEDIANA = True    # escreve o valor da mediana acima de cada caixa
LIMITE_LOG = 50           # usa escala log se (maior mediana / menor mediana) >= este valor

# Fontes grandes para projeção
plt.rcParams.update({
    "font.size": 16,
    "axes.titlesize": 20,
    "axes.labelsize": 17,
    "xtick.labelsize": 15,
    "ytick.labelsize": 15,
})

# Mesmas cores dos gráficos anteriores
TODOS = ["Bubble Sort", "Selection Sort", "Insertion Sort",
         "Shell Sort", "Merge Sort", "Quick Sort", "Heap Sort",
         "Counting Sort", "Radix Sort", "Bucket Sort"]
CORES = plt.get_cmap("tab10").colors
ESTILO = {alg: CORES[i] for i, alg in enumerate(TODOS)}

algoritmos_nos_dados = set(individuais["algoritmo"].unique())

# Os dois maiores tamanhos que existem nos dados
TAMANHOS_BOXPLOT = [int(t) for t in sorted(individuais["tamanho"].unique())[-2:]]


def formatar_n(n):
    return f"{int(n):,}".replace(",", ".")      # 100000 -> "100.000"


def formatar_ms(valor):
    """Formata a mediana em ms: 20000 -> '20.000', 12.5 -> '12,5', 0.75 -> '0,75'."""
    if valor >= 100:
        return f"{valor:,.0f}".replace(",", ".")
    if valor >= 10:
        return f"{valor:.1f}".replace(".", ",")
    return f"{valor:.2f}".replace(".", ",")


def desenhar_boxplot(n, ordem):
    d = individuais[(individuais["tamanho"] == n) & (individuais["ordem"] == ordem)]
    if d.empty:
        print(f"n = {formatar_n(n)}, {ordem}: sem dados, gráfico não gerado.")
        return

    # Algoritmos do mais rápido ao mais lento (pela mediana)
    medianas = d.groupby("algoritmo")["tempo_ms"].median().sort_values()
    algoritmos = list(medianas.index)
    dados = [d[d["algoritmo"] == a]["tempo_ms"].to_numpy() for a in algoritmos]
    posicoes = list(range(len(algoritmos)))

    fig, eixo = plt.subplots(figsize=(13, 7.5))

    caixas = eixo.boxplot(
        dados, positions=posicoes, widths=0.65, patch_artist=True,
        showmeans=True,                                           # losango = média
        meanprops=dict(marker="D", markerfacecolor="white",
                       markeredgecolor="black", markersize=8),
        medianprops=dict(color="black", linewidth=2.5),           # traço = mediana
        boxprops=dict(linewidth=1.5),
        whiskerprops=dict(linewidth=1.5),
        capprops=dict(linewidth=1.5),
        flierprops=dict(marker="o", markersize=6, alpha=0.7),     # outliers
    )
    for caixa, alg in zip(caixas["boxes"], algoritmos):
        caixa.set_facecolor(ESTILO[alg])
        caixa.set_edgecolor("black")

    # Escala log só quando a diferença entre os algoritmos é grande
    if medianas.max() / medianas.min() >= LIMITE_LOG:
        eixo.set_yscale("log")
        rotulo_y = "Tempo por execução (ms, escala log)"
    else:
        rotulo_y = "Tempo por execução (ms)"

    # Valor da mediana acima de cada caixa
    if MOSTRAR_MEDIANA:
        for pos, valores, mediana in zip(posicoes, dados, medianas):
            eixo.annotate(formatar_ms(mediana), xy=(pos, np.max(valores)),
                          xytext=(0, 8), textcoords="offset points",
                          ha="center", va="bottom", fontsize=13, fontweight="bold")
        eixo.margins(y=0.15)

    eixo.set_xticks(posicoes)
    eixo.set_xticklabels(algoritmos, rotation=30, ha="right")
    eixo.set_ylabel(rotulo_y)
    eixo.set_title(f"Distribuição dos tempos: {ordem} (n = {formatar_n(n)})")
    eixo.grid(True, axis="y", which="both", alpha=0.3)
    eixo.set_axisbelow(True)

    # Notas no rodapé
    notas = []
    por_caixa = d.groupby("algoritmo").size()
    if por_caixa.nunique() > 1:
        partes = []
        for qtd in sorted(por_caixa.unique()):
            nomes = ", ".join(sorted(por_caixa[por_caixa == qtd].index))
            partes.append(f"{nomes}: {int(qtd)}")
        notas.append("Medições por caixa: " + "; ".join(partes) + ".")
    else:
        notas.append(f"{int(por_caixa.iloc[0])} medições por caixa.")

    ausentes = sorted(algoritmos_nos_dados - set(d["algoritmo"].unique()))
    if ausentes:
        notas.append(f"{', '.join(ausentes)}: não executados neste tamanho.")

    notas.append("Traço = mediana (valor escrito acima), losango = média, pontos = outliers.")
    fig.text(0.5, 0.01, "\n".join(notas), ha="center", fontsize=12)

    fig.tight_layout(rect=[0, 0.04 + 0.03 * len(notas), 1, 1])
    nome_ordem = ordem.lower()
    caminho = os.path.join(PASTA_GRAFICOS, f"boxplot_{n}_{nome_ordem}.png")
    fig.savefig(caminho, dpi=200)
    plt.close(fig)
    print(f"Gráfico salvo em: {caminho}")


for n in TAMANHOS_BOXPLOT:
    for ordem in ORDENS_APRESENTACAO:
        desenhar_boxplot(n, ordem)