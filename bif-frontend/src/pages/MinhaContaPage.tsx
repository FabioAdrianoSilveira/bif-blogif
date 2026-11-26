import { useState } from 'react';
import type { FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { ErrorDisplay } from '../components/ErrorDisplay';
import * as api from '../services/blogif.service';

export function MinhaContaPage() {
  const { usuario, atualizarPerfil, sair } = useAuth();
  const navigate = useNavigate();
  const [nome, setNome] = useState(usuario?.nome ?? '');
  const [email, setEmail] = useState(usuario?.email ?? '');
  const [senha, setSenha] = useState('');
  const [imagemPerfil, setImagemPerfil] = useState(usuario?.imagemPerfil ?? '');
  const [carregando, setCarregando] = useState(false);
  const [erro, setErro] = useState<unknown>(null);
  const [sucesso, setSucesso] = useState('');

  if (!usuario) return null;

  const handleSalvar = async (e: FormEvent) => {
    e.preventDefault();
    setCarregando(true);
    setErro(null);
    setSucesso('');
    try {
      const atualizado = await api.atualizarUsuario(usuario.id, {
        email,
        senha,
        nome,
        imagemPerfil: imagemPerfil || null,
      });
      atualizarPerfil(atualizado);
      setSucesso('Perfil atualizado com sucesso!');
      setSenha('');
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  };

  const handleExcluir = async () => {
    if (!confirm('Tem certeza que deseja excluir sua conta? Esta ação é irreversível.')) return;
    try {
      await api.excluirUsuario(usuario.id);
      await sair();
      navigate('/');
    } catch (err) {
      setErro(err);
    }
  };

  return (
    <div className="minha-conta-page">
      <h1>Minha Conta</h1>

      {sucesso && <div className="alert alert--success">{sucesso}</div>}
      <ErrorDisplay error={erro} />

      <form onSubmit={handleSalvar}>
        <div className="form-group">
          <label htmlFor="nome">Nome</label>
          <input id="nome" type="text" value={nome} onChange={(e) => setNome(e.target.value)} required />
        </div>

        <div className="form-group">
          <label htmlFor="email">E-mail</label>
          <input id="email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        </div>

        <div className="form-group">
          <label htmlFor="senha">Nova senha</label>
          <input id="senha" type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required placeholder="Digite a nova senha" />
        </div>

        <div className="form-group">
          <label htmlFor="imagemPerfil">URL da imagem de perfil</label>
          <input id="imagemPerfil" type="url" value={imagemPerfil} onChange={(e) => setImagemPerfil(e.target.value)} />
        </div>

        <button type="submit" className="btn-primary btn-block" disabled={carregando}>
          {carregando ? 'Salvando...' : 'Salvar Alterações'}
        </button>
      </form>

      <div className="danger-zone">
        <h3>Zona de perigo</h3>
        <p>Ao excluir sua conta, todos os seus dados serão permanentemente removidos.</p>
        <button className="btn-danger" onClick={handleExcluir}>Excluir minha conta</button>
      </div>
    </div>
  );
}
