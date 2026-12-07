import Button from '../components/ui/Button.jsx';
import './Painel.css';

export default function NaoEncontrada() {
  return (
    <section className="painel" aria-labelledby="nao-encontrada-titulo">
      <div className="container painel__box">
        <p className="eyebrow painel__eyebrow">Erro 404</p>
        <h1 id="nao-encontrada-titulo" className="painel__titulo">
          Página não encontrada
        </h1>
        <p className="painel__texto">
          O endereço que você acessou não existe ou foi alterado. Volte ao início para continuar
          navegando.
        </p>
        <div className="painel__acoes">
          <Button to="/">Voltar ao início</Button>
        </div>
      </div>
    </section>
  );
}
