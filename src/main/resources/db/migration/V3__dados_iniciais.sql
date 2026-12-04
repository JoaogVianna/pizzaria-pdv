INSERT INTO tamanho (nome, fatias, max_sabores, preco_base_montagem) VALUES
    ('Broto',    4, 1, 22.00),
    ('Media',    6, 2, 34.00),
    ('Grande',   8, 3, 42.00),
    ('Gigante', 12, 4, 55.00);

INSERT INTO borda (nome, preco_adicional) VALUES
    ('Sem borda',  0.00),
    ('Catupiry',   8.00),
    ('Cheddar',    8.00),
    ('Chocolate', 10.00);

INSERT INTO ingrediente (nome, preco_extra) VALUES
    ('Molho de tomate', 0.00),
    ('Mussarela',       6.00),
    ('Calabresa',       5.00),
    ('Presunto',        5.00),
    ('Frango desfiado', 6.00),
    ('Catupiry',        5.00),
    ('Bacon',           6.00),
    ('Cebola',          2.00),
    ('Tomate',          2.00),
    ('Azeitona',        2.00),
    ('Milho',           2.00),
    ('Oregano',         0.00),
    ('Manjericao',      2.00),
    ('Parmesao',        5.00),
    ('Chocolate',       6.00),
    ('Morango',         6.00),
    ('Banana',          3.00),
    ('Canela',          1.00);

INSERT INTO sabor (nome, categoria) VALUES
    ('Mussarela',             'TRADICIONAL'),
    ('Calabresa',             'TRADICIONAL'),
    ('Portuguesa',            'TRADICIONAL'),
    ('Frango com Catupiry',   'ESPECIAL'),
    ('Bacon',                 'ESPECIAL'),
    ('Margherita',            'ESPECIAL'),
    ('Chocolate com Morango', 'DOCE'),
    ('Banana com Canela',     'DOCE');

INSERT INTO sabor_ingrediente (sabor_id, ingrediente_id)
SELECT s.id, i.id
FROM (VALUES
    ('Mussarela',             'Molho de tomate'),
    ('Mussarela',             'Mussarela'),
    ('Mussarela',             'Oregano'),
    ('Calabresa',             'Molho de tomate'),
    ('Calabresa',             'Mussarela'),
    ('Calabresa',             'Calabresa'),
    ('Calabresa',             'Cebola'),
    ('Portuguesa',            'Molho de tomate'),
    ('Portuguesa',            'Mussarela'),
    ('Portuguesa',            'Presunto'),
    ('Portuguesa',            'Cebola'),
    ('Portuguesa',            'Azeitona'),
    ('Frango com Catupiry',   'Molho de tomate'),
    ('Frango com Catupiry',   'Mussarela'),
    ('Frango com Catupiry',   'Frango desfiado'),
    ('Frango com Catupiry',   'Catupiry'),
    ('Frango com Catupiry',   'Milho'),
    ('Bacon',                 'Molho de tomate'),
    ('Bacon',                 'Mussarela'),
    ('Bacon',                 'Bacon'),
    ('Bacon',                 'Cebola'),
    ('Margherita',            'Molho de tomate'),
    ('Margherita',            'Mussarela'),
    ('Margherita',            'Tomate'),
    ('Margherita',            'Manjericao'),
    ('Margherita',            'Parmesao'),
    ('Chocolate com Morango', 'Chocolate'),
    ('Chocolate com Morango', 'Morango'),
    ('Banana com Canela',     'Banana'),
    ('Banana com Canela',     'Canela')
) AS v (sabor, ingrediente)
JOIN sabor s ON s.nome = v.sabor
JOIN ingrediente i ON i.nome = v.ingrediente;

INSERT INTO preco_sabor (tamanho_id, categoria, preco)
SELECT t.id, p.categoria, p.preco
FROM (VALUES
    ('Broto',   'TRADICIONAL', 28.00), ('Broto',   'ESPECIAL', 32.00), ('Broto',   'DOCE', 30.00),
    ('Media',   'TRADICIONAL', 42.00), ('Media',   'ESPECIAL', 48.00), ('Media',   'DOCE', 45.00),
    ('Grande',  'TRADICIONAL', 52.00), ('Grande',  'ESPECIAL', 60.00), ('Grande',  'DOCE', 56.00),
    ('Gigante', 'TRADICIONAL', 66.00), ('Gigante', 'ESPECIAL', 76.00), ('Gigante', 'DOCE', 70.00)
) AS p (tamanho, categoria, preco)
JOIN tamanho t ON t.nome = p.tamanho;
