import { onlyDigits } from './masks.js';

// Regras do back-end (UsuarioRequestDto / LoginRequestDto):
// nome 3-100 caracteres, sobrenome obrigatório, telefone com exatamente 11 dígitos, e-mail válido.
// A regra de tamanho mínimo da senha é apenas do front-end (o back-end não define uma).
export const SENHA_MIN = 6;

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export function validateCadastro(v) {
  const e = {};
  const nome = v.nome.trim();

  if (!nome) e.nome = 'Informe seu nome.';
  else if (nome.length < 3) e.nome = 'O nome precisa ter pelo menos 3 letras.';
  else if (nome.length > 100) e.nome = 'O nome pode ter no máximo 100 caracteres.';

  if (!v.sobrenome.trim()) e.sobrenome = 'Informe seu sobrenome.';

  if (!v.email.trim()) e.email = 'Informe seu e-mail.';
  else if (!EMAIL_REGEX.test(v.email.trim())) {
    e.email = 'Informe um e-mail válido, como nome@exemplo.com.';
  }

  if (!v.telefone.trim()) e.telefone = 'Informe seu telefone.';
  else if (onlyDigits(v.telefone).length !== 11) {
    e.telefone = 'Digite o DDD e o número com 9 dígitos. Exemplo: (11) 91234-5678.';
  }

  if (!v.senha) e.senha = 'Crie uma senha.';
  else if (v.senha.length < SENHA_MIN) {
    e.senha = `A senha precisa ter pelo menos ${SENHA_MIN} caracteres.`;
  }

  if (!v.confirmarSenha) e.confirmarSenha = 'Repita a senha para confirmar.';
  else if (v.confirmarSenha !== v.senha) e.confirmarSenha = 'As senhas não são iguais.';

  return e;
}

export function validateLogin(v) {
  const e = {};
  if (!v.email.trim()) e.email = 'Informe seu e-mail.';
  else if (!EMAIL_REGEX.test(v.email.trim())) {
    e.email = 'Informe um e-mail válido, como nome@exemplo.com.';
  }
  if (!v.senha) e.senha = 'Informe sua senha.';
  return e;
}
