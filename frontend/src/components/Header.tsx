import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { useI18n } from '../i18n';
import { useCart } from '../cart';
import type { Lang } from '../api';
import Icon from './Icon';

export const INSTAGRAM = 'https://www.instagram.com/stommarket24_/';

export default function Header() {
  const { t, lang, setLang } = useI18n();
  const cart = useCart();
  const nav = useNavigate();
  const [q, setQ] = useState('');
  const [open, setOpen] = useState(false);
  const [bump, setBump] = useState(false);
  const [scrolled, setScrolled] = useState(false);

  useEffect(() => {
    if (!cart.flash) return;
    setBump(true);
    const id = setTimeout(() => setBump(false), 500);
    return () => clearTimeout(id);
  }, [cart.flash]);
  useEffect(() => {
    const on = () => setScrolled(window.scrollY > 20);
    window.addEventListener('scroll', on, { passive: true });
    return () => window.removeEventListener('scroll', on);
  }, []);

  function submit(e: React.FormEvent) {
    e.preventDefault();
    nav(`/catalog?q=${encodeURIComponent(q.trim())}`);
    setOpen(false);
  }

  return (
    <>
      <div className="topbar">
        <div className="container topbar__in">
          <span><Icon name="truck" size={16} /> {t('top.note')}</span>
          <div className="langs">
            {(['hy', 'ru', 'en'] as Lang[]).map((l) => (
              <button key={l} className={l === lang ? 'is-active' : ''} onClick={() => setLang(l)}>{l.toUpperCase()}</button>
            ))}
          </div>
        </div>
      </div>
      <header className={`header ${scrolled ? 'is-scrolled' : ''}`}>
        <div className="container header__in">
          <Link to="/" className="logo" onClick={() => setOpen(false)}>
            <span className="logo__mark"><Icon name="tooth" size={22} /></span>
            <span className="logo__text">stommarket<b>24</b></span>
          </Link>
          <nav className={`nav ${open ? 'is-open' : ''}`}>
            <NavLink to="/catalog" onClick={() => setOpen(false)}>{t('nav.catalog')}</NavLink>
            <NavLink to="/delivery" onClick={() => setOpen(false)}>{t('nav.delivery')}</NavLink>
            <NavLink to="/track" onClick={() => setOpen(false)}>{t('nav.track')}</NavLink>
            <form className="search search--mobile" onSubmit={submit}>
              <input value={q} onChange={(e) => setQ(e.target.value)} placeholder={t('search.placeholder')} />
            </form>
          </nav>
          <form className="search" onSubmit={submit} role="search">
            <Icon name="search" size={18} />
            <input value={q} onChange={(e) => setQ(e.target.value)} placeholder={t('search.placeholder')} aria-label={t('search.placeholder')} />
          </form>
          <a className="header__ig" href={INSTAGRAM} target="_blank" rel="noreferrer" aria-label="Instagram"><Icon name="instagram" /></a>
          <Link to="/cart" className={`cartbtn ${bump ? 'is-bump' : ''}`} aria-label={t('nav.cart')}>
            <Icon name="cart" />
            {cart.count > 0 && <span className="cartbtn__n">{cart.count}</span>}
          </Link>
          <button className="burger" onClick={() => setOpen(!open)} aria-label="menu"><Icon name={open ? 'close' : 'menu'} /></button>
        </div>
      </header>
    </>
  );
}
