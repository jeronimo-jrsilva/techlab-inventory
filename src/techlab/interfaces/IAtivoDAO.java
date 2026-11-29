package techlab.interfaces;

import java.sql.SQLException;
import java.util.List;
import techlab.exception.EquipamentoNaoEncontradoException;
import techlab.exception.FalhaConexaoBDException;
import techlab.model.AtivoTI;

// Contrato CRUD de Persistência (Padrão DAO) para entidades AtivoTI
public interface IAtivoDAO {

    void salvar(AtivoTI ativo) throws SQLException, FalhaConexaoBDException;

    AtivoTI buscarPorId(int id) throws EquipamentoNaoEncontradoException, SQLException, FalhaConexaoBDException;

    List<AtivoTI> listarTodos() throws SQLException, FalhaConexaoBDException;

    void atualizarStatus(int id, String novoStatus)
            throws EquipamentoNaoEncontradoException, SQLException, FalhaConexaoBDException;

    void deletar(int id) throws EquipamentoNaoEncontradoException, SQLException, FalhaConexaoBDException;
}
