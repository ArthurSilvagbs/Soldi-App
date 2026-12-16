CREATE TABLE fatura (
    id_fatura UUID NOT NULL,
    id_user UUID NOT NULL,
    id_cartao UUID NOT NULL,
    data_vencimento DATE NOT NULL,
    paga BOOLEAN NOT NULL,
    data_pagamento DATE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT pk_fatura PRIMARY KEY (id_fatura),
    CONSTRAINT fk_fatura_id_user FOREIGN KEY (id_user) REFERENCES users (id_user),
    CONSTRAINT fk_fatura_id_cartao FOREIGN KEY (id_cartao) REFERENCES cartao (id_cartao),
    CONSTRAINT uk_fatura_cartao_vencimento UNIQUE (id_cartao, data_vencimento)
);

CREATE TABLE item_fatura (
    id_item_fatura UUID NOT NULL,
    id_user UUID NOT NULL,
    id_fatura UUID NOT NULL,
    id_compra UUID NOT NULL,
    id_categoria UUID NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    valor NUMERIC(19, 2) NOT NULL,
    data_compra DATE NOT NULL,
    numero_parcela INTEGER NOT NULL,
    total_parcelas INTEGER NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT pk_item_fatura PRIMARY KEY (id_item_fatura),
    CONSTRAINT fk_item_fatura_id_user FOREIGN KEY (id_user) REFERENCES users (id_user),
    CONSTRAINT fk_item_fatura_id_fatura FOREIGN KEY (id_fatura) REFERENCES fatura (id_fatura),
    CONSTRAINT fk_item_fatura_id_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria)
);
