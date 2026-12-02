CREATE TABLE tamanho (
    id                   BIGSERIAL PRIMARY KEY,
    nome                 VARCHAR(30) NOT NULL UNIQUE,
    fatias               INT NOT NULL CHECK (fatias > 0),
    max_sabores          INT NOT NULL CHECK (max_sabores > 0),
    preco_base_montagem  NUMERIC(10, 2) NOT NULL CHECK (preco_base_montagem >= 0)
);

CREATE TABLE borda (
    id               BIGSERIAL PRIMARY KEY,
    nome             VARCHAR(50) NOT NULL UNIQUE,
    preco_adicional  NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (preco_adicional >= 0)
);
