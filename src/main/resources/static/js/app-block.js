// "Download the app" block: QR code (computers) and store buttons (phones). Used on the home page and on /app.
// The QR code always leads to https://stommarket24.shop/app, which sends iPhone to the App Store and Android
// to Google Play once the links below are filled in, so printed codes never need to change.
import { lang } from './core.js';

// Store links. An empty one leads to /app and is marked "Soon" (Google Play is not published yet).
export const APP_LINKS = { ios: 'https://apps.apple.com/app/stommarket24/id6845613755', android: '' };

const TEXT = {
  ru: { tag: 'ПРИЛОЖЕНИЕ STOMMARKET24', title: 'Заказывайте материалы с телефона', text: 'Каталог, корзина и статус заказа всегда под рукой. Повторный заказ в пару касаний.',
    ticks: ['Уведомления о заказе', 'Быстрый повтор', 'Бесплатно'], scan: 'Наведите камеру телефона', devices: 'iPhone и Android',
    ios: 'Загрузите в', android: 'Доступно в', soon: 'Скоро',
    soonTitle: 'Приложение скоро появится', soonText: 'Мы готовим приложение для iPhone и Android. А пока заказывайте на сайте: каталог, корзина и статус заказа работают так же.', shop: 'В каталог' },
  en: { tag: 'STOMMARKET24 APP', title: 'Order materials from your phone', text: 'Catalog, cart and order status always at hand. Reorder in a couple of taps.',
    ticks: ['Order notifications', 'Quick reorder', 'Free'], scan: 'Point your phone camera', devices: 'iPhone and Android',
    ios: 'Download on the', android: 'Get it on', soon: 'Soon',
    soonTitle: 'The app is coming soon', soonText: 'We are preparing the app for iPhone and Android. Meanwhile, order on the website: catalog, cart and order status work the same.', shop: 'Go to catalog' },
  hy: { tag: 'STOMMARKET24 ՀԱՎԵԼՎԱԾ', title: 'Պատվիրեք նյութերը հեռախոսից', text: 'Կատալոգը, զամբյուղը և պատվերի կարգավիճակը միշտ ձեռքի տակ են։ Կրկնակի պատվեր՝ մի քանի հպումով։',
    ticks: ['Ծանուցումներ պատվերի մասին', 'Արագ կրկնում', 'Անվճար'], scan: 'Ուղղեք հեռախոսի տեսախցիկը', devices: 'iPhone և Android',
    ios: 'Ներբեռնեք', android: 'Հասանելի է', soon: 'Շուտով',
    soonTitle: 'Հավելվածը շուտով կլինի', soonText: 'Մենք պատրաստում ենք հավելվածը iPhone-ի և Android-ի համար։ Մինչ այդ պատվիրեք կայքում՝ ամեն ինչ աշխատում է նույն կերպ։', shop: 'Կատալոգ' },
  ka: { tag: 'STOMMARKET24 აპლიკაცია', title: 'შეუკვეთეთ მასალები ტელეფონიდან', text: 'კატალოგი, კალათა და შეკვეთის სტატუსი ყოველთვის ხელთ გაქვთ. განმეორებითი შეკვეთა ორიოდე შეხებით.',
    ticks: ['შეტყობინებები შეკვეთაზე', 'სწრაფი გამეორება', 'უფასო'], scan: 'მიმართეთ ტელეფონის კამერა', devices: 'iPhone და Android',
    ios: 'ჩამოტვირთეთ', android: 'ხელმისაწვდომია', soon: 'მალე',
    soonTitle: 'აპლიკაცია მალე გამოვა', soonText: 'ვამზადებთ აპლიკაციას iPhone-ისა და Android-ისთვის. მანამდე შეუკვეთეთ საიტზე: ყველაფერი ისევე მუშაობს.', shop: 'კატალოგში' },
};
export const appText = TEXT[lang] || TEXT.ru;

const QR = '<svg viewBox="-2 -2 37 37" class="appdl__qrsvg" aria-hidden="true"><rect x="-2" y="-2" width="37" height="37" fill="#fff"/><path fill="#0f2420" d="M0 0h7v1h-7zM11 0h1v1h-1zM13 0h1v1h-1zM18 0h2v1h-2zM21 0h2v1h-2zM24 0h1v1h-1zM26 0h7v1h-7zM0 1h1v1h-1zM6 1h1v1h-1zM15 1h1v1h-1zM17 1h2v1h-2zM20 1h2v1h-2zM24 1h1v1h-1zM26 1h1v1h-1zM32 1h1v1h-1zM0 2h1v1h-1zM2 2h3v1h-3zM6 2h1v1h-1zM8 2h1v1h-1zM11 2h1v1h-1zM13 2h3v1h-3zM19 2h1v1h-1zM21 2h4v1h-4zM26 2h1v1h-1zM28 2h3v1h-3zM32 2h1v1h-1zM0 3h1v1h-1zM2 3h3v1h-3zM6 3h1v1h-1zM8 3h1v1h-1zM12 3h1v1h-1zM14 3h1v1h-1zM18 3h2v1h-2zM21 3h1v1h-1zM23 3h2v1h-2zM26 3h1v1h-1zM28 3h3v1h-3zM32 3h1v1h-1zM0 4h1v1h-1zM2 4h3v1h-3zM6 4h1v1h-1zM9 4h1v1h-1zM15 4h3v1h-3zM19 4h1v1h-1zM23 4h1v1h-1zM26 4h1v1h-1zM28 4h3v1h-3zM32 4h1v1h-1zM0 5h1v1h-1zM6 5h1v1h-1zM9 5h2v1h-2zM13 5h1v1h-1zM18 5h1v1h-1zM21 5h1v1h-1zM24 5h1v1h-1zM26 5h1v1h-1zM32 5h1v1h-1zM0 6h7v1h-7zM8 6h1v1h-1zM10 6h1v1h-1zM12 6h1v1h-1zM14 6h1v1h-1zM16 6h1v1h-1zM18 6h1v1h-1zM20 6h1v1h-1zM22 6h1v1h-1zM24 6h1v1h-1zM26 6h7v1h-7zM9 7h6v1h-6zM16 7h1v1h-1zM19 7h1v1h-1zM22 7h2v1h-2zM3 8h2v1h-2zM6 8h2v1h-2zM10 8h1v1h-1zM12 8h2v1h-2zM15 8h1v1h-1zM17 8h3v1h-3zM23 8h2v1h-2zM29 8h2v1h-2zM0 9h2v1h-2zM4 9h2v1h-2zM8 9h1v1h-1zM10 9h4v1h-4zM17 9h1v1h-1zM23 9h1v1h-1zM25 9h1v1h-1zM27 9h5v1h-5zM0 10h2v1h-2zM4 10h3v1h-3zM9 10h3v1h-3zM14 10h1v1h-1zM16 10h1v1h-1zM21 10h1v1h-1zM23 10h3v1h-3zM27 10h1v1h-1zM29 10h4v1h-4zM2 11h1v1h-1zM4 11h2v1h-2zM9 11h1v1h-1zM11 11h3v1h-3zM15 11h2v1h-2zM19 11h2v1h-2zM23 11h3v1h-3zM27 11h6v1h-6zM0 12h1v1h-1zM6 12h2v1h-2zM10 12h1v1h-1zM14 12h2v1h-2zM17 12h1v1h-1zM19 12h4v1h-4zM26 12h3v1h-3zM31 12h2v1h-2zM0 13h1v1h-1zM3 13h2v1h-2zM7 13h2v1h-2zM10 13h1v1h-1zM12 13h1v1h-1zM14 13h2v1h-2zM17 13h2v1h-2zM21 13h3v1h-3zM25 13h1v1h-1zM30 13h2v1h-2zM1 14h3v1h-3zM6 14h1v1h-1zM8 14h1v1h-1zM15 14h2v1h-2zM18 14h3v1h-3zM26 14h5v1h-5zM0 15h1v1h-1zM2 15h4v1h-4zM8 15h1v1h-1zM11 15h1v1h-1zM13 15h2v1h-2zM17 15h1v1h-1zM20 15h1v1h-1zM24 15h1v1h-1zM28 15h5v1h-5zM2 16h5v1h-5zM9 16h2v1h-2zM13 16h1v1h-1zM16 16h1v1h-1zM18 16h2v1h-2zM23 16h1v1h-1zM25 16h4v1h-4zM31 16h1v1h-1zM1 17h3v1h-3zM5 17h1v1h-1zM7 17h1v1h-1zM11 17h2v1h-2zM14 17h1v1h-1zM18 17h1v1h-1zM20 17h3v1h-3zM24 17h3v1h-3zM28 17h2v1h-2zM32 17h1v1h-1zM1 18h1v1h-1zM6 18h1v1h-1zM9 18h3v1h-3zM13 18h3v1h-3zM20 18h1v1h-1zM22 18h2v1h-2zM27 18h4v1h-4zM32 18h1v1h-1zM1 19h4v1h-4zM7 19h1v1h-1zM9 19h1v1h-1zM11 19h5v1h-5zM17 19h3v1h-3zM22 19h4v1h-4zM27 19h1v1h-1zM29 19h2v1h-2zM0 20h1v1h-1zM3 20h4v1h-4zM8 20h1v1h-1zM12 20h8v1h-8zM26 20h2v1h-2zM29 20h1v1h-1zM32 20h1v1h-1zM0 21h2v1h-2zM3 21h2v1h-2zM10 21h1v1h-1zM12 21h5v1h-5zM18 21h2v1h-2zM22 21h1v1h-1zM24 21h1v1h-1zM26 21h6v1h-6zM0 22h1v1h-1zM4 22h11v1h-11zM16 22h1v1h-1zM18 22h1v1h-1zM21 22h1v1h-1zM23 22h1v1h-1zM26 22h1v1h-1zM28 22h5v1h-5zM0 23h1v1h-1zM3 23h1v1h-1zM8 23h3v1h-3zM13 23h1v1h-1zM17 23h4v1h-4zM22 23h3v1h-3zM27 23h1v1h-1zM30 23h2v1h-2zM0 24h5v1h-5zM6 24h1v1h-1zM10 24h3v1h-3zM15 24h1v1h-1zM18 24h3v1h-3zM22 24h8v1h-8zM32 24h1v1h-1zM8 25h1v1h-1zM14 25h4v1h-4zM19 25h1v1h-1zM21 25h1v1h-1zM24 25h1v1h-1zM28 25h1v1h-1zM30 25h1v1h-1zM0 26h7v1h-7zM8 26h1v1h-1zM10 26h1v1h-1zM12 26h3v1h-3zM16 26h3v1h-3zM20 26h1v1h-1zM23 26h2v1h-2zM26 26h1v1h-1zM28 26h1v1h-1zM0 27h1v1h-1zM6 27h1v1h-1zM9 27h1v1h-1zM13 27h2v1h-2zM16 27h1v1h-1zM18 27h7v1h-7zM28 27h1v1h-1zM30 27h2v1h-2zM0 28h1v1h-1zM2 28h3v1h-3zM6 28h1v1h-1zM8 28h4v1h-4zM14 28h4v1h-4zM19 28h1v1h-1zM21 28h8v1h-8zM31 28h1v1h-1zM0 29h1v1h-1zM2 29h3v1h-3zM6 29h1v1h-1zM8 29h6v1h-6zM18 29h2v1h-2zM21 29h2v1h-2zM25 29h1v1h-1zM27 29h1v1h-1zM29 29h3v1h-3zM0 30h1v1h-1zM2 30h3v1h-3zM6 30h1v1h-1zM9 30h1v1h-1zM11 30h2v1h-2zM14 30h1v1h-1zM17 30h2v1h-2zM20 30h1v1h-1zM22 30h3v1h-3zM28 30h5v1h-5zM0 31h1v1h-1zM6 31h1v1h-1zM11 31h1v1h-1zM13 31h2v1h-2zM16 31h1v1h-1zM20 31h2v1h-2zM29 31h4v1h-4zM0 32h7v1h-7zM9 32h2v1h-2zM12 32h2v1h-2zM18 32h1v1h-1zM20 32h2v1h-2zM23 32h2v1h-2zM28 32h2v1h-2z"/></svg>';
const APPLE = '<svg viewBox="0 0 24 24" width="22" aria-hidden="true"><path fill="currentColor" d="M16.4 12.6c0-2.3 1.9-3.4 2-3.5-1.1-1.6-2.8-1.8-3.4-1.8-1.4-.1-2.8.9-3.5.9-.7 0-1.8-.8-3-.8-1.5 0-3 .9-3.8 2.3-1.6 2.8-.4 7 1.2 9.3.8 1.1 1.7 2.4 2.9 2.3 1.2 0 1.6-.7 3-.7s1.8.7 3 .7c1.3 0 2.1-1.1 2.8-2.3.9-1.3 1.3-2.6 1.3-2.6s-2.5-1-2.5-3.8zM14.2 5.8c.6-.8 1.1-1.9 1-3-.9 0-2.1.6-2.7 1.4-.6.7-1.1 1.8-1 2.9 1 .1 2.1-.5 2.7-1.3z"/></svg>';
const PLAY = '<svg viewBox="0 0 24 24" width="20" aria-hidden="true"><path fill="#9fe3c9" d="M4 2.5v19l10-9.5z"/><path fill="#fff" d="M14 12l3.2-3.1L5 2z" opacity=".7"/><path fill="#7fd3b3" d="M14 12l3.2 3.1L5 22z"/><path fill="#9fe3c9" d="M17.2 8.9L21 11c.8.5.8 1.5 0 2l-3.8 2.1L14 12z"/></svg>';

const storeBtn = (small, name, ic, url, onAppPage) => {
  const soon = url ? '' : `<em class="appdl__soon">${appText.soon}</em>`;
  const inner = `<span class="appdl__ic">${ic}</span><span><small>${small}</small><b>${name}</b></span>${soon}`;
  if (url) return `<a class="appdl__store" href="${url}" target="_blank" rel="noopener">${inner}</a>`;
  return onAppPage ? `<span class="appdl__store is-soon">${inner}</span>` : `<a class="appdl__store" href="/app">${inner}</a>`;
};

export const storeButtons = (onAppPage = false) => `<div class="appdl__btns">
  ${storeBtn(appText.ios, 'App Store', APPLE, APP_LINKS.ios, onAppPage)}
  ${storeBtn(appText.android, 'Google Play', PLAY, APP_LINKS.android, onAppPage)}</div>`;

export const qrCard = () => `<div class="appdl__qr"><div class="appdl__qrimg">${QR}<img src="/logo.svg" alt=""></div>
  <p>${appText.scan}</p><small>${appText.devices}</small></div>`;

export function appBlock() {
  return `<section class="section"><div class="container"><div class="appdl" id="app-download">
    <div class="appdl__copy"><span class="appdl__tag">${appText.tag}</span><h2>${appText.title}</h2><p>${appText.text}</p>
      <ul class="appdl__ticks">${appText.ticks.map((x) => `<li>${x}</li>`).join('')}</ul>${storeButtons()}</div>
    ${qrCard()}
    <div class="appdl__phone" aria-hidden="true"><i></i><b></b><span><s></s><s></s><s></s><s></s></span></div>
  </div></div></section>`;
}
