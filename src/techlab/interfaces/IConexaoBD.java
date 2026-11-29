package techlab.interfaces;

import java.sql.Connection;
import techlab.exception.FalhaConexaoBDException;

// Contrato de desacoplamento para infraestrutura de conexão com banco de dados relacional
public interface IConexaoBD {

    Connection conectar() throws FalhaConexaoBDException;

    void desconectar(Connection conexao);
}
