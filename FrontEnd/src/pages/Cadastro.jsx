import { Link, useNavigate } from 'react-router-dom';
import AuthLayout from '../components/layout/AuthLayout.jsx';
import authCadastro from '../assets/auth-cadastro.jpg';
import Alert from '../components/ui/Alert.jsx';
import Button from '../components/ui/Button.jsx';
import Input from '../components/ui/Input.jsx';
import { useForm } from '../hooks/useForm.js';
import { useRequest } from '../hooks/useRequest.js';
import * as usuariosService from '../services/usuariosService.js';
import { maskPhone, onlyDigits } from '../utils/masks.js';
import { validateCadastro } from '../utils/validators.js';

const INITIAL = { nome: '', sobrenome: '', telefone: '', email: '', senha: '', confirmarSenha: '' };
const MASKS = { telefone: maskPhone };

export default function Cadastro() {
  const navigate = useNavigate();
  const { execute, loading, error } = useRequest(usuariosService.cadastrar);
  const form = useForm({ initialValues: INITIAL, validate: validateCadastro, masks: MASKS });
  const { values, errors, handleChange, handleBlur } = form;

  const enviar = async (v) => {
    const email = v.email.trim();
    const resultado = await execute({
      nome: v.nome.trim(),
      sobrenome: v.sobrenome.trim(),
      telefone: onlyDigits(v.telefone),
      email,
      senha: v.senha,
    });
    if (resultado.ok) navigate('/login', { state: { cadastroConcluido: true, email } });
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
      eyebrow="Cadastro"
      title="Crie a sua conta"
      subtitle="Um cadastro simples para colaboradores da Divine Music. Leva menos de dois minutos."
      media={
        <img
          className="art"
          src={authCadastro}
          alt=""
          width="1200"
          height="1590"
          fetchpriority="high"
        />
      }
      mediaSide="right"
      asideEyebrow="Cuidado em cada detalhe"
      asideTitle="Véus, broches e peças escolhidas para acompanhar a sua fé."
    >
      <form className="auth__form" onSubmit={form.handleSubmit(enviar)} noValidate>
        <div className="auth__row">
          <Input label="Nome" autoComplete="given-name" {...campo('nome')} />
          <Input label="Sobrenome" autoComplete="family-name" {...campo('sobrenome')} />
        </div>
        <div className="auth__row">
          <Input
            label="E-mail"
            type="email"
            autoComplete="email"
            inputMode="email"
            {...campo('email')}
          />
          <Input
            label="Telefone"
            type="tel"
            autoComplete="tel-national"
            inputMode="numeric"
            placeholder="(11) 91234-5678"
            {...campo('telefone')}
          />
        </div>
        <div className="auth__row">
          <Input
            label="Senha"
            type="password"
            autoComplete="new-password"
            placeholder="Mínimo de 6 caracteres"
            {...campo('senha')}
          />
          <Input
            label="Confirmar senha"
            type="password"
            autoComplete="new-password"
            {...campo('confirmarSenha')}
          />
        </div>

        {error && <Alert variant="error">{error.message}</Alert>}

        <Button type="submit" loading={loading} className="auth__submit">
          {loading ? 'Cadastrando...' : 'Cadastrar'}
        </Button>
        <p className="auth__alt">
          Já tem cadastro? <Link to="/login">Entrar</Link>
        </p>
      </form>
    </AuthLayout>
  );
}
