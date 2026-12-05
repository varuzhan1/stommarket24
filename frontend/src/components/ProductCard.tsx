import { Link } from 'react-router-dom';
import { Product, formatPrice, pick } from '../api';
import { useI18n } from '../i18n';
import { useCart } from '../cart';
import Icon from './Icon';
import ProductImage from './ProductImage';
import { useState } from 'react';

export default function ProductCard({ p }: { p: Product }) {
  const { lang, t } = useI18n();
  const cart = useCart();
  const [added, setAdded] = useState(false);
  const name = pick(p, 'name', lang);
  return (
    <article className="card">
      <Link to={`/product/${p.slug}`} className="card__media">
        <ProductImage src={p.image} alt={name} brand={p.brand_name} />
        <div className="card__badges">
          {p.is_new && <span className="badge badge--lime">{t('p.new')}</span>}
          {p.is_featured && <span className="badge">{t('p.hit')}</span>}
        </div>
      </Link>
      <div className="card__body">
        {p.brand_name && <div className="card__brand">{p.brand_name}</div>}
        <Link to={`/product/${p.slug}`} className="card__title">{name}</Link>
        <p className="card__short">{pick(p, 'short', lang)}</p>
        <div className="card__foot">
          <div className="price">
            {p.price != null ? (
              <>
                <strong>{formatPrice(p.price)}</strong>
                {p.old_price && <s>{formatPrice(p.old_price)}</s>}
              </>
            ) : (
              <span className="price__req">{t('p.priceRequest')}</span>
            )}
          </div>
          <button
            className={`btn btn--icon ${added ? 'is-added' : ''}`}
            disabled={p.stock === 'out'}
            aria-label={t('p.add')}
            title={t('p.add')}
            onClick={() => { cart.add(p, name); setAdded(true); setTimeout(() => setAdded(false), 1400); }}
          >
            <Icon name={added ? 'check' : 'cart'} size={20} />
          </button>
        </div>
      </div>
    </article>
  );
}
