import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Logo from '../components/ui/Logo.jsx';
import Alert from '../components/ui/Alert.jsx';
import Spinner from '../components/ui/Spinner.jsx';
import { useAuth } from '../hooks/useAuth.js';
import { useAccessibility } from '../context/AccessibilityContext.jsx';
import * as produtosService from '../services/produtosService.js';
import * as vendasService from '../services/vendasService.js';
import * as barracasService from '../services/barracasService.js';
import * as usuariosService from '../services/usuariosService.js';
import SeletorAmbiente from '../components/painel/SeletorAmbiente.jsx';
import VisaoMacro from '../components/painel/VisaoMacro.jsx';
import Produtos from '../components/painel/Produtos.jsx';
import Vendas from '../components/painel/Vendas.jsx';
import Funcionarios from '../components/painel/Funcionarios.jsx';
import Barracas from '../components/painel/Barracas.jsx';
import Relatorios from '../components/painel/Relatorios.jsx';
import Configuracao from '../components/painel/Configuracao.jsx';
import {
  Icone,
  formatarDataLonga,
  iniciaisDe,
  produtoNoAmbiente,
  situacaoProduto,
  vendaNoAmbiente,
} from '../components/painel/comum.jsx';
import './Painel.css';

const TITULOS = {
  macro: 'Visão macro',
  produtos: 'Produtos',
  vendas: 'Vendas',
  funcionarios: 'Funcionários',
  barracas: 'Barracas',
  relatorios: 'Relatórios',
  configuracao: 'Configuração',
};

export default function Painel() {
  const { user, ambiente, escolherAmbiente, logout } = useAuth();
  const { tema } = useAccessibility();
  const logoClara = tema !== 'claro';
  const navigate = useNavigate();
  const [secao, setSecao] = useState('macro');
  const [menuAberto, setMenuAberto] = useState(false);
  const [dados, setDados] = useState({
    status: 'carregando',
    produtos: [],
    vendas: [],
    barracas: [],
    funcionarios: [],
    erro: null,
  });
  const tituloRef = useRef(null);

  const carregar = useCallback(async () => {
    setDados((atual) => ({
      ...atual,
      status: atual.produtos.length ? 'atualizando' : 'carregando',
      erro: null,
    }));

    try {
      const [produtos, vendas, barracas, funcionarios] = await Promise.all([
        produtosService.listar(),
        vendasService.listar(),
        barracasService.listar(),
        usuariosService.listarFuncionarios(),
      ]);

      setDados({ status: 'pronto', produtos, vendas, barracas, funcionarios, erro: null });
    } catch (erro) {
      setDados((atual) => ({ ...atual, status: 'erro', erro }));
    }
  }, []);

  useEffect(() => {
    carregar();
  }, [carregar]);

  const tipoAcesso = user?.tipoAcesso || 'AMBOS';
  const podeLoja = tipoAcesso === 'LOJA' || tipoAcesso === 'AMBOS';
  const podeBarraca = tipoAcesso === 'BARRACA' || tipoAcesso === 'AMBOS';
  const podeEquipe = user?.tipoUsuario === 'ADMIN' || tipoAcesso === 'AMBOS';

  // Quem tem acesso único entra direto no ambiente correspondente.
  useEffect(() => {
    if (dados.status === 'carregando' || dados.status === 'erro' || ambiente) return;

    if (tipoAcesso === 'LOJA') {
      escolherAmbiente({ tipo: 'loja' });
      return;
    }

    if (tipoAcesso === 'BARRACA') {
      const ativa = dados.barracas.find((barraca) => barraca.status !== 'INATIVA');
      if (ativa) {
        escolherAmbiente({ tipo: 'barraca', barracaId: ativa.id, nome: ativa.nome });
      }
    }
  }, [dados.status, dados.barracas, ambiente, tipoAcesso, escolherAmbiente]);

  // Se a barraca escolhida for excluída, volta para a seleção de ambiente.
  useEffect(() => {
    if (dados.status === 'carregando' || dados.status === 'erro') return;
    if (ambiente?.tipo !== 'barraca') return;

    const existe = dados.barracas.some((barraca) => barraca.id === ambiente.barracaId);
    if (!existe) escolherAmbiente(null);
  }, [dados.status, dados.barracas, ambiente, escolherAmbiente]);

  useEffect(() => {
    if (!menuAberto) return undefined;

    const aoTeclar = (event) => {
      if (event.key === 'Escape') setMenuAberto(false);
    };

    document.addEventListener('keydown', aoTeclar);
    document.body.classList.add('menu-aberto');

    return () => {
      document.removeEventListener('keydown', aoTeclar);
      document.body.classList.remove('menu-aberto');
    };
  }, [menuAberto]);

  useEffect(() => {
    tituloRef.current?.focus({ preventScroll: true });
  }, [secao]);

  const secoes = useMemo(() => {
    const lista = [
      { id: 'macro', rotulo: 'Visão macro', icone: 'macro' },
      { id: 'produtos', rotulo: 'Produtos', icone: 'caixa' },
      { id: 'vendas', rotulo: 'Vendas', icone: 'venda' },
    ];

    if (podeEquipe) lista.push({ id: 'funcionarios', rotulo: 'Funcionários', icone: 'equipe' });
    if (podeBarraca) lista.push({ id: 'barracas', rotulo: 'Barracas', icone: 'barraca' });

    lista.push({ id: 'relatorios', rotulo: 'Relatórios', icone: 'relatorio' });
    lista.push({ id: 'configuracao', rotulo: 'Configuração', icone: 'ajustes' });

    return lista;
  }, [podeEquipe, podeBarraca]);

  useEffect(() => {
    if (!secoes.some((item) => item.id === secao)) setSecao('macro');
  }, [secoes, secao]);

  const produtosVisiveis = useMemo(
    () => dados.produtos.filter((produto) => produtoNoAmbiente(produto, ambiente)),
    [dados.produtos, ambiente],
  );

  const vendasVisiveis = useMemo(
    () => (ambiente ? dados.vendas.filter((venda) => vendaNoAmbiente(venda, ambiente)) : dados.vendas),
    [dados.vendas, ambiente],
  );

  const baixos = produtosVisiveis.filter(
    (produto) => situacaoProduto(produto) !== 'ok',
  ).length;

  const sair = () => {
    logout();
    navigate('/login', { replace: true });
  };

  const irPara = (id) => {
    setSecao(id);
    setMenuAberto(false);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const trocarAmbiente = () => {
    escolherAmbiente(null);
    setMenuAberto(false);
  };

  const pronto = dados.status !== 'carregando' && dados.status !== 'erro';
  const primeiroNome = (user?.nome || 'colaborador').split(/\s+/)[0];
  const iniciais = iniciaisDe(user?.nome);
  const ambienteNome =
    ambiente?.tipo === 'loja' ? 'Loja Divine Music' : ambiente?.nome || 'Selecionar ambiente';

  if (dados.status === 'carregando') {
    return (
      <div className="pcarregando">
        <Logo variant={logoClara ? 'light' : 'dark'} className="pcarregando__logo" />
        <Spinner />
        <p>Carregando os dados do painel...</p>
      </div>
    );
  }

  if (dados.status === 'erro') {
    return (
      <div className="pcarregando">
        <Logo variant={logoClara ? 'light' : 'dark'} className="pcarregando__logo" />
        <Alert variant="error">
          {dados.erro?.message ||
            'Não foi possível carregar os dados. Verifique a conexão com a API.'}
        </Alert>
        <div className="pform__acoes pform__acoes--inicio">
          <button type="button" className="pbtn pbtn--gold" onClick={carregar}>
            Tentar novamente
          </button>
          <button type="button" className="pbtn pbtn--ghost" onClick={sair}>
            Sair da conta
          </button>
        </div>
      </div>
    );
  }

  const aguardandoBarraca =
    tipoAcesso === 'BARRACA' && dados.barracas.some((barraca) => barraca.status !== 'INATIVA');

  if (!ambiente && !aguardandoBarraca) {
    return (
      <SeletorAmbiente
        user={user}
        barracas={dados.barracas}
        onEscolher={escolherAmbiente}
        onSair={sair}
      />
    );
  }

  return (
    <>
      <a className="skip-link" href="#dash-conteudo">
        Pular para o conteúdo
      </a>

      <div className={`dash${menuAberto ? ' dash--menu-aberto' : ''}`}>
        <button
          type="button"
          className="dash__overlay"
          aria-label="Fechar menu"
          tabIndex={-1}
          onClick={() => setMenuAberto(false)}
        />

        <aside className="dash__sidebar" id="dash-menu" aria-label="Menu do painel">
          <div className="dash__marca">
            <Link to="/painel" aria-label="Divine Music — painel" className="dash__logo-link">
              <Logo variant="light" className="dash__logo" />
            </Link>
            <span className="dash__marca-tag">Painel</span>
          </div>

          <div className="dash__ambiente">
            <span className="dash__ambiente-rotulo">Ambiente atual</span>
            <div className="dash__ambiente-caixa">
              <Icone nome={ambiente?.tipo === 'loja' ? 'loja' : 'barraca'} tamanho={18} />
              <div>
                <strong>{ambienteNome}</strong>
                <span>{user?.cargo || 'Colaborador(a)'}</span>
              </div>
            </div>
            {tipoAcesso === 'AMBOS' && (
              <button type="button" className="dash__ambiente-trocar" onClick={trocarAmbiente}>
                <Icone nome="trocar" tamanho={15} />
                Trocar ambiente
              </button>
            )}
          </div>

          <nav className="dash__nav" aria-label="Seções do painel">
            <p className="dash__nav-rotulo">Gestão</p>
            <ul className="dash__nav-lista">
              {secoes.map((item) => (
                <li key={item.id}>
                  <button
                    type="button"
                    className={`dash__nav-btn${secao === item.id ? ' dash__nav-btn--ativo' : ''}`}
                    aria-current={secao === item.id ? 'page' : undefined}
                    onClick={() => irPara(item.id)}
                  >
                    <Icone nome={item.icone} tamanho={19} />
                    <span>{item.rotulo}</span>
                    {item.id === 'produtos' && baixos > 0 && (
                      <span className="dash__nav-badge" aria-hidden="true">
                        {baixos}
                      </span>
                    )}
                  </button>
                </li>
              ))}
            </ul>
          </nav>

          <div className="dash__usuario">
            <span className="dash__avatar" aria-hidden="true">
              {iniciais}
            </span>
            <div className="dash__usuario-info">
              <strong>{user?.nome || 'Colaborador'}</strong>
              <span>{user?.email || '—'}</span>
            </div>
            <button type="button" className="dash__sair-icone" onClick={sair} aria-label="Sair da conta">
              <Icone nome="sair" tamanho={19} />
            </button>
          </div>
        </aside>

        <div className="dash__principal">
          <header className="dash__topbar">
            <button
              type="button"
              className="dash__menu-btn"
              aria-expanded={menuAberto}
              aria-controls="dash-menu"
              onClick={() => setMenuAberto((valor) => !valor)}
            >
              <Icone nome="menu" tamanho={20} />
              <span>Menu</span>
            </button>

            <div className="dash__topbar-texto">
              <p className="dash__saudacao">
                Olá, {primeiroNome} <span aria-hidden="true">·</span> {formatarDataLonga()}
              </p>
              <h1 className="dash__titulo" id="dash-titulo" ref={tituloRef} tabIndex={-1}>
                {TITULOS[secao] || 'Painel'}
              </h1>
            </div>

            <div className="dash__topbar-acoes">
              <span className="dash__status">
                <span className="dash__status-ponto" aria-hidden="true" />
                {dados.status === 'atualizando' ? 'Sincronizando' : 'Dados ao vivo'}
              </span>
              <span className="dash__ambiente-chip">
                <Icone nome={ambiente?.tipo === 'loja' ? 'loja' : 'barraca'} tamanho={15} />
                {ambienteNome}
              </span>
              <button
                type="button"
                className="pbtn pbtn--gold pbtn--pequeno dash__cta-venda"
                onClick={() => irPara('vendas')}
              >
                <Icone nome="venda" tamanho={16} />
                Nova venda
              </button>
            </div>
          </header>

          <main id="dash-conteudo" className="dash__conteudo" tabIndex={-1}>
            {secao === 'macro' && (
              <VisaoMacro
                produtos={produtosVisiveis}
                vendas={vendasVisiveis}
                barracas={dados.barracas}
                ambiente={ambiente}
                user={user}
                irPara={irPara}
              />
            )}

            {secao === 'produtos' && (
              <Produtos
                produtos={produtosVisiveis}
                ambiente={ambiente}
                recarregar={carregar}
              />
            )}

            {secao === 'vendas' && (
              <Vendas
                vendas={vendasVisiveis}
                produtos={produtosVisiveis}
                ambiente={ambiente}
                user={user}
                recarregar={carregar}
              />
            )}

            {secao === 'funcionarios' && (
              <Funcionarios funcionarios={dados.funcionarios} recarregar={carregar} />
            )}

            {secao === 'barracas' && (
              <Barracas
                barracas={dados.barracas}
                vendas={dados.vendas}
                recarregar={carregar}
              />
            )}

            {secao === 'relatorios' && (
              <Relatorios
                vendas={vendasVisiveis}
                produtos={produtosVisiveis}
                ambiente={ambiente}
              />
            )}

            {secao === 'configuracao' && (
              <Configuracao
                user={user}
                ambiente={ambiente}
                barracas={dados.barracas}
                onEscolher={escolherAmbiente}
                sair={sair}
              />
            )}

            <p className="dash__rodape">
              <span>{TITULOS[secao] || 'Painel'}</span> · Divine Music · dados sincronizados com a
              API
            </p>
          </main>
        </div>
      </div>
    </>
  );
}
