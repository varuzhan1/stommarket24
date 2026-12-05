import { API, api, bindCards, esc, getMeta, icon, layout, pick, productCard, qs, t, $ } from '../core.js';

layout();
const app = $('#app');
const meta = await getMeta();
const params = new URLSearchParams(location.search);
const category = params.get('category') || '';
const brands = (params.get('brand') || '').split(',').filter(Boolean);
const q = params.get('q') || '';
const sort = params.get('sort') || 'popular';
const cat = meta.categories.find((c) => c.slug === category);

function link(changes) {
  const n = new URLSearchParams(location.search);
  for (const [k, v] of Object.entries(changes)) v ? n.set(k, v) : n.delete(k);
  const s = n.toString();
  return `/catalog.html${s ? `?${s}` : ''}`;
}

app.innerHTML = `
<div class="container page">
  <div class="page__banner" style="--img:url(/media/${cat ? esc(cat.slug) : 'cabinet'}.jpg?v=3)">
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
      <div class="grid" id="grid">${'<div class="card card--skeleton"></div>'.repeat(6)}</div>
    </div>
  </div>
</div>`;

$('#sort').addEventListener('change', (e) => (location.href = link({ sort: e.target.value })));
$('#ftoggle').addEventListener('click', () => $('#filters').classList.toggle('is-open'));
app.querySelectorAll('[data-brand]').forEach((cb) => cb.addEventListener('change', () => {
  const sel = [...app.querySelectorAll('[data-brand]:checked')].map((x) => x.dataset.brand);
  location.href = link({ brand: sel.join(',') });
}));

const items = await api(`${API}/products?${params.toString()}`).catch(() => []);
$('#found').textContent = `${t('catalog.found')}: ${items.length}`;
const grid = $('#grid');
if (items.length) {
  grid.innerHTML = items.map(productCard).join('');
  bindCards(grid, items);
} else {
  grid.outerHTML = `<div class="empty">${icon('search', 40)}<p>${t('catalog.empty')}</p></div>`;
}
