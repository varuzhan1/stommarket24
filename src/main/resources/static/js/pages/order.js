import { esc, icon, layout, qs, t, $ } from '../core.js';

layout();
const number = qs('number') || '';
const phone = qs('phone') || '';
$('#app').innerHTML = `
<div class="container page done">
  <div class="done__icon">${icon('check', 44)}</div>
  <h1>${t('done.title')}</h1>
  <p class="muted">${t('done.text')}</p>
  <div class="done__number">${esc(number)}</div>
  <p>${t('done.next')}</p>
  <div class="done__cta">
    <a href="/" class="btn btn--dark">${t('done.home')}</a>
    <a href="/track.html?number=${encodeURIComponent(number)}&phone=${encodeURIComponent(phone)}" class="btn btn--ghost-dark">${t('done.track')}</a>
  </div>
</div>`;
