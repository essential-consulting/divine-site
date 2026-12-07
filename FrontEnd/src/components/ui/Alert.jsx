import './Alert.css';

const ICONES = { error: '!', success: '✓', info: 'i' };

// variant: 'error' | 'success' | 'info'
export default function Alert({ variant = 'info', children }) {
  return (
    <div className={`alert alert--${variant}`} role={variant === 'error' ? 'alert' : 'status'}>
      <span className="alert__icon" aria-hidden="true">
        {ICONES[variant]}
      </span>
      <div className="alert__text">{children}</div>
    </div>
  );
}
