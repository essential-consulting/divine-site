import { Link, useLocation, useNavigate } from 'react-router-dom';
import AuthLayout from '../components/layout/AuthLayout.jsx';
import authLogin from '../assets/auth-login.jpg';
import Alert from '../components/ui/Alert.jsx';
import Button from '../components/ui/Button.jsx';
import Input from '../components/ui/Input.jsx';
import { useAuth } from '../hooks/useAuth.js';
import { useForm } from '../hooks/useForm.js';
import { useRequest } from '../hooks/useRequest.js';
import { validateLogin } from '../utils/validators.js';

export default function Login() {
  const location = useLocation();
  const navigate = useNavigate();
  const { login } = useAuth();
  const { execute, loading, error } = useRequest(login);

  const cadastroConcluido = Boolean(location.state?.cadastroConcluido);
  const form = useForm({
    initialValues: { email: location.state?.email || '', senha: '' },
    validate: validateLogin,
  });
  const { values, errors, handleChange, handleBlur } = form;

  const enviar = async (v) => {
    const resultado = await execute({ email: v.email.trim(), senha: v.senha });
    if (resultado.ok) navigate(location.state?.from?.pathname || '/painel', { replace: true });
  };

  const campo = (name) => ({
    name,
    value: values[name],
    error: errors[name],
    onChange: handleChange,
    onBlur: handleBlur,
  });

  return (
    <AuthLayout
      eyebrow="Área do colaborador"
      title="Bem-vindo de volta"
      subtitle="Entre com o seu e-mail e a sua senha para acessar a área do colaborador."
      media={
        <img
          className="art"
          src={authLogin}
          alt=""
          width="1200"
          height="1800"
          fetchpriority="high"
        />
      }
      mediaSide="left"
      asideEyebrow="Divine Music"
      asideTitle="Bolsas, maletas e acessórios para organizar o dia com elegância."
    >
      <form className="auth__form" onSubmit={form.handleSubmit(enviar)} noValidate>
        {cadastroConcluido && !error && (
          <Alert variant="success">
            Cadastro realizado com sucesso! Entre com seu e-mail e sua senha.
          </Alert>
        )}

        <Input
          label="E-mail"
          type="email"
          autoComplete="email"
          inputMode="email"
          {...campo('email')}
        />
        <Input label="Senha" type="password" autoComplete="current-password" {...campo('senha')} />

        {error && <Alert variant="error">{error.message}</Alert>}

        <Button type="submit" loading={loading} className="auth__submit">
          {loading ? 'Acessando...' : 'Acessar'}
        </Button>
        <p className="auth__alt">
          Não está cadastrado? <Link to="/cadastro">Cadastre-se</Link>
        </p>
      </form>
    </AuthLayout>
  );
}
