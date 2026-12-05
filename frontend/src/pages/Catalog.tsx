import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api, Meta, Product, pick } from '../api';
import { useI18n } from '../i18n';
import ProductCard from '../components/ProductCard';
import Icon from '../components/Icon';

export default function Catalog({ meta }: { meta: Meta | null }) {
  const { t, lang } = useI18n();
  const [sp, setSp] = useSearchParams();
  const [items, setItems] = useState<Product[] | null>(null);
  const [showFilters, setShowFilters] = useState(false);
  const category = sp.get('category') || '';
  const brands = (sp.get('brand') || '').split(',').filter(Boolean);
  const q = sp.get('q') || '';
  const sort = sp.get('sort') || 'popular';

  useEffect(() => {
    setItems(null);
    api<Product[]>(`/api/products?${sp.toString()}`).then(setItems).catch(() => setItems([]));
  }, [sp]);

  function set(key: string, val: string) {
    const n = new URLSearchParams(sp);
    if (val) n.set(key, val); else n.delete(key);
    setSp(n);
  }
  function toggleBrand(slug: string) {
    const next = brands.includes(slug) ? brands.filter((b) => b !== slug) : [...brands, slug];
    set('brand', next.join(','));
  }
  const cat = meta?.categories.find((c) => c.slug === category);

  return (
    <div className="container page">
      <div className="page__head">
        <h1>{cat ? pick(cat, 'name', lang) : t('catalog.title')}</h1>
        {q && <p className="muted">«{q}»</p>}
      </div>
      <div className="catalog">
        <aside className={`filters ${showFilters ? 'is-open' : ''}`}>
          <div className="filters__group">
            <h4>{t('home.categories')}</h4>
            <button className={!category ? 'is-active' : ''} onClick={() => set('category', '')}>{t('catalog.all')}</button>
            {meta?.categories.filter((c) => c.count).map((c) => (
              <button key={c.id} className={category === c.slug ? 'is-active' : ''} onClick={() => set('category', c.slug)}>
                {pick(c, 'name', lang)} <span>{c.count}</span>
              </button>
            ))}
          </div>
          <div className="filters__group">
            <h4>{t('catalog.brands')}</h4>
            {meta?.brands.map((b) => (
              <label key={b.id} className="check">
                <input type="checkbox" checked={brands.includes(b.slug)} onChange={() => toggleBrand(b.slug)} />
                {b.name} <span>{b.count}</span>
              </label>
            ))}
          </div>
          {(category || brands.length > 0 || q) && (
            <button className="btn btn--ghost-dark btn--sm" onClick={() => setSp({})}>{t('catalog.reset')}</button>
          )}
        </aside>
        <div>
          <div className="toolbar">
            <button className="btn btn--ghost-dark btn--sm filters-toggle" onClick={() => setShowFilters(!showFilters)}>
              <Icon name="layers" size={16} /> {t('catalog.filters')}
            </button>
            <span className="muted">{t('catalog.found')}: {items?.length ?? '…'}</span>
            <select value={sort} onChange={(e) => set('sort', e.target.value)} aria-label={t('catalog.sort')}>
              {['popular', 'new', 'price_asc', 'price_desc', 'name'].map((s) => <option key={s} value={s}>{t(`sort.${s}` as any)}</option>)}
            </select>
          </div>
          {items === null ? (
            <div className="grid">{[...Array(6)].map((_, i) => <div key={i} className="card card--skeleton" />)}</div>
          ) : items.length ? (
            <div className="grid">{items.map((p) => <ProductCard key={p.id} p={p} />)}</div>
          ) : (
            <div className="empty"><Icon name="search" size={40} /><p>{t('catalog.empty')}</p></div>
          )}
        </div>
      </div>
    </div>
  );
}
