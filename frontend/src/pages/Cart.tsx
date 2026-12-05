import { Link } from 'react-router-dom';
import { formatPrice } from '../api';
import { useCart } from '../cart';
import { useI18n } from '../i18n';
import Icon from '../components/Icon';
import ProductImage from '../components/ProductImage';

export default function Cart() {
  const { t } = useI18n();
  const cart = useCart();
  if (!cart.lines.length) {
    return (
      <div className="container page empty">
        <Icon name="cart" size={48} />
        <h1>{t('cart.empty')}</h1>
        <p className="muted">{t('cart.emptyText')}</p>
        <Link to="/catalog" className="btn btn--lime">{t('nav.catalog')}</Link>
      </div>
    );
  }
  return (
    <div className="container page">
      <h1>{t('cart.title')}</h1>
      <div className="cartpage">
        <ul className="lines">
          {cart.lines.map((l) => (
            <li key={l.id} className="line">
              <Link to={`/product/${l.slug}`} className="line__img"><ProductImage src={l.image} alt={l.name} /></Link>
              <div className="line__info">
                <Link to={`/product/${l.slug}`}>{l.name}</Link>
                <span className="muted">{l.price != null ? formatPrice(l.price) : t('p.priceRequest')}</span>
              </div>
              <div className="qty">
                <button onClick={() => cart.setQty(l.id, l.qty - 1)} aria-label="-"><Icon name="minus" size={16} /></button>
                <input value={l.qty} onChange={(e) => cart.setQty(l.id, Number(e.target.value) || 1)} aria-label={t('p.qty')} />
                <button onClick={() => cart.setQty(l.id, l.qty + 1)} aria-label="+"><Icon name="plus" size={16} /></button>
              </div>
              <strong className="line__sum">{l.price != null ? formatPrice(l.price * l.qty) : '—'}</strong>
              <button className="line__rm" onClick={() => cart.remove(l.id)} aria-label={t('cart.remove')}><Icon name="trash" size={18} /></button>
            </li>
          ))}
        </ul>
        <Summary />
      </div>
    </div>
  );
}

export function Summary({ action = true }: { action?: boolean }) {
  const { t } = useI18n();
  const cart = useCart();
  return (
    <aside className="summary">
      <div className="summary__row"><span>{t('cart.delivery')}</span><b className="lime-text">{t('cart.free')}</b></div>
      <div className="summary__row summary__total"><span>{t('cart.total')}</span><b>{cart.total === 0 && cart.hasPriceRequests ? t('p.priceRequest') : `${formatPrice(cart.total)}${cart.hasPriceRequests ? ' +' : ''}`}</b></div>
      {cart.hasPriceRequests && <p className="summary__note">{t('cart.priceNote')}</p>}
      {action && (
        <>
          <Link to="/checkout" className="btn btn--lime btn--block btn--lg">{t('cart.checkout')} <Icon name="arrow" size={18} /></Link>
          <Link to="/catalog" className="btn btn--ghost-dark btn--block">{t('cart.continue')}</Link>
        </>
      )}
    </aside>
  );
}
