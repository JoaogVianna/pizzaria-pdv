CREATE TABLE pagamento (
    id              BIGSERIAL PRIMARY KEY,
    pedido_id       BIGINT NOT NULL REFERENCES pedido (id),
    forma           VARCHAR(20) NOT NULL
                    CHECK (forma IN ('DINHEIRO', 'PIX', 'CARTAO_CREDITO', 'CARTAO_DEBITO')),
    valor           NUMERIC(10, 2) NOT NULL CHECK (valor > 0),
    valor_recebido  NUMERIC(10, 2) CHECK (valor_recebido >= valor),
    troco           NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (troco >= 0),
    pago_em         TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_pagamento_pedido ON pagamento (pedido_id);
