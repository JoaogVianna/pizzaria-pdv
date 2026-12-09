ALTER TABLE pedido
    ADD COLUMN cliente_nome     VARCHAR(100),
    ADD COLUMN cliente_telefone VARCHAR(20),
    ADD COLUMN cep              VARCHAR(8),
    ADD COLUMN logradouro       VARCHAR(150),
    ADD COLUMN numero           VARCHAR(20),
    ADD COLUMN complemento      VARCHAR(100),
    ADD COLUMN bairro           VARCHAR(80),
    ADD COLUMN cidade           VARCHAR(80),
    ADD COLUMN uf               VARCHAR(2);
