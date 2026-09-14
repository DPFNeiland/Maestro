/** Campo de texto padrão com label, erro acessível e conteúdo opcional à direita. */
import { forwardRef, type InputHTMLAttributes, type ReactNode } from 'react';

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string;
  error?: string;
  endAdornment?: ReactNode;
}

export const Input = forwardRef<HTMLInputElement, InputProps>(
  // O componente mantém os atributos nativos do input para continuar flexível
  // sem duplicar propriedades como type, name, value e onChange.
  ({ className = '', error, endAdornment, id, label, ...inputProps }, ref) => {
    const inputId = id ?? inputProps.name;

    return (
      <div className="w-full">
        <label
          className="mb-2 block font-inter text-sm font-medium text-maestro-navy"
          htmlFor={inputId}
        >
          {label}
        </label>
        <div className="relative">
          <input
            ref={ref}
            id={inputId}
            className={`h-12 w-full rounded-lg border bg-white px-4 font-inter text-sm text-maestro-navy outline-none transition placeholder:text-slate-400 focus:border-maestro-tealLight focus:ring-2 focus:ring-maestro-teal/20 disabled:cursor-not-allowed disabled:bg-slate-100 ${endAdornment ? 'pr-12' : ''} ${error ? 'border-red-500' : 'border-slate-300'} ${className}`}
            aria-invalid={Boolean(error)}
            aria-describedby={error ? `${inputId}-error` : undefined}
            {...inputProps}
          />
          {endAdornment && (
            <div className="absolute inset-y-0 right-0 flex items-center pr-3">
              {endAdornment}
            </div>
          )}
        </div>
        {error && (
          <p id={`${inputId}-error`} className="mt-1.5 text-xs text-red-600">
            {error}
          </p>
        )}
      </div>
    );
  },
);

Input.displayName = 'Input';
