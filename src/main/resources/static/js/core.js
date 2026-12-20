// Shared code for all storefront pages: translations, icons, API, cart, header and footer.

const ru = {
  'nav.catalog': 'Каталог', 'nav.brands': 'Бренды', 'nav.delivery': 'Доставка', 'nav.about': 'О нас', 'nav.contacts': 'Контакты',
  'nav.track': 'Статус заказа', 'nav.cart': 'Корзина', 'search.placeholder': 'Поиск: композит, AH Plus, Kerr…',
  'top.note': 'Бесплатная доставка по Армении и Грузии · Только оригинал',
  'hero.kicker': 'Стоматологические материалы',
  'hero.title1': 'Оригинальные', 'hero.title2': 'материалы', 'hero.title3': 'для вашей клиники',
  'hero.text': 'Композиты, адгезивы, эндодонтия и отбеливание от мировых брендов. Заказывайте онлайн — доставим бесплатно по Армении и Грузии.',
  'hero.cta': 'Перейти в каталог', 'hero.cta2': 'Написать в Direct',
  'stats.clients': 'довольных клиентов', 'stats.original': 'оригинальная продукция', 'stats.delivery': 'доставка по AM и GE',
  'home.categories': 'Категории', 'home.featured': 'Хиты продаж', 'home.featuredText': 'То, что чаще всего заказывают стоматологи',
  'home.all': 'Смотреть все', 'home.brands': 'Бренды, которым доверяют', 'home.why': 'Почему Stommarket24',
  'why.1.t': 'Только оригинал', 'why.1.d': 'Работаем напрямую с проверенными поставщиками. Заводская упаковка и пломбы.',
  'why.2.t': 'Свежие сроки годности', 'why.2.d': 'Срок годности сообщим до отправки — по запросу пришлём фото партии.',
  'why.3.t': 'Бесплатная доставка', 'why.3.d': 'Доставим бесплатно по Армении и Грузии. Оплата наличными при получении.',
  'why.4.t': 'Консультация', 'why.4.d': 'Поможем подобрать материал под вашу задачу и бюджет.',
  'how.title': 'Как сделать заказ', 'how.1': 'Выберите товары в каталоге', 'how.2': 'Оформите заказ — без регистрации',
  'how.3': 'Мы подтвердим цену и срок по телефону', 'how.4': 'Получите заказ и оплатите наличными',
  'insta.title': 'Мы в Instagram', 'insta.text': 'Новинки, обзоры материалов и акции — первыми в @stommarket24_',
  'insta.cta': 'Подписаться',
  'callback.title': 'Нужна помощь с выбором?', 'callback.text': 'Оставьте имя и телефон — менеджер перезвонит, ответит на вопросы и поможет оформить заказ.',
  'callback.name': 'Ваше имя', 'callback.phone': 'Телефон', 'callback.send': 'Перезвоните мне', 'callback.ok': 'Спасибо! Мы скоро свяжемся с вами.',
  'catalog.title': 'Каталог', 'catalog.all': 'Все товары', 'catalog.brands': 'Бренды', 'catalog.sort': 'Сортировка',
  'sort.popular': 'Популярные', 'sort.new': 'Новинки', 'sort.price_asc': 'Сначала дешевле', 'sort.price_desc': 'Сначала дороже', 'sort.name': 'По названию',
  'catalog.empty': 'Ничего не найдено. Напишите нам — найдём под заказ.', 'catalog.found': 'Найдено',
  'catalog.reset': 'Сбросить', 'catalog.filters': 'Фильтры', 'catalog.soon': 'Скоро',
  'catalog.loading': 'Загружаем товары…', 'catalog.retry': 'Повторить', 'catalog.emptySearch': 'По запросу «{q}» ничего не нашлось. Попробуйте другое слово или сбросьте фильтры.',
  'catalog.errServer': 'Сервер временно недоступен', 'catalog.errServerText': 'Товары на месте — мы просто не смогли их загрузить. Попробуйте ещё раз через минуту или позвоните нам.',
  'catalog.errOffline': 'Нет подключения к интернету', 'catalog.errOfflineText': 'Проверьте Wi‑Fi или мобильный интернет. Каталог загрузится сам, как только связь появится.',
  'p.priceRequest': 'Цена по запросу', 'p.add': 'В корзину', 'p.added': 'Добавлено', 'p.inStock': 'В наличии', 'p.onOrder': 'Под заказ',
  'p.out': 'Нет в наличии', 'p.new': 'Новинка', 'p.hit': 'Хит', 'p.brand': 'Бренд', 'p.category': 'Категория', 'p.specs': 'Характеристики',
  'p.description': 'Описание', 'p.related': 'Похожие товары', 'p.instagram': 'Смотреть в Instagram', 'p.qty': 'Количество',
  'p.original': 'Оригинальная продукция', 'p.freeDelivery': 'Бесплатная доставка по AM и GE', 'p.cash': 'Оплата наличными при получении',
  'p.notFound': 'Товар не найден',
  'cart.title': 'Корзина', 'cart.empty': 'Корзина пуста', 'cart.emptyText': 'Добавьте товары из каталога.',
  'cart.total': 'Итого', 'cart.checkout': 'Оформить заказ', 'cart.continue': 'Продолжить покупки', 'cart.remove': 'Удалить',
  'cart.priceNote': 'Цену товаров «по запросу» менеджер подтвердит по телефону.', 'cart.delivery': 'Доставка', 'cart.free': 'Бесплатно',
  'co.title': 'Оформление заказа', 'co.contact': 'Контактные данные', 'co.deliveryT': 'Доставка', 'co.paymentT': 'Оплата',
  'co.name': 'Имя и фамилия', 'co.phone': 'Телефон', 'co.email': 'Email (необязательно)', 'co.clinic': 'Название клиники',
  'co.country': 'Страна', 'co.city': 'Город', 'co.address': 'Адрес клиники', 'co.comment': 'Комментарий к заказу',
  'co.AM': 'Армения', 'co.GE': 'Грузия', 'co.cash': 'Наличными при получении', 'co.cashText': 'Оплатите курьеру после проверки заказа.',
  'co.onlineSoon': 'Онлайн-оплата картой — скоро', 'co.submit': 'Подтвердить заказ', 'co.sending': 'Отправляем…',
  'co.required': 'Заполните поле', 'co.invalidPhone': 'Проверьте номер телефона', 'co.error': 'Не удалось оформить заказ. Попробуйте ещё раз.',
  'co.summary': 'Ваш заказ',
  'done.title': 'Спасибо за заказ!', 'done.text': 'Номер вашего заказа', 'done.next': 'Мы свяжемся с вами в ближайшее время, чтобы подтвердить заказ и время доставки.',
  'done.home': 'На главную', 'done.track': 'Проверить статус',
  'track.title': 'Статус заказа', 'track.number': 'Номер заказа', 'track.phone': 'Телефон, указанный при заказе', 'track.check': 'Проверить',
  'track.notFound': 'Заказ не найден. Проверьте номер и телефон.',
  'status.new': 'Новый', 'status.confirmed': 'Подтверждён', 'status.shipped': 'В пути', 'status.delivered': 'Доставлен', 'status.cancelled': 'Отменён',
  'footer.about': 'Оригинальные стоматологические материалы для клиник и врачей. Армения и Грузия.',
  'footer.shop': 'Магазин', 'footer.help': 'Покупателям', 'footer.follow': 'Соцсети', 'footer.rights': 'Все права защищены.',
  'delivery.title': 'Доставка и оплата',
  'delivery.text': 'Доставляем бесплатно по Армении и Грузии. После оформления менеджер позвонит, подтвердит наличие, цену и удобное время. Оплата — наличными курьеру при получении. Онлайн-оплата картой появится в ближайшее время.',
  'notFound': 'Страница не найдена',
  'soon.badge': 'Скоро открытие',
  'soon.text': 'Сайт работает в тестовом режиме — полноценный запуск совсем скоро. Заказы уже принимаем: менеджер подтвердит наличие и цену по телефону.',
  'soon.close': 'Скрыть',
};

const en = {
  ...ru,
  'nav.catalog': 'Catalog', 'nav.brands': 'Brands', 'nav.delivery': 'Delivery', 'nav.about': 'About', 'nav.contacts': 'Contacts',
  'nav.track': 'Order status', 'nav.cart': 'Cart', 'search.placeholder': 'Search: composite, AH Plus, Kerr…',
  'top.note': 'Free delivery in Armenia and Georgia · 100% original',
  'hero.kicker': 'Dental materials', 'hero.title1': 'Original', 'hero.title2': 'materials', 'hero.title3': 'for your clinic',
  'hero.text': 'Composites, adhesives, endodontics and whitening from leading global brands. Order online with free delivery across Armenia and Georgia.',
  'hero.cta': 'Browse catalog', 'hero.cta2': 'Message us on Instagram',
  'stats.clients': 'happy clients', 'stats.original': 'original products', 'stats.delivery': 'delivery in AM & GE',
  'home.categories': 'Categories', 'home.featured': 'Best sellers', 'home.featuredText': 'What dentists order most',
  'home.all': 'View all', 'home.brands': 'Trusted brands', 'home.why': 'Why Stommarket24',
  'why.1.t': '100% original', 'why.1.d': 'We work directly with verified suppliers. Factory packaging and seals.',
  'why.2.t': 'Fresh expiry dates', 'why.2.d': 'We confirm the expiry date before shipping and can send batch photos.',
  'why.3.t': 'Free delivery', 'why.3.d': 'Free delivery across Armenia and Georgia. Pay cash on delivery.',
  'why.4.t': 'Expert advice', 'why.4.d': 'We help you pick the right material for your case and budget.',
  'how.title': 'How to order', 'how.1': 'Choose products in the catalog', 'how.2': 'Check out — no registration',
  'how.3': 'We confirm price and timing by phone', 'how.4': 'Receive your order and pay in cash',
  'insta.title': 'Follow us on Instagram', 'insta.text': 'New arrivals, material reviews and offers at @stommarket24_', 'insta.cta': 'Follow',
  'callback.title': 'Need help choosing?', 'callback.text': 'Leave your name and phone number, and our manager will call you back, answer your questions and help you place an order.',
  'callback.name': 'Your name', 'callback.phone': 'Phone', 'callback.send': 'Call me back', 'callback.ok': "Thank you! We'll be in touch soon.",
  'catalog.title': 'Catalog', 'catalog.all': 'All products', 'catalog.brands': 'Brands', 'catalog.sort': 'Sort',
  'sort.popular': 'Popular', 'sort.new': 'Newest', 'sort.price_asc': 'Price: low to high', 'sort.price_desc': 'Price: high to low', 'sort.name': 'Name',
  'catalog.empty': "Nothing found. Message us and we'll source it.", 'catalog.found': 'Found', 'catalog.reset': 'Reset',
  'catalog.filters': 'Filters', 'catalog.soon': 'Soon',
  'catalog.loading': 'Loading products…', 'catalog.retry': 'Try again', 'catalog.emptySearch': 'Nothing found for “{q}”. Try another word or reset the filters.',
  'catalog.errServer': 'The server is temporarily unavailable', 'catalog.errServerText': "Our products are still here, we just couldn't load them. Please try again in a minute or give us a call.",
  'catalog.errOffline': 'No internet connection', 'catalog.errOfflineText': 'Check your Wi‑Fi or mobile data. The catalog will load by itself once you are back online.',
  'p.priceRequest': 'Price on request', 'p.add': 'Add to cart', 'p.added': 'Added', 'p.inStock': 'In stock', 'p.onOrder': 'On order',
  'p.out': 'Out of stock', 'p.new': 'New', 'p.hit': 'Hit', 'p.brand': 'Brand', 'p.category': 'Category', 'p.specs': 'Specifications',
  'p.description': 'Description', 'p.related': 'Related products', 'p.instagram': 'View on Instagram', 'p.qty': 'Quantity',
  'p.original': 'Original product', 'p.freeDelivery': 'Free delivery in AM & GE', 'p.cash': 'Cash on delivery', 'p.notFound': 'Product not found',
  'cart.title': 'Cart', 'cart.empty': 'Your cart is empty', 'cart.emptyText': 'Add products from the catalog.',
  'cart.total': 'Total', 'cart.checkout': 'Checkout', 'cart.continue': 'Continue shopping', 'cart.remove': 'Remove',
  'cart.priceNote': 'Our manager will confirm "on request" prices by phone.', 'cart.delivery': 'Delivery', 'cart.free': 'Free',
  'co.title': 'Checkout', 'co.contact': 'Contact details', 'co.deliveryT': 'Delivery', 'co.paymentT': 'Payment',
  'co.name': 'Full name', 'co.phone': 'Phone', 'co.email': 'Email (optional)', 'co.clinic': 'Clinic name',
  'co.country': 'Country', 'co.city': 'City', 'co.address': 'Clinic address', 'co.comment': 'Order comment',
  'co.AM': 'Armenia', 'co.GE': 'Georgia', 'co.cash': 'Cash on delivery', 'co.cashText': 'Pay the courier after checking your order.',
  'co.onlineSoon': 'Online card payment — coming soon', 'co.submit': 'Place order', 'co.sending': 'Sending…',
  'co.required': 'Required', 'co.invalidPhone': 'Check the phone number', 'co.error': 'Could not place the order. Please try again.',
  'co.summary': 'Your order',
  'done.title': 'Thank you for your order!', 'done.text': 'Your order number', 'done.next': "We'll contact you shortly to confirm the order and delivery time.",
  'done.home': 'Home', 'done.track': 'Check status',
  'track.title': 'Order status', 'track.number': 'Order number', 'track.phone': 'Phone used for the order', 'track.check': 'Check',
  'track.notFound': 'Order not found. Check the number and phone.',
  'status.new': 'New', 'status.confirmed': 'Confirmed', 'status.shipped': 'On the way', 'status.delivered': 'Delivered', 'status.cancelled': 'Cancelled',
  'footer.about': 'Original dental materials for clinics and dentists. Armenia and Georgia.',
  'footer.shop': 'Shop', 'footer.help': 'Customers', 'footer.follow': 'Social', 'footer.rights': 'All rights reserved.',
  'delivery.title': 'Delivery & payment',
  'delivery.text': 'Free delivery across Armenia and Georgia. After you order, our manager will call to confirm availability, price and a convenient time. Pay the courier in cash on delivery. Online card payment is coming soon.',
  'notFound': 'Page not found',
  'soon.badge': 'Coming soon',
  'soon.text': 'The site is in test mode — the full launch is coming very soon. We already accept orders: our manager will confirm availability and price by phone.',
  'soon.close': 'Hide',
};

const hy = {
  ...en,
  'nav.catalog': 'Կատալոգ', 'nav.brands': 'Բրենդներ', 'nav.delivery': 'Առաքում', 'nav.about': 'Մեր մասին', 'nav.contacts': 'Կապ',
  'nav.track': 'Պատվերի կարգավիճակ', 'nav.cart': 'Զամբյուղ', 'search.placeholder': 'Որոնում՝ կոմպոզիտ, AH Plus, Kerr…',
  'top.note': 'Անվճար առաքում Հայաստանում և Վրաստանում · Միայն օրիգինալ',
  'hero.kicker': 'Ստոմատոլոգիական նյութեր', 'hero.title1': 'Օրիգինալ', 'hero.title2': 'նյութեր', 'hero.title3': 'ձեր կլինիկայի համար',
  'hero.text': 'Կոմպոզիտներ, ադհեզիվներ, էնդոդոնտիա և սպիտակեցում համաշխարհային բրենդներից։ Պատվիրեք առցանց՝ անվճար առաքմամբ Հայաստանում և Վրաստանում։',
  'hero.cta': 'Դիտել կատալոգը', 'hero.cta2': 'Գրել Direct',
  'stats.clients': 'գոհ հաճախորդ', 'stats.original': 'օրիգինալ արտադրանք', 'stats.delivery': 'առաքում AM և GE',
  'home.categories': 'Կատեգորիաներ', 'home.featured': 'Վաճառքի հիթեր', 'home.featuredText': 'Ինչ են ամենաշատը պատվիրում ատամնաբույժները',
  'home.all': 'Տեսնել բոլորը', 'home.brands': 'Վստահելի բրենդներ', 'home.why': 'Ինչու Stommarket24',
  'why.1.t': 'Միայն օրիգինալ', 'why.1.d': 'Աշխատում ենք ստուգված մատակարարների հետ։ Գործարանային փաթեթավորում։',
  'why.2.t': 'Թարմ պիտանելիության ժամկետ', 'why.2.d': 'Ժամկետը կհայտնենք մինչ առաքումը։',
  'why.3.t': 'Անվճար առաքում', 'why.3.d': 'Անվճար առաքում Հայաստանում և Վրաստանում։ Վճարում կանխիկ՝ ստանալիս։',
  'why.4.t': 'Խորհրդատվություն', 'why.4.d': 'Կօգնենք ընտրել ճիշտ նյութը։',
  'how.title': 'Ինչպես պատվիրել', 'how.1': 'Ընտրեք ապրանքները', 'how.2': 'Ձևակերպեք պատվերը՝ առանց գրանցման',
  'how.3': 'Կհաստատենք գինը հեռախոսով', 'how.4': 'Ստացեք և վճարեք կանխիկ',
  'insta.title': 'Մենք Instagram-ում', 'insta.text': 'Նորույթներ և ակցիաներ՝ @stommarket24_', 'insta.cta': 'Հետևել',
  'callback.title': 'Օգնությո՞ւն է պետք ընտրության հարցում', 'callback.text': 'Թողեք ձեր անունը և հեռախոսահամարը՝ մենեջերը հետ կզանգի, կպատասխանի ձեր հարցերին և կօգնի ձևակերպել պատվերը։',
  'callback.name': 'Ձեր անունը', 'callback.phone': 'Հեռախոս', 'callback.send': 'Զանգահարեք ինձ', 'callback.ok': 'Շնորհակալություն։ Շուտով կկապվենք։',
  'catalog.title': 'Կատալոգ', 'catalog.all': 'Բոլոր ապրանքները', 'catalog.brands': 'Բրենդներ', 'catalog.sort': 'Դասավորել',
  'sort.popular': 'Հանրաճանաչ', 'sort.new': 'Նորույթներ', 'sort.price_asc': 'Գինը՝ աճման կարգով', 'sort.price_desc': 'Գինը՝ նվազման կարգով', 'sort.name': 'Անվանում',
  'catalog.empty': 'Ոչինչ չի գտնվել։', 'catalog.found': 'Գտնվել է', 'catalog.reset': 'Զրոյացնել', 'catalog.filters': 'Ֆիլտրեր', 'catalog.soon': 'Շուտով',
  'catalog.loading': 'Ապրանքները բեռնվում են…', 'catalog.retry': 'Կրկնել', 'catalog.emptySearch': '«{q}» հարցմամբ ոչինչ չի գտնվել։ Փորձեք այլ բառ կամ զրոյացրեք ֆիլտրերը։',
  'catalog.errServer': 'Սերվերը ժամանակավորապես անհասանելի է', 'catalog.errServerText': 'Ապրանքները տեղում են, պարզապես չհաջողվեց բեռնել։ Փորձեք մեկ րոպեից կամ զանգահարեք մեզ։',
  'catalog.errOffline': 'Ինտերնետ կապ չկա', 'catalog.errOfflineText': 'Ստուգեք Wi‑Fi-ը կամ բջջային ինտերնետը։ Կատալոգը կբեռնվի ինքնաբերաբար, երբ կապը վերականգնվի։',
  'p.priceRequest': 'Գինը՝ ըստ հարցման', 'p.add': 'Զամբյուղ', 'p.added': 'Ավելացված է', 'p.inStock': 'Առկա է', 'p.onOrder': 'Պատվերով',
  'p.out': 'Առկա չէ', 'p.new': 'Նոր', 'p.hit': 'Հիթ', 'p.brand': 'Բրենդ', 'p.category': 'Կատեգորիա', 'p.specs': 'Բնութագրեր',
  'p.description': 'Նկարագրություն', 'p.related': 'Նմանատիպ ապրանքներ', 'p.instagram': 'Դիտել Instagram-ում', 'p.qty': 'Քանակ',
  'p.original': 'Օրիգինալ արտադրանք', 'p.freeDelivery': 'Անվճար առաքում AM և GE', 'p.cash': 'Կանխիկ վճարում ստանալիս', 'p.notFound': 'Ապրանքը չի գտնվել',
  'cart.title': 'Զամբյուղ', 'cart.empty': 'Զամբյուղը դատարկ է', 'cart.emptyText': 'Ավելացրեք ապրանքներ կատալոգից։',
  'cart.total': 'Ընդամենը', 'cart.checkout': 'Ձևակերպել պատվերը', 'cart.continue': 'Շարունակել գնումները', 'cart.remove': 'Հեռացնել',
  'cart.priceNote': '«Ըստ հարցման» գները մենեջերը կհաստատի հեռախոսով։', 'cart.delivery': 'Առաքում', 'cart.free': 'Անվճար',
  'co.title': 'Պատվերի ձևակերպում', 'co.contact': 'Կոնտակտային տվյալներ', 'co.deliveryT': 'Առաքում', 'co.paymentT': 'Վճարում',
  'co.name': 'Անուն ազգանուն', 'co.phone': 'Հեռախոս', 'co.email': 'Email (ըստ ցանկության)', 'co.clinic': 'Կլինիկայի անվանումը',
  'co.country': 'Երկիր', 'co.city': 'Քաղաք', 'co.address': 'Կլինիկայի հասցեն', 'co.comment': 'Մեկնաբանություն',
  'co.AM': 'Հայաստան', 'co.GE': 'Վրաստան', 'co.cash': 'Կանխիկ՝ ստանալիս', 'co.cashText': 'Վճարեք առաքիչին պատվերը ստուգելուց հետո։',
  'co.onlineSoon': 'Առցանց վճարում քարտով՝ շուտով', 'co.submit': 'Հաստատել պատվերը', 'co.sending': 'Ուղարկվում է…',
  'co.required': 'Լրացրեք դաշտը', 'co.invalidPhone': 'Ստուգեք հեռախոսահամարը', 'co.error': 'Չհաջողվեց ձևակերպել պատվերը։', 'co.summary': 'Ձեր պատվերը',
  'done.title': 'Շնորհակալություն պատվերի համար', 'done.text': 'Ձեր պատվերի համարը', 'done.next': 'Շուտով կկապվենք ձեզ հետ՝ պատվերը հաստատելու համար։',
  'done.home': 'Գլխավոր', 'done.track': 'Ստուգել կարգավիճակը',
  'track.title': 'Պատվերի կարգավիճակ', 'track.number': 'Պատվերի համար', 'track.phone': 'Հեռախոսահամար', 'track.check': 'Ստուգել',
  'track.notFound': 'Պատվերը չի գտնվել։',
  'status.new': 'Նոր', 'status.confirmed': 'Հաստատված', 'status.shipped': 'Ճանապարհին', 'status.delivered': 'Առաքված', 'status.cancelled': 'Չեղարկված',
  'footer.about': 'Օրիգինալ ստոմատոլոգիական նյութեր կլինիկաների և բժիշկների համար։ Հայաստան և Վրաստան։',
  'footer.shop': 'Խանութ', 'footer.help': 'Գնորդներին', 'footer.follow': 'Սոցցանցեր', 'footer.rights': 'Բոլոր իրավունքները պաշտպանված են։',
  'delivery.title': 'Առաքում և վճարում',
  'delivery.text': 'Անվճար առաքում Հայաստանում և Վրաստանում։ Պատվերից հետո մենեջերը կզանգահարի՝ հաստատելու գինը և ժամը։ Վճարումը՝ կանխիկ առաքիչին։ Առցանց վճարումը շուտով։',
  'notFound': 'Էջը չի գտնվել',
  'soon.badge': 'Շուտով բացում',
  'soon.text': 'Կայքն աշխատում է փորձնական ռեժիմով՝ լիարժեք մեկնարկը շատ շուտով։ Պատվերներ արդեն ընդունում ենք՝ մենեջերը կհաստատի առկայությունը և գինը հեռախոսով։',
  'soon.close': 'Թաքցնել',
};


const PATHS = {
  tooth: 'M12 3c-1.6-1.2-3.6-1.4-5.2-.6C4.4 3.6 4 6.8 4.8 9.6c.8 2.4 1.2 4.8 1.6 6.8.4 1.2 1.6 1.6 2 .4l1.2-3.6c.4-1.2 2-1.2 2.4 0l1.2 3.6c.4 1.2 1.6.8 2-.4.4-2 .8-4.4 1.6-6.8.8-2.8.4-6-2-7.2C13.2 1.6 11.2 1.8 12 3z',
  root: 'M12 2c-3 0-6 2-6 6 0 2 1 3 1 5l1 7c.2 1.2 1.8 1.2 2 0l1-5 1 5c.2 1.2 1.8 1.2 2 0l1-7c0-2 1-3 1-5 0-4-3-6-6-6zM12 8v6',
  palette: 'M12 3a9 9 0 100 18c1 0 1.5-.8 1.5-1.5 0-.4-.2-.8-.4-1.1-.3-.3-.4-.7-.4-1.1 0-.8.7-1.5 1.5-1.5H16a5 5 0 005-5c0-4.4-4-7.8-9-7.8zM7.5 12a1 1 0 110-2 1 1 0 010 2zm3-4a1 1 0 110-2 1 1 0 010 2zm5 0a1 1 0 110-2 1 1 0 010 2z',
  drop: 'M12 3s-6 6.5-6 11a6 6 0 0012 0c0-4.5-6-11-6-11z',
  sparkle: 'M12 3l1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8zM19 15l.8 2.2L22 18l-2.2.8L19 21l-.8-2.2L16 18l2.2-.8z',
  layers: 'M12 3l9 5-9 5-9-5 9-5zM3 13l9 5 9-5M3 17l9 5 9-5',
  flask: 'M9 3h6M10 3v6l-5 9a2 2 0 002 3h10a2 2 0 002-3l-5-9V3M7.5 15h9',
  gauge: 'M12 14l4-4M3.5 17a9 9 0 1117 0',
  tool: 'M4 20l7-7M14 4l6 6-4 4-6-6zM9 9l6 6',
  brace: 'M3 9h18M3 15h18M7 6v12M12 6v12M17 6v12',
  camera: 'M4 7h3l2-3h6l2 3h3v12H4zM12 17a4 4 0 100-8 4 4 0 000 8z',
  shield: 'M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6z',
  book: 'M4 4h6a3 3 0 013 3v13a2 2 0 00-2-2H4zM20 4h-6a3 3 0 00-3 3v13a2 2 0 012-2h7z',
  cart: 'M3 4h2l2.4 11.2a2 2 0 002 1.6h7.8a2 2 0 002-1.6L21 8H6M9 21h.01M18 21h.01',
  search: 'M11 19a8 8 0 100-16 8 8 0 000 16zM21 21l-4.3-4.3',
  check: 'M5 12l5 5L20 7',
  bell: 'M6 8a6 6 0 1112 0c0 7 3 9 3 9H3s3-2 3-9M10.3 21a1.94 1.94 0 003.4 0',
  phone: 'M5 4h4l2 5-2.5 1.5a11 11 0 005 5L15 13l5 2v4a2 2 0 01-2 2A16 16 0 013 6a2 2 0 012-2',
  truck: 'M3 6h11v10H3zM14 10h4l3 3v3h-7M7 19a2 2 0 100-4 2 2 0 000 4zM17 19a2 2 0 100-4 2 2 0 000 4z',
  cash: 'M3 7h18v10H3zM12 15a3 3 0 100-6 3 3 0 000 6zM6 10v4M18 10v4',
  chat: 'M21 12a8 8 0 01-11.6 7.1L4 20l1-4.4A8 8 0 1121 12z',
  instagram: 'M7 3h10a4 4 0 014 4v10a4 4 0 01-4 4H7a4 4 0 01-4-4V7a4 4 0 014-4zM12 16a4 4 0 100-8 4 4 0 000 8zM17.5 6.5h.01',
  arrow: 'M5 12h14M13 6l6 6-6 6',
  close: 'M6 6l12 12M18 6L6 18',
  menu: 'M4 7h16M4 12h16M4 17h16',
  minus: 'M5 12h14', plus: 'M12 5v14M5 12h14',
  trash: 'M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13',
  star: 'M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1L12 17l-5.4 2.9 1-6.1L3.2 9.5l6.1-.9z',
  clock: 'M12 21a9 9 0 100-18 9 9 0 000 18zM12 7v5l3 2',
  phone: 'M5 4h4l2 5-2.5 1.5a11 11 0 005 5L15 13l5 2v4a2 2 0 01-2 2A16 16 0 013 6a2 2 0 012-2',
  box: 'M3 7l9-4 9 4-9 4-9-4zM3 7v10l9 4 9-4V7M12 11v10',
  user: 'M12 12a4 4 0 100-8 4 4 0 000 8zM4 21a8 8 0 0116 0',
  users: 'M9 11a4 4 0 100-8 4 4 0 000 8zM2 21a7 7 0 0114 0M16 3.5a4 4 0 010 7M18 14a6 6 0 014 7',
  logout: 'M15 4h4v16h-4M10 8l-4 4 4 4M6 12h11',
  wifiOff: 'M2 2l20 20M8.5 16.4a5 5 0 017 0M5 12.9a10 10 0 015.2-2.8M19 12.9a10 10 0 00-2.4-1.7M2 8.8a15 15 0 014.2-2.7M22 8.8a15 15 0 00-11.2-3.8M12 20h.01',
  server: 'M4 4h16v6H4zM4 14h16v6H4zM8 7h.01M8 17h.01',
  refresh: 'M20 11a8 8 0 10-2.3 5.7M20 4v7h-7',
  link: 'M10 14a4 4 0 005.7 0l3-3a4 4 0 00-5.7-5.7l-1 1M14 10a4 4 0 00-5.7 0l-3 3a4 4 0 005.7 5.7l1-1',
};


Object.assign(ru, {
  'b2b.kicker': 'Для клиник и врачей', 'b2b.title': 'Снабжение кабинета без лишних хлопот',
  'b2b.text': 'Работаем с частными врачами и клиниками по всей Армении и Грузии. Подберём материалы под ваши протоколы и привезём бесплатно.',
  'b2b.1': 'Персональный менеджер и быстрые ответы в Direct', 'b2b.2': 'Специальные условия для постоянных клиентов', 'b2b.3': 'Привезём под заказ то, чего нет в каталоге',
  'hero.trust': 'Оригинальная продукция мировых брендов', 'cat.items': 'товаров',
});
Object.assign(en, {
  'b2b.kicker': 'For clinics and dentists', 'b2b.title': 'Supplying your practice, made simple',
  'b2b.text': 'We work with private dentists and clinics across Armenia and Georgia. We will match materials to your protocols and deliver for free.',
  'b2b.1': 'A personal manager and quick replies on Instagram', 'b2b.2': 'Special terms for regular clients', 'b2b.3': 'We source what is not in the catalog',
  'hero.trust': 'Original products from leading brands', 'cat.items': 'products',
});
Object.assign(hy, {
  'b2b.kicker': 'Կլինիկաների և բժիշկների համար', 'b2b.title': 'Կաբինետի մատակարարում՝ առանց անհանգստության',
  'b2b.text': 'Աշխատում ենք մասնավոր բժիշկների և կլինիկաների հետ ամբողջ Հայաստանում և Վրաստանում։ Կընտրենք նյութերը և կառաքենք անվճար։',
  'b2b.1': 'Անձնական մենեջեր և արագ պատասխաններ Direct-ում', 'b2b.2': 'Հատուկ պայմաններ մշտական հաճախորդների համար', 'b2b.3': 'Կբերենք պատվերով այն, ինչ չկա կատալոգում',
  'hero.trust': 'Համաշխարհային բրենդների օրիգինալ արտադրանք', 'cat.items': 'ապրանք',
});

const ka = {};
const DICTS = { ru, en, hy, ka };
export const LANGS = ['hy', 'ru', 'en', 'ka'];
export const API = '/api/v1';
export const INSTAGRAM = 'https://www.instagram.com/stommarket24_/';

/* ---------- Language ---------- */
// ?lang=hy|ru|en|ka (links from search engines) wins and is remembered; otherwise the saved choice; Russian by default.
const urlLang = new URLSearchParams(location.search).get('lang');
if (LANGS.includes(urlLang)) localStorage.setItem('sm24_lang', urlLang);
export const lang = LANGS.includes(localStorage.getItem('sm24_lang')) ? localStorage.getItem('sm24_lang') : 'ru';
document.documentElement.lang = lang;
export const t = (k) => DICTS[lang][k] ?? ru[k] ?? k;
export function setLang(l) {
  localStorage.setItem('sm24_lang', l);
  const u = new URL(location.href);
  if (u.searchParams.has('lang')) { u.searchParams.delete('lang'); location.href = u.toString(); } else location.reload();
}

/* ---------- Helpers ---------- */
export function esc(v) {
  return String(v ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}
export const pick = (o, f) => o[`${f}_${lang}`] || o[`${f}_ru`] || o[`${f}_en`] || '';
export const formatPrice = (n) => new Intl.NumberFormat('ru-RU').format(n) + ' ֏';
export const icon = (name, size = 22) =>
  `<svg class="icon" width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="${PATHS[name] || PATHS.tooth}"/></svg>`;
export const qs = (k) => new URLSearchParams(location.search).get(k);
export const $ = (sel, root = document) => root.querySelector(sel);

export class ApiError extends Error {
  constructor(status, data) { super(data?.error || `HTTP ${status}`); this.status = status; this.data = data; }
}
/** Thrown when the request never got an HTTP answer: no internet, server down, or timeout. */
export class NetworkError extends Error {
  constructor(cause, timeout = false) { super(timeout ? 'timeout' : 'network'); this.cause = cause; this.timeout = timeout; }
}
export async function api(url, { method = 'GET', json, body, timeout } = {}) {
  const headers = {};
  if (json !== undefined) { headers['Content-Type'] = 'application/json'; body = JSON.stringify(json); }
  const ctrl = timeout ? new AbortController() : null;
  const timer = ctrl && setTimeout(() => ctrl.abort(), timeout);
  let res;
  try { res = await fetch(url, { method, headers, body, credentials: 'same-origin', signal: ctrl?.signal }); }
  catch (e) { throw new NetworkError(e, !!ctrl?.signal.aborted); }
  finally { clearTimeout(timer); }
  const data = await res.json().catch(() => null);
  if (!res.ok) throw new ApiError(res.status, data);
  return data;
}

/* ---------- Cart (localStorage) ---------- */
const CART_KEY = 'sm24_cart';
export const cart = {
  lines() { try { return JSON.parse(localStorage.getItem(CART_KEY) || '[]'); } catch { return []; } },
  save(lines) { localStorage.setItem(CART_KEY, JSON.stringify(lines)); updateCartBadge(true); },
  add(p, qty = 1) {
    const lines = this.lines();
    const ex = lines.find((l) => l.id === p.id);
    if (ex) ex.qty += qty;
    else lines.push({ id: p.id, slug: p.slug, name: pick(p, 'name'), price: p.price, image: p.image, qty });
    this.save(lines);
  },
  setQty(id, qty) { this.save(this.lines().map((l) => (l.id === id ? { ...l, qty: Math.max(1, Math.min(999, qty || 1)) } : l))); },
  remove(id) { this.save(this.lines().filter((l) => l.id !== id)); },
  clear() { this.save([]); },
  count() { return this.lines().reduce((s, l) => s + l.qty, 0); },
  total() { return this.lines().reduce((s, l) => s + (l.price || 0) * l.qty, 0); },
  hasPriceRequests() { return this.lines().some((l) => l.price == null); },
};
function updateCartBadge(bump) {
  const b = $('.cartbtn');
  if (!b) return;
  const n = cart.count();
  b.querySelector('.cartbtn__n')?.remove();
  if (n) b.insertAdjacentHTML('beforeend', `<span class="cartbtn__n">${n}</span>`);
  if (bump) { b.classList.add('is-bump'); setTimeout(() => b.classList.remove('is-bump'), 450); }
}

/* ---------- Shared markup ---------- */
export function productImage(src, alt, brand) {
  if (src) return `<img class="pimg" src="${esc(src)}" alt="${esc(alt)}" loading="lazy">`;
  return `<div class="pimg pimg--empty" role="img" aria-label="${esc(alt)}">${icon('tooth', 56)}${brand ? `<span>${esc(brand)}</span>` : ''}</div>`;
}

export function priceHtml(p, cls = 'price') {
  if (p.price == null) return `<div class="${cls}"><span class="price__req">${t('p.priceRequest')}</span></div>`;
  return `<div class="${cls}"><strong>${formatPrice(p.price)}</strong>${p.old_price ? `<s>${formatPrice(p.old_price)}</s>` : ''}</div>`;
}

export function badges(p) {
  return `<div class="card__badges">${p.is_new ? `<span class="badge badge--lime">${t('p.new')}</span>` : ''}${p.is_featured ? `<span class="badge">${t('p.hit')}</span>` : ''}</div>`;
}

export function productCard(p) {
  const name = pick(p, 'name');
  const url = `/product.html?slug=${encodeURIComponent(p.slug)}`;
  return `<article class="card">
    <a href="${url}" class="card__media">${productImage(p.image, name, p.brand_name)}${badges(p)}</a>
    <div class="card__body">
      ${p.brand_name ? `<div class="card__brand">${esc(p.brand_name)}</div>` : ''}
      <a href="${url}" class="card__title">${esc(name)}</a>
      <p class="card__short">${esc(pick(p, 'short'))}</p>
      <div class="card__foot">${priceHtml(p)}
        <button class="btn btn--icon" data-add="${p.id}" ${p.stock === 'out' ? 'disabled' : ''} aria-label="${t('p.add')}" title="${t('p.add')}">${icon('cart', 20)}</button>
      </div>
    </div>
  </article>`;
}

/** Wires "add to cart" buttons rendered by productCard() inside root. */
export function bindCards(root, products) {
  root.addEventListener('click', (e) => {
    const btn = e.target.closest('[data-add]');
    if (!btn) return;
    const p = products.find((x) => x.id === Number(btn.dataset.add));
    if (!p) return;
    cart.add(p);
    btn.classList.add('is-added');
    btn.innerHTML = icon('check', 20);
    setTimeout(() => { btn.classList.remove('is-added'); btn.innerHTML = icon('cart', 20); }, 1400);
  });
}

function headerHtml() {
  const path = location.pathname;
  const active = (p) => (path === p ? 'class="active"' : '');
  return `
  <div class="topbar"><div class="container topbar__in">
    <span>${icon('truck', 16)} ${t('top.note')}</span>
    <div class="langs">${LANGS.map((l) => `<button data-lang="${l}" class="${l === lang ? 'is-active' : ''}">${l.toUpperCase()}</button>`).join('')}</div>
  </div></div>
  <header class="header"><div class="container header__in">
    <a href="/" class="logo"><img class="logo__img" src="/logo.svg" alt="" width="42" height="42"><span class="logo__text">stommarket<b>24</b></span></a>
    <nav class="nav">
      <a href="/catalog.html" ${active('/catalog.html')}>${t('nav.catalog')}</a>
      <a href="/delivery.html" ${active('/delivery.html')}>${t('nav.delivery')}</a>
      <a href="/track.html" ${active('/track.html')}>${t('nav.track')}</a>
      <a class="nav__ig" href="${INSTAGRAM}" target="_blank" rel="noreferrer">${icon('instagram', 18)} Instagram</a>
      <form class="search search--mobile" action="/catalog.html" role="search">${icon('search', 18)}<input name="q" value="${esc(qs('q') || '')}" placeholder="${t('search.placeholder')}" aria-label="${t('search.placeholder')}"></form>
    </nav>
    <form class="search" action="/catalog.html" role="search">${icon('search', 18)}<input name="q" value="${esc(qs('q') || '')}" placeholder="${t('search.placeholder')}" aria-label="${t('search.placeholder')}"></form>
    <a class="header__ig" href="${INSTAGRAM}" target="_blank" rel="noreferrer" aria-label="Instagram">${icon('instagram')}</a>
    <a class="header__ig header__acc" href="/account.html" aria-label="${t('nav.account')}" title="${t('nav.account')}">${icon('user')}<span class="header__dot" hidden></span></a>
    <a href="/cart.html" class="cartbtn" aria-label="${t('nav.cart')}">${icon('cart')}</a>
    <button class="burger" aria-label="menu" aria-expanded="false">${icon('menu')}</button>
  </div></header>`;
}

function footerHtml() {
  return `<footer class="footer"><div class="container">
    <div class="footer__big">stommarket<b>24</b></div>
    <div class="footer__grid">
      <div><p class="muted">${t('footer.about')}</p></div>
      <div><h4>${t('footer.shop')}</h4><a href="/catalog.html">${t('nav.catalog')}</a><a href="/catalog.html?sort=new">${t('sort.new')}</a><a href="/cart.html">${t('nav.cart')}</a></div>
      <div><h4>${t('footer.help')}</h4><a href="/delivery.html">${t('delivery.title')}</a><a href="/track.html">${t('nav.track')}</a></div>
      <div><h4>${t('footer.follow')}</h4><a href="${INSTAGRAM}" target="_blank" rel="noreferrer">${icon('instagram', 18)} @stommarket24_</a><a href="${INSTAGRAM}" target="_blank" rel="noreferrer">${icon('chat', 18)} Direct</a></div>
    </div>
    <div class="footer__bottom"><span>© ${new Date().getFullYear()} Stommarket24. ${t('footer.rights')}</span><span>AM · GE</span></div>
  </div></footer>`;
}

/** Renders header + footer around <main id="app"> and wires their behaviour. */
/* ---------- Yandex Metrica (visitor statistics) — storefront pages only, never the admin panel ---------- */
const METRIKA_ID = 114913105;
function loadMetrika() {
  if (!METRIKA_ID || ['localhost', '127.0.0.1'].includes(location.hostname)) return;
  window.ym = window.ym || function () { (window.ym.a = window.ym.a || []).push(arguments); };
  window.ym.l = Date.now();
  const s = document.createElement('script');
  s.async = true;
  s.src = `https://mc.yandex.ru/metrika/tag.js?id=${METRIKA_ID}`;
  document.head.appendChild(s);
  window.ym(METRIKA_ID, 'init', { ssr: true, webvisor: true, clickmap: true, accurateTrackBounce: true, trackLinks: true, params: { lang } });
}

export function layout() {
  loadMetrika();
  document.body.insertAdjacentHTML('afterbegin', headerHtml());
  document.body.insertAdjacentHTML('beforeend', footerHtml());
  updateCartBadge(false);
  refreshAccountBadge();
  document.querySelectorAll('[data-lang]').forEach((b) => b.addEventListener('click', () => setLang(b.dataset.lang)));
  const nav = $('.nav'), burger = $('.burger');
  const setMenu = (open) => { nav.classList.toggle('is-open', open); burger.innerHTML = icon(open ? 'close' : 'menu'); burger.setAttribute('aria-expanded', String(open)); };
  burger.addEventListener('click', () => setMenu(!nav.classList.contains('is-open')));
  // Phones: close the menu when a link in it is tapped or the screen is rotated to a wide layout.
  nav.addEventListener('click', (e) => { if (e.target.closest('a')) setMenu(false); });
  matchMedia('(min-width: 861px)').addEventListener('change', (e) => { if (e.matches) setMenu(false); });
  const header = $('.header');
  window.addEventListener('scroll', () => header.classList.toggle('is-scrolled', window.scrollY > 20), { passive: true });
  soonNotice();
  adminReturnButton();
  import('./assistant.js').then((m) => m.mountAssistant()).catch(() => {});
}

/**
 * "Coming soon" banner above the header, switched on/off in the admin (Settings → soon_notice).
 * The last known state is remembered so the banner appears without waiting for /meta; a visitor can hide it for the session.
 */
const SOON_KEY = 'sm24_soon', SOON_HIDDEN = 'sm24_soon_hidden';
function soonNotice() {
  if (sessionStorage.getItem(SOON_HIDDEN)) return;
  const show = (on) => {
    const el = $('.soonbar');
    if (!on) { el?.remove(); return; }
    if (el) return;
    document.body.insertAdjacentHTML('afterbegin', `
      <div class="soonbar" role="status"><div class="container soonbar__in">
        <span class="soonbar__badge">${icon('sparkle', 16)} ${t('soon.badge')}</span>
        <span class="soonbar__text">${t('soon.text')}</span>
        <button class="soonbar__close" aria-label="${t('soon.close')}" title="${t('soon.close')}">${icon('close', 16)}</button>
      </div></div>`);
    $('.soonbar__close').addEventListener('click', () => { sessionStorage.setItem(SOON_HIDDEN, '1'); $('.soonbar')?.remove(); });
  };
  if (localStorage.getItem(SOON_KEY) === '1') show(true);
  getMeta().then((m) => {
    const on = !!m.soon_notice;
    on ? localStorage.setItem(SOON_KEY, '1') : localStorage.removeItem(SOON_KEY);
    show(on);
  }).catch(() => {});
}

/** Text for the backend's stock errors (409 insufficient_stock / unavailable). Null for other errors. */
export function stockErrorText(err) {
  const d = err?.data;
  if (!d || (d.error !== 'insufficient_stock' && d.error !== 'unavailable')) return null;
  const n = Number(d.available) || 0;
  const name = d.product_name ? `«${d.product_name}»: ` : '';
  return name + (n > 0 ? t('stock.left').replace('{n}', n) : t('stock.none'));
}

/* ---------- Admin ↔ store ---------- */
// One sign-in for everybody; an account with the ADMIN role also gets the admin panel. The "admin panel" button is only
// a shortcut: the panel page and its API check the role on the server on every request. The browser remembers the last
// known answer so the button appears at once, then asks the server and corrects itself (role taken away, signed out).
const ADMIN_KEY = 'sm24_admin';
export function adminHint(on) { on ? localStorage.setItem(ADMIN_KEY, '1') : localStorage.removeItem(ADMIN_KEY); }
/** Call with the roles from /auth/login or /auth/me. */
export function rememberRoles(roles) { adminHint(Array.isArray(roles) && roles.includes('ADMIN')); }
function showAdminButton(on) {
  const el = document.querySelector('.toadmin');
  if (!on) { el?.remove(); return; }
  if (!el) document.body.insertAdjacentHTML('beforeend', `<a class="toadmin" href="/admin/">${icon('tool', 18)} ${t('adm.panel')}</a>`);
}
function adminReturnButton() {
  const known = !!localStorage.getItem(ADMIN_KEY);
  showAdminButton(known);
  if (!known && !accountHint.get()) return;   // guests: no request that always ends in 401
  fetch(`${API}/auth/me`, { credentials: 'same-origin' })
    .then((r) => (r.ok ? r.json() : { roles: [] }))
    .then((me) => { rememberRoles(me.roles); showAdminButton(me.roles?.includes('ADMIN')); })
    .catch(() => {});
}
/** Text for a failed sign-in. */
export function loginErrorHtml(e, fallback) {
  return esc(fallback);
}

/* ---------- Account: unread notifications badge ---------- */
// Only asked when this browser has signed in before, so guests don't make a request that always ends in 401.
const ACC_KEY = 'sm24_acc';
export const accountHint = { set(on) { on ? localStorage.setItem(ACC_KEY, '1') : localStorage.removeItem(ACC_KEY); }, get: () => !!localStorage.getItem(ACC_KEY) };
export async function refreshAccountBadge() {
  const dot = $('.header__dot');
  if (!dot || !accountHint.get()) return;
  try {
    const { unread } = await api(`${API}/account/notifications/unread-count`);
    dot.hidden = !unread;
    dot.textContent = unread > 9 ? '9+' : unread || '';
  } catch (e) {
    if (e.status === 401 || e.status === 403) accountHint.set(false);
  }
}

/* ---------- Phone confirmation (NEW -> VERIFIED) ---------- */
/**
 * Inline widget: phone -> "send code" -> 6-digit code -> confirmed. Used in the account and before the
 * first order. In local mode the API returns dev_code and the widget shows it (no real SMS is sent).
 */
export function mountPhoneVerify(root, { phone = '', onVerified } = {}) {
  root.innerHTML = `
    <div class="pv">
      <div class="pv__head">${icon('phone', 22)}<div><b>${t('pv.title')}</b><small>${t('pv.text')}</small></div></div>
      <div class="pv__row" data-step="phone">
        <input name="pv_phone" type="tel" autocomplete="tel" placeholder="+374 XX XXX XXX" value="${esc(phone)}" aria-label="${t('co.phone')}">
        <button type="button" class="btn btn--lime" data-send>${t('pv.send')}</button>
      </div>
      <div class="pv__row" data-step="code" hidden>
        <input name="pv_code" inputmode="numeric" autocomplete="one-time-code" maxlength="6" placeholder="••••••" aria-label="${t('pv.code')}">
        <button type="button" class="btn btn--lime" data-verify>${t('pv.verify')}</button>
        <button type="button" class="btn btn--ghost-dark btn--sm" data-resend>${t('pv.resend')}</button>
      </div>
      <p class="pv__dev" hidden></p>
      <p class="error" data-err hidden></p>
    </div>`;
  const q = (s) => root.querySelector(s);
  const err = (msg) => { q('[data-err]').textContent = msg || ''; q('[data-err]').hidden = !msg; };
  const text = (e) => {
    const d = e?.data || {};
    if (d.error === 'invalid_code') return t('pv.invalid').replace('{n}', d.attempts_left);
    if (d.error === 'resend_too_soon' || d.error === 'too_many_codes') return t('pv.wait').replace('{n}', d.retry_after);
    if (d.error === 'validation') return t('co.invalidPhone');
    return t(`pv.${d.error}`) !== `pv.${d.error}` ? t(`pv.${d.error}`) : t('co.error');
  };
  async function send() {
    err('');
    try {
      const r = await api(`${API}/account/phone/send`, { method: 'POST', json: { phone: q('[name=pv_phone]').value } });
      q('[data-step=code]').hidden = false;
      q('[data-send]').textContent = t('pv.sent');
      q('[data-send]').disabled = true;
      if (r.dev_code) {
        q('.pv__dev').innerHTML = `${t('pv.dev')} <b>${esc(r.dev_code)}</b>`;
        q('.pv__dev').hidden = false;
      }
      q('[name=pv_code]').focus();
    } catch (e) { err(text(e)); }
  }
  q('[data-send]').addEventListener('click', send);
  q('[data-resend]').addEventListener('click', send);
  q('[data-verify]').addEventListener('click', async () => {
    err('');
    try {
      const me = await api(`${API}/account/phone/verify`, { method: 'POST', json: { code: q('[name=pv_code]').value } });
      root.innerHTML = `<p class="notice notice--ok">${icon('check', 18)} ${t('pv.done')} <b>${esc(me.phone)}</b></p>`;
      onVerified?.(me);
    } catch (e) { err(text(e)); }
  });
  q('[name=pv_code]').addEventListener('keydown', (e) => { if (e.key === 'Enter') { e.preventDefault(); q('[data-verify]').click(); } });
}

/* ---------- Sign in / sign up inside checkout ---------- */
/**
 * "Already have an account? Sign in" box with a sign-up tab. Sign-in accepts e-mail or phone. If the phone or
 * e-mail is already registered, the sign-up tab switches to sign-in with the value filled in, so nobody ends up
 * with a second account. Calls onDone() once signed in.
 */
export function mountQuickAuth(root, { onDone } = {}) {
  root.innerHTML = `
    <div class="qa">
      <div class="qa__head">${icon('user', 22)}<div><b>${t('qa.title')}</b><small>${t('qa.text')}</small></div></div>
      <div class="qa__tabs" role="tablist">
        <button type="button" class="is-active" data-tab="login">${t('qa.login')}</button>
        <button type="button" data-tab="register">${t('qa.register')}</button>
      </div>
      <form class="qa__form" data-form="login" novalidate>
        <input name="login" autocomplete="username" placeholder="${t('qa.loginPh')}" aria-label="${t('qa.loginPh')}">
        <input name="password" type="password" autocomplete="current-password" placeholder="${t('qa.password')}" aria-label="${t('qa.password')}">
        <button class="btn btn--lime">${t('qa.loginBtn')}</button>
      </form>
      <form class="qa__form" data-form="register" novalidate hidden>
        <input name="name" autocomplete="name" placeholder="${t('co.name')}" aria-label="${t('co.name')}">
        <input name="phone" type="tel" autocomplete="tel" placeholder="${t('co.phone')} +374 …" aria-label="${t('co.phone')}">
        <input name="email" type="email" autocomplete="email" placeholder="E-mail" aria-label="E-mail">
        <input name="password" type="password" autocomplete="new-password" placeholder="${t('qa.newPassword')}" aria-label="${t('qa.newPassword')}">
        <button class="btn btn--lime">${t('qa.registerBtn')}</button>
      </form>
      <p class="error" data-err hidden></p>
      <p class="muted qa__guest">${t('qa.guest')}</p>
    </div>`;
  const q = (sel) => root.querySelector(sel);
  const err = (html) => { q('[data-err]').innerHTML = html || ''; q('[data-err]').hidden = !html; };
  const tab = (name) => {
    root.querySelectorAll('[data-tab]').forEach((b) => b.classList.toggle('is-active', b.dataset.tab === name));
    root.querySelectorAll('[data-form]').forEach((f) => { f.hidden = f.dataset.form !== name; });
    err('');
  };
  root.querySelectorAll('[data-tab]').forEach((b) => b.addEventListener('click', () => tab(b.dataset.tab)));
  const done = () => { accountHint.set(true); onDone?.(); };

  q('[data-form=login]').addEventListener('submit', async (e) => {
    e.preventDefault();
    const f = e.target.elements;
    try {
      const r = await api(`${API}/auth/login`, { method: 'POST', json: { email: f.login.value.trim(), password: f.password.value } });
      rememberRoles(r.roles);
      done();
    } catch (e) { err(loginErrorHtml(e, t('qa.badLogin'))); }
  });
  q('[data-form=register]').addEventListener('submit', async (e) => {
    e.preventDefault();
    const f = Object.fromEntries(new FormData(e.target));
    try {
      await api(`${API}/account/register`, { method: 'POST', json: f });
      done();
    } catch (x) {
      const d = x.data || {};
      if (d.error === 'phone_taken' || d.error === 'email_taken') {
        // Existing customer: no second account, offer to sign in with the same number / e-mail.
        tab('login');
        q('[data-form=login] [name=login]').value = d.error === 'phone_taken' ? f.phone : f.email;
        q('[data-form=login] [name=password]').focus();
        err(t(d.error === 'phone_taken' ? 'qa.phoneTaken' : 'qa.emailTaken'));
      } else if (d.fields) {
        err(Object.keys(d.fields).map((k) => t(`qa.f.${k}`)).join('<br>'));
      } else err(t('co.error'));
    }
  });
}

let metaPromise;
// A failed request is not cached, so a retry asks the server again.
export const getMeta = (opts) => (metaPromise ??= api(API + '/meta', opts).catch((e) => { metaPromise = null; throw e; }));

Object.assign(ru, {
  'nav.account': 'Личный кабинет', 'stock.left': 'В наличии осталось только {n} шт.', 'stock.none': 'товар закончился',
  'p.addClinic': 'В корзину клиники', 'p.addedClinic': 'Добавлено в корзину клиники',
});
Object.assign(en, {
  'nav.account': 'My account', 'stock.left': 'Only {n} pcs left in stock.', 'stock.none': 'out of stock',
  'p.addClinic': 'Add to clinic cart', 'p.addedClinic': 'Added to the clinic cart',
});
Object.assign(hy, {
  'nav.account': 'Անձնական էջ', 'stock.left': 'Պահեստում մնացել է ընդամենը {n} հատ։', 'stock.none': 'ապրանքը վերջացել է',
  'p.addClinic': 'Կլինիկայի զամբյուղ', 'p.addedClinic': 'Ավելացվեց կլինիկայի զամբյուղ',
});
Object.assign(ru, {
  'pv.title': 'Подтвердите номер телефона', 'pv.text': 'Нужно один раз перед первым заказом. Мы отправим SMS с 6-значным кодом.',
  'pv.send': 'Получить код', 'pv.sent': 'Код отправлен', 'pv.resend': 'Отправить ещё раз', 'pv.code': 'Код из SMS', 'pv.verify': 'Подтвердить',
  'pv.dev': 'Локальный режим: SMS не отправляется, ваш код —', 'pv.done': 'Номер подтверждён:',
  'pv.invalid': 'Неверный код. Осталось попыток: {n}', 'pv.wait': 'Новый код можно запросить через {n} сек.',
  'pv.code_expired': 'Срок действия кода истёк. Запросите новый.', 'pv.too_many_attempts': 'Слишком много неверных попыток. Запросите новый код.',
  'pv.no_active_code': 'Сначала запросите код.', 'pv.phone_taken': 'Этот номер уже подтверждён другим аккаунтом.',
  'pv.already_verified': 'Этот номер уже подтверждён.',
  'st.NEW': 'Номер не подтверждён', 'st.VERIFIED': 'Номер подтверждён',
});
Object.assign(en, {
  'pv.title': 'Confirm your phone number', 'pv.text': 'Needed once, before your first order. We will send an SMS with a 6-digit code.',
  'pv.send': 'Get code', 'pv.sent': 'Code sent', 'pv.resend': 'Send again', 'pv.code': 'SMS code', 'pv.verify': 'Confirm',
  'pv.dev': 'Local mode: no SMS is sent, your code is', 'pv.done': 'Phone confirmed:',
  'pv.invalid': 'Wrong code. Attempts left: {n}', 'pv.wait': 'You can request a new code in {n} s.',
  'pv.code_expired': 'The code has expired. Request a new one.', 'pv.too_many_attempts': 'Too many wrong attempts. Request a new code.',
  'pv.no_active_code': 'Request a code first.', 'pv.phone_taken': 'This number is already confirmed by another account.',
  'pv.already_verified': 'This number is already confirmed.',
  'st.NEW': 'Phone not confirmed', 'st.VERIFIED': 'Phone confirmed',
});
Object.assign(hy, {
  'pv.title': 'Հաստատեք հեռախոսահամարը', 'pv.text': 'Անհրաժեշտ է մեկ անգամ՝ առաջին պատվերից առաջ։ Մենք կուղարկենք SMS 6-նիշանոց կոդով։',
  'pv.send': 'Ստանալ կոդը', 'pv.sent': 'Կոդն ուղարկված է', 'pv.resend': 'Ուղարկել կրկին', 'pv.code': 'SMS կոդ', 'pv.verify': 'Հաստատել',
  'pv.dev': 'Տեղային ռեժիմ՝ SMS չի ուղարկվում, ձեր կոդն է', 'pv.done': 'Համարը հաստատված է՝',
  'pv.invalid': 'Սխալ կոդ։ Մնացած փորձեր՝ {n}', 'pv.wait': 'Նոր կոդ կարող եք խնդրել {n} վրկ անց։',
  'pv.code_expired': 'Կոդի ժամկետն անցել է։ Խնդրեք նորը։', 'pv.too_many_attempts': 'Չափազանց շատ սխալ փորձեր։ Խնդրեք նոր կոդ։',
  'pv.no_active_code': 'Նախ խնդրեք կոդը։', 'pv.phone_taken': 'Այս համարն արդեն հաստատված է այլ հաշվով։',
  'pv.already_verified': 'Այս համարն արդեն հաստատված է։',
  'st.NEW': 'Համարը հաստատված չէ', 'st.VERIFIED': 'Համարը հաստատված է',
});
Object.assign(ru, { 'co.clinicHint': 'Подставлено из профиля. Изменения сохранятся только в этом заказе, профиль не изменится.' });
Object.assign(en, { 'co.clinicHint': 'Filled in from your profile. Changes apply to this order only; your profile stays the same.' });
Object.assign(hy, { 'co.clinicHint': 'Լրացված է պրոֆիլից։ Փոփոխությունները կպահվեն միայն այս պատվերում, պրոֆիլը չի փոխվի։' });
Object.assign(ru, {
  'qa.title': 'Уже есть аккаунт? Войдите, чтобы оформить заказ', 'qa.text': 'Телефон, клиника и адрес подставятся из профиля, заказ сохранится в личном кабинете.',
  'qa.login': 'Войти', 'qa.register': 'Создать аккаунт', 'qa.loginPh': 'E-mail или телефон', 'qa.password': 'Пароль', 'qa.newPassword': 'Пароль (мин. 8 символов)',
  'qa.loginBtn': 'Войти', 'qa.registerBtn': 'Зарегистрироваться', 'qa.badLogin': 'Неверный логин или пароль.',
  'qa.phoneTaken': 'Аккаунт с этим номером уже есть. Введите пароль, чтобы войти, повторно регистрироваться не нужно.',
  'qa.emailTaken': 'Аккаунт с этим e-mail уже есть. Введите пароль, чтобы войти.',
  'qa.guest': 'Или оформите заказ без регистрации: просто заполните форму ниже.',
  'qa.f.name': 'Укажите имя.', 'qa.f.phone': 'Укажите корректный номер телефона.', 'qa.f.email': 'Укажите корректный e-mail.', 'qa.f.password': 'Пароль: минимум 8 символов.',
  'qa.signedIn': 'Вы вошли как', 'acc.loginPh': 'E-mail или телефон',
});
Object.assign(en, {
  'qa.title': 'Already have an account? Sign in to place the order', 'qa.text': 'Your phone, clinic and address are filled in from your profile, and the order is saved in your account.',
  'qa.login': 'Sign in', 'qa.register': 'Create account', 'qa.loginPh': 'E-mail or phone', 'qa.password': 'Password', 'qa.newPassword': 'Password (min. 8 characters)',
  'qa.loginBtn': 'Sign in', 'qa.registerBtn': 'Sign up', 'qa.badLogin': 'Wrong login or password.',
  'qa.phoneTaken': 'An account with this number already exists. Enter the password to sign in, no need to sign up again.',
  'qa.emailTaken': 'An account with this e-mail already exists. Enter the password to sign in.',
  'qa.guest': 'Or check out without an account: just fill in the form below.',
  'qa.f.name': 'Enter your name.', 'qa.f.phone': 'Enter a valid phone number.', 'qa.f.email': 'Enter a valid e-mail.', 'qa.f.password': 'Password: at least 8 characters.',
  'qa.signedIn': 'Signed in as', 'acc.loginPh': 'E-mail or phone',
});
Object.assign(hy, {
  'qa.title': 'Արդեն ունե՞ք հաշիվ։ Մուտք գործեք՝ պատվերը ձևակերպելու համար', 'qa.text': 'Հեռախոսը, կլինիկան և հասցեն կլրացվեն պրոֆիլից, պատվերը կպահվի անձնական էջում։',
  'qa.login': 'Մուտք', 'qa.register': 'Ստեղծել հաշիվ', 'qa.loginPh': 'E-mail կամ հեռախոս', 'qa.password': 'Գաղտնաբառ', 'qa.newPassword': 'Գաղտնաբառ (նվազ. 8 նիշ)',
  'qa.loginBtn': 'Մուտք', 'qa.registerBtn': 'Գրանցվել', 'qa.badLogin': 'Սխալ մուտքանուն կամ գաղտնաբառ։',
  'qa.phoneTaken': 'Այս համարով հաշիվ արդեն կա։ Մուտքագրեք գաղտնաբառը՝ մուտք գործելու համար, կրկին գրանցվել պետք չէ։',
  'qa.emailTaken': 'Այս e-mail-ով հաշիվ արդեն կա։ Մուտքագրեք գաղտնաբառը։',
  'qa.guest': 'Կամ ձևակերպեք պատվերն առանց գրանցման՝ լրացրեք ստորև ձևը։',
  'qa.f.name': 'Նշեք անունը։', 'qa.f.phone': 'Նշեք ճիշտ հեռախոսահամար։', 'qa.f.email': 'Նշեք ճիշտ e-mail։', 'qa.f.password': 'Գաղտնաբառ՝ առնվազն 8 նիշ։',
  'qa.signedIn': 'Դուք մուտք եք գործել որպես', 'acc.loginPh': 'E-mail կամ հեռախոս',
});

/* ---------- Georgian (ka). Machine translation: to be reviewed by a native speaker. ---------- */
Object.assign(ka, {
  'nav.catalog': 'კატალოგი', 'nav.brands': 'ბრენდები', 'nav.delivery': 'მიწოდება', 'nav.about': 'ჩვენ შესახებ', 'nav.contacts': 'კონტაქტი',
  'nav.track': 'შეკვეთის სტატუსი', 'nav.cart': 'კალათა', 'search.placeholder': 'ძიება: კომპოზიტი, AH Plus, Kerr…',
  'top.note': 'უფასო მიწოდება სომხეთსა და საქართველოში · მხოლოდ ორიგინალი',
  'hero.kicker': 'სტომატოლოგიური მასალები', 'hero.title1': 'ორიგინალი', 'hero.title2': 'მასალები', 'hero.title3': 'თქვენი კლინიკისთვის',
  'hero.text': 'კომპოზიტები, ადჰეზივები, ენდოდონტია და გათეთრება მსოფლიო ბრენდებისგან. შეუკვეთეთ ონლაინ — უფასოდ მოგაწვდით სომხეთსა და საქართველოში.',
  'hero.cta': 'კატალოგში გადასვლა', 'hero.cta2': 'მოგვწერეთ Direct-ში',
  'stats.clients': 'კმაყოფილი კლიენტი', 'stats.original': 'ორიგინალი პროდუქცია', 'stats.delivery': 'მიწოდება AM და GE',
  'home.categories': 'კატეგორიები', 'home.featured': 'გაყიდვების ლიდერები', 'home.featuredText': 'რასაც სტომატოლოგები ყველაზე ხშირად უკვეთავენ',
  'home.all': 'ყველას ნახვა', 'home.brands': 'სანდო ბრენდები', 'home.why': 'რატომ Stommarket24',
  'why.1.t': 'მხოლოდ ორიგინალი', 'why.1.d': 'ვმუშაობთ პირდაპირ შემოწმებულ მომწოდებლებთან. ქარხნული შეფუთვა და პლომბები.',
  'why.2.t': 'ვარგისიანობის ახალი ვადები', 'why.2.d': 'ვარგისიანობის ვადას გაგზავნამდე გეტყვით — მოთხოვნით გამოგიგზავნით პარტიის ფოტოს.',
  'why.3.t': 'უფასო მიწოდება', 'why.3.d': 'უფასოდ მოგაწვდით სომხეთსა და საქართველოში. გადახდა ნაღდი ფულით მიღებისას.',
  'why.4.t': 'კონსულტაცია', 'why.4.d': 'დაგეხმარებით მასალის შერჩევაში თქვენი ამოცანისა და ბიუჯეტის მიხედვით.',
  'how.title': 'როგორ შევუკვეთოთ', 'how.1': 'აირჩიეთ პროდუქტები კატალოგში', 'how.2': 'გააფორმეთ შეკვეთა — რეგისტრაციის გარეშე',
  'how.3': 'ფასსა და ვადას ტელეფონით დაგიდასტურებთ', 'how.4': 'მიიღეთ შეკვეთა და გადაიხადეთ ნაღდი ფულით',
  'insta.title': 'ჩვენ Instagram-ზე', 'insta.text': 'სიახლეები, მასალების მიმოხილვები და აქციები — პირველად @stommarket24_-ზე', 'insta.cta': 'გამოწერა',
  'callback.title': 'გჭირდებათ დახმარება არჩევაში?', 'callback.text': 'დაგვიტოვეთ სახელი და ტელეფონი — მენეჯერი დაგირეკავთ, უპასუხებს კითხვებს და დაგეხმარებათ შეკვეთის გაფორმებაში.',
  'callback.name': 'თქვენი სახელი', 'callback.phone': 'ტელეფონი', 'callback.send': 'გადმომირეკეთ', 'callback.ok': 'გმადლობთ! მალე დაგიკავშირდებით.',
  'catalog.title': 'კატალოგი', 'catalog.all': 'ყველა პროდუქტი', 'catalog.brands': 'ბრენდები', 'catalog.sort': 'დალაგება',
  'sort.popular': 'პოპულარული', 'sort.new': 'სიახლეები', 'sort.price_asc': 'ჯერ იაფი', 'sort.price_desc': 'ჯერ ძვირი', 'sort.name': 'სახელით',
  'catalog.empty': 'ვერაფერი მოიძებნა. მოგვწერეთ — შეკვეთით მოვძებნით.', 'catalog.found': 'ნაპოვნია',
  'catalog.reset': 'გასუფთავება', 'catalog.filters': 'ფილტრები', 'catalog.soon': 'მალე',
  'catalog.loading': 'პროდუქტები იტვირთება…', 'catalog.retry': 'თავიდან ცდა', 'catalog.emptySearch': 'მოთხოვნით „{q}“ ვერაფერი მოიძებნა. სცადეთ სხვა სიტყვა ან გაასუფთავეთ ფილტრები.',
  'catalog.errServer': 'სერვერი დროებით მიუწვდომელია', 'catalog.errServerText': 'პროდუქტები ადგილზეა, უბრალოდ ვერ ჩავტვირთეთ. სცადეთ ერთ წუთში ან დაგვირეკეთ.',
  'catalog.errOffline': 'ინტერნეტთან კავშირი არ არის', 'catalog.errOfflineText': 'შეამოწმეთ Wi‑Fi ან მობილური ინტერნეტი. კატალოგი თავად ჩაიტვირთება, როგორც კი კავშირი აღდგება.',
  'p.priceRequest': 'ფასი მოთხოვნით', 'p.add': 'კალათაში', 'p.added': 'დამატებულია', 'p.inStock': 'მარაგშია', 'p.onOrder': 'შეკვეთით',
  'p.out': 'არ არის მარაგში', 'p.new': 'სიახლე', 'p.hit': 'ჰიტი', 'p.brand': 'ბრენდი', 'p.category': 'კატეგორია', 'p.specs': 'მახასიათებლები',
  'p.description': 'აღწერა', 'p.related': 'მსგავსი პროდუქტები', 'p.instagram': 'ნახვა Instagram-ზე', 'p.qty': 'რაოდენობა',
  'p.original': 'ორიგინალი პროდუქცია', 'p.freeDelivery': 'უფასო მიწოდება AM და GE', 'p.cash': 'ნაღდი ფულით გადახდა მიღებისას',
  'p.notFound': 'პროდუქტი ვერ მოიძებნა',
  'cart.title': 'კალათა', 'cart.empty': 'კალათა ცარიელია', 'cart.emptyText': 'დაამატეთ პროდუქტები კატალოგიდან.',
  'cart.total': 'სულ', 'cart.checkout': 'შეკვეთის გაფორმება', 'cart.continue': 'შოპინგის გაგრძელება', 'cart.remove': 'წაშლა',
  'cart.priceNote': '„მოთხოვნით“ ფასს მენეჯერი ტელეფონით დაადასტურებს.', 'cart.delivery': 'მიწოდება', 'cart.free': 'უფასოდ',
  'co.title': 'შეკვეთის გაფორმება', 'co.contact': 'საკონტაქტო მონაცემები', 'co.deliveryT': 'მიწოდება', 'co.paymentT': 'გადახდა',
  'co.name': 'სახელი და გვარი', 'co.phone': 'ტელეფონი', 'co.email': 'Email (არასავალდებულო)', 'co.clinic': 'კლინიკის დასახელება',
  'co.country': 'ქვეყანა', 'co.city': 'ქალაქი', 'co.address': 'კლინიკის მისამართი', 'co.comment': 'კომენტარი შეკვეთაზე',
  'co.AM': 'სომხეთი', 'co.GE': 'საქართველო', 'co.cash': 'ნაღდი ფულით მიღებისას', 'co.cashText': 'გადაუხადეთ კურიერს შეკვეთის შემოწმების შემდეგ.',
  'co.onlineSoon': 'ბარათით ონლაინ გადახდა — მალე', 'co.submit': 'შეკვეთის დადასტურება', 'co.sending': 'იგზავნება…',
  'co.required': 'შეავსეთ ველი', 'co.invalidPhone': 'შეამოწმეთ ტელეფონის ნომერი', 'co.error': 'შეკვეთის გაფორმება ვერ მოხერხდა. სცადეთ თავიდან.',
  'co.summary': 'თქვენი შეკვეთა',
  'done.title': 'გმადლობთ შეკვეთისთვის!', 'done.text': 'თქვენი შეკვეთის ნომერი', 'done.next': 'მალე დაგიკავშირდებით შეკვეთისა და მიწოდების დროის დასადასტურებლად.',
  'done.home': 'მთავარი', 'done.track': 'სტატუსის შემოწმება',
  'track.title': 'შეკვეთის სტატუსი', 'track.number': 'შეკვეთის ნომერი', 'track.phone': 'შეკვეთისას მითითებული ტელეფონი', 'track.check': 'შემოწმება',
  'track.notFound': 'შეკვეთა ვერ მოიძებნა. შეამოწმეთ ნომერი და ტელეფონი.',
  'status.new': 'ახალი', 'status.confirmed': 'დადასტურებული', 'status.shipped': 'გზაშია', 'status.delivered': 'მიწოდებულია', 'status.cancelled': 'გაუქმებულია',
  'footer.about': 'ორიგინალი სტომატოლოგიური მასალები კლინიკებისა და ექიმებისთვის. სომხეთი და საქართველო.',
  'footer.shop': 'მაღაზია', 'footer.help': 'მყიდველებს', 'footer.follow': 'სოციალური ქსელები', 'footer.rights': 'ყველა უფლება დაცულია.',
  'delivery.title': 'მიწოდება და გადახდა',
  'delivery.text': 'უფასოდ მოგაწვდით სომხეთსა და საქართველოში. შეკვეთის შემდეგ მენეჯერი დაგირეკავთ და დაადასტურებს მარაგს, ფასს და მოსახერხებელ დროს. გადახდა — ნაღდი ფულით კურიერთან მიღებისას. ბარათით ონლაინ გადახდა მალე დაემატება.',
  'notFound': 'გვერდი ვერ მოიძებნა',
  'soon.badge': 'მალე გაიხსნება',
  'soon.text': 'საიტი სატესტო რეჟიმში მუშაობს — სრული გაშვება სულ მალე. შეკვეთებს უკვე ვიღებთ: მენეჯერი ტელეფონით დაადასტურებს მარაგსა და ფასს.',
  'soon.close': 'დამალვა',
  'b2b.kicker': 'კლინიკებისა და ექიმებისთვის', 'b2b.title': 'კაბინეტის მომარაგება ზედმეტი საზრუნავის გარეშე',
  'b2b.text': 'ვმუშაობთ კერძო ექიმებთან და კლინიკებთან მთელ სომხეთსა და საქართველოში. შევარჩევთ მასალებს თქვენი პროტოკოლებისთვის და უფასოდ მოგაწვდით.',
  'b2b.1': 'პერსონალური მენეჯერი და სწრაფი პასუხები Direct-ში', 'b2b.2': 'სპეციალური პირობები მუდმივი კლიენტებისთვის', 'b2b.3': 'შეკვეთით ჩამოვიტანთ იმას, რაც კატალოგში არ არის',
  'hero.trust': 'მსოფლიო ბრენდების ორიგინალი პროდუქცია', 'cat.items': 'პროდუქტი',
  'nav.account': 'პირადი კაბინეტი', 'stock.left': 'მარაგში დარჩა მხოლოდ {n} ცალი.', 'stock.none': 'პროდუქტი ამოიწურა',
  'p.addClinic': 'კლინიკის კალათაში', 'p.addedClinic': 'დაემატა კლინიკის კალათას',
  'pv.title': 'დაადასტურეთ ტელეფონის ნომერი', 'pv.text': 'საჭიროა ერთხელ, პირველ შეკვეთამდე. გამოგიგზავნით SMS-ს 6-ნიშნა კოდით.',
  'pv.send': 'კოდის მიღება', 'pv.sent': 'კოდი გაიგზავნა', 'pv.resend': 'ხელახლა გაგზავნა', 'pv.code': 'SMS კოდი', 'pv.verify': 'დადასტურება',
  'pv.dev': 'ლოკალური რეჟიმი: SMS არ იგზავნება, თქვენი კოდია', 'pv.done': 'ნომერი დადასტურებულია:',
  'pv.invalid': 'არასწორი კოდი. დარჩენილი მცდელობები: {n}', 'pv.wait': 'ახალი კოდის მოთხოვნა შეგიძლიათ {n} წამში.',
  'pv.code_expired': 'კოდს ვადა გაუვიდა. მოითხოვეთ ახალი.', 'pv.too_many_attempts': 'ძალიან ბევრი არასწორი მცდელობა. მოითხოვეთ ახალი კოდი.',
  'pv.no_active_code': 'ჯერ მოითხოვეთ კოდი.', 'pv.phone_taken': 'ეს ნომერი უკვე დადასტურებულია სხვა ანგარიშით.',
  'pv.already_verified': 'ეს ნომერი უკვე დადასტურებულია.',
  'st.NEW': 'ნომერი არ არის დადასტურებული', 'st.VERIFIED': 'ნომერი დადასტურებულია',
  'co.clinicHint': 'შევსებულია პროფილიდან. ცვლილებები მხოლოდ ამ შეკვეთაში შეინახება, პროფილი არ შეიცვლება.',
  'qa.title': 'უკვე გაქვთ ანგარიში? შედით შეკვეთის გასაფორმებლად', 'qa.text': 'ტელეფონი, კლინიკა და მისამართი პროფილიდან შეივსება, შეკვეთა კი პირად კაბინეტში შეინახება.',
  'qa.login': 'შესვლა', 'qa.register': 'ანგარიშის შექმნა', 'qa.loginPh': 'E-mail ან ტელეფონი', 'qa.password': 'პაროლი', 'qa.newPassword': 'პაროლი (მინ. 8 სიმბოლო)',
  'qa.loginBtn': 'შესვლა', 'qa.registerBtn': 'რეგისტრაცია', 'qa.badLogin': 'არასწორი ლოგინი ან პაროლი.',
  'qa.phoneTaken': 'ამ ნომრით ანგარიში უკვე არსებობს. შესასვლელად შეიყვანეთ პაროლი, ხელახლა რეგისტრაცია საჭირო არ არის.',
  'qa.emailTaken': 'ამ e-mail-ით ანგარიში უკვე არსებობს. შესასვლელად შეიყვანეთ პაროლი.',
  'qa.guest': 'ან გააფორმეთ შეკვეთა რეგისტრაციის გარეშე: უბრალოდ შეავსეთ ქვემოთ მოცემული ფორმა.',
  'qa.f.name': 'მიუთითეთ სახელი.', 'qa.f.phone': 'მიუთითეთ სწორი ტელეფონის ნომერი.', 'qa.f.email': 'მიუთითეთ სწორი e-mail.', 'qa.f.password': 'პაროლი: მინიმუმ 8 სიმბოლო.',
  'qa.signedIn': 'შესული ხართ როგორც', 'acc.loginPh': 'E-mail ან ტელეფონი',
});
Object.assign(ru, { 'co.cityAM': 'Ереван', 'co.cityGE': 'Тбилиси' });
Object.assign(en, { 'co.cityAM': 'Yerevan', 'co.cityGE': 'Tbilisi' });
Object.assign(hy, { 'co.cityAM': 'Երևան', 'co.cityGE': 'Թբիլիսի' });
Object.assign(ka, { 'co.cityAM': 'ერევანი', 'co.cityGE': 'თბილისი' });
Object.assign(ru, { 'adm.panel': 'Админ-панель', 'adm.logout': 'Выйти' });
Object.assign(en, { 'adm.panel': 'Admin panel', 'adm.logout': 'Sign out' });
Object.assign(hy, { 'adm.panel': 'Ադմին վահանակ', 'adm.logout': 'Ելք' });
Object.assign(ka, { 'adm.panel': 'ადმინ-პანელი', 'adm.logout': 'გასვლა' });
