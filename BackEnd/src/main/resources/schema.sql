CREATE TABLE IF NOT EXISTS usuario (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       nome VARCHAR(255) NOT NULL,
    sobrenome VARCHAR(255) NOT NULL,
    telefone VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL,
    dt_cadastro DATE NOT NULL,
    tipo_usuario VARCHAR(255),
    tipo_acesso VARCHAR(20) NOT NULL DEFAULT 'AMBOS',
    cargo VARCHAR(120)
    );

CREATE TABLE IF NOT EXISTS produto (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       nome VARCHAR(255) NOT NULL,
    preco_venda DOUBLE NOT NULL,
    categoria VARCHAR(255) NOT NULL,
    quantidade_estoque INT NOT NULL DEFAULT 0,
    estoque_minimo INT NOT NULL DEFAULT 0,
    tipo_acesso VARCHAR(20) NOT NULL DEFAULT 'AMBOS',
    imagem_url VARCHAR(1000)
    );

CREATE TABLE IF NOT EXISTS local_estoque (
                                             id INT AUTO_INCREMENT PRIMARY KEY,
                                             tipo VARCHAR(45) NOT NULL,
    rua VARCHAR(45),
    bairro VARCHAR(45)
    );

CREATE TABLE IF NOT EXISTS estoque (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       fk_local INT NOT NULL,
                                       fk_produto INT NOT NULL,
                                       quantidade INT DEFAULT 0 NOT NULL,
                                       quantidade_minima INT DEFAULT 0 NOT NULL,
                                       CONSTRAINT fk_estoque_local FOREIGN KEY (fk_local) REFERENCES local_estoque(id),
    CONSTRAINT fk_estoque_produto FOREIGN KEY (fk_produto) REFERENCES produto(id),
    CONSTRAINT uq_estoque_local_produto UNIQUE (fk_local, fk_produto)
    );

CREATE TABLE IF NOT EXISTS barraca (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       nome VARCHAR(120) NOT NULL,
    responsavel VARCHAR(120) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ATIVA',
    observacao VARCHAR(255)
    );

CREATE TABLE IF NOT EXISTS venda (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     valor_total DECIMAL(10,2) NOT NULL,
    forma_pagamento VARCHAR(20) NOT NULL,
    vendido_em TIMESTAMP NOT NULL,
    fk_local_estoque INT NOT NULL,
    desconto DECIMAL(10,2) DEFAULT 0 NOT NULL,
    fk_usuario INT NOT NULL,
    CONSTRAINT fk_venda_local FOREIGN KEY (fk_local_estoque) REFERENCES local_estoque(id),
    CONSTRAINT fk_venda_usuario FOREIGN KEY (fk_usuario) REFERENCES usuario(id)
    );

CREATE TABLE IF NOT EXISTS item_venda (
                                          id INT AUTO_INCREMENT PRIMARY KEY,
                                          fk_venda INT NOT NULL,
                                          fk_produto INT NOT NULL,
                                          quantidade INT NOT NULL,
                                          preco_venda DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_item_venda_venda FOREIGN KEY (fk_venda) REFERENCES venda(id),
    CONSTRAINT fk_item_venda_produto FOREIGN KEY (fk_produto) REFERENCES produto(id)
    );

CREATE TABLE IF NOT EXISTS movimentacao (
                                            id INT AUTO_INCREMENT PRIMARY KEY,
                                            tipo VARCHAR(20) NOT NULL,
    quantidade INT NOT NULL,
    cadastrado_em TIMESTAMP NOT NULL,
    fk_produto INT NOT NULL,
    fk_usuario INT NOT NULL,
    fk_origem INT,
    fk_destino INT,
    fk_venda INT,
    CONSTRAINT fk_mov_produto FOREIGN KEY (fk_produto) REFERENCES produto(id),
    CONSTRAINT fk_mov_usuario FOREIGN KEY (fk_usuario) REFERENCES usuario(id),
    CONSTRAINT fk_mov_origem FOREIGN KEY (fk_origem) REFERENCES local_estoque(id),
    CONSTRAINT fk_mov_destino FOREIGN KEY (fk_destino) REFERENCES local_estoque(id),
    CONSTRAINT fk_mov_venda FOREIGN KEY (fk_venda) REFERENCES venda(id)
    );

