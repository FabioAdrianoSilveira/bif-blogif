import { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import type { PageResponseDTO, PostagemResumoResponseDTO } from '../dtos/postagem.dto';
import * as api from '../services/blogif.service';
import { ErrorDisplay } from '../components/ErrorDisplay';
import { Paginacao } from '../components/Paginacao';

export function MinhasPostagensPage() {
  const navigate = useNavigate();
  const [postagens, setPostagens] = useState<PageResponseDTO<PostagemResumoResponseDTO> | null>(null);
  const [pagina, setPagina] = useState(0);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<unknown>(null);

  const carregar = useCallback(async () => {
    setCarregando(true);
    setErro(null);
    try {
      const resultado = await api.buscarPostagens({
        sort: '-dataDePublicacao',
        page: pagina,
        size: 10,
      });
      setPostagens(resultado);
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  }, [pagina]);

  useEffect(() => {
    carregar();
  }, [carregar]);

  const handleExcluir = async (id: number) => {
    if (!confirm('Deseja excluir esta postagem?')) return;
    try {
      await api.excluirPostagem(id);
      await carregar();
    } catch (err) {
      setErro(err);
    }
  };

  const formatarData = (data: string) => {
    return new Date(data + 'T00:00:00').toLocaleDateString('pt-BR');
  };

  return (
    <div className="minhas-postagens-page">
      <h1>Minhas Postagens</h1>

      <div style={{ marginBottom: '1.5rem' }}>
        <button className="btn-primary" onClick={() => navigate('/postagens/nova')}>+ Nova Postagem</button>
      </div>

      <ErrorDisplay error={erro} />

      {carregando && <div className="loading">Carregando...</div>}

      {!carregando && postagens && postagens.empty && (
        <div className="empty-state">
          <h3>Você ainda não publicou nenhuma postagem</h3>
          <p>Crie sua primeira postagem agora!</p>
        </div>
      )}

      {!carregando && postagens && !postagens.empty && (
        <>
          {postagens.content.map((post) => (
            <div key={post.id} className="post-list-item">
              <div className="post-list-item__info">
                <h3>
                  <Link to={`/postagens/${post.id}`}>{post.titulo}</Link>
                </h3>
                <div className="meta">
                  <span>{formatarData(post.dataDePublicacao)}</span>
                  <span className={`badge ${post.publico ? 'badge--publico' : 'badge--oculto'}`}>
                    {post.publico ? 'Pública' : 'Oculta'}
                  </span>
                  {post.tags.map((t) => (
                    <span key={t.id} className="tag-badge">{t.nome}</span>
                  ))}
                </div>
              </div>
              <div className="actions-row">
                <button className="btn-secondary btn-sm" onClick={() => navigate(`/postagens/${post.id}/editar`)}>Editar</button>
                <button className="btn-danger btn-sm" onClick={() => handleExcluir(post.id)}>Excluir</button>
              </div>
            </div>
          ))}
          <Paginacao paginaAtual={postagens.number} totalPaginas={postagens.totalPages} onMudarPagina={setPagina} />
        </>
      )}
    </div>
  );
}
