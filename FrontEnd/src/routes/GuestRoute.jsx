import { Navigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth.js';

// Páginas de login/cadastro não fazem sentido para quem já está logado.
export default function GuestRoute({ children }) {
  const { isAuthenticated } = useAuth();
  if (isAuthenticated) return <Navigate to="/painel" replace />;
  return children;
}
