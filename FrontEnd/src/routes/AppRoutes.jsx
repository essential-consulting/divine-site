import { Route, Routes } from 'react-router-dom';
import Layout from '../components/layout/Layout.jsx';
import Home from '../pages/Home.jsx';
import Cadastro from '../pages/Cadastro.jsx';
import Login from '../pages/Login.jsx';
import Painel from '../pages/Painel.jsx';
import NaoEncontrada from '../pages/NaoEncontrada.jsx';
import GuestRoute from './GuestRoute.jsx';
import ProtectedRoute from './ProtectedRoute.jsx';

export default function AppRoutes() {
  return (
    <Routes>
      {/* O painel tem layout próprio (sidebar) e não usa o cabeçalho/rodapé do site. */}
      <Route
        path="/painel"
        element={
          <ProtectedRoute>
            <Painel />
          </ProtectedRoute>
        }
      />

      <Route element={<Layout />}>
        <Route path="/" element={<Home />} />
        <Route
          path="/cadastro"
          element={
            <GuestRoute>
              <Cadastro />
            </GuestRoute>
          }
        />
        <Route
          path="/login"
          element={
            <GuestRoute>
              <Login />
            </GuestRoute>
          }
        />
        <Route path="*" element={<NaoEncontrada />} />
      </Route>
    </Routes>
  );
}
