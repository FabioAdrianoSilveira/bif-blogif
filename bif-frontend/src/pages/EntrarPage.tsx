import { useState } from 'react';
import type { FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { ErrorDisplay } from '../components/ErrorDisplay';
import * as api from '../services/blogif.service';

export function EntrarPage() {
  const { entrar } = useAuth();
  const navigate = useNavigate();
  const [ehCadastro, setEhCadastro] = useState(false);
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [nome, setNome] = useState('');
  const [imagemPerfil, setImagemPerfil] = useState('');
  const [carregando, setCarregando] = useState(false);
  const [erro, setErro] = useState<unknown>(null);
  const [sucesso, setSucesso] = useState('');

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setCarregando(true);
    setErro(null);
    setSucesso('');

    try {
      if (ehCadastro) {
        await api.cadastrarUsuario({
          email,
          senha,
          nome,
          imagemPerfil: imagemPerfil || null,
        });
        setSucesso('Cadastro realizado com sucesso! Faça login para continuar.');
        setEhCadastro(false);
        setSenha('');
      } else {
        await entrar(email, senha);
        navigate('/');
      }
    } catch (err) {
      setErro(err);
    } finally {
      setCarregando(false);
    }
  };

  return (
    <div className="auth-page">
      <h1>{ehCadastro ? 'Criar Conta' : 'Entrar'}</h1>

      {sucesso && <div className="alert alert--success">{sucesso}</div>}
      <ErrorDisplay error={erro} />

      <form onSubmit={handleSubmit}>
        {ehCadastro && (
          <div className="form-group">
            <label htmlFor="nome">Nome</label>
            <input id="nome" type="text" value={nome} onChange={(e) => setNome(e.target.value)} required />
          </div>
        )}

        <div className="form-group">
          <label htmlFor="email">E-mail</label>
          <input id="email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        </div>

        <div className="form-group">
          <label htmlFor="senha">Senha</label>
          <input id="senha" type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
        </div>

        {ehCadastro && (
          <div className="form-group">
            <label htmlFor="imagemPerfil">URL da imagem de perfil (opcional)</label>
            <input id="imagemPerfil" type="url" value={imagemPerfil} onChange={(e) => setImagemPerfil(e.target.value)} />
          </div>
        )}

        <button type="submit" className="btn-primary btn-block" disabled={carregando}>
          {carregando ? 'Aguarde...' : ehCadastro ? 'Cadastrar' : 'Entrar'}
        </button>
      </form>

      <div className="auth-toggle">
        {ehCadastro ? (
          <span>Já tem conta? <button onClick={() => { setEhCadastro(false); setErro(null); }}>Fazer login</button></span>
        ) : (
          <span>Não tem conta? <button onClick={() => { setEhCadastro(true); setErro(null); }}>Cadastre-se</button></span>
        )}
      </div>
    </div>
  );
}
