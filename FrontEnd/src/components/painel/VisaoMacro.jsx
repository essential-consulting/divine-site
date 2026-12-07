import {
  Icone,
  EstadoVazio,
  capacidadeEstoque,
  formatarBRL,
  formatarCompacto,
  formatarData,
  formatarNumero,
  situacaoProduto,
  rotuloSituacao,
} from './comum.jsx';

function CartaoIndicador({ icone, rotulo, valor, nota, tom, fracao }) {
  return (
    <article className={`pkpi${tom ? ` pkpi--${tom}` : ''}`}>
      <span className="pkpi__icone" aria-hidden="true">
        <Icone nome={icone} tamanho={22} />
      </span>
      <div className="pkpi__texto">
        <p className="pkpi__rotulo">{rotulo}</p>
        <p className="pkpi__valor">
          {valor}
          {fracao && <span className="pkpi__fracao">/{fracao}</span>}
        </p>
        <p className="pkpi__nota">{nota}</p>
      </div>
    </article>
  );
}

function resumoPorCategoria(vendas, limite = 6) {
  const mapa = new Map();
  for (const venda of vendas) {
    const chave = venda.categoria || 'Sem categoria';
    mapa.set(chave, (mapa.get(chave) || 0) + (Number(venda.valorTotal) || 0));
  }
  return [...mapa.entries()]
    .map(([categoria, total]) => ({ categoria, total }))
    .sort((a, b) => b.total - a.total)
    .slice(0, limite);
}

function vendasUltimosDias(vendas, dias) {
  const limite = new Date();
  limite.setHours(0, 0, 0, 0);
  limite.setDate(limite.getDate() - dias);
  return vendas.filter((venda) => {
    const data = new Date(`${String(venda.dataVenda).slice(0, 10)}T00:00:00`);
    return !Number.isNaN(data.getTime()) && data >= limite;
  });
}

export default function VisaoMacro({
  produtos,
  vendas,
  barracas,
  ambiente,
  user,
  irPara,
}) {
  const totalUnidades = produtos.reduce(
    (soma, produto) => soma + (Number(produto.quantidadeEstoque) || 0),
    0,
  );
  const capacidade = capacidadeEstoque(produtos);
  const baixos = produtos.filter((produto) => situacaoProduto(produto) !== 'ok');
  const estoqueCritico = [...baixos]
    .sort(
      (a, b) => (Number(a.quantidadeEstoque) || 0) - (Number(b.quantidadeEstoque) || 0),
    )
    .slice(0, 5);

  const recentes30 = vendasUltimosDias(vendas, 30);
  const faturamento30 = recentes30.reduce(
    (soma, venda) => soma + (Number(venda.valorTotal) || 0),
    0,
  );
  const itens30 = recentes30.reduce(
    (soma, venda) => soma + (Number(venda.quantidade) || 0),
    0,
  );

  const categorias = resumoPorCategoria(vendas);
  const maiorCategoria = Math.max(...categorias.map((item) => item.total), 1);
  const movimentos = vendas.slice(0, 6);
  const barracasAtivas = barracas.filter((barraca) => barraca.status !== 'INATIVA');
  const primeiroNome = (user?.nome || 'colaborador').split(/\s+/)[0];
  const descricaoAmbiente =
    ambiente?.tipo === 'loja'
      ? 'Loja Divine Music'
      : ambiente?.nome || 'Barraca';

  return (
    <div className="pdash">
      <section className="phero">
        <div>
          <p className="phero__eyebrow">Visão macro</p>
          <h2 className="phero__titulo">
            {ambiente?.tipo === 'loja'
              ? 'Como está a loja hoje'
              : `Como está a ${descricaoAmbiente} hoje`}
          </h2>
          <p className="phero__texto">
            Olá, {primeiroNome}. Acompanhe estoque, vendas e movimentações deste ambiente em tempo
            real.
          </p>
        </div>
        <div className="phero__acoes">
          <button type="button" className="pacao" onClick={() => irPara('vendas')}>
            <Icone nome="venda" tamanho={18} />
            Registrar venda
          </button>
          <button type="button" className="pacao" onClick={() => irPara('produtos')}>
            <Icone nome="caixa" tamanho={18} />
            Novo produto
          </button>
        </div>
      </section>

      <section className="pkpis" aria-label="Indicadores do ambiente">
        <CartaoIndicador
          icone="caixa"
          rotulo="Itens em estoque"
          valor={formatarNumero(totalUnidades)}
          fracao={formatarNumero(capacidade)}
          nota="Unidades disponíveis / capacidade estimada"
        />
        <CartaoIndicador
          icone="alerta"
          rotulo="Estoque baixo"
          valor={formatarNumero(baixos.length)}
          nota="Produtos esgotados ou na faixa de reposição"
          tom="alerta"
        />
        <CartaoIndicador
          icone="venda"
          rotulo="Vendas nos últimos 30 dias"
          valor={formatarCompacto(faturamento30)}
          nota={`${formatarNumero(itens30)} itens vendidos em ${formatarNumero(recentes30.length)} vendas`}
          tom="destaque"
        />
        <CartaoIndicador
          icone="barraca"
          rotulo="Barracas ativas"
          valor={formatarNumero(barracasAtivas.length)}
          nota={`${formatarNumero(barracas.length)} cadastradas · ${formatarNumero(produtos.length)} produtos neste ambiente`}
        />
      </section>

      <div className="pgrid pgrid--macro">
        <section className="pcard" aria-labelledby="titulo-categoria">
          <header className="pcard__head">
            <div>
              <h2 id="titulo-categoria" className="pcard__titulo">
                Gráfico de venda por categoria
              </h2>
              <p className="pcard__nota">
                Faturamento acumulado no ambiente · {formatarBRL(vendas.reduce(
                  (soma, venda) => soma + (Number(venda.valorTotal) || 0),
                  0,
                ))}
              </p>
            </div>
            <span className="ppill">Top {categorias.length}</span>
          </header>

          {categorias.length ? (
            <ul className="pbarras">
              {categorias.map((item) => (
                <li key={item.categoria} className="pbarras__item">
                  <div className="pbarras__topo">
                    <span className="pbarras__rotulo">{item.categoria}</span>
                    <strong className="pbarras__valor">{formatarBRL(item.total)}</strong>
                  </div>
                  <div className="pbarras__trilho" aria-hidden="true">
                    <span
                      className="pbarras__fill"
                      style={{ width: `${Math.max(4, (item.total / maiorCategoria) * 100)}%` }}
                    />
                  </div>
                </li>
              ))}
            </ul>
          ) : (
            <EstadoVazio>Nenhuma venda registrada neste ambiente ainda.</EstadoVazio>
          )}
        </section>

        <section className="pcard" aria-labelledby="titulo-estoque-critico">
          <header className="pcard__head">
            <div>
              <h2 id="titulo-estoque-critico" className="pcard__titulo">
                Precisa repor
              </h2>
              <p className="pcard__nota">Produtos abaixo do estoque mínimo</p>
            </div>
            <span className={`pbadge ${baixos.length ? 'pbadge--baixo' : 'pbadge--ok'}`}>
              {formatarNumero(baixos.length)}
            </span>
          </header>

          {estoqueCritico.length ? (
            <ul className="pestoque-mini">
              {estoqueCritico.map((produto) => {
                const situacao = situacaoProduto(produto);
                return (
                  <li key={produto.id} className="pestoque-mini__item">
                    <div className="pestoque-mini__info">
                      <strong>{produto.nome}</strong>
                      <span>{produto.categoria}</span>
                    </div>
                    <div className="pestoque-mini__numeros">
                      <span className={`pbadge pbadge--${situacao}`}>
                        {rotuloSituacao(situacao)}
                      </span>
                      <b>{formatarNumero(produto.quantidadeEstoque)} un.</b>
                    </div>
                  </li>
                );
              })}
            </ul>
          ) : (
            <EstadoVazio>Todos os produtos estão acima do mínimo.</EstadoVazio>
          )}

          <button type="button" className="plink" onClick={() => irPara('produtos')}>
            Gerenciar produtos
          </button>
        </section>
      </div>

      <section className="pcard" aria-labelledby="titulo-movimentos">
        <header className="pcard__head">
          <div>
            <h2 id="titulo-movimentos" className="pcard__titulo">
              Movimentações recentes
            </h2>
            <p className="pcard__nota">Últimas vendas registradas em {descricaoAmbiente}</p>
          </div>
          <button type="button" className="plink plink--inline" onClick={() => irPara('vendas')}>
            Ver histórico
          </button>
        </header>

        {movimentos.length ? (
          <div className="ptabela-wrap">
            <table className="ptabela">
              <thead>
                <tr>
                  <th scope="col">Produto</th>
                  <th scope="col">Local</th>
                  <th scope="col">Responsável</th>
                  <th scope="col">Data</th>
                  <th scope="col" className="ptabela__num">
                    Valor
                  </th>
                </tr>
              </thead>
              <tbody>
                {movimentos.map((venda) => (
                  <tr key={venda.id}>
                    <th scope="row">
                      {venda.produtoNome}
                      <span className="ptabela__meta">
                        {venda.categoria} · {formatarNumero(venda.quantidade)} un.
                      </span>
                    </th>
                    <td>
                      <span className="pbadge pbadge--local">{venda.local || 'Loja'}</span>
                    </td>
                    <td>{venda.responsavel || 'Equipe Divine'}</td>
                    <td>{formatarData(venda.dataVenda)}</td>
                    <td className="ptabela__num">
                      <strong>{formatarBRL(venda.valorTotal)}</strong>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <EstadoVazio>Nenhuma venda registrada neste ambiente.</EstadoVazio>
        )}
      </section>

      <section className="patalhos" aria-label="Atalhos do ambiente">
        <button type="button" className="patalho" onClick={() => irPara('produtos')}>
          <Icone nome="caixa" tamanho={20} />
          <span>
            <strong>Cadastrar produto</strong>
            <small>Nome, preço, estoque e ambiente</small>
          </span>
          <Icone nome="seta" tamanho={16} />
        </button>
        <button type="button" className="patalho" onClick={() => irPara('funcionarios')}>
          <Icone nome="equipe" tamanho={20} />
          <span>
            <strong>Cadastrar funcionário</strong>
            <small>Acesso à loja, barraca ou ambos</small>
          </span>
          <Icone nome="seta" tamanho={16} />
        </button>
        <button type="button" className="patalho" onClick={() => irPara('barracas')}>
          <Icone nome="barraca" tamanho={20} />
          <span>
            <strong>Gerenciar barracas</strong>
            <small>Responsável, status e observações</small>
          </span>
          <Icone nome="seta" tamanho={16} />
        </button>
        <button type="button" className="patalho" onClick={() => irPara('relatorios')}>
          <Icone nome="relatorio" tamanho={20} />
          <span>
            <strong>Abrir relatórios</strong>
            <small>Vendas por local, categoria e equipe</small>
          </span>
          <Icone nome="seta" tamanho={16} />
        </button>
      </section>

      <p className="pdash__nota">
        Os indicadores consideram apenas o ambiente <b>{descricaoAmbiente}</b>. Produtos com acesso
        “Loja e barraca” aparecem nos dois ambientes. Vendas fora deste ambiente são ocultadas.
      </p>
    </div>
  );
}
