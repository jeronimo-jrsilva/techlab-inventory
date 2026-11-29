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
import techlab.interfaces.IConexaoBD;
import techlab.model.AtivoTI;
import techlab.model.EquipamentoRede;
import techlab.model.EstacaoTrabalho;
import techlab.model.Servidor;

// Padrão DAO: mapeamento objeto-relacional com PreparedStatement (proteção contra SQL Injection)
public class AtivoDAORelacional implements IAtivoDAO {

    private final IConexaoBD fabricaConexao;

    public AtivoDAORelacional(IConexaoBD fabricaConexao) {
        this.fabricaConexao = fabricaConexao;
    }

    @Override
    public void salvar(AtivoTI ativo) throws SQLException, FalhaConexaoBDException {
        String sql = """
                INSERT INTO ativos (
                    tipo, patrimonio, modelo, data_aquisicao, status,
                    ip_estatico, so, memoria_ram,
                    quantidade_portas, tipo_rede, velocidade_mbps,
                    departamento, usuario, possui_gpu_dedicada
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        Connection conn = fabricaConexao.conectar();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherParametros(stmt, ativo);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    ativo.setId(keys.getInt(1));
                }
            }
        } finally {
            fabricaConexao.desconectar(conn);
        }
    }

    @Override
    public AtivoTI buscarPorId(int id)
            throws EquipamentoNaoEncontradoException, SQLException, FalhaConexaoBDException {
        String sql = "SELECT * FROM ativos WHERE id = ?";
        Connection conn = fabricaConexao.conectar();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
                throw new EquipamentoNaoEncontradoException(id);
            }
        } finally {
            fabricaConexao.desconectar(conn);
        }
    }

    @Override
    public List<AtivoTI> listarTodos() throws SQLException, FalhaConexaoBDException {
        String sql = "SELECT * FROM ativos ORDER BY id ASC";
        List<AtivoTI> ativos = new ArrayList<>();
        Connection conn = fabricaConexao.conectar();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                ativos.add(mapearResultSet(rs));
            }
        } finally {
            fabricaConexao.desconectar(conn);
        }
        return ativos;
    }

    @Override
    public void atualizarStatus(int id, String novoStatus)
            throws EquipamentoNaoEncontradoException, SQLException, FalhaConexaoBDException {
        String sql = "UPDATE ativos SET status = ? WHERE id = ?";
        Connection conn = fabricaConexao.conectar();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, novoStatus);
            stmt.setInt(2, id);
            int afetadas = stmt.executeUpdate();
            if (afetadas == 0) {
                throw new EquipamentoNaoEncontradoException(id);
            }
        } finally {
            fabricaConexao.desconectar(conn);
        }
    }

    @Override
    public void deletar(int id)
            throws EquipamentoNaoEncontradoException, SQLException, FalhaConexaoBDException {
        String sql = "DELETE FROM ativos WHERE id = ?";
        Connection conn = fabricaConexao.conectar();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int afetadas = stmt.executeUpdate();
            if (afetadas == 0) {
                throw new EquipamentoNaoEncontradoException(id);
            }
        } finally {
            fabricaConexao.desconectar(conn);
        }
    }

    private void preencherParametros(PreparedStatement stmt, AtivoTI ativo) throws SQLException {
        stmt.setString(2, ativo.getPatrimonio());
        stmt.setString(3, ativo.getModelo());
        stmt.setString(4, ativo.getDataAquisicao());
        stmt.setString(5, ativo.getStatus());

        // Limpa campos específicos antes de preencher conforme subclasse
        for (int idx = 6; idx <= 14; idx++) {
            stmt.setNull(idx, Types.NULL);
        }

        if (ativo instanceof Servidor s) {
            stmt.setString(1, "SERVIDOR");
            stmt.setString(6, s.getIpEstatico());
            stmt.setString(7, s.getSistemaOperacional());
            stmt.setInt(8, s.getMemoriaRam());
        } else if (ativo instanceof EquipamentoRede r) {
            stmt.setString(1, "REDE");
            stmt.setInt(9, r.getQuantidadePortas());
            stmt.setString(10, r.getTipoEquipamento());
            stmt.setInt(11, r.getVelocidadeMbps());
        } else if (ativo instanceof EstacaoTrabalho e) {
            stmt.setString(1, "ESTACAO");
            stmt.setString(12, e.getDepartamento());
            stmt.setString(13, e.getUsuarioAlocado());
            stmt.setInt(14, e.isPossuiPlacaVideoDedicada() ? 1 : 0);
        } else {
            throw new IllegalArgumentException("Tipo de ativo desconhecido: " + ativo.getClass().getSimpleName());
        }
    }

    private AtivoTI mapearResultSet(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String tipo = rs.getString("tipo");
        String patrimonio = rs.getString("patrimonio");
        String modelo = rs.getString("modelo");
        String dataAquisicao = rs.getString("data_aquisicao");
        String status = rs.getString("status");

        return switch (tipo) {
            case "SERVIDOR" -> new Servidor(
                    id, patrimonio, modelo, dataAquisicao, status,
                    rs.getString("ip_estatico"),
                    rs.getString("so"),
                    rs.getInt("memoria_ram"));
            case "REDE" -> new EquipamentoRede(
                    id, patrimonio, modelo, dataAquisicao, status,
                    rs.getInt("quantidade_portas"),
                    rs.getString("tipo_rede"),
                    rs.getInt("velocidade_mbps"));
            case "ESTACAO" -> new EstacaoTrabalho(
                    id, patrimonio, modelo, dataAquisicao, status,
                    rs.getString("departamento"),
                    rs.getString("usuario"),
                    rs.getInt("possui_gpu_dedicada") == 1);
            default -> throw new SQLException("Tipo de ativo inválido no banco: " + tipo);
        };
    }
}
