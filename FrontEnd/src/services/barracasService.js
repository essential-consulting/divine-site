import api from './api.js';
import { withMessage } from '../utils/httpError.js';

// Contratos conforme BarracaController / DTOs do back-end.

/** GET /barracas → [{ id, nome, responsavel, status, observacao }] */
export async function listar() {
  const { data } = await api.get('/barracas');
  return data;
}

/** POST /barracas → 201 */
export async function cadastrar({ nome, responsavel, status = 'ATIVA', observacao = '' }) {
  try {
    const { data } = await api.post('/barracas', { nome, responsavel, status, observacao });
    return data;
  } catch (error) {
    throw withMessage(error, {
      400: 'Não foi possível cadastrar a barraca. Confira os dados e se o nome já está em uso.',
    });
  }
}

/** PUT /barracas/{id} */
export async function atualizar(id, { nome, responsavel, status = 'ATIVA', observacao = '' }) {
  try {
    const { data } = await api.put(`/barracas/${id}`, { nome, responsavel, status, observacao });
    return data;
  } catch (error) {
    throw withMessage(error, {
      400: 'Não foi possível atualizar a barraca. Confira os dados e se o nome já está em uso.',
    });
  }
}

/** DELETE /barracas/{id} → 204 */
export async function excluir(id) {
  await api.delete(`/barracas/${id}`);
}
