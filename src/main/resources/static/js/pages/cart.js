import { cart, esc, formatPrice, icon, layout, productImage, t, $ } from '../core.js';
import { summaryHtml } from '../summary.js';

layout();
const app = $('#app');

function render() {
  const lines = cart.lines();
  if (!lines.length) {
    app.innerHTML = `<div class="container page empty">${icon('cart', 48)}<h1>${t('cart.empty')}</h1><p class="muted">${t('cart.emptyText')}</p><a href="/catalog.html" class="btn btn--lime">${t('nav.catalog')}</a></div>`;
    return;
  }
  app.innerHTML = `
  <div class="container page">
    <h1>${t('cart.title')}</h1>
    <div class="cartpage">
      <ul class="lines">
        ${lines.map((l) => `
        <li class="line" data-id="${l.id}">
          <a href="/product.html?slug=${esc(l.slug)}" class="line__img">${productImage(l.image, l.name)}</a>
          <div class="line__info"><a href="/product.html?slug=${esc(l.slug)}">${esc(l.name)}</a>
            <span class="muted">${l.price != null ? formatPrice(l.price) : t('p.priceRequest')}</span></div>
          <div class="qty">
            <button data-act="dec" aria-label="-">${icon('minus', 16)}</button>
            <input data-act="set" value="${l.qty}" inputmode="numeric" aria-label="${t('p.qty')}">
            <button data-act="inc" aria-label="+">${icon('plus', 16)}</button>
          </div>
          <strong class="line__sum">${l.price != null ? formatPrice(l.price * l.qty) : '—'}</strong>
          <button class="line__rm" data-act="rm" aria-label="${t('cart.remove')}">${icon('trash', 18)}</button>
        </li>`).join('')}
      </ul>
      ${summaryHtml(true)}
    </div>
  </div>`;
}

app.addEventListener('click', (e) => {
  const btn = e.target.closest('[data-act]');
  if (!btn || btn.tagName === 'INPUT') return;
  const id = Number(btn.closest('.line').dataset.id);
  const line = cart.lines().find((l) => l.id === id);
  if (btn.dataset.act === 'inc') cart.setQty(id, line.qty + 1);
  if (btn.dataset.act === 'dec') cart.setQty(id, line.qty - 1);
  if (btn.dataset.act === 'rm') cart.remove(id);
  render();
});
app.addEventListener('change', (e) => {
  if (e.target.dataset.act !== 'set') return;
  cart.setQty(Number(e.target.closest('.line').dataset.id), Number(e.target.value));
  render();
});
render();
