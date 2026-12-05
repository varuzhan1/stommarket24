import { API, api, esc, formatPrice, layout, qs, t, $ } from '../core.js';

layout();
const FLOW = ['NEW', 'CONFIRMED', 'SHIPPED', 'DELIVERED'];
$('#app').innerHTML = `
<div class="container page narrow">
  <h1>${t('track.title')}</h1>
  <form class="trackform" id="track">
    <label class="field"><span>${t('track.number')}</span><input name="number" value="${esc(qs('number') || '')}" placeholder="SM..." required></label>
    <label class="field"><span>${t('track.phone')}</span><input name="phone" type="tel" value="${esc(qs('phone') || '')}" required></label>
    <button class="btn btn--lime">${t('track.check')}</button>
  </form>
  <div id="result"></div>
</div>`;

const form = $('#track');
const out = $('#result');
async function check() {
  const number = form.elements.number.value.trim();
  const phone = form.elements.phone.value;
  if (!number || !phone) return;
  try {
    const o = await api(`${API}/orders/${encodeURIComponent(number)}?phone=${encodeURIComponent(phone)}`);
    const step = FLOW.indexOf(o.status);
    out.innerHTML = `
    <div class="trackres">
      <h3>${esc(o.number)}</h3>
      ${o.status === 'CANCELLED' ? `<p class="error">${t('status.cancelled')}</p>` : `
        <ol class="progress">${FLOW.map((s, i) => `<li class="${i <= step ? 'is-done' : ''}">${t(`status.${s.toLowerCase()}`)}</li>`).join('')}</ol>`}
      <ul class="mini">${o.items.map((i) => `<li><span>${esc(i.name)} × ${i.qty}</span><b>${i.price != null ? formatPrice(i.price * i.qty) : t('p.priceRequest')}</b></li>`).join('')}</ul>
    </div>`;
  } catch {
    out.innerHTML = `<p class="error">${t('track.notFound')}</p>`;
  }
}
form.addEventListener('submit', (e) => { e.preventDefault(); check(); });
check();
