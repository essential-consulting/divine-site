import './AuthLayout.css';

// Estrutura das telas de Cadastro e Login: formulário de um lado, painel ilustrado do outro.
// mediaSide: lado em que fica o painel ('left' | 'right').
export default function AuthLayout({
  title,
  subtitle,
  eyebrow,
  media,
  mediaSide = 'right',
  asideEyebrow,
  asideTitle,
  children,
}) {
  return (
    <section className={`auth auth--midia-${mediaSide}`}>
      <div className="auth__painel">
        <div className="auth__card">
          {eyebrow && <p className="eyebrow auth__eyebrow">{eyebrow}</p>}
          <h1 className="auth__titulo">{title}</h1>
          {subtitle && <p className="auth__subtitulo">{subtitle}</p>}
          {children}
        </div>
      </div>

      <aside className="auth__midia" aria-hidden="true">
        <div className="auth__arte">{media}</div>
        <div className="auth__legenda">
          {asideEyebrow && <p className="auth__legenda-eyebrow">{asideEyebrow}</p>}
          {asideTitle && <p className="auth__legenda-titulo">{asideTitle}</p>}
        </div>
      </aside>
    </section>
  );
}
