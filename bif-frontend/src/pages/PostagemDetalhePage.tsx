import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import type { PostagemDetalheResponseDTO } from '../dtos/postagem.dto';
import * as api from '../services/blogif.service';
import { ErrorDisplay } from '../components/ErrorDisplay';
import { ComentarioItem } from '../components/ComentarioItem';

export function PostagemDetalhePage() {
  const { id } = useParams<{ id: string }>();
  const { usuario } = useAuth();
  const navigate = useNavigate();
  const [postagem, setPostagem] = useState<PostagemDetalheResponseDTO | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<unknown>(null);
  const [novoComentario, setNovoComentario] = useState('');
  const [erroComentario, setErroComentario] = useState<unknown>(null);
  const [enviandoComentario, setEnviandoComentario] = useState(false);

  const postagemId = Number(id);

  const carregarPostagem = useCallback(async () => {
    setCarregando(true);
    setErro(null);
    try {
      const resultado = await api.acessarPostagem(postagemId);
      setPostagem(resultado);
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  }, [postagemId]);

  useEffect(() => {
    carregarPostagem();
  }, [carregarPostagem]);

  const handleComentar = async (e: FormEvent) => {
    e.preventDefault();
    if (!novoComentario.trim()) return;
    setEnviandoComentario(true);
    setErroComentario(null);
    try {
      await api.criarComentario(postagemId, { texto: novoComentario });
      setNovoComentario('');
      await carregarPostagem();
    } catch (err) {
      setErroComentario(err);
    } finally {
      setEnviandoComentario(false);
    }
  };

  const handleExcluir = async () => {
    if (!confirm('Deseja excluir esta postagem?')) return;
    try {
      await api.excluirPostagem(postagemId);
      navigate('/');
    } catch (err) {
      setErro(err);
    }
  };

  const formatarData = (data: string) => {
    return new Date(data + 'T00:00:00').toLocaleDateString('pt-BR');
  };

  if (carregando) return <div className="loading">Carregando postagem...</div>;
  if (erro) return <ErrorDisplay error={erro} />;
  if (!postagem) return <div className="empty-state"><h3>Postagem não encontrada</h3></div>;

  const ehAutor = usuario && usuario.id === postagem.autor.id;
  const podeEditar = ehAutor || (usuario && usuario.ehAdmin);

  return (
    <div className="post-detail">
      <div className="post-detail__header">
        <h1>{postagem.titulo}</h1>
        <div className="post-detail__meta">
          <span>Por <strong>{postagem.autor.nome}</strong></span>
          <span>{formatarData(postagem.dataDePublicacao)}</span>
          {!postagem.publico && <span className="badge badge--oculto">Oculta</span>}
          {postagem.publico && <span className="badge badge--publico">Pública</span>}
        </div>
        {podeEditar && (
          <div className="actions-row">
            <button className="btn-secondary btn-sm" onClick={() => navigate(`/postagens/${postagemId}/editar`)}>Editar</button>
            <button className="btn-danger btn-sm" onClick={handleExcluir}>Excluir</button>
          </div>
        )}
      </div>

      {postagem.capaUrl && <img src={postagem.capaUrl} alt={postagem.titulo} className="post-detail__cover" />}

      <div className="post-detail__content">{postagem.conteudo}</div>

      {postagem.tags.length > 0 && (
        <div className="post-detail__tags">
          {postagem.tags.map((t) => (
            <span key={t.id} className="tag-badge">{t.nome}</span>
          ))}
        </div>
      )}

      <div className="comments-section">
        <h2>Comentários ({postagem.comentarios.length})</h2>

        {usuario && (
          <form className="comment-form" onSubmit={handleComentar}>
            <textarea
              value={novoComentario}
              onChange={(e) => setNovoComentario(e.target.value)}
              placeholder="Escreva um comentário..."
            />
            <ErrorDisplay error={erroComentario} />
            <button type="submit" className="btn-primary btn-sm" disabled={enviandoComentario}>
              {enviandoComentario ? 'Enviando...' : 'Comentar'}
            </button>
          </form>
        )}

        {!usuario && (
          <p style={{ color: '#6B5E55', fontSize: '0.9rem', margin: '1rem 0' }}>
            Faça login para comentar.
          </p>
        )}

        {postagem.comentarios.map((c) => (
          <ComentarioItem key={c.id} comentario={c} postagemId={postagemId} onAtualizar={carregarPostagem} />
        ))}

        {postagem.comentarios.length === 0 && (
          <p style={{ color: '#6B5E55', fontSize: '0.9rem', marginTop: '1rem' }}>
            Nenhum comentário ainda. Seja o primeiro!
          </p>
        )}
      </div>
    </div>
  );
}
