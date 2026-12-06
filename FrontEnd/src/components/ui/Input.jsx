import { useId, useState } from 'react';
import './Input.css';

// Campo com rótulo sempre visível, dica opcional e mensagem de erro associada ao input.
export default function Input({ label, error, hint, type = 'text', ...rest }) {
  const id = useId();
  const hintId = `${id}-dica`;
  const errorId = `${id}-erro`;
  const [visivel, setVisivel] = useState(false);
  const ehSenha = type === 'password';

  const describedBy =
    [hint ? hintId : null, error ? errorId : null].filter(Boolean).join(' ') || undefined;

  return (
    <div className={`field${error ? ' field--erro' : ''}`}>
      <label htmlFor={id} className="field__label">
        {label}
      </label>
      {hint && (
        <p id={hintId} className="field__hint">
          {hint}
        </p>
      )}
      <div className={`field__control${ehSenha ? ' field__control--senha' : ''}`}>
        <input
          id={id}
          type={ehSenha && visivel ? 'text' : type}
          aria-invalid={error ? 'true' : undefined}
          aria-describedby={describedBy}
          {...rest}
        />
        {ehSenha && (
          <button
            type="button"
            className="field__toggle"
            onClick={() => setVisivel((v) => !v)}
            aria-controls={id}
            aria-label={visivel ? 'Ocultar senha' : 'Mostrar senha'}
          >
            {visivel ? 'Ocultar' : 'Mostrar'}
          </button>
        )}
      </div>
      {error && (
        <p id={errorId} className="field__error" role="alert">
          {error}
        </p>
      )}
    </div>
  );
}
