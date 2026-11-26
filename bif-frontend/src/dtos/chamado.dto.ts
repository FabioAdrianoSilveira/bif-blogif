import type { UsuarioResponseDTO } from './usuario.dto';

export type AssuntoType = 'DENUNCIAR_CONTEUDO' | 'SUGERIR_NOVA_TAG' | 'AJUDA' | 'OUTRO';

export interface ChamadoRequestDTO {
  titulo: string;
  conteudo: string;
  assunto: AssuntoType;
}

export interface ChamadoRespostaRequestDTO {
  respostaAdministrador: string;
}

export interface ChamadoResponseDTO {
  id: number;
  titulo: string;
  conteudo: string;
  dataDeCriacao: string;
  atendido: boolean;
  respostaAdministrador: string | null;
  assunto: AssuntoType;
  remetente: UsuarioResponseDTO;
}

export interface ChamadoFiltroDTO {
  atendido?: boolean;
  assunto?: AssuntoType;
  page?: number;
  size?: number;
}
