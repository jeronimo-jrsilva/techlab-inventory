package techlab.app;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import techlab.exception.EquipamentoNaoEncontradoException;
import techlab.exception.FalhaConexaoBDException;
import techlab.interfaces.IAtivoDAO;
import techlab.interfaces.IChamadoDAO;
import techlab.model.AtivoTI;
import techlab.model.ChamadoSuporte;
import techlab.model.EquipamentoRede;
import techlab.model.EstacaoTrabalho;
import techlab.model.Servidor;
import techlab.service.RelatorioArquivoService;

// Camada de interação CLI (Menu CRUD + Polimorfismo + Chamados + Exportação CSV)
public class MenuService {

    private static final String CAMINHO_CSV = "database/relatorio_ativos.csv";

    private final IAtivoDAO ativoDAO;
    private final IChamadoDAO chamadoDAO;
    private final RelatorioArquivoService relatorioService;
    private final Scanner leitor;

    public MenuService(IAtivoDAO ativoDAO, IChamadoDAO chamadoDAO,
            RelatorioArquivoService relatorioService, Scanner leitor) {
        this.ativoDAO = ativoDAO;
        this.chamadoDAO = chamadoDAO;
        this.relatorioService = relatorioService;
        this.leitor = leitor;
    }

    public void cadastrarAtivo() throws SQLException, FalhaConexaoBDException {
        System.out.println("\n--- Cadastro de Ativo ---");
        System.out.print("Tipo (1-Servidor, 2-EquipamentoRede, 3-EstacaoTrabalho): ");
        int tipo = lerInteiro();
        System.out.print("Código do Patrimônio (ex: PAT-2026-010): ");
        String patrimonio = leitor.nextLine().trim();
        System.out.print("Modelo: ");
        String modelo = leitor.nextLine().trim();
        System.out.print("Data de Aquisição (YYYY-MM-DD): ");
        String data = leitor.nextLine().trim();
        System.out.print("Status (Ativo / EmManutencao / Descartado): ");
        String status = leitor.nextLine().trim();

        AtivoTI novoAtivo;
        switch (tipo) {
            case 1 -> {
                System.out.print("IP Estático: ");
                String ip = leitor.nextLine().trim();
                System.out.print("Sistema Operacional: ");
                String so = leitor.nextLine().trim();
                System.out.print("Memória RAM (GB): ");
                int ram = lerInteiro();
                novoAtivo = new Servidor(patrimonio, modelo, data, status, ip, so, ram);
            }
            case 2 -> {
                System.out.print("Quantidade de Portas: ");
                int portas = lerInteiro();
                System.out.print("Tipo de Rede (Switch/Roteador/Firewall): ");
                String tipoRede = leitor.nextLine().trim();
                System.out.print("Velocidade (Mbps): ");
                int velocidade = lerInteiro();
                novoAtivo = new EquipamentoRede(patrimonio, modelo, data, status, portas, tipoRede, velocidade);
            }
            case 3 -> {
                System.out.print("Departamento: ");
                String depto = leitor.nextLine().trim();
                System.out.print("Usuário Alocado: ");
                String usuario = leitor.nextLine().trim();
                System.out.print("Possui GPU Dedicada? (s/n): ");
                boolean gpu = leitor.nextLine().trim().equalsIgnoreCase("s");
                novoAtivo = new EstacaoTrabalho(patrimonio, modelo, data, status, depto, usuario, gpu);
            }
            default -> {
                System.out.println("Tipo inválido!");
                return;
            }
        }

        ativoDAO.salvar(novoAtivo);
        System.out.println("Ativo persistido no SQLite com sucesso! ID gerado: #" + novoAtivo.getId());
    }

    public void listarAtivosPolimorfico() throws SQLException, FalhaConexaoBDException {
        List<AtivoTI> ativos = ativoDAO.listarTodos();
        System.out.println("\n--- Inventário de Ativos (Coleções + Polimorfismo) ---");
        if (ativos.isEmpty()) {
            System.out.println("Nenhum ativo cadastrado no banco de dados.");
            return;
        }
        double custoTotal = 0.0;
        for (AtivoTI ativo : ativos) {
            double custo = ativo.calcularCustoManutencaoMensal();
            custoTotal += custo;
            System.out.println(ativo);
        }
        System.out.printf("Total de ativos: %d | Custo Mensal Consolidado: R$ %.2f%n", ativos.size(), custoTotal);
    }

    public void buscarAtivoPorId() throws SQLException, FalhaConexaoBDException {
        System.out.print("\nInforme o ID do ativo: ");
        int id = lerInteiro();
        try {
            AtivoTI ativo = ativoDAO.buscarPorId(id);
            System.out.println("Encontrado: " + ativo);
        } catch (EquipamentoNaoEncontradoException e) {
            System.out.println("[EXCEÇÃO TRATADA] " + e.getMessage());
        }
    }

    public void atualizarStatusAtivo() throws SQLException, FalhaConexaoBDException {
        System.out.print("\nID do ativo para atualizar: ");
        int id = lerInteiro();
        System.out.print("Novo status (Ativo / EmManutencao / Descartado): ");
        String novoStatus = leitor.nextLine().trim();
        try {
            ativoDAO.atualizarStatus(id, novoStatus);
            System.out.println("Status do ativo #" + id + " atualizado para: " + novoStatus);
        } catch (EquipamentoNaoEncontradoException e) {
            System.out.println("[EXCEÇÃO TRATADA] " + e.getMessage());
        }
    }

    public void deletarAtivo() throws SQLException, FalhaConexaoBDException {
        System.out.print("\nID do ativo para remover: ");
        int id = lerInteiro();
        try {
            ativoDAO.deletar(id);
            System.out.println("Ativo #" + id + " removido do banco de dados.");
        } catch (EquipamentoNaoEncontradoException e) {
            System.out.println("[EXCEÇÃO TRATADA] " + e.getMessage());
        }
    }

    public void abrirChamado() throws SQLException, FalhaConexaoBDException {
        System.out.print("\nID do ativo relacionado ao chamado: ");
        int ativoId = lerInteiro();
        try {
            AtivoTI ativo = ativoDAO.buscarPorId(ativoId);
            System.out.print("Título do chamado: ");
            String titulo = leitor.nextLine().trim();
            System.out.print("Descrição: ");
            String descricao = leitor.nextLine().trim();
            System.out.print("Prioridade (Baixa / Media / Alta): ");
            String prioridade = leitor.nextLine().trim();

            ChamadoSuporte chamado = new ChamadoSuporte(
                    titulo, descricao, prioridade, LocalDate.now().toString(), ativo);
            chamadoDAO.salvar(chamado);
            chamado.enviarAlerta("Novo chamado registrado (" + prioridade + "): " + titulo);
        } catch (EquipamentoNaoEncontradoException e) {
            System.out.println("[EXCEÇÃO TRATADA] " + e.getMessage());
        }
    }

    public void gerenciarChamados() throws SQLException, FalhaConexaoBDException {
        List<ChamadoSuporte> chamados = chamadoDAO.listarTodos();
        System.out.println("\n--- Chamados de Suporte ---");
        if (chamados.isEmpty()) {
            System.out.println("Nenhum chamado registrado.");
            return;
        }
        for (ChamadoSuporte c : chamados) {
            System.out.println(c);
        }
        System.out.print("\nDeseja fechar algum chamado? Informe o ID (ou 0 para voltar): ");
        int id = lerInteiro();
        if (id > 0) {
            if (chamadoDAO.fecharChamado(id)) {
                System.out.println("Chamado #" + id + " fechado com sucesso.");
            } else {
                System.out.println("Chamado #" + id + " não encontrado.");
            }
        }
    }

    public void exportarELerCSV() throws SQLException, FalhaConexaoBDException {
        List<AtivoTI> ativos = ativoDAO.listarTodos();
        try {
            relatorioService.exportarInventarioCSV(ativos, CAMINHO_CSV);
            System.out.println("\nRelatório exportado para " + CAMINHO_CSV + ". Conteúdo lido via BufferedReader:");
            relatorioService.exibirArquivo(CAMINHO_CSV);
        } catch (IOException e) {
            System.err.println("Erro de I/O ao manipular relatório CSV: " + e.getMessage());
        }
    }

    public void popularDadosDemonstracao() throws SQLException, FalhaConexaoBDException {
        if (!ativoDAO.listarTodos().isEmpty()) {
            System.out.println("O banco já possui ativos cadastrados. Seed ignorado para evitar duplicidade.");
            return;
        }
        AtivoTI s1 = new Servidor("PAT-2026-001", "Dell PowerEdge R740", "2026-02-10", "Ativo",
                "192.168.10.10", "Ubuntu Server 24.04", 64);
        AtivoTI r1 = new EquipamentoRede("PAT-2026-002", "Cisco Catalyst 2960", "2026-03-15", "Ativo",
                24, "Switch", 1000);
        AtivoTI e1 = new EstacaoTrabalho("PAT-2026-003", "Workstation Lab-01", "2026-04-20", "EmManutencao",
                "Laboratório ADS", "Jeronimo Silva", true);

        ativoDAO.salvar(s1);
        ativoDAO.salvar(r1);
        ativoDAO.salvar(e1);

        ChamadoSuporte c1 = new ChamadoSuporte(
                "Superaquecimento no Rack",
                "Ventoinha secundária acima de 85C durante pico de uso.",
                "Alta", "2026-11-23", s1);
        chamadoDAO.salvar(c1);
        c1.enviarAlerta("Servidor crítico requer inspeção imediata!");

        System.out.println("Dados de demonstração (3 ativos + 1 chamado) gravados no SQLite!");
    }

    public int lerInteiro() {
        while (true) {
            String linha = leitor.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.print("Valor inválido. Digite um número inteiro: ");
            }
        }
    }
}
