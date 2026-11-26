import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import type { TagResponseDTO } from '../dtos/tag.dto';
import type { ChamadoResponseDTO, AssuntoType } from '../dtos/chamado.dto';
import type { PageResponseDTO } from '../dtos/postagem.dto';
import * as api from '../services/blogif.service';
import { ErrorDisplay } from '../components/ErrorDisplay';
import { Paginacao } from '../components/Paginacao';

const ASSUNTOS: { valor: AssuntoType; label: string }[] = [
  { valor: 'DENUNCIAR_CONTEUDO', label: 'Denunciar conteúdo' },
  { valor: 'SUGERIR_NOVA_TAG', label: 'Sugerir nova tag' },
  { valor: 'AJUDA', label: 'Ajuda' },
  { valor: 'OUTRO', label: 'Outro' },
];

type AdminTab = 'tags' | 'chamados' | 'promover';

export function AdminPage() {
  const [tab, setTab] = useState<AdminTab>('tags');

  return (
    <div className="admin-page">
      <h1>Painel Administrativo</h1>

      <div className="admin-tabs">
        <button className={tab === 'tags' ? 'active' : ''} onClick={() => setTab('tags')}>Tags</button>
        <button className={tab === 'chamados' ? 'active' : ''} onClick={() => setTab('chamados')}>Chamados</button>
        <button className={tab === 'promover' ? 'active' : ''} onClick={() => setTab('promover')}>Promover Admin</button>
      </div>

      {tab === 'tags' && <AdminTags />}
      {tab === 'chamados' && <AdminChamados />}
      {tab === 'promover' && <AdminPromover />}
    </div>
  );
}

// ── Tags CRUD ──
function AdminTags() {
  const [tags, setTags] = useState<TagResponseDTO[]>([]);
  const [nomeTag, setNomeTag] = useState('');
  const [editandoId, setEditandoId] = useState<number | null>(null);
  const [editandoNome, setEditandoNome] = useState('');
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<unknown>(null);
  const [sucesso, setSucesso] = useState('');

  const carregar = useCallback(async () => {
    setCarregando(true);
    try {
      const resultado = await api.listarTags();
      setTags(resultado);
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    carregar();
  }, [carregar]);

  const handleCriar = async (e: FormEvent) => {
    e.preventDefault();
    if (!nomeTag.trim()) return;
    setErro(null);
    setSucesso('');
    try {
      await api.criarTag({ nome: nomeTag });
      setNomeTag('');
      setSucesso('Tag criada!');
      await carregar();
    } catch (err) {
      setErro(err);
    }
  };

  const handleAtualizar = async (e: FormEvent) => {
    e.preventDefault();
    if (editandoId === null || !editandoNome.trim()) return;
    setErro(null);
    setSucesso('');
    try {
      await api.atualizarTag(editandoId, { nome: editandoNome });
      setEditandoId(null);
      setEditandoNome('');
      setSucesso('Tag atualizada!');
      await carregar();
    } catch (err) {
      setErro(err);
    }
  };

  const handleExcluir = async (id: number) => {
    if (!confirm('Excluir esta tag?')) return;
    setErro(null);
    setSucesso('');
    try {
      await api.excluirTag(id);
      setSucesso('Tag excluída!');
      await carregar();
    } catch (err) {
      setErro(err);
    }
  };

  return (
    <div className="admin-section">
      <h2>Gerenciar Tags</h2>

      {sucesso && <div className="alert alert--success">{sucesso}</div>}
      <ErrorDisplay error={erro} />

      <form className="inline-form" onSubmit={handleCriar}>
        <input type="text" placeholder="Nome da nova tag" value={nomeTag} onChange={(e) => setNomeTag(e.target.value)} />
        <button type="submit" className="btn-primary btn-sm">Adicionar</button>
      </form>

      {carregando && <div className="loading">Carregando tags...</div>}

      {tags.map((tag) => (
        <div key={tag.id} className="tag-list-item">
          {editandoId === tag.id ? (
            <form className="inline-form" onSubmit={handleAtualizar} style={{ flex: 1, marginBottom: 0 }}>
              <input type="text" value={editandoNome} onChange={(e) => setEditandoNome(e.target.value)} />
              <button type="submit" className="btn-primary btn-sm">Salvar</button>
              <button type="button" className="btn-secondary btn-sm" onClick={() => setEditandoId(null)}>Cancelar</button>
            </form>
          ) : (
            <>
              <span>{tag.nome}</span>
              <div className="actions-row">
                <button className="btn-secondary btn-sm" onClick={() => { setEditandoId(tag.id); setEditandoNome(tag.nome); }}>Editar</button>
                <button className="btn-danger btn-sm" onClick={() => handleExcluir(tag.id)}>Excluir</button>
              </div>
            </>
          )}
        </div>
      ))}
    </div>
  );
}

// ── Chamados Admin ──
function AdminChamados() {
  const [chamados, setChamados] = useState<PageResponseDTO<ChamadoResponseDTO> | null>(null);
  const [pagina, setPagina] = useState(0);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<unknown>(null);
  const [respondendoId, setRespondendoId] = useState<number | null>(null);
  const [respostaTexto, setRespostaTexto] = useState('');
  const [erroResposta, setErroResposta] = useState<unknown>(null);
  const [filtroAtendido, setFiltroAtendido] = useState<string>('');

  const carregar = useCallback(async () => {
    setCarregando(true);
    setErro(null);
    try {
      const resultado = await api.listarChamados({
        page: pagina,
        size: 10,
        atendido: filtroAtendido === '' ? undefined : filtroAtendido === 'true',
      });
      setChamados(resultado);
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  }, [pagina, filtroAtendido]);

  useEffect(() => {
    carregar();
  }, [carregar]);

  const handleResponder = async (e: FormEvent, chamadoId: number) => {
    e.preventDefault();
    if (!respostaTexto.trim()) return;
    setErroResposta(null);
    try {
      await api.responderChamado(chamadoId, { respostaAdministrador: respostaTexto });
      setRespondendoId(null);
      setRespostaTexto('');
      await carregar();
    } catch (err) {
      setErroResposta(err);
    }
  };

  const formatarData = (data: string) => new Date(data + 'T00:00:00').toLocaleDateString('pt-BR');
  const formatarAssunto = (a: AssuntoType) => ASSUNTOS.find((item) => item.valor === a)?.label ?? a;

  return (
    <div className="admin-section">
      <h2>Gerenciar Chamados</h2>
      <ErrorDisplay error={erro} />

      <div style={{ marginBottom: '1rem' }}>
        <label style={{ marginRight: '0.5rem', fontWeight: 600, fontSize: '0.9rem' }}>Filtrar:</label>
        <select value={filtroAtendido} onChange={(e) => { setFiltroAtendido(e.target.value); setPagina(0); }} style={{ padding: '0.4rem' }}>
          <option value="">Todos</option>
          <option value="false">Pendentes</option>
          <option value="true">Atendidos</option>
        </select>
      </div>

      {carregando && <div className="loading">Carregando chamados...</div>}

      {!carregando && chamados && chamados.empty && (
        <div className="empty-state">
          <h3>Nenhum chamado encontrado</h3>
        </div>
      )}

      {!carregando && chamados && !chamados.empty && (
        <>
          {chamados.content.map((ch) => (
            <div key={ch.id} className="chamado-item">
              <div className="chamado-item__header">
                <h3>{ch.titulo}</h3>
                <span className={`badge ${ch.atendido ? 'badge--atendido' : 'badge--pendente'}`}>
                  {ch.atendido ? 'Atendido' : 'Pendente'}
                </span>
              </div>
              <div className="chamado-item__meta">
                <span>{formatarAssunto(ch.assunto)}</span>
                <span>De: {ch.remetente.nome}</span>
                <span>{formatarData(ch.dataDeCriacao)}</span>
              </div>
              <div className="chamado-item__body">{ch.conteudo}</div>

              {ch.respostaAdministrador && (
                <div className="chamado-item__resposta">
                  <strong>Resposta:</strong>
                  {ch.respostaAdministrador}
                </div>
              )}

              {!ch.atendido && (
                <>
                  {respondendoId === ch.id ? (
                    <form onSubmit={(e) => handleResponder(e, ch.id)} style={{ marginTop: '0.8rem' }}>
                      <ErrorDisplay error={erroResposta} />
                      <div className="form-group">
                        <textarea
                          value={respostaTexto}
                          onChange={(e) => setRespostaTexto(e.target.value)}
                          placeholder="Escreva a resposta..."
                        />
                      </div>
                      <div className="actions-row">
                        <button type="submit" className="btn-primary btn-sm">Responder e Atender</button>
                        <button type="button" className="btn-secondary btn-sm" onClick={() => setRespondendoId(null)}>Cancelar</button>
                      </div>
                    </form>
                  ) : (
                    <button className="btn-secondary btn-sm" style={{ marginTop: '0.5rem' }} onClick={() => { setRespondendoId(ch.id); setRespostaTexto(''); }}>
                      Responder
                    </button>
                  )}
                </>
              )}
            </div>
          ))}
          <Paginacao paginaAtual={chamados.number} totalPaginas={chamados.totalPages} onMudarPagina={setPagina} />
        </>
      )}
    </div>
  );
}

// ── Promover Admin ──
function AdminPromover() {
  const [userId, setUserId] = useState('');
  const [carregando, setCarregando] = useState(false);
  const [erro, setErro] = useState<unknown>(null);
  const [sucesso, setSucesso] = useState('');

  const handlePromover = async (e: FormEvent) => {
    e.preventDefault();
    const id = Number(userId);
    if (!id || isNaN(id)) return;
    setCarregando(true);
    setErro(null);
    setSucesso('');
    try {
      const user = await api.promoverAdmin(id);
      setSucesso(`Usuário "${user.nome}" (ID: ${user.id}) promovido a administrador!`);
      setUserId('');
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  };

  return (
    <div className="admin-section">
      <h2>Promover Usuário a Administrador</h2>

      {sucesso && <div className="alert alert--success">{sucesso}</div>}
      <ErrorDisplay error={erro} />

      <div className="promote-form">
        <form className="inline-form" onSubmit={handlePromover}>
          <input type="number" placeholder="ID do usuário" value={userId} onChange={(e) => setUserId(e.target.value)} min="1" required />
          <button type="submit" className="btn-primary btn-sm" disabled={carregando}>
            {carregando ? 'Promovendo...' : 'Promover'}
          </button>
        </form>
      </div>
    </div>
  );
}
