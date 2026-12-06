import { useMemo, useState } from 'react';
import {
  ACESSOS,
  CARGOS,
  EstadoVazio,
  Icone,
  Modal,
  SeloAcesso,
  SeloStatus,
  formatarData,
  formatarNumero,
  iniciaisDe,
  normalizar,
} from './comum.jsx';
import * as usuariosService from '../../services/usuariosService.js';

const FORM_VAZIO = {
  nome: '',
  sobrenome: '',
  telefone: '',
  email: '',
  senha: '',
  cargo: CARGOS[1],
  tipoAcesso: 'AMBOS',
  ativo: true,
};

export default function Funcionarios({ funcionarios, recarregar }) {
  const [busca, setBusca] = useState('');
  const [acesso, setAcesso] = useState('todos');
  const [modalAberto, setModalAberto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [form, setForm] = useState(FORM_VAZIO);
  const [estado, setEstado] = useState({ status: 'idle', mensagem: '' });

  const filtrados = useMemo(() => {
    const termo = normalizar(busca);
    return funcionarios.filter((funcionario) => {
      const combinaAcesso = acesso === 'todos' || funcionario.tipoAcesso === acesso;
      const combinaBusca =
        !termo ||
        normalizar(funcionario.nome).includes(termo) ||
        normalizar(funcionario.sobrenome).includes(termo) ||
        normalizar(funcionario.email).includes(termo) ||
        normalizar(funcionario.cargo).includes(termo);
      return combinaAcesso && combinaBusca;
    });
  }, [funcionarios, busca, acesso]);

  const abrirNovo = () => {
    setEditando(null);
    setForm(FORM_VAZIO);
    setEstado({ status: 'idle', mensagem: '' });
    setModalAberto(true);
  };

  const abrirEdicao = (funcionario) => {
    setEditando(funcionario);
    setForm({
      nome: funcionario.nome || '',
      sobrenome: funcionario.sobrenome || '',
      telefone: funcionario.telefone || '',
      email: funcionario.email || '',
      senha: '',
      cargo: funcionario.cargo || CARGOS[1],
      tipoAcesso: funcionario.tipoAcesso || 'AMBOS',
      ativo: funcionario.ativo !== false,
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

    if (!form.nome.trim() || !form.sobrenome.trim() || !form.email.trim()) {
      setEstado({ status: 'erro', mensagem: 'Preencha nome, sobrenome e e-mail.' });
      return;
    }

    if (!editando && form.senha.length < 6) {
      setEstado({ status: 'erro', mensagem: 'A senha inicial precisa ter ao menos 6 caracteres.' });
      return;
    }

    setEstado({ status: 'enviando', mensagem: '' });

    const dados = {
      nome: form.nome.trim(),
      sobrenome: form.sobrenome.trim(),
      telefone: form.telefone.trim(),
      email: form.email.trim(),
      cargo: form.cargo,
      tipoAcesso: form.tipoAcesso,
      ativo: form.ativo,
      ...(form.senha ? { senha: form.senha } : {}),
    };

    try {
      if (editando) await usuariosService.atualizarFuncionario(editando.id, dados);
      else await usuariosService.cadastrarFuncionario(dados);

      await recarregar();
      setModalAberto(false);
      setEstado({
        status: 'sucesso',
        mensagem: editando ? 'Funcionário atualizado.' : 'Funcionário cadastrado com acesso ao painel.',
      });
    } catch (erro) {
      setEstado({ status: 'erro', mensagem: erro.message });
    }
  };

  const excluir = async (funcionario) => {
    const nome = `${funcionario.nome} ${funcionario.sobrenome || ''}`.trim();
    if (!window.confirm(`Remover ${nome} da equipe? O acesso ao painel será encerrado.`)) return;

    try {
      await usuariosService.excluirFuncionario(funcionario.id);
      await recarregar();
      setEstado({ status: 'sucesso', mensagem: 'Funcionário removido.' });
    } catch (erro) {
      setEstado({ status: 'erro', mensagem: erro.message });
    }
  };

  return (
    <div className="psecao">
      <header className="psecao__topo">
        <div>
          <p className="psecao__eyebrow">Equipe e permissões</p>
          <h2 className="psecao__titulo">Funcionários</h2>
          <p className="psecao__texto">
            {formatarNumero(funcionarios.length)} pessoas cadastradas · acesso por loja, barraca ou
            ambos
          </p>
        </div>
        <button type="button" className="pbtn pbtn--gold" onClick={abrirNovo}>
          <Icone nome="mais" tamanho={18} />
          Cadastrar funcionário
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
            <span className="visually-hidden">Buscar funcionário</span>
            <Icone nome="busca" tamanho={17} />
            <input
              type="search"
              placeholder="Buscar por nome, e-mail ou cargo"
              value={busca}
              onChange={(event) => setBusca(event.target.value)}
            />
          </label>

          <label className="pcampo pcampo--select">
            <span className="visually-hidden">Filtrar por acesso</span>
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
          <ul className="pequipe">
            {filtrados.map((funcionario) => {
              const nomeCompleto = `${funcionario.nome} ${funcionario.sobrenome || ''}`.trim();
              return (
                <li key={funcionario.id} className="pequipe__item">
                  <span className="pequipe__avatar" aria-hidden="true">
                    {iniciaisDe(nomeCompleto)}
                  </span>
                  <div className="pequipe__info">
                    <strong>{nomeCompleto}</strong>
                    <span>{funcionario.email}</span>
                    <span className="pequipe__meta">
                      {funcionario.cargo || 'Colaborador(a)'}
                      {funcionario.telefone ? ` · ${funcionario.telefone}` : ''}
                    </span>
                  </div>
                  <div className="pequipe__selos">
                    <SeloAcesso tipo={funcionario.tipoAcesso} />
                    <SeloStatus status={funcionario.ativo} />
                    <span className="pequipe__data">
                      desde {formatarData(funcionario.dtCadastro)}
                    </span>
                  </div>
                  <span className="pacoes">
                    <button
                      type="button"
                      className="picon-btn"
                      onClick={() => abrirEdicao(funcionario)}
                      aria-label={`Editar ${nomeCompleto}`}
                    >
                      <Icone nome="editar" tamanho={17} />
                    </button>
                    <button
                      type="button"
                      className="picon-btn picon-btn--perigo"
                      onClick={() => excluir(funcionario)}
                      aria-label={`Excluir ${nomeCompleto}`}
                    >
                      <Icone nome="lixeira" tamanho={17} />
                    </button>
                  </span>
                </li>
              );
            })}
          </ul>
        ) : (
          <EstadoVazio>Nenhum funcionário encontrado com esses filtros.</EstadoVazio>
        )}
      </section>

      <Modal
        aberto={modalAberto}
        titulo={editando ? 'Editar funcionário' : 'Cadastrar funcionário'}
        descricao="O funcionário usa o e-mail e a senha para entrar no painel."
        onFechar={() => setModalAberto(false)}
        largura="wide"
      >
        <form className="pform" onSubmit={salvar}>
          <label className="pcampo pcampo--bloco">
            <span>Nome</span>
            <input type="text" value={form.nome} onChange={alterar('nome')} required />
          </label>

          <label className="pcampo pcampo--bloco">
            <span>Sobrenome</span>
            <input type="text" value={form.sobrenome} onChange={alterar('sobrenome')} required />
          </label>

          <label className="pcampo pcampo--bloco">
            <span>Telefone</span>
            <input
              type="tel"
              value={form.telefone}
              onChange={alterar('telefone')}
              placeholder="(11) 90000-0000"
            />
          </label>

          <label className="pcampo pcampo--bloco">
            <span>E-mail</span>
            <input type="email" value={form.email} onChange={alterar('email')} required />
          </label>

          <label className="pcampo pcampo--bloco">
            <span>Cargo</span>
            <select value={form.cargo} onChange={alterar('cargo')}>
              {CARGOS.map((cargo) => (
                <option key={cargo} value={cargo}>
                  {cargo}
                </option>
              ))}
            </select>
          </label>

          <label className="pcampo pcampo--bloco">
            <span>{editando ? 'Nova senha (opcional)' : 'Senha inicial'}</span>
            <input
              type="password"
              value={form.senha}
              onChange={alterar('senha')}
              minLength={editando ? undefined : 6}
              placeholder={editando ? 'Deixe em branco para manter' : 'Mínimo de 6 caracteres'}
              required={!editando}
              autoComplete="new-password"
            />
          </label>

          <fieldset className="pcampo pcampo--bloco pcampo--largo">
            <legend>Tipo de acesso</legend>
            <div className="pradios">
              {ACESSOS.map((opcao) => (
                <label key={opcao.valor} className="pradio">
                  <input
                    type="radio"
                    name="tipoAcessoFuncionario"
                    value={opcao.valor}
                    checked={form.tipoAcesso === opcao.valor}
                    onChange={alterar('tipoAcesso')}
                  />
                  <span>{opcao.rotulo}</span>
                </label>
              ))}
            </div>
          </fieldset>

          <label className="pcheck pcampo--largo">
            <input type="checkbox" checked={form.ativo} onChange={alterar('ativo')} />
            <span>Funcionário ativo — pode entrar no painel</span>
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
