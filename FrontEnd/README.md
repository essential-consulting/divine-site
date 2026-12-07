# Divine Music

Site institucional da **Divine Music**, loja de artigos religiosos fundada em 2010. O projeto
apresenta a loja, a sua história e os canais de atendimento, além de oferecer cadastro e login
para colaboradores. O sistema de gestão de estoque é o produto atual; a loja virtual e a vitrine
com WhatsApp ficam para uma etapa futura e **não** fazem parte deste front-end.

## Tecnologias

- **React 18** com JavaScript (sem TypeScript) e Vite 5.
- **React Router 6** para as rotas públicas e a área autenticada.
- **Axios** centralizado em uma camada de serviços.
- **CSS puro**, organizado por tokens, estilos globais e um arquivo por componente.
- Fontes locais em `woff2` (Playfair Display, Manrope e JetBrains Mono), sem dependência de CDN.

## Como rodar

Pré-requisitos: Node.js 18 ou superior e npm.

```bash
npm install
copy .env.example .env   # no Windows
# cp .env.example .env   # no macOS/Linux
npm run dev
```

O Vite abre em `http://localhost:5173`. Essa é a origem liberada por padrão no CORS do back-end.

Para gerar e servir a versão de produção:

```bash
npm run build
npm run preview   # http://localhost:4173
```

> O back-end Spring Boot precisa estar em execução na URL definida em `VITE_API_URL` para que
> cadastro e login funcionem. Sem ele, o site institucional continua navegável, mas as telas de
> autenticação exibem uma mensagem de erro amigável.

## Variáveis de ambiente

Copie `.env.example` para `.env` e ajuste os valores. O arquivo `.env` não é versionado.

| Variável | Obrigatória | Descrição |
| --- | --- | --- |
| `VITE_API_URL` | Sim | URL base do back-end, sem barra no final. Ex.: `http://localhost:8080`. |
| `VITE_LOJA_ENDERECO` | Não | Endereço exibido no contato e no rodapé. |
| `VITE_LOJA_TELEFONE` | Não | Telefone com DDD, exibido como está. |
| `VITE_LOJA_WHATSAPP` | Não | Número com código do país e DDD, apenas dígitos. Ex.: `5511912345678`. |
| `VITE_LOJA_EMAIL` | Não | E-mail de atendimento. |
| `VITE_LOJA_HORARIO` | Não | Horário de funcionamento. |
| `VITE_LOJA_INSTAGRAM` | Não | URL completa do perfil. Em branco, o ícone não aparece. |
| `VITE_LOJA_FACEBOOK` | Não | URL completa da página. Em branco, o ícone não aparece. |

Os blocos de contato somem quando a variável correspondente está vazia — nenhum dado fictício é
renderizado no lugar.

## Rotas

| Rota | Página | Acesso |
| --- | --- | --- |
| `/` | Home: banner, categorias, missão, origem e contato | Público |
| `/cadastro` | Cadastro de colaborador | Somente visitantes |
| `/login` | Login | Somente visitantes |
| `/painel` | Confirmação de login | Somente autenticado |
| `*` | Página não encontrada | Público |

Quem já está autenticado e tenta abrir `/login` ou `/cadastro` é levado ao `/painel`. Quem tenta
abrir `/painel` sem sessão vai para `/login` e, após entrar, retorna ao destino original.

## Estrutura de pastas

```text
divine-music/
├─ public/                  # arquivos servidos como estão (favicon)
├─ docs/                    # documentação técnica
├─ src/
│  ├─ assets/               # imagens, ilustrações e fontes locais
│  ├─ components/
│  │  ├─ art/               # ilustrações SVG (véus, bolsas, ícones de produto)
│  │  ├─ layout/            # Header, NavMenu, Footer, Layout, AuthLayout, ScrollToHash
│  │  ├─ sections/          # seções da Home (Hero, Marquee, Variedade, Missao, Origem, Contato)
│  │  └─ ui/                # peças reutilizáveis (Button, Input, Alert, Spinner, Logo, SocialLinks)
│  ├─ config/               # dados institucionais lidos das variáveis de ambiente
│  ├─ context/              # AuthContext (sessão, login e logout)
│  ├─ hooks/                # useAuth, useForm, useRequest, useReveal, useActiveSection, useScrolled
│  ├─ pages/                # Home, Cadastro, Login, Painel, NaoEncontrada
│  ├─ routes/               # AppRoutes, GuestRoute, ProtectedRoute
│  ├─ services/             # Axios, armazenamento do token e serviços de usuários/produtos
│  ├─ styles/               # tokens, estilos globais e animações
│  ├─ utils/                # erros HTTP, máscaras e validações
│  ├─ App.jsx
│  └─ main.jsx
├─ .env.example
├─ index.html
├─ package.json
└─ vite.config.js
```

### Por que essa organização

- **`pages` × `components`**: páginas apenas compõem a tela e cuidam do fluxo (rotas, envio de
  formulário). Componentes não conhecem a página em que estão e podem ser reutilizados.
- **`components/layout`**: tudo que se repete em todas as telas (cabeçalho, menu, rodapé, layout
  com skip link e revelações). O `AuthLayout` isola a estrutura das duas telas de autenticação.
- **`components/sections`**: a Home é grande e tem blocos independentes. Cada seção tem o seu
  JSX e o seu CSS, o que evita um arquivo gigante e facilita trocar ou reordenar blocos.
- **`components/ui`**: componentes pequenos e genéricos, com estados de foco, erro e carregamento.
- **`services`**: concentra as chamadas HTTP e o tratamento de token. Nenhuma página usa `axios`
  diretamente, então a URL e o formato dos erros mudam em um único lugar.
- **`hooks`**: comportamentos reutilizáveis (formulário, requisição, scroll-spy, animação de
  entrada) separados da interface.
- **`styles`**: tokens (cores, fontes, espaçamentos) permitem manter a identidade visual coesa.
- **`config`**: dados da loja vindos do ambiente, sem valores fixos espalhados pelo código.
- **`utils`**: regras puras e testáveis (máscara de telefone, validação, normalização de erros).

## Experiência e acessibilidade

- Layout responsivo para desktop, tablet e celular, com menu suspenso acessível por teclado.
- Skip link para o conteúdo principal e foco visível em todos os elementos interativos.
- A linha indicadora do menu se move até a seção visível durante a rolagem, e é escondida nas
  demais páginas.
- Animações de entrada com `IntersectionObserver`; com `prefers-reduced-motion`, o conteúdo
  aparece imediatamente.
- Formulários com rótulos, dicas, `aria-invalid`, mensagens de erro por campo e foco no primeiro
  campo inválido ao tentar enviar.
- Contraste conferido para os fundos creme, preto e amarelo; ícones decorativos são `aria-hidden`.

## Integração com a API

Os contratos e o fluxo de autenticação estão detalhados em [`docs/INTEGRACOES.md`](docs/INTEGRACOES.md).
Resumo:

- `POST /usuarios/login` — autenticação.
- `POST /usuarios` — cadastro.
- `GET/PUT/DELETE /usuarios/{id}` e `PATCH /usuarios/{id}/tipo` — preparados.
- `GET/POST/PUT/DELETE /produtos` — preparados para o futuro painel de estoque.

## Observações

- A imagem da seção **Origem** é uma ilustração vetorial identificada como “Imagem ilustrativa”.
  Ela pode ser substituída por uma fotografia real mantendo as mesmas proporções e o texto
  alternativo.
- Os dados de contato do `.env.example` são exemplos. Substitua-os antes de publicar.
- O JWT é armazenado no `localStorage` e enviado em `Authorization: Bearer <token>`. A política
  de expiração e renovação fica a cargo do back-end; um token expirado encerra a sessão e
  redireciona para o login.
- Exibir a lista de produtos e o estoque exige endpoints que ainda não existem no back-end. Nada
  foi inventado: os serviços de produtos estão prontos, mas sem telas até que a API seja definida.
