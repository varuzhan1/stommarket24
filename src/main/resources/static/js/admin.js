// Admin panel: a small hash-routed single page on top of /api/v1/admin.
import { API, ApiError, api as baseApi, esc, formatPrice, icon, productImage } from './core.js';

const view = document.getElementById('view');
const STATUS = { NEW: 'Новый', CONFIRMED: 'Подтверждён', SHIPPED: 'В пути', DELIVERED: 'Доставлен', CANCELLED: 'Отменён' };
const PAY = { PENDING: 'Не оплачен', PAID: 'Оплачен', REFUNDED: 'Возврат', FAILED: 'Ошибка' };
const STOCK = { in_stock: 'В наличии', on_order: 'Под заказ', out: 'Нет в наличии' };

async function api(url, opts) {
  try { return await baseApi(url, opts); }
  catch (e) {
    if (e instanceof ApiError && e.status === 401) location.href = '/admin/login.html';
    throw e;
  }
}
const options = (map, sel) => Object.entries(map).map(([k, v]) => `<option value="${k}" ${k === sel ? 'selected' : ''}>${v}</option>`).join('');
const dt = (s) => (s ? s.replace('T', ' ').slice(0, 16) : '');

/* ---------- Sidebar ---------- */
const NAV = [['#/', 'gauge', 'Обзор'], ['#/orders', 'box', 'Заказы'], ['#/products', 'tooth', 'Товары'], ['#/categories', 'layers', 'Категории и бренды'], ['#/messages', 'phone', 'Заявки на звонок'], ['#/settings', 'tool', 'Настройки сайта']];
function side() {
  const h = location.hash || '#/';
  document.getElementById('side').innerHTML = `
    <div class="logo"><img class="logo__img" src="/logo.svg" alt="" width="38" height="38"><span class="logo__text">admin<b>24</b></span></div>
    ${NAV.map(([href, ic, label]) => `<a href="${href}" class="${(href === '#/' ? h === '#/' : h.startsWith(href)) ? 'active' : ''}">${icon(ic, 18)} ${label}</a>`).join('')}
    <div class="admin__spacer"></div>
    <a href="/" target="_blank">${icon('arrow', 18)} Открыть сайт</a>
    <a href="/swagger-ui.html" target="_blank">${icon('book', 18)} API (Swagger)</a>
    <button id="logout">${icon('close', 18)} Выйти</button>`;
  document.getElementById('logout').onclick = async () => { await api(`${API}/auth/logout`, { method: 'POST' }); location.href = '/admin/login.html'; };
}

/* ---------- Dashboard ---------- */
async function dashboard() {
  const s = await api(`${API}/admin/stats`);
  view.innerHTML = `
    <h1>Обзор</h1>
    <div class="kpis">
      <a href="#/orders?status=NEW" class="kpi kpi--lime"><b>${s.orders_new}</b><span>новых заказов</span></a>
      <a href="#/orders" class="kpi"><b>${s.orders_total}</b><span>всего заказов</span></a>
      <div class="kpi"><b>${formatPrice(s.revenue)}</b><span>выручка (доставленные)</span></div>
      <a href="#/products" class="kpi"><b>${s.products}</b><span>товаров</span></a>
      <a href="#/messages" class="kpi"><b>${s.messages}</b><span>заявок на звонок</span></a>
    </div>
    ${s.photos_pending ? `<div class="notice"><b>Фото на проверке:</b>
      <p>${s.photos_pending} обработанных фото ждут вашего подтверждения — откройте товар, чтобы принять или отклонить.</p>
      <a href="#/products" class="btn btn--dark btn--sm">К товарам</a></div>` : ''}
    ${s.no_price || s.no_image ? `<div class="notice"><b>Что стоит заполнить:</b>
      ${s.no_price ? `<p>У ${s.no_price} товаров нет цены — на сайте показывается «Цена по запросу».</p>` : ''}
      ${s.no_image ? `<p>У ${s.no_image} товаров нет фото — загрузите в карточке товара (фото из Instagram подтягиваются автоматически при запуске).</p>` : ''}
      <a href="#/products" class="btn btn--dark btn--sm">К товарам</a></div>` : ''}`;
}

/* ---------- Orders ---------- */
async function orders(query) {
  const status = query.get('status') || '';
  const rows = await api(`${API}/admin/orders${status ? `?status=${status}` : ''}`);
  view.innerHTML = `
    <h1>Заказы</h1>
    <div class="tabs"><a href="#/orders" class="${!status ? 'is-active' : ''}">Все</a>
      ${Object.entries(STATUS).map(([k, v]) => `<a href="#/orders?status=${k}" class="${status === k ? 'is-active' : ''}">${v}</a>`).join('')}</div>
    <table class="table">
      <thead><tr><th>№</th><th>Дата</th><th>Клиент</th><th>Город</th><th>Сумма</th><th>Оплата</th><th>Статус</th></tr></thead>
      <tbody>${rows.length ? rows.map((o) => `
        <tr class="clickable" data-open="${o.id}">
          <td><b>${esc(o.number)}</b></td><td>${dt(o.created_at)}</td>
          <td>${esc(o.customer_name)}<br><a href="tel:${esc(o.phone)}">${esc(o.phone)}</a></td>
          <td>${esc(o.country)} · ${esc(o.city)}</td>
          <td>${o.total === 0 && o.has_price_requests ? 'по запросу' : formatPrice(o.total) + (o.has_price_requests ? ' + по запросу' : '')}</td>
          <td><small>${o.payment_method === 'cash' ? 'Наличные' : esc(o.payment_method)}</small><br><select data-pay="${o.id}">${options(PAY, o.payment_status)}</select></td>
          <td><select class="st st--${o.status.toLowerCase()}" data-status="${o.id}">${options(STATUS, o.status)}</select></td>
        </tr>
        <tr class="details" data-details="${o.id}" hidden><td colspan="7"><div class="order-detail">
          <div><p><b>Адрес:</b> ${esc(o.address)}</p>${o.clinic ? `<p><b>Клиника:</b> ${esc(o.clinic)}</p>` : ''}
            ${o.email ? `<p><b>Email:</b> ${esc(o.email)}</p>` : ''}${o.comment ? `<p><b>Комментарий:</b> ${esc(o.comment)}</p>` : ''}</div>
          <ul class="mini">${o.items.map((i) => `<li><span>${esc(i.name)} × ${i.qty}</span><b>${i.price != null ? formatPrice(i.price * i.qty) : 'по запросу'}</b></li>`).join('')}</ul>
        </div></td></tr>`).join('') : '<tr><td colspan="7" class="muted">Заказов нет</td></tr>'}
      </tbody>
    </table>`;
  view.querySelectorAll('[data-open]').forEach((tr) => tr.addEventListener('click', (e) => {
    if (e.target.closest('select, a')) return;
    const d = view.querySelector(`[data-details="${tr.dataset.open}"]`);
    d.hidden = !d.hidden;
  }));
  const patch = (id, body) => api(`${API}/admin/orders/${id}`, { method: 'PATCH', json: body });
  view.querySelectorAll('[data-status]').forEach((s) => {
    let prev = s.value;
    s.addEventListener('change', async () => {
      try {
        await patch(s.dataset.status, { status: s.value });
        s.className = `st st--${s.value.toLowerCase()}`;
        prev = s.value;
        s.title = '';
      } catch (e) {
        // e.g. re-opening a cancelled order when its units were sold meanwhile
        s.value = prev;
        s.title = e.data?.error === 'insufficient_stock'
          ? `Не хватает остатка: «${e.data.product_name}», доступно ${e.data.available} шт.` : 'Не удалось изменить статус';
        s.classList.add('st--error');
      }
    });
  });
  view.querySelectorAll('[data-pay]').forEach((s) => s.addEventListener('change', () => patch(s.dataset.pay, { payment_status: s.value })));
}

/* ---------- Products list ---------- */
async function products() {
  const rows = await api(`${API}/admin/products`);
  view.innerHTML = `
    <div class="admin__head"><h1>Товары</h1>
      <input class="admin__search" id="q" placeholder="Поиск…">
      <a href="#/products/new" class="btn btn--lime">+ Добавить товар</a></div>
    <table class="table">
      <thead><tr><th></th><th>Название</th><th>Категория</th><th>Цена, ֏</th><th>Наличие</th><th>Остаток, шт.</th><th>На сайте</th></tr></thead>
      <tbody>${rows.map((p) => `
        <tr data-row="${esc(`${p.name_ru} ${p.brand_name || ''} ${p.sku || ''}`.toLowerCase())}">
          <td class="thumb">${productImage(p.image, '')}</td>
          <td><a href="#/products/${p.id}"><b>${esc(p.name_ru)}</b></a><br><small class="muted">${esc(p.brand_name || '')}</small></td>
          <td>${esc(p.category_ru || '')}</td>
          <td><input class="inline-num" type="number" min="0" data-price="${p.id}" value="${p.price ?? ''}" placeholder="по запросу"></td>
          <td><select data-stock="${p.id}">${options(STOCK, p.stock_setting || p.stock)}</select></td>
          <td><input class="inline-num" type="number" min="0" data-qty="${p.id}" value="${p.stock_qty ?? ''}" placeholder="не учит." title="Остаток, шт. Пусто — не учитывается"></td>
          <td><input type="checkbox" data-active="${p.id}" ${p.is_active ? 'checked' : ''}></td>
        </tr>`).join('')}</tbody>
    </table>`;
  const put = (id, body) => api(`${API}/admin/products/${id}`, { method: 'PUT', json: body });
  document.getElementById('q').addEventListener('input', (e) => {
    const q = e.target.value.toLowerCase();
    view.querySelectorAll('[data-row]').forEach((tr) => (tr.hidden = q && !tr.dataset.row.includes(q)));
  });
  view.querySelectorAll('[data-price]').forEach((i) => i.addEventListener('change', () => put(i.dataset.price, { price: i.value })));
  view.querySelectorAll('[data-stock]').forEach((s) => s.addEventListener('change', () => put(s.dataset.stock, { stock: s.value })));
  view.querySelectorAll('[data-qty]').forEach((i) => i.addEventListener('change', () => put(i.dataset.qty, { stock_qty: i.value })));
  view.querySelectorAll('[data-active]').forEach((c) => c.addEventListener('change', () => put(c.dataset.active, { is_active: c.checked })));
}

/* ---------- Product editor ---------- */
async function productEdit(id) {
  const isNew = id === 'new';
  const [cats, brands, p] = await Promise.all([
    api(`${API}/admin/categories`), api(`${API}/admin/brands`),
    isNew ? Promise.resolve({ stock: 'in_stock', is_active: true, specs: [] }) : api(`${API}/admin/products/${id}`),
  ]);
  let tab = 'ru';
  let specs = p.specs || [];
  const v = (k) => esc(p[k] ?? '');

  view.innerHTML = `
  <form class="pedit" id="pedit">
    <div class="admin__head"><h1>${isNew ? 'Новый товар' : esc(p.name_ru)}</h1>
      <span class="lime-pill" id="saved" hidden>Сохранено</span>
      ${isNew ? '' : '<button type="button" class="btn btn--ghost-dark btn--sm" id="del">Удалить</button>'}
      <button class="btn btn--lime">Сохранить</button></div>
    <p class="error" id="perr" hidden></p>
    <div class="pedit__grid">
      <div class="panel">
        <div class="tabs" id="langtabs">${[['ru', 'Русский'], ['hy', 'Հայերեն'], ['en', 'English'], ['ka', 'ქართული']].map(([l, n]) => `<button type="button" data-tab="${l}" class="${l === 'ru' ? 'is-active' : ''}">${n}</button>`).join('')}</div>
        ${['ru', 'hy', 'en', 'ka'].map((l) => `
        <div data-pane="${l}" ${l === 'ru' ? '' : 'hidden'}>
          <label class="field"><span>Название ${l === 'ru' ? '*' : ''}</span><input name="name_${l}" value="${v(`name_${l}`)}" ${l === 'ru' ? 'required' : ''}></label>
          <label class="field"><span>Кратко (в карточке)</span><input name="short_${l}" value="${v(`short_${l}`)}"></label>
          <label class="field"><span>Описание</span><textarea name="desc_${l}" rows="6">${v(`desc_${l}`)}</textarea></label>
        </div>`).join('')}
        <h3>Характеристики</h3>
        <div id="specs"></div>
        <button type="button" class="btn btn--ghost-dark btn--sm" id="addspec">+ Добавить</button>
      </div>
      <div class="panel">
        <div class="pedit__img"><div id="img">${productImage(p.image, '')}</div>
          ${isNew ? '<p class="muted pedit__hint">Фото можно загрузить после сохранения товара.</p>'
            : `<label class="btn btn--dark btn--sm" id="uploadbtn">Загрузить фото<input type="file" accept="image/jpeg,image/png,image/gif" hidden id="upload"></label>
          <small class="muted">Фото будет автоматически оформлено в стиле сайта. На сайте оно появится только после вашего подтверждения.</small>`}
          <p class="error" id="imgerr" hidden></p>
          <div id="draft"></div>
          <input type="hidden" name="image" value="${v('image')}"></div>
        <div class="row2">
          <label class="field"><span>Цена, ֏</span><input name="price" type="number" min="0" value="${p.price ?? ''}" placeholder="по запросу"></label>
          <label class="field"><span>Старая цена</span><input name="old_price" type="number" min="0" value="${p.old_price ?? ''}"></label>
        </div>
        <label class="field"><span>Категория</span><select name="category_id"><option value="0">—</option>${cats.map((c) => `<option value="${c.id}" ${c.id === p.category_id ? 'selected' : ''}>${esc(c.name_ru)}</option>`).join('')}</select></label>
        <label class="field"><span>Бренд</span><select name="brand_id"><option value="0">—</option>${brands.map((b) => `<option value="${b.id}" ${b.id === p.brand_id ? 'selected' : ''}>${esc(b.name)}</option>`).join('')}</select></label>
        <label class="field"><span>Наличие</span><select name="stock">${options(STOCK, p.stock_setting || p.stock)}</select></label>
        <label class="field"><span>Остаток на складе, шт.</span><input name="stock_qty" type="number" min="0" value="${p.stock_qty ?? ''}" placeholder="не учитывается"><small class="muted">Пусто — остаток не учитывается. Если указать число, сайт не даст заказать больше, чем есть.</small></label>
        <label class="field"><span>Артикул</span><input name="sku" value="${v('sku')}"></label>
        <label class="field"><span>Ссылка на пост в Instagram</span><input name="instagram_url" value="${v('instagram_url')}"></label>
        <label class="check"><input type="checkbox" name="is_active" ${p.is_active ? 'checked' : ''}> Показывать на сайте</label>
        <label class="check"><input type="checkbox" name="is_featured" ${p.is_featured ? 'checked' : ''}> Хит продаж (на главной)</label>
        <label class="check"><input type="checkbox" name="is_new" ${p.is_new ? 'checked' : ''}> Новинка</label>
      </div>
    </div>
  </form>`;

  const form = document.getElementById('pedit');
  const renderSpecs = () => {
    document.getElementById('specs').innerHTML = specs.map((s, i) => `
      <div class="row3"><input data-si="${i}" data-k="${tab}" placeholder="Параметр (${tab})" value="${esc(s[tab] || '')}">
      <input data-si="${i}" data-k="value" placeholder="Значение" value="${esc(s.value || '')}">
      <button type="button" class="btn btn--ghost-dark btn--sm" data-rm="${i}">×</button></div>`).join('');
  };
  renderSpecs();
  document.getElementById('specs').addEventListener('input', (e) => { const i = e.target.dataset.si; if (i != null) specs[i][e.target.dataset.k] = e.target.value; });
  document.getElementById('specs').addEventListener('click', (e) => { if (e.target.dataset.rm != null) { specs.splice(Number(e.target.dataset.rm), 1); renderSpecs(); } });
  document.getElementById('addspec').onclick = () => { specs.push({ ru: '', hy: '', en: '', ka: '', value: '' }); renderSpecs(); };
  document.getElementById('langtabs').addEventListener('click', (e) => {
    const l = e.target.dataset.tab;
    if (!l) return;
    tab = l;
    form.querySelectorAll('[data-tab]').forEach((b) => b.classList.toggle('is-active', b.dataset.tab === l));
    form.querySelectorAll('[data-pane]').forEach((d) => (d.hidden = d.dataset.pane !== l));
    renderSpecs();
  });
  const imgErr = (msg) => { const el = document.getElementById('imgerr'); el.textContent = msg || ''; el.hidden = !msg; };
  const PHOTO_ERRORS = { image_required: 'Выберите файл JPG, PNG или GIF.', image_unreadable: 'Не удалось прочитать изображение. Попробуйте другой файл (JPG или PNG).', image_too_large: 'Слишком большое изображение.', file_too_large: 'Файл больше 8 МБ — уменьшите его и попробуйте снова.', busy: 'Сервер обрабатывает другое фото, попробуйте через минуту.' };
  const renderDraft = (d) => {
    const box = document.getElementById('draft');
    if (!d) { box.innerHTML = ''; return; }
    box.innerHTML = `
      <div class="pdraft">
        <p class="pdraft__title"><b>Новое фото ждёт подтверждения</b><br><span class="muted">На сайте пока показывается текущее фото.</span></p>
        <div class="pdraft__pair">
          <figure><a href="${esc(d.original)}" target="_blank" rel="noopener"><img src="${esc(d.original)}" alt=""></a><figcaption>Исходное</figcaption></figure>
          <figure class="pdraft__styled"><a href="${esc(d.styled)}" target="_blank" rel="noopener"><img src="${esc(d.styled)}" alt=""></a><figcaption>После обработки</figcaption></figure>
        </div>
        <div class="pdraft__actions">
          <button type="button" class="btn btn--lime btn--sm" id="draft-accept">Принять и опубликовать</button>
          <button type="button" class="btn btn--ghost-dark btn--sm" id="draft-reject">Отклонить</button>
        </div>
      </div>`;
    document.getElementById('draft-accept').onclick = async () => {
      imgErr();
      try {
        const saved = await api(`${API}/admin/products/${id}/photo-draft/accept`, { method: 'POST' });
        form.elements.image.value = saved.image;
        document.getElementById('img').innerHTML = productImage(saved.image, '');
        renderDraft(null);
      } catch (ex) { imgErr(`Не удалось опубликовать: ${ex.message}`); }
    };
    document.getElementById('draft-reject').onclick = async () => {
      imgErr();
      try {
        await api(`${API}/admin/products/${id}/photo-draft`, { method: 'DELETE' });
        renderDraft(null);
      } catch (ex) { imgErr(`Не удалось отклонить: ${ex.message}`); }
    };
  };
  if (!isNew) {
    api(`${API}/admin/products/${id}/photo-draft`).then((r) => renderDraft(r.draft)).catch(() => {});
    document.getElementById('upload').addEventListener('change', async (e) => {
      const file = e.target.files[0];
      e.target.value = '';
      if (!file) return;
      const btn = document.getElementById('uploadbtn');
      btn.classList.add('is-busy');
      btn.firstChild.textContent = 'Обработка…';
      imgErr();
      try {
        const fd = new FormData();
        fd.append('file', file);
        const r = await api(`${API}/admin/products/${id}/photo-draft`, { method: 'POST', body: fd });
        renderDraft(r.draft);
      } catch (ex) {
        imgErr(PHOTO_ERRORS[ex.message] || `Не удалось загрузить фото: ${ex.message}`);
      } finally {
        btn.classList.remove('is-busy');
        btn.firstChild.textContent = 'Загрузить фото';
      }
    });
  }
  document.getElementById('del')?.addEventListener('click', async () => {
    if (!confirm('Удалить товар?')) return;
    await api(`${API}/admin/products/${id}`, { method: 'DELETE' });
    location.hash = '#/products';
  });
  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const f = form.elements;
    const body = {
      sku: f.sku.value, image: f.image.value, instagram_url: f.instagram_url.value,
      price: f.price.value, old_price: f.old_price.value, stock: f.stock.value, stock_qty: f.stock_qty.value,
      category_id: Number(f.category_id.value), brand_id: Number(f.brand_id.value),
      is_active: f.is_active.checked, is_featured: f.is_featured.checked, is_new: f.is_new.checked, specs,
    };
    for (const l of ['ru', 'hy', 'en', 'ka']) for (const k of ['name', 'short', 'desc']) body[`${k}_${l}`] = f[`${k}_${l}`].value;
    const err = document.getElementById('perr');
    err.hidden = true;
    try {
      const saved = isNew
        ? await api(`${API}/admin/products`, { method: 'POST', json: body })
        : await api(`${API}/admin/products/${id}`, { method: 'PUT', json: body });
      const pill = document.getElementById('saved');
      pill.hidden = false;
      setTimeout(() => (pill.hidden = true), 2000);
      if (isNew) location.hash = `#/products/${saved.id}`;
    } catch (ex) {
      err.textContent = `Не удалось сохранить: ${ex.message}`;
      err.hidden = false;
    }
  });
}

/* ---------- Categories & brands ---------- */
async function dictionaries() {
  const editor = async (table, fields) => {
    const rows = await api(`${API}/admin/${table}`);
    return `<table class="table" data-table="${table}">
      <thead><tr>${fields.map(([, l]) => `<th>${l}</th>`).join('')}<th></th></tr></thead>
      <tbody>${rows.map((r) => `<tr>${fields.map(([k]) => `<td><input class="inline" data-id="${r.id}" data-k="${k}" value="${esc(r[k] ?? '')}"></td>`).join('')}
        <td><button class="btn btn--ghost-dark btn--sm" data-del="${r.id}">×</button></td></tr>`).join('')}
        <tr>${fields.map(([k, l]) => `<td><input class="inline" data-new="${k}" placeholder="${l}"></td>`).join('')}
        <td><button class="btn btn--lime btn--sm" data-add>+</button></td></tr></tbody></table>`;
  };
  view.innerHTML = `<h1>Категории</h1>${await editor('categories', [['name_ru', 'Русский'], ['name_hy', 'Հայերեն'], ['name_en', 'English'], ['name_ka', 'ქართული'], ['sort', 'Порядок']])}
    <h1>Бренды</h1>${await editor('brands', [['name', 'Название'], ['country', 'Страна']])}`;
  view.querySelectorAll('[data-table]').forEach((tbl) => {
    const table = tbl.dataset.table;
    tbl.addEventListener('change', (e) => {
      const i = e.target;
      if (i.dataset.id) api(`${API}/admin/${table}/${i.dataset.id}`, { method: 'PUT', json: { [i.dataset.k]: i.value } });
    });
    tbl.addEventListener('click', async (e) => {
      if (e.target.dataset.del) {
        if (!confirm('Удалить? Товары останутся, но без этой привязки.')) return;
        await api(`${API}/admin/${table}/${e.target.dataset.del}`, { method: 'DELETE' });
        dictionaries();
      }
      if (e.target.hasAttribute('data-add')) {
        const body = Object.fromEntries([...tbl.querySelectorAll('[data-new]')].map((i) => [i.dataset.new, i.value]));
        try { await api(`${API}/admin/${table}`, { method: 'POST', json: body }); dictionaries(); }
        catch (ex) { alert(`Не удалось добавить: ${ex.message}`); }
      }
    });
  });
}

/* ---------- Callback requests ---------- */
async function messages() {
  const rows = await api(`${API}/admin/messages`);
  view.innerHTML = `<h1>Заявки на звонок</h1>
    <table class="table"><thead><tr><th>Дата</th><th>Имя</th><th>Телефон</th><th>Сообщение</th></tr></thead>
    <tbody>${rows.length ? rows.map((m) => `<tr><td>${dt(m.created_at)}</td><td>${esc(m.name)}</td><td><a href="tel:${esc(m.phone)}">${esc(m.phone)}</a></td><td>${esc(m.text || '')}</td></tr>`).join('')
      : '<tr><td colspan="4" class="muted">Пока нет заявок</td></tr>'}</tbody></table>`;
}

/* ---------- Site settings ---------- */
async function settingsView() {
  const s = await api(`${API}/admin/settings`);
  view.innerHTML = `<h1>Настройки сайта</h1>
    <label class="switch"><input type="checkbox" id="soon" ${s.soon_notice ? 'checked' : ''}>
      <span><b>Баннер «Скоро открытие»</b>
      <span class="muted">Полоса вверху каждой страницы: сайт работает в тестовом режиме, полноценный запуск скоро. Заказы при этом принимаются.
      Снимите галочку в день запуска — баннер исчезнет сразу.</span></span></label>
    <p class="muted" id="saved" hidden></p>`;
  const box = document.getElementById('soon'), saved = document.getElementById('saved');
  box.onchange = async () => {
    box.disabled = true;
    try {
      const r = await api(`${API}/admin/settings`, { method: 'PUT', json: { soon_notice: box.checked } });
      box.checked = r.soon_notice;
      saved.hidden = false; saved.textContent = r.soon_notice ? 'Сохранено: баннер показывается на сайте.' : 'Сохранено: баннер скрыт.';
    } finally { box.disabled = false; }
  };
}

/* ---------- Router ---------- */
async function route() {
  side();
  const [path, q] = (location.hash.slice(1) || '/').split('?');
  const query = new URLSearchParams(q || '');
  const m = path.match(/^\/products\/(new|\d+)$/);
  try {
    if (path === '/orders') await orders(query);
    else if (path === '/products') await products();
    else if (m) await productEdit(m[1]);
    else if (path === '/categories') await dictionaries();
    else if (path === '/messages') await messages();
    else if (path === '/settings') await settingsView();
    else await dashboard();
  } catch (e) {
    if (!(e instanceof ApiError && e.status === 401)) view.innerHTML = `<p class="error">Ошибка: ${esc(e.message)}</p>`;
  }
}
window.addEventListener('hashchange', route);
try {
  const who = await api(`${API}/auth/me`);
  if (!who.roles?.includes('ADMIN')) location.href = '/admin/login.html'; // a customer session is not an admin
  else route();
} catch { /* redirected to login */ }
