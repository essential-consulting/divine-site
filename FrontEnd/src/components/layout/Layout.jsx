import { Outlet, useLocation } from 'react-router-dom';
import Header from './Header.jsx';
import Footer from './Footer.jsx';
import ScrollToHash from './ScrollToHash.jsx';
import { useReveal } from '../../hooks/useReveal.js';

export default function Layout() {
  const { pathname } = useLocation();
  useReveal(pathname);

  return (
    <>
      <ScrollToHash />
      <a className="skip-link" href="#conteudo">
        Pular para o conteúdo
      </a>
      <Header />
      <main id="conteudo" tabIndex={-1}>
        <Outlet />
      </main>
      <Footer />
    </>
  );
}
