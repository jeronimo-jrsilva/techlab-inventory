-- Schema Relacional — TechLab Inventory & Service Desk (SQLite)
-- Disciplina: POO & Persistência (Prof. Tibério — Faculdade SENAC Ceará)

PRAGMA foreign_keys = ON;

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
