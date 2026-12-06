import Logo from '../ui/Logo.jsx';
import Button from '../ui/Button.jsx';
import { Icone, formatarDataLonga, iniciaisDe } from './comum.jsx';

export default function SeletorAmbiente({ user, barracas, onEscolher, onSair }) {
  const nome = user?.nome || 'Colaborador';
  const primeiroNome = nome.split(/\s+/)[0];
  const tipoAcesso = user?.tipoAcesso || 'AMBOS';
  const podeLoja = tipoAcesso === 'LOJA' || tipoAcesso === 'AMBOS';
  const podeBarraca = tipoAcesso === 'BARRACA' || tipoAcesso === 'AMBOS';
  const ativas = barracas.filter((barraca) => barraca.status !== 'INATIVA');
  const semBarraca = podeBarraca && !ativas.length;

  return (
    <div className="pambiente">
      <header className="pambiente__topo">
        <Logo variant="light" className="pambiente__logo" />
        <div className="pambiente__usuario">
          <span className="pambiente__avatar" aria-hidden="true">
            {iniciaisDe(nome)}
          </span>
          <div>
            <strong>{nome}</strong>
            <span>{formatarDataLonga()}</span>
          </div>
          <button type="button" className="pambiente__sair" onClick={onSair} aria-label="Sair da conta">
            <Icone nome="sair" tamanho={18} />
          </button>
        </div>
      </header>

      <main className="pambiente__conteudo">
        <p className="pambiente__eyebrow">Selecione o seu ambiente</p>
        <h1 className="pambiente__titulo">Olá, {primeiroNome}.</h1>
        <p className="pambiente__texto">
          {podeLoja && podeBarraca
            ? 'Escolha onde você vai trabalhar agora. Você poderá trocar de ambiente a qualquer momento dentro do painel.'
            : podeLoja
              ? 'Seu acesso é pela loja. Vamos abrir o painel da loja.'
              : 'Seu acesso é pelas barracas. Escolha a barraca em que você está trabalhando.'}
        </p>

        <div className="pambiente__opcoes">
          {podeLoja && (
            <button
              type="button"
              className="pambiente__card"
              onClick={() => onEscolher({ tipo: 'loja' })}
            >
              <span className="pambiente__icone" aria-hidden="true">
                <Icone nome="loja" tamanho={28} />
              </span>
              <span className="pambiente__card-corpo">
                <span className="pambiente__card-tag">Ambiente fixo</span>
                <strong className="pambiente__card-titulo">Loja Divine Music</strong>
                <span className="pambiente__card-texto">
                  Atendimento no espaço físico, com estoque e catálogo completo.
                </span>
              </span>
              <span className="pambiente__card-seta" aria-hidden="true">
                <Icone nome="seta" tamanho={20} />
              </span>
            </button>
          )}

          {podeBarraca &&
            ativas.map((barraca) => (
              <button
                type="button"
                key={barraca.id}
                className="pambiente__card"
                onClick={() =>
                  onEscolher({
                    tipo: 'barraca',
                    barracaId: barraca.id,
                    nome: barraca.nome,
                  })
                }
              >
                <span className="pambiente__icone pambiente__icone--barraca" aria-hidden="true">
                  <Icone nome="barraca" tamanho={28} />
                </span>
                <span className="pambiente__card-corpo">
                  <span className="pambiente__card-tag">Barraca</span>
                  <strong className="pambiente__card-titulo">{barraca.nome}</strong>
                  <span className="pambiente__card-texto">
                    {barraca.responsavel}
                    {barraca.observacao ? ` · ${barraca.observacao}` : ''}
                  </span>
                </span>
                <span className="pambiente__card-seta" aria-hidden="true">
                  <Icone nome="seta" tamanho={20} />
                </span>
              </button>
            ))}

          {semBarraca && (
            <div className="pambiente__vazio">
              <strong>Nenhuma barraca ativa no momento.</strong>
              <p>
                Peça para um administrador ativar uma barraca na seção <b>Barracas</b> ou entre pela
                loja, se o seu acesso permitir.
              </p>
            </div>
          )}
        </div>

        <div className="pambiente__rodape">
          <Button variant="light" to="/">
            Voltar ao site
          </Button>
          <button type="button" className="pambiente__link" onClick={onSair}>
            Sair da conta
          </button>
        </div>
      </main>
    </div>
  );
}
