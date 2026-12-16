CREATE TABLE renda_clt (
    id_renda UUID NOT NULL,
    salario_bruto NUMERIC(19, 2) NOT NULL,
    bonus NUMERIC(19, 2) NOT NULL,
    vale_refeicao NUMERIC(19, 2) NOT NULL,
    vale_transporte NUMERIC(19, 2) NOT NULL,
    outra_ajuda_de_custo NUMERIC(19, 2) NOT NULL,
    inss NUMERIC(19, 2) NOT NULL,
    irrf NUMERIC(19, 2) NOT NULL,
    desconto_vale_transporte NUMERIC(19, 2) NOT NULL,
    outros_descontos NUMERIC(19, 2) NOT NULL,
    CONSTRAINT pk_renda_clt PRIMARY KEY (id_renda),
    CONSTRAINT fk_renda_clt_id_renda FOREIGN KEY (id_renda) REFERENCES renda (id_renda) ON DELETE CASCADE
);

CREATE TABLE renda_pj (
    id_renda UUID NOT NULL,
    CONSTRAINT pk_renda_pj PRIMARY KEY (id_renda),
    CONSTRAINT fk_renda_pj_id_renda FOREIGN KEY (id_renda) REFERENCES renda (id_renda) ON DELETE CASCADE
);
