import os

SIZES = list(range(10_000, 100_001, 10_000))
RUNS = 50
BASE_DIR = "../dados"  

for size in SIZES:
    print(f"Ordenando arquivos para n={size}...")
    for run in range(1, RUNS + 1):
        filepath = os.path.join(BASE_DIR, f"n{size:06d}", f"run_{run:03d}.csv")
        with open(filepath, "r") as f:
            data = list(map(int, f.read().strip().split(",")))
        data.sort()
        with open(filepath, "w") as f:
            f.write(",".join(map(str, data)))

print("Ordenação concluída com sucesso!")