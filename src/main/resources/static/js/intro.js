// Opening intro for the home page: the logo tooth is drawn as a glowing line, scanned,
// and product cards appear around it, then the site fades in. Texts follow the site language.
// Preview stage: shown only when the page is opened with ?intro=1, so the live site is unchanged
// until the animation is approved.
import { lang } from './core.js';

const TEXT = {
  ru: { cards: [['КАТАЛОГ', 'Материалы'], ['ВЫБОР', 'Инструменты'], ['ДЛЯ КЛИНИК', 'Оборудование'], ['ДОСТАВКА', 'Бесплатно']],
    tagline: 'ВСЁ ДЛЯ СТОМАТОЛОГИИ', cities: 'ЕРЕВАН · ТБИЛИСИ', skip: 'Пропустить' },
  en: { cards: [['CATALOG', 'Materials'], ['CHOICE', 'Instruments'], ['FOR CLINICS', 'Equipment'], ['DELIVERY', 'Free']],
    tagline: 'EVERYTHING FOR DENTISTRY', cities: 'YEREVAN · TBILISI', skip: 'Skip' },
  hy: { cards: [['ԿԱՏԱԼՈԳ', 'Նյութեր'], ['ԸՆՏՐՈՒԹՅՈՒՆ', 'Գործիքներ'], ['ԿԼԻՆԻԿԱՆԵՐԻ', 'Սարքավորումներ'], ['ԱՌԱՔՈՒՄ', 'Անվճար']],
    tagline: 'ԱՄԵՆ ԻՆՉ ՍՏՈՄԱՏՈԼՈԳԻԱՅԻ ՀԱՄԱՐ', cities: 'ԵՐԵՎԱՆ · ԹԲԻԼԻՍԻ', skip: 'Բաց թողնել' },
  ka: { cards: [['კატალოგი', 'მასალები'], ['არჩევანი', 'ინსტრუმენტები'], ['კლინიკებისთვის', 'აღჭურვილობა'], ['მიწოდება', 'უფასო']],
    tagline: 'ყველაფერი სტომატოლოგიისთვის', cities: 'ერევანი · თბილისი', skip: 'გამოტოვება' },
};

const TOOTH = 'M64 33.5C62 29 57.5 27.2 52.5 28.8C49.6 29.7 47.6 30.6 45.6 30.2C42.4 29.6 39.7 27.6 35.8 28.2C29.8 29.2 26.6 35 27.4 42.4C28.2 49.4 31.8 53.6 32.9 60.6C34 67.8 35.2 75 37.9 77.4C40.6 79.8 41.6 71.6 42.6 66.4C43.4 62 45.3 58.2 48 58.2C50.7 58.2 52.4 61.6 53.3 66C54.4 71.2 55.6 79.4 58.6 77.2C61.6 75 62.6 67.4 63.6 60.4C64.3 55.6 65.6 52.4 66.4 49.2';
const HEART = 'M71.2 51.6C67.6 48.4 62.6 45.2 63 40.6C63.3 37.2 67.6 35.6 71.2 39.4C74.8 35.6 79.1 37.2 79.4 40.6C79.8 45.2 74.8 48.4 71.2 51.6Z';
const BARS = ['86%', '72%', '64%', '100%'];
const SIDES = ['l c1', 'r c2', 'l c3', 'r c4'];

function show() {
  const tx = TEXT[lang] || TEXT.ru;
  const css = document.createElement('link');
  css.rel = 'stylesheet'; css.href = '/css/intro.css';
  document.head.append(css);

  const el = document.createElement('div');
  el.className = 'sm-intro';
  el.setAttribute('aria-hidden', 'true');
  el.innerHTML = `<div class="sm-intro__grid"></div><div class="sm-intro__stage">
    <div class="sm-intro__top"><span>STOMMARKET24 · ONLINE</span><em>${tx.cities}</em></div>
    <svg class="sm-intro__lines" viewBox="0 0 360 640">
      <line x1="140" y1="140" x2="150" y2="200" style="animation-delay:1.8s"/><circle cx="150" cy="200" r="2.5" style="animation-delay:2.2s"/>
      <line x1="220" y1="140" x2="212" y2="205" style="animation-delay:2.05s"/><circle cx="212" cy="205" r="2.5" style="animation-delay:2.45s"/>
      <line x1="140" y1="386" x2="160" y2="300" style="animation-delay:2.3s"/><circle cx="160" cy="300" r="2.5" style="animation-delay:2.7s"/>
      <line x1="220" y1="386" x2="200" y2="300" style="animation-delay:2.55s"/><circle cx="200" cy="300" r="2.5" style="animation-delay:2.95s"/>
    </svg>
    <svg class="sm-intro__tooth" viewBox="0 0 100 100"><circle cx="50" cy="50" r="47"/><path d="${TOOTH}"/><path d="${HEART}"/></svg>
    <div class="sm-intro__scan"></div>
    ${tx.cards.map(([k, v], i) => `<div class="sm-intro__card ${SIDES[i]}">${k}<b>${v}</b><i style="--w:${BARS[i]}"></i></div>`).join('')}
    <div class="sm-intro__brand"><b>stommarket24</b><p>${tx.tagline}</p></div>
    <div class="sm-intro__load"></div>
  </div><button type="button" class="sm-intro__skip">${tx.skip}</button>`;

  const fit = () => el.style.setProperty('--smi-scale', Math.min(innerWidth / 360, innerHeight / 640, 1.6).toFixed(3));
  fit();
  addEventListener('resize', fit);
  const prevOverflow = document.documentElement.style.overflow;
  document.documentElement.style.overflow = 'hidden';

  let done = false;
  const finish = () => {
    if (done) return;
    done = true;
    removeEventListener('resize', fit);
    document.documentElement.style.overflow = prevOverflow;
    el.remove();
  };
  el.addEventListener('animationend', (e) => { if (e.target === el) finish(); });
  el.querySelector('.sm-intro__skip').addEventListener('click', () => {
    el.classList.add('is-leaving');
    setTimeout(finish, 400);
  });
  setTimeout(finish, 6000); // safety net if animation events never fire
  document.body.append(el);
}

const preview = new URLSearchParams(location.search).get('intro') === '1';
const reduced = matchMedia('(prefers-reduced-motion: reduce)').matches;
if (preview && !reduced) show();
