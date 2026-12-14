// Personal account: sign in / sign up, profile & phone confirmation, notifications (clinic invitations),
// my orders, clinics (members, invitations) and the clinic's shared cart.
import { API, ApiError, accountHint, adminHint, api, esc, formatPrice, icon, lang, layout, loginErrorHtml, mountPhoneVerify, pick, productImage, refreshAccountBadge, stockErrorText, t, $ } from '../core.js';

layout();
const app = $('#app');

const L = {
  ru: {
    title: 'Личный кабинет', login: 'Вход', register: 'Регистрация', email: 'E-mail', password: 'Пароль', name: 'Имя и фамилия',
    phone: 'Телефон', signIn: 'Войти', signUp: 'Создать аккаунт', typeCustomer: 'Покупатель', typeOwner: 'Владелец клиники',
    typeCustomerHint: 'Личные заказы', typeOwnerHint: 'Групповая корзина для врачей клиники', clinicName: 'Название клиники', clinicAddress: 'Адрес клиники',
    clinicOptional: 'Клиника (необязательно): подставим в заказ автоматически, перед подтверждением заказа можно изменить.',
    badLogin: 'Неверный логин или пароль', emailTaken: 'Этот e-mail уже зарегистрирован. Войдите в свой аккаунт слева.',
    phoneTaken: 'Этот номер уже зарегистрирован. Войдите в свой аккаунт слева, повторная регистрация не нужна.', min8: 'Минимум 8 символов',
    required: 'Заполните поле', invalid: 'Проверьте значение', logout: 'Выйти', orders: 'Мои заказы', noOrders: 'Заказов пока нет.',
    newClinic: 'Новая клиника', create: 'Создать', owner: 'Владелец', doctor: 'Врач', cart: 'Групповая корзина',
    cartEmpty: 'Корзина пуста. Добавляйте товары со страницы товара кнопкой «В корзину клиники».', toCatalog: 'Перейти в каталог',
    addedBy: 'Добавил', total: 'Итого', onRequest: 'по запросу', checkout: 'Оформить заказ клиники', onlyOwner: 'Оформить заказ может только владелец клиники.',
    members: 'Врачи клиники', invite: 'Пригласить врача', remove: 'Удалить', clinicOrders: 'Заказы клиники', placed: 'Заказ оформлен',
    orderNo: 'Номер заказа', searchPh: 'E-mail или подтверждённый телефон врача', find: 'Найти',
    searchHint: 'Врач должен быть зарегистрирован на сайте. Поиск — по точному e-mail или подтверждённому номеру.',
    notFound: 'Пользователь не найден. Попросите врача зарегистрироваться.', sendInvite: 'Пригласить', isMember: 'Уже в клинике',
    invited: 'Приглашение отправлено', invitations: 'Приглашения', cancelInv: 'Отозвать',
    notifications: 'Уведомления', noNotes: 'Уведомлений пока нет.', accept: 'Принять', decline: 'Отклонить',
    n_CLINIC_INVITATION: '{a} приглашает вас в клинику «{c}». После принятия вы сможете добавлять товары в групповую корзину клиники.',
    n_INVITATION_ACCEPTED: '{a} принял(а) приглашение в клинику «{c}».', n_INVITATION_DECLINED: '{a} отклонил(а) приглашение в клинику «{c}».',
    n_REMOVED_FROM_CLINIC: 'Вас удалили из клиники «{c}».', openClinic: 'Открыть клинику',
    inv: { PENDING: 'Ожидает ответа', ACCEPTED: 'Принято', DECLINED: 'Отклонено', CANCELLED: 'Отозвано' },
    already_member: 'Этот пользователь уже в клинике.', already_invited: 'Приглашение уже отправлено и ждёт ответа.',
    cannot_invite_self: 'Нельзя пригласить самого себя.', invitation_not_pending: 'На это приглашение уже нельзя ответить.',
    verifyFirst: 'Перед первым заказом подтвердите номер телефона — это нужно сделать один раз.',
    status: { NEW: 'Новый', CONFIRMED: 'Подтверждён', SHIPPED: 'Отправлен', DELIVERED: 'Доставлен', CANCELLED: 'Отменён' },
    deliveryTo: 'Доставка', city: 'Город', address: 'Адрес', comment: 'Комментарий', country: 'Страна', am: 'Армения', ge: 'Грузия',
    cash: 'Оплата наличными при получении', profile: 'Профиль', save: 'Сохранить', saved: 'Сохранено',
    phoneConfirmed: 'Телефон подтверждён', phoneChange: 'Изменить номер',
  },
  en: {
    title: 'My account', login: 'Sign in', register: 'Sign up', email: 'E-mail', password: 'Password', name: 'Full name',
    phone: 'Phone', signIn: 'Sign in', signUp: 'Create account', typeCustomer: 'Customer', typeOwner: 'Clinic owner',
    typeCustomerHint: 'Personal orders', typeOwnerHint: 'Shared cart for your clinic’s doctors', clinicName: 'Clinic name', clinicAddress: 'Clinic address',
    clinicOptional: 'Clinic (optional): filled into your orders automatically, you can change it before confirming an order.',
    badLogin: 'Wrong login or password', emailTaken: 'This e-mail is already registered. Sign in on the left.',
    phoneTaken: 'This number is already registered. Sign in on the left, no need to sign up again.', min8: 'At least 8 characters',
    required: 'Required', invalid: 'Check this value', logout: 'Sign out', orders: 'My orders', noOrders: 'No orders yet.',
    newClinic: 'New clinic', create: 'Create', owner: 'Owner', doctor: 'Doctor', cart: 'Shared cart',
    cartEmpty: 'The cart is empty. Add products from a product page with “Add to clinic cart”.', toCatalog: 'Open catalog',
    addedBy: 'Added by', total: 'Total', onRequest: 'on request', checkout: 'Place clinic order', onlyOwner: 'Only the clinic owner can place the order.',
    members: 'Clinic doctors', invite: 'Invite a doctor', remove: 'Remove', clinicOrders: 'Clinic orders', placed: 'Order placed',
    orderNo: 'Order number', searchPh: 'Doctor’s e-mail or confirmed phone', find: 'Find',
    searchHint: 'The doctor must be registered on the site. Search by exact e-mail or confirmed phone number.',
    notFound: 'No user found. Ask the doctor to sign up.', sendInvite: 'Invite', isMember: 'Already in the clinic',
    invited: 'Invitation sent', invitations: 'Invitations', cancelInv: 'Withdraw',
    notifications: 'Notifications', noNotes: 'No notifications yet.', accept: 'Accept', decline: 'Decline',
    n_CLINIC_INVITATION: '{a} invites you to the clinic “{c}”. Once you accept, you can add products to the clinic’s shared cart.',
    n_INVITATION_ACCEPTED: '{a} accepted the invitation to “{c}”.', n_INVITATION_DECLINED: '{a} declined the invitation to “{c}”.',
    n_REMOVED_FROM_CLINIC: 'You were removed from the clinic “{c}”.', openClinic: 'Open clinic',
    inv: { PENDING: 'Awaiting answer', ACCEPTED: 'Accepted', DECLINED: 'Declined', CANCELLED: 'Withdrawn' },
    already_member: 'This user is already in the clinic.', already_invited: 'An invitation is already waiting for an answer.',
    cannot_invite_self: 'You can’t invite yourself.', invitation_not_pending: 'This invitation can no longer be answered.',
    verifyFirst: 'Confirm your phone number before the first order. It is needed only once.',
    status: { NEW: 'New', CONFIRMED: 'Confirmed', SHIPPED: 'Shipped', DELIVERED: 'Delivered', CANCELLED: 'Cancelled' },
    deliveryTo: 'Delivery', city: 'City', address: 'Address', comment: 'Comment', country: 'Country', am: 'Armenia', ge: 'Georgia',
    cash: 'Cash on delivery', profile: 'Profile', save: 'Save', saved: 'Saved',
    phoneConfirmed: 'Phone confirmed', phoneChange: 'Change number',
  },
  hy: {
    title: 'Անձնական էջ', login: 'Մուտք', register: 'Գրանցում', email: 'E-mail', password: 'Գաղտնաբառ', name: 'Անուն ազգանուն',
    phone: 'Հեռախոս', signIn: 'Մուտք գործել', signUp: 'Ստեղծել հաշիվ', typeCustomer: 'Գնորդ', typeOwner: 'Կլինիկայի սեփականատեր',
    typeCustomerHint: 'Անձնական պատվերներ', typeOwnerHint: 'Ընդհանուր զամբյուղ կլինիկայի բժիշկների համար', clinicName: 'Կլինիկայի անվանումը', clinicAddress: 'Կլինիկայի հասցեն',
    clinicOptional: 'Կլինիկա (ըստ ցանկության)՝ ինքնաշխատ կլրացվի պատվերում, պատվերը հաստատելուց առաջ կարող եք փոխել։',
    badLogin: 'Սխալ մուտքանուն կամ գաղտնաբառ', emailTaken: 'Այս e-mail-ն արդեն գրանցված է։ Մուտք գործեք ձեր հաշիվ ձախ կողմում։',
    phoneTaken: 'Այս համարն արդեն գրանցված է։ Մուտք գործեք ձեր հաշիվ ձախ կողմում, կրկին գրանցվել պետք չէ։', min8: 'Առնվազն 8 նիշ',
    required: 'Լրացրեք դաշտը', invalid: 'Ստուգեք արժեքը', logout: 'Ելք', orders: 'Իմ պատվերները', noOrders: 'Պատվերներ դեռ չկան։',
    newClinic: 'Նոր կլինիկա', create: 'Ստեղծել', owner: 'Սեփականատեր', doctor: 'Բժիշկ', cart: 'Ընդհանուր զամբյուղ',
    cartEmpty: 'Զամբյուղը դատարկ է։ Ավելացրեք ապրանքներ ապրանքի էջից՝ «Կլինիկայի զամբյուղ» կոճակով։', toCatalog: 'Դիտել կատալոգը',
    addedBy: 'Ավելացրել է', total: 'Ընդամենը', onRequest: 'ըստ հարցման', checkout: 'Ձևակերպել կլինիկայի պատվերը', onlyOwner: 'Պատվերը կարող է ձևակերպել միայն կլինիկայի սեփականատերը։',
    members: 'Կլինիկայի բժիշկները', invite: 'Հրավիրել բժշկի', remove: 'Հեռացնել', clinicOrders: 'Կլինիկայի պատվերները', placed: 'Պատվերը ձևակերպված է',
    orderNo: 'Պատվերի համար', searchPh: 'Բժշկի e-mail-ը կամ հաստատված հեռախոսահամարը', find: 'Գտնել',
    searchHint: 'Բժիշկը պետք է գրանցված լինի կայքում։ Որոնումը՝ ճշգրիտ e-mail-ով կամ հաստատված համարով։',
    notFound: 'Օգտատերը չի գտնվել։ Խնդրեք բժշկին գրանցվել։', sendInvite: 'Հրավիրել', isMember: 'Արդեն կլինիկայում է',
    invited: 'Հրավերն ուղարկված է', invitations: 'Հրավերներ', cancelInv: 'Հետ կանչել',
    notifications: 'Ծանուցումներ', noNotes: 'Ծանուցումներ դեռ չկան։', accept: 'Ընդունել', decline: 'Մերժել',
    n_CLINIC_INVITATION: '{a}-ը հրավիրում է ձեզ «{c}» կլինիկա։ Ընդունելուց հետո կկարողանաք ապրանքներ ավելացնել կլինիկայի ընդհանուր զամբյուղում։',
    n_INVITATION_ACCEPTED: '{a}-ն ընդունեց «{c}» կլինիկայի հրավերը։', n_INVITATION_DECLINED: '{a}-ը մերժեց «{c}» կլինիկայի հրավերը։',
    n_REMOVED_FROM_CLINIC: 'Ձեզ հեռացրել են «{c}» կլինիկայից։', openClinic: 'Բացել կլինիկան',
    inv: { PENDING: 'Սպասում է պատասխանի', ACCEPTED: 'Ընդունված', DECLINED: 'Մերժված', CANCELLED: 'Հետ կանչված' },
    already_member: 'Այս օգտատերն արդեն կլինիկայում է։', already_invited: 'Հրավերն արդեն ուղարկված է և սպասում է պատասխանի։',
    cannot_invite_self: 'Չեք կարող հրավիրել ինքներդ ձեզ։', invitation_not_pending: 'Այս հրավերին այլևս հնարավոր չէ պատասխանել։',
    verifyFirst: 'Առաջին պատվերից առաջ հաստատեք հեռախոսահամարը՝ դա պետք է անել միայն մեկ անգամ։',
    status: { NEW: 'Նոր', CONFIRMED: 'Հաստատված', SHIPPED: 'Ուղարկված', DELIVERED: 'Առաքված', CANCELLED: 'Չեղարկված' },
    deliveryTo: 'Առաքում', city: 'Քաղաք', address: 'Հասցե', comment: 'Մեկնաբանություն', country: 'Երկիր', am: 'Հայաստան', ge: 'Վրաստան',
    cash: 'Կանխիկ վճարում ստանալիս', profile: 'Պրոֆիլ', save: 'Պահպանել', saved: 'Պահպանված է',
    phoneConfirmed: 'Հեռախոսը հաստատված է', phoneChange: 'Փոխել համարը',
  },
  ka: {
    title: 'პირადი კაბინეტი', login: 'შესვლა', register: 'რეგისტრაცია', email: 'E-mail', password: 'პაროლი', name: 'სახელი და გვარი',
    phone: 'ტელეფონი', signIn: 'შესვლა', signUp: 'ანგარიშის შექმნა', typeCustomer: 'მყიდველი', typeOwner: 'კლინიკის მფლობელი',
    typeCustomerHint: 'პირადი შეკვეთები', typeOwnerHint: 'საერთო კალათა კლინიკის ექიმებისთვის', clinicName: 'კლინიკის დასახელება', clinicAddress: 'კლინიკის მისამართი',
    clinicOptional: 'კლინიკა (არასავალდებულო): შეკვეთაში ავტომატურად ჩაჯდება, შეკვეთის დადასტურებამდე შეგიძლიათ შეცვალოთ.',
    badLogin: 'არასწორი ლოგინი ან პაროლი', emailTaken: 'ეს e-mail უკვე რეგისტრირებულია. შედით თქვენს ანგარიშში მარცხნივ.',
    phoneTaken: 'ეს ნომერი უკვე რეგისტრირებულია. შედით თქვენს ანგარიშში მარცხნივ, ხელახლა რეგისტრაცია საჭირო არ არის.', min8: 'მინიმუმ 8 სიმბოლო',
    required: 'შეავსეთ ველი', invalid: 'შეამოწმეთ მნიშვნელობა', logout: 'გასვლა', orders: 'ჩემი შეკვეთები', noOrders: 'შეკვეთები ჯერ არ არის.',
    newClinic: 'ახალი კლინიკა', create: 'შექმნა', owner: 'მფლობელი', doctor: 'ექიმი', cart: 'საერთო კალათა',
    cartEmpty: 'კალათა ცარიელია. დაამატეთ პროდუქტები პროდუქტის გვერდიდან ღილაკით „კლინიკის კალათაში“.', toCatalog: 'კატალოგში გადასვლა',
    addedBy: 'დაამატა', total: 'სულ', onRequest: 'მოთხოვნით', checkout: 'კლინიკის შეკვეთის გაფორმება', onlyOwner: 'შეკვეთის გაფორმება მხოლოდ კლინიკის მფლობელს შეუძლია.',
    members: 'კლინიკის ექიმები', invite: 'ექიმის მოწვევა', remove: 'წაშლა', clinicOrders: 'კლინიკის შეკვეთები', placed: 'შეკვეთა გაფორმებულია',
    orderNo: 'შეკვეთის ნომერი', searchPh: 'ექიმის e-mail ან დადასტურებული ტელეფონი', find: 'ძიება',
    searchHint: 'ექიმი საიტზე რეგისტრირებული უნდა იყოს. ძიება — ზუსტი e-mail-ით ან დადასტურებული ნომრით.',
    notFound: 'მომხმარებელი ვერ მოიძებნა. სთხოვეთ ექიმს დარეგისტრირდეს.', sendInvite: 'მოწვევა', isMember: 'უკვე კლინიკაშია',
    invited: 'მოწვევა გაიგზავნა', invitations: 'მოწვევები', cancelInv: 'გაუქმება',
    notifications: 'შეტყობინებები', noNotes: 'შეტყობინებები ჯერ არ არის.', accept: 'მიღება', decline: 'უარყოფა',
    n_CLINIC_INVITATION: '{a} გიწვევთ კლინიკაში „{c}“. მიღების შემდეგ შეძლებთ პროდუქტების დამატებას კლინიკის საერთო კალათაში.',
    n_INVITATION_ACCEPTED: '{a}-მ მიიღო მოწვევა კლინიკაში „{c}“.', n_INVITATION_DECLINED: '{a}-მ უარყო მოწვევა კლინიკაში „{c}“.',
    n_REMOVED_FROM_CLINIC: 'თქვენ წაგშალეს კლინიკიდან „{c}“.', openClinic: 'კლინიკის გახსნა',
    inv: { PENDING: 'ელოდება პასუხს', ACCEPTED: 'მიღებულია', DECLINED: 'უარყოფილია', CANCELLED: 'გაუქმებულია' },
    already_member: 'ეს მომხმარებელი უკვე კლინიკაშია.', already_invited: 'მოწვევა უკვე გაგზავნილია და პასუხს ელოდება.',
    cannot_invite_self: 'საკუთარი თავის მოწვევა შეუძლებელია.', invitation_not_pending: 'ამ მოწვევაზე პასუხის გაცემა აღარ შეიძლება.',
    verifyFirst: 'პირველ შეკვეთამდე დაადასტურეთ ტელეფონის ნომერი — ეს მხოლოდ ერთხელ არის საჭირო.',
    status: { NEW: 'ახალი', CONFIRMED: 'დადასტურებული', SHIPPED: 'გაგზავნილია', DELIVERED: 'მიწოდებულია', CANCELLED: 'გაუქმებულია' },
    deliveryTo: 'მიწოდება', city: 'ქალაქი', address: 'მისამართი', comment: 'კომენტარი', country: 'ქვეყანა', am: 'სომხეთი', ge: 'საქართველო',
    cash: 'ნაღდი ფულით გადახდა მიღებისას', profile: 'პროფილი', save: 'შენახვა', saved: 'შენახულია',
    phoneConfirmed: 'ტელეფონი დადასტურებულია', phoneChange: 'ნომრის შეცვლა',
  },
};
const tr = (k) => (L[lang] || L.ru)[k] ?? L.ru[k] ?? k;
const price = (n) => formatPrice(n);
const LOCALE = { ru: 'ru-RU', en: 'en-GB', hy: 'hy-AM', ka: 'ka-GE' }[lang] || 'ru-RU';
const date = (s) => new Date(s).toLocaleDateString(LOCALE);
const fieldErr = (code) => ({ min_8: tr('min8'), required: tr('required') }[code] || tr('invalid'));

let me = null;
let flash = '';

async function load() {
  try {
    me = await api(`${API}/account/me`);
  } catch (e) {
    if (!(e instanceof ApiError) || (e.status !== 401 && e.status !== 403)) throw e;
    if (e.status === 403) {   // a session that is not a customer: an admin has no customer area here
      const who = await api(`${API}/auth/me`).catch(() => null);
      if (who?.roles?.includes('ADMIN')) { renderAdminNote(); return; }
    }
    me = null;
  }
  accountHint.set(!!me);
  refreshAccountBadge();
  me ? renderAccount() : renderAuth();
}

/* ---------------- sign in / sign up ---------------- */

/** An admin opened the store's account page: the admin panel and the store are separate, so just point back. */
function renderAdminNote() {
  adminHint(true);
  app.innerHTML = `
  <div class="container page">
    <h1>${tr('title')}</h1>
    <div class="panel"><p>${t('adm.signedIn')}</p>
      <p class="admnote__btns"><a class="btn btn--lime" href="/admin/">${t('adm.panel')}</a>
      <button class="btn btn--ghost-dark" id="admOut">${icon('logout', 18)} ${t('adm.logout')}</button></p></div>
  </div>`;
  $('#admOut').addEventListener('click', async () => { await api(`${API}/auth/logout`, { method: 'POST' }); adminHint(false); location.href = '/'; });
}

function renderAuth() {
  app.innerHTML = `
  <div class="container page">
    <h1>${tr('title')}</h1>
    <div class="auth">
      <form class="panel" id="loginForm" novalidate>
        <h2>${tr('login')}</h2>
        <label class="field"><span>${t('acc.loginPh')}</span><input name="email" autocomplete="username" required></label>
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
        <label class="field" data-field="name"><span>${tr('name')}</span><input name="name" autocomplete="name"><em hidden></em></label>
        <label class="field" data-field="email"><span>${tr('email')}</span><input name="email" type="email" autocomplete="email"><em hidden></em></label>
        <label class="field" data-field="phone"><span>${tr('phone')}</span><input name="phone" autocomplete="tel" placeholder="+374 …"><em hidden></em></label>
        <label class="field" data-field="password"><span>${tr('password')}</span><input name="password" type="password" autocomplete="new-password"><em hidden></em></label>
        <p class="muted">${tr('clinicOptional')}</p>
        <label class="field" data-field="clinic_name"><span>${tr('clinicName')}</span><input name="clinic_name" autocomplete="organization"><em hidden></em></label>
        <label class="field" data-field="clinic_address"><span>${tr('clinicAddress')}</span><input name="clinic_address" autocomplete="street-address"><em hidden></em></label>
        <p class="error" id="regErr" hidden></p>
        <button class="btn btn--lime btn--block">${tr('signUp')}</button>
      </form>
    </div>
  </div>`;

  const reg = $('#regForm');
  reg.querySelectorAll('.seg input').forEach((r) => r.addEventListener('change', () => {
    reg.querySelectorAll('.seg label').forEach((l) => l.classList.toggle('is-active', l.contains(r) && r.checked));
  }));

  $('#loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const f = Object.fromEntries(new FormData(e.target));
    try {
      await api(`${API}/auth/login`, { method: 'POST', json: f });
      accountHint.set(true);
      load();
    } catch (err) {
      $('#loginErr').innerHTML = loginErrorHtml(err, tr('badLogin'));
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
        const code = err.data?.error;
        $('#regErr').textContent = code === 'email_taken' ? tr('emailTaken') : code === 'phone_taken' ? tr('phoneTaken') : t('co.error');
        $('#regErr').hidden = false;
        if (code === 'phone_taken' || code === 'email_taken') {
          // Existing customer: put the number / e-mail into the sign-in form instead of creating a second account.
          const lf = $('#loginForm');
          lf.elements.email.value = code === 'phone_taken' ? f.phone : f.email;
          lf.elements.password.focus();
        }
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
        <h1>${tr('title')}</h1><p class="muted">${esc(me.email)}${me.phone ? ' · ' + esc(me.phone) : ''}
          ${statusBadge()}</p></div>
      <button class="btn btn--ghost-dark" id="logout">${icon('logout', 18)} ${tr('logout')}</button>
    </div>
    ${flash}
    <div class="acc">
      <nav class="acc__nav">
        <a href="#orders">${icon('box', 18)} ${tr('orders')}</a>
        <a href="#notifications">${icon('bell', 18)} ${tr('notifications')}${me.unread_notifications ? `<span class="navcount">${me.unread_notifications}</span>` : ''}</a>
        <a href="#profile">${icon('user', 18)} ${tr('profile')}</a>
        ${me.clinics.map((c) => `<a href="#clinic-${c.id}">${icon('users', 18)} ${esc(c.name)} <small>${c.role === 'OWNER' ? tr('owner') : tr('doctor')}</small></a>`).join('')}
        ${isOwnerType ? `<a href="#new-clinic">${icon('plus', 18)} ${tr('newClinic')}</a>` : ''}
      </nav>
      <section id="view"></section>
    </div>
  </div>`;
  flash = '';
  $('#logout').addEventListener('click', async () => { await api(`${API}/auth/logout`, { method: 'POST' }); accountHint.set(false); location.href = '/'; });
  window.onhashchange = route;
  route();
}

const statusBadge = () => `<a href="#profile" class="ustatus ustatus--${me.status}">${me.status === 'VERIFIED' ? icon('check', 14) : icon('phone', 14)} ${t('st.' + me.status)}</a>`;
/** After the phone is confirmed somewhere on the page, update the header (status badge and phone). */
function verified(u) {
  me = u;
  const head = document.querySelector('.acc__head .muted');
  if (head) head.innerHTML = `${esc(me.email)}${me.phone ? ' · ' + esc(me.phone) : ''} ${statusBadge()}`;
}

function route() {
  const h = location.hash;
  document.querySelectorAll('.acc__nav a').forEach((a) => a.classList.toggle('active', a.getAttribute('href') === (h || '#orders')));
  const m = h.match(/^#clinic-(\d+)$/);
  if (m) return clinicView(Number(m[1]));
  if (h === '#new-clinic') return newClinicView();
  if (h === '#notifications') return notificationsView();
  if (h === '#profile') return profileView();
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
    const c = await api(`${API}/clinics`, { method: 'POST', json: {
      name: e.target.elements.name.value, clinic_name: e.target.elements.clinic_name.value, clinic_address: e.target.elements.clinic_address.value,
    } });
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
  groupClinicName = clinic.name;
  const [invites, orders] = owner
    ? await Promise.all([api(`${API}/clinics/${id}/invitations`), api(`${API}/clinics/${id}/orders`)])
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
    </div>

    ${owner ? `
    <div class="panel">
      <h3>${icon('plus', 20)} ${tr('invite')}</h3>
      <p class="muted">${tr('searchHint')}</p>
      <form id="searchForm" class="usearch">
        <input name="q" placeholder="${tr('searchPh')}" autocomplete="off">
        <button class="btn btn--lime">${icon('search', 18)} ${tr('find')}</button>
      </form>
      <div id="searchOut"></div>
      ${invites.length ? `<h4>${tr('invitations')}</h4>
      <ul class="invlist">${invites.map((i) => `<li><span><b>${esc(i.invitee.name)}</b> <span class="muted">${esc(i.invitee.email)}</span></span>
        <span class="istatus istatus--${i.status}">${tr('inv')[i.status]}</span>
        ${i.status === 'PENDING' ? `<button class="btn btn--ghost-dark btn--sm" data-cancel="${i.id}">${tr('cancelInv')}</button>` : ''}</li>`).join('')}</ul>` : ''}
    </div>` : ''}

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
  view.querySelectorAll('[data-cancel]').forEach((b) => b.addEventListener('click', async () => {
    await api(`${API}/clinics/${id}/invitations/${b.dataset.cancel}`, { method: 'DELETE' }).catch(() => {});
    clinicView(id);
  }));
  $('#searchForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const out = $('#searchOut');
    const found = await api(`${API}/clinics/${id}/user-search?q=${encodeURIComponent(e.target.elements.q.value)}`);
    if (!found.length) { out.innerHTML = `<p class="notice">${tr('notFound')}</p>`; return; }
    out.innerHTML = `<ul class="uresults">${found.map((u) => `<li><span><b>${esc(u.name)}</b> <span class="muted">${esc(u.email)}</span></span>
      ${u.member ? `<span class="istatus istatus--ACCEPTED">${tr('isMember')}</span>`
        : u.invitation_status === 'PENDING' ? `<span class="istatus istatus--PENDING">${tr('inv').PENDING}</span>`
        : `<button class="btn btn--lime btn--sm" data-invite="${u.id}">${icon('plus', 16)} ${tr('sendInvite')}</button>`}</li>`).join('')}</ul>`;
    out.querySelectorAll('[data-invite]').forEach((b) => b.addEventListener('click', async () => {
      try {
        await api(`${API}/clinics/${id}/invitations`, { method: 'POST', json: { user_id: Number(b.dataset.invite) } });
        await clinicView(id);
        $('#view').insertAdjacentHTML('afterbegin', `<p class="notice notice--ok">${icon('check', 18)} ${tr('invited')}</p>`);
      } catch (err) {
        out.insertAdjacentHTML('beforeend', `<p class="error">${tr(err.data?.error || 'invalid')}</p>`);
      }
    }));
  });
  if (owner && me.status !== 'VERIFIED' && $('#groupVerify')) {
    mountPhoneVerify($('#groupVerify'), { phone: me.phone || '', onVerified: verified });
  }
  $('#groupCheckout')?.addEventListener('submit', (e) => submitCheckout(e, id));
}

let groupClinicName = '';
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
    <div class="row2">
      <label class="field" data-field="clinic"><span>${t('co.clinic')}</span><input name="clinic" value="${esc(groupClinicName)}"><em hidden></em></label>
      <label class="field" data-field="address"><span>${t('co.address')}</span><input name="address" value="${esc(me.clinic_address || '')}"><em hidden></em></label>
    </div>
    <p class="muted">${t('co.clinicHint')}</p>
    <label class="field"><span>${tr('comment')}</span><textarea name="comment" rows="2"></textarea></label>
    <p class="muted">${icon('cash', 18)} ${tr('cash')}</p>
    ${me.status !== 'VERIFIED' ? `<p class="muted">${tr('verifyFirst')}</p><div id="groupVerify"></div>` : ''}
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
    if (err.data?.error === 'phone_verification_required') {
      // Shown when the phone wasn't confirmed yet: confirm right here, then the order is sent again automatically.
      let box = $('#groupVerify');
      if (!box) { $('#groupErr').insertAdjacentHTML('beforebegin', '<div id="groupVerify"></div>'); box = $('#groupVerify'); }
      mountPhoneVerify(box, { phone: f.phone || me.phone || '', onVerified: (u) => { verified(u); form.requestSubmit(); } });
    } else if (msg) {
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

/* ---------------- notifications & invitations ---------------- */

const noteText = (n) => (tr(`n_${n.type}`) || '').replace('{a}', esc(n.actor_name || '')).replace('{c}', esc(n.clinic_name || ''));
const noteIcon = { CLINIC_INVITATION: 'users', INVITATION_ACCEPTED: 'check', INVITATION_DECLINED: 'close', REMOVED_FROM_CLINIC: 'logout' };

async function notificationsView() {
  const view = $('#view');
  const { items } = await api(`${API}/account/notifications`);
  view.innerHTML = `<h2>${tr('notifications')}</h2>
    ${items.length ? `<ul class="notes">${items.map((n) => {
      const inv = n.invitation;
      const pending = n.type === 'CLINIC_INVITATION' && inv?.status === 'PENDING';
      return `<li class="note ${n.read ? '' : 'is-unread'}">${icon(noteIcon[n.type] || 'bell', 22)}
        <div class="note__body"><span>${noteText(n)}</span>
          <small>${new Date(n.created_at).toLocaleString(LOCALE)}</small>
          ${n.type === 'CLINIC_INVITATION' && inv ? `<span class="istatus istatus--${inv.status}">${tr('inv')[inv.status]}</span>` : ''}
          ${pending ? `<div class="note__actions">
            <button class="btn btn--lime btn--sm" data-accept="${inv.id}">${icon('check', 16)} ${tr('accept')}</button>
            <button class="btn btn--ghost-dark btn--sm" data-decline="${inv.id}">${tr('decline')}</button></div>` : ''}
          ${n.type === 'CLINIC_INVITATION' && inv?.status === 'ACCEPTED' && me.clinics.some((c) => c.id === inv.clinic_id)
            ? `<div class="note__actions"><a class="btn btn--ghost-dark btn--sm" href="#clinic-${inv.clinic_id}">${tr('openClinic')}</a></div>` : ''}
          <p class="error" hidden></p>
        </div></li>`;
    }).join('')}</ul>` : `<p class="muted">${tr('noNotes')}</p>`}`;

  const answer = async (b, verb) => {
    try {
      const inv = await api(`${API}/account/invitations/${b.dataset[verb]}/${verb}`, { method: 'POST' });
      me = await api(`${API}/account/me`);
      if (verb === 'accept') { location.hash = `#clinic-${inv.clinic.id}`; renderAccount(); return; }
      renderAccount();
    } catch (err) {
      const e = b.closest('.note__body').querySelector('.error');
      e.textContent = tr(err.data?.error || 'invalid');
      e.hidden = false;
    }
  };
  view.querySelectorAll('[data-accept]').forEach((b) => b.addEventListener('click', () => answer(b, 'accept')));
  view.querySelectorAll('[data-decline]').forEach((b) => b.addEventListener('click', () => answer(b, 'decline')));
  if (items.some((n) => !n.read)) {
    await api(`${API}/account/notifications/read-all`, { method: 'POST' });
    me.unread_notifications = 0;
    document.querySelector('.acc__nav .navcount')?.remove();
    refreshAccountBadge();
  }
}

/* ---------------- profile & phone ---------------- */

function profileView() {
  const view = $('#view');
  view.innerHTML = `<h2>${tr('profile')}</h2>
    <form class="panel" id="profileForm">
      <label class="field"><span>${tr('name')}</span><input name="name" value="${esc(me.name)}"></label>
      <label class="field"><span>${tr('email')}</span><input value="${esc(me.email)}" disabled></label>
      <p class="muted">${tr('clinicOptional')}</p>
      <label class="field"><span>${tr('clinicName')}</span><input name="clinic_name" value="${esc(me.clinic_name || '')}" autocomplete="organization"></label>
      <label class="field"><span>${tr('clinicAddress')}</span><input name="clinic_address" value="${esc(me.clinic_address || '')}" autocomplete="street-address"></label>
      <button class="btn btn--lime">${tr('save')}</button> <span class="muted" id="profileOk" hidden>${tr('saved')}</span>
    </form>
    <div class="panel" id="phonePanel"></div>`;
  $('#profileForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    me = await api(`${API}/account/me`, { method: 'PATCH', json: {
      name: e.target.elements.name.value, clinic_name: e.target.elements.clinic_name.value, clinic_address: e.target.elements.clinic_address.value,
    } });
    $('#profileOk').hidden = false;
  });
  const panel = $('#phonePanel');
  const showVerify = () => mountPhoneVerify(panel, { phone: me.phone || '', onVerified: (u) => { me = u; renderAccount(); } });
  if (me.status === 'VERIFIED') {
    panel.innerHTML = `<p><span class="ustatus ustatus--VERIFIED">${icon('check', 14)} ${tr('phoneConfirmed')}</span> <b>${esc(me.phone)}</b></p>
      <button class="btn btn--ghost-dark btn--sm" id="changePhone">${tr('phoneChange')}</button>`;
    $('#changePhone').addEventListener('click', () => { mountPhoneVerify(panel, { phone: '', onVerified: (u) => { me = u; renderAccount(); } }); });
  } else {
    showVerify();
  }
}

load();
