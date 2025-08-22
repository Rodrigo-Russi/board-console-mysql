DROP DATABASE IF EXISTS boarddb;
CREATE DATABASE boarddb;
USE boarddb;

CREATE TABLE board (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL
);

CREATE TABLE coluna (
    id INT AUTO_INCREMENT PRIMARY KEY,
    board_id INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    ordem INT NOT NULL,
    tipo ENUM('INICIAL','PENDENTE','FINAL','CANCELAMENTO') NOT NULL,
    FOREIGN KEY (board_id) REFERENCES board(id)
);

CREATE TABLE card (
    id INT AUTO_INCREMENT PRIMARY KEY,
    coluna_id INT NOT NULL,
    titulo VARCHAR(100) NOT NULL,
    descricao TEXT,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    bloqueado BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (coluna_id) REFERENCES coluna(id)
);

CREATE TABLE movimentacao (
    id INT AUTO_INCREMENT PRIMARY KEY,
    card_id INT NOT NULL,
    coluna_origem_id INT,
    coluna_destino_id INT,
    data_entrada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    data_saida TIMESTAMP NULL,
    FOREIGN KEY (card_id) REFERENCES card(id)
);

CREATE TABLE bloqueio_evento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    card_id INT NOT NULL,
    tipo ENUM('BLOQUEIO','DESBLOQUEIO') NOT NULL,
    motivo TEXT,
    data_evento TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (card_id) REFERENCES card(id)
);

-- Seed Board
INSERT INTO board (nome) VALUES ('Meu Board Exemplo');

SET @boardId = LAST_INSERT_ID();

-- Seed Colunas
INSERT INTO coluna (board_id, nome, ordem, tipo) VALUES
(@boardId, 'A Fazer', 1, 'INICIAL'),
(@boardId, 'Em Progresso', 2, 'PENDENTE'),
(@boardId, 'Concluído', 3, 'FINAL'),
(@boardId, 'Cancelado', 4, 'CANCELAMENTO');

-- Recuperar IDs das colunas
SET @colunaInicial = (SELECT id FROM coluna WHERE board_id=@boardId AND tipo='INICIAL');
SET @colunaPendente = (SELECT id FROM coluna WHERE board_id=@boardId AND tipo='PENDENTE');

-- Seed Cards
INSERT INTO card (coluna_id, titulo, descricao) VALUES
(@colunaInicial, 'Implementar login', 'Criar autenticação com usuário e senha'),
(@colunaInicial, 'Criar tela inicial', 'Desenvolver interface principal do app'),
(@colunaPendente, 'Modelar banco de dados', 'Definir tabelas, relacionamentos e constraints');