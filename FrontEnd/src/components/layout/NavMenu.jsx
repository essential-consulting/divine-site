import { useCallback, useEffect, useLayoutEffect, useRef } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth.js';
import Button from '../ui/Button.jsx';
import './NavMenu.css';

const ITENS = [
  { id: 'inicio', rotulo: 'Início', to: '/' },
  { id: 'sobre', rotulo: 'A loja', to: '/#sobre' },
  { id: 'origem', rotulo: 'Origem', to: '/#origem' },
  { id: 'visita', rotulo: 'Visita', to: '/#visita' },
  { id: 'contato', rotulo: 'Contato', to: '/#contato' },
];

export default function NavMenu({ id, open, activeSection, onNavigate }) {
  const { isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();
  const listaRef = useRef(null);
  const indicadorRef = useRef(null);
  const linksRef = useRef({});

  const sair = () => {
    onNavigate?.();
    logout();
    navigate('/');
  };

  // Move a linha indicadora até o item ativo, com base na posição real do link.
  const posicionarIndicador = useCallback(() => {
    const indicador = indicadorRef.current;
    const lista = listaRef.current;
    if (!indicador || !lista) return;

    const alvo = activeSection ? linksRef.current[activeSection] : null;
    if (!alvo) {
      indicador.style.opacity = '0';
      return;
    }

    const listaRect = lista.getBoundingClientRect();
    const alvoRect = alvo.getBoundingClientRect();
    indicador.style.width = `${alvoRect.width}px`;
    indicador.style.transform = `translateX(${alvoRect.left - listaRect.left}px)`;
    indicador.style.opacity = '1';
  }, [activeSection]);

  useLayoutEffect(() => {
    posicionarIndicador();
  }, [posicionarIndicador, open]);

  useEffect(() => {
    const aoRedimensionar = () => posicionarIndicador();
    window.addEventListener('resize', aoRedimensionar);
    if (document.fonts?.ready) document.fonts.ready.then(posicionarIndicador);
    return () => window.removeEventListener('resize', aoRedimensionar);
  }, [posicionarIndicador]);

  const registrarLink = (chave) => (el) => {
    if (el) linksRef.current[chave] = el;
    else delete linksRef.current[chave];
  };

  return (
    <nav id={id} className={`nav${open ? ' nav--open' : ''}`} aria-label="Principal">
      <ul className="nav__list" ref={listaRef}>
        {ITENS.map((item) => {
          const ativo = activeSection === item.id;
          return (
            <li key={item.id}>
              <Link
                ref={registrarLink(item.id)}
                to={item.to}
                className={`nav__link${ativo ? ' nav__link--ativo' : ''}`}
                aria-current={ativo ? 'true' : undefined}
                onClick={onNavigate}
              >
                {item.rotulo}
              </Link>
            </li>
          );
        })}

        {isAuthenticated ? (
          <>
            <li className="nav__cta">
              <NavLink to="/painel" className="nav__link nav__link--painel" onClick={onNavigate}>
                Painel
              </NavLink>
            </li>
            <li className="nav__cta">
              <Button variant="secondary" onClick={sair}>
                Sair
              </Button>
            </li>
          </>
        ) : (
          <>
            <li className="nav__cta">
              <NavLink to="/login" className="nav__link nav__link--entrar" onClick={onNavigate}>
                Entrar
              </NavLink>
            </li>
            <li className="nav__cta">
              <Button to="/cadastro" onClick={onNavigate}>
                Cadastrar
              </Button>
            </li>
          </>
        )}

        <li className="nav__indicador" ref={indicadorRef} aria-hidden="true" />
      </ul>
    </nav>
  );
}
