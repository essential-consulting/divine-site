import { useCallback, useMemo, useState } from 'react';

// Estado e validação de formulários. Erros só aparecem depois que o campo é visitado
// ou o envio é tentado. `validate` e `masks` devem ser estáveis (definidos fora do componente).
export function useForm({ initialValues, validate, masks = {} }) {
  const [values, setValues] = useState(initialValues);
  const [touched, setTouched] = useState({});
  const [submitted, setSubmitted] = useState(false);

  const errors = useMemo(() => validate(values), [validate, values]);

  const visibleErrors = useMemo(() => {
    const out = {};
    Object.keys(errors).forEach((campo) => {
      if (submitted || touched[campo]) out[campo] = errors[campo];
    });
    return out;
  }, [errors, touched, submitted]);

  const handleChange = useCallback(
    (event) => {
      const { name, value } = event.target;
      const novo = masks[name] ? masks[name](value) : value;
      setValues((prev) => ({ ...prev, [name]: novo }));
    },
    [masks],
  );

  const handleBlur = useCallback((event) => {
    const { name } = event.target;
    setTouched((prev) => (prev[name] ? prev : { ...prev, [name]: true }));
  }, []);

  const handleSubmit = useCallback(
    (onValid) => async (event) => {
      event.preventDefault();
      setSubmitted(true);
      if (Object.keys(errors).length > 0) {
        requestAnimationFrame(() => document.querySelector('[aria-invalid="true"]')?.focus());
        return;
      }
      await onValid(values);
    },
    [errors, values],
  );

  return { values, errors: visibleErrors, handleChange, handleBlur, handleSubmit };
}
