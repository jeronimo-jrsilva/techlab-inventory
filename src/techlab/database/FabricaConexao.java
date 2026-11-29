package techlab.database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import techlab.exception.FalhaConexaoBDException;
import techlab.interfaces.IConexaoBD;

// Implementação concreta de conexão JDBC para SQLite (facilmente extensível para MySQL)
public class FabricaConexao implements IConexaoBD {

    private static final String URL_PADRAO = "jdbc:sqlite:database/techlab.db";
    private final String url;

    public FabricaConexao() {
        this(URL_PADRAO);
    }

    public FabricaConexao(String url) {
        this.url = url;
    }

    @Override
    public Connection conectar() throws FalhaConexaoBDException {
        try {
            garantirDiretorioBanco();
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection(this.url);
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON;");
            }
            return conn;
        } catch (ClassNotFoundException e) {
            throw new FalhaConexaoBDException(
                    "Driver JDBC do SQLite não encontrado no classpath (lib/sqlite-jdbc-*.jar).", e);
        } catch (SQLException e) {
            throw new FalhaConexaoBDException(
                    "Falha ao estabelecer conexão com o banco de dados: " + this.url, e);
        }
    }

    @Override
    public void desconectar(Connection conexao) {
        if (conexao != null) {
            try {
                if (!conexao.isClosed()) {
                    conexao.close();
                }
            } catch (SQLException e) {
                System.err.println("Aviso ao encerrar conexão JDBC: " + e.getMessage());
            }
        }
    }

    // Cria as tabelas caso ainda não existam, espelhando database/schema.sql
    public void inicializarBanco() throws FalhaConexaoBDException {
        String sqlAtivos = """
                CREATE TABLE IF NOT EXISTS ativos (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    tipo VARCHAR(30) NOT NULL,
                    patrimonio VARCHAR(50) UNIQUE NOT NULL,
                    modelo VARCHAR(100) NOT NULL,
                    data_aquisicao VARCHAR(20),
                    status VARCHAR(20) DEFAULT 'Ativo',
                    ip_estatico VARCHAR(45),
                    so VARCHAR(50),
                    memoria_ram INT,
                    quantidade_portas INT,
                    tipo_rede VARCHAR(30),
                    velocidade_mbps INT,
                    departamento VARCHAR(50),
                    usuario VARCHAR(100),
                    possui_gpu_dedicada INTEGER DEFAULT 0
                );
                """;

        String sqlChamados = """
                CREATE TABLE IF NOT EXISTS chamados (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    titulo VARCHAR(100) NOT NULL,
                    descricao TEXT,
                    prioridade VARCHAR(20) NOT NULL,
                    data_abertura VARCHAR(20) NOT NULL,
                    aberto INTEGER DEFAULT 1,
                    ativo_id INTEGER,
                    FOREIGN KEY (ativo_id) REFERENCES ativos(id) ON DELETE SET NULL
                );
                """;

        Connection conn = conectar();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sqlAtivos);
            stmt.execute(sqlChamados);
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao inicializar tabelas no banco de dados.", e);
        } finally {
            desconectar(conn);
        }
    }

    private void garantirDiretorioBanco() {
        if (url != null && url.startsWith("jdbc:sqlite:")) {
            String caminho = url.substring("jdbc:sqlite:".length());
            if (!caminho.equals(":memory:")) {
                File arquivo = new File(caminho);
                File pasta = arquivo.getParentFile();
                if (pasta != null && !pasta.exists()) {
                    pasta.mkdirs();
                }
            }
        }
    }
}
