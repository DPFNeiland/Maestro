/**
 * Ponto de entrada do frontend.
 * Monta o React no elemento `root`, ativa o roteador e carrega os estilos
 * globais antes de entregar o controle para `AppRoutes`.
 */
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import './index.css';
import { AppRoutes } from './routes/AppRoutes';
import { SessionBootstrap } from './routes/SessionBootstrap';

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <SessionBootstrap><AppRoutes /></SessionBootstrap>
    </BrowserRouter>
  </StrictMode>,
);
