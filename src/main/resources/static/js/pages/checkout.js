import { API, ApiError, accountHint, api, cart, esc, formatPrice, getMeta, icon, lang, layout, mountPhoneVerify, mountQuickAuth, stockErrorText, t, $ } from '../core.js';
import { summaryHtml } from '../summary.js';

layout();
const app = $('#app');
const lines = cart.lines();
if (!lines.length) {
  app.innerHTML = `<div class="container page empty"><h1>${t('cart.empty')}</h1><a href="/catalog.html" class="btn btn--lime">${t('nav.catalog')}</a></div>`;
  throw new Error('empty cart');
}
const meta = await getMeta().catch(() => ({ payment_methods: [{ id: 'cash', online: false }], countries: [{ code: 'AM' }, { code: 'GE' }] }));

const field = (name, label, attrs = '') => `
  <label class="field" data-field="${name}"><span>${label}</span><input name="${name}" ${attrs}><em hidden></em></label>`;

app.innerHTML = `
<div class="container page">
  <h1>${t('co.title')}</h1>
  <div id="authBox" class="checkout__auth"></div>
  <form class="checkout" id="checkout" novalidate>
    <div class="checkout__main">
      <fieldset><legend><span>1</span>${t('co.contact')}</legend>
        <div class="row2">${field('name', t('co.name'), 'autocomplete="name"')}${field('phone', t('co.phone'), 'type="tel" autocomplete="tel" placeholder="+374 XX XXX XXX"')}</div>
        <div class="row2">${field('email', t('co.email'), 'type="email" autocomplete="email"')}</div>
      </fieldset>
      <fieldset><legend><span>2</span>${t('co.deliveryT')}</legend>
        <div class="seg">${meta.countries.map((c, i) => `
          <label class="${i === 0 ? 'is-active' : ''}"><input type="radio" name="country" value="${c.code}" ${i === 0 ? 'checked' : ''}>
            ${c.code === 'AM' ? '🇦🇲' : '🇬🇪'} ${t(`co.${c.code}`)} · <small>${t('cart.free')}</small></label>`).join('')}</div>
        <div class="row2">${field('clinic', t('co.clinic'), 'autocomplete="organization"')}${field('address', t('co.address'), 'autocomplete="street-address"')}</div>
        <p class="muted" id="clinicHint" hidden>${t('co.clinicHint')}</p>
        <div class="row2">${field('city', t('co.city'), 'autocomplete="address-level2"')}</div>
        <label class="field"><span>${t('co.comment')}</span><textarea name="comment" rows="3"></textarea></label>
      </fieldset>
      <fieldset><legend><span>3</span>${t('co.paymentT')}</legend>
        ${meta.payment_methods.map((m, i) => `
          <label class="pay ${i === 0 ? 'is-active' : ''}"><input type="radio" name="paymentMethod" value="${esc(m.id)}" ${i === 0 ? 'checked' : ''}>
            ${icon('cash', 26)}<div><b>${t('co.cash')}</b><small>${t('co.cashText')}</small></div></label>`).join('')}
        ${meta.payment_methods.some((m) => m.online) ? '' : `<div class="pay pay--disabled">${icon('shield', 26)}<div><b>${t('co.onlineSoon')}</b><small>Visa · Mastercard · ArCa · Idram</small></div></div>`}
      </fieldset>
    </div>
    <div class="checkout__side">
      <div class="summary"><h3>${t('co.summary')}</h3>
        <ul class="mini">${lines.map((l) => `<li><span>${esc(l.name)} × ${l.qty}</span><b>${l.price != null ? formatPrice(l.price * l.qty) : t('p.priceRequest')}</b></li>`).join('')}</ul>
      </div>
      ${summaryHtml(false)}
      <div id="verifyBox"></div>
      <p class="error" id="fail" hidden>${t('co.error')}</p>
      <button class="btn btn--lime btn--block btn--lg" id="submit">${t('co.submit')}</button>
    </div>
  </form>
</div>`;

const form = $('#checkout');
const cityInput = form.elements.city;
const setCityHint = () => (cityInput.placeholder = t(form.elements.country.value === 'GE' ? 'co.cityGE' : 'co.cityAM'));
setCityHint();
form.querySelectorAll('.seg input').forEach((r) => r.addEventListener('change', () => {
  form.querySelectorAll('.seg label').forEach((l) => l.classList.toggle('is-active', l.contains(r) && r.checked));
  setCityHint();
}));

// Signed-in customer whose phone isn't confirmed yet (status NEW): confirm it once, right here, before the first order.
// The backend enforces this anyway (403 phone_verification_required); this only saves a round trip.
let me = null;
me = await api(`${API}/account/me`).catch(() => null);
accountHint.set(!!me);
if (!me) {
  // Guest: offer sign-in (existing customers) or sign-up right here; the cart stays as it is.
  mountQuickAuth($('#authBox'), { onDone: () => location.reload() });
}
{
  if (me) {
    $('#authBox').innerHTML = `<p class="qa__me">${icon('check', 18)} ${t('qa.signedIn')} <b>${esc(me.name)}</b> · ${esc(me.email)}</p>`;
    if (!form.elements.name.value) form.elements.name.value = me.name || '';
    if (!form.elements.phone.value) form.elements.phone.value = me.phone || '';
    if (!form.elements.email.value) form.elements.email.value = me.email || '';
    // Defaults from the profile; whatever is typed here goes into this order only.
    if (me.clinic_name) form.elements.clinic.value = me.clinic_name;
    if (me.clinic_address) form.elements.address.value = me.clinic_address;
    $('#clinicHint').hidden = !(me.clinic_name || me.clinic_address);
    if (me.status !== 'VERIFIED') showVerify(false);
  }
}

function showVerify(resubmit) {
  mountPhoneVerify($('#verifyBox'), {
    phone: form.elements.phone.value || me?.phone || '',
    onVerified: (u) => {
      me = u;
      form.elements.phone.value = u.phone;
      if (resubmit) form.requestSubmit();
    },
  });
}

function showErrors(errs) {
  form.querySelectorAll('[data-field]').forEach((f) => {
    const msg = errs[f.dataset.field];
    f.classList.toggle('has-error', !!msg);
    const em = f.querySelector('em');
    em.hidden = !msg;
    em.textContent = msg || '';
  });
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const fd = Object.fromEntries(new FormData(form));
  const errs = {};
  for (const k of ['name', 'phone', 'clinic', 'address', 'city']) if (!String(fd[k] || '').trim()) errs[k] = t('co.required');
  if (fd.phone && !/^[+\d][\d\s()-]{5,}$/.test(fd.phone.trim())) errs.phone = t('co.invalidPhone');
  showErrors(errs);
  if (Object.keys(errs).length) return;

  const btn = $('#submit');
  btn.disabled = true;
  btn.textContent = t('co.sending');
  $('#fail').hidden = true;
  try {
    const res = await api(`${API}/orders`, {
      method: 'POST',
      json: {
        name: fd.name, phone: fd.phone, email: fd.email, clinic: fd.clinic, country: fd.country, city: fd.city,
        address: fd.address, comment: fd.comment, payment_method: fd.paymentMethod, lang,
        items: cart.lines().map((l) => ({ id: l.id, qty: l.qty })),
      },
    });
    cart.clear();
    if (res.payment?.redirect_url) { location.href = res.payment.redirect_url; return; }
    location.href = `/order.html?number=${encodeURIComponent(res.number)}&phone=${encodeURIComponent(fd.phone)}`;
  } catch (err) {
    const stockMsg = stockErrorText(err);
    if (err instanceof ApiError && err.data?.error === 'phone_verification_required') {
      showVerify(true);
      $('#verifyBox').scrollIntoView({ behavior: 'smooth', block: 'center' });
    } else if (stockMsg) {
      $('#fail').textContent = stockMsg;
      $('#fail').hidden = false;
    } else if (err instanceof ApiError && err.data?.fields) {
      showErrors(Object.fromEntries(Object.keys(err.data.fields).map((k) => [k, k === 'phone' ? t('co.invalidPhone') : t('co.required')])));
    } else {
      $('#fail').textContent = t('co.error');
      $('#fail').hidden = false;
    }
    btn.disabled = false;
    btn.textContent = t('co.submit');
  }
});
