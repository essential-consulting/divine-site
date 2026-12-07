import { useMemo, useState } from 'react';
import {
  ACESSOS,
  CATEGORIAS,
  Icone,
  Modal,
  EstadoVazio,
  SeloAcesso,
  formatarBRL,
  formatarNumero,
  normalizar,
  rotuloSituacao,
  situacaoProduto,
} from './comum.jsx';
import * as produtosService from '../../services/produtosService.js';

const FORM_VAZIO = {
  nome: '',
  categoria: CATEGORIAS[0],
  precoVenda: '',
  quantidadeEstoque: '',
  estoqueMinimo: '',
  tipoAcesso: 'AMBOS',
  imagemUrl: '',
};

function acessoPadrao(ambiente) {
  if (ambiente?.tipo === 'loja') return 'LOJA';
  if (ambiente?.tipo === 'barraca') return 'BARRACA';
  return 'AMBOS';
}

export default function Produtos({ produtos, ambiente, recarregar }) {
  const [busca, setBusca] = useState('');
  const [categoria, setCategoria] = useState('todas');
  const [acesso, setAcesso] = useState('todos');
  const [modalAberto, setModalAberto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [form, setForm] = useState(() => ({ ...FORM_VAZIO, tipoAcesso: acessoPadrao(ambiente) }));
  const [estado, setEstado] = useState({ status: 'idle', mensagem: '' });

  const categorias = useMemo(
    () => [...new Set(produtos.map((produto) => produto.categoria))].sort(),
    [produtos],
  );

  const filtrados = useMemo(() => {
    const termo = normalizar(busca);
    return produtos.filter((produto) => {
      const combinaCategoria = categoria === 'todas' || produto.categoria === categoria;
      const combinaAcesso = acesso === 'todos' || produto.tipoAcesso === acesso;
      const combinaBusca =
        !termo ||
        normalizar(produto.nome).includes(termo) ||
        normalizar(produto.categoria).includes(termo);
      return combinaCategoria && combinaAcesso && combinaBusca;
    });
  }, [produtos, busca, categoria, acesso]);

  const abrirNovo = () => {
    setEditando(null);
    setForm({ ...FORM_VAZIO, tipoAcesso: acessoPadrao(ambiente) });
    setEstado({ status: 'idle', mensagem: '' });
    setModalAberto(true);
  };

  const abrirEdicao = (produto) => {
    setEditando(produto);
    setForm({
      nome: produto.nome || '',
      categoria: produto.categoria || CATEGORIAS[0],
      precoVenda: String(produto.precoVenda ?? ''),
      quantidadeEstoque: String(produto.quantidadeEstoque ?? ''),
      estoqueMinimo: String(produto.estoqueMinimo ?? ''),
      tipoAcesso: produto.tipoAcesso || 'AMBOS',
      imagemUrl: produto.imagemUrl || '',
    });
    setEstado({ status: 'idle', mensagem: '' });
    setModalAberto(true);
  };

  const alterar = (campo) => (event) => {
    const valor = event.target.type === 'checkbox' ? event.target.checked : event.target.value;
    setForm((atual) => ({ ...atual, [campo]: valor }));
  };

  const salvar = async (event) => {
    event.preventDefault();
    const preco = Number(String(form.precoVenda).replace(',', '.'));
    const estoque = Number(form.quantidadeEstoque || 0);
    const minimo = Number(form.estoqueMinimo || 0);

    if (!form.nome.trim() || !Number.isFinite(preco) || preco <= 0) {
      setEstado({ status: 'erro', mensagem: 'Informe o nome e um preço maior que zero.' });
      return;
    }

    if (!Number.isInteger(estoque) || estoque < 0 || !Number.isInteger(minimo) || minimo < 0) {
      setEstado({ status: 'erro', mensagem: 'Os campos de estoque devem ser números inteiros.' });
      return;
    }

    const dados = {
      nome: form.nome.trim(),
      categoria: form.categoria,
      precoVenda: preco,
      quantidadeEstoque: estoque,
      estoqueMinimo: minimo,
      tipoAcesso: form.tipoAcesso,
      imagemUrl: form.imagemUrl.trim() || null,
    };

    setEstado({ status: 'enviando', mensagem: '' });

    try {
      if (editando) await produtosService.atualizar(editando.id, dados);
      else await produtosService.cadastrar(dados);

      await recarregar();
      setModalAberto(false);
      setEstado({
        status: 'sucesso',
        mensagem: editando ? 'Produto atualizado.' : 'Produto cadastrado com sucesso.',
      });
    } catch (erro) {
      setEstado({ status: 'erro', mensagem: erro.message });
    }
  };

  const excluir = async (produto) => {
    if (!window.confirm(`Excluir “${produto.nome}”? Essa ação não pode ser desfeita.`)) return;

    try {
      await produtosService.excluir(produto.id);
      await recarregar();
      setEstado({ status: 'sucesso', mensagem: 'Produto excluído.' });
    } catch (erro) {
      setEstado({ status: 'erro', mensagem: erro.message });
    }
  };

  const baixos = produtos.filter((produto) => situacaoProduto(produto) !== 'ok').length;

  return (
    <div className="psecao">
      <header className="psecao__topo">
        <div>
          <p className="psecao__eyebrow">Catálogo do ambiente</p>
          <h2 className="psecao__titulo">Produtos</h2>
          <p className="psecao__texto">
            {formatarNumero(produtos.length)} produtos visíveis
            {baixos > 0 ? ` · ${formatarNumero(baixos)} precisam de reposição` : ' · estoque em dia'}
          </p>
        </div>
        <button type="button" className="pbtn pbtn--gold" onClick={abrirNovo}>
          <Icone nome="mais" tamanho={18} />
          Cadastrar produto
        </button>
      </header>

      <div aria-live="polite">
        {estado.status === 'sucesso' && <p className="paviso paviso--ok">{estado.mensagem}</p>}
        {estado.status === 'erro' && !modalAberto && (
          <p className="paviso paviso--erro">{estado.mensagem}</p>
        )}
      </div>

      <section className="pcard">
        <header className="ptoolbar">
          <label className="pcampo pcampo--busca">
            <span className="visually-hidden">Buscar produto</span>
            <Icone nome="busca" tamanho={17} />
            <input
              type="search"
              placeholder="Buscar por nome ou categoria"
              value={busca}
              onChange={(event) => setBusca(event.target.value)}
            />
          </label>

          <label className="pcampo pcampo--select">
            <span className="visually-hidden">Filtrar por categoria</span>
            <select value={categoria} onChange={(event) => setCategoria(event.target.value)}>
              <option value="todas">Todas as categorias</option>
              {categorias.map((nome) => (
                <option key={nome} value={nome}>
                  {nome}
                </option>
              ))}
            </select>
          </label>

          <label className="pcampo pcampo--select">
            <span className="visually-hidden">Filtrar por ambiente</span>
            <select value={acesso} onChange={(event) => setAcesso(event.target.value)}>
              <option value="todos">Todos os acessos</option>
              {ACESSOS.map((opcao) => (
                <option key={opcao.valor} value={opcao.valor}>
                  {opcao.rotulo}
                </option>
              ))}
            </select>
          </label>
        </header>

        {filtrados.length ? (
          <div className="ptabela-wrap">
            <table className="ptabela">
              <thead>
                <tr>
                  <th scope="col">Produto</th>
                  <th scope="col">Categoria</th>
                  <th scope="col">Preço</th>
                  <th scope="col">Estoque</th>
                  <th scope="col">Acesso</th>
                  <th scope="col">Situação</th>
                  <th scope="col" className="ptabela__num">
                    Ações
                  </th>
                </tr>
              </thead>
              <tbody>
                {filtrados.map((produto) => {
                  const situacao = situacaoProduto(produto);
                  return (
                    <tr key={produto.id}>
                      <th scope="row">
                        <span className="pproduto">
                          <span className="pproduto__thumb" aria-hidden="true">
                            {produto.imagemUrl ? (
                              <img src={produto.imagemUrl} alt="" loading="lazy" />
                            ) : (
                              <Icone nome="caixa" tamanho={18} />
                            )}
                          </span>
                          <span>
                            {produto.nome}
                            <span className="ptabela__meta">#{produto.id}</span>
                          </span>
                        </span>
                      </th>
                      <td>{produto.categoria}</td>
                      <td>{formatarBRL(produto.precoVenda)}</td>
                      <td>
                        <strong>{formatarNumero(produto.quantidadeEstoque)}</strong>
                        <span className="ptabela__meta">
                          mín. {formatarNumero(produto.estoqueMinimo)}
                        </span>
                      </td>
                      <td>
                        <SeloAcesso tipo={produto.tipoAcesso} />
                      </td>
                      <td>
                        <span className={`pbadge pbadge--${situacao}`}>
                          {rotuloSituacao(situacao)}
                        </span>
                      </td>
                      <td className="ptabela__num">
                        <span className="pacoes">
                          <button
                            type="button"
                            className="picon-btn"
                            onClick={() => abrirEdicao(produto)}
                            aria-label={`Editar ${produto.nome}`}
                          >
                            <Icone nome="editar" tamanho={17} />
                          </button>
                          <button
                            type="button"
                            className="picon-btn picon-btn--perigo"
                            onClick={() => excluir(produto)}
                            aria-label={`Excluir ${produto.nome}`}
                          >
                            <Icone nome="lixeira" tamanho={17} />
                          </button>
                        </span>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        ) : (
          <EstadoVazio>
            Nenhum produto encontrado com esses filtros. Ajuste a busca ou cadastre um novo produto.
          </EstadoVazio>
        )}
      </section>

      <Modal
        aberto={modalAberto}
        titulo={editando ? 'Editar produto' : 'Cadastrar produto'}
        descricao="Preço, estoque e ambiente de venda ficam disponíveis para a equipe."
        onFechar={() => setModalAberto(false)}
        largura="wide"
      >
        <form className="pform" onSubmit={salvar}>
          <label className="pcampo pcampo--bloco pcampo--largo">
            <span>Nome do produto</span>
            <input
              type="text"
              value={form.nome}
              onChange={alterar('nome')}
              placeholder="Ex.: Véu de renda catedral"
              required
            />
          </label>

          <label className="pcampo pcampo--bloco">
            <span>Categoria</span>
            <select value={form.categoria} onChange={alterar('categoria')}>
              {CATEGORIAS.map((nome) => (
                <option key={nome} value={nome}>
                  {nome}
                </option>
              ))}
            </select>
          </label>

          <label className="pcampo pcampo--bloco">
            <span>Preço de venda (R$)</span>
            <input
              type="number"
              min="0.01"
              step="0.01"
              inputMode="decimal"
              value={form.precoVenda}
              onChange={alterar('precoVenda')}
              placeholder="0,00"
              required
            />
          </label>

          <label className="pcampo pcampo--bloco">
            <span>Estoque atual</span>
            <input
              type="number"
              min="0"
              step="1"
              inputMode="numeric"
              value={form.quantidadeEstoque}
              onChange={alterar('quantidadeEstoque')}
              placeholder="0"
            />
          </label>

          <label className="pcampo pcampo--bloco">
            <span>Estoque mínimo</span>
            <input
              type="number"
              min="0"
              step="1"
              inputMode="numeric"
              value={form.estoqueMinimo}
              onChange={alterar('estoqueMinimo')}
              placeholder="0"
            />
          </label>

          <fieldset className="pcampo pcampo--bloco pcampo--largo">
            <legend>Onde este produto é vendido?</legend>
            <div className="pradios">
              {ACESSOS.map((opcao) => (
                <label key={opcao.valor} className="pradio">
                  <input
                    type="radio"
                    name="tipoAcesso"
                    value={opcao.valor}
                    checked={form.tipoAcesso === opcao.valor}
                    onChange={alterar('tipoAcesso')}
                  />
                  <span>{opcao.rotulo}</span>
                </label>
              ))}
            </div>
          </fieldset>

          <label className="pcampo pcampo--bloco pcampo--largo">
            <span>Foto do produto (opcional)</span>
            <input
              type="url"
              value={form.imagemUrl}
              onChange={alterar('imagemUrl')}
              placeholder="https://..."
            />
          </label>

          {estado.status === 'erro' && <p className="paviso paviso--erro">{estado.mensagem}</p>}

          <div className="pform__acoes">
            <button type="button" className="pbtn pbtn--ghost" onClick={() => setModalAberto(false)}>
              Cancelar
            </button>
            <button type="submit" className="pbtn pbtn--gold" disabled={estado.status === 'enviando'}>
              {estado.status === 'enviando' ? 'Salvando...' : editando ? 'Salvar alterações' : 'Cadastrar'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
