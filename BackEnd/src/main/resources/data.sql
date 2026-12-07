-- Criação de perfil de Admin
-- A senha precisa estar criptografada com BCrypt, senão o login não funciona.
-- Senha em texto: essential@2CCOK

INSERT INTO usuario ( nome, sobrenome, telefone, email, senha, tipo_usuario, ativo, dt_cadastro)
VALUES (     'Administrador',
             'Sistema',
             '11999999999',
             'admin@essencial.com',
             '$2a$10$PbHgckmTssMeg0OYv8NrwOcVBcat.iStcWqZ9N7IqrEngPSEHfjiW',
             'ADMIN',
             TRUE,
             CURRENT_DATE()
       );

-- Locais de estoque padrão
INSERT INTO local_estoque (tipo, rua, bairro) VALUES ('LOJA', NULL, NULL);
INSERT INTO local_estoque (tipo, rua, bairro) VALUES ('BARRACA', NULL, NULL);
