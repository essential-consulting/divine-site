import { useMemo, useState } from 'react';
import {
  EstadoVazio,
  Icone,
  formatarBRL,
  formatarCompacto,
  formatarNumero,
} from './comum.jsx';

const PERIODOS = [
  { id: 30, rotulo: '30 dias' },
  { id: 90, rotulo: '90 dias' },
  { id: 365, rotulo: '12 meses' },
  { id: 0, rotulo: 'Tudo' },
];

function filtrarPorPeriodo(vendas, dias) {
  if (!dias) return vendas;
  const limite = new Date();
  limite.setHours(0, 0, 0, 0);
  limite.setDate(limite.getDate() - dias);

  return vendas.filter((venda) => {
    const data = new Date(`${String(venda.dataVenda).slice(0, 10)}T00:00:00`);
    return !Number.isNaN(data.getTime()) && data >= limite;
  });
}

function agrupar(vendas, obterChave) {
  const mapa = new Map();
  for (const venda of vendas) {
    const chave = obterChave(venda) || 'Sem categoria';
    const atual = mapa.get(chave) || { total: 0, itens: 0, vendas: 0 };
    atual.total += Number(venda.valorTotal) || 0;
    atual.itens += Number(venda.quantidade) || 0;
    atual.vendas += 1;
    mapa.set(chave, atual);
  }
  return [...mapa.entries()]
    .map(([chave, dados]) => ({ chave, ...dados }))
    .sort((a, b) => b.total - a.total);
}

function baixarCsv(nome, linhas) {
  const conteudo = linhas
    .map((linha) => linha.map((valor) => `"${String(valor ?? '').replace(/"/g, '""')}"`).join(';'))
    .join('\r\n');
  const blob = new Blob([`\uFEFF${conteudo}`], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = nome;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}

function CartaoRelatorio({ rotulo, valor, nota, icone }) {
  return (
    <article className="pkpi">
      <span className="pkpi__icone" aria-hidden="true">
        <Icone nome={icone} tamanho={22} />
      </span>
      <div className="pkpi__texto">
        <p className="pkpi__rotulo">{rotulo}</p>
        <p className="pkpi__valor">{valor}</p>
        <p className="pkpi__nota">{nota}</p>
      </div>
    </article>
  );
}

export default function Relatorios({ vendas, produtos, ambiente }) {
  const [periodo, setPeriodo] = useState(30);

  const filtradas = useMemo(() => filtrarPorPeriodo(vendas, periodo), [vendas, periodo]);
  const faturamento = filtradas.reduce(
    (soma, venda) => soma + (Number(venda.valorTotal) || 0),
    0,
  );
  const itens = filtradas.reduce((soma, venda) => soma + (Number(venda.quantidade) || 0), 0);
  const ticket = filtradas.length ? faturamento / filtradas.length : 0;

  const porLocal = useMemo(() => agrupar(filtradas, (venda) => venda.local || 'Loja'), [filtradas]);
  const porCategoria = useMemo(() => agrupar(filtradas, (venda) => venda.categoria), [filtradas]);
  const porResponsavel = useMemo(
    () => agrupar(filtradas, (venda) => venda.responsavel || 'Equipe Divine'),
    [filtradas],
  );

  const maiorCategoria = Math.max(...porCategoria.map((item) => item.total), 1);
  const estoqueTotal = produtos.reduce(
    (soma, produto) => soma + (Number(produto.quantidadeEstoque) || 0),
    0,
  );
  const descricaoAmbiente =
    ambiente?.tipo === 'loja' ? 'Loja Divine Music' : ambiente?.nome || 'Todos os ambientes';

  const exportar = () => {
    const linhas = [
      ['Relatório de vendas — Divine Music'],
      ['Ambiente', descricaoAmbiente],
      ['Período', PERIODOS.find((opcao) => opcao.id === periodo)?.rotulo || 'Tudo'],
      [],
      ['Data', 'Produto', 'Categoria', 'Local', 'Responsável', 'Quantidade', 'Valor total'],
      ...filtradas.map((venda) => [
        venda.dataVenda,
        venda.produtoNome,
        venda.categoria,
        venda.local,
        venda.responsavel,
        venda.quantidade,
        Number(venda.valorTotal).toFixed(2).replace('.', ','),
      ]),
    ];

    baixarCsv(
      `vendas-divine-${descricaoAmbiente.toLowerCase().replace(/\s+/g, '-')}.csv`,
      linhas,
    );
  };

  return (
    <div className="psecao">
      <header className="psecao__topo">
        <div>
          <p className="psecao__eyebrow">Análise de {descricaoAmbiente}</p>
          <h2 className="psecao__titulo">Relatórios</h2>
          <p className="psecao__texto">
            Faturamento, itens e desempenho por local, categoria e responsável.
          </p>
        </div>
        <div className="psecao__acoes">
          <div className="pseg" role="group" aria-label="Período do relatório">
            {PERIODOS.map((opcao) => (
              <button
                key={opcao.id}
                type="button"
                className={`pseg__btn${periodo === opcao.id ? ' pseg__btn--ativo' : ''}`}
                aria-pressed={periodo === opcao.id}
                onClick={() => setPeriodo(opcao.id)}
              >
                {opcao.rotulo}
              </button>
            ))}
          </div>
          <button type="button" className="pbtn pbtn--ghost" onClick={exportar}>
            <Icone nome="download" tamanho={17} />
            Exportar CSV
          </button>
        </div>
      </header>

      <section className="pkpis" aria-label="Indicadores do relatório">
        <CartaoRelatorio
          icone="venda"
          rotulo="Faturamento"
          valor={formatarCompacto(faturamento)}
          nota={`${formatarBRL(faturamento)} no período`}
        />
        <CartaoRelatorio
          icone="relatorio"
          rotulo="Vendas"
          valor={formatarNumero(filtradas.length)}
          nota={`${formatarNumero(itens)} itens vendidos`}
        />
        <CartaoRelatorio
          icone="caixa"
          rotulo="Ticket médio"
          valor={formatarBRL(ticket)}
          nota="Valor médio por venda"
        />
        <CartaoRelatorio
          icone="barraca"
          rotulo="Estoque do ambiente"
          valor={formatarNumero(estoqueTotal)}
          nota={`${formatarNumero(produtos.length)} produtos visíveis`}
        />
      </section>

      <div className="pgrid pgrid--relatorio">
        <section className="pcard" aria-labelledby="titulo-categorias-relatorio">
          <header className="pcard__head">
            <div>
              <h2 id="titulo-categorias-relatorio" className="pcard__titulo">
                Vendas por categoria
              </h2>
              <p className="pcard__nota">Faturamento acumulado no período</p>
            </div>
          </header>

          {porCategoria.length ? (
            <ul className="pbarras">
              {porCategoria.map((item) => (
                <li key={item.chave} className="pbarras__item">
                  <div className="pbarras__topo">
                    <span className="pbarras__rotulo">{item.chave}</span>
                    <strong className="pbarras__valor">{formatarBRL(item.total)}</strong>
                  </div>
                  <div className="pbarras__trilho" aria-hidden="true">
                    <span
                      className="pbarras__fill"
                      style={{ width: `${Math.max(4, (item.total / maiorCategoria) * 100)}%` }}
                    />
                  </div>
                  <p className="pbarras__meta">
                    {formatarNumero(item.vendas)} vendas · {formatarNumero(item.itens)} itens
                  </p>
                </li>
              ))}
            </ul>
          ) : (
            <EstadoVazio>Nenhuma venda no período selecionado.</EstadoVazio>
          )}
        </section>

        <section className="pcard" aria-labelledby="titulo-locais-relatorio">
          <header className="pcard__head">
            <div>
              <h2 id="titulo-locais-relatorio" className="pcard__titulo">
                Por local
              </h2>
              <p className="pcard__nota">Loja e barracas no período</p>
            </div>
          </header>

          {porLocal.length ? (
            <div className="ptabela-wrap">
              <table className="ptabela">
                <thead>
                  <tr>
                    <th scope="col">Local</th>
                    <th scope="col" className="ptabela__num">
                      Vendas
                    </th>
                    <th scope="col" className="ptabela__num">
                      Itens
                    </th>
                    <th scope="col" className="ptabela__num">
                      Faturamento
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {porLocal.map((item) => (
                    <tr key={item.chave}>
                      <th scope="row">
                        <span className="pbadge pbadge--local">{item.chave}</span>
                      </th>
                      <td className="ptabela__num">{formatarNumero(item.vendas)}</td>
                      <td className="ptabela__num">{formatarNumero(item.itens)}</td>
                      <td className="ptabela__num">
                        <strong>{formatarBRL(item.total)}</strong>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <EstadoVazio>Nenhuma venda no período selecionado.</EstadoVazio>
          )}
        </section>
      </div>

      <div className="pgrid pgrid--relatorio">
        <section className="pcard" aria-labelledby="titulo-equipe-relatorio">
          <header className="pcard__head">
            <div>
              <h2 id="titulo-equipe-relatorio" className="pcard__titulo">
                Desempenho da equipe
              </h2>
              <p className="pcard__nota">Faturamento por responsável pela venda</p>
            </div>
          </header>

          {porResponsavel.length ? (
            <div className="ptabela-wrap">
              <table className="ptabela">
                <thead>
                  <tr>
                    <th scope="col">Responsável</th>
                    <th scope="col" className="ptabela__num">
                      Vendas
                    </th>
                    <th scope="col" className="ptabela__num">
                      Faturamento
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {porResponsavel.map((item) => (
                    <tr key={item.chave}>
                      <th scope="row">{item.chave}</th>
                      <td className="ptabela__num">{formatarNumero(item.vendas)}</td>
                      <td className="ptabela__num">
                        <strong>{formatarBRL(item.total)}</strong>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <EstadoVazio>Nenhuma venda no período selecionado.</EstadoVazio>
          )}
        </section>

        <section className="pcard" aria-labelledby="titulo-produtos-relatorio">
          <header className="pcard__head">
            <div>
              <h2 id="titulo-produtos-relatorio" className="pcard__titulo">
                Produtos mais vendidos
              </h2>
              <p className="pcard__nota">Top 6 por faturamento no período</p>
            </div>
          </header>

          <ProdutosTop vendas={filtradas} />
        </section>
      </div>
    </div>
  );
}

function ProdutosTop({ vendas }) {
  const itens = useMemo(() => {
    const mapa = new Map();
    for (const venda of vendas) {
      const chave = venda.produtoNome || 'Produto';
      const atual = mapa.get(chave) || { quantidade: 0, total: 0, categoria: venda.categoria };
      atual.quantidade += Number(venda.quantidade) || 0;
      atual.total += Number(venda.valorTotal) || 0;
      mapa.set(chave, atual);
    }
    return [...mapa.entries()]
      .map(([nome, dados]) => ({ nome, ...dados }))
      .sort((a, b) => b.total - a.total)
      .slice(0, 6);
  }, [vendas]);

  if (!itens.length) {
    return <EstadoVazio>Nenhuma venda no período selecionado.</EstadoVazio>;
  }

  return (
    <ul className="prank">
      {itens.map((item, indice) => (
        <li key={item.nome} className="prank__item">
          <span className="prank__posicao">{indice + 1}</span>
          <div className="prank__info">
            <strong>{item.nome}</strong>
            <span>
              {item.categoria} · {formatarNumero(item.quantidade)} un.
            </span>
          </div>
          <strong className="prank__valor">{formatarBRL(item.total)}</strong>
        </li>
      ))}
    </ul>
  );
}
