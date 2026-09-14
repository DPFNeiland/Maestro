/**
 * Layout exclusivo das telas públicas de autenticação.
 * Recebe a tela concreta como `children` e fornece a composição visual em
 * duas áreas: identidade da marca e conteúdo do formulário.
 */
import type { PropsWithChildren } from 'react';

export function AuthLayout({ children }: PropsWithChildren) {
  return (
    <main className="min-h-screen bg-white lg:grid lg:grid-cols-2">
      <section className="relative overflow-hidden bg-maestro-navy px-6 py-12 text-white sm:px-12 lg:flex lg:min-h-screen lg:flex-col lg:justify-between lg:px-[12%] lg:py-16">
        <div className="absolute -right-32 -top-32 h-72 w-72 rounded-full border border-maestro-tealLight/50" />
        <div className="absolute -bottom-40 -left-32 h-80 w-80 rounded-full border border-maestro-tealLight/30" />
        <div className="relative">
          <span className="font-poppins text-3xl font-semibold tracking-tight">
            Maestro<span className="text-maestro-orange">.</span>
          </span>
        </div>
        <div className="relative mt-16 max-w-md lg:mt-0">
          <p className="font-poppins text-3xl font-semibold leading-tight sm:text-4xl">
            A solução no ritmo do seu negócio.
          </p>
          <p className="mt-5 max-w-sm font-inter text-sm leading-6 text-white/70">
            Governança de IA com clareza para decisões seguras, eficientes e orientadas a valor.
          </p>
        </div>
      </section>
      <section className="flex min-h-[55vh] items-center justify-center px-6 py-12 sm:px-12 lg:min-h-screen lg:px-[16%]">
        {children}
      </section>
    </main>
  );
}
