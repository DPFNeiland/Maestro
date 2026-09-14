/** Página pública que combina o layout de autenticação e o formulário de login. */
import { LoginForm } from '../components/auth/LoginForm';
import { AuthLayout } from '../components/layout/AuthLayout';

export function Login() {
  return (
    <AuthLayout>
      <LoginForm />
    </AuthLayout>
  );
}