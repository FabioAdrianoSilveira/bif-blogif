import { useState } from 'react';
import type { FormEvent } from 'react';
import { useAuth } from '../contexts/AuthContext';
import type { ComentarioResponseDTO } from '../dtos/comentario.dto';
import * as api from '../services/blogif.service';
import { ErrorDisplay } from './ErrorDisplay';

interface ComentarioItemProps {
  comentario: ComentarioResponseDTO;
  postagemId: number;
  onAtualizar: () => void;
}

export function ComentarioItem({ comentario, postagemId, onAtualizar }: ComentarioItemProps) {
  const { usuario } = useAuth();
  const [respondendo, setRespondendo] = useState(false);
  const [editando, setEditando] = useState(false);
  const [textoResposta, setTextoResposta] = useState('');
  const [textoEdicao, setTextoEdicao] = useState(comentario.texto);
  const [erro, setErro] = useState<unknown>(null);
  const [carregando, setCarregando] = useState(false);

  const handleResponder = async (e: FormEvent) => {
    e.preventDefault();
    if (!textoResposta.trim()) return;
    setCarregando(true);
    setErro(null);
    try {
      await api.criarComentario(postagemId, { texto: textoResposta, comentarioPaiId: comentario.id });
      setTextoResposta('');
      setRespondendo(false);
      onAtualizar();
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  };

  const handleEditar = async (e: FormEvent) => {
    e.preventDefault();
    if (!textoEdicao.trim()) return;
    setCarregando(true);
    setErro(null);
    try {
      await api.atualizarComentario(postagemId, comentario.id, { texto: textoEdicao });
      setEditando(false);
      onAtualizar();
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  };

  const handleExcluir = async () => {
    if (!confirm('Deseja excluir este comentário?')) return;
    setErro(null);
    try {
      await api.excluirComentario(postagemId, comentario.id);
      onAtualizar();
    } catch (err) {
      setErro(err);
    }
  };

  const ehAutor = usuario && usuario.id === comentario.autor.id;
  const podeDeletar = ehAutor || (usuario && usuario.ehAdmin);

  return (
    <div className="comment">
      <div className="comment__header">
        <span className="comment__author">{comentario.autor.nome}</span>
      </div>

      {editando ? (
        <form className="comment-form" onSubmit={handleEditar}>
          <textarea value={textoEdicao} onChange={(e) => setTextoEdicao(e.target.value)} />
          <div className="actions-row">
            <button type="submit" className="btn-primary btn-sm" disabled={carregando}>Salvar</button>
            <button type="button" className="btn-secondary btn-sm" onClick={() => setEditando(false)}>Cancelar</button>
          </div>
        </form>
      ) : (
        <div className="comment__text">{comentario.texto}</div>
      )}

      <ErrorDisplay error={erro} />

      {usuario && !editando && (
        <div className="comment__actions">
          <button onClick={() => { setRespondendo(!respondendo); setEditando(false); }}>Responder</button>
          {ehAutor && <button onClick={() => { setEditando(true); setRespondendo(false); setTextoEdicao(comentario.texto); }}>Editar</button>}
          {podeDeletar && <button onClick={handleExcluir}>Excluir</button>}
        </div>
      )}

      {respondendo && (
        <form className="comment-form" onSubmit={handleResponder}>
          <textarea
            value={textoResposta}
            onChange={(e) => setTextoResposta(e.target.value)}
            placeholder="Escreva sua resposta..."
          />
          <div className="actions-row">
            <button type="submit" className="btn-primary btn-sm" disabled={carregando}>Enviar</button>
            <button type="button" className="btn-secondary btn-sm" onClick={() => setRespondendo(false)}>Cancelar</button>
          </div>
        </form>
      )}

      {comentario.respostas && comentario.respostas.length > 0 && (
        <div className="replies">
          {comentario.respostas.map((r) => (
            <ComentarioItem key={r.id} comentario={r} postagemId={postagemId} onAtualizar={onAtualizar} />
          ))}
        </div>
      )}
    </div>
  );
}
