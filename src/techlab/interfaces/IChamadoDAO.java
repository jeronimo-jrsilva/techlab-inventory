package techlab.interfaces;

import java.sql.SQLException;
import java.util.List;
import techlab.exception.FalhaConexaoBDException;
import techlab.model.ChamadoSuporte;

// Contrato CRUD de Persistência (Padrão DAO) para Chamados de Suporte
public interface IChamadoDAO {

    void salvar(ChamadoSuporte chamado) throws SQLException, FalhaConexaoBDException;

    List<ChamadoSuporte> listarTodos() throws SQLException, FalhaConexaoBDException;

    boolean fecharChamado(int id) throws SQLException, FalhaConexaoBDException;
}
