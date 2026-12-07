import { useMemo, useState } from 'react';
import {
  EstadoVazio,
  Icone,
  Modal,
  STATUS_BARRACA,
  formatarBRL,
  formatarNumero,
  normalizar,
} from './comum.jsx';
import * as barracasService from '../../services/barracasService.js';

const FORM_VAZIO = { nome: '', responsavel: '', status: 'ATIVA', observacao: '' };

export default function Barracas({ barracas, vendas, recarregar }) {
  const [busca, setBusca] = useState('');
  const [modalAberto, setModalAberto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [form, setForm] = useState(FORM_VAZIO);
  const [estado, setEstado] = useState({ status: 'idle', mensagem: '' });

  const proximoNome = useMemo(() => {
    const usados = barracas
      .map((barraca) => Number(String(barraca.nome).match(/\d+/)?.[0]))
      .filter((numero) => Number.isFinite(numero));
    const proximo = usados.length ? Math.max(...usados) + 1 : 1;
    return `Barraca ${proximo}`;
  }, [barracas]);

  const resumoPorBarraca = useMemo(() => {
    const mapa = new Map();
    for (const venda of vendas) {
      if (normalizar(venda.local || '').startsWith('barraca')) {
        const chave = normalizar(venda.local);
        const atual = mapa.get(chave) || { total: 0, vendas: 0 };
        atual.total += Number(venda.valorTotal) || 0;
        atual.vendas += 1;
        mapa.set(chave, atual);
      }
    }
    return mapa;
  }, [vendas]);

  const filtradas = useMemo(() => {
    const termo = normalizar(busca);
    return barracas.filter(
      (barraca) =>
        !termo ||
        normalizar(barraca.nome).includes(termo) ||
        normalizar(barraca.responsavel).includes(termo) ||
        normalizar(barraca.observacao).includes(termo),
    );
  }, [barracas, busca]);

  const abrirNova = () => {
    setEditando(null);
    setForm({ ...FORM_VAZIO, nome: proximoNome });
    setEstado({ status: 'idle', mensagem: '' });
    setModalAberto(true);
  };

  const abrirEdicao = (barraca) => {
    setEditando(barraca);
    setForm({
      nome: barraca.nome || '',
      responsavel: barraca.responsavel || '',
      status: barraca.status || 'ATIVA',
      observacao: barraca.observacao || '',
    });
    setEstado({ status: 'idle', mensagem: '' });
    setModalAberto(true);
  };

  const alterar = (campo) => (event) => {
    setForm((atual) => ({ ...atual, [campo]: event.target.value }));
  };

  const salvar = async (event) => {
    event.preventDefault();

    if (!form.nome.trim() || !form.responsavel.trim()) {
      setEstado({ status: 'erro', mensagem: 'Informe o nome da barraca e o responsável.' });
      return;
    }

    setEstado({ status: 'enviando', mensagem: '' });

    const dados = {
      nome: form.nome.trim(),
      responsavel: form.responsavel.trim(),
      status: form.status,
      observacao: form.observacao.trim(),
    };

    try {
      if (editando) await barracasService.atualizar(editando.id, dados);
      else await barracasService.cadastrar(dados);

      await recarregar();
      setModalAberto(false);
      setEstado({
        status: 'sucesso',
        mensagem: editando ? 'Barraca atualizada.' : 'Barraca cadastrada.',
      });
    } catch (erro) {
      setEstado({ status: 'erro', mensagem: erro.message });
    }
  };

  const excluir = async (barraca) => {
    if (!window.confirm(`Excluir ${barraca.nome}? As vendas já registradas continuam no histórico.`))
      return;

    try {
      await barracasService.excluir(barraca.id);
      await recarregar();
      setEstado({ status: 'sucesso', mensagem: 'Barraca excluída.' });
    } catch (erro) {
      setEstado({ status: 'erro', mensagem: erro.message });
    }
  };

  const ativas = barracas.filter((barraca) => barraca.status !== 'INATIVA').length;

  return (
    <div className="psecao">
      <header className="psecao__topo">
        <div>
          <p className="psecao__eyebrow">Pontos de venda</p>
          <h2 className="psecao__titulo">Barracas</h2>
          <p className="psecao__texto">
            {formatarNumero(barracas.length)} cadastradas · {formatarNumero(ativas)} ativas para
            vendas
          </p>
        </div>
        <button type="button" className="pbtn pbtn--gold" onClick={abrirNova}>
          <Icone nome="mais" tamanho={18} />
          Nova barraca
        </button>
      </header>

      <div aria-live="polite">
        {estado.status === 'sucesso' && <p className="paviso paviso--ok">{estado.mensagem}</p>}
        {estado.status === 'erro' && !modalAberto && (
          <p className="paviso paviso--erro">{estado.mensagem}</p>
        )}
      </div>

      <div className="ptoolbar ptoolbar--solto">
        <label className="pcampo pcampo--busca">
          <span className="visually-hidden">Buscar barraca</span>
          <Icone nome="busca" tamanho={17} />
          <input
            type="search"
            placeholder="Buscar por nome, responsável ou observação"
            value={busca}
            onChange={(event) => setBusca(event.target.value)}
          />
        </label>
      </div>

      {filtradas.length ? (
        <ul className="pbarracas">
          {filtradas.map((barraca) => {
            const resumo = resumoPorBarraca.get(normalizar(barraca.nome)) || {
              total: 0,
              vendas: 0,
            };
            const ativa = barraca.status !== 'INATIVA';
            return (
              <li key={barraca.id} className={`pbarraca${ativa ? '' : ' pbarraca--inativa'}`}>
                <div className="pbarraca__topo">
                  <span className="pbarraca__icone" aria-hidden="true">
                    <Icone nome="barraca" tamanho={24} />
                  </span>
                  <span className={`pbadge ${ativa ? 'pbadge--ok' : 'pbadge--off'}`}>
                    {ativa ? 'Ativa' : 'Inativa'}
                  </span>
                </div>

                <h3 className="pbarraca__nome">{barraca.nome}</h3>
                <p className="pbarraca__responsavel">
                  <Icone nome="equipe" tamanho={15} />
                  {barraca.responsavel}
                </p>
                {barraca.observacao && <p className="pbarraca__obs">{barraca.observacao}</p>}

                <dl className="pbarraca__numeros">
                  <div>
                    <dt>Vendas</dt>
                    <dd>{formatarNumero(resumo.vendas)}</dd>
                  </div>
                  <div>
                    <dt>Faturamento</dt>
                    <dd>{formatarBRL(resumo.total)}</dd>
                  </div>
                </dl>

                <div className="pbarraca__acoes">
                  <button type="button" className="pbtn pbtn--ghost pbtn--pequeno" onClick={() => abrirEdicao(barraca)}>
                    <Icone nome="editar" tamanho={15} />
                    Editar
                  </button>
                  <button
                    type="button"
                    className="picon-btn picon-btn--perigo"
                    onClick={() => excluir(barraca)}
                    aria-label={`Excluir ${barraca.nome}`}
                  >
                    <Icone nome="lixeira" tamanho={16} />
                  </button>
                </div>
              </li>
            );
          })}
        </ul>
      ) : (
        <EstadoVazio>Nenhuma barraca encontrada. Cadastre a primeira para começar.</EstadoVazio>
      )}

      <Modal
        aberto={modalAberto}
        titulo={editando ? 'Editar barraca' : 'Nova barraca'}
        descricao="Barracas ativas aparecem na escolha de ambiente de quem tem acesso a barraca."
        onFechar={() => setModalAberto(false)}
      >
        <form className="pform" onSubmit={salvar}>
          <label className="pcampo pcampo--bloco pcampo--largo">
            <span>Nome da barraca</span>
            <input
              type="text"
              value={form.nome}
              onChange={alterar('nome')}
              placeholder="Barraca 1"
              required
            />
          </label>

          <label className="pcampo pcampo--bloco">
            <span>Responsável</span>
            <input
              type="text"
              value={form.responsavel}
              onChange={alterar('responsavel')}
              placeholder="Nome do responsável"
              required
            />
          </label>

          <label className="pcampo pcampo--bloco">
            <span>Status</span>
            <select value={form.status} onChange={alterar('status')}>
              {STATUS_BARRACA.map((opcao) => (
                <option key={opcao.valor} value={opcao.valor}>
                  {opcao.rotulo}
                </option>
              ))}
            </select>
          </label>

          <label className="pcampo pcampo--bloco pcampo--largo">
            <span>Observação (opcional)</span>
            <input
              type="text"
              value={form.observacao}
              onChange={alterar('observacao')}
              placeholder="Local, evento ou ponto de referência"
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
