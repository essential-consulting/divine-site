import api from './api.js';
import { withMessage } from '../utils/httpError.js';

// Contratos conforme UsuarioController / FuncionarioController e DTOs do back-end.

/** POST /usuarios/login (público) → { userId, nome, email, tipoUsuario, tipoAcesso, cargo, token } */
export async function login({ email, senha }) {
  try {
    const { data } = await api.post('/usuarios/login', { email, senha }, { skipAuthExpiry: true });
    return data;
  } catch (error) {
    throw withMessage(error, {
      401: 'E-mail ou senha incorretos. Confira os dados e tente novamente.',
    });
  }
}

/** POST /usuarios (público) → UsuarioResponseDto. O tipo e o status são definidos pelo back-end. */
export async function cadastrar({ nome, sobrenome, telefone, email, senha }) {
  try {
    const { data } = await api.post('/usuarios', { nome, sobrenome, telefone, email, senha });
    return data;
  } catch (error) {
    throw withMessage(error, {
      400: 'Não foi possível concluir o cadastro. Confira os dados — se você já tem conta, este e-mail pode estar cadastrado.',
    });
  }
}

/** GET /funcionarios → UsuarioResponseDto[] */
export async function listarFuncionarios() {
  const { data } = await api.get('/funcionarios');
  return data;
}

/** POST /funcionarios → 201 */
export async function cadastrarFuncionario(dados) {
  try {
    const { data } = await api.post('/funcionarios', dados);
    return data;
  } catch (error) {
    throw withMessage(error, {
      400: 'Não foi possível cadastrar o funcionário. Confira os dados e se o e-mail já está em uso.',
    });
  }
}

/** PUT /funcionarios/{id}. Senha em branco mantém a atual. */
export async function atualizarFuncionario(id, dados) {
  try {
    const { data } = await api.put(`/funcionarios/${id}`, dados);
    return data;
  } catch (error) {
    throw withMessage(error, {
      400: 'Não foi possível atualizar o funcionário. Confira os dados e se o e-mail já está em uso.',
    });
  }
}

/** DELETE /funcionarios/{id} → 204 */
export async function excluirFuncionario(id) {
  await api.delete(`/funcionarios/${id}`);
}
