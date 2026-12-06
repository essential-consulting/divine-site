# Integrações com o back-end

Este documento descreve como o front-end conversa com a API Spring Boot, quais contratos já são
usados pelas telas e o que está apenas preparado para as próximas etapas.

## Configuração

A URL base fica em `VITE_API_URL` (arquivo `.env`), sem barra no final:

```env
VITE_API_URL=http://localhost:8080
```

O cliente HTTP é criado em `src/services/api.js`:

- `baseURL` a partir da variável de ambiente;
- `timeout` de 15 segundos;
- `Content-Type: application/json`;
- interceptor de requisição que adiciona `Authorization: Bearer <token>` quando há sessão;
- interceptor de resposta que normaliza erros e, em `401`, encerra a sessão e dispara o evento
  `divine-music:auth-expired`.

As origens liberadas no CORS do back-end são `http://localhost:5173` e `http://localhost:5174`
(as duas portas usadas pelo Vite neste projeto).

## Autenticação

1. O usuário envia e-mail e senha em `POST /usuarios/login`.
2. A resposta é `{ userId, nome, email, tipoUsuario, tipoAcesso, cargo, token }`.
3. O `AuthContext` guarda `{ token, user: { id, nome, email, tipoUsuario, tipoAcesso, cargo } }` no
   `localStorage`, na chave `divine-music:sessao`.
4. O ambiente de trabalho escolhido (loja ou barraca) fica em `divine-music:ambiente`.
5. As requisições seguintes enviam o token no cabeçalho `Authorization`.
6. Ao sair, as duas chaves são removidas. Se o token expirar (verificação local pelo campo `exp` do
   JWT) ou a API responder `401`, a sessão é limpa e o usuário volta ao login.

Rotas protegidas usam `ProtectedRoute`; rotas de login e cadastro usam `GuestRoute`. Após o
login, o usuário é levado de volta ao endereço que tentou abrir (ou para `/painel`).

## Endpoints usados pelas telas

### `POST /usuarios/login` — público

Corpo:

```json
{ "email": "colaborador@exemplo.com", "senha": "••••••" }
```

Resposta `200`:

```json
{
  "userId": 1,
  "nome": "Ana",
  "email": "colaborador@exemplo.com",
  "tipoUsuario": "USUARIO",
  "tipoAcesso": "AMBOS",
  "cargo": "Vendedor(a)",
  "token": "eyJ..."
}
```

`tipoAcesso` chega normalizado em maiúsculas: `LOJA`, `BARRACA` ou `AMBOS`.

Erros tratados: `401` exibe “E-mail ou senha incorretos…”; falhas de rede e tempo esgotado têm
mensagens próprias. A chamada é marcada com `skipAuthExpiry` para não derrubar uma sessão
existente durante uma tentativa de login.

### `POST /usuarios` — público

Corpo:

```json
{
  "nome": "Ana",
  "sobrenome": "Silva",
  "telefone": "11912345678",
  "email": "ana@exemplo.com",
  "senha": "••••••"
}
```

O telefone é enviado apenas com dígitos (11 caracteres). A resposta é o `UsuarioResponseDto`
definido pelo back-end. Em caso de `400`, a tela mostra uma mensagem amigável e sugere conferir
os dados ou o e-mail já cadastrado. Após o sucesso, o usuário é levado ao login com um aviso de
confirmação. O tipo de usuário e o status inicial são definidos pelo back-end; o cadastro
detalhado de colaboradores é feito em `/funcionarios`.

## Endpoints usados pelo painel

O painel `/painel` carrega produtos, vendas, barracas e funcionários em paralelo e calcula os
indicadores no navegador. Os serviços ficam em `src/services/`. Todos os endpoints abaixo exigem
token.

### Funcionários

| Método | Rota | Uso |
| --- | --- | --- |
| `GET` | `/funcionarios` | Listar colaboradores |
| `POST` | `/funcionarios` | Cadastrar colaborador (`201`) |
| `PUT` | `/funcionarios/{id}` | Atualizar colaborador (senha em branco mantém a atual) |
| `DELETE` | `/funcionarios/{id}` | Excluir colaborador (`204`) |

Contrato: `{ id, nome, sobrenome, telefone, email, tipoUsuario, tipoAcesso, cargo, ativo }`.
`ativo` é booleano — quando `false`, o colaborador não entra no painel. `tipoAcesso` aceita `LOJA`,
`BARRACA` ou `AMBOS`.

### Barracas

| Método | Rota | Uso |
| --- | --- | --- |
| `GET` | `/barracas` | Listar barracas |
| `POST` | `/barracas` | Cadastrar barraca (`201`) |
| `PUT` | `/barracas/{id}` | Atualizar barraca |
| `DELETE` | `/barracas/{id}` | Excluir barraca (`204`) |

Contrato: `{ id, nome, responsavel, status, observacao }`. `status` aceita `ATIVA` ou `INATIVA`.
Várias barracas podem ser cadastradas; o colaborador com acesso `BARRACA` ou `AMBOS` escolhe uma
delas ao entrar no painel.

### Usuários

| Método | Rota | Uso previsto |
| --- | --- | --- |
| `GET` | `/usuarios` | Listar colaboradores |
| `GET` | `/usuarios/{id}` | Consultar um colaborador |
| `PUT` | `/usuarios/{id}` | Atualizar dados (senha em branco mantém a atual) |
| `DELETE` | `/usuarios/{id}` | Excluir colaborador (`204`) |
| `PATCH` | `/usuarios/{id}/tipo` | Alterar o perfil (`ADMIN` ou `USUARIO`), exclusivo de administradores |

### Produtos

Contrato: `{ id, nome, precoVenda, categoria, quantidadeEstoque, estoqueMinimo, tipoAcesso, imagemUrl }`.

| Método | Rota | Uso |
| --- | --- | --- |
| `GET` | `/produtos` | Listar produtos do painel |
| `GET` | `/produtos/{id}` | Consultar produto |
| `POST` | `/produtos` | Cadastrar produto (`201`) |
| `PUT` | `/produtos/{id}` | Atualizar produto |
| `DELETE` | `/produtos/{id}` | Excluir produto (`204`) |

`quantidadeEstoque` e `estoqueMinimo` são inteiros. `tipoAcesso` define se o produto aparece na
loja, em barraca ou nos dois (`LOJA`, `BARRACA`, `AMBOS`). `imagemUrl` é opcional e guarda a URL
ou o data URL da foto enviada no cadastro.

O painel considera:
- **esgotado**: `quantidadeEstoque = 0`;
- **estoque baixo**: `0 < quantidadeEstoque <= estoqueMinimo`;
- **disponível**: `quantidadeEstoque > estoqueMinimo`.

### Vendas

Contrato: `{ id, produtoId, produtoNome, categoria, quantidade, valorTotal, dataVenda, local, responsavel }`.

| Método | Rota | Uso |
| --- | --- | --- |
| `GET` | `/vendas` | Histórico usado nos gráficos, no calendário e nos relatórios |
| `POST` | `/vendas` | Registrar venda (`201`) e dar baixa no estoque |

Corpo do `POST`:

```json
{ "produtoId": 3, "quantidade": 1, "local": "Loja", "responsavel": "Ana Silva" }
```

`dataVenda`, `local` e `responsavel` são opcionais. Quando omitidos, o back-end usa a data atual,
o local `Loja` e o nome completo do usuário autenticado. Se a quantidade pedida for maior que o
estoque, a API responde `409` e o painel mostra “Estoque insuficiente para esta quantidade…”.
Produto inexistente responde `404`.

## Erros

`src/utils/httpError.js` transforma qualquer falha em um `ApiError` com `status`, `code` e uma
mensagem pronta para a interface:

| Situação | Mensagem |
| --- | --- |
| `400` | Os dados enviados não foram aceitos. Confira as informações e tente novamente. |
| `401` | Sua sessão expirou ou você não está autenticado. Entre novamente. |
| `403` | Você não tem permissão para realizar esta ação. |
| `404` | O item procurado não foi encontrado. |
| `409` | Esta informação já está cadastrada. |
| `5xx` | O servidor encontrou um problema. Tente novamente em alguns instantes. |
| Timeout | O servidor demorou para responder. Tente novamente em instantes. |
| Rede | Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente. |

Telas específicas podem trocar a mensagem por contexto com `withMessage`, como faz o login.

## Painel do colaborador

A rota `/painel` tem layout próprio, sem o cabeçalho e o rodapé do site. Ao entrar:

- acesso `LOJA` cai direto na loja;
- acesso `BARRACA` usa a primeira barraca ativa;
- acesso `AMBOS` escolhe entre a loja e uma das barracas antes de carregar os dados.

As seções são:

- **Visão Macro**: KPIs de faturamento, vendas, produtos e alertas de estoque; gráficos e
  listas agregadas a partir de `/produtos` e `/vendas`.
- **Produtos**: cadastro e edição com nome, categoria, preço, estoque atual, estoque mínimo,
  ambiente (`LOJA`, `BARRACA`, `AMBOS`) e foto opcional; busca, filtro e exclusão.
- **Vendas**: registro de venda com produto, quantidade, local e responsável; histórico,
  calendário e detalhe por dia.
- **Funcionários**: cadastro e edição com nome, contato, e-mail, senha inicial, cargo, tipo de
  acesso e status; lista com busca e filtro por acesso.
- **Barracas**: cadastro de várias barracas com responsável, status e observação.
- **Relatórios**: totais por categoria, produto e local, com períodos e exportação dos dados.
- **Configuração**: dados da sessão, ambiente de trabalho, tamanho do texto, tema
  (claro, escuro ou alto contraste) e ação de sair. As preferências de acessibilidade ficam no
  `localStorage` deste navegador.

Como o banco H2 é em memória, vendas registradas e alterações de estoque são perdidas ao
reiniciar o back-end; os dados de demonstração voltam ao estado semeado por `data.sql`.

## Credenciais de demonstração

| Perfil | Acesso | E-mail | Senha |
| --- | --- | --- | --- |
| Administrador | `AMBOS` | `admin@essencial.com` | `essential@2CCOK` |
| Colaboradora | `AMBOS` | `ana@divinemusic.com` | `Divine@2026` |
| Colaborador | `BARRACA` | `carlos@divinemusic.com` | `Divine@2026` |
| Colaboradora | `LOJA` | `julia@divinemusic.com` | `Divine@2026` |

Novos cadastros feitos em `/cadastro` também podem acessar o painel, com o tipo de acesso
definido pelo back-end.

## O que não existe (e não foi inventado)

O painel usa somente os endpoints descritos acima. Não há endpoint separado de dashboard: os
totais e séries são agregados no front-end a partir de `/produtos`, `/vendas`, `/barracas` e
`/funcionarios`.

A interface filtra o que cada colaborador vê conforme o `tipoAcesso` do login e o ambiente
escolhido. A API em si ainda não aplica esse recorte por perfil — a autorização do back-end é
por token, e o controle por ambiente é uma regra de apresentação do front-end.

A loja virtual, o catálogo público de produtos e a finalização por WhatsApp estão fora do escopo
desta entrega.

## Como adicionar uma nova integração

1. Crie ou estenda um serviço em `src/services`, usando o cliente `api`.
2. Documente o contrato neste arquivo (método, rota, corpo e resposta).
3. Na tela, use `useRequest` para obter `loading`, `error` e o resultado, sem `try/catch` espalhado.
4. Se a chamada for pública, avalie `skipAuthExpiry`; se for protegida, deixe o interceptor agir.
5. Nunca monte URLs de API diretamente em componentes.
