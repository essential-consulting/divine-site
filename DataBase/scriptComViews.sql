CREATE DATABASE IF NOT EXISTS divine;

USE divine;

CREATE TABLE Evento (
    idEvento INT AUTO_INCREMENT PRIMARY KEY,
    nomeEvento VARCHAR(45),
    dataInicio DATE,
    dataFim DATE,
    descricao VARCHAR(200)
);

CREATE TABLE Produto (
    idProduto INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(45) NOT NULL,
    precoVenda DECIMAL(10,2) NOT NULL,
    categoria VARCHAR(45)
);

CREATE TABLE LocalEstoque (
    idLocalEstoque INT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(45) NOT NULL,
    rua VARCHAR(45),
    bairro VARCHAR(45)
);

CREATE TABLE Usuario (
    idUsuario INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    email VARCHAR(50) NOT NULL UNIQUE,
    dataNascimento DATETIME,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    statusUsuario VARCHAR(25),
    cadastradoEm DATETIME DEFAULT CURRENT_TIMESTAMP,
    fkEndereco INT,
    fkEmpresa INT,
    fkGestor INT,
    CONSTRAINT fk_usuario_gestor
        FOREIGN KEY (fkGestor) REFERENCES Usuario(idUsuario)
);

CREATE TABLE Venda (
    idVenda INT AUTO_INCREMENT PRIMARY KEY,
    valorTotal DECIMAL(10,2) NOT NULL,
    formaPagamento VARCHAR(45) NOT NULL,
    vendidoEm DATETIME DEFAULT CURRENT_TIMESTAMP,
    fkLocalEstoque INT NOT NULL,
    desconto DECIMAL(10,2) DEFAULT 0.00,
    fkUsuario INT NOT NULL,
    CONSTRAINT fk_venda_local
        FOREIGN KEY (fkLocalEstoque) REFERENCES LocalEstoque(idLocalEstoque),
    CONSTRAINT fk_venda_usuario
        FOREIGN KEY (fkUsuario) REFERENCES Usuario(idUsuario)
);

CREATE TABLE itemVenda (
    iditemVenda INT AUTO_INCREMENT PRIMARY KEY,
    fkVenda INT NOT NULL,
    fkProduto INT NOT NULL,
    quantidade INT NOT NULL,
    precoVenda DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_itemvenda_venda
        FOREIGN KEY (fkVenda) REFERENCES Venda(idVenda),
    CONSTRAINT fk_itemvenda_produto
        FOREIGN KEY (fkProduto) REFERENCES Produto(idProduto)
);

CREATE TABLE Estoque (
    fkLocal INT NOT NULL,
    fkProduto INT NOT NULL,
    idEstoque INT AUTO_INCREMENT PRIMARY KEY,
    quantidade INT NOT NULL DEFAULT 0,
    quantidadeMinima INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_estoque_local
        FOREIGN KEY (fkLocal) REFERENCES LocalEstoque(idLocalEstoque),
    CONSTRAINT fk_estoque_produto
        FOREIGN KEY (fkProduto) REFERENCES Produto(idProduto),
    CONSTRAINT uq_estoque_local_produto UNIQUE (fkLocal, fkProduto)
);

CREATE TABLE Movimentacao (
    idMovimentacao INT AUTO_INCREMENT PRIMARY KEY,
    tipo ENUM('SAIDA', 'ENTRADA', 'TRANSFERENCIA') NOT NULL,
    quantidade INT NOT NULL,
    cadastradoEm DATETIME DEFAULT CURRENT_TIMESTAMP,
    fkDestino INT,
    fkUsuario INT NOT NULL,
    Venda_idVenda INT,
    fkProduto INT NOT NULL,
    fkOrigem INT,
    CONSTRAINT fk_movimentacao_destino
        FOREIGN KEY (fkDestino) REFERENCES LocalEstoque(idLocalEstoque),
    CONSTRAINT fk_movimentacao_usuario
        FOREIGN KEY (fkUsuario) REFERENCES Usuario(idUsuario),
    CONSTRAINT fk_movimentacao_venda
        FOREIGN KEY (Venda_idVenda) REFERENCES Venda(idVenda),
    CONSTRAINT fk_movimentacao_produto
        FOREIGN KEY (fkProduto) REFERENCES Produto(idProduto),
    CONSTRAINT fk_movimentacao_origem
        FOREIGN KEY (fkOrigem) REFERENCES LocalEstoque(idLocalEstoque)
);

-- =========================================================
-- DADOS FICTÍCIOS PARA TESTE
-- =========================================================

INSERT INTO LocalEstoque (idLocalEstoque, tipo, rua, bairro) VALUES
(1, 'LOJA', 'Rua da Mooca, 100', 'Mooca'),
(2, 'BARRACA', 'Rua da Mooca, 200', 'Mooca'),
(3, 'DEPOSITO', 'Rua dos Trilhos, 50', 'Mooca');

INSERT INTO Produto (idProduto, nome, precoVenda, categoria) VALUES
(1, 'Violao Acustico', 850.00, 'Instrumentos'),
(2, 'Encordoamento', 35.00, 'Acessorios'),
(3, 'Palheta', 5.00, 'Acessorios'),
(4, 'Cabo P10', 45.00, 'Acessorios');


INSERT INTO Usuario
(idUsuario, nome, email, dataNascimento, cpf, senha, statusUsuario, cadastradoEm, fkEndereco, fkEmpresa, fkGestor)
VALUES
(1, 'Mariana Costa', 'mariana@taskflow.com', '1985-04-12 00:00:00',
 '12345678901', 'HASH_SENHA_GESTOR', 'ATIVO', NOW(), NULL, NULL, NULL),
(2, 'Carlos Mendes', 'carlos@taskflow.com', '1998-08-20 00:00:00',
 '23456789012', 'HASH_SENHA_FUNCIONARIO', 'ATIVO', NOW(), NULL, NULL, 1),
(3, 'Ana Souza', 'ana@taskflow.com', '2001-02-15 00:00:00',
 '34567890123', 'HASH_SENHA_FUNCIONARIO', 'ATIVO', NOW(), NULL, NULL, 1);

INSERT INTO Estoque
(idEstoque, fkLocal, fkProduto, quantidade, quantidadeMinima)
VALUES
(1, 1, 1, 5, 2),
(2, 1, 2, 30, 10),
(3, 1, 3, 100, 25),
(4, 1, 4, 12, 5),
(5, 2, 2, 8, 5),
(6, 2, 3, 40, 15),
(7, 3, 1, 10, 3),
(8, 3, 4, 20, 5);

INSERT INTO Venda
(idVenda, valorTotal, formaPagamento, vendidoEm, fkLocalEstoque, desconto, fkUsuario)
VALUES
(1, 920.00, 'PIX', '2026-11-20 10:30:00', 1, 0.00, 2),
(2, 70.00, 'DINHEIRO', '2026-11-21 14:15:00', 2, 5.00, 3);

INSERT INTO itemVenda
(iditemVenda, fkVenda, fkProduto, quantidade, precoVenda)
VALUES
(1, 1, 1, 1, 850.00),
(2, 1, 2, 2, 35.00),
(3, 2, 2, 2, 35.00);

INSERT INTO Movimentacao
(idMovimentacao, tipo, quantidade, cadastradoEm, fkDestino, fkUsuario, Venda_idVenda, fkProduto, fkOrigem)
VALUES
(1, 'ENTRADA', 10, '2026-11-18 09:00:00', 1, 2, NULL, 1, NULL),
(2, 'TRANSFERENCIA', 5, '2026-11-19 11:30:00', 2, 2, NULL, 2, 1),
(3, 'SAIDA', 2, '2026-11-20 10:30:00', NULL, 2, 1, 2, 1),
(4, 'SAIDA', 2, '2026-11-21 14:15:00', NULL, 3, 2, 2, 2);

INSERT INTO Evento (idEvento, nomeEvento, dataInicio, dataFim, descricao) VALUES
(1, 'Feira de Musica', '2026-12-05', '2026-12-07',
 'Evento de demonstracao e venda de instrumentos musicais.'),
(2, 'Promocao de Acessorios', '2026-12-10', '2026-12-15',
 'Campanha de descontos em acessorios selecionados.');

-- Consultas para conferir os registros inseridos
SELECT * FROM Evento;
SELECT * FROM Produto;
SELECT * FROM LocalEstoque;
SELECT * FROM Usuario;
SELECT * FROM Venda;
SELECT * FROM itemVenda;
SELECT * FROM Estoque;
SELECT * FROM Movimentacao;


USE divine;

CREATE OR REPLACE VIEW vw_met001_total_produtos AS
SELECT
    COUNT(idProduto) AS totalProdutos
FROM Produto;

select * from vw_met001_total_produtos;

CREATE OR REPLACE VIEW vw_met002_quantidade_estoque AS
SELECT
    COALESCE(SUM(quantidade), 0) AS unidadesEmEstoque
FROM Estoque;



CREATE OR REPLACE VIEW vw_met003_estoque_por_local AS
SELECT
    e.idEstoque,
    l.idLocalEstoque,
    l.tipo AS tipoLocal,
    l.rua,
    l.bairro,
    p.idProduto,
    p.nome AS nomeProduto,
    p.categoria,
    e.quantidade,
    e.quantidadeMinima
FROM Estoque e
INNER JOIN LocalEstoque l
    ON e.fkLocal = l.idLocalEstoque
INNER JOIN Produto p
    ON e.fkProduto = p.idProduto;




CREATE OR REPLACE VIEW vw_met004_entradas_estoque AS
SELECT
    m.idMovimentacao,
    m.cadastradoEm,
    m.quantidade,
    p.idProduto,
    p.nome AS nomeProduto,
    p.categoria,
    destino.idLocalEstoque AS idLocalDestino,
    destino.tipo AS tipoLocalDestino,
    u.idUsuario,
    u.nome AS nomeResponsavel
FROM Movimentacao m
INNER JOIN Produto p
    ON m.fkProduto = p.idProduto
INNER JOIN Usuario u
    ON m.fkUsuario = u.idUsuario
LEFT JOIN LocalEstoque destino
    ON m.fkDestino = destino.idLocalEstoque
WHERE m.tipo = 'ENTRADA';




CREATE OR REPLACE VIEW vw_met005_saidas_estoque AS
SELECT
    m.idMovimentacao,
    m.cadastradoEm,
    m.quantidade,
    p.idProduto,
    p.nome AS nomeProduto,
    p.categoria,
    origem.idLocalEstoque AS idLocalOrigem,
    origem.tipo AS tipoLocalOrigem,
    u.idUsuario,
    u.nome AS nomeResponsavel,
    m.Venda_idVenda AS idVenda
FROM Movimentacao m
INNER JOIN Produto p
    ON m.fkProduto = p.idProduto
INNER JOIN Usuario u
    ON m.fkUsuario = u.idUsuario
LEFT JOIN LocalEstoque origem
    ON m.fkOrigem = origem.idLocalEstoque
WHERE m.tipo = 'SAIDA';




CREATE OR REPLACE VIEW vw_met006_transferencias AS
SELECT
    m.idMovimentacao,
    m.cadastradoEm,
    m.quantidade,
    p.idProduto,
    p.nome AS nomeProduto,
    origem.idLocalEstoque AS idLocalOrigem,
    origem.tipo AS tipoLocalOrigem,
    destino.idLocalEstoque AS idLocalDestino,
    destino.tipo AS tipoLocalDestino,
    u.idUsuario,
    u.nome AS nomeResponsavel
FROM Movimentacao m
INNER JOIN Produto p
    ON m.fkProduto = p.idProduto
INNER JOIN Usuario u
    ON m.fkUsuario = u.idUsuario
LEFT JOIN LocalEstoque origem
    ON m.fkOrigem = origem.idLocalEstoque
LEFT JOIN LocalEstoque destino
    ON m.fkDestino = destino.idLocalEstoque
WHERE m.tipo = 'TRANSFERENCIA';



CREATE OR REPLACE VIEW vw_met007_movimentacoes AS
SELECT
    m.idMovimentacao,
    m.tipo,
    m.quantidade,
    m.cadastradoEm,
    p.idProduto,
    p.nome AS nomeProduto,
    p.categoria,
    u.idUsuario,
    u.nome AS nomeResponsavel,
    origem.idLocalEstoque AS idLocalOrigem,
    origem.tipo AS tipoLocalOrigem,
    destino.idLocalEstoque AS idLocalDestino,
    destino.tipo AS tipoLocalDestino,
    m.Venda_idVenda AS idVenda
FROM Movimentacao m
INNER JOIN Produto p
    ON m.fkProduto = p.idProduto
INNER JOIN Usuario u
    ON m.fkUsuario = u.idUsuario
LEFT JOIN LocalEstoque origem
    ON m.fkOrigem = origem.idLocalEstoque
LEFT JOIN LocalEstoque destino
    ON m.fkDestino = destino.idLocalEstoque;




CREATE OR REPLACE VIEW vw_met008_quantidade_vendas AS
SELECT
    v.idVenda,
    v.vendidoEm,
    v.valorTotal,
    v.formaPagamento,
    v.desconto,
    l.idLocalEstoque,
    l.tipo AS tipoLocal,
    u.idUsuario,
    u.nome AS nomeVendedor
FROM Venda v
INNER JOIN LocalEstoque l
    ON v.fkLocalEstoque = l.idLocalEstoque
INNER JOIN Usuario u
    ON v.fkUsuario = u.idUsuario;




CREATE OR REPLACE VIEW vw_met009_faturamento AS
SELECT
    v.idVenda,
    v.vendidoEm,
    v.valorTotal,
    v.desconto,
    v.formaPagamento,
    l.idLocalEstoque,
    l.tipo AS tipoLocal
FROM Venda v
INNER JOIN LocalEstoque l
    ON v.fkLocalEstoque = l.idLocalEstoque;




CREATE OR REPLACE VIEW vw_met010_unidades_vendidas AS
SELECT
    v.idVenda,
    v.vendidoEm,
    l.idLocalEstoque,
    l.tipo AS tipoLocal,
    iv.iditemVenda,
    p.idProduto,
    p.nome AS nomeProduto,
    p.categoria,
    iv.quantidade,
    iv.precoVenda
FROM itemVenda iv
INNER JOIN Venda v
    ON iv.fkVenda = v.idVenda
INNER JOIN Produto p
    ON iv.fkProduto = p.idProduto
INNER JOIN LocalEstoque l
    ON v.fkLocalEstoque = l.idLocalEstoque;




CREATE OR REPLACE VIEW vw_met011_ticket_medio AS
SELECT
    v.idVenda,
    v.vendidoEm,
    v.valorTotal,
    v.formaPagamento,
    l.idLocalEstoque,
    l.tipo AS tipoLocal
FROM Venda v
INNER JOIN LocalEstoque l
    ON v.fkLocalEstoque = l.idLocalEstoque;




CREATE OR REPLACE VIEW vw_met012_vendas_por_local AS
SELECT
    v.idVenda,
    v.vendidoEm,
    v.valorTotal,
    v.desconto,
    l.idLocalEstoque,
    l.tipo AS tipoLocal,
    l.rua,
    l.bairro
FROM Venda v
INNER JOIN LocalEstoque l
    ON v.fkLocalEstoque = l.idLocalEstoque;




CREATE OR REPLACE VIEW vw_met013_vendas_por_categoria AS
SELECT
    v.idVenda,
    v.vendidoEm,
    l.idLocalEstoque,
    l.tipo AS tipoLocal,
    p.idProduto,
    p.nome AS nomeProduto,
    p.categoria,
    iv.quantidade,
    iv.precoVenda AS precoUnitario,
    (iv.quantidade * iv.precoVenda) AS valorItem
FROM itemVenda iv
INNER JOIN Venda v
    ON iv.fkVenda = v.idVenda
INNER JOIN Produto p
    ON iv.fkProduto = p.idProduto
INNER JOIN LocalEstoque l
    ON v.fkLocalEstoque = l.idLocalEstoque;



CREATE OR REPLACE VIEW vw_met014_estoque_baixo AS
SELECT
    e.idEstoque,
    p.idProduto,
    p.nome AS nomeProduto,
    p.categoria,
    l.idLocalEstoque,
    l.tipo AS tipoLocal,
    e.quantidade,
    e.quantidadeMinima
FROM Estoque e
INNER JOIN Produto p
    ON e.fkProduto = p.idProduto
INNER JOIN LocalEstoque l
    ON e.fkLocal = l.idLocalEstoque
WHERE e.quantidade <= e.quantidadeMinima;


CREATE OR REPLACE VIEW vw_met015_percentual_estoque_baixo AS
SELECT
    e.idEstoque,
    e.fkProduto AS idProduto,
    p.nome AS nomeProduto,
    p.categoria,
    e.fkLocal AS idLocalEstoque,
    l.tipo AS tipoLocal,
    e.quantidade,
    e.quantidadeMinima,
    CASE
        WHEN e.quantidade <= e.quantidadeMinima THEN 1
        ELSE 0
    END AS estoqueBaixo
FROM Estoque e
INNER JOIN Produto p
    ON e.fkProduto = p.idProduto
INNER JOIN LocalEstoque l
    ON e.fkLocal = l.idLocalEstoque;

CREATE OR REPLACE VIEW vw_met016_produtos_mais_vendidos AS
SELECT
    v.idVenda,
    v.vendidoEm,
    l.idLocalEstoque,
    l.tipo AS tipoLocal,
    p.idProduto,
    p.nome AS nomeProduto,
    p.categoria,
    iv.quantidade,
    iv.precoVenda,
    (iv.quantidade * iv.precoVenda) AS valorVendido
FROM itemVenda iv
INNER JOIN Venda v
    ON iv.fkVenda = v.idVenda
INNER JOIN Produto p
    ON iv.fkProduto = p.idProduto
INNER JOIN LocalEstoque l
    ON v.fkLocalEstoque = l.idLocalEstoque;

CREATE OR REPLACE VIEW vw_met017_produtos_sem_vendas AS
SELECT
    p.idProduto,
    p.nome AS nomeProduto,
    p.categoria,
    p.precoVenda
FROM Produto p
WHERE NOT EXISTS (
    SELECT 1
    FROM itemVenda iv
    INNER JOIN Venda v
        ON iv.fkVenda = v.idVenda
    WHERE iv.fkProduto = p.idProduto
);


CREATE OR REPLACE VIEW vw_met018_estimativa_reposicao AS
SELECT
    e.idEstoque,
    l.idLocalEstoque,
    l.tipo AS tipoLocal,
    p.idProduto,
    p.nome AS nomeProduto,
    e.quantidade AS estoqueAtual,
    COALESCE(vendas.unidadesVendidas30Dias, 0)
        AS unidadesVendidas30Dias,
    ROUND(
        COALESCE(vendas.unidadesVendidas30Dias, 0) / 30,
        2
    ) AS mediaDiaria,
    COALESCE(vendas.unidadesVendidas30Dias, 0)
        AS demandaProjetada30Dias,
    GREATEST(
        COALESCE(vendas.unidadesVendidas30Dias, 0)
        - e.quantidade,
        0
    ) AS quantidadeSugeridaReposicao
FROM Estoque e
INNER JOIN LocalEstoque l
    ON e.fkLocal = l.idLocalEstoque
INNER JOIN Produto p
    ON e.fkProduto = p.idProduto
LEFT JOIN (
    SELECT
        v.fkLocalEstoque AS idLocalEstoque,
        iv.fkProduto AS idProduto,
        SUM(iv.quantidade) AS unidadesVendidas30Dias
    FROM Venda v
    INNER JOIN itemVenda iv
        ON v.idVenda = iv.fkVenda
    WHERE v.vendidoEm >= CURRENT_DATE - INTERVAL 30 DAY
      AND v.vendidoEm < CURRENT_DATE + INTERVAL 1 DAY
    GROUP BY
        v.fkLocalEstoque,
        iv.fkProduto
) vendas
    ON vendas.idLocalEstoque = e.fkLocal
   AND vendas.idProduto = e.fkProduto;

CREATE OR REPLACE VIEW vw_met019_eventos AS
SELECT
    e.idEvento,
    e.nomeEvento,
    e.dataInicio,
    e.dataFim,
    e.descricao
FROM Evento e;
