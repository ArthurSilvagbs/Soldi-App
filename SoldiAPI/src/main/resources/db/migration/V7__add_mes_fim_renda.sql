ALTER TABLE renda ADD COLUMN mes_fim DATE;

UPDATE renda SET mes_fim = mes_referencia;
