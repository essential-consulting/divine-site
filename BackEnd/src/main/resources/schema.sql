CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR (255) NOT NULL,
    sobrenome VARCHAR (255) NOT NULL,
    telefone VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL,
    dt_cadastro DATE NOT NULL,
    tipo_usuario VARCHAR(255)
);


CREATE TABLE IF NOT EXISTS produto (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       nome VARCHAR(255) NOT NULL,
    preco_venda DOUBLE NOT NULL,
    categoria VARCHAR(255) NOT NULL
    );


