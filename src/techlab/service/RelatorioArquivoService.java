package techlab.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import techlab.model.AtivoTI;

// Persistência I (Arquivos): exportação e leitura bufferizada com try-with-resources
public class RelatorioArquivoService {

    public void exportarInventarioCSV(List<AtivoTI> ativos, String caminho) throws IOException {
        File arquivo = new File(caminho);
        File pasta = arquivo.getParentFile();
        if (pasta != null && !pasta.exists()) {
            pasta.mkdirs();
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(arquivo))) {
            bw.write("ID;TIPO;PATRIMONIO;MODELO;DATA_AQUISICAO;STATUS;CUSTO_MENSAL");
            bw.newLine();
            for (AtivoTI ativo : ativos) {
                bw.write(String.format("%d;%s;%s;%s;%s;%s;%.2f",
                        ativo.getId(),
                        ativo.getClass().getSimpleName(),
                        ativo.getPatrimonio(),
                        ativo.getModelo(),
                        ativo.getDataAquisicao(),
                        ativo.getStatus(),
                        ativo.calcularCustoManutencaoMensal()));
                bw.newLine();
            }
        }
    }

    public void exibirArquivo(String caminho) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(caminho))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                System.out.println("  " + linha);
            }
        }
    }
}
