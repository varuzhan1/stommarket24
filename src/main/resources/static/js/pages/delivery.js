import { icon, layout, t, $ } from '../core.js';

layout();
$('#app').innerHTML = `
<div class="container page narrow">
  <h1>${t('delivery.title')}</h1>
  <p class="lead">${t('delivery.text')}</p>
  <div class="why why--2">
    <div class="why__item">${icon('truck', 32)}<h3>🇦🇲 ${t('co.AM')}</h3><p>${t('cart.free')}</p></div>
    <div class="why__item">${icon('truck', 32)}<h3>🇬🇪 ${t('co.GE')}</h3><p>${t('cart.free')}</p></div>
    <div class="why__item">${icon('cash', 32)}<h3>${t('co.cash')}</h3><p>${t('co.cashText')}</p></div>
    <div class="why__item">${icon('shield', 32)}<h3>${t('co.onlineSoon')}</h3><p>Visa · Mastercard · ArCa · Idram</p></div>
  </div>
  <h2>${t('how.title')}</h2>
  <ol class="steps steps--light">${[1, 2, 3, 4].map((n) => `<li><span>${n}</span>${t(`how.${n}`)}</li>`).join('')}</ol>
</div>`;
