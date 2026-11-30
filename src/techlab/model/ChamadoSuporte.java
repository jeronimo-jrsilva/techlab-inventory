package techlab.model;

import java.util.Objects;
import techlab.interfaces.INotificavel; // Importa a interface que vamos implementar

public class ChamadoSuporte implements INotificavel {

    // 1. Contador estático para gerar IDs automaticamente para Chamados
    private static int proximoIdChamado = 0; // Começa em 0, o primeiro ID será 1

    // 2. Atributos da classe ChamadoSuporte
    private int id; // Agora gerado automaticamente
    private String titulo;
    private String descricao;
    private String prioridade; // "Baixa", "Media", "Alta"
    private String dataAbertura;
    private boolean aberto; // true se o chamado está aberto, false se está fechado
    private AtivoTI ativoRelacionado; // Associação: um chamado está ligado a um AtivoTI

    // 3. Construtor completo para novos chamados (ID gerado automaticamente)
    public ChamadoSuporte(String titulo, String descricao, String prioridade,
            String dataAbertura, AtivoTI ativoRelacionado) {
        this.id = ++proximoIdChamado; // Incrementa e atribui o ID antes de qualquer coisa
        this.setTitulo(titulo);
        this.setDescricao(descricao);
        this.setPrioridade(prioridade);
        this.setDataAbertura(dataAbertura);
        this.aberto = true; // Todo chamado nasce ABERTO por padrão
        this.setAtivoRelacionado(ativoRelacionado);
    }

    // 3b. Construtor com ID explícito (usado pelo DAO ao reconstruir do Banco de Dados)
    public ChamadoSuporte(int id, String titulo, String descricao, String prioridade,
            String dataAbertura, boolean aberto, AtivoTI ativoRelacionado) {
        this.setId(id);
        if (id > proximoIdChamado) {
            proximoIdChamado = id;
        }
        this.setTitulo(titulo);
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.dataAbertura = dataAbertura;
        this.aberto = aberto;
        this.ativoRelacionado = ativoRelacionado; // Pode ser null se ativo original foi removido (ON DELETE SET NULL)
    }

    // 4. Implementação OBRIGATÓRIA do método da interface INotificavel
    @Override
    public void enviarAlerta(String mensagem) {
        System.out.println("\n[ALERTA SERVICE DESK - CHAMADO #" + this.id + "]: " + mensagem);
        // Exibe informações do ativo relacionado no alerta
        if (this.ativoRelacionado != null) {
            System.out.println("-> Equipamento Crítico: " + this.ativoRelacionado.getModelo() +
                    " (Patrimônio: " + this.ativoRelacionado.getPatrimonio() + ")");
        } else {
            System.out.println("-> Ativo relacionado: INDEFINIDO");
        }
        System.out.println("----------------------------------------------");
    }

    // 5. Método para fechar o chamado (exemplo de lógica de negócio)
    public void fecharChamado() {
        this.aberto = false;
        System.out.println("Chamado #" + this.id + " foi fechado.");
    }

    // 6. Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) { // Setter de ID mantido caso seja útil em algum cenário específico
        if (id <= 0) {
            throw new IllegalArgumentException("ID do chamado deve ser um inteiro positivo.");
        }
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("Título do chamado é obrigatório.");
        }
        this.titulo = titulo.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = (descricao != null) ? descricao.trim() : "";
    }

    public String getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(String prioridade) {
        if (prioridade == null || prioridade.trim().isEmpty()) {
            throw new IllegalArgumentException("Prioridade do chamado é obrigatória.");
        }
        this.prioridade = prioridade.trim();
    }

    public String getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(String dataAbertura) {
        if (dataAbertura == null || dataAbertura.trim().isEmpty()) {
            throw new IllegalArgumentException("Data de abertura do chamado é obrigatória.");
        }
        this.dataAbertura = dataAbertura.trim();
    }

    public boolean isAberto() { // Para booleanos, o getter geralmente começa com "is"
        return aberto;
    }

    public void setAberto(boolean aberto) {
        this.aberto = aberto;
    }

    public AtivoTI getAtivoRelacionado() {
        return ativoRelacionado;
    }

    public void setAtivoRelacionado(AtivoTI ativoRelacionado) {
        if (ativoRelacionado == null) {
            throw new IllegalArgumentException("Não é possível vincular um ativo nulo ao chamado.");
        }
        this.ativoRelacionado = ativoRelacionado;
    }

    // 7. Contrato equals() e hashCode() baseado na identidade lógica do ID
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !(obj instanceof ChamadoSuporte)) {
            return false;
        }
        ChamadoSuporte outro = (ChamadoSuporte) obj;
        return this.id == outro.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // 8. Sobrescrita do toString() para exibição formatada do chamado
    @Override
    public String toString() {
        String statusChamado = aberto ? "Aberto" : "Fechado";
        String infoAtivo = (ativoRelacionado != null)
                ? ativoRelacionado.getModelo() + " (Pat: " + ativoRelacionado.getPatrimonio() + ")"
                : "N/A";

        return String.format("Chamado #%d | Título: %s | Prioridade: %s | Abertura: %s | Status: %s | Ativo: %s",
                id, titulo, prioridade, dataAbertura, statusChamado, infoAtivo);
    }
}
