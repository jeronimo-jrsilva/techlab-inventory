package techlab.model;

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
        this.id = id;
        if (id > proximoId) {
            proximoId = id;
        }
        this.patrimonio = patrimonio;
        this.modelo = modelo;
        this.dataAquisicao = dataAquisicao;
        setStatus(status); // Chama o setter para usar a validação de status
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
        this.id = id;
    }

    public String getPatrimonio() {
        return patrimonio;
    }

    public void setPatrimonio(String patrimonio) {
        this.patrimonio = patrimonio;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getDataAquisicao() {
        return dataAquisicao;
    }

    public void setDataAquisicao(String dataAquisicao) {
        this.dataAquisicao = dataAquisicao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status != null && (status.equalsIgnoreCase("Ativo") ||
                               status.equalsIgnoreCase("EmManutencao") ||
                               status.equalsIgnoreCase("Descartado"))) {
            this.status = status;
        } else {
            this.status = "Ativo"; // Valor padrão caso venha nulo ou algo inválido
        }
    }

    // 6. Sobrescrita do toString() para exibição formatada
    @Override
    public String toString() {
        return String.format("ID: %d | Patrimônio: %s | Modelo: %s | Aquisição: %s | Status: %s | Custo Manutenção: R$ %.2f",
                id, patrimonio, modelo, dataAquisicao, status, calcularCustoManutencaoMensal());
    }
}
