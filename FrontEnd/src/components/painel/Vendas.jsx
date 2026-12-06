import { useMemo, useState } from 'react';
import {
  EstadoVazio,
  Icone,
  formatarBRL,
  formatarData,
  formatarNumero,
  hojeISO,
  normalizar,
} from './comum.jsx';
import * as vendasService from '../../services/vendasService.js';

function localDoAmbiente(ambiente) {
  if (ambiente?.tipo === 'barraca') return ambiente.nome;
  return 'Loja';
}

export default function Vendas({ vendas, produtos, ambiente, user, recarregar }) {
  const [produtoId, setProdutoId] = useState('');
  const [quantidade, setQuantidade] = useState('1');
  const [dataVenda, setDataVenda] = useState(hojeISO());
  const [busca, setBusca] = useState('');
  const [local, setLocal] = useState('todos');
  const [estado, setEstado] = useState({ status: 'idle', mensagem: '' });

  const localAtual = localDoAmbiente(ambiente);
  const disponiveis = useMemo(
    () => produtos.filter((produto) => Number(produto.quantidadeEstoque) > 0),
    [produtos],
  );

  const locais = useMemo(
    () => [...new Set(vendas.map((venda) => venda.local).filter(Boolean))].sort(),
    [vendas],
  );

  const filtradas = useMemo(() => {
    const termo = normalizar(busca);
    return vendas.filter((venda) => {
      const combinaLocal = local === 'todos' || venda.local === local;
      const combinaBusca =
        !termo ||
        normalizar(venda.produtoNome).includes(termo) ||
        normalizar(venda.categoria).includes(termo) ||
        normalizar(venda.responsavel).includes(termo);
      return combinaLocal && combinaBusca;
    });
  }, [vendas, busca, local]);

  const totalFiltrado = filtradas.reduce(
    (soma, venda) => soma + (Number(venda.valorTotal) || 0),
    0,
  );

  const registrar = async (event) => {
    event.preventDefault();
    const id = Number(produtoId);
    const qtd = Number(quantidade);

    if (!id || !Number.isInteger(qtd) || qtd < 1) {
      setEstado({
        status: 'erro',
        mensagem: 'Escolha um produto e informe uma quantidade inteira maior que zero.',
      });
      return;
    }

    setEstado({ status: 'enviando', mensagem: '' });

    try {
      await vendasService.cadastrar({
        produtoId: id,
        quantidade: qtd,
        dataVenda,
        local: localAtual,
        responsavel: user?.nome || 'Equipe Divine',
      });
      await recarregar();
      setProdutoId('');
      setQuantidade('1');
      setEstado({ status: 'sucesso', mensagem: `Venda registrada em ${localAtual}.` });
    } catch (erro) {
      setEstado({ status: 'erro', mensagem: erro.message });
    }
  };

  const produtoSelecionado = disponiveis.find((produto) => String(produto.id) === produtoId);

  return (
    <div className="psecao">
      <header className="psecao__topo">
        <div>
          <p className="psecao__eyebrow">Movimentações de {localAtual}</p>
          <h2 className="psecao__titulo">Vendas</h2>
          <p className="psecao__texto">
            {formatarNumero(vendas.length)} vendas neste ambiente · {formatarBRL(totalFiltrado)} no
            filtro atual
          </p>
        </div>
      </header>

      <div className="pgrid pgrid--venda">
        <section className="pcard" aria-labelledby="titulo-nova-venda">
          <header className="pcard__head">
            <div>
              <h2 id="titulo-nova-venda" className="pcard__titulo">
                Registrar venda
              </h2>
              <p className="pcard__nota">
                O estoque é atualizado automaticamente e a venda entra no relatório deste ambiente.
              </p>
            </div>
            <span className="pbadge pbadge--local">{localAtual}</span>
          </header>

          <form className="pform" onSubmit={registrar}>
            <label className="pcampo pcampo--bloco pcampo--largo">
              <span>Produto</span>
              <select value={produtoId} onChange={(event) => setProdutoId(event.target.value)}>
                <option value="">Selecione um produto</option>
                {disponiveis.map((produto) => (
                  <option key={produto.id} value={produto.id}>
                    {produto.nome} — {formatarNumero(produto.quantidadeEstoque)} un. ·{' '}
                    {formatarBRL(produto.precoVenda)}
                  </option>
                ))}
              </select>
            </label>

            <label className="pcampo pcampo--bloco">
              <span>Quantidade</span>
              <input
                type="number"
                min="1"
                step="1"
                inputMode="numeric"
                value={quantidade}
                onChange={(event) => setQuantidade(event.target.value)}
              />
            </label>

            <label className="pcampo pcampo--bloco">
              <span>Data</span>
              <input
                type="date"
                value={dataVenda}
                max={hojeISO()}
                onChange={(event) => setDataVenda(event.target.value)}
              />
            </label>

            <div className="pvenda-resumo pcampo--largo">
              <div>
                <span>Ambiente</span>
                <strong>{localAtual}</strong>
              </div>
              <div>
                <span>Responsável</span>
                <strong>{user?.nome || 'Equipe Divine'}</strong>
              </div>
              <div>
                <span>Total estimado</span>
                <strong>
                  {produtoSelecionado
                    ? formatarBRL(
                        Number(produtoSelecionado.precoVenda) * Math.max(1, Number(quantidade) || 1),
                      )
                    : '—'}
                </strong>
              </div>
            </div>

            {estado.status === 'erro' && <p className="paviso paviso--erro">{estado.mensagem}</p>}
            {estado.status === 'sucesso' && <p className="paviso paviso--ok">{estado.mensagem}</p>}

            <div className="pform__acoes pcampo--largo">
              <button
                type="submit"
                className="pbtn pbtn--gold"
                disabled={estado.status === 'enviando' || !disponiveis.length}
              >
                <Icone nome="venda" tamanho={17} />
                {estado.status === 'enviando' ? 'Registrando...' : 'Confirmar venda'}
              </button>
            </div>
          </form>

          {!disponiveis.length && (
            <p className="pcard__nota pcard__nota--alerta">
              Nenhum produto com estoque disponível neste ambiente.
            </p>
          )}
        </section>

        <section className="pcard" aria-labelledby="titulo-historico-vendas">
          <header className="pcard__head">
            <div>
              <h2 id="titulo-historico-vendas" className="pcard__titulo">
                Histórico
              </h2>
              <p className="pcard__nota">{formatarNumero(filtradas.length)} vendas listadas</p>
            </div>
            <span className="ppill">{formatarBRL(totalFiltrado)}</span>
          </header>

          <div className="ptoolbar ptoolbar--compacta">
            <label className="pcampo pcampo--busca">
              <span className="visually-hidden">Buscar venda</span>
              <Icone nome="busca" tamanho={17} />
              <input
                type="search"
                placeholder="Produto, categoria ou responsável"
                value={busca}
                onChange={(event) => setBusca(event.target.value)}
              />
            </label>
            {locais.length > 1 && (
              <label className="pcampo pcampo--select">
                <span className="visually-hidden">Filtrar por local</span>
                <select value={local} onChange={(event) => setLocal(event.target.value)}>
                  <option value="todos">Todos os locais</option>
                  {locais.map((nome) => (
                    <option key={nome} value={nome}>
                      {nome}
                    </option>
                  ))}
                </select>
              </label>
            )}
          </div>

          {filtradas.length ? (
            <div className="ptabela-wrap ptabela-wrap--rolavel">
              <table className="ptabela">
                <thead>
                  <tr>
                    <th scope="col">Item</th>
                    <th scope="col">Local</th>
                    <th scope="col">Responsável</th>
                    <th scope="col">Data</th>
                    <th scope="col" className="ptabela__num">
                      Qtd
                    </th>
                    <th scope="col" className="ptabela__num">
                      Total
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {filtradas.map((venda) => (
                    <tr key={venda.id}>
                      <th scope="row">
                        {venda.produtoNome}
                        <span className="ptabela__meta">{venda.categoria}</span>
                      </th>
                      <td>
                        <span className="pbadge pbadge--local">{venda.local || 'Loja'}</span>
                      </td>
                      <td>{venda.responsavel || 'Equipe Divine'}</td>
                      <td>{formatarData(venda.dataVenda)}</td>
                      <td className="ptabela__num">{formatarNumero(venda.quantidade)}</td>
                      <td className="ptabela__num">
                        <strong>{formatarBRL(venda.valorTotal)}</strong>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <EstadoVazio>Nenhuma venda encontrada com esses filtros.</EstadoVazio>
          )}
        </section>
      </div>
    </div>
  );
}
