
-- =====================================================================
-- Finanças Lite - banco de dados (MySQL / MariaDB)
-- 8 tabelas + 4 views
-- =====================================================================
DROP DATABASE IF EXISTS financas_lite;
CREATE DATABASE financas_lite CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE financas_lite;

-- ---------------------------------------------------------------------
-- Usuários
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id                    INT AUTO_INCREMENT PRIMARY KEY,
    nome                  VARCHAR(100) NOT NULL,
    email                 VARCHAR(120) NOT NULL UNIQUE,
    senha_hash            VARCHAR(255) NOT NULL,
    renda_mensal          DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    receitas_recorrentes  DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    receitas_variaveis    DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    criado_em             DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Categorias, sugestão por estabelecimento e transações
-- ---------------------------------------------------------------------
-- grupo: base da regra 50/30/20 (necessidades, desejos, investimentos)
CREATE TABLE categoria (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    nome  VARCHAR(50) NOT NULL UNIQUE,
    tipo  ENUM('RECEITA','DESPESA') NOT NULL,
    grupo ENUM('NECESSIDADE','DESEJO','INVESTIMENTO') NULL
) ENGINE=InnoDB;

-- Palavra-chave (sem acento, minúscula) -> categoria sugerida
CREATE TABLE estabelecimento_categoria (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    palavra_chave VARCHAR(80) NOT NULL UNIQUE,
    categoria_id  INT NOT NULL,
    FOREIGN KEY (categoria_id) REFERENCES categoria(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE transacao (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id      INT NOT NULL,
    categoria_id    INT NULL,                          -- opcional (a regra da despesa fica na API)
    tipo            ENUM('RECEITA','DESPESA') NOT NULL,
    valor           DECIMAL(10,2) NOT NULL,            -- sempre positivo
    descricao       VARCHAR(150) NOT NULL,
    data_transacao  DATE NOT NULL,
    estabelecimento VARCHAR(100) NULL,
    recorrente      BOOLEAN NOT NULL DEFAULT FALSE,
    excluida_em     DATETIME NULL,                     -- exclusão lógica (preserva o histórico)
    FOREIGN KEY (usuario_id)   REFERENCES usuario(id)   ON DELETE CASCADE,
    FOREIGN KEY (categoria_id) REFERENCES categoria(id),
    INDEX idx_usuario_data      (usuario_id, data_transacao),
    INDEX idx_usuario_tipo_data (usuario_id, tipo, data_transacao)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Orçamentos e metas
-- ---------------------------------------------------------------------
CREATE TABLE orcamento (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id   INT NOT NULL,
    categoria_id INT NOT NULL,
    ano          SMALLINT NOT NULL,
    mes          TINYINT NOT NULL,
    limite       DECIMAL(10,2) NOT NULL,
    UNIQUE (usuario_id, categoria_id, ano, mes),
    FOREIGN KEY (usuario_id)   REFERENCES usuario(id) ON DELETE CASCADE,
    FOREIGN KEY (categoria_id) REFERENCES categoria(id)
) ENGINE=InnoDB;

CREATE TABLE meta_financeira (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id     INT NOT NULL,
    nome           VARCHAR(100) NOT NULL,
    valor_objetivo DECIMAL(10,2) NOT NULL,
    valor_atual    DECIMAL(10,2) NOT NULL DEFAULT 0,
    prazo          DATE NOT NULL,
    criado_em      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,   -- base do "tempo estimado"
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Alertas e histórico de relatórios
-- ---------------------------------------------------------------------
-- referencia: chave que evita alerta repetido (ex.: ORCAMENTO:1:RISCO)
CREATE TABLE alerta (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    tipo       ENUM('ORCAMENTO','GASTO','ECONOMIA','RENDA','RESERVA') NOT NULL,
    mensagem   VARCHAR(255) NOT NULL,
    referencia VARCHAR(120) NULL,
    lido       BOOLEAN NOT NULL DEFAULT FALSE,
    criado_em  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE,
    INDEX idx_alerta_referencia (usuario_id, tipo, referencia)
) ENGINE=InnoDB;

-- Cada linha é um relatório gerado (histórico, RN009). O saldo é gravado pela API.
CREATE TABLE relatorio_mensal (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id     INT NOT NULL,
    ano            SMALLINT NOT NULL,
    mes            TINYINT NOT NULL,
    total_receitas DECIMAL(12,2) NOT NULL,
    total_despesas DECIMAL(12,2) NOT NULL,
    saldo          DECIMAL(12,2) NOT NULL,
    gerado_em      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE,
    INDEX idx_relatorio_periodo (usuario_id, ano, mes)
) ENGINE=InnoDB;

-- =====================================================================
-- VIEWS (leitura; ignoram transações excluídas)
-- =====================================================================
CREATE VIEW vw_relatorio_mensal AS
SELECT t.usuario_id,
       YEAR(t.data_transacao)  AS ano,
       MONTH(t.data_transacao) AS mes,
       SUM(CASE WHEN t.tipo = 'RECEITA' THEN t.valor ELSE 0 END)        AS total_receitas,
       SUM(CASE WHEN t.tipo = 'DESPESA' THEN t.valor ELSE 0 END)        AS total_despesas,
       SUM(CASE WHEN t.tipo = 'RECEITA' THEN t.valor ELSE -t.valor END) AS saldo
FROM transacao t
WHERE t.excluida_em IS NULL
GROUP BY t.usuario_id, YEAR(t.data_transacao), MONTH(t.data_transacao);

-- O filtro por intervalo de datas permite usar o índice (usuario_id, tipo, data)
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
      AND t.tipo = 'DESPESA'
      AND t.excluida_em IS NULL
      AND t.data_transacao >= STR_TO_DATE(CONCAT(o.ano, '-', o.mes, '-01'), '%Y-%m-%d')
      AND t.data_transacao <  DATE_ADD(STR_TO_DATE(CONCAT(o.ano, '-', o.mes, '-01'), '%Y-%m-%d'), INTERVAL 1 MONTH)
GROUP BY o.id, o.usuario_id, c.nome, o.ano, o.mes, o.limite;

CREATE VIEW vw_saude_financeira AS
SELECT usuario_id, ano, mes, total_receitas, total_despesas, saldo,
       ROUND(saldo / total_receitas * 100, 1) AS taxa_poupanca,
       CASE
         WHEN total_receitas = 0            THEN 'SEM_RECEITA'
         WHEN saldo / total_receitas >= 0.2 THEN 'EXCELENTE'
         WHEN saldo / total_receitas >= 0.1 THEN 'BOA'
         WHEN saldo / total_receitas >= 0   THEN 'ATENCAO'
         ELSE 'CRITICA'
       END AS faixa
FROM vw_relatorio_mensal;

-- Gasto por categoria em cada mês (base da distribuição e do ranking)
CREATE VIEW vw_gasto_categoria_mes AS
SELECT t.usuario_id,
       YEAR(t.data_transacao)  AS ano,
       MONTH(t.data_transacao) AS mes,
       t.categoria_id,
       COALESCE(c.nome, 'Sem categoria') AS categoria,
       SUM(t.valor) AS total
FROM transacao t
LEFT JOIN categoria c ON c.id = t.categoria_id
WHERE t.tipo = 'DESPESA' AND t.excluida_em IS NULL
GROUP BY t.usuario_id, YEAR(t.data_transacao), MONTH(t.data_transacao),
         t.categoria_id, COALESCE(c.nome, 'Sem categoria');

-- =====================================================================
-- DADOS INICIAIS
-- =====================================================================
INSERT INTO categoria (nome, tipo, grupo) VALUES
('Salário','RECEITA',NULL),                -- 1
('Freelance','RECEITA',NULL),              -- 2
('Moradia','DESPESA','NECESSIDADE'),       -- 3
('Alimentação','DESPESA','NECESSIDADE'),   -- 4
('Transporte','DESPESA','NECESSIDADE'),    -- 5
('Lazer','DESPESA','DESEJO'),              -- 6
('Saúde','DESPESA','NECESSIDADE'),         -- 7
('Educação','DESPESA','NECESSIDADE'),      -- 8
('Compras','DESPESA','DESEJO'),            -- 9
('Investimentos','DESPESA','INVESTIMENTO'),-- 10
('Assinaturas','DESPESA','DESEJO'),        -- 11
('Impostos','DESPESA','NECESSIDADE'),      -- 12
('Contas e Serviços','DESPESA','NECESSIDADE'), -- 13
('Outros','DESPESA','DESEJO');             -- 14

INSERT INTO estabelecimento_categoria (palavra_chave, categoria_id) VALUES
('mcdonald', 4), ('burger king', 4), ('ifood', 4), ('supermercado', 4), ('padaria', 4),
('shell', 5), ('ipiranga', 5), ('uber', 5), ('posto', 5),
('netflix', 11), ('spotify', 11),
('farmacia', 7), ('drogaria', 7), ('hospital', 7),
('cinema', 6), ('escola', 8), ('faculdade', 8);

-- Os novos campos de receitas recebem 0.00 como valor inicial
INSERT INTO usuario (
    nome,
    email,
    senha_hash,
    renda_mensal,
    receitas_recorrentes,
    receitas_variaveis
)
VALUES (
    'Ana Teste',
    'ana@email.com',
    'hash_fake',
    5000.00,
    0.00,
    0.00
);

INSERT INTO transacao (usuario_id, categoria_id, tipo, valor, descricao, data_transacao, estabelecimento, recorrente) VALUES
(1, 1, 'RECEITA', 5000.00, 'Salário de outubro', '2026-10-05', 'Empresa XYZ',             TRUE),
(1, 3, 'DESPESA', 1500.00, 'Aluguel',            '2026-10-06', NULL,                      TRUE),
(1, 4, 'DESPESA',  450.00, 'Supermercado',       '2026-10-08', 'Supermercado Boa Compra', FALSE),
(1, 5, 'DESPESA',  200.00, 'Transporte',         '2026-10-09', 'Posto Shell',             FALSE),
(1, 6, 'DESPESA',  150.00, 'Cinema',             '2026-10-12', 'Cinemark',                FALSE);

INSERT INTO orcamento (usuario_id, categoria_id, ano, mes, limite)
VALUES (1, 4, 2026, 10, 500.00);

INSERT INTO meta_financeira (usuario_id, nome, valor_objetivo, valor_atual, prazo)
VALUES (1, 'Reserva de emergência', 3000.00, 500.00, '2027-06-30');

INSERT INTO alerta (usuario_id, tipo, mensagem) VALUES
(1, 'ORCAMENTO', 'Você já usou 90% do orçamento de Alimentação em outubro.'),
(1, 'GASTO',     'Moradia representa 30% da sua renda neste mês.'),
(1, 'ECONOMIA',  'Parabéns! Você poupou 54% da sua receita em outubro.');
