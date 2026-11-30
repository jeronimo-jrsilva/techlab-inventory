package techlab.model;

import java.util.Objects;

public abstract class AtivoTI {

    // 0. Contador estático para geração automática de IDs em memória
    private static int proximoId = 0;

    // 1. Atributos Privados (Encapsulamento rígido)
    private int id;
    private String patrimonio;     // Código de tombamento (ex: "PAT-2026-001")
    private String modelo;         // Modelo do equipamento (ex: "Dell PowerEdge R740")
    private String dataAquisicao;  // Data de aquisição (ex: "2026-01-15")
    private String status;         // "Ativo", "EmManutencao" ou "Descartado"

    // 2. Construtor Completo (usado ao reconstruir objetos vindos do Banco de Dados)
    public AtivoTI(int id, String patrimonio, String modelo, String dataAquisicao, String status) {
        this.setId(id);
        if (id > proximoId) {
            proximoId = id;
        }
        this.setPatrimonio(patrimonio);
        this.setModelo(modelo);
        this.setDataAquisicao(dataAquisicao);
        this.setStatus(status); // Chama o setter para usar a validação de status
    }

    // 3. Sobrecarga com ID explícito e status padrão "Ativo"
    public AtivoTI(int id, String patrimonio, String modelo, String dataAquisicao) {
        this(id, patrimonio, modelo, dataAquisicao, "Ativo");
    }

    // 4. Sobrecarga sem ID (gera ID automático para novos cadastros)
    public AtivoTI(String patrimonio, String modelo, String dataAquisicao, String status) {
        this(++proximoId, patrimonio, modelo, dataAquisicao, status);
    }

    // 5. Sobrecarga sem ID e com status padrão "Ativo"
    public AtivoTI(String patrimonio, String modelo, String dataAquisicao) {
        this(patrimonio, modelo, dataAquisicao, "Ativo");
    }

    // 4. Método Abstrato (Polimorfismo Obrigatório)
    // As subclasses (Servidor, EstacaoTrabalho, etc.) SERÃO OBRIGADAS a implementar como calculam seu custo.
    public abstract double calcularCustoManutencaoMensal();

    // 5. Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID do ativo deve ser um inteiro positivo.");
        }
        this.id = id;
    }

    public String getPatrimonio() {
        return patrimonio;
    }

    public void setPatrimonio(String patrimonio) {
        if (patrimonio == null || patrimonio.trim().isEmpty()) {
            throw new IllegalArgumentException("Código de patrimônio é obrigatório.");
        }
        this.patrimonio = patrimonio.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("Modelo do equipamento é obrigatório.");
        }
        this.modelo = modelo.trim();
    }

    public String getDataAquisicao() {
        return dataAquisicao;
    }

    public void setDataAquisicao(String dataAquisicao) {
        if (dataAquisicao == null || dataAquisicao.trim().isEmpty()) {
            throw new IllegalArgumentException("Data de aquisição é obrigatória.");
        }
        this.dataAquisicao = dataAquisicao.trim();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status != null && (status.equalsIgnoreCase("Ativo") ||
                               status.equalsIgnoreCase("EmManutencao") ||
                               status.equalsIgnoreCase("Em Manutenção") ||
                               status.equalsIgnoreCase("Descartado"))) {
            this.status = status;
        } else {
            this.status = "Ativo"; // Valor padrão caso venha nulo ou algo inválido
        }
    }

    // 6. Contrato equals() e hashCode() baseado na identidade lógica do patrimônio
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !(obj instanceof AtivoTI)) {
            return false;
        }
        AtivoTI outro = (AtivoTI) obj;
        return Objects.equals(this.patrimonio, outro.patrimonio);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.patrimonio);
    }

    // 7. Sobrescrita do toString() para exibição formatada
    @Override
    public String toString() {
        return String.format("ID: %d | Patrimônio: %s | Modelo: %s | Aquisição: %s | Status: %s | Custo Manutenção: R$ %.2f",
                id, patrimonio, modelo, dataAquisicao, status, calcularCustoManutencaoMensal());
    }
}
