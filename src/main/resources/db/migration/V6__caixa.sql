CREATE TABLE caixa (
    id              BIGSERIAL PRIMARY KEY,
    operador        VARCHAR(60) NOT NULL,
    status          VARCHAR(10) NOT NULL CHECK (status IN ('ABERTO', 'FECHADO')),
    valor_inicial   NUMERIC(10, 2) NOT NULL CHECK (valor_inicial >= 0),
    aberto_em       TIMESTAMP NOT NULL DEFAULT now(),
    fechado_em      TIMESTAMP,
    valor_contado   NUMERIC(10, 2) CHECK (valor_contado >= 0),
    valor_esperado  NUMERIC(10, 2),
    diferenca       NUMERIC(10, 2)
);

-- Garante no BANCO que existe no máximo um caixa ABERTO, mesmo se o código falhar
CREATE UNIQUE INDEX uq_caixa_aberto ON caixa (status) WHERE status = 'ABERTO';

CREATE TABLE movimentacao_caixa (
    id          BIGSERIAL PRIMARY KEY,
    caixa_id    BIGINT NOT NULL REFERENCES caixa (id),
    tipo        VARCHAR(12) NOT NULL CHECK (tipo IN ('SANGRIA', 'SUPRIMENTO')),
    valor       NUMERIC(10, 2) NOT NULL CHECK (valor > 0),
    motivo      VARCHAR(120) NOT NULL,
    criado_em   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_movimentacao_caixa ON movimentacao_caixa (caixa_id);

-- Os pagamentos de teste que já existem ficam com caixa_id vazio (NULL)
ALTER TABLE pagamento ADD COLUMN caixa_id BIGINT REFERENCES caixa (id);
CREATE INDEX idx_pagamento_caixa ON pagamento (caixa_id);
