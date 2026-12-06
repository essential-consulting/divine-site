-- Criação de perfil de Admin (só insere se o e-mail ainda não existir)
INSERT INTO usuario (nome, sobrenome, telefone, email, senha, tipo_usuario, ativo, dt_cadastro)
SELECT 'Administrador',
       'Sistema',
       '11999999999',
       'admin@essencial.com',
       '$2a$10$PbHgckmTssMeg0OYv8NrwOcVBcat.iStcWqZ9N7IqrEngPSEHfjiW',
       'ADMIN',
       TRUE,
       CURRENT_DATE()
    WHERE NOT EXISTS (
    SELECT 1 FROM usuario WHERE email = 'admin@essencial.com'
);

-- Locais de estoque padrão (só insere se ainda não existirem)
INSERT INTO local_estoque (tipo, rua, bairro)
SELECT 'LOJA', NULL, NULL
    WHERE NOT EXISTS (SELECT 1 FROM local_estoque WHERE tipo = 'LOJA');

INSERT INTO local_estoque (tipo, rua, bairro)
SELECT 'BARRACA', NULL, NULL
    WHERE NOT EXISTS (SELECT 1 FROM local_estoque WHERE tipo = 'BARRACA');
