package techlab.app;

import java.sql.SQLException;
import java.util.Scanner;
import techlab.dao.AtivoDAORelacional;
import techlab.dao.ChamadoDAORelacional;
import techlab.database.FabricaConexao;
import techlab.exception.FalhaConexaoBDException;
import techlab.interfaces.IAtivoDAO;
import techlab.interfaces.IChamadoDAO;
import techlab.service.RelatorioArquivoService;

public class Main {

    public static void main(String[] args) {
        FabricaConexao fabrica = new FabricaConexao();
        try {
            fabrica.inicializarBanco();
        } catch (FalhaConexaoBDException e) {
            System.err.println("[ERRO CRÍTICO DE BANCO] " + e.getMessage());
            return;
        }

        IAtivoDAO ativoDAO = new AtivoDAORelacional(fabrica);
        IChamadoDAO chamadoDAO = new ChamadoDAORelacional(fabrica, ativoDAO);
        RelatorioArquivoService relatorioService = new RelatorioArquivoService();

        // Modo demonstração automatizada (útil para testes e validação rápida em bancada)
        if (args.length > 0 && args[0].equalsIgnoreCase("--demo")) {
            executarDemonstracaoAutomatica(ativoDAO, chamadoDAO, relatorioService);
            return;
        }

        try (Scanner leitor = new Scanner(System.in)) {
            MenuService menu = new MenuService(ativoDAO, chamadoDAO, relatorioService, leitor);
            int opcao = -1;
            while (opcao != 0) {
                exibirMenu();
                opcao = menu.lerInteiro();
                try {
                    switch (opcao) {
                        case 1 -> menu.cadastrarAtivo();
                        case 2 -> menu.listarAtivosPolimorfico();
                        case 3 -> menu.buscarAtivoPorId();
                        case 4 -> menu.atualizarStatusAtivo();
                        case 5 -> menu.deletarAtivo();
                        case 6 -> menu.abrirChamado();
                        case 7 -> menu.gerenciarChamados();
                        case 8 -> menu.exportarELerCSV();
                        case 9 -> menu.popularDadosDemonstracao();
                        case 0 -> System.out.println("Encerrando TechLab Inventory. Até logo!");
                        default -> System.out.println("Opção inválida. Escolha entre 0 e 9.");
                    }
                } catch (FalhaConexaoBDException e) {
                    System.err.println("[FALHA CONEXÃO BD] " + e.getMessage());
                } catch (SQLException e) {
                    System.err.println("[ERRO SQL] " + e.getMessage());
                }
            }
        }
    }

    private static void exibirMenu() {
        System.out.println("\n==================================================");
        System.out.println("   TECHLAB INVENTORY & SERVICE DESK (POO + JDBC)  ");
        System.out.println("==================================================");
        System.out.println("1. Cadastrar Novo Ativo (Servidor / Rede / Estação)");
        System.out.println("2. Listar Inventário Completo (Polimorfismo & Custos)");
        System.out.println("3. Buscar Ativo por ID");
        System.out.println("4. Atualizar Status de um Ativo");
        System.out.println("5. Remover Ativo por ID");
        System.out.println("6. Abrir Chamado de Suporte (com Alerta INotificavel)");
        System.out.println("7. Listar / Fechar Chamados");
        System.out.println("8. Exportar e Ler Relatório CSV (Arquivos I/O)");
        System.out.println("9. Popular Dados de Demonstração (Seed AV2)");
        System.out.println("0. Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void executarDemonstracaoAutomatica(
            IAtivoDAO ativoDAO, IChamadoDAO chamadoDAO, RelatorioArquivoService relatorioService) {
        try (Scanner dummy = new Scanner("")) {
            MenuService menu = new MenuService(ativoDAO, chamadoDAO, relatorioService, dummy);
            System.out.println("=== MODO DEMONSTRAÇÃO AUTOMÁTICA (TECHLAB AV2) ===");
            menu.popularDadosDemonstracao();
            menu.listarAtivosPolimorfico();
            menu.exportarELerCSV();

            System.out.println("\n--- Teste de Exceção Customizada (ID inexistente 9999) ---");
            try {
                ativoDAO.buscarPorId(9999);
            } catch (Exception e) {
                System.out.println("[OK - EXCEÇÃO CAPTURADA] " + e.getMessage());
            }

            System.out.println("\n--- Teste de Atualização de Status (ID 1 -> EmManutencao) ---");
            ativoDAO.atualizarStatus(1, "EmManutencao");
            System.out.println("Após UPDATE: " + ativoDAO.buscarPorId(1));

            System.out.println("\n--- Chamados Persistidos no SQLite ---");
            chamadoDAO.listarTodos().forEach(System.out::println);
            System.out.println("\n=== DEMONSTRAÇÃO CONCLUÍDA COM SUCESSO ===");
        } catch (Exception e) {
            System.err.println("Erro durante demonstração automática: " + e.getMessage());
        }
    }
}
