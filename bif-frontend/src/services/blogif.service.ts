import type { ChamadoFiltroDTO, ChamadoRequestDTO, ChamadoResponseDTO, ChamadoRespostaRequestDTO } from '../dtos/chamado.dto';
import type { ComentarioRequestDTO, ComentarioResponseDTO } from '../dtos/comentario.dto';
import type { PageResponseDTO, PostagemDetalheResponseDTO, PostagemFiltroDTO, PostagemResumoResponseDTO } from '../dtos/postagem.dto';
import type { PostagemRequestDTO } from '../dtos/postagem.dto';
import type { TagRequestDTO, TagResponseDTO } from '../dtos/tag.dto';
import type { AuthResponseDTO, LoginRequestDTO, UsuarioRequestDTO, UsuarioResponseDTO } from '../dtos/usuario.dto';
import { BlogifMapper } from '../mappers/blogif.mapper';
import { httpClient } from './http-client';

function buildQuery(params: Record<string, string | number | boolean | undefined>): string {
  const entries = Object.entries(params).filter(
    (entry): entry is [string, string | number | boolean] => entry[1] !== undefined && entry[1] !== '',
  );
  if (entries.length === 0) return '';
  return '?' + entries.map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(String(v))}`).join('&');
}

// ── Auth ──

export async function login(dto: LoginRequestDTO): Promise<AuthResponseDTO> {
  return httpClient.post<AuthResponseDTO>('/auth/login', BlogifMapper.serializeLoginRequest(dto));
}

export async function logout(): Promise<void> {
  await httpClient.post<void>('/auth/logout', undefined, true);
}

// ── Usuários ──

export async function cadastrarUsuario(dto: UsuarioRequestDTO): Promise<UsuarioResponseDTO> {
  return httpClient.post<UsuarioResponseDTO>('/usuarios', BlogifMapper.serializeUsuarioRequest(dto));
}

export async function obterPerfilAtual(): Promise<UsuarioResponseDTO> {
  return httpClient.get<UsuarioResponseDTO>('/usuarios/me', true);
}

export async function atualizarUsuario(id: number, dto: UsuarioRequestDTO): Promise<UsuarioResponseDTO> {
  return httpClient.put<UsuarioResponseDTO>(`/usuarios/${id}`, BlogifMapper.serializeUsuarioRequest(dto), true);
}

export async function excluirUsuario(id: number): Promise<void> {
  await httpClient.delete(`/usuarios/${id}`, true);
}

export async function promoverAdmin(id: number): Promise<UsuarioResponseDTO> {
  return httpClient.patch<UsuarioResponseDTO>(`/usuarios/${id}/promover-admin`, true);
}

// ── Tags ──

export async function listarTags(): Promise<TagResponseDTO[]> {
  return httpClient.get<TagResponseDTO[]>('/tags');
}

export async function criarTag(dto: TagRequestDTO): Promise<TagResponseDTO> {
  return httpClient.post<TagResponseDTO>('/tags', BlogifMapper.serializeTagRequest(dto), true);
}

export async function atualizarTag(id: number, dto: TagRequestDTO): Promise<TagResponseDTO> {
  return httpClient.put<TagResponseDTO>(`/tags/${id}`, BlogifMapper.serializeTagRequest(dto), true);
}

export async function excluirTag(id: number): Promise<void> {
  await httpClient.delete(`/tags/${id}`, true);
}

// ── Postagens ──

export async function buscarPostagens(filtro: PostagemFiltroDTO): Promise<PageResponseDTO<PostagemResumoResponseDTO>> {
  const query = buildQuery({
    titulo: filtro.titulo,
    tag: filtro.tag,
    sort: filtro.sort,
    page: filtro.page,
    size: filtro.size,
  });
  return httpClient.get<PageResponseDTO<PostagemResumoResponseDTO>>(`/postagens${query}`, true);
}

export async function acessarPostagem(id: number): Promise<PostagemDetalheResponseDTO> {
  return httpClient.get<PostagemDetalheResponseDTO>(`/postagens/${id}`, true);
}

export async function criarPostagem(dto: PostagemRequestDTO): Promise<PostagemDetalheResponseDTO> {
  return httpClient.post<PostagemDetalheResponseDTO>('/postagens', BlogifMapper.serializePostagemRequest(dto), true);
}

export async function atualizarPostagem(id: number, dto: PostagemRequestDTO): Promise<PostagemDetalheResponseDTO> {
  return httpClient.put<PostagemDetalheResponseDTO>(`/postagens/${id}`, BlogifMapper.serializePostagemRequest(dto), true);
}

export async function excluirPostagem(id: number): Promise<void> {
  await httpClient.delete(`/postagens/${id}`, true);
}

// ── Comentários ──

export async function criarComentario(postagemId: number, dto: ComentarioRequestDTO): Promise<ComentarioResponseDTO> {
  return httpClient.post<ComentarioResponseDTO>(
    `/postagens/${postagemId}/comentarios`,
    BlogifMapper.serializeComentarioRequest(dto),
    true,
  );
}

export async function atualizarComentario(postagemId: number, id: number, dto: ComentarioRequestDTO): Promise<ComentarioResponseDTO> {
  return httpClient.put<ComentarioResponseDTO>(
    `/postagens/${postagemId}/comentarios/${id}`,
    BlogifMapper.serializeComentarioRequest(dto),
    true,
  );
}

export async function excluirComentario(postagemId: number, id: number): Promise<void> {
  await httpClient.delete(`/postagens/${postagemId}/comentarios/${id}`, true);
}

// ── Chamados ──

export async function listarChamados(filtro: ChamadoFiltroDTO): Promise<PageResponseDTO<ChamadoResponseDTO>> {
  const query = buildQuery({
    atendido: filtro.atendido,
    assunto: filtro.assunto,
    page: filtro.page,
    size: filtro.size,
  });
  return httpClient.get<PageResponseDTO<ChamadoResponseDTO>>(`/chamados${query}`, true);
}

export async function buscarChamado(id: number): Promise<ChamadoResponseDTO> {
  return httpClient.get<ChamadoResponseDTO>(`/chamados/${id}`, true);
}

export async function abrirChamado(dto: ChamadoRequestDTO): Promise<ChamadoResponseDTO> {
  return httpClient.post<ChamadoResponseDTO>('/chamados', BlogifMapper.serializeChamadoRequest(dto), true);
}

export async function responderChamado(id: number, dto: ChamadoRespostaRequestDTO): Promise<ChamadoResponseDTO> {
  return httpClient.post<ChamadoResponseDTO>(
    `/chamados/${id}/responder`,
    BlogifMapper.serializeChamadoRespostaRequest(dto.respostaAdministrador),
    true,
  );
}
