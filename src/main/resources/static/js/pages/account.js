// Personal account: sign in / sign up, my orders, clinics (members, invites) and the clinic's shared cart.
import { API, ApiError, api, esc, formatPrice, icon, lang, layout, pick, productImage, qs, stockErrorText, t, $ } from '../core.js';

layout();
const app = $('#app');

const L = {
  ru: {
    title: 'Личный кабинет', login: 'Вход', register: 'Регистрация', email: 'E-mail', password: 'Пароль', name: 'Имя и фамилия',
    phone: 'Телефон', signIn: 'Войти', signUp: 'Создать аккаунт', typeCustomer: 'Покупатель', typeOwner: 'Владелец клиники',
    typeCustomerHint: 'Личные заказы', typeOwnerHint: 'Групповая корзина для врачей клиники', clinicName: 'Название клиники',
    badLogin: 'Неверный e-mail или пароль', emailTaken: 'Этот e-mail уже зарегистрирован', min8: 'Минимум 8 символов',
    required: 'Заполните поле', invalid: 'Проверьте значение', logout: 'Выйти', orders: 'Мои заказы', noOrders: 'Заказов пока нет.',
    newClinic: 'Новая клиника', create: 'Создать', owner: 'Владелец', doctor: 'Врач', cart: 'Групповая корзина',
    cartEmpty: 'Корзина пуста. Добавляйте товары со страницы товара кнопкой «В корзину клиники».', toCatalog: 'Перейти в каталог',
    addedBy: 'Добавил', total: 'Итого', onRequest: 'по запросу', checkout: 'Оформить заказ клиники', onlyOwner: 'Оформить заказ может только владелец клиники.',
    members: 'Врачи клиники', invite: 'Пригласить врача', inviteEmail: 'E-mail врача (необязательно)', inviteBtn: 'Создать приглашение',
    inviteHint: 'Отправьте ссылку врачу. Она одноразовая и действует 7 дней.', copy: 'Копировать', copied: 'Скопировано',
    openInvites: 'Активные приглашения', remove: 'Удалить', clinicOrders: 'Заказы клиники', placed: 'Заказ оформлен',
    orderNo: 'Номер заказа', invitePending: 'Вас пригласили в клинику. Войдите или зарегистрируйтесь, чтобы присоединиться.',
    joined: 'Вы присоединились к клинике.', invite_used: 'Это приглашение уже использовано.', invite_expired: 'Срок действия приглашения истёк.',
    invite_not_found: 'Приглашение не найдено.', invite_for_other_email: 'Это приглашение выписано на другой e-mail.',
    status: { NEW: 'Новый', CONFIRMED: 'Подтверждён', SHIPPED: 'Отправлен', DELIVERED: 'Доставлен', CANCELLED: 'Отменён' },
    deliveryTo: 'Доставка', city: 'Город', address: 'Адрес', comment: 'Комментарий', country: 'Страна', am: 'Армения', ge: 'Грузия',
    cash: 'Оплата наличными при получении', profile: 'Профиль', save: 'Сохранить', saved: 'Сохранено',
  },
  en: {
    title: 'My account', login: 'Sign in', register: 'Sign up', email: 'E-mail', password: 'Password', name: 'Full name',
    phone: 'Phone', signIn: 'Sign in', signUp: 'Create account', typeCustomer: 'Customer', typeOwner: 'Clinic owner',
    typeCustomerHint: 'Personal orders', typeOwnerHint: 'Shared cart for your clinic’s doctors', clinicName: 'Clinic name',
    badLogin: 'Wrong e-mail or password', emailTaken: 'This e-mail is already registered', min8: 'At least 8 characters',
    required: 'Required', invalid: 'Check this value', logout: 'Sign out', orders: 'My orders', noOrders: 'No orders yet.',
    newClinic: 'New clinic', create: 'Create', owner: 'Owner', doctor: 'Doctor', cart: 'Shared cart',
    cartEmpty: 'The cart is empty. Add products from a product page with “Add to clinic cart”.', toCatalog: 'Open catalog',
    addedBy: 'Added by', total: 'Total', onRequest: 'on request', checkout: 'Place clinic order', onlyOwner: 'Only the clinic owner can place the order.',
    members: 'Clinic doctors', invite: 'Invite a doctor', inviteEmail: 'Doctor’s e-mail (optional)', inviteBtn: 'Create invite',
    inviteHint: 'Send this link to the doctor. It works once and expires in 7 days.', copy: 'Copy', copied: 'Copied',
    openInvites: 'Open invites', remove: 'Remove', clinicOrders: 'Clinic orders', placed: 'Order placed',
    orderNo: 'Order number', invitePending: 'You were invited to a clinic. Sign in or sign up to join.',
    joined: 'You joined the clinic.', invite_used: 'This invite has already been used.', invite_expired: 'This invite has expired.',
    invite_not_found: 'Invite not found.', invite_for_other_email: 'This invite is for a different e-mail.',
    status: { NEW: 'New', CONFIRMED: 'Confirmed', SHIPPED: 'Shipped', DELIVERED: 'Delivered', CANCELLED: 'Cancelled' },
    deliveryTo: 'Delivery', city: 'City', address: 'Address', comment: 'Comment', country: 'Country', am: 'Armenia', ge: 'Georgia',
    cash: 'Cash on delivery', profile: 'Profile', save: 'Save', saved: 'Saved',
  },
};
const tr = (k) => (L[lang] || L.ru)[k] ?? L.ru[k] ?? k;
const price = (n) => formatPrice(n);
const date = (s) => new Date(s).toLocaleDateString(lang === 'en' ? 'en-GB' : 'ru-RU');
const fieldErr = (code) => ({ min_8: tr('min8'), required: tr('required') }[code] || tr('invalid'));

let me = null;
let flash = '';

async function load() {
  try {
    me = await api(`${API}/account/me`);
  } catch (e) {
    if (!(e instanceof ApiError) || (e.status !== 401 && e.status !== 403)) throw e;
    me = null;
  }
  const invite = qs('invite');
  if (me && invite) {
    try {
      const c = await api(`${API}/clinics/join`, { method: 'POST', json: { token: invite } });
      flash = `<p class="notice notice--ok">${tr('joined')} <b>${esc(c.name)}</b></p>`;
      me = await api(`${API}/account/me`);
      history.replaceState(null, '', `/account.html#clinic-${c.id}`);
    } catch (e) {
      flash = `<p class="notice">${tr(e.data?.error || 'invalid')}</p>`;
      history.replaceState(null, '', '/account.html');
    }
  }
  me ? renderAccount() : renderAuth();
}

/* ---------------- sign in / sign up ---------------- */

function renderAuth() {
  const invited = qs('invite');
  app.innerHTML = `
  <div class="container page">
    <h1>${tr('title')}</h1>
    ${invited ? `<p class="notice">${tr('invitePending')}</p>` : ''}
    <div class="auth">
      <form class="panel" id="loginForm" novalidate>
        <h2>${tr('login')}</h2>
        <label class="field"><span>${tr('email')}</span><input name="email" type="email" autocomplete="email" required></label>
        <label class="field"><span>${tr('password')}</span><input name="password" type="password" autocomplete="current-password" required></label>
        <p class="error" id="loginErr" hidden></p>
        <button class="btn btn--lime btn--block">${tr('signIn')}</button>
      </form>
      <form class="panel" id="regForm" novalidate>
        <h2>${tr('register')}</h2>
        <div class="seg">
          <label class="is-active"><input type="radio" name="account_type" value="CUSTOMER" checked>${tr('typeCustomer')}<br><small>${tr('typeCustomerHint')}</small></label>
          <label><input type="radio" name="account_type" value="CLINIC_OWNER">${tr('typeOwner')}<br><small>${tr('typeOwnerHint')}</small></label>
        </div>
        <label class="field" data-field="clinic_name" hidden><span>${tr('clinicName')}</span><input name="clinic_name"><em hidden></em></label>
        <label class="field" data-field="name"><span>${tr('name')}</span><input name="name" autocomplete="name"><em hidden></em></label>
        <label class="field" data-field="email"><span>${tr('email')}</span><input name="email" type="email" autocomplete="email"><em hidden></em></label>
        <label class="field" data-field="phone"><span>${tr('phone')}</span><input name="phone" autocomplete="tel" placeholder="+374 …"><em hidden></em></label>
        <label class="field" data-field="password"><span>${tr('password')}</span><input name="password" type="password" autocomplete="new-password"><em hidden></em></label>
        <p class="error" id="regErr" hidden></p>
        <button class="btn btn--lime btn--block">${tr('signUp')}</button>
      </form>
    </div>
  </div>`;

  const reg = $('#regForm');
  reg.querySelectorAll('.seg input').forEach((r) => r.addEventListener('change', () => {
    reg.querySelectorAll('.seg label').forEach((l) => l.classList.toggle('is-active', l.contains(r) && r.checked));
    reg.querySelector('[data-field="clinic_name"]').hidden = reg.elements.account_type.value !== 'CLINIC_OWNER';
  }));

  $('#loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const f = Object.fromEntries(new FormData(e.target));
    try {
      await api(`${API}/auth/login`, { method: 'POST', json: f });
      load();
    } catch {
      $('#loginErr').textContent = tr('badLogin');
      $('#loginErr').hidden = false;
    }
  });

  reg.addEventListener('submit', async (e) => {
    e.preventDefault();
    const f = Object.fromEntries(new FormData(reg));
    reg.querySelectorAll('[data-field]').forEach((x) => { x.classList.remove('has-error'); x.querySelector('em').hidden = true; });
    $('#regErr').hidden = true;
    try {
      await api(`${API}/account/register`, { method: 'POST', json: f });
      load();
    } catch (err) {
      if (err.data?.fields) {
        Object.entries(err.data.fields).forEach(([k, code]) => {
          const x = reg.querySelector(`[data-field="${k}"]`);
          if (!x) return;
          x.classList.add('has-error');
          x.querySelector('em').textContent = fieldErr(code);
          x.querySelector('em').hidden = false;
        });
      } else {
        $('#regErr').textContent = err.data?.error === 'email_taken' ? tr('emailTaken') : t('co.error');
        $('#regErr').hidden = false;
      }
    }
  });
}

/* ---------------- account ---------------- */

function renderAccount() {
  const isOwnerType = me.account_type === 'CLINIC_OWNER';
  app.innerHTML = `
  <div class="container page">
    <div class="acc__head">
      <div><span class="eyebrow">${isOwnerType ? tr('typeOwner') : tr('typeCustomer')}</span>
        <h1>${esc(me.name)}</h1><p class="muted">${esc(me.email)}${me.phone ? ' · ' + esc(me.phone) : ''}</p></div>
      <button class="btn btn--ghost-dark" id="logout">${icon('logout', 18)} ${tr('logout')}</button>
    </div>
    ${flash}
    <div class="acc">
      <nav class="acc__nav">
        <a href="#orders">${icon('box', 18)} ${tr('orders')}</a>
        ${me.clinics.map((c) => `<a href="#clinic-${c.id}">${icon('users', 18)} ${esc(c.name)} <small>${c.role === 'OWNER' ? tr('owner') : tr('doctor')}</small></a>`).join('')}
        ${isOwnerType ? `<a href="#new-clinic">${icon('plus', 18)} ${tr('newClinic')}</a>` : ''}
      </nav>
      <section id="view"></section>
    </div>
  </div>`;
  flash = '';
  $('#logout').addEventListener('click', async () => { await api(`${API}/auth/logout`, { method: 'POST' }); location.href = '/'; });
  window.onhashchange = route;
  route();
}

function route() {
  const h = location.hash;
  document.querySelectorAll('.acc__nav a').forEach((a) => a.classList.toggle('active', a.getAttribute('href') === (h || '#orders')));
  const m = h.match(/^#clinic-(\d+)$/);
  if (m) return clinicView(Number(m[1]));
  if (h === '#new-clinic') return newClinicView();
  return ordersView();
}

function ordersTable(list) {
  if (!list.length) return `<p class="muted">${tr('noOrders')}</p>`;
  return `<ul class="orders">${list.map((o) => `
    <li class="panel">
      <div class="orders__head"><b>${esc(o.number)}</b><span class="muted">${date(o.created_at)}</span>
        <span class="lime-pill">${tr('status')[o.status] || o.status}</span>
        <b class="orders__sum">${o.total ? price(o.total) : ''}${o.has_price_requests ? (o.total ? ' + ' : '') + tr('onRequest') : ''}</b></div>
      <ul class="mini">${o.items.map((i) => `<li><span>${esc(i.name)} × ${i.qty}</span><b>${i.price != null ? price(i.price * i.qty) : tr('onRequest')}</b></li>`).join('')}</ul>
    </li>`).join('')}</ul>`;
}

async function ordersView() {
  const view = $('#view');
  const list = await api(`${API}/account/orders`);
  view.innerHTML = `<h2>${tr('orders')}</h2>${ordersTable(list)}`;
}

function newClinicView() {
  $('#view').innerHTML = `<form class="panel" id="clinicForm"><h2>${tr('newClinic')}</h2>
    <label class="field"><span>${tr('clinicName')}</span><input name="name" required></label>
    <button class="btn btn--lime">${tr('create')}</button></form>`;
  $('#clinicForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const c = await api(`${API}/clinics`, { method: 'POST', json: { name: e.target.elements.name.value } });
    me = await api(`${API}/account/me`);
    location.hash = `#clinic-${c.id}`;
    renderAccount();
  });
}

/* ---------------- clinic & shared cart ---------------- */

async function clinicView(id) {
  const view = $('#view');
  let clinic, cart;
  try {
    [clinic, cart] = await Promise.all([api(`${API}/clinics/${id}`), api(`${API}/clinics/${id}/cart`)]);
  } catch {
    view.innerHTML = `<p class="notice">${t('co.error')}</p>`;
    return;
  }
  const owner = clinic.my_role === 'OWNER';
  const [invites, orders] = owner
    ? await Promise.all([api(`${API}/clinics/${id}/invites`), api(`${API}/clinics/${id}/orders`)])
    : [[], []];

  const totalHtml = `${cart.total ? price(cart.total) : ''}${cart.has_price_requests ? (cart.total ? ' + ' : '') + tr('onRequest') : ''}`;
  view.innerHTML = `
    <div class="clinic__head"><h2>${esc(clinic.name)}</h2><span class="lime-pill">${owner ? tr('owner') : tr('doctor')}</span></div>

    <div class="panel">
      <h3>${icon('cart', 20)} ${tr('cart')}</h3>
      ${cart.items.length ? `
      <ul class="lines">${cart.items.map((i) => {
        const p = i.product, name = pick(p, 'name');
        return `<li class="line line--group" data-item="${i.id}">
          <a href="/product.html?slug=${esc(p.slug)}" class="line__img">${productImage(p.image, name)}</a>
          <div class="line__info"><a href="/product.html?slug=${esc(p.slug)}">${esc(name)}</a>
            <span class="muted">${tr('addedBy')}: ${esc(i.added_by.name)}</span></div>
          ${i.can_edit
            ? `<input class="inline-num" type="number" min="1" max="999" value="${i.qty}" data-qty="${i.id}" aria-label="${t('p.qty')}">`
            : `<b>× ${i.qty}</b>`}
          <strong class="line__sum">${p.price != null ? price(p.price * i.qty) : '—'}</strong>
          ${i.can_edit ? `<button class="line__rm" data-rm="${i.id}" aria-label="${tr('remove')}">${icon('trash', 18)}</button>` : '<span></span>'}
        </li>`;
      }).join('')}</ul>
      <div class="summary__row summary__total"><span>${tr('total')}</span><b>${totalHtml}</b></div>`
      : `<p class="muted">${tr('cartEmpty')}</p><a class="btn btn--lime" href="/catalog.html">${tr('toCatalog')}</a>`}
    </div>

    ${cart.items.length ? (owner ? checkoutForm() : `<p class="notice">${tr('onlyOwner')}</p>`) : ''}

    <div class="panel">
      <h3>${icon('users', 20)} ${tr('members')}</h3>
      <ul class="members">${clinic.members.map((m) => `<li><span><b>${esc(m.name)}</b> <span class="muted">${esc(m.email)}</span></span>
        <span class="muted">${m.role === 'OWNER' ? tr('owner') : tr('doctor')}</span>
        ${owner && m.role !== 'OWNER' ? `<button class="btn btn--ghost-dark btn--sm" data-kick="${m.user_id}">${tr('remove')}</button>` : '<span></span>'}</li>`).join('')}</ul>
      ${owner ? `
      <form id="inviteForm" class="invite">
        <input name="email" type="email" placeholder="${tr('inviteEmail')}">
        <button class="btn btn--lime">${icon('link', 18)} ${tr('inviteBtn')}</button>
      </form>
      <div id="inviteOut"></div>
      ${invites.length ? `<p class="muted">${tr('openInvites')}: ${invites.length}</p>` : ''}` : ''}
    </div>

    ${owner ? `<div class="panel"><h3>${icon('box', 20)} ${tr('clinicOrders')}</h3>${ordersTable(orders)}</div>` : ''}`;

  view.querySelectorAll('[data-qty]').forEach((inp) => inp.addEventListener('change', async () => {
    const qty = Math.max(1, Math.min(999, Number(inp.value) || 1));
    await api(`${API}/clinics/${id}/cart/items/${inp.dataset.qty}`, { method: 'PATCH', json: { qty } });
    clinicView(id);
  }));
  view.querySelectorAll('[data-rm]').forEach((b) => b.addEventListener('click', async () => {
    await api(`${API}/clinics/${id}/cart/items/${b.dataset.rm}`, { method: 'DELETE' });
    clinicView(id);
  }));
  view.querySelectorAll('[data-kick]').forEach((b) => b.addEventListener('click', async () => {
    await api(`${API}/clinics/${id}/members/${b.dataset.kick}`, { method: 'DELETE' });
    clinicView(id);
  }));
  $('#inviteForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const inv = await api(`${API}/clinics/${id}/invites`, { method: 'POST', json: { email: e.target.elements.email.value } });
    const url = location.origin + inv.link;
    $('#inviteOut').innerHTML = `<p class="muted">${tr('inviteHint')}</p>
      <div class="linkbox"><input readonly value="${esc(url)}"><button type="button" class="btn btn--dark btn--sm" id="copyInv">${tr('copy')}</button></div>`;
    $('#copyInv').addEventListener('click', async (ev) => {
      try { await navigator.clipboard.writeText(url); } catch { $('#inviteOut input').select(); }
      ev.target.textContent = tr('copied');
    });
  });
  $('#groupCheckout')?.addEventListener('submit', (e) => submitCheckout(e, id));
}

function checkoutForm() {
  return `
  <form class="panel" id="groupCheckout" novalidate>
    <h3>${icon('truck', 20)} ${tr('deliveryTo')}</h3>
    <div class="row2">
      <label class="field" data-field="name"><span>${tr('name')}</span><input name="name" value="${esc(me.name)}"><em hidden></em></label>
      <label class="field" data-field="phone"><span>${tr('phone')}</span><input name="phone" value="${esc(me.phone || '')}" placeholder="+374 …"><em hidden></em></label>
    </div>
    <div class="row2">
      <label class="field"><span>${tr('country')}</span><select name="country"><option value="AM">${tr('am')}</option><option value="GE">${tr('ge')}</option></select></label>
      <label class="field" data-field="city"><span>${tr('city')}</span><input name="city"><em hidden></em></label>
    </div>
    <label class="field" data-field="address"><span>${tr('address')}</span><input name="address"><em hidden></em></label>
    <label class="field"><span>${tr('comment')}</span><textarea name="comment" rows="2"></textarea></label>
    <p class="muted">${icon('cash', 18)} ${tr('cash')}</p>
    <p class="error" id="groupErr" hidden></p>
    <div id="groupOk"></div>
    <button class="btn btn--lime btn--lg" id="groupSubmit">${tr('checkout')}</button>
  </form>`;
}

async function submitCheckout(e, id) {
  e.preventDefault();
  const form = e.target;
  const f = Object.fromEntries(new FormData(form));
  form.querySelectorAll('[data-field]').forEach((x) => { x.classList.remove('has-error'); x.querySelector('em').hidden = true; });
  $('#groupErr').hidden = true;
  const btn = $('#groupSubmit');
  btn.disabled = true;
  try {
    // No stock checks here: the backend reserves stock atomically and tells us if something ran out.
    const res = await api(`${API}/clinics/${id}/cart/checkout`, { method: 'POST', json: { ...f, payment_method: 'cash', lang } });
    await clinicView(id);
    $('#view').insertAdjacentHTML('afterbegin', `<p class="notice notice--ok">${tr('placed')}. ${tr('orderNo')}: <b>${esc(res.number)}</b></p>`);
  } catch (err) {
    const msg = stockErrorText(err);
    if (msg) {
      $('#groupErr').textContent = msg;
      $('#groupErr').hidden = false;
    } else if (err.data?.fields) {
      Object.keys(err.data.fields).forEach((k) => {
        const x = form.querySelector(`[data-field="${k}"]`);
        if (!x) return;
        x.classList.add('has-error');
        x.querySelector('em').textContent = k === 'phone' ? t('co.invalidPhone') : tr('required');
        x.querySelector('em').hidden = false;
      });
    } else {
      $('#groupErr').textContent = t('co.error');
      $('#groupErr').hidden = false;
    }
    btn.disabled = false;
  }
}

load();
