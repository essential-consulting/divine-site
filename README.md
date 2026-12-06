# Divine Site

Sistema de gestão de usuários, produtos, estoque e vendas.

## Arquitetura adotada

O backend utiliza uma **Arquitetura em Camadas**, aproveitando a organização
que já existia no projeto:

```text
Requisição HTTP
      |
      v
Controller -> Service -> Repository -> Banco de dados
                  |
                  v
             Mapper/Entity
```

- **Controller:** recebe a requisição, valida a entrada e define a resposta HTTP.
- **Service:** concentra regras de negócio e transações.
- **Repository:** executa somente o acesso aos dados.
- **DTO:** define os dados de entrada e saída da API.
- **Entity:** representa os dados usados internamente.
- **Mapper:** converte Entity para DTO e DTO para Entity.

Essa escolha mantém os endpoints, regras e consultas atuais, permitindo uma
migração incremental com baixo risco.

## Executando o backend

Requisitos: Java 21.

Configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` e `JWT_SECRET` no ambiente
antes de iniciar a aplicação. `JWT_SECRET` deve ser uma chave Base64 segura.

No Windows:

```powershell
cd BackEnd
.\mvnw.cmd spring-boot:run
```

Para executar os testes:

```powershell
cd BackEnd
.\mvnw.cmd test
```
