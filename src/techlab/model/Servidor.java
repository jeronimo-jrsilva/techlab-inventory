package techlab.model;

public class Servidor extends AtivoTI {

    // 1. Atributos específicos da subclasse Servidor
    private String ipEstatico;
    private String sistemaOperacional;
    private int memoriaRam; // Em GB

    // 2. Construtor completo com ID (usado pelo DAO ao reconstruir do Banco de Dados)
    public Servidor(int id, String patrimonio, String modelo, String dataAquisicao, String status,
            String ipEstatico, String sistemaOperacional, int memoriaRam) {
        super(id, patrimonio, modelo, dataAquisicao, status); // Repassa dados comuns para AtivoTI
        this.ipEstatico = ipEstatico;
        this.sistemaOperacional = sistemaOperacional;
        this.memoriaRam = memoriaRam;
    }

    // 3. Sobrecarga com ID e status padrão "Ativo"
    public Servidor(int id, String patrimonio, String modelo, String dataAquisicao,
            String ipEstatico, String sistemaOperacional, int memoriaRam) {
        super(id, patrimonio, modelo, dataAquisicao);
        this.ipEstatico = ipEstatico;
        this.sistemaOperacional = sistemaOperacional;
        this.memoriaRam = memoriaRam;
    }

    // 4. Construtor sem ID (ID gerado automaticamente para novos cadastros)
    public Servidor(String patrimonio, String modelo, String dataAquisicao, String status,
            String ipEstatico, String sistemaOperacional, int memoriaRam) {
        super(patrimonio, modelo, dataAquisicao, status);
        this.ipEstatico = ipEstatico;
        this.sistemaOperacional = sistemaOperacional;
        this.memoriaRam = memoriaRam;
    }

    // 5. Construtor sem ID e com status padrão "Ativo"
    public Servidor(String patrimonio, String modelo, String dataAquisicao,
            String ipEstatico, String sistemaOperacional, int memoriaRam) {
        super(patrimonio, modelo, dataAquisicao);
        this.ipEstatico = ipEstatico;
        this.sistemaOperacional = sistemaOperacional;
        this.memoriaRam = memoriaRam;
    }

    // 4. Implementação OBRIGATÓRIA do método abstrato do pai (Polimorfismo)
    // Regra de Negócio: Custo base de data center (R$ 250,00) + R$ 25,00 por GB de
    // RAM
    @Override
    public double calcularCustoManutencaoMensal() {
        return 250.0 + (this.memoriaRam * 25.0);
    }

    // 5. Getters e Setters específicos
    public String getIpEstatico() {
        return ipEstatico;
    }

    public void setIpEstatico(String ipEstatico) {
        this.ipEstatico = ipEstatico;
    }

    public String getSistemaOperacional() {
        return sistemaOperacional;
    }

    public void setSistemaOperacional(String sistemaOperacional) {
        this.sistemaOperacional = sistemaOperacional;
    }

    public int getMemoriaRam() {
        return memoriaRam;
    }

    public void setMemoriaRam(int memoriaRam) {
        this.memoriaRam = memoriaRam;
    }

    // 6. Sobrescrita do toString() reaproveitando o toString() do pai
    @Override
    public String toString() {
        return String.format("[Servidor] %s | IP: %s | SO: %s | RAM: %d GB",
                super.toString(), ipEstatico, sistemaOperacional, memoriaRam);
    }
}
