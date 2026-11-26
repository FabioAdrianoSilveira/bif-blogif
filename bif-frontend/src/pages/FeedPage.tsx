import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import type { PageResponseDTO, PostagemFiltroDTO, PostagemResumoResponseDTO } from '../dtos/postagem.dto';
import type { TagResponseDTO } from '../dtos/tag.dto';
import * as api from '../services/blogif.service';
import { ErrorDisplay } from '../components/ErrorDisplay';
import { Paginacao } from '../components/Paginacao';

export function FeedPage() {
  const { usuario } = useAuth();
  const [postagens, setPostagens] = useState<PageResponseDTO<PostagemResumoResponseDTO> | null>(null);
  const [tags, setTags] = useState<TagResponseDTO[]>([]);
  const [filtro, setFiltro] = useState<PostagemFiltroDTO>({ sort: '-dataDePublicacao', page: 0, size: 10 });
  const [tituloInput, setTituloInput] = useState('');
  const [tagSelecionada, setTagSelecionada] = useState('');
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<unknown>(null);

  const carregarPostagens = useCallback(async (f: PostagemFiltroDTO) => {
    setCarregando(true);
    setErro(null);
    try {
      const resultado = await api.buscarPostagens(f);
      setPostagens(resultado);
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    api.listarTags().then(setTags).catch(() => { /* tags são opcionais no filtro */ });
  }, []);

  useEffect(() => {
    carregarPostagens(filtro);
  }, [filtro, carregarPostagens]);

  const handleBuscar = (e: FormEvent) => {
    e.preventDefault();
    setFiltro((f) => ({
      ...f,
      titulo: tituloInput || undefined,
      tag: tagSelecionada || undefined,
      page: 0,
    }));
  };

  const handleOrdenacao = (sort: string) => {
    setFiltro((f) => ({ ...f, sort, page: 0 }));
  };

  const handlePagina = (page: number) => {
    setFiltro((f) => ({ ...f, page }));
  };

  const formatarData = (data: string) => {
    return new Date(data + 'T00:00:00').toLocaleDateString('pt-BR');
  };

  return (
    <div className="feed-page">
      <form className="feed-page__filters" onSubmit={handleBuscar}>
        <div className="filter-field">
          <label htmlFor="titulo">Buscar por título</label>
          <input
            id="titulo"
            type="text"
            placeholder="Digite o título..."
            value={tituloInput}
            onChange={(e) => setTituloInput(e.target.value)}
          />
        </div>
        <div className="filter-field">
          <label htmlFor="tag">Tag</label>
          <select id="tag" value={tagSelecionada} onChange={(e) => setTagSelecionada(e.target.value)}>
            <option value="">Todas</option>
            {tags.map((t) => (
              <option key={t.id} value={t.nome}>{t.nome}</option>
            ))}
          </select>
        </div>
        <div className="filter-field">
          <label htmlFor="sort">Ordenação</label>
          <select id="sort" value={filtro.sort} onChange={(e) => handleOrdenacao(e.target.value)}>
            <option value="-dataDePublicacao">Mais recentes</option>
            <option value="+dataDePublicacao">Mais antigas</option>
          </select>
        </div>
        <div className="filter-actions">
          <button type="submit" className="btn-primary">Buscar</button>
        </div>
      </form>

      <ErrorDisplay error={erro} />

      {carregando && <div className="loading">Carregando postagens...</div>}

      {!carregando && postagens && postagens.empty && (
        <div className="empty-state">
          <h3>Nenhuma postagem encontrada</h3>
          <p>Tente ajustar os filtros de busca.</p>
        </div>
      )}

      {!carregando && postagens && !postagens.empty && (
        <>
          <div className="feed-page__grid">
            {postagens.content.map((post) => (
              <Link to={`/postagens/${post.id}`} key={post.id} className="post-card">
                {post.capaUrl && <img src={post.capaUrl} alt={post.titulo} className="post-card__cover" />}
                <h3 className="post-card__title">{post.titulo}</h3>
                <div className="post-card__meta">
                  <span>{post.autor.nome} • {formatarData(post.dataDePublicacao)}</span>
                  <span>
                    {!post.publico && <span className="badge badge--oculto">Oculta</span>}
                    {post.publico && usuario && usuario.ehAdmin && <span className="badge badge--publico">Pública</span>}
                  </span>
                </div>
                <div className="post-card__tags">
                  {post.tags.map((t) => (
                    <span key={t.id} className="tag-badge">{t.nome}</span>
                  ))}
                </div>
              </Link>
            ))}
          </div>
          <Paginacao
            paginaAtual={postagens.number}
            totalPaginas={postagens.totalPages}
            onMudarPagina={handlePagina}
          />
        </>
      )}
    </div>
  );
}
