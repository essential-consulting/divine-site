import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import Logo from '../ui/Logo.jsx';
import NavMenu from './NavMenu.jsx';
import { useActiveSection } from '../../hooks/useActiveSection.js';
import { useScrolled } from '../../hooks/useScrolled.js';
import { useAccessibility } from '../../context/AccessibilityContext.jsx';
import './Header.css';

const SECOES = ['inicio', 'sobre', 'origem', 'visita', 'contato'];

export default function Header() {
  const [aberto, setAberto] = useState(false);
  const { pathname } = useLocation();
  const rolou = useScrolled();
  const naHome = pathname === '/';
  const secaoAtiva = useActiveSection(SECOES, naHome);
  const { tema } = useAccessibility();
  const logoClara = tema !== 'claro';

  useEffect(() => {
    setAberto(false);
  }, [pathname]);

  useEffect(() => {
    if (!aberto) return undefined;

    const aoTeclar = (event) => {
      if (event.key === 'Escape') setAberto(false);
    };
    const aoRedimensionar = () => {
      if (window.innerWidth > 960) setAberto(false);
    };

    document.addEventListener('keydown', aoTeclar);
    window.addEventListener('resize', aoRedimensionar);
    document.body.classList.add('menu-aberto');

    return () => {
      document.removeEventListener('keydown', aoTeclar);
      window.removeEventListener('resize', aoRedimensionar);
      document.body.classList.remove('menu-aberto');
    };
  }, [aberto]);

  return (
    <header
      className={`header${rolou ? ' header--rolou' : ''}${aberto ? ' header--aberto' : ''}`}
    >
      <div className="container header__inner">
        <Link to="/" className="header__brand" aria-label="Divine Music — ir para a página inicial">
          <Logo variant={logoClara ? 'light' : 'dark'} className="header__logo" />
        </Link>

        <button
          type="button"
          className="header__burger"
          aria-expanded={aberto}
          aria-controls="menu-principal"
          onClick={() => setAberto((v) => !v)}
        >
          <span className="header__burger-icon" aria-hidden="true">
            <span />
            <span />
          </span>
          <span className="header__burger-label">{aberto ? 'Fechar' : 'Menu'}</span>
        </button>

        <NavMenu
          id="menu-principal"
          open={aberto}
          activeSection={naHome ? secaoAtiva : null}
          onNavigate={() => setAberto(false)}
        />
      </div>
    </header>
  );
}
