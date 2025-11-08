import os
import random

# CAMINHO ADAPTADO:
BASE_DIR = Path(__file__).resolve().parent / "DadosTxt"

SIZES = list(range(10_000, 100_001, 10_000))
RUNS = 50
FILE_EXTENSION = ".csv"

# --- Função 1: Gerar Dados ---

def gerar_e_salvar_dados(base_path):
    """
    Cria a estrutura de diretórios e gera arquivos .txt 
    com números aleatórios não ordenados NO CAMINHO ESPECIFICADO.
    
    Parâmetros:
    base_path (str): O caminho da pasta raiz onde os dados serão salvos.
    """
    
    print("--- Iniciando Geração de Dados ---")
    
    # Cria o diretório base (o caminho que você especificou)
    os.makedirs(base_path, exist_ok=True)
    
    # Cria os subdiretórios (ex: <caminho_usuario>/n010000, etc.)
    print("Criando estrutura de diretórios...")
    for size in SIZES:
        folder = os.path.join(base_path, f"n{size:06d}")
        os.makedirs(folder, exist_ok=True)

    # Gera e salva os arquivos de dados
    for size in SIZES:
        print(f"Gerando {RUNS} arquivos para n={size}...")
        for run in range(1, RUNS + 1):
            random.seed(run) 
            data = [random.randint(0, 2 * size) for _ in range(size)]
            
            # Define o nome do arquivo dentro do caminho especificado
            filename = os.path.join(base_path, f"n{size:06d}", f"run_{run:03d}{FILE_EXTENSION}")
            
            try:
                with open(filename, "w") as f:
                    f.write("\n".join(map(str, data)))
            except IOError as e:
                print(f"Erro ao escrever o arquivo {filename}: {e}")

    print("--- Geração de dados concluída! ---")

# --- Função 2: Ordenar Dados ---
def ordenar_e_salvar_dados(base_path):
    """
    Lê cada arquivo .txt gerado NO CAMINHO ESPECIFICADO, 
    ordena os números e sobrescreve o arquivo.
    
    Parâmetros:
    base_path (str): O caminho da pasta raiz onde os dados estão.
    """
    
    print("\n--- Iniciando Ordenação de Dados ---")
    
    for size in SIZES:
        print(f"Ordenando arquivos para n={size}...")
        for run in range(1, RUNS + 1):
            
            # Define o nome do arquivo para ler (dentro do caminho especificado)
            filepath = os.path.join(base_path, f"n{size:06d}", f"run_{run:03d}{FILE_EXTENSION}")
            
            try:
                with open(filepath, "r") as f:
                    data = list(map(int, f.read().strip().split("\n")))
                
                data.sort()
                
                with open(filepath, "w") as f:
                    f.write("\n".join(map(str, data)))
                    
            except FileNotFoundError:
                print(f"Aviso: Arquivo não encontrado {filepath}. Pulando.")
            except IOError as e:
                print(f"Erro de E/S ao processar {filepath}: {e}")
            except Exception as e:
                print(f"Erro inesperado ao processar {filepath}: {e}")

    print("--- Ordenação concluída com sucesso! ---")



if __name__ == "__main__":
    
    # Informa ao usuário qual caminho está sendo usado
    print(f"Iniciando processo.")
    print(f"Os dados serão gerados e ordenados em: {BASE_DIR}\n")
    
    # PASSA O CAMINHO FIXO (BASE_DIR) PARA AS FUNÇÕES
    
    # Passo 2.1: Gerar os arquivos .txt com dados aleatórios
    gerar_e_salvar_dados(BASE_DIR)
    
    # Passo 2.2: Ler, ordenar e salvar os mesmos arquivos .txt
    ordenar_e_salvar_dados(BASE_DIR)
    
    print("\nProcesso completo!")