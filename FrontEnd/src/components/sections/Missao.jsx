import './Missao.css';

const PILARES = [
  {
    titulo: 'Qualidade',
    texto: 'Produtos escolhidos um a um, para acompanhar você nos cultos e no dia a dia com durabilidade e bom gosto.',
  },
  {
    titulo: 'Bom preço',
    texto: 'Qualidade não precisa pesar no bolso. Esse é o nosso compromisso com cada pessoa que nos visita.',
  },
  {
    titulo: 'Comunidade',
    texto: 'A comunidade é o que mais importa. Cada pessoa é atendida com respeito, paciência e atenção.',
  },
];

export default function Missao() {
  return (
    <section className="missao surface-dark grain" aria-labelledby="missao-titulo">
      <div className="container missao__inner">
        <div className="missao__topo">
          <p className="eyebrow reveal">Nossa missão</p>
          <h2 id="missao-titulo" className="missao__declaracao reveal" style={{ '--reveal-delay': '80ms' }}>
            Levar produtos de qualidade para todos, por um <em>justo preço</em> — com o cuidado
            que cada história merece.
          </h2>
        </div>

        <div className="missao__corpo">
          <div className="missao__texto reveal" style={{ '--reveal-delay': '120ms' }}>
            <p>
              A Divine Music existe para servir. Reunimos artigos religiosos que unem beleza,
              conforto e significado, para que ninguém precise abrir mão do cuidado em nenhum
              momento da vida.
            </p>
            <p>
              Mais do que uma loja, queremos ser um ponto de encontro da comunidade: um lugar
              de conversa, acolhimento e confiança.
            </p>
          </div>

          <dl className="missao__pilares">
            {PILARES.map((pilar, indice) => (
              <div
                key={pilar.titulo}
                className="missao__pilar reveal"
                style={{ '--reveal-delay': `${indice * 90}ms` }}
              >
                <dt>
                  <span className="missao__pilar-numero" aria-hidden="true">
                    {String(indice + 1).padStart(2, '0')}
                  </span>
                  {pilar.titulo}
                </dt>
                <dd>{pilar.texto}</dd>
              </div>
            ))}
          </dl>
        </div>
      </div>
    </section>
  );
}
