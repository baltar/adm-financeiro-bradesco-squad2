-- =====================================================================
-- Sistema de Administração Financeira - VERSÃO ENXUTA (MySQL / MariaDB)
-- 6 tabelas + 3 views
-- =====================================================================
DROP DATABASE IF EXISTS financas_lite;
CREATE DATABASE financas_lite CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE financas_lite;

-- ---------------------------------------------------------------------
-- PESSOA 1 - Usuários
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nome         VARCHAR(100) NOT NULL,
    email        VARCHAR(120) NOT NULL UNIQUE,
    senha_hash   VARCHAR(255) NOT NULL,            -- senha criptografada, nunca texto puro
    renda_mensal DECIMAL(10,2) NOT NULL DEFAULT 0,
    criado_em    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- PESSOA 2 - Categorias e transações
-- ---------------------------------------------------------------------
-- O tipo (receita/despesa) fica na categoria; a transação herda dela.
CREATE TABLE categoria (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE,
    tipo ENUM('RECEITA','DESPESA') NOT NULL
) ENGINE=InnoDB;

CREATE TABLE transacao (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id     INT NOT NULL,
    categoria_id   INT NOT NULL,
    valor          DECIMAL(10,2) NOT NULL,         -- sempre positivo
    descricao      VARCHAR(150) NOT NULL,
    data_transacao DATE NOT NULL,
    FOREIGN KEY (usuario_id)   REFERENCES usuario(id)   ON DELETE CASCADE,
    FOREIGN KEY (categoria_id) REFERENCES categoria(id),
    INDEX idx_usuario_data (usuario_id, data_transacao)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- PESSOA 3 - Orçamentos e metas
-- ---------------------------------------------------------------------
-- Uma linha = limite de uma categoria em um mês
CREATE TABLE orcamento (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id   INT NOT NULL,
    categoria_id INT NOT NULL,
    ano          SMALLINT NOT NULL,
    mes          TINYINT NOT NULL,
    limite       DECIMAL(10,2) NOT NULL,
    UNIQUE (usuario_id, categoria_id, ano, mes),
    FOREIGN KEY (usuario_id)   REFERENCES usuario(id)   ON DELETE CASCADE,
    FOREIGN KEY (categoria_id) REFERENCES categoria(id)
) ENGINE=InnoDB;

CREATE TABLE meta_financeira (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id     INT NOT NULL,
    nome           VARCHAR(100) NOT NULL,
    valor_objetivo DECIMAL(10,2) NOT NULL,
    valor_atual    DECIMAL(10,2) NOT NULL DEFAULT 0,   -- o sistema atualiza (PUT /metas/{id})
    prazo          DATE NOT NULL,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- PESSOA 5 - Alertas (insights)
-- ---------------------------------------------------------------------
CREATE TABLE alerta (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    tipo       ENUM('ORCAMENTO','GASTO','ECONOMIA') NOT NULL,
    mensagem   VARCHAR(255) NOT NULL,
    lido       BOOLEAN NOT NULL DEFAULT FALSE,
    criado_em  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
-- VIEWS (PESSOA 4) - relatórios e saúde financeira calculados na hora,
-- sem tabela própria, porque são só somas dos dados que já existem.
-- =====================================================================

-- Relatório mensal: receitas, despesas e saldo
CREATE VIEW vw_relatorio_mensal AS
SELECT t.usuario_id,
       YEAR(t.data_transacao)  AS ano,
       MONTH(t.data_transacao) AS mes,
       SUM(CASE WHEN c.tipo = 'RECEITA' THEN t.valor ELSE 0 END)  AS total_receitas,
       SUM(CASE WHEN c.tipo = 'DESPESA' THEN t.valor ELSE 0 END)  AS total_despesas,
       SUM(CASE WHEN c.tipo = 'RECEITA' THEN t.valor ELSE -t.valor END) AS saldo
FROM transacao t
JOIN categoria c ON c.id = t.categoria_id
GROUP BY t.usuario_id, YEAR(t.data_transacao), MONTH(t.data_transacao);

-- Orçamento x quanto já foi gasto
CREATE VIEW vw_orcamento_utilizado AS
SELECT o.id AS orcamento_id, o.usuario_id, c.nome AS categoria,
       o.ano, o.mes, o.limite,
       COALESCE(SUM(t.valor), 0) AS gasto,
       ROUND(COALESCE(SUM(t.valor), 0) / o.limite * 100, 1) AS percentual_utilizado
FROM orcamento o
JOIN categoria c ON c.id = o.categoria_id
LEFT JOIN transacao t
       ON t.usuario_id   = o.usuario_id
      AND t.categoria_id = o.categoria_id
      AND YEAR(t.data_transacao)  = o.ano
      AND MONTH(t.data_transacao) = o.mes
GROUP BY o.id, o.usuario_id, c.nome, o.ano, o.mes, o.limite;

-- Saúde financeira simples: quanto da receita sobrou no mês
CREATE VIEW vw_saude_financeira AS
SELECT usuario_id, ano, mes, total_receitas, total_despesas, saldo,
       ROUND(saldo / total_receitas * 100, 1) AS taxa_poupanca,
       CASE
         WHEN total_receitas = 0           THEN 'SEM_RECEITA'
         WHEN saldo / total_receitas >= 0.2 THEN 'EXCELENTE'
         WHEN saldo / total_receitas >= 0.1 THEN 'BOA'
         WHEN saldo / total_receitas >= 0   THEN 'ATENCAO'
         ELSE 'CRITICA'
       END AS faixa
FROM vw_relatorio_mensal;

-- =====================================================================
-- DADOS DE EXEMPLO (para testar as views)
-- =====================================================================
INSERT INTO categoria (nome, tipo) VALUES
('Salário','RECEITA'),      -- id 1
('Freelance','RECEITA'),    -- id 2
('Moradia','DESPESA'),      -- id 3
('Alimentação','DESPESA'),  -- id 4
('Transporte','DESPESA'),   -- id 5
('Lazer','DESPESA');        -- id 6

INSERT INTO usuario (nome, email, senha_hash, renda_mensal)
VALUES ('Ana Teste', 'ana@email.com', 'hash_fake', 5000);

INSERT INTO transacao (usuario_id, categoria_id, valor, descricao, data_transacao) VALUES
(1, 1, 5000.00, 'Salário de outubro', '2026-10-05'),
(1, 3, 1500.00, 'Aluguel',            '2026-10-06'),
(1, 4,  450.00, 'Supermercado',       '2026-10-08'),
(1, 5,  200.00, 'Transporte',         '2026-10-09'),
(1, 6,  150.00, 'Cinema',             '2026-10-12');

INSERT INTO orcamento (usuario_id, categoria_id, ano, mes, limite)
VALUES (1, 4, 2026, 10, 500.00);

INSERT INTO meta_financeira (usuario_id, nome, valor_objetivo, valor_atual, prazo)
VALUES (1, 'Reserva de emergência', 3000.00, 500.00, '2027-06-30');