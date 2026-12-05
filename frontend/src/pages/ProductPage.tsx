import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api, Product, formatPrice, pick } from '../api';
import { useI18n } from '../i18n';
import { useCart } from '../cart';
import Icon from '../components/Icon';
import ProductImage from '../components/ProductImage';
import ProductCard from '../components/ProductCard';

export default function ProductPage() {
  const { slug } = useParams();
  const { t, lang } = useI18n();
  const cart = useCart();
  const [data, setData] = useState<{ product: Product; related: Product[] } | null | 'missing'>(null);
  const [qty, setQty] = useState(1);
  const [added, setAdded] = useState(false);

  useEffect(() => {
    setData(null); setQty(1);
    api(`/api/products/${slug}`).then(setData).catch(() => setData('missing'));
    window.scrollTo(0, 0);
  }, [slug]);

  if (data === 'missing') return <div className="container page empty"><h1>{t('p.notFound')}</h1><Link to="/catalog" className="btn btn--dark">{t('nav.catalog')}</Link></div>;
  if (!data) return <div className="container page"><div className="card card--skeleton" style={{ height: 420 }} /></div>;
  const p = data.product;
  const name = pick(p, 'name', lang);
  const desc = pick(p, 'desc', lang);
  const stockLabel = { in_stock: t('p.inStock'), on_order: t('p.onOrder'), out: t('p.out') }[p.stock];

  return (
    <div className="container page">
      <nav className="crumbs">
        <Link to="/">Stommarket24</Link> / <Link to="/catalog">{t('nav.catalog')}</Link>
        {p.category_slug && <> / <Link to={`/catalog?category=${p.category_slug}`}>{pick(p as any, 'category', lang)}</Link></>}
      </nav>
      <div className="pdp">
        <div className="pdp__media">
          <ProductImage src={p.image} alt={name} brand={p.brand_name} />
          <div className="card__badges">
            {p.is_new && <span className="badge badge--lime">{t('p.new')}</span>}
            {p.is_featured && <span className="badge">{t('p.hit')}</span>}
          </div>
        </div>
        <div className="pdp__info">
          {p.brand_name && <Link to={`/catalog?brand=${p.brand_slug}`} className="card__brand">{p.brand_name}</Link>}
          <h1>{name}</h1>
          <p className="pdp__short">{pick(p, 'short', lang)}</p>
          <div className={`stock stock--${p.stock}`}><span />{stockLabel}</div>
          <div className="pdp__price">
            {p.price != null ? (
              <><strong>{formatPrice(p.price)}</strong>{p.old_price && <s>{formatPrice(p.old_price)}</s>}</>
            ) : <span className="price__req">{t('p.priceRequest')}</span>}
          </div>
          <div className="pdp__buy">
            <div className="qty">
              <button onClick={() => setQty(Math.max(1, qty - 1))} aria-label="-"><Icon name="minus" size={16} /></button>
              <input value={qty} onChange={(e) => setQty(Math.max(1, Number(e.target.value) || 1))} aria-label={t('p.qty')} />
              <button onClick={() => setQty(qty + 1)} aria-label="+"><Icon name="plus" size={16} /></button>
            </div>
            <button className="btn btn--lime btn--lg" disabled={p.stock === 'out'}
              onClick={() => { cart.add(p, name, qty); setAdded(true); setTimeout(() => setAdded(false), 1600); }}>
              <Icon name={added ? 'check' : 'cart'} size={18} /> {added ? t('p.added') : t('p.add')}
            </button>
          </div>
          <ul className="perks">
            <li><Icon name="shield" size={20} /> {t('p.original')}</li>
            <li><Icon name="truck" size={20} /> {t('p.freeDelivery')}</li>
            <li><Icon name="cash" size={20} /> {t('p.cash')}</li>
          </ul>
          {p.instagram_url && (
            <a href={p.instagram_url} target="_blank" rel="noreferrer" className="link-arrow"><Icon name="instagram" size={18} /> {t('p.instagram')}</a>
          )}
        </div>
      </div>
      <div className="pdp__details">
        {desc && (
          <section>
            <h2>{t('p.description')}</h2>
            <p>{desc}</p>
          </section>
        )}
        {p.specs.length > 0 && (
          <section>
            <h2>{t('p.specs')}</h2>
            <dl className="specs">
              {p.specs.map((s, i) => (
                <div key={i}><dt>{s[lang] || s.ru || s.en}</dt><dd>{s.value}</dd></div>
              ))}
            </dl>
          </section>
        )}
      </div>
      {data.related.length > 0 && (
        <section className="section">
          <h2>{t('p.related')}</h2>
          <div className="grid">{data.related.map((r) => <ProductCard key={r.id} p={r} />)}</div>
        </section>
      )}
    </div>
  );
}
