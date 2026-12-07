import { Link } from 'react-router-dom';
import Spinner from './Spinner.jsx';
import './Button.css';

// variant: 'primary' (amarelo) | 'secondary' (contorno escuro) | 'light' (contorno claro)
// Com a prop `to` vira um link; caso contrário, um botão.
export default function Button({
  children,
  variant = 'primary',
  loading = false,
  to,
  className = '',
  disabled,
  type = 'button',
  ...rest
}) {
  const classes = `btn btn--${variant} ${className}`.trim();

  if (to) {
    return (
      <Link to={to} className={classes} {...rest}>
        <span>{children}</span>
      </Link>
    );
  }

  return (
    <button
      type={type}
      className={classes}
      disabled={disabled || loading}
      aria-busy={loading || undefined}
      {...rest}
    >
      {loading && <Spinner />}
      <span>{children}</span>
    </button>
  );
}
