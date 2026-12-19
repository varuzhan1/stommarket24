// /app: the page the QR code leads to. Sends iPhone to the App Store and Android to Google Play when the app
// is published (APP_LINKS in app-block.js); until then, and on computers, shows the download block.
import { layout, $ } from '../core.js';
import { APP_LINKS, appText, qrCard, storeButtons } from '../app-block.js';

const ua = navigator.userAgent;
const isIos = /iPhone|iPad|iPod/.test(ua) || (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1);
const target = isIos ? APP_LINKS.ios : /Android/.test(ua) ? APP_LINKS.android : '';
if (target) location.replace(target);

layout();
const ready = APP_LINKS.ios || APP_LINKS.android;
$('#app').innerHTML = `<section class="section appdl-page"><div class="container"><div class="appdl">
  <div class="appdl__copy"><span class="appdl__tag">${appText.tag}</span>
    <h2>${ready ? appText.title : appText.soonTitle}</h2><p>${ready ? appText.text : appText.soonText}</p>
    ${storeButtons(true)}
    ${ready ? '' : `<p style="margin-top:22px"><a href="/catalog.html" class="btn btn--lime">${appText.shop}</a></p>`}</div>
  ${qrCard()}
</div></div></section>`;
