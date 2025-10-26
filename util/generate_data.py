import os
import random

SIZES = list(range(10_000, 100_001, 10_000))
RUNS = 50
BASE_DIR = "../dados"  

os.makedirs(BASE_DIR, exist_ok=True)

for size in SIZES:
    folder = os.path.join(BASE_DIR, f"n{size:06d}")
    os.makedirs(folder, exist_ok=True)

for size in SIZES:
    print(f"Gerando {RUNS} arquivos para n={size}...")
    for run in range(1, RUNS + 1):
        random.seed(run)
        data = [random.randint(0, 2 * size) for _ in range(size)]
        filename = os.path.join(BASE_DIR, f"n{size:06d}", f"run_{run:03d}.csv")
        with open(filename, "w") as f:
            f.write(",".join(map(str, data)))

print(" dados gerados com sucesso!")