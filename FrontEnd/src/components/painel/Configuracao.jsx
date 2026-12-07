import Button from '../ui/Button.jsx';
import { useAccessibility } from '../../context/AccessibilityContext.jsx';
import {
  Icone,
  SeloAcesso,
  formatarData,
  iniciaisDe,
  rotuloAcesso,
} from './comum.jsx';

export default function Configuracao({
  user,
  ambiente,
  barracas,
  onEscolher,
  sair,
}) {
  const {
    escala,
    escalas,
    nivel,
    setNivel,
    aumentar,
    diminuir,
    redefinir,
    podeAumentar,
    podeDiminuir,
    tema,
    temas,
    setTema,
  } = useAccessibility();
  const temaAtual = temas.find((opcao) => opcao.id === tema) || temas[0];
  const nome = `${user?.nome || 'Colaborador'}`.trim();
  const tipoAcesso = user?.tipoAcesso || 'AMBOS';
  const podeLoja = tipoAcesso === 'LOJA' || tipoAcesso === 'AMBOS';
  const podeBarraca = tipoAcesso === 'BARRACA' || tipoAcesso === 'AMBOS';
  const ativas = barracas.filter((barraca) => barraca.status !== 'INATIVA');

  const ambienteAtual =
    ambiente?.tipo === 'loja'
      ? 'Loja Divine Music'
      : ambiente?.nome || 'Nenhum ambiente selecionado';

  return (
    <div className="psecao">
      <header className="psecao__topo">
        <div>
          <p className="psecao__eyebrow">Conta e preferências</p>
          <h2 className="psecao__titulo">Configuração</h2>
          <p className="psecao__texto">
            Seus dados de acesso, ambiente de trabalho e sessão neste navegador.
          </p>
        </div>
      </header>

      <div className="pgrid pgrid--config">
        <section className="pcard pperfil" aria-labelledby="titulo-conta">
          <div className="pperfil__avatar" aria-hidden="true">
            {iniciaisDe(nome)}
          </div>
          <div>
            <h2 id="titulo-conta" className="pperfil__nome">
              {nome}
            </h2>
            <p className="pperfil__email">{user?.email || '—'}</p>
            <div className="pperfil__selos">
              <SeloAcesso tipo={tipoAcesso} />
              <span className="pbadge pbadge--ok">
                {user?.tipoUsuario === 'ADMIN' ? 'Administrador' : 'Colaborador'}
              </span>
            </div>
          </div>
        </section>

        <section className="pcard" aria-labelledby="titulo-dados">
          <header className="pcard__head">
            <div>
              <h2 id="titulo-dados" className="pcard__titulo">
                Dados da conta
              </h2>
              <p className="pcard__nota">Informações retornadas pela autenticação</p>
            </div>
          </header>

          <dl className="pdefinicoes">
            <div>
              <dt>Identificador</dt>
              <dd>#{user?.id ?? '—'}</dd>
            </div>
            <div>
              <dt>Nome</dt>
              <dd>{nome}</dd>
            </div>
            <div>
              <dt>E-mail</dt>
              <dd>{user?.email || '—'}</dd>
            </div>
            <div>
              <dt>Cargo</dt>
              <dd>{user?.cargo || 'Colaborador(a)'}</dd>
            </div>
            <div>
              <dt>Tipo de acesso</dt>
              <dd>{rotuloAcesso(tipoAcesso)}</dd>
            </div>
            <div>
              <dt>Cadastro</dt>
              <dd>{user?.dtCadastro ? formatarData(user.dtCadastro) : '—'}</dd>
            </div>
            <div>
              <dt>API</dt>
              <dd>{import.meta.env.VITE_API_URL || '—'}</dd>
            </div>
          </dl>

          <p className="pcard__nota">
            Produtos, vendas, barracas e equipe são lidos diretamente da API com o token desta
            sessão. O token expira automaticamente por segurança.
          </p>
        </section>
      </div>

      <section className="pcard" aria-labelledby="titulo-acessibilidade">
        <header className="pcard__head">
          <div>
            <h2 id="titulo-acessibilidade" className="pcard__titulo">
              Acessibilidade
            </h2>
            <p className="pcard__nota">
              Ajuste o tamanho do texto em todo o site. A preferência fica salva neste navegador.
            </p>
          </div>
          <span className="ppill">{escala.rotulo}</span>
        </header>

        <div className="pacess">
          <button
            type="button"
            className="pacess__botao"
            onClick={diminuir}
            disabled={!podeDiminuir}
            aria-label="Diminuir tamanho da fonte"
          >
            <span aria-hidden="true">A−</span>
          </button>

          <div className="pacess__atual" aria-live="polite">
            <strong>{escala.rotulo}</strong>
            <span>{Math.round(escala.fator * 100)}% do tamanho padrão</span>
            <span className="pacess__exemplo" aria-hidden="true">
              Texto de exemplo
            </span>
          </div>

          <button
            type="button"
            className="pacess__botao pacess__botao--grande"
            onClick={aumentar}
            disabled={!podeAumentar}
            aria-label="Aumentar tamanho da fonte"
          >
            <span aria-hidden="true">A+</span>
          </button>
        </div>

        <div className="pacess__niveis" role="group" aria-label="Níveis de tamanho da fonte">
          {escalas.map((opcao) => (
            <button
              key={opcao.id}
              type="button"
              className={`pacess__nivel${nivel === opcao.id ? ' pacess__nivel--ativo' : ''}`}
              aria-pressed={nivel === opcao.id}
              onClick={() => setNivel(opcao.id)}
            >
              {opcao.rotulo}
            </button>
          ))}
        </div>

        <div className="pacess__rodape">
          <p className="pcard__nota">
            Use também <kbd>Ctrl</kbd> + <kbd>+</kbd> e <kbd>Ctrl</kbd> + <kbd>−</kbd> no
            navegador para ampliar a página inteira.
          </p>
          <button type="button" className="plink" onClick={redefinir} disabled={nivel === 'padrao'}>
            Redefinir tamanho
          </button>
        </div>
      </section>

      <section className="pcard" aria-labelledby="titulo-tema">
        <header className="pcard__head">
          <div>
            <h2 id="titulo-tema" className="pcard__titulo">
              Tema da interface
            </h2>
            <p className="pcard__nota">
              Escolha entre o tema claro, o escuro ou o alto contraste. A preferência fica salva
              neste navegador e vale para todo o site.
            </p>
          </div>
          <span className="ppill">{temaAtual.rotulo}</span>
        </header>

        <div className="ptema" role="group" aria-label="Tema da interface">
          {temas.map((opcao) => {
            const ativo = tema === opcao.id;
            return (
              <button
                key={opcao.id}
                type="button"
                className={`ptema__opcao${ativo ? ' ptema__opcao--ativa' : ''}`}
                aria-pressed={ativo}
                onClick={() => setTema(opcao.id)}
              >
                <span
                  className="ptema__amostra"
                  aria-hidden="true"
                  style={{
                    '--amostra-fundo': opcao.cor,
                    '--amostra-detalhe': opcao.detalhe,
                  }}
                >
                  <span className="ptema__amostra-texto" />
                  <span className="ptema__amostra-texto ptema__amostra-texto--curto" />
                  <span className="ptema__amostra-destaque" />
                </span>
                <span className="ptema__texto">
                  <strong>{opcao.rotulo}</strong>
                  <small>{opcao.descricao}</small>
                </span>
                {ativo && <Icone nome="check" tamanho={18} />}
              </button>
            );
          })}
        </div>

        <p className="pcard__nota">
          O alto contraste reforça bordas e remove brilhos decorativos para facilitar a leitura.
        </p>
      </section>

      <section className="pcard" aria-labelledby="titulo-ambiente">
        <header className="pcard__head">
          <div>
            <h2 id="titulo-ambiente" className="pcard__titulo">
              Ambiente de trabalho
            </h2>
            <p className="pcard__nota">
              Você está atendendo em <strong>{ambienteAtual}</strong>.
            </p>
          </div>
          <span className="pbadge pbadge--local">{ambienteAtual}</span>
        </header>

        <div className="pambientes">
          {podeLoja && (
            <button
              type="button"
              className={`pambiente-opcao${
                ambiente?.tipo === 'loja' ? ' pambiente-opcao--ativa' : ''
              }`}
              onClick={() => onEscolher({ tipo: 'loja' })}
            >
              <Icone nome="loja" tamanho={20} />
              <span>
                <strong>Loja Divine Music</strong>
                <small>Espaço físico e catálogo completo</small>
              </span>
              {ambiente?.tipo === 'loja' && <Icone nome="check" tamanho={18} />}
            </button>
          )}

          {podeBarraca &&
            ativas.map((barraca) => {
              const ativa = ambiente?.tipo === 'barraca' && ambiente?.barracaId === barraca.id;
              return (
                <button
                  key={barraca.id}
                  type="button"
                  className={`pambiente-opcao${ativa ? ' pambiente-opcao--ativa' : ''}`}
                  onClick={() =>
                    onEscolher({ tipo: 'barraca', barracaId: barraca.id, nome: barraca.nome })
                  }
                >
                  <Icone nome="barraca" tamanho={20} />
                  <span>
                    <strong>{barraca.nome}</strong>
                    <small>{barraca.responsavel}</small>
                  </span>
                  {ativa && <Icone nome="check" tamanho={18} />}
                </button>
              );
            })}
        </div>

        {podeBarraca && !ativas.length && (
          <p className="pcard__nota pcard__nota--alerta">
            Nenhuma barraca ativa. Cadastre ou ative uma barraca na seção Barracas.
          </p>
        )}
      </section>

      <section className="pcard" aria-labelledby="titulo-sessao">
        <header className="pcard__head">
          <div>
            <h2 id="titulo-sessao" className="pcard__titulo">
              Sessão
            </h2>
            <p className="pcard__nota">Encerrar a sessão neste navegador</p>
          </div>
        </header>
        <p className="pcard__nota">
          Ao sair, será necessário informar e-mail e senha novamente para acessar o painel.
        </p>
        <div className="pform__acoes pform__acoes--inicio">
          <button type="button" className="pbtn pbtn--ghost" onClick={sair}>
            Sair da conta
          </button>
          <Button variant="secondary" to="/">
            Voltar ao site
          </Button>
        </div>
      </section>
    </div>
  );
}
