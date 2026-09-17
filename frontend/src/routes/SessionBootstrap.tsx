import { type PropsWithChildren, useEffect } from 'react';
import { restoreSession } from '../services/session';
import { useAuthStore } from '../store/authStore';

export function SessionBootstrap({ children }: PropsWithChildren) {
  const initialized = useAuthStore((state) => state.initialized);

  useEffect(() => {
    void restoreSession();
  }, []);

  if (!initialized) {
    return <div className="flex min-h-screen items-center justify-center text-sm text-slate-600" role="status">Restaurando sessão…</div>;
  }
  return children;
}
