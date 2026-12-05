import { cart, formatPrice, icon, t } from './core.js';

export function summaryHtml(withActions) {
  const total = cart.total();
  const req = cart.hasPriceRequests();
  const totalText = total === 0 && req ? t('p.priceRequest') : `${formatPrice(total)}${req ? ' +' : ''}`;
  return `
  <aside class="summary">
    <div class="summary__row"><span>${t('cart.delivery')}</span><b class="lime-text">${t('cart.free')}</b></div>
    <div class="summary__row summary__total"><span>${t('cart.total')}</span><b>${totalText}</b></div>
    ${req ? `<p class="summary__note">${t('cart.priceNote')}</p>` : ''}
    ${withActions ? `
      <a href="/checkout.html" class="btn btn--lime btn--block btn--lg">${t('cart.checkout')} ${icon('arrow', 18)}</a>
      <a href="/catalog.html" class="btn btn--ghost-dark btn--block">${t('cart.continue')}</a>` : ''}
  </aside>`;
}
