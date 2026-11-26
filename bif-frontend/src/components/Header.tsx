import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

export function Header() {
  const { usuario, sair } = useAuth();
  const navigate = useNavigate();

  const handleSair = async () => {
    await sair();
    navigate('/');
  };

  return (
    <header className="app-header">
      <div className="app-header__inner">
        <Link to="/" className="app-header__brand">
          <img src="/blogif.png" alt="BlogIF" />
          <div className="app-header__brand-text">
            <span className="brand-name">BlogIF</span>
            <span className="brand-motto">Comunidade &amp; Saber • De Princípio ad Finem</span>
          </div>
        </Link>

        <nav className="app-header__nav">
          <Link to="/">Feed</Link>
          {!usuario && <Link to="/entrar">Entrar</Link>}
          {usuario && (
            <>
              <Link to="/postagens/nova">Nova Postagem</Link>
              <Link to="/minhas-postagens">Minhas Postagens</Link>
              <Link to="/chamados">Chamados</Link>
              <Link to="/minha-conta">Minha Conta</Link>
              {usuario.ehAdmin && <Link to="/admin">Admin</Link>}
              <button onClick={handleSair}>Sair</button>
            </>
          )}
        </nav>
      </div>
    </header>
  );
}
