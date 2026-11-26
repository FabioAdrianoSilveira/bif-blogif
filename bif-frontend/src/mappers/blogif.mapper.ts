import type { ChamadoRequestDTO } from '../dtos/chamado.dto';
import type { ComentarioRequestDTO } from '../dtos/comentario.dto';
import type { PostagemRequestDTO } from '../dtos/postagem.dto';
import type { LoginRequestDTO, UsuarioRequestDTO } from '../dtos/usuario.dto';
import type { TagRequestDTO } from '../dtos/tag.dto';

function omitNullish(obj: object): Record<string, unknown> {
  const result: Record<string, unknown> = {};
  for (const [key, value] of Object.entries(obj)) {
    if (value !== null && value !== undefined && value !== '') {
      result[key] = value;
    }
  }
  return result;
}

export const BlogifMapper = {
  serializeLoginRequest(dto: LoginRequestDTO): string {
    return JSON.stringify(dto);
  },

  serializeUsuarioRequest(dto: UsuarioRequestDTO): string {
    return JSON.stringify(omitNullish(dto));
  },

  serializeTagRequest(dto: TagRequestDTO): string {
    return JSON.stringify(dto);
  },

  serializeComentarioRequest(dto: ComentarioRequestDTO): string {
    return JSON.stringify(omitNullish(dto));
  },

  serializePostagemRequest(dto: PostagemRequestDTO): string {
    const payload: Record<string, unknown> = {
      titulo: dto.titulo,
      conteudo: dto.conteudo,
      publico: dto.publico,
    };
    if (dto.capaUrl) {
      payload.capaUrl = dto.capaUrl;
    }
    if (dto.tagIds && dto.tagIds.length > 0) {
      payload.tagIds = dto.tagIds;
    }
    return JSON.stringify(payload);
  },

  serializeChamadoRequest(dto: ChamadoRequestDTO): string {
    return JSON.stringify(dto);
  },

  serializeChamadoRespostaRequest(respostaAdministrador: string): string {
    return JSON.stringify({ respostaAdministrador });
  },

  deserialize<T>(json: unknown): T {
    return json as T;
  },
};
