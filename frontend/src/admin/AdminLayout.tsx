import { NavLink, Navigate, Outlet, useNavigate } from 'react-router-dom';
import Icon from '../components/Icon';

export default function AdminLayout() {
  const nav = useNavigate();
  if (!localStorage.getItem('sm24_admin_token')) return <Navigate to="/admin/login" replace />;
  return (
    <div className="admin">
      <aside className="admin__side">
        <div className="logo"><span className="logo__mark"><Icon name="tooth" size={20} /></span><span className="logo__text">admin<b>24</b></span></div>
        <NavLink end to="/admin"><Icon name="gauge" size={18} /> Обзор</NavLink>
        <NavLink to="/admin/orders"><Icon name="box" size={18} /> Заказы</NavLink>
        <NavLink to="/admin/products"><Icon name="tooth" size={18} /> Товары</NavLink>
        <NavLink to="/admin/categories"><Icon name="layers" size={18} /> Категории и бренды</NavLink>
        <NavLink to="/admin/messages"><Icon name="phone" size={18} /> Заявки на звонок</NavLink>
        <div className="admin__spacer" />
        <a href="/" target="_blank" rel="noreferrer"><Icon name="arrow" size={18} /> Открыть сайт</a>
        <button onClick={() => { localStorage.removeItem('sm24_admin_token'); nav('/admin/login'); }}><Icon name="close" size={18} /> Выйти</button>
      </aside>
      <main className="admin__main"><Outlet /></main>
    </div>
  );
}
