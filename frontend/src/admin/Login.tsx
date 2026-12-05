import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api';
import Icon from '../components/Icon';

export default function Login() {
  const nav = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [err, setErr] = useState('');
  async function submit(e: React.FormEvent) {
    e.preventDefault();
    setErr('');
    try {
      const r = await api<{ token: string }>('/api/auth/login', { method: 'POST', json: { email, password } });
      localStorage.setItem('sm24_admin_token', r.token);
      nav('/admin');
    } catch { setErr('Неверный email или пароль'); }
  }
  return (
    <div className="admin-login">
      <form onSubmit={submit}>
        <div className="logo"><span className="logo__mark"><Icon name="tooth" size={22} /></span><span className="logo__text">stommarket<b>24</b></span></div>
        <h1>Вход в админ-панель</h1>
        <label className="field"><span>Email</span><input type="email" value={email} onChange={(e) => setEmail(e.target.value)} autoComplete="username" required /></label>
        <label className="field"><span>Пароль</span><input type="password" value={password} onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" required /></label>
        {err && <p className="error">{err}</p>}
        <button className="btn btn--lime btn--block">Войти</button>
      </form>
    </div>
  );
}
