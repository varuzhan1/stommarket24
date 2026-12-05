import { API, INSTAGRAM, api, bindCards, esc, getMeta, icon, layout, pick, productCard, t, $ } from '../core.js';
import { callbackSection, bindCallback } from '../callback.js';

layout();
const app = $('#app');

const [meta, featured, all] = await Promise.all([
  getMeta().catch(() => ({ categories: [], brands: [] })),
  api(`${API}/products?featured=1`).catch(() => []),
  api(`${API}/products?sort=new`).catch(() => []),
]);
const withImg = all.filter((p) => p.image);
const cats = meta.categories.filter((c) => c.count > 0);
const soon = meta.categories.filter((c) => !c.count);
const brandsLine = ['Dentsply Sirona', 'Kerr', 'Philips Zoom', 'Tokuyama', 'Coltene', 'AH Plus', 'OptiBond FL', 'Harmonize'];

app.innerHTML = `
<section class="hero">
  <div class="container hero__in">
    <div class="hero__copy">
      <span class="kicker">${icon('star', 14)} ${t('hero.kicker')}</span>
      <h1><span>${t('hero.title1')}</span><span class="hl">${t('hero.title2')}</span><span class="outline">${t('hero.title3')}</span></h1>
      <p class="hero__text">${t('hero.text')}</p>
      <div class="hero__cta">
        <a href="/catalog.html" class="btn btn--lime btn--lg">${t('hero.cta')} ${icon('arrow', 18)}</a>
        <a href="${INSTAGRAM}" target="_blank" rel="noreferrer" class="btn btn--ghost btn--lg">${icon('instagram', 18)} ${t('hero.cta2')}</a>
      </div>
    </div>
    <div class="hero__art">
      <div class="hero__ring"></div>
      <div class="hero__collage">
        ${withImg.length
          ? withImg.slice(0, 4).map((p, i) => `<a href="/product.html?slug=${esc(p.slug)}" class="tile tile--${i}"><img src="${esc(p.image)}" alt="${esc(pick(p, 'name'))}"></a>`).join('')
          : ['tooth', 'sparkle', 'drop', 'root'].map((ic, i) => `<div class="tile tile--${i} tile--empty">${icon(ic, 48)}</div>`).join('')}
      </div>
      <div class="hero__sticker"><b>100%</b><span>original</span></div>
    </div>
  </div>
  <div class="container stats">
    <div><b>2000+</b><span>${t('stats.clients')}</span></div>
    <div><b>100%</b><span>${t('stats.original')}</span></div>
    <div><b>0 ֏</b><span>${t('stats.delivery')}</span></div>
    <div><b>${meta.brands.length || 5}+</b><span>${t('home.brands')}</span></div>
  </div>
</section>

<div class="marquee" aria-hidden="true"><div class="marquee__track">
  ${[...brandsLine, ...brandsLine].map((b) => `<span>${b} ${icon('star', 14)}</span>`).join('')}
</div></div>

<section class="section"><div class="container">
  <div class="section__head"><h2>${t('home.categories')}</h2><a href="/catalog.html" class="link-arrow">${t('home.all')} ${icon('arrow', 18)}</a></div>
  <div class="cats">
    ${cats.map((c) => `<a href="/catalog.html?category=${esc(c.slug)}" class="cat"><span class="cat__icon">${icon(c.icon, 28)}</span><span class="cat__name">${esc(pick(c, 'name'))}</span><span class="cat__count">${c.count}</span></a>`).join('')}
    ${soon.map((c) => `<div class="cat cat--soon"><span class="cat__icon">${icon(c.icon, 28)}</span><span class="cat__name">${esc(pick(c, 'name'))}</span><span class="cat__count">${t('catalog.soon')}</span></div>`).join('')}
  </div>
</div></section>

<section class="section section--dark"><div class="container">
  <div class="section__head"><div><h2>${t('home.featured')}</h2><p class="muted">${t('home.featuredText')}</p></div>
    <a href="/catalog.html" class="link-arrow">${t('home.all')} ${icon('arrow', 18)}</a></div>
  <div class="grid" id="featured">${featured.slice(0, 8).map(productCard).join('')}</div>
</div></section>

<section class="section"><div class="container">
  <h2 class="center">${t('home.why')}</h2>
  <div class="why">${['shield', 'clock', 'truck', 'chat'].map((ic, i) => `
    <div class="why__item"><span class="why__n">0${i + 1}</span>${icon(ic, 32)}<h3>${t(`why.${i + 1}.t`)}</h3><p>${t(`why.${i + 1}.d`)}</p></div>`).join('')}
  </div>
</div></section>

<section class="section section--lime"><div class="container">
  <h2>${t('how.title')}</h2>
  <ol class="steps">${[1, 2, 3, 4].map((n) => `<li><span>${n}</span>${t(`how.${n}`)}</li>`).join('')}</ol>
</div></section>

<section class="section"><div class="container">
  <div class="section__head"><h2>${t('home.brands')}</h2></div>
  <div class="brands">${meta.brands.map((b) => `<a href="/catalog.html?brand=${esc(b.slug)}" class="brand"><b>${esc(b.name)}</b><span>${esc(b.country)}</span></a>`).join('')}</div>
</div></section>

<section class="section"><div class="container insta">
  <div><h2>${t('insta.title')}</h2><p class="muted">${t('insta.text')}</p>
    <a href="${INSTAGRAM}" target="_blank" rel="noreferrer" class="btn btn--dark">${icon('instagram', 18)} ${t('insta.cta')}</a></div>
  <div class="insta__grid">${withImg.slice(0, 6).map((p) => `<a href="${esc(p.instagram_url || INSTAGRAM)}" target="_blank" rel="noreferrer"><img src="${esc(p.image)}" alt="${esc(pick(p, 'name'))}" loading="lazy"><span>${icon('instagram', 22)}</span></a>`).join('')}</div>
</div></section>

${callbackSection()}`;

bindCards($('#featured'), featured);
bindCallback(app);
