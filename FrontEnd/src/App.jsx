import { AuthProvider } from './context/AuthContext.jsx';
import { AccessibilityProvider } from './context/AccessibilityContext.jsx';
import AppRoutes from './routes/AppRoutes.jsx';

export default function App() {
  return (
    <AccessibilityProvider>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </AccessibilityProvider>
  );
}
