import { useCallback, useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { useAuth } from '../contexts/AuthContext';
import type { ChamadoResponseDTO } from '../dtos/chamado.dto';
import type { AssuntoType } from '../dtos/chamado.dto';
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

export function ChamadosPage() {
  const { usuario } = useAuth();
  const [chamados, setChamados] = useState<PageResponseDTO<ChamadoResponseDTO> | null>(null);
  const [pagina, setPagina] = useState(0);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<unknown>(null);

  // Formulário
  const [titulo, setTitulo] = useState('');
  const [conteudo, setConteudo] = useState('');
  const [assunto, setAssunto] = useState<AssuntoType>('AJUDA');
  const [enviando, setEnviando] = useState(false);
  const [erroForm, setErroForm] = useState<unknown>(null);
  const [sucesso, setSucesso] = useState('');

  const carregar = useCallback(async () => {
    setCarregando(true);
    setErro(null);
    try {
      const resultado = await api.listarChamados({ page: pagina, size: 10 });
      setChamados(resultado);
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  }, [pagina]);

  useEffect(() => {
    carregar();
  }, [carregar]);

  const handleAbrir = async (e: FormEvent) => {
    e.preventDefault();
    setEnviando(true);
    setErroForm(null);
    setSucesso('');
    try {
      await api.abrirChamado({ titulo, conteudo, assunto });
      setSucesso('Chamado aberto com sucesso!');
      setTitulo('');
      setConteudo('');
      await carregar();
    } catch (err) {
      setErroForm(err);
    } finally {
      setEnviando(false);
    }
  };

  const formatarData = (data: string) => {
    return new Date(data + 'T00:00:00').toLocaleDateString('pt-BR');
  };

  const formatarAssunto = (a: AssuntoType) => {
    return ASSUNTOS.find((item) => item.valor === a)?.label ?? a;
  };

  if (!usuario) return null;

  return (
    <div className="chamados-page">
      <h1>Meus Chamados</h1>

      <div className="card" style={{ marginBottom: '2rem' }}>
        <h2 style={{ fontFamily: 'Georgia, serif', fontSize: '1.2rem', marginBottom: '1rem' }}>Abrir novo chamado</h2>
        {sucesso && <div className="alert alert--success">{sucesso}</div>}
        <ErrorDisplay error={erroForm} />

        <form onSubmit={handleAbrir}>
          <div className="form-group">
            <label htmlFor="assunto">Assunto</label>
            <select id="assunto" value={assunto} onChange={(e) => setAssunto(e.target.value as AssuntoType)}>
              {ASSUNTOS.map((a) => (
                <option key={a.valor} value={a.valor}>{a.label}</option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="chamadoTitulo">Título</label>
            <input id="chamadoTitulo" type="text" value={titulo} onChange={(e) => setTitulo(e.target.value)} required />
          </div>

          <div className="form-group">
            <label htmlFor="chamadoConteudo">Descrição</label>
            <textarea id="chamadoConteudo" value={conteudo} onChange={(e) => setConteudo(e.target.value)} required />
          </div>

          <button type="submit" className="btn-primary" disabled={enviando}>
            {enviando ? 'Enviando...' : 'Abrir Chamado'}
          </button>
        </form>
      </div>

      <ErrorDisplay error={erro} />

      {carregando && <div className="loading">Carregando chamados...</div>}

      {!carregando && chamados && chamados.empty && (
        <div className="empty-state">
          <h3>Nenhum chamado encontrado</h3>
          <p>Abra um chamado acima caso precise de ajuda.</p>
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
                <span>{formatarData(ch.dataDeCriacao)}</span>
              </div>
              <div className="chamado-item__body">{ch.conteudo}</div>
              {ch.respostaAdministrador && (
                <div className="chamado-item__resposta">
                  <strong>Resposta do administrador:</strong>
                  {ch.respostaAdministrador}
                </div>
              )}
            </div>
          ))}
          <Paginacao paginaAtual={chamados.number} totalPaginas={chamados.totalPages} onMudarPagina={setPagina} />
        </>
      )}
    </div>
  );
}
