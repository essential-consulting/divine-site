import Hero from '../components/sections/Hero.jsx';
import Marquee from '../components/sections/Marquee.jsx';
import Variedade from '../components/sections/Variedade.jsx';
import Missao from '../components/sections/Missao.jsx';
import Origem from '../components/sections/Origem.jsx';
import Visita from '../components/sections/Visita.jsx';
import Contato from '../components/sections/Contato.jsx';

export default function Home() {
  return (
    <>
      <Hero />
      <Marquee />
      <Variedade />
      <Missao />
      <Origem />
      <Visita />
      <Contato />
    </>
  );
}
