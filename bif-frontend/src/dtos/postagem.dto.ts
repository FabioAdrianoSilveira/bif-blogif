import type { ComentarioResponseDTO } from './comentario.dto';
import type { TagResponseDTO } from './tag.dto';
import type { UsuarioResponseDTO } from './usuario.dto';

export interface PostagemRequestDTO {
  capaUrl?: string | null;
  titulo: string;
  conteudo: string;
  publico: boolean;
  tagIds?: number[];
}

export interface PostagemResumoResponseDTO {
  id: number;
  capaUrl: string | null;
  titulo: string;
  dataDePublicacao: string;
  publico: boolean;
  autor: UsuarioResponseDTO;
  tags: TagResponseDTO[];
}

export interface PostagemDetalheResponseDTO {
  id: number;
  capaUrl: string | null;
  titulo: string;
  conteudo: string;
  dataDePublicacao: string;
  publico: boolean;
  autor: UsuarioResponseDTO;
  tags: TagResponseDTO[];
  comentarios: ComentarioResponseDTO[];
}

export interface PostagemFiltroDTO {
  titulo?: string;
  tag?: string;
  sort?: string;
  page?: number;
  size?: number;
}

export interface PageResponseDTO<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}
