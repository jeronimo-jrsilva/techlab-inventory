# 🛠️ TechLab Inventory & Service Desk — Especificação de Arquitetura

> **Disciplina:** Programação Orientada a Objetos & Persistência | **Faculdade SENAC Ceará**  
> **Professor:** Me. Tibério Bezerra Soares | **Aluno:** Jeronimo Silva  
> **Objetivo:** Especificação arquitetural do sistema TechLab Inventory & Service Desk, aplicando princípios de Programação Orientada a Objetos (POO), persistência em arquivos (CSV) e persistência relacional (JDBC / SQLite / Padrão DAO).

---

## 🏛️ 1. Arquitetura de Pacotes do Projeto

Para manter a separação estrita de responsabilidades, o projeto é organizado nos seguintes pacotes:

```text
TechLab_Inventory/
├── README.md
├── ARQUITETURA_TECHLAB.md
├── GUIA_OFICIAL_PROFESSOR_TIBERIO.md
├── database/
│   └── schema.sql                          # Script DDL das tabelas (SQLite)
├── lib/                                    # Driver JDBC SQLite + SLF4J
└── src/
    └── techlab/
        ├── model/                          # Entidades de Domínio e Herança
        │   ├── AtivoTI.java                # Superclasse Abstrata Base
        │   ├── Servidor.java               # Subclasse Especializada
        │   ├── EquipamentoRede.java        # Subclasse Especializada
        │   ├── EstacaoTrabalho.java        # Subclasse Especializada
        │   └── ChamadoSuporte.java         # Entidade de Negócio (Associação c/ AtivoTI)
        ├── interfaces/                     # Contratos de Software
        │   ├── INotificavel.java           # Interface de Notificações / Alertas
        │   ├── IConexaoBD.java             # Interface Desacoplada de Conexão com BD
        │   ├── IAtivoDAO.java              # Interface CRUD de Persistência (Ativos)
        │   └── IChamadoDAO.java            # Interface CRUD de Persistência (Chamados)
        ├── database/                       # Infraestrutura de Conexão Relacional
        │   └── FabricaConexao.java         # Gerenciador de Driver JDBC (SQLite)
        ├── dao/                            # Implementação de Acesso aos Dados
        │   ├── AtivoDAORelacional.java     # CRUD Ativos com PreparedStatement
        │   └── ChamadoDAORelacional.java   # CRUD Chamados com PreparedStatement
        ├── exception/                      # Robustez e Exceções Customizadas
        │   ├── EquipamentoNaoEncontradoException.java
        │   └── FalhaConexaoBDException.java
        ├── service/                        # Serviços Auxiliares
        │   └── RelatorioArquivoService.java # Exportação e Leitura CSV (I/O)
        └── app/                            # Ponto de Entrada e Interface CLI
            ├── Main.java                   # Entrada (Interativo + Modo --demo)
            └── MenuService.java            # Orquestração de Menu e Fluxos
```

---

## 📐 2. Especificação Detalhada das Classes & Interfaces

### 2.1 `AtivoTI.java` (Classe Base Abstrata)
- **Pacote:** `techlab.model`
- **Modificador:** `public abstract class AtivoTI`
- **Atributos (Encapsulados — `private` com getters/setters validados):**
  - `private int id;`
  - `private String patrimonio;` (código de tombamento)
  - `private String modelo;`
  - `private String dataAquisicao;`
  - `private String status;` (`"Ativo"`, `"EmManutencao"`, `"Descartado"`)
- **Construtores (Sobrecarga):**
  - Completo com ID: `(id, patrimonio, modelo, dataAquisicao, status)`
  - Com ID e status padrão `"Ativo"`: `(id, patrimonio, modelo, dataAquisicao)`
  - Sem ID (geração automática): `(patrimonio, modelo, dataAquisicao, status)` e `(patrimonio, modelo, dataAquisicao)`
- **Métodos Concretos:**
  - Getters e Setters com validação rigorosa (`IllegalArgumentException` para campos obrigatórios inválidos).
  - `@Override equals(Object)` e `@Override hashCode()` baseados em `patrimonio`.
  - `@Override toString()` formatado e legível.
- **Método Abstrato (Polimorfismo Obrigatório):**
  ```java
  public abstract double calcularCustoManutencaoMensal();
  ```

---

### 2.2 Subclasses Especializadas de Ativos

#### A. `Servidor.java` (`extends AtivoTI`)
- **Atributos Próprios:**
  - `private String ipEstatico;`
  - `private String sistemaOperacional;`
  - `private int memoriaRam;` (em GB)
- **Regra de Negócio de Custo:**
  - Taxa base de data center + adicional por RAM: `return 250.0 + (this.memoriaRam * 25.0);`
- **Sobrescrita:** `@Override toString()` exibindo prefixo `[Servidor]`, dados do pai (`super.toString()`) e dados de IP/SO/RAM.

#### B. `EquipamentoRede.java` (`extends AtivoTI`)
- **Atributos Próprios:**
  - `private int quantidadePortas;` (ex.: 24, 48)
  - `private String tipoEquipamento;` (`"Switch"`, `"Roteador"`, `"Firewall"`)
  - `private int velocidadeMbps;`
- **Regra de Negócio de Custo:**
  - Taxa de rack + adicional por porta ativa: `return 120.0 + (this.quantidadePortas * 8.0);`
- **Sobrescrita:** `@Override toString()` com prefixo `[Equipamento de Rede]`.

#### C. `EstacaoTrabalho.java` (`extends AtivoTI`)
- **Atributos Próprios:**
  - `private String departamento;` (ex.: `"Financeiro"`, `"Desenvolvimento"`)
  - `private String usuarioAlocado;`
  - `private boolean possuiPlacaVideoDedicada;`
- **Regra de Negócio de Custo:**
  - Custo fixo de suporte N1 + adicional GPU: `return 80.0 + (possuiPlacaVideoDedicada ? 40.0 : 0.0);`
- **Sobrescrita:** `@Override toString()` com prefixo `[Estação de Trabalho]`.

---

### 2.3 Contratos e Interfaces

#### A. `INotificavel.java`
```java
public interface INotificavel {
    void enviarAlerta(String mensagem);
}
```

#### B. `IConexaoBD.java` (Desacoplamento de Infraestrutura)
```java
public interface IConexaoBD {
    Connection conectar() throws FalhaConexaoBDException;
    void desconectar(Connection conexao);
}
```

#### C. `IAtivoDAO.java` & `IChamadoDAO.java` (Contratos CRUD)
```java
public interface IAtivoDAO {
    void salvar(AtivoTI ativo) throws SQLException, FalhaConexaoBDException;
    AtivoTI buscarPorId(int id) throws EquipamentoNaoEncontradoException, SQLException, FalhaConexaoBDException;
    List<AtivoTI> listarTodos() throws SQLException, FalhaConexaoBDException;
    void atualizarStatus(int id, String novoStatus) throws EquipamentoNaoEncontradoException, SQLException, FalhaConexaoBDException;
    void deletar(int id) throws EquipamentoNaoEncontradoException, SQLException, FalhaConexaoBDException;
}
```

---

### 2.4 `ChamadoSuporte.java` (`implements INotificavel`)
- **Atributos:** `id`, `titulo`, `descricao`, `prioridade` (`"Baixa"`, `"Media"`, `"Alta"`), `dataAbertura`, `aberto` e `ativoRelacionado` (associação com `AtivoTI`).
- **Contrato:** Implementa `enviarAlerta(String mensagem)`, `equals`/`hashCode` por `id`, validações nos setters e `toString()` formatado.

---

### 2.5 Exceções Customizadas (*Checked Exceptions*)
- **`FalhaConexaoBDException.java` (`extends Exception`):** Lançada quando o driver JDBC ou a conexão com o banco falhar.
- **`EquipamentoNaoEncontradoException.java` (`extends Exception`):** Lançada no DAO quando o ID buscado/atualizado/removido não existir na tabela.

---

### 2.6 Persistência Relacional e em Arquivos
- **Arquivos (CSV):** `RelatorioArquivoService` com `BufferedWriter` / `BufferedReader` e *try-with-resources*.
- **Banco de Dados (SQLite + JDBC/DAO):** `FabricaConexao` ativa `PRAGMA foreign_keys = ON;`, inicializa o schema (`database/schema.sql`) e os DAOs utilizam exclusivamente `PreparedStatement` contra SQL Injection com fechamento garantido em `try-with-resources` + `finally`.

---

## 🚀 3. Evolução Incremental do Projeto

```mermaid
flowchart TD
    Fase1["Fase 1: Abstração Base<br>(AtivoTI abstrato + Encapsulamento + equals/hashCode)"]
    Fase2["Fase 2: Herança e Especialização<br>(Servidor, EquipamentoRede, EstacaoTrabalho)"]
    Fase3["Fase 3: Contratos & Notificação<br>(INotificavel + ChamadoSuporte)"]
    Fase4["Fase 4: Coleções, Polimorfismo & Exceções<br>(List&lt;AtivoTI&gt; + Exceções Customizadas)"]
    Fase5["Fase 5: Persistência I — Arquivos CSV<br>(RelatorioArquivoService com BufferedWriter/Reader)"]
    Fase6["Fase 6: Persistência II — JDBC & Padrão DAO<br>(IConexaoBD, FabricaConexao, AtivoDAORelacional, ChamadoDAORelacional)"]

    Fase1 --> Fase2 --> Fase3 --> Fase4 --> Fase5 --> Fase6
```
