/** Botão visual padrão, reutilizável em formulários e ações da aplicação. */
import { forwardRef, type ButtonHTMLAttributes } from 'react';

type ButtonProps = ButtonHTMLAttributes<HTMLButtonElement>;

export const Button = forwardRef<HTMLButtonElement, ButtonProps>(
  // `forwardRef` permite que um componente pai obtenha a referência do botão
  // para foco programático ou integração com bibliotecas de formulário.
  ({ children, className = '', type = 'button', ...props }, ref) => (
    <button
      ref={ref}
      type={type}
      className={`inline-flex h-12 w-full items-center justify-center rounded-lg bg-maestro-orange px-5 font-inter text-sm font-semibold text-white transition hover:bg-[#df3500] focus:outline-none focus:ring-2 focus:ring-maestro-orange focus:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-60 ${className}`}
      {...props}
    >
      {children}
    </button>
  ),
);

Button.displayName = 'Button';
