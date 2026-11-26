import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './contexts/AuthContext';
import { Header } from './components/Header';
import { RotaProtegida } from './components/RotaProtegida';
import { FeedPage } from './pages/FeedPage';
import { PostagemDetalhePage } from './pages/PostagemDetalhePage';
import { EntrarPage } from './pages/EntrarPage';
import { MinhaContaPage } from './pages/MinhaContaPage';
import { MinhasPostagensPage } from './pages/MinhasPostagensPage';
import { PostagemFormPage } from './pages/PostagemFormPage';
import { ChamadosPage } from './pages/ChamadosPage';
import { AdminPage } from './pages/AdminPage';
import './styles/main.scss';

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <div className="app-layout">
          <Header />
          <main className="app-main">
            <div className="app-main__container">
              <Routes>
                <Route path="/" element={<FeedPage />} />
                <Route path="/postagens/:id" element={<PostagemDetalhePage />} />
                <Route path="/entrar" element={<EntrarPage />} />
                <Route
                  path="/minha-conta"
                  element={<RotaProtegida><MinhaContaPage /></RotaProtegida>}
                />
                <Route
                  path="/minhas-postagens"
                  element={<RotaProtegida><MinhasPostagensPage /></RotaProtegida>}
                />
                <Route
                  path="/postagens/nova"
                  element={<RotaProtegida><PostagemFormPage /></RotaProtegida>}
                />
                <Route
                  path="/postagens/:id/editar"
                  element={<RotaProtegida><PostagemFormPage /></RotaProtegida>}
                />
                <Route
                  path="/chamados"
                  element={<RotaProtegida><ChamadosPage /></RotaProtegida>}
                />
                <Route
                  path="/admin"
                  element={<RotaProtegida adminOnly><AdminPage /></RotaProtegida>}
                />
              </Routes>
            </div>
          </main>
          <footer className="app-footer">
            BlogIF © {new Date().getFullYear()} — Comunidade &amp; Saber • De Princípio ad Finem
          </footer>
        </div>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
