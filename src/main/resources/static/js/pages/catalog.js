import { API, ApiError, api, bindCards, esc, getMeta, icon, layout, pick, productCard, qs, t, $ } from '../core.js';

layout();
const app = $('#app');
const TIMEOUT = 15000;
const params = new URLSearchParams(location.search);
const category = params.get('category') || '';
const brands = (params.get('brand') || '').split(',').filter(Boolean);
const q = params.get('q') || '';
const sort = params.get('sort') || 'popular';

function link(changes) {
  const n = new URLSearchParams(location.search);
  for (const [k, v] of Object.entries(changes)) v ? n.set(k, v) : n.delete(k);
  const s = n.toString();
  return `/catalog.html${s ? `?${s}` : ''}`;
}

/** Offline, server down or server error: never show an empty catalog for these. */
const failKind = () => (!navigator.onLine ? 'offline' : 'server');

/** Error panel with a «Повторить» button. */
function errorView(kind) {
  const off = kind === 'offline';
  return `<div class="empty catalog-state catalog-state--error" role="alert">
    ${icon(off ? 'wifiOff' : 'server', 40)}
    <h3>${t(off ? 'catalog.errOffline' : 'catalog.errServer')}</h3>
    <p class="muted">${t(off ? 'catalog.errOfflineText' : 'catalog.errServerText')}</p>
    <button class="btn btn--lime" type="button" data-retry>${icon('refresh', 18)} ${t('catalog.retry')}</button>
  </div>`;
}

const skeleton = () => `<p class="sr-only" role="status">${t('catalog.loading')}</p>${'<div class="card card--skeleton"></div>'.repeat(6)}`;

let retry = null;
app.addEventListener('click', (e) => { if (e.target.closest('[data-retry]') && retry) retry(); });
// Came back online while an error is shown: load again without waiting for a click.
addEventListener('online', () => { if (retry && app.querySelector('[data-retry]')) retry(); });

async function start() {
  retry = null;
  app.innerHTML = `<div class="container page"><div class="grid" aria-busy="true">${skeleton()}</div></div>`;
  let meta;
  try { meta = await getMeta({ timeout: TIMEOUT }); }
  catch {
    app.innerHTML = `<div class="container page">${errorView(failKind())}</div>`;
    retry = start;
    return;
  }
  renderShell(meta);
  loadProducts();
}

function renderShell(meta) {
  const cat = meta.categories.find((c) => c.slug === category);
  app.innerHTML = `
<div class="container page">
  <div class="page__banner" style="--img:url(/media/${cat ? esc(cat.slug) : 'cabinet'}.jpg?v=4)">
    <h1>${esc(cat ? pick(cat, 'name') : t('catalog.title'))}</h1>
    <p>${q ? `«${esc(q)}»` : t('hero.trust')}</p>
  </div>
  <div class="catalog">
    <aside class="filters" id="filters">
      <div class="filters__group">
        <h4>${t('home.categories')}</h4>
        <a href="${link({ category: '' })}" class="${!category ? 'is-active' : ''}">${t('catalog.all')}</a>
        ${meta.categories.filter((c) => c.count).map((c) => `<a href="${link({ category: c.slug })}" class="${category === c.slug ? 'is-active' : ''}">${esc(pick(c, 'name'))} <span>${c.count}</span></a>`).join('')}
      </div>
      <div class="filters__group">
        <h4>${t('catalog.brands')}</h4>
        ${meta.brands.map((b) => `<label class="check"><input type="checkbox" data-brand="${esc(b.slug)}" ${brands.includes(b.slug) ? 'checked' : ''}> ${esc(b.name)} <span>${b.count}</span></label>`).join('')}
      </div>
      ${category || brands.length || q ? `<a class="btn btn--ghost-dark btn--sm" href="/catalog.html">${t('catalog.reset')}</a>` : ''}
    </aside>
    <div>
      <div class="toolbar">
        <button class="btn btn--ghost-dark btn--sm filters-toggle" id="ftoggle">${icon('layers', 16)} ${t('catalog.filters')}</button>
        <span class="muted" id="found">${t('catalog.found')}: …</span>
        <select id="sort" aria-label="${t('catalog.sort')}">
          ${['popular', 'new', 'price_asc', 'price_desc', 'name'].map((s) => `<option value="${s}" ${s === sort ? 'selected' : ''}>${t(`sort.${s}`)}</option>`).join('')}
        </select>
      </div>
      <div id="results"></div>
    </div>
  </div>
</div>`;

  $('#sort').addEventListener('change', (e) => (location.href = link({ sort: e.target.value })));
  $('#ftoggle').addEventListener('click', () => $('#filters').classList.toggle('is-open'));
  app.querySelectorAll('[data-brand]').forEach((cb) => cb.addEventListener('change', () => {
    const sel = [...app.querySelectorAll('[data-brand]:checked')].map((x) => x.dataset.brand);
    location.href = link({ brand: sel.join(',') });
  }));
}

async function loadProducts() {
  retry = null;
  const box = $('#results');
  const found = $('#found');
  found.textContent = `${t('catalog.found')}: …`;
  box.innerHTML = `<div class="grid" aria-busy="true">${skeleton()}</div>`;
  let items;
  try {
    items = await api(`${API}/products?${params.toString()}`, { timeout: TIMEOUT });
    if (!Array.isArray(items)) throw new ApiError(502, null);
  } catch {
    found.textContent = '';
    box.innerHTML = errorView(failKind());
    retry = loadProducts;
    return;
  }
  found.textContent = `${t('catalog.found')}: ${items.length}`;
  if (items.length) {
    box.innerHTML = '<div class="grid" id="grid"></div>';
    const grid = $('#grid');
    grid.innerHTML = items.map(productCard).join('');
    bindCards(grid, items);
  } else {
    const filtered = category || brands.length || q;
    box.innerHTML = `<div class="empty catalog-state">${icon('search', 40)}
      <p>${q ? esc(t('catalog.emptySearch').replace('{q}', q)) : t('catalog.empty')}</p>
      ${filtered ? `<a class="btn btn--ghost-dark btn--sm" href="/catalog.html">${t('catalog.reset')}</a>` : ''}
    </div>`;
  }
}

start();
