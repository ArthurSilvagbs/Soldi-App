CREATE TABLE renda_clt_ajuste (
    id_renda UUID NOT NULL,
    mes DATE NOT NULL,
    vale_refeicao NUMERIC(19, 2),
    vale_transporte NUMERIC(19, 2),
    CONSTRAINT pk_renda_clt_ajuste PRIMARY KEY (id_renda, mes),
    CONSTRAINT fk_renda_clt_ajuste_id_renda FOREIGN KEY (id_renda) REFERENCES renda_clt (id_renda) ON DELETE CASCADE
);
