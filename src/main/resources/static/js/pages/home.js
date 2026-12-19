import { API, INSTAGRAM, api, bindCards, esc, getMeta, icon, layout, pick, productCard, t, $ } from '../core.js';
import { callbackSection, bindCallback } from '../callback.js';
import '../intro.js';
import { appBlock } from '../app-block.js';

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
<section class="hero hero--photo" style="--hero-img:url(/media/hero.jpg?v=4)">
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
    <div class="hero__card">
      <div class="hero__card-head">${icon('shield', 22)} ${t('hero.trust')}</div>
      ${withImg.length ? `<div class="hero__thumbs">${withImg.slice(0, 3).map((p) => `<a href="/product.html?slug=${esc(p.slug)}"><img src="${esc(p.image)}" alt="${esc(pick(p, 'name'))}"></a>`).join('')}</div>` : ''}
      <div class="hero__brands">${meta.brands.map((b) => `<span>${esc(b.name)}</span>`).join('')}</div>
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
  <div class="ptiles">
    ${cats.map((c, i) => `<a href="/catalog.html?category=${esc(c.slug)}" class="ptile ${i === 0 ? 'ptile--wide' : ''}" style="--img:url(/media/${esc(c.slug)}.jpg?v=4)">
      <span class="ptile__count">${c.count} ${t('cat.items')}</span>
      <span class="ptile__name">${esc(pick(c, 'name'))} ${icon('arrow', 20)}</span></a>`).join('')}
  </div>
  ${soon.length ? `<div class="chips"><span class="muted">${t('catalog.soon')}:</span>${soon.map((c) => `<span class="chip">${icon(c.icon, 16)} ${esc(pick(c, 'name'))}</span>`).join('')}</div>` : ''}
</div></section>

<section class="section section--soft"><div class="container">
  <div class="section__head"><div><h2>${t('home.featured')}</h2><p class="muted">${t('home.featuredText')}</p></div>
    <a href="/catalog.html" class="link-arrow">${t('home.all')} ${icon('arrow', 18)}</a></div>
  <div class="grid" id="featured">${featured.slice(0, 8).map(productCard).join('')}</div>
</div></section>

<section class="section"><div class="container b2b">
  <div class="b2b__img"><img src="/media/clinic.jpg?v=4" alt="" loading="lazy" onerror="this.style.visibility='hidden'"><div class="b2b__badge"><b>AM · GE</b><span>${t('p.freeDelivery')}</span></div></div>
  <div class="b2b__copy">
    <span class="eyebrow">${t('b2b.kicker')}</span>
    <h2>${t('b2b.title')}</h2>
    <p class="lead">${t('b2b.text')}</p>
    <ul class="ticks">${[1, 2, 3].map((n) => `<li>${icon('check', 18)} ${t(`b2b.${n}`)}</li>`).join('')}</ul>
    <a href="${INSTAGRAM}" target="_blank" rel="noreferrer" class="btn btn--dark btn--lg">${icon('chat', 18)} ${t('hero.cta2')}</a>
  </div>
</div></section>

<section class="section section--soft"><div class="container">
  <h2 class="center">${t('home.why')}</h2>

  <div class="why">${['shield', 'clock', 'truck', 'chat'].map((ic, i) => `
    <div class="why__item"><span class="why__n">0${i + 1}</span>${icon(ic, 32)}<h3>${t(`why.${i + 1}.t`)}</h3><p>${t(`why.${i + 1}.d`)}</p></div>`).join('')}
  </div>
</div></section>

${appBlock()}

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
