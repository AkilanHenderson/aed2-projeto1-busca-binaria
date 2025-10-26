#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <limits.h>
#ifdef _WIN32
#include <windows.h>
#else
#include <time.h>
#endif

// ------------------------------
// Busca binária iterativa
// ------------------------------
int binary_search(int *arr, int n, int key)
{
    int left = 0, right = n - 1;
    while (left <= right)
    {
        int mid = left + (right - left) / 2;

        if (arr[mid] == key)
            return mid;
        else if (arr[mid] < key)
            left = mid + 1;
        else
            right = mid - 1;
    }
    return -1;
}

// ------------------------------
// Leitura do CSV
// ------------------------------
int *read_csv(const char *filename, int *n)
{
    FILE *file = fopen(filename, "r");
    if (!file)
    {
        fprintf(stderr, "Erro ao abrir o arquivo: %s\n", filename);
        exit(EXIT_FAILURE);
    }

    // Calcula tamanho do arquivo
    fseek(file, 0, SEEK_END);
    long fsize = ftell(file);
    rewind(file);

    char *buffer = malloc(fsize + 1);
    if (!buffer)
    {
        fprintf(stderr, "Falha ao alocar memória para leitura do arquivo.\n");
        fclose(file);
        exit(EXIT_FAILURE);
    }

    size_t read_size = fread(buffer, 1, fsize, file);
    buffer[read_size] = '\0';
    fclose(file);

    // Conta quantos números há
    *n = 1;
    for (size_t i = 0; i < read_size; i++)
        if (buffer[i] == ',')
            (*n)++;

    int *arr = malloc((*n) * sizeof(int));
    if (!arr)
    {
        fprintf(stderr, "alha ao alocar vetor de inteiros.\n");
        free(buffer);
        exit(EXIT_FAILURE);
    }

    // Converte para inteiros com strtol
    char *ptr = buffer;
    char *endptr;
    int i = 0;
    while (i < *n)
    {
        long val = strtol(ptr, &endptr, 10);
        if (ptr == endptr)
        {
            fprintf(stderr, "Valor inválido encontrado no CSV.\n");
            break;
        }
        if (val < INT_MIN || val > INT_MAX)
        {
            fprintf(stderr, "Valor fora do intervalo de int: %ld\n", val);
            break;
        }
        arr[i++] = (int)val;
        if (*endptr == '\0')
            break;
        ptr = endptr + 1;
    }

    free(buffer);
    *n = i;
    return arr;
}

// ------------------------------
// Verifica se o vetor está ordenado
// ------------------------------
int is_sorted(int *arr, int n)
{
    for (int i = 1; i < n; i++)
        if (arr[i] < arr[i - 1])
            return 0;
    return 1;
}

// ------------------------------
// Extrai run_id do nome do arquivo
// ------------------------------
int extract_run_id(const char *filename)
{
    const char *p = strrchr(filename, '_');
    if (p && *(p + 1) >= '0' && *(p + 1) <= '9')
        return atoi(p + 1);
    return 1;
}

// ------------------------------
// Gera chave com ~50% de chance de estar no vetor
// ------------------------------
int generate_key(int *arr, int n)
{
    int min_val = arr[0];
    int max_val = arr[n - 1];
    long range = (long)max_val - (long)min_val + 1;

    // Evita overflow
    long extended_max = max_val + (range / 10);
    if (extended_max > INT_MAX)
        extended_max = INT_MAX;

    return min_val + rand() % (int)(extended_max - min_val + 1);
}

// ------------------------------
// Mede tempo em milissegundos
// ------------------------------
double get_time_ms()
{
#ifdef _WIN32
    LARGE_INTEGER freq, counter;
    QueryPerformanceFrequency(&freq);
    QueryPerformanceCounter(&counter);
    return (double)counter.QuadPart / (double)freq.QuadPart * 1000.0;
#else
    struct timespec ts;
    clock_gettime(CLOCK_MONOTONIC, &ts);
    return (double)ts.tv_sec * 1000.0 + (double)ts.tv_nsec / 1e6;
#endif
}

// ------------------------------
// Função principal
// ------------------------------
int main(int argc, char *argv[])
{
    if (argc < 2)
    {
        fprintf(stderr, "Uso: %s <arquivo.csv> [--debug]\n", argv[0]);
        return EXIT_FAILURE;
    }

    int debug_mode = (argc == 3 && strcmp(argv[2], "--debug") == 0);

    const char *filename = argv[1];
    int n = 0;
    int *arr = read_csv(filename, &n);

    if (!is_sorted(arr, n))
    {
        fprintf(stderr, "Aviso: o vetor do arquivo '%s' não está ordenado. "
                        "A busca binária pode retornar resultados incorretos.\n",
                filename);
    }

    int run_id = extract_run_id(filename);
    srand(run_id);

    int key = generate_key(arr, n);

    double start = get_time_ms();
    int result = binary_search(arr, n, key);
    double end = get_time_ms();

    double time_ms = end - start;

    // Saída normal
    printf("%.6f\n", time_ms);

    // Modo depuração
    if (debug_mode)
    {
        printf("\n----- DEBUG INFO -----\n");
        printf("Arquivo: %s\n", filename);
        printf("Elementos: %d\n", n);
        printf("Run ID: %d\n", run_id);
        printf("Chave buscada: %d\n", key);
        if (result != -1)
            printf("Resultado: encontrado no índice %d.\n", result);
        else
            printf("Resultado: não encontrado.\n");
        printf("Tempo: %.6f ms\n", time_ms);
        printf("----------------------\n");
    }

    free(arr);
    return EXIT_SUCCESS;
}
