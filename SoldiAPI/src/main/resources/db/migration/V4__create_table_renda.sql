CREATE TABLE renda (
    id_renda UUID NOT NULL,
    id_user UUID NOT NULL,
    nome VARCHAR(50) NOT NULL,
    descricao VARCHAR(255),
    valor_liquido NUMERIC(19, 2) NOT NULL,
    mes_referencia DATE NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT pk_renda PRIMARY KEY (id_renda),
    CONSTRAINT fk_renda_id_user FOREIGN KEY (id_user) REFERENCES users (id_user)
);