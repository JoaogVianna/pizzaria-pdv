CREATE TABLE pedido (
    id          BIGSERIAL PRIMARY KEY,
    tipo        VARCHAR(20) NOT NULL
                CHECK (tipo IN ('BALCAO', 'MESA', 'DELIVERY')),
    status      VARCHAR(30) NOT NULL DEFAULT 'ABERTO'
                CHECK (status IN ('ABERTO', 'EM_PREPARO', 'PRONTO',
                                  'SAIU_PARA_ENTREGA', 'ENTREGUE', 'CANCELADO')),
    observacao  VARCHAR(255),
    total       NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (total >= 0),
    criado_em   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_pedido_status ON pedido (status);

CREATE TABLE item_pedido (
    id              BIGSERIAL PRIMARY KEY,
    pedido_id       BIGINT NOT NULL REFERENCES pedido (id) ON DELETE CASCADE,
    modo            VARCHAR(10) NOT NULL CHECK (modo IN ('PRONTA', 'MONTADA')),
    tamanho_id      BIGINT NOT NULL REFERENCES tamanho (id),
    borda_id        BIGINT REFERENCES borda (id),
    quantidade      INT NOT NULL CHECK (quantidade > 0),
    preco_unitario  NUMERIC(10, 2) NOT NULL CHECK (preco_unitario >= 0),
    observacao      VARCHAR(255)
);

CREATE INDEX idx_item_pedido_pedido ON item_pedido (pedido_id);

CREATE TABLE item_pedido_sabor (
    item_pedido_id  BIGINT NOT NULL REFERENCES item_pedido (id) ON DELETE CASCADE,
    sabor_id        BIGINT NOT NULL REFERENCES sabor (id),
    PRIMARY KEY (item_pedido_id, sabor_id)
);

CREATE TABLE item_pedido_ingrediente (
    item_pedido_id  BIGINT NOT NULL REFERENCES item_pedido (id) ON DELETE CASCADE,
    ingrediente_id  BIGINT NOT NULL REFERENCES ingrediente (id),
    PRIMARY KEY (item_pedido_id, ingrediente_id)
);
