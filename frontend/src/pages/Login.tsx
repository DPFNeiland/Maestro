import { LoginForm } from '../components/auth/LoginForm';
import { AuthLayout } from '../components/layout/AuthLayout';

export function Login() {
  return (
    <AuthLayout>
      <LoginForm />
    </AuthLayout>
  );
}
// o arquivo Login.tsx é a página de login da aplicação, que utiliza o componente AuthLayout para fornecer um layout consistente e o componente LoginForm para renderizar o formulário de login.