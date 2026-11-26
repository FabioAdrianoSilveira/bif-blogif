import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import type { TagResponseDTO } from '../dtos/tag.dto';
import * as api from '../services/blogif.service';
import { ErrorDisplay } from '../components/ErrorDisplay';

export function PostagemFormPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const editando = Boolean(id);

  const [titulo, setTitulo] = useState('');
  const [conteudo, setConteudo] = useState('');
  const [capaUrl, setCapaUrl] = useState('');
  const [publico, setPublico] = useState(true);
  const [tagIds, setTagIds] = useState<number[]>([]);
  const [todasTags, setTodasTags] = useState<TagResponseDTO[]>([]);
  const [carregando, setCarregando] = useState(false);
  const [carregandoDados, setCarregandoDados] = useState(editando);
  const [erro, setErro] = useState<unknown>(null);

  useEffect(() => {
    api.listarTags().then(setTodasTags).catch(() => {});

    if (id) {
      api.acessarPostagem(Number(id))
        .then((post) => {
          setTitulo(post.titulo);
          setConteudo(post.conteudo);
          setCapaUrl(post.capaUrl ?? '');
          setPublico(post.publico);
          setTagIds(post.tags.map((t) => t.id));
        })
        .catch((err) => setErro(err))
        .finally(() => setCarregandoDados(false));
    }
  }, [id]);

  const toggleTag = (tagId: number) => {
    setTagIds((prev) => (prev.includes(tagId) ? prev.filter((i) => i !== tagId) : [...prev, tagId]));
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setCarregando(true);
    setErro(null);

    const payload = {
      titulo,
      conteudo,
      publico,
      capaUrl: capaUrl || undefined,
      tagIds: tagIds.length > 0 ? tagIds : undefined,
    };

    try {
      if (editando && id) {
        await api.atualizarPostagem(Number(id), payload);
        navigate(`/postagens/${id}`);
      } else {
        const criada = await api.criarPostagem(payload);
        navigate(`/postagens/${criada.id}`);
      }
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  };

  if (carregandoDados) return <div className="loading">Carregando...</div>;

  return (
    <div className="postagem-form-page">
      <h1>{editando ? 'Editar Postagem' : 'Nova Postagem'}</h1>

      <ErrorDisplay error={erro} />

      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="titulo">Título</label>
          <input id="titulo" type="text" value={titulo} onChange={(e) => setTitulo(e.target.value)} required />
        </div>

        <div className="form-group">
          <label htmlFor="conteudo">Conteúdo</label>
          <textarea id="conteudo" value={conteudo} onChange={(e) => setConteudo(e.target.value)} required style={{ minHeight: '200px' }} />
        </div>

        <div className="form-group">
          <label htmlFor="capaUrl">URL da capa (opcional)</label>
          <input id="capaUrl" type="url" value={capaUrl} onChange={(e) => setCapaUrl(e.target.value)} />
        </div>

        <div className="form-group">
          <div className="checkbox-group">
            <input id="publico" type="checkbox" checked={publico} onChange={(e) => setPublico(e.target.checked)} />
            <label htmlFor="publico">Postagem pública</label>
          </div>
        </div>

        {todasTags.length > 0 && (
          <div className="form-group">
            <label>Tags</label>
            <div className="tag-selector">
              {todasTags.map((t) => (
                <button
                  key={t.id}
                  type="button"
                  className={`tag-option ${tagIds.includes(t.id) ? 'selected' : ''}`}
                  onClick={() => toggleTag(t.id)}
                >
                  {t.nome}
                </button>
              ))}
            </div>
          </div>
        )}

        <div className="actions-row">
          <button type="submit" className="btn-primary" disabled={carregando}>
            {carregando ? 'Salvando...' : editando ? 'Salvar Alterações' : 'Publicar'}
          </button>
          <button type="button" className="btn-secondary" onClick={() => navigate(-1)}>Cancelar</button>
        </div>
      </form>
    </div>
  );
}
