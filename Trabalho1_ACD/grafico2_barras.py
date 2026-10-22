import os

import matplotlib.pyplot as plt
import numpy as np

from analise import resumo   # já traz a coluna media_ms

PASTA_GRAFICOS = "graficos"
os.makedirs(PASTA_GRAFICOS, exist_ok=True)

# Tamanhos que terão gráfico de barras (os que não existirem nos dados são ignorados)
TAMANHOS_BARRAS = [10000, 100000, 1000000]

resumo["desvio_ms"] = resumo["desvio_padrao_ns"] / 1e6

ORDENS = ["Crescente", "Decrescente", "Aleatorio", "Repetidos"]

# Mesmas cores do gráfico de linhas
TODOS = ["Bubble Sort", "Selection Sort", "Insertion Sort",
         "Shell Sort", "Merge Sort", "Quick Sort", "Heap Sort",
         "Counting Sort", "Radix Sort", "Bucket Sort"]
CORES = plt.get_cmap("tab10").colors
ESTILO = {alg: CORES[i] for i, alg in enumerate(TODOS)}

reps_max = resumo["repeticoes"].max()                   # nº normal de repetições (ex.: 30)
algoritmos_nos_dados = set(resumo["algoritmo"].unique())


def formatar_n(n):
    return f"{int(n):,}".replace(",", ".")      # 100000 -> "100.000"


def desenhar_barras(n):
    dados_n = resumo[resumo["tamanho"] == n]
    if dados_n.empty:
        print(f"n = {formatar_n(n)}: sem dados nos CSVs, gráfico não gerado.")
        return

    fig, eixos = plt.subplots(2, 2, figsize=(14, 10), sharey=True)

    for eixo, ordem in zip(eixos.flat, ORDENS):
        d = dados_n[dados_n["ordem"] == ordem].sort_values("media_ms")   # do mais rápido ao mais lento

        posicoes = np.arange(len(d))
        medias = d["media_ms"].to_numpy()
        desvios = d["desvio_ms"].to_numpy()

        # Na escala log a barra de erro inferior não pode chegar a zero
        erro_baixo = np.minimum(desvios, medias * 0.99)
        erro_cima = desvios

        cores = [ESTILO[a] for a in d["algoritmo"]]
        eixo.bar(posicoes, medias, yerr=[erro_baixo, erro_cima],
                 color=cores, capsize=3, edgecolor="black", linewidth=0.5)

        eixo.set_xticks(posicoes)
        eixo.set_xticklabels(d["algoritmo"], rotation=45, ha="right")
        eixo.set_yscale("log")
        eixo.set_title(f"Ordem: {ordem}")
        eixo.set_ylabel("Tempo médio (ms)")
        eixo.grid(True, axis="y", which="both", alpha=0.3)
        eixo.set_axisbelow(True)                 # grade atrás das barras

    fig.suptitle(f"Tempo médio por algoritmo (n = {formatar_n(n)}), barras de erro = ±1 desvio-padrão",
                 fontsize=14)

    # Notas automáticas no rodapé
    notas = []
    baixas = dados_n[dados_n["repeticoes"] < reps_max]
    if not baixas.empty:
        nomes = ", ".join(sorted(baixas["algoritmo"].unique()))
        reps = ", ".join(str(int(r)) for r in sorted(baixas["repeticoes"].unique()))
        notas.append(f"Obs.: {nomes} foram medidos com {reps} repetições (demais algoritmos: {int(reps_max)}).")

    ausentes = sorted(algoritmos_nos_dados - set(dados_n["algoritmo"].unique()))
    if ausentes:
        notas.append(f"Obs.: {', '.join(ausentes)} não foram executados neste tamanho.")

    if notas:
        fig.text(0.5, 0.01, "\n".join(notas), ha="center", fontsize=9)

    fig.tight_layout(rect=[0, 0.03 + 0.025 * len(notas), 1, 0.96])
    caminho = os.path.join(PASTA_GRAFICOS, f"grafico3_barras_{n}.png")
    fig.savefig(caminho, dpi=300)
    plt.close(fig)
    print(f"Gráfico salvo em: {caminho}")


for n in TAMANHOS_BARRAS:
    desenhar_barras(n)