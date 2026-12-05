import { API, api, badges, bindCards, cart, esc, icon, lang, layout, pick, priceHtml, productCard, productImage, qs, t, $ } from '../core.js';

layout();
const app = $('#app');
let data;
try {
  data = await api(`${API}/products/${encodeURIComponent(qs('slug') || '')}`);
} catch {
  app.innerHTML = `<div class="container page empty"><h1>${t('p.notFound')}</h1><a href="/catalog.html" class="btn btn--dark">${t('nav.catalog')}</a></div>`;
  throw new Error('not found');
}
const p = data.product;
const name = pick(p, 'name');
const desc = pick(p, 'desc');
document.title = `${name} — Stommarket24`;
const stockLabel = { in_stock: t('p.inStock'), on_order: t('p.onOrder'), out: t('p.out') }[p.stock];

app.innerHTML = `
<div class="container page">
  <nav class="crumbs"><a href="/">Stommarket24</a> / <a href="/catalog.html">${t('nav.catalog')}</a>
    ${p.category_slug ? ` / <a href="/catalog.html?category=${esc(p.category_slug)}">${esc(pick(p, 'category'))}</a>` : ''}</nav>
  <div class="pdp">
    <div class="pdp__media">${productImage(p.image, name, p.brand_name)}${badges(p)}</div>
    <div class="pdp__info">
      ${p.brand_name ? `<a href="/catalog.html?brand=${esc(p.brand_slug)}" class="card__brand">${esc(p.brand_name)}</a>` : ''}
      <h1>${esc(name)}</h1>
      <p class="pdp__short">${esc(pick(p, 'short'))}</p>
      <div class="stock stock--${p.stock}"><span></span>${stockLabel}</div>
      ${priceHtml(p, 'pdp__price')}
      <div class="pdp__buy">
        <div class="qty">
          <button data-q="-1" aria-label="-">${icon('minus', 16)}</button>
          <input id="qty" value="1" inputmode="numeric" aria-label="${t('p.qty')}">
          <button data-q="1" aria-label="+">${icon('plus', 16)}</button>
        </div>
        <button class="btn btn--lime btn--lg" id="add" ${p.stock === 'out' ? 'disabled' : ''}>${icon('cart', 18)} ${t('p.add')}</button>
      </div>
      <ul class="perks">
        <li>${icon('shield', 20)} ${t('p.original')}</li>
        <li>${icon('truck', 20)} ${t('p.freeDelivery')}</li>
        <li>${icon('cash', 20)} ${t('p.cash')}</li>
      </ul>
      ${p.instagram_url ? `<a href="${esc(p.instagram_url)}" target="_blank" rel="noreferrer" class="link-arrow">${icon('instagram', 18)} ${t('p.instagram')}</a>` : ''}
    </div>
  </div>
  <div class="pdp__details">
    ${desc ? `<section><h2>${t('p.description')}</h2><p>${esc(desc)}</p></section>` : ''}
    ${p.specs.length ? `<section><h2>${t('p.specs')}</h2><dl class="specs">${p.specs.map((s) => `<div><dt>${esc(s[lang] || s.ru || s.en)}</dt><dd>${esc(s.value)}</dd></div>`).join('')}</dl></section>` : ''}
  </div>
  ${data.related.length ? `<section class="section"><h2>${t('p.related')}</h2><div class="grid" id="related">${data.related.map(productCard).join('')}</div></section>` : ''}
</div>`;

const qtyInput = $('#qty');
app.querySelectorAll('[data-q]').forEach((b) => b.addEventListener('click', () => {
  qtyInput.value = Math.max(1, (Number(qtyInput.value) || 1) + Number(b.dataset.q));
}));
$('#add').addEventListener('click', (e) => {
  cart.add(p, Math.max(1, Number(qtyInput.value) || 1));
  const btn = e.currentTarget;
  btn.innerHTML = `${icon('check', 18)} ${t('p.added')}`;
  setTimeout(() => (btn.innerHTML = `${icon('cart', 18)} ${t('p.add')}`), 1600);
});
if (data.related.length) bindCards($('#related'), data.related);

// Members of a clinic can also put the product into the clinic's shared cart.
api(`${API}/account/me`).then((me) => {
  const clinics = me.clinics || [];
  if (!clinics.length || p.stock === 'out') return;
  const sel = clinics.length > 1
    ? `<select id="clinicSel" class="clinic-sel">${clinics.map((c) => `<option value="${c.id}">${esc(c.name)}</option>`).join('')}</select>` : '';
  $('.pdp__buy').insertAdjacentHTML('beforeend', `${sel}<button class="btn btn--ghost-dark btn--lg" id="addClinic">${icon('users', 18)} ${t('p.addClinic')}</button>`);
  $('#addClinic').addEventListener('click', async (e) => {
    const btn = e.currentTarget;
    const clinicId = $('#clinicSel')?.value || clinics[0].id;
    btn.disabled = true;
    try {
      await api(`${API}/clinics/${clinicId}/cart/items`, { method: 'POST', json: { id: p.id, qty: Math.max(1, Number(qtyInput.value) || 1) } });
      btn.innerHTML = `${icon('check', 18)} ${t('p.addedClinic')}`;
      setTimeout(() => (btn.innerHTML = `${icon('users', 18)} ${t('p.addClinic')}`), 1800);
    } catch {
      btn.innerHTML = `${icon('close', 18)} ${t('co.error')}`;
    } finally {
      btn.disabled = false;
    }
  });
}).catch(() => {});
