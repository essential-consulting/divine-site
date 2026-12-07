-- 1. Perfil de Admin padrão
INSERT INTO usuario (nome, sobrenome, telefone, email, senha, tipo_usuario, ativo, dt_cadastro)
SELECT 'Administrador',
       'Sistema',
       '11999999999',
       'admin@essencial.com',
       '$2a$10$PbHgckmTssMeg0OYv8NrwOcVBcat.iStcWqZ9N7IqrEngPSEHfjiW',
       'ADMIN',
       TRUE,
       CURRENT_DATE()
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM usuario WHERE email = 'admin@essencial.com'
);

-- 2. Locais de estoque padrão (LOJA e BARRACA)
INSERT INTO local_estoque (tipo, rua, bairro)
SELECT 'LOJA', 'Rua Alm. Brasil, 34', 'Mooca'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM local_estoque WHERE tipo = 'LOJA');

INSERT INTO local_estoque (tipo, rua, bairro)
SELECT 'BARRACA', NULL, NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM local_estoque WHERE tipo = 'BARRACA');

-- 3. Produtos: maletas, bolsas, véus, CDs e Bíblias
INSERT INTO produto (nome, preco_venda, categoria, quantidade_estoque, estoque_minimo, tipo_acesso, imagem_url)
SELECT 'Maleta Executiva Couro Sintético', 189.90, 'MALETAS', 25, 5, 'AMBOS', NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'Maleta Executiva Couro Sintético');

INSERT INTO produto (nome, preco_venda, categoria, quantidade_estoque, estoque_minimo, tipo_acesso, imagem_url)
SELECT 'Bolsa Tiracolo Clássica', 129.90, 'BOLSAS', 30, 6, 'AMBOS', NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'Bolsa Tiracolo Clássica');

INSERT INTO produto (nome, preco_venda, categoria, quantidade_estoque, estoque_minimo, tipo_acesso, imagem_url)
SELECT 'Véu Litúrgico Rendado', 54.90, 'VEUS', 45, 10, 'AMBOS', NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'Véu Litúrgico Rendado');

INSERT INTO produto (nome, preco_venda, categoria, quantidade_estoque, estoque_minimo, tipo_acesso, imagem_url)
SELECT 'CD Coletânea Louvor ao Vivo', 34.90, 'CDS', 50, 10, 'AMBOS', NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'CD Coletânea Louvor ao Vivo');

INSERT INTO produto (nome, preco_venda, categoria, quantidade_estoque, estoque_minimo, tipo_acesso, imagem_url)
SELECT 'Bíblia Sagrada Capa Dura Letra Grande', 89.90, 'BIBLIAS', 40, 8, 'AMBOS', NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM produto WHERE nome = 'Bíblia Sagrada Capa Dura Letra Grande');

-- 4. Saldos iniciais em ESTOQUE (LOJA e BARRACA)
INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
SELECT le.id, p.id, 20, 5
FROM local_estoque le
         JOIN produto p ON p.nome = 'Maleta Executiva Couro Sintético'
WHERE le.tipo = 'LOJA'
  AND NOT EXISTS (SELECT 1 FROM estoque e WHERE e.fk_local = le.id AND e.fk_produto = p.id);

INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
SELECT le.id, p.id, 5, 2
FROM local_estoque le
         JOIN produto p ON p.nome = 'Maleta Executiva Couro Sintético'
WHERE le.tipo = 'BARRACA'
  AND NOT EXISTS (SELECT 1 FROM estoque e WHERE e.fk_local = le.id AND e.fk_produto = p.id);

INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
SELECT le.id, p.id, 22, 5
FROM local_estoque le
         JOIN produto p ON p.nome = 'Bolsa Tiracolo Clássica'
WHERE le.tipo = 'LOJA'
  AND NOT EXISTS (SELECT 1 FROM estoque e WHERE e.fk_local = le.id AND e.fk_produto = p.id);

INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
SELECT le.id, p.id, 8, 2
FROM local_estoque le
         JOIN produto p ON p.nome = 'Bolsa Tiracolo Clássica'
WHERE le.tipo = 'BARRACA'
  AND NOT EXISTS (SELECT 1 FROM estoque e WHERE e.fk_local = le.id AND e.fk_produto = p.id);

INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
SELECT le.id, p.id, 30, 8
FROM local_estoque le
         JOIN produto p ON p.nome = 'Véu Litúrgico Rendado'
WHERE le.tipo = 'LOJA'
  AND NOT EXISTS (SELECT 1 FROM estoque e WHERE e.fk_local = le.id AND e.fk_produto = p.id);

INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
SELECT le.id, p.id, 15, 4
FROM local_estoque le
         JOIN produto p ON p.nome = 'Véu Litúrgico Rendado'
WHERE le.tipo = 'BARRACA'
  AND NOT EXISTS (SELECT 1 FROM estoque e WHERE e.fk_local = le.id AND e.fk_produto = p.id);

INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
SELECT le.id, p.id, 35, 8
FROM local_estoque le
         JOIN produto p ON p.nome = 'CD Coletânea Louvor ao Vivo'
WHERE le.tipo = 'LOJA'
  AND NOT EXISTS (SELECT 1 FROM estoque e WHERE e.fk_local = le.id AND e.fk_produto = p.id);

INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
SELECT le.id, p.id, 15, 4
FROM local_estoque le
         JOIN produto p ON p.nome = 'CD Coletânea Louvor ao Vivo'
WHERE le.tipo = 'BARRACA'
  AND NOT EXISTS (SELECT 1 FROM estoque e WHERE e.fk_local = le.id AND e.fk_produto = p.id);

INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
SELECT le.id, p.id, 28, 6
FROM local_estoque le
         JOIN produto p ON p.nome = 'Bíblia Sagrada Capa Dura Letra Grande'
WHERE le.tipo = 'LOJA'
  AND NOT EXISTS (SELECT 1 FROM estoque e WHERE e.fk_local = le.id AND e.fk_produto = p.id);

INSERT INTO estoque (fk_local, fk_produto, quantidade, quantidade_minima)
SELECT le.id, p.id, 12, 3
FROM local_estoque le
         JOIN produto p ON p.nome = 'Bíblia Sagrada Capa Dura Letra Grande'
WHERE le.tipo = 'BARRACA'
  AND NOT EXISTS (SELECT 1 FROM estoque e WHERE e.fk_local = le.id AND e.fk_produto = p.id);

-- 5. Venda 1 (LOJA): 1 Maleta (189.90) + 1 Bíblia (89.90) = 279.80 (PIX)
INSERT INTO venda (valor_total, forma_pagamento, vendido_em, fk_local_estoque, desconto, fk_usuario)
SELECT 279.80,
       'PIX',
       '2026-12-02 10:15:00',
       (SELECT id FROM local_estoque WHERE tipo = 'LOJA' LIMIT 1),
       0.00,
       (SELECT id FROM usuario WHERE email = 'admin@essencial.com' LIMIT 1)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM venda WHERE vendido_em = '2026-12-02 10:15:00' AND valor_total = 279.80
    );

INSERT INTO item_venda (fk_venda, fk_produto, quantidade, preco_venda)
SELECT v.id, p.id, 1, 189.90
FROM venda v
         JOIN produto p ON p.nome = 'Maleta Executiva Couro Sintético'
WHERE v.vendido_em = '2026-12-02 10:15:00' AND v.valor_total = 279.80
  AND NOT EXISTS (SELECT 1 FROM item_venda iv WHERE iv.fk_venda = v.id AND iv.fk_produto = p.id);

INSERT INTO item_venda (fk_venda, fk_produto, quantidade, preco_venda)
SELECT v.id, p.id, 1, 89.90
FROM venda v
         JOIN produto p ON p.nome = 'Bíblia Sagrada Capa Dura Letra Grande'
WHERE v.vendido_em = '2026-12-02 10:15:00' AND v.valor_total = 279.80
  AND NOT EXISTS (SELECT 1 FROM item_venda iv WHERE iv.fk_venda = v.id AND iv.fk_produto = p.id);

INSERT INTO movimentacao (tipo, quantidade, cadastrado_em, fk_produto, fk_usuario, fk_origem, fk_destino, fk_venda)
SELECT 'SAIDA',
       1,
       '2026-12-02 10:15:00',
       p.id,
       (SELECT id FROM usuario WHERE email = 'admin@essencial.com' LIMIT 1),
       (SELECT id FROM local_estoque WHERE tipo = 'LOJA' LIMIT 1),
       NULL,
       v.id
FROM venda v
    JOIN produto p ON p.nome = 'Maleta Executiva Couro Sintético'
WHERE v.vendido_em = '2026-12-02 10:15:00' AND v.valor_total = 279.80
  AND NOT EXISTS (SELECT 1 FROM movimentacao m WHERE m.fk_venda = v.id AND m.fk_produto = p.id);

INSERT INTO movimentacao (tipo, quantidade, cadastrado_em, fk_produto, fk_usuario, fk_origem, fk_destino, fk_venda)
SELECT 'SAIDA',
       1,
       '2026-12-02 10:15:00',
       p.id,
       (SELECT id FROM usuario WHERE email = 'admin@essencial.com' LIMIT 1),
       (SELECT id FROM local_estoque WHERE tipo = 'LOJA' LIMIT 1),
       NULL,
       v.id
FROM venda v
    JOIN produto p ON p.nome = 'Bíblia Sagrada Capa Dura Letra Grande'
WHERE v.vendido_em = '2026-12-02 10:15:00' AND v.valor_total = 279.80
  AND NOT EXISTS (SELECT 1 FROM movimentacao m WHERE m.fk_venda = v.id AND m.fk_produto = p.id);

-- 6. Venda 2 (BARRACA): 2 Véus (2 * 54.90 = 109.80) + 1 CD (34.90) = 144.70 (DINHEIRO)
INSERT INTO venda (valor_total, forma_pagamento, vendido_em, fk_local_estoque, desconto, fk_usuario)
SELECT 144.70,
       'DINHEIRO',
       '2026-12-04 14:40:00',
       (SELECT id FROM local_estoque WHERE tipo = 'BARRACA' LIMIT 1),
       0.00,
       (SELECT id FROM usuario WHERE email = 'admin@essencial.com' LIMIT 1)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM venda WHERE vendido_em = '2026-12-04 14:40:00' AND valor_total = 144.70
    );

INSERT INTO item_venda (fk_venda, fk_produto, quantidade, preco_venda)
SELECT v.id, p.id, 2, 54.90
FROM venda v
         JOIN produto p ON p.nome = 'Véu Litúrgico Rendado'
WHERE v.vendido_em = '2026-12-04 14:40:00' AND v.valor_total = 144.70
  AND NOT EXISTS (SELECT 1 FROM item_venda iv WHERE iv.fk_venda = v.id AND iv.fk_produto = p.id);

INSERT INTO item_venda (fk_venda, fk_produto, quantidade, preco_venda)
SELECT v.id, p.id, 1, 34.90
FROM venda v
         JOIN produto p ON p.nome = 'CD Coletânea Louvor ao Vivo'
WHERE v.vendido_em = '2026-12-04 14:40:00' AND v.valor_total = 144.70
  AND NOT EXISTS (SELECT 1 FROM item_venda iv WHERE iv.fk_venda = v.id AND iv.fk_produto = p.id);

INSERT INTO movimentacao (tipo, quantidade, cadastrado_em, fk_produto, fk_usuario, fk_origem, fk_destino, fk_venda)
SELECT 'SAIDA',
       2,
       '2026-12-04 14:40:00',
       p.id,
       (SELECT id FROM usuario WHERE email = 'admin@essencial.com' LIMIT 1),
       (SELECT id FROM local_estoque WHERE tipo = 'BARRACA' LIMIT 1),
       NULL,
       v.id
FROM venda v
    JOIN produto p ON p.nome = 'Véu Litúrgico Rendado'
WHERE v.vendido_em = '2026-12-04 14:40:00' AND v.valor_total = 144.70
  AND NOT EXISTS (SELECT 1 FROM movimentacao m WHERE m.fk_venda = v.id AND m.fk_produto = p.id);

INSERT INTO movimentacao (tipo, quantidade, cadastrado_em, fk_produto, fk_usuario, fk_origem, fk_destino, fk_venda)
SELECT 'SAIDA',
       1,
       '2026-12-04 14:40:00',
       p.id,
       (SELECT id FROM usuario WHERE email = 'admin@essencial.com' LIMIT 1),
       (SELECT id FROM local_estoque WHERE tipo = 'BARRACA' LIMIT 1),
       NULL,
       v.id
FROM venda v
    JOIN produto p ON p.nome = 'CD Coletânea Louvor ao Vivo'
WHERE v.vendido_em = '2026-12-04 14:40:00' AND v.valor_total = 144.70
  AND NOT EXISTS (SELECT 1 FROM movimentacao m WHERE m.fk_venda = v.id AND m.fk_produto = p.id);

-- 7. Venda 3 (LOJA): 1 Bolsa (129.90) + 2 CDs (2 * 34.90 = 69.80) - 9.70 desconto = 190.00 (CARTAO)
INSERT INTO venda (valor_total, forma_pagamento, vendido_em, fk_local_estoque, desconto, fk_usuario)
SELECT 190.00,
       'CARTAO',
       '2026-12-05 16:20:00',
       (SELECT id FROM local_estoque WHERE tipo = 'LOJA' LIMIT 1),
       9.70,
       (SELECT id FROM usuario WHERE email = 'admin@essencial.com' LIMIT 1)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM venda WHERE vendido_em = '2026-12-05 16:20:00' AND valor_total = 190.00
    );

INSERT INTO item_venda (fk_venda, fk_produto, quantidade, preco_venda)
SELECT v.id, p.id, 1, 129.90
FROM venda v
         JOIN produto p ON p.nome = 'Bolsa Tiracolo Clássica'
WHERE v.vendido_em = '2026-12-05 16:20:00' AND v.valor_total = 190.00
  AND NOT EXISTS (SELECT 1 FROM item_venda iv WHERE iv.fk_venda = v.id AND iv.fk_produto = p.id);

INSERT INTO item_venda (fk_venda, fk_produto, quantidade, preco_venda)
SELECT v.id, p.id, 2, 34.90
FROM venda v
         JOIN produto p ON p.nome = 'CD Coletânea Louvor ao Vivo'
WHERE v.vendido_em = '2026-12-05 16:20:00' AND v.valor_total = 190.00
  AND NOT EXISTS (SELECT 1 FROM item_venda iv WHERE iv.fk_venda = v.id AND iv.fk_produto = p.id);

INSERT INTO movimentacao (tipo, quantidade, cadastrado_em, fk_produto, fk_usuario, fk_origem, fk_destino, fk_venda)
SELECT 'SAIDA',
       1,
       '2026-12-05 16:20:00',
       p.id,
       (SELECT id FROM usuario WHERE email = 'admin@essencial.com' LIMIT 1),
       (SELECT id FROM local_estoque WHERE tipo = 'LOJA' LIMIT 1),
       NULL,
       v.id
FROM venda v
    JOIN produto p ON p.nome = 'Bolsa Tiracolo Clássica'
WHERE v.vendido_em = '2026-12-05 16:20:00' AND v.valor_total = 190.00
  AND NOT EXISTS (SELECT 1 FROM movimentacao m WHERE m.fk_venda = v.id AND m.fk_produto = p.id);

INSERT INTO movimentacao (tipo, quantidade, cadastrado_em, fk_produto, fk_usuario, fk_origem, fk_destino, fk_venda)
SELECT 'SAIDA',
       2,
       '2026-12-05 16:20:00',
       p.id,
       (SELECT id FROM usuario WHERE email = 'admin@essencial.com' LIMIT 1),
       (SELECT id FROM local_estoque WHERE tipo = 'LOJA' LIMIT 1),
       NULL,
       v.id
FROM venda v
    JOIN produto p ON p.nome = 'CD Coletânea Louvor ao Vivo'
WHERE v.vendido_em = '2026-12-05 16:20:00' AND v.valor_total = 190.00
  AND NOT EXISTS (SELECT 1 FROM movimentacao m WHERE m.fk_venda = v.id AND m.fk_produto = p.id);