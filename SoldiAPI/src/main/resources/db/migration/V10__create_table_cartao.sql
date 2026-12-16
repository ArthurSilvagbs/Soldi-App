CREATE TABLE cartao (
    id_cartao UUID NOT NULL,
    id_user UUID NOT NULL,
    nome VARCHAR(50) NOT NULL,
    limite NUMERIC(19, 2) NOT NULL,
    dia_fechamento INTEGER NOT NULL,
    dia_vencimento INTEGER NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT pk_cartao PRIMARY KEY (id_cartao),
    CONSTRAINT fk_cartao_id_user FOREIGN KEY (id_user) REFERENCES users (id_user)
);
