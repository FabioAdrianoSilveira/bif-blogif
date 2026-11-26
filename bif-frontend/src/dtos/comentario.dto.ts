import type { UsuarioResponseDTO } from './usuario.dto';

export interface ComentarioRequestDTO {
  texto: string;
  comentarioPaiId?: number | null;
}

export interface ComentarioResponseDTO {
  id: number;
  texto: string;
  autor: UsuarioResponseDTO;
  respostas: ComentarioResponseDTO[];
}
