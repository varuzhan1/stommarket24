import { API, api, icon, t } from './core.js';

export const callbackSection = () => `
<section class="section"><div class="container callback" style="--img:url(/media/consult.jpg?v=3)">
  <div><h2>${t('callback.title')}</h2><p>${t('callback.text')}</p></div>
  <form class="callback__form" id="callback">
    <input name="name" required placeholder="${t('callback.name')}">
    <input name="phone" type="tel" required placeholder="+374 ..." aria-label="${t('callback.phone')}">
    <button class="btn btn--lime">${t('callback.send')}</button>
  </form>
</div></section>`;

export function bindCallback(root) {
  const form = root.querySelector('#callback');
  form?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData(form);
    form.querySelector('button').disabled = true;
    try {
      await api(`${API}/messages`, { method: 'POST', json: { name: fd.get('name'), phone: fd.get('phone') } });
      form.outerHTML = `<p class="callback__ok">${icon('check')} ${t('callback.ok')}</p>`;
    } catch {
      form.querySelector('button').disabled = false;
    }
  });
}
