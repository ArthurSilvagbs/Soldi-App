CREATE TABLE gasto(
    id_gasto UUID NOT NULL,
    id_user UUID NOT NULL,
    id_categoria UUID NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    valor NUMERIC(19, 2) NOT NULL,
    data DATE NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT pk_id_gasto PRIMARY KEY (id_gasto),
    CONSTRAINT fk_gasto_id_user FOREIGN KEY (id_user) REFERENCES users (id_user),
    CONSTRAINT fk_gasto_id_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria)
);