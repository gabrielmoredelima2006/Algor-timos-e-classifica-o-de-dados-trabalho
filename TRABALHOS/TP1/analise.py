import glob
import os
import sys

import pandas as pd

# Pasta com os CSVs (padrão: "resultados"). Uso: python analise.py [pasta]
PASTA = sys.argv[1] if len(sys.argv) > 1 else "resultados"


def carregar(sufixo):
    """Lê todos os arquivos *_<sufixo>.csv da pasta e junta num único DataFrame."""
    arquivos = sorted(glob.glob(os.path.join(PASTA, f"*_{sufixo}.csv")))
    if not arquivos:
        sys.exit(f"Nenhum arquivo *_{sufixo}.csv encontrado em '{PASTA}'.")
    return pd.concat((pd.read_csv(a) for a in arquivos), ignore_index=True)


resumo = carregar("resumo")
individuais = carregar("individuais")

# Os gráficos ficam mais legíveis em milissegundos
resumo["media_ms"] = resumo["media_ns"] / 1e6
individuais["tempo_ms"] = individuais["tempo_ns"] / 1e6

if __name__ == "__main__":
    print(f"Pasta lida: {PASTA}")
    print(f"Algoritmos ({resumo['algoritmo'].nunique()}): {sorted(resumo['algoritmo'].unique())}")
    print(f"Tamanhos:   {[int(t) for t in sorted(resumo['tamanho'].unique())]}")
    print(f"Ordens:     {list(resumo['ordem'].unique())}")
    print(f"Linhas no resumo: {len(resumo)} | linhas nos individuais: {len(individuais)}")

    # Conferência: o nº de linhas individuais de cada configuração deve bater com 'repeticoes' do resumo
    chave = ["algoritmo", "tamanho", "ordem"]
    contagem = individuais.groupby(chave).size().rename("n_individuais").reset_index()
    teste = resumo.merge(contagem, on=chave)
    divergentes = teste[teste["repeticoes"] != teste["n_individuais"]]
    if divergentes.empty:
        print("Conferência OK: resumo e individuais batem em todas as configurações.")
    else:
        print("ATENÇÃO: divergências encontradas:")
        print(divergentes[chave + ["repeticoes", "n_individuais"]])

    print("\nPrimeiras linhas do resumo:")
    print(resumo.head())