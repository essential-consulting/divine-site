// Dados institucionais e de contato da loja.
// Tudo que é sensível a mudança vem de variáveis de ambiente (.env).
// Quando uma variável não está definida, o bloco correspondente não é exibido.
const env = import.meta.env;
const limpar = (valor) => (valor || '').trim();

export const loja = {
  nome: 'Divine Music',
  fundacao: 2010,
  endereco: limpar(env.VITE_LOJA_ENDERECO),
  telefone: limpar(env.VITE_LOJA_TELEFONE),
  whatsapp: limpar(env.VITE_LOJA_WHATSAPP),
  email: limpar(env.VITE_LOJA_EMAIL),
  horario: limpar(env.VITE_LOJA_HORARIO),
  instagram: limpar(env.VITE_LOJA_INSTAGRAM),
  facebook: limpar(env.VITE_LOJA_FACEBOOK),
};

export const anosDeHistoria = Math.max(0, new Date().getFullYear() - loja.fundacao);
