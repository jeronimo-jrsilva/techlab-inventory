# TechLab Inventory & Service Desk

Sistema de gestão patrimonial de ativos de TI e abertura de chamados de suporte desenvolvido em **Java (POO + JDBC/SQLite + Padrão DAO)** para a disciplina de **Programação Orientada a Objetos & Persistência (2026.2)** — **Faculdade SENAC Ceará** (Prof. Me. Tibério Bezerra Soares).

---

## Arquitetura do Projeto

```text
TechLab_Inventory/
├── database/
│   ├── schema.sql                       # DDL das tabelas ativos e chamados
│   └── techlab.db                       # Banco SQLite gerado automaticamente
├── lib/
│   ├── sqlite-jdbc-3.49.1.0.jar         # Driver JDBC SQLite
│   ├── slf4j-api-2.0.16.jar
│   └── slf4j-nop-2.0.16.jar
└── src/techlab/
    ├── model/                           # Abstração, Encapsulamento, Herança e Polimorfismo
    │   ├── AtivoTI.java                 # Superclasse abstrata
    │   ├── Servidor.java
    │   ├── EquipamentoRede.java
    │   ├── EstacaoTrabalho.java
    │   └── ChamadoSuporte.java          # Implementa INotificavel + Associação com AtivoTI
    ├── interfaces/                      # Contratos de Software
    │   ├── INotificavel.java
    │   ├── IConexaoBD.java
    │   ├── IAtivoDAO.java
    │   └── IChamadoDAO.java
    ├── exception/                       # Exceções Customizadas (Checked Exceptions)
    │   ├── FalhaConexaoBDException.java
    │   └── EquipamentoNaoEncontradoException.java
    ├── database/
    │   └── FabricaConexao.java          # Gerenciador JDBC SQLite + inicialização do schema
    ├── dao/                             # Persistência Relacional com PreparedStatement
    │   ├── AtivoDAORelacional.java
    │   └── ChamadoDAORelacional.java
    ├── service/
    │   └── RelatorioArquivoService.java # Persistência em arquivo CSV (BufferedReader/Writer)
    └── app/
        ├── Main.java
        └── MenuService.java
```

---

## Como Compilar e Executar

### Linux / macOS
```bash
# 1. Compilar
mkdir -p bin
javac -d bin -cp "lib/*" $(find src -name "*.java")

# 2. Executar em modo interativo (Menu completo)
java --enable-native-access=ALL-UNNAMED -cp "bin:lib/*" techlab.app.Main

# 3. Executar demonstração automática (seed + polimorfismo + SQLite + CSV + exceções)
java --enable-native-access=ALL-UNNAMED -cp "bin:lib/*" techlab.app.Main --demo
```

### Windows (PowerShell)
```powershell
# 1. Compilar
New-Item -ItemType Directory -Force -Path bin | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d bin -cp "lib/*" $files

# 2. Executar em modo interativo
java --enable-native-access=ALL-UNNAMED -cp "bin;lib/*" techlab.app.Main

# 3. Executar demonstração automática
java --enable-native-access=ALL-UNNAMED -cp "bin;lib/*" techlab.app.Main --demo
```

---

## Conceitos de POO & Persistência Demonstrados

- **Encapsulamento e Sobrecarga:** atributos privados com validação em setters e múltiplos construtores em `AtivoTI` e subclasses.
- **Herança e Polimorfismo:** `AtivoTI` (abstrata) especializada em `Servidor`, `EquipamentoRede` e `EstacaoTrabalho`, cada qual sobrescrevendo `calcularCustoManutencaoMensal()` e `toString()`.
- **Interfaces e Desacoplamento:** `INotificavel`, `IConexaoBD`, `IAtivoDAO` e `IChamadoDAO`.
- **Exceções Customizadas:** `FalhaConexaoBDException` e `EquipamentoNaoEncontradoException`.
- **Coleções (`List<AtivoTI>`):** percorrimento polimórfico consolidando o custo mensal total do laboratório.
- **Persistência I (Arquivos):** exportação e leitura bufferizada (`BufferedWriter` / `BufferedReader`) em CSV.
- **Persistência II (JDBC + DAO + SQLite):** CRUD completo com `PreparedStatement` prevenindo SQL Injection e chave estrangeira entre `chamados` e `ativos`.
