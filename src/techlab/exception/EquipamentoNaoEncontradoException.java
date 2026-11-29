package techlab.exception;

// Exceção customizada (Checked Exception) lançada quando um ativo não é localizado pelo ID
public class EquipamentoNaoEncontradoException extends Exception {

    public EquipamentoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    public EquipamentoNaoEncontradoException(int id) {
        super("Equipamento com ID #" + id + " não encontrado no inventário.");
    }
}
