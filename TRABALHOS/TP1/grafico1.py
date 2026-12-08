import os

import matplotlib.pyplot as plt

from analise import resumo   # reaproveita o carregamento do passo 1

PASTA_GRAFICOS = "graficos"
os.makedirs(PASTA_GRAFICOS, exist_ok=True)

GERAR_GERAL = True   # False = gera só as 3 imagens dos grupos (sem a imagem com os 9 juntos)

ORDENS = ["Crescente", "Decrescente", "Aleatorio", "Repetidos"]

# (título da figura, algoritmos do grupo, nome do arquivo)
GRUPOS = [
    ("Grupo 1: Shell, Merge, Quick e Heap",
     ["Shell Sort", "Merge Sort", "Quick Sort", "Heap Sort"], "grafico1_grupo1.png"),
    ("Grupo 2: Insertion, Bubble e Selection",
     ["Insertion Sort", "Bubble Sort", "Selection Sort"], "grafico1_grupo2.png"),
    ("Grupo 3: Radix, Bucket e Counting",
     ["Radix Sort", "Bucket Sort", "Counting Sort"], "grafico1_grupo3.png"),
]

TODOS = ["Bubble Sort", "Selection Sort", "Insertion Sort",
         "Shell Sort", "Merge Sort", "Quick Sort", "Heap Sort",
         "Counting Sort", "Radix Sort", "Bucket Sort"]

# Cada algoritmo mantém a MESMA cor e o MESMO marcador em todas as imagens
CORES = plt.get_cmap("tab10").colors
MARCADORES = ["o", "s", "^", "D", "v", "P", "X", "*", "h", "<"]
ESTILO = {alg: (CORES[i], MARCADORES[i]) for i, alg in enumerate(TODOS)}

reps_max = resumo["repeticoes"].max()   # nº normal de repetições (ex.: 30)


def desenhar(titulo, algoritmos, arquivo):
    # 2x2 painéis, um por ordem; mesma escala vertical para poder comparar os painéis
    fig, eixos = plt.subplots(2, 2, figsize=(13, 9), sharey=True)

    for eixo, ordem in zip(eixos.flat, ORDENS):
        dados_ordem = resumo[resumo["ordem"] == ordem]
        for alg in algoritmos:
            d = dados_ordem[dados_ordem["algoritmo"] == alg].sort_values("tamanho")
            if d.empty:          # ex.: Bucket Sort ainda não está nos dados
                continue
            cor, marcador = ESTILO[alg]
            eixo.plot(d["tamanho"], d["media_ms"], color=cor, marker=marcador,
                      markersize=5, label=alg)

        eixo.set_xscale("log")
        eixo.set_yscale("log")
        eixo.set_title(f"Ordem: {ordem}")
        eixo.set_xlabel("Tamanho do vetor (n)")
        eixo.set_ylabel("Tempo médio (ms)")
        eixo.grid(True, which="both", alpha=0.3)

    # Legenda única, embaixo (só com os algoritmos que existem nos dados)
    handles, rotulos = eixos.flat[0].get_legend_handles_labels()
    fig.legend(handles, rotulos, loc="lower center", bbox_to_anchor=(0.5, 0.03),
               ncol=min(len(rotulos), 5), frameon=False)
    fig.suptitle(titulo, fontsize=14)

    # Nota automática se algum algoritmo deste gráfico teve menos repetições que o normal
    baixas = resumo[resumo["algoritmo"].isin(algoritmos) & (resumo["repeticoes"] < reps_max)]
    if not baixas.empty:
        tamanhos = ", ".join(f"{int(t):,}".replace(",", ".") for t in sorted(baixas["tamanho"].unique()))
        reps = ", ".join(str(int(r)) for r in sorted(baixas["repeticoes"].unique()))
        nota = (f"Obs.: em n = {tamanhos}, alguns algoritmos foram medidos com {reps} repetições "
                f"(nas demais configurações, {int(reps_max)}).")
        fig.text(0.5, 0.008, nota, ha="center", fontsize=9)

    fig.tight_layout(rect=[0, 0.09, 1, 0.97])
    caminho = os.path.join(PASTA_GRAFICOS, arquivo)
    fig.savefig(caminho, dpi=300)
    plt.close(fig)
    print(f"Gráfico salvo em: {caminho}")


for titulo, algoritmos, arquivo in GRUPOS:
    desenhar(titulo, algoritmos, arquivo)

if GERAR_GERAL:
    desenhar("Tempo médio de execução × tamanho do vetor (todos os algoritmos)",
             TODOS, "grafico1_geral.png")