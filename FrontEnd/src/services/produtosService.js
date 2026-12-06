import api from './api.js';

// Contratos conforme ProdutoController / DTOs do back-end.
// tipoAcesso: 'LOJA' | 'BARRACA' | 'AMBOS'.

/** GET /produtos → [{ id, nome, precoVenda, categoria, quantidadeEstoque, estoqueMinimo, tipoAcesso, imagemUrl }] */
export async function listar() {
  const { data } = await api.get('/produtos');
  return data;
}

/** GET /produtos/{id} */
export async function buscarPorId(id) {
  const { data } = await api.get(`/produtos/${id}`);
  return data;
}

/** POST /produtos → 201 */
export async function cadastrar({
  nome,
  precoVenda,
  categoria,
  quantidadeEstoque = 0,
  estoqueMinimo = 0,
  tipoAcesso = 'AMBOS',
  imagemUrl = null,
}) {
  const { data } = await api.post('/produtos', {
    nome,
    precoVenda,
    categoria,
    quantidadeEstoque,
    estoqueMinimo,
    tipoAcesso,
    imagemUrl,
  });
  return data;
}

/** PUT /produtos/{id} */
export async function atualizar(
  id,
  {
    nome,
    precoVenda,
    categoria,
    quantidadeEstoque = 0,
    estoqueMinimo = 0,
    tipoAcesso = 'AMBOS',
    imagemUrl = null,
  },
) {
  const { data } = await api.put(`/produtos/${id}`, {
    nome,
    precoVenda,
    categoria,
    quantidadeEstoque,
    estoqueMinimo,
    tipoAcesso,
    imagemUrl,
  });
  return data;
}

/** DELETE /produtos/{id} → 204 */
export async function excluir(id) {
  await api.delete(`/produtos/${id}`);
}
