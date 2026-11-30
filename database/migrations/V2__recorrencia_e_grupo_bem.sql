-- Migração incremental segura: não apaga nem recria tabelas ou dados existentes.
-- Execute uma única vez no banco já existente antes de publicar a versão com recorrência.
ALTER TABLE transacao
    ADD COLUMN periodicidade_recorrencia ENUM('SEMANAL', 'MENSAL', 'ANUAL') NULL
    AFTER recorrente;

ALTER TABLE categoria
    MODIFY COLUMN grupo ENUM('NECESSIDADE', 'DESEJO', 'INVESTIMENTO', 'BEM') NULL;
