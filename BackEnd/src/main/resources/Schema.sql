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

-- Criação de perfil de Admin

INSERT INTO usuario ( nome, sobrenome, telefone, email, senha, tipo_usuario, ativo, dt_cadastro)
VALUES (     'Administrador',
             'Sistema',
             '11999999999',
             'admin@essencial.com',
             'essential@2CCOK',
             'ADMIN',
             TRUE,
             CURRENT_DATE()
         );