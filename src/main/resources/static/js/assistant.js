/*
 * AI consultant: a round button in the corner of every storefront page that opens a chat panel.
 * Talks to /api/v1/assistant/chat. With a Claude or Gemini key on the server it is an AI chat; without one it gives
 * ready answers (delivery, payment, ordering) and searches the catalog.
 * The conversation is kept for the browser tab session, and the consultant answers in the site's language.
 */
import { API, api, esc, icon, lang } from './core.js';

const L = {
  ru: {
    online: 'Онлайн', 
    basicTitle: 'Консультант', basicHello: 'Здравствуйте! Я помощник Stommarket24. Отвечу про доставку, оплату и заказ и найду товары в каталоге: напишите название материала, бренда или категории.',
    basicChips: ['Композиты', 'Эндодонтия', 'Доставка и оплата', 'Как оформить заказ?'], basicNote: 'Автоматические ответы и поиск по каталогу.',
title: 'AI-консультант', sub: 'Подбор материалов, доставка и заказы',
    hello: 'Здравствуйте! Я AI-консультант Stommarket24. Помогу подобрать материал под вашу задачу, сравнить бренды и расскажу о доставке и заказе. Что вас интересует?',
    placeholder: 'Напишите вопрос…', send: 'Отправить', close: 'Закрыть', reset: 'Новый диалог',
    chips: ['Какой композит выбрать для жевательных зубов?', 'Что есть для эндодонтии?', 'Как работает доставка и оплата?'],
    err: 'Не удалось получить ответ. Попробуйте ещё раз чуть позже.', busy: 'Слишком много вопросов подряд. Подождите пару минут и попробуйте снова.',
    note: 'Ответы AI носят справочный характер. Решение о лечении принимает врач.',
  },
  en: {
    online: 'Online', 
    basicTitle: 'Consultant', basicHello: "Hello! I'm the Stommarket24 assistant. I answer questions about delivery, payment and ordering and find products in the catalog: type a material, brand or category.",
    basicChips: ['Composites', 'Endodontics', 'Delivery and payment', 'How do I order?'], basicNote: 'Automatic answers and catalog search.',
title: 'AI consultant', sub: 'Materials, delivery and orders',
    hello: "Hello! I'm the Stommarket24 AI consultant. I can help you pick a material for your case, compare brands, and explain delivery and ordering. What are you looking for?",
    placeholder: 'Type your question…', send: 'Send', close: 'Close', reset: 'New chat',
    chips: ['Which composite is best for posterior teeth?', 'What do you have for endodontics?', 'How do delivery and payment work?'],
    err: "Couldn't get an answer. Please try again a bit later.", busy: 'Too many questions in a row. Please wait a couple of minutes and try again.',
    note: 'AI answers are for reference only. Treatment decisions are made by the dentist.',
  },
  hy: {
    online: 'Առցանց', 
    basicTitle: 'Խորհրդատու', basicHello: 'Բարև Ձեզ։ Ես Stommarket24-ի օգնականն եմ։ Կպատասխանեմ առաքման, վճարման և պատվերի մասին և կգտնեմ ապրանքներ կատալոգում․ գրեք նյութի, բրենդի կամ կատեգորիայի անունը։',
    basicChips: ['Կոմպոզիտներ', 'Էնդոդոնտիա', 'Առաքում և վճարում', 'Ինչպե՞ս պատվիրել'], basicNote: 'Ավտոմատ պատասխաններ և որոնում կատալոգում։',
title: 'AI խորհրդատու', sub: 'Նյութերի ընտրություն, առաքում և պատվերներ',
    hello: 'Բարև Ձեզ։ Ես Stommarket24-ի AI խորհրդատուն եմ։ Կօգնեմ ընտրել նյութ Ձեր խնդրի համար, համեմատել բրենդները և կպատմեմ առաքման ու պատվերի մասին։ Ի՞նչն է Ձեզ հետաքրքրում։',
    placeholder: 'Գրեք Ձեր հարցը…', send: 'Ուղարկել', close: 'Փակել', reset: 'Նոր զրույց',
    chips: ['Ո՞ր կոմպոզիտն ընտրել ծամող ատամների համար', 'Ի՞նչ ունեք էնդոդոնտիայի համար', 'Ինչպե՞ս են աշխատում առաքումն ու վճարումը'],
    err: 'Չհաջողվեց պատասխան ստանալ։ Փորձեք մի փոքր ուշ։', busy: 'Չափազանց շատ հարցեր անընդմեջ։ Սպասեք մի քանի րոպե և նորից փորձեք։',
    note: 'AI-ի պատասխանները տեղեկատվական են։ Բուժման որոշումը կայացնում է բժիշկը։',
  },
  ka: {
    online: 'ონლაინ', 
    basicTitle: 'კონსულტანტი', basicHello: 'გამარჯობა! მე ვარ Stommarket24-ის ასისტენტი. ვპასუხობ კითხვებს მიწოდების, გადახდისა და შეკვეთის შესახებ და ვპოულობ პროდუქციას კატალოგში: დაწერეთ მასალის, ბრენდის ან კატეგორიის სახელი.',
    basicChips: ['კომპოზიტები', 'ენდოდონტია', 'მიწოდება და გადახდა', 'როგორ შევუკვეთო?'], basicNote: 'ავტომატური პასუხები და ძიება კატალოგში.',
title: 'AI კონსულტანტი', sub: 'მასალების შერჩევა, მიწოდება და შეკვეთები',
    hello: 'გამარჯობა! მე ვარ Stommarket24-ის AI კონსულტანტი. დაგეხმარებით თქვენი ამოცანისთვის მასალის შერჩევაში, ბრენდების შედარებაში და მოგიყვებით მიწოდებისა და შეკვეთის შესახებ. რა გაინტერესებთ?',
    placeholder: 'დაწერეთ კითხვა…', send: 'გაგზავნა', close: 'დახურვა', reset: 'ახალი საუბარი',
    chips: ['რომელი კომპოზიტი ავირჩიო საღეჭი კბილებისთვის?', 'რა გაქვთ ენდოდონტიისთვის?', 'როგორ მუშაობს მიწოდება და გადახდა?'],
    err: 'პასუხის მიღება ვერ მოხერხდა. სცადეთ ცოტა მოგვიანებით.', busy: 'ძალიან ბევრი კითხვა ზედიზედ. დაელოდეთ რამდენიმე წუთს და სცადეთ ხელახლა.',
    note: 'AI-ის პასუხები საცნობაროა. მკურნალობის გადაწყვეტილებას ექიმი იღებს.',
  },
};
const T = L[lang] || L.ru;
const STORE = 'sm24_ai_chat';
const BOT = '/img/consultant-robot.webp?v=2';
const MODE = 'sm24_ai_mode';
let basic = localStorage.getItem(MODE) === 'basic';
// Texts for the current mode: an AI model is connected, or ready answers + catalog search (no key on the server).
const V = (k) => (basic && T['basic' + k[0].toUpperCase() + k.slice(1)]) || T[k];

/** Minimal, safe Markdown: escape everything, then bold, italics, site/https links, bullet and numbered lists. */
function md(src) {
  const inline = (s) => esc(s)
    .replace(/\*\*(.+?)\*\*/g, '<b>$1</b>')
    .replace(/(^|[\s(])\*(?!\s)(.+?)\*(?=[\s).,!?:;]|$)/g, '$1<i>$2</i>')
    .replace(/\[([^\]]+)\]\(((?:\/|https:\/\/)[^)\s]*)\)/g, (m, text, url) => {
      const ext = url.startsWith('https://');
      return `<a href="${url}"${ext ? ' target="_blank" rel="noreferrer"' : ''}>${text}</a>`;
    });
  const out = [];
  let list = null;
  for (const raw of src.split('\n')) {
    const line = raw.trimEnd();
    const m = line.match(/^\s*(?:[-*•]|(\d+)[.)])\s+(.*)$/);
    if (m) {
      const type = m[1] ? 'ol' : 'ul';
      if (list !== type) { if (list) out.push(`</${list}>`); out.push(`<${type}>`); list = type; }
      out.push(`<li>${inline(m[2])}</li>`);
      continue;
    }
    if (list) { out.push(`</${list}>`); list = null; }
    if (line.trim()) out.push(`<p>${inline(line.replace(/^#+\s*/, ''))}</p>`);
  }
  if (list) out.push(`</${list}>`);
  return out.join('');
}

function load() { try { return JSON.parse(sessionStorage.getItem(STORE) || '[]'); } catch { return []; } }
function save(msgs) { sessionStorage.setItem(STORE, JSON.stringify(msgs.slice(-40))); }

export function mountAssistant() {
  if (document.querySelector('.aichat-fab')) return;
  const css = document.createElement('link');
  css.rel = 'stylesheet';
  css.href = '/css/assistant.css';
  document.head.appendChild(css);

  const build = () => {
    if (document.querySelector('.aichat-fab')) return;
    document.body.insertAdjacentHTML('beforeend', `
      <button class="aichat-fab" type="button" aria-label="${V('title')}" aria-expanded="false" aria-controls="aichat">
        <span class="aichat-fab__label">${V('title')}</span>
        <span class="aichat-fab__bot"><img src="${BOT}" alt="" width="64" height="64"><i class="aichat__dot"></i></span>
        <span class="aichat-fab__x">${icon('close', 22)}</span>
      </button>
      <section class="aichat" id="aichat" role="dialog" aria-label="${V('title')}" hidden>
        <header class="aichat__head">
          <span class="aichat__avatar"><img src="${BOT}" alt="" width="44" height="44"><i class="aichat__dot"></i></span>
          <div class="aichat__who"><b>${V('title')}</b><small><span class="aichat__status">${T.online}</span> · ${T.sub}</small></div>
          <button type="button" class="aichat__btn aichat__reset" aria-label="${T.reset}" title="${T.reset}">${icon('plus', 18)}</button>
          <button type="button" class="aichat__btn aichat__close" aria-label="${T.close}" title="${T.close}">${icon('close', 18)}</button>
        </header>
        <div class="aichat__log" aria-live="polite"></div>
        <form class="aichat__form">
          <textarea rows="1" maxlength="2000" placeholder="${T.placeholder}" aria-label="${T.placeholder}"></textarea>
          <button class="aichat__send" aria-label="${T.send}" title="${T.send}">${icon('arrow', 20)}</button>
        </form>
        <p class="aichat__note">${V('note')}</p>
      </section>`);
    wire();
  };

  // Show the button right away in the last known mode; the server says which mode is on now.
  if (localStorage.getItem(MODE)) build();
  api(`${API}/assistant`).then((s) => {
    if (!s?.enabled) { localStorage.removeItem(MODE); document.querySelector('.aichat-fab')?.remove(); document.querySelector('.aichat')?.remove(); return; }
    const mode = s.mode === 'basic' ? 'basic' : 'ai';
    if (localStorage.getItem(MODE) !== mode) {
      localStorage.setItem(MODE, mode);
      basic = mode === 'basic';
      document.querySelector('.aichat-fab')?.remove(); document.querySelector('.aichat')?.remove();
    }
    build();
  }).catch(() => {});
}

function wire() {
  const fab = document.querySelector('.aichat-fab');
  const panel = document.querySelector('.aichat');
  const log = panel.querySelector('.aichat__log');
  const form = panel.querySelector('.aichat__form');
  const input = form.querySelector('textarea');
  const sendBtn = form.querySelector('.aichat__send');
  let msgs = load();
  let busy = false;

  const bubble = (m) => {
    const b = `<div class="aichat__msg aichat__msg--${m.role}${m.error ? ' is-error' : ''}">${m.role === 'assistant' ? md(m.text) : esc(m.text).replace(/\n/g, '<br>')}</div>`;
    return m.role === 'assistant' ? `<div class="aichat__row"><img class="aichat__mini" src="${BOT}" alt="" width="30" height="30">${b}</div>` : b;
  };
  const render = () => {
    log.innerHTML = `<div class="aichat__intro"><img src="${BOT}" alt="" width="84" height="84"><b>${V('title')}</b><span><i class="aichat__dot"></i> ${T.online}</span></div>`
      + bubble({ role: 'assistant', text: V('hello') })
      + msgs.map(bubble).join('')
      + (msgs.length ? '' : `<div class="aichat__chips">${V('chips').map((c) => `<button type="button">${esc(c)}</button>`).join('')}</div>`)
      + (busy ? `<div class="aichat__row"><img class="aichat__mini" src="${BOT}" alt="" width="30" height="30"><div class="aichat__msg aichat__msg--assistant aichat__typing"><i></i><i></i><i></i></div></div>` : '');
    log.querySelectorAll('.aichat__chips button').forEach((b) => b.addEventListener('click', () => ask(b.textContent)));
    log.scrollTop = msgs.length || busy ? log.scrollHeight : 0;
  };
  const grow = () => { input.style.height = 'auto'; input.style.height = `${Math.min(input.scrollHeight, 140)}px`; };

  const setOpen = (open) => {
    panel.hidden = !open;
    fab.setAttribute('aria-expanded', String(open));
    fab.classList.toggle('is-open', open);
    document.documentElement.classList.toggle('aichat-lock', open);
    if (open) { render(); if (matchMedia('(min-width: 641px)').matches) input.focus(); }
  };

  async function ask(text) {
    text = text.trim();
    if (!text || busy) return;
    msgs = msgs.filter((m) => !m.error);
    msgs.push({ role: 'user', text });
    save(msgs);
    input.value = ''; grow();
    busy = true; sendBtn.disabled = true; render();
    try {
      const res = await api(`${API}/assistant/chat`, { method: 'POST', json: { lang, messages: msgs.map(({ role, text: t }) => ({ role, text: t })) } });
      msgs.push({ role: 'assistant', text: res.reply });
    } catch (e) {
      msgs.push({ role: 'assistant', text: e?.status === 429 ? T.busy : T.err, error: true });
    } finally {
      busy = false; sendBtn.disabled = false;
      save(msgs); render();
    }
  }

  fab.addEventListener('click', () => setOpen(panel.hidden));
  panel.querySelector('.aichat__close').addEventListener('click', () => setOpen(false));
  panel.querySelector('.aichat__reset').addEventListener('click', () => { if (busy) return; msgs = []; save(msgs); render(); input.focus(); });
  document.addEventListener('keydown', (e) => { if (e.key === 'Escape' && !panel.hidden) setOpen(false); });
  form.addEventListener('submit', (e) => { e.preventDefault(); ask(input.value); });
  input.addEventListener('input', grow);
  input.addEventListener('keydown', (e) => {
    if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) { e.preventDefault(); ask(input.value); }
  });
}
