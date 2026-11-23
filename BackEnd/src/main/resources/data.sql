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