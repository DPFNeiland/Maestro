/**
 * Campo de seleção pesquisável conectado à API.
 * Diferente de um `<select>` nativo, ele pesquisa opções remotamente e evita
 * carregar catálogos inteiros no navegador.
 */
import { Check, ChevronDown, LoaderCircle, Search, X } from 'lucide-react';
import { useEffect, useId, useRef, useState } from 'react';
import type { AuthenticationOption } from '../../services/auth';

interface SearchableSelectProps {
  label: string;
  placeholder: string;
  value: AuthenticationOption | null;
  onChange: (value: AuthenticationOption | null) => void;
  onSearch: (query: string, signal: AbortSignal) => Promise<AuthenticationOption[]>;
  error?: string;
  disabled?: boolean;
  disabledHint?: string;
  required?: boolean;
}

const MINIMUM_QUERY_LENGTH = 2;
const SEARCH_DEBOUNCE_MS = 300;

/** Campo de busca assíncrona sem dados locais; as opções vêm exclusivamente da API. */
export function SearchableSelect({
  label,
  placeholder,
  value,
  onChange,
  onSearch,
  error,
  disabled = false,
  disabledHint,
  required = false,
}: SearchableSelectProps) {
  const inputId = useId();
  const listboxId = `${inputId}-options`;
  const [query, setQuery] = useState(value?.name ?? '');
  const [options, setOptions] = useState<AuthenticationOption[]>([]);
  const [isOpen, setIsOpen] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [searchError, setSearchError] = useState<string | null>(null);
  const containerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    setQuery(value?.name ?? '');
  }, [value]);

  useEffect(() => {
    // Fecha a lista quando o clique acontece fora do campo.
    function handlePointerDown(event: MouseEvent) {
      if (!containerRef.current?.contains(event.target as Node)) setIsOpen(false);
    }

    document.addEventListener('mousedown', handlePointerDown);
    return () => document.removeEventListener('mousedown', handlePointerDown);
  }, []);

  useEffect(() => {
    // Debounce reduz chamadas enquanto o usuário ainda está digitando.
    const normalizedQuery = query.trim();
    if (!isOpen || normalizedQuery.length < MINIMUM_QUERY_LENGTH || value?.name === query) {
      setOptions([]);
      setIsLoading(false);
      return;
    }

    // Cada pesquisa tem seu próprio controller. Ao mudar query, o cleanup
    // cancela a pesquisa anterior e evita respostas fora de ordem.
    const controller = new AbortController();
    const timeout = window.setTimeout(async () => {
      setIsLoading(true);
      setSearchError(null);
      try {
        setOptions(await onSearch(normalizedQuery, controller.signal));
      } catch (caughtError) {
        if (!(caughtError instanceof DOMException && caughtError.name === 'AbortError')) {
          setOptions([]);
          setSearchError('Não foi possível buscar as opções. Tente novamente.');
        }
      } finally {
        if (!controller.signal.aborted) setIsLoading(false);
      }
    }, SEARCH_DEBOUNCE_MS);

    return () => {
      controller.abort();
      window.clearTimeout(timeout);
    };
  }, [isOpen, onSearch, query, value]);

  // A mensagem exibida depende da prioridade: erro, query curta ou lista vazia.
  const message = searchError
    ?? (query.trim().length < MINIMUM_QUERY_LENGTH
      ? `Digite ao menos ${MINIMUM_QUERY_LENGTH} caracteres para pesquisar.`
      : !isLoading && options.length === 0
        ? 'Nenhuma opção encontrada.'
        : null);

  return (
    <div className="w-full" ref={containerRef}>
      <label className="mb-2 block font-inter text-sm font-medium text-maestro-navy" htmlFor={inputId}>
        {label}{required && <span aria-hidden="true"> *</span>}
      </label>
      <div className="relative">
        <Search className="pointer-events-none absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} aria-hidden="true" />
        <input
          id={inputId}
          type="text"
          role="combobox"
          aria-autocomplete="list"
          aria-controls={isOpen ? listboxId : undefined}
          aria-expanded={isOpen}
          aria-invalid={Boolean(error)}
          aria-describedby={error ? `${inputId}-error` : disabledHint ? `${inputId}-hint` : undefined}
          autoComplete="off"
          placeholder={placeholder}
          value={query}
          disabled={disabled}
          onFocus={() => setIsOpen(true)}
          onChange={(event) => {
            setQuery(event.target.value);
            if (value) onChange(null);
            setIsOpen(true);
          }}
          className={`h-12 w-full rounded-lg border bg-white py-0 pl-11 pr-20 font-inter text-sm text-maestro-navy outline-none transition placeholder:text-slate-400 focus:border-maestro-tealLight focus:ring-2 focus:ring-maestro-teal/20 disabled:cursor-not-allowed disabled:bg-slate-100 ${error ? 'border-red-500' : 'border-slate-300'}`}
        />
        <div className="absolute inset-y-0 right-0 flex items-center gap-1 pr-3">
          {isLoading && <LoaderCircle className="animate-spin text-maestro-teal" size={18} aria-label="Buscando opções" />}
          {value && !disabled && (
            <button type="button" className="rounded p-1 text-slate-500 hover:text-maestro-navy focus:outline-none focus:ring-2 focus:ring-maestro-tealLight" onClick={() => onChange(null)} aria-label={`Limpar ${label}`}>
              <X size={17} aria-hidden="true" />
            </button>
          )}
          <ChevronDown className="text-slate-500" size={18} aria-hidden="true" />
        </div>
        {isOpen && !disabled && (
          <div className="absolute z-20 mt-2 max-h-56 w-full overflow-auto rounded-lg border border-slate-200 bg-white p-1 shadow-lg" id={listboxId} role="listbox" aria-label={`Opções de ${label}`}>
            {message ? <p className="px-3 py-2 text-sm text-slate-500">{message}</p> : options.map((option) => (
              <button key={option.id} type="button" role="option" aria-selected={value?.id === option.id} className="flex w-full items-center justify-between rounded-md px-3 py-2.5 text-left text-sm text-maestro-navy hover:bg-slate-50 focus:bg-slate-50 focus:outline-none" onMouseDown={(event) => event.preventDefault()} onClick={() => { onChange(option); setQuery(option.name); setIsOpen(false); }}>
                {option.name}
                {value?.id === option.id && <Check className="text-maestro-teal" size={17} aria-hidden="true" />}
              </button>
            ))}
          </div>
        )}
      </div>
      {disabledHint && disabled && <p id={`${inputId}-hint`} className="mt-1.5 text-xs text-slate-500">{disabledHint}</p>}
      {error && <p id={`${inputId}-error`} className="mt-1.5 text-xs text-red-600">{error}</p>}
    </div>
  );
}
