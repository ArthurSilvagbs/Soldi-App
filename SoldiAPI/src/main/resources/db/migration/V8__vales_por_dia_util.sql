ALTER TABLE renda_clt RENAME COLUMN vale_refeicao TO vale_refeicao_dia;

ALTER TABLE renda_clt RENAME COLUMN vale_transporte TO vale_transporte_dia;

UPDATE renda_clt
SET vale_refeicao_dia = ROUND(vale_refeicao_dia / 21, 2),
    vale_transporte_dia = ROUND(vale_transporte_dia / 21, 2);

ALTER TABLE renda_clt DROP COLUMN desconto_vale_transporte;
