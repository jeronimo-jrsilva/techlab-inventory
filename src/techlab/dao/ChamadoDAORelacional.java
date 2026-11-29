package techlab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import techlab.exception.EquipamentoNaoEncontradoException;
import techlab.exception.FalhaConexaoBDException;
import techlab.interfaces.IAtivoDAO;
import techlab.interfaces.IChamadoDAO;
import techlab.interfaces.IConexaoBD;
import techlab.model.AtivoTI;
import techlab.model.ChamadoSuporte;

// Padrão DAO para persistência relacional de Chamados de Suporte
public class ChamadoDAORelacional implements IChamadoDAO {

    private final IConexaoBD fabricaConexao;
    private final IAtivoDAO ativoDAO;

    public ChamadoDAORelacional(IConexaoBD fabricaConexao, IAtivoDAO ativoDAO) {
        this.fabricaConexao = fabricaConexao;
        this.ativoDAO = ativoDAO;
    }

    @Override
    public void salvar(ChamadoSuporte chamado) throws SQLException, FalhaConexaoBDException {
        String sql = """
                INSERT INTO chamados (titulo, descricao, prioridade, data_abertura, aberto, ativo_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        Connection conn = fabricaConexao.conectar();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, chamado.getTitulo());
            stmt.setString(2, chamado.getDescricao());
            stmt.setString(3, chamado.getPrioridade());
            stmt.setString(4, chamado.getDataAbertura());
            stmt.setInt(5, chamado.isAberto() ? 1 : 0);
            if (chamado.getAtivoRelacionado() != null) {
                stmt.setInt(6, chamado.getAtivoRelacionado().getId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    chamado.setId(keys.getInt(1));
                }
            }
        } finally {
            fabricaConexao.desconectar(conn);
        }
    }

    @Override
    public List<ChamadoSuporte> listarTodos() throws SQLException, FalhaConexaoBDException {
        String sql = "SELECT * FROM chamados ORDER BY id ASC";
        List<ChamadoSuporte> chamados = new ArrayList<>();
        Connection conn = fabricaConexao.conectar();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int ativoId = rs.getInt("ativo_id");
                AtivoTI ativo = null;
                if (!rs.wasNull()) {
                    try {
                        ativo = ativoDAO.buscarPorId(ativoId);
                    } catch (EquipamentoNaoEncontradoException ignored) {
                        ativo = null;
                    }
                }
                chamados.add(new ChamadoSuporte(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("descricao"),
                        rs.getString("prioridade"),
                        rs.getString("data_abertura"),
                        rs.getInt("aberto") == 1,
                        ativo));
            }
        } finally {
            fabricaConexao.desconectar(conn);
        }
        return chamados;
    }

    @Override
    public boolean fecharChamado(int id) throws SQLException, FalhaConexaoBDException {
        String sql = "UPDATE chamados SET aberto = 0 WHERE id = ?";
        Connection conn = fabricaConexao.conectar();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } finally {
            fabricaConexao.desconectar(conn);
        }
    }
}
