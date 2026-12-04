CREATE TABLE ingrediente (
    id           BIGSERIAL PRIMARY KEY,
    nome         VARCHAR(60) NOT NULL UNIQUE,
    preco_extra  NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (preco_extra >= 0)
);

CREATE TABLE sabor (
    id         BIGSERIAL PRIMARY KEY,
    nome       VARCHAR(60) NOT NULL UNIQUE,
    categoria  VARCHAR(20) NOT NULL
               CHECK (categoria IN ('TRADICIONAL', 'ESPECIAL', 'DOCE'))
);

CREATE TABLE sabor_ingrediente (
    sabor_id        BIGINT NOT NULL REFERENCES sabor (id) ON DELETE CASCADE,
    ingrediente_id  BIGINT NOT NULL REFERENCES ingrediente (id),
    PRIMARY KEY (sabor_id, ingrediente_id)
);

CREATE TABLE preco_sabor (
    id          BIGSERIAL PRIMARY KEY,
    tamanho_id  BIGINT NOT NULL REFERENCES tamanho (id),
    categoria   VARCHAR(20) NOT NULL
                CHECK (categoria IN ('TRADICIONAL', 'ESPECIAL', 'DOCE')),
    preco       NUMERIC(10, 2) NOT NULL CHECK (preco >= 0),
    UNIQUE (tamanho_id, categoria)
);
