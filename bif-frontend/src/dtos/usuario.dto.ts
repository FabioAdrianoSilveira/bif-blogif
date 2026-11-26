export interface LoginRequestDTO {
  email: string;
  senha: string;
}

export interface AuthResponseDTO {
  token: string;
  tipo: string;
  usuario: UsuarioResponseDTO;
}

export interface UsuarioRequestDTO {
  email: string;
  senha: string;
  nome: string;
  imagemPerfil?: string | null;
}

export interface UsuarioResponseDTO {
  id: number;
  email: string;
  nome: string;
  imagemPerfil: string | null;
  ehAdmin: boolean;
}
