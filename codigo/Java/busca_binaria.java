package codigo.Java;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File; 
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class busca_binaria {

    public static void main(String[] args) {

        // Caminho base (raiz do projeto)
        String basePath = new File("").getAbsolutePath();

        // Configurar os Caminhos
        String caminhoDados = basePath + File.separator + "DadosTxt";
        String caminhoResultados = basePath + File.separator + "Resultados";

        busca_binaria processador = new busca_binaria();
        
        try {
            processador.processarSubpasta(
                //coloque o nome da subpasta que quer analisar primeiro
                caminhoDados + File.separator + "n010000", 
                // coloque o nome do arquivo csv que quer gerar primeiro
                caminhoResultados + File.separator +  "resultados_n010000.csv"
            );
            
        } catch (IOException e) {
            System.err.println("Erro fatal no processamento: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n--- SISTEMA PRINCIPAL FINALIZADO ---");
    }

    /*
      (A FUNÇÃO PRINCIPAL DE PROCESSAMENTO)
      Processa todos os arquivos de uma subpasta e salva os resultados
      em um único arquivo de saída.
     
      @param caminhoSubpasta A pasta de DADOS (ex: ".../DadosTxt/n010000")
      @param caminhoArquivoResultado O arquivo de SAÍDA (ex: ".../Resultados/resultados_n010000.csv")
      @throws IOException
     */
    public void processarSubpasta(String caminhoSubpasta, String caminhoArquivoResultado) throws IOException {
        
        System.out.println("\n[PROCESSANDO]: " + caminhoSubpasta);
        System.out.println("[SALVANDO EM]: " + caminhoArquivoResultado);
        
        // Abre o arquivo de resultado uma vez
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(caminhoArquivoResultado))) {
            
            //Escreve o Cabeçalho
            escritor.write("ArquivoFonte;TamanhoVetor;NumeroSorteado;Status;Tempo(ns);Tempo(ms)\n");

            // Lista todos os arquivos da subpasta de DADOS
            File pasta = new File(caminhoSubpasta);
            File[] arquivos = pasta.listFiles();

            if (arquivos == null) {
                System.err.println("  Aviso: Não foi possível ler a subpasta ou ela está vazia: " + caminhoSubpasta);
                return;
            }

            // Loop por CADA arquivo .csv da subpasta
            for (File arquivo : arquivos) {
                
                if (arquivo.isFile() && arquivo.getName().endsWith(".csv")) {
                    
                    System.out.println("  Lendo arquivo: " + arquivo.getName());
                    
                    // Ler o vetor
                    int[] vetor = CriarVetorLeitura(arquivo.getPath());
                    if (vetor == null || vetor.length == 0) {
                        System.out.println("    -> (Aviso: Vetor vazio ou falha na leitura. Pulando arquivo.)");
                        continue; 
                    }

                    // Processando arquivo
                    int numeroParaBuscar = NumeroSorteado(vetor);
                    
                    long startTime = System.nanoTime();
                    int resultadoAlgoritmo = buscaBinaria(vetor, numeroParaBuscar);
                    long endTime = System.nanoTime();
                    
                    long duracaoEmNanossegundos = endTime - startTime;
                    double duracaoEmMilissegundos = (double)duracaoEmNanossegundos / 1_000_000.0;
                    String status = (resultadoAlgoritmo != -1) ? "Encontrado" : "Não Encontrado";

                    // Formata a linha de resultado (Corrigido para 6 colunas)
                    String linhaParaGravar = String.format(
                            "%s;%d;%d;%s;%d;%.6f\n",
                            arquivo.getName(),
                            vetor.length,
                            numeroParaBuscar,
                            status,
                            duracaoEmNanossegundos,
                            duracaoEmMilissegundos
                    );
                    
                    escritor.write(linhaParaGravar);
                }
            } // Fim do loop de arquivos
            
        } // O try-with-resources fecha o 'escritor' aqui
        
        System.out.println("Processo Concluído: " + caminhoArquivoResultado);
    }

    /*
     MÉTODO AUXILIAR - LER O ARQUIVO)
     Lê um arquivo de texto (com um número por linha)
     Lendo uma vez para CONTAR
    Lendo uma segunda vez para PREENCHER
     */
    private int[] CriarVetorLeitura(String caminhoLeitura) {
        
        int count = 0;

        // --- PASSAGEM 1: CONTAR AS LINHAS ---
        try (BufferedReader leitorContagem = new BufferedReader(new FileReader(caminhoLeitura))) {
            while (leitorContagem.readLine() != null) {
                count++;
            }
        } catch (IOException e) {
            System.err.println("Erro ao tentar CONTAR as linhas do arquivo: " + e.getMessage());
            return null;
        }

        if (count == 0) {
            return new int[0];
        }

        // --- PASSAGEM 2: PREENCHER O ARRAY ---
        int[] array = new int[count];
        try (BufferedReader leitorPreenchimento = new BufferedReader(new FileReader(caminhoLeitura))) {
            int i = 0; 
            String linha;
            while ((linha = leitorPreenchimento.readLine()) != null) {
                
                if (!linha.trim().isEmpty()) {
                    int numero = Integer.parseInt(linha.trim());
                    if (i < count) { 
                         array[i] = numero;
                         i++;
                    }
                }
            }
            
            if (i < count) {
                System.out.println("    -> (Aviso: Detectadas " + (count - i) + " linhas em branco no arquivo, ajustando o vetor.)");
                int[] arrayCompacto = new int[i];
                System.arraycopy(array, 0, arrayCompacto, 0, i);
                return arrayCompacto;
            }

        } catch (IOException | NumberFormatException e) {
            System.err.println("Erro ao tentar LER e PREENCHER o vetor: " + e.getMessage());
            return null;
        }
        
        return array;
    }

    public int buscaBinaria(int array[], int elemento){

        int inicio = 0;
         int fim = array.length - 1;
    while (inicio <= fim) { 
 
    int meio = (inicio + fim) / 2; 
 
     if (array[meio] == elemento) {
             return meio; 
        }
         if (elemento < array[meio]) {
         fim = meio - 1; 
         } else {
         inicio = meio + 1; 
         }
         }
     return -1; 
     }

     public int NumeroSorteado(int [] array){
        
        if (array == null || array.length == 0) {
            System.err.println("Erro no NumeroSorteado: array está vazio.");
            return -1; 
        }
        
         int faixaDentro = array.length;
         double faixaTotal_double = (double)faixaDentro / 0.7;

         //Convertendo para int, e arredonda para cima
         int faixaTotal_int = (int)Math.ceil(faixaTotal_double);

         //calcula a porcentagem do numero vim com 70% de está dentro do vetor
         int NumeroAleatorio = (int)(Math.random() * faixaTotal_int);

         return NumeroAleatorio;
     }
}