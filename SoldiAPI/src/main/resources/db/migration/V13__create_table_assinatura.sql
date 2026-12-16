CREATE TABLE assinatura (
    id_assinatura UUID NOT NULL,
    id_user UUID NOT NULL,
    id_cartao UUID NOT NULL,
    id_categoria UUID NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    valor NUMERIC(19, 2) NOT NULL,
    dia_cobranca INTEGER NOT NULL,
    proxima_cobranca DATE NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT pk_assinatura PRIMARY KEY (id_assinatura),
    CONSTRAINT fk_assinatura_id_user FOREIGN KEY (id_user) REFERENCES users (id_user),
    CONSTRAINT fk_assinatura_id_cartao FOREIGN KEY (id_cartao) REFERENCES cartao (id_cartao) ON DELETE CASCADE,
    CONSTRAINT fk_assinatura_id_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria)
);

ALTER TABLE item_fatura ADD COLUMN assinatura BOOLEAN NOT NULL DEFAULT FALSE;
