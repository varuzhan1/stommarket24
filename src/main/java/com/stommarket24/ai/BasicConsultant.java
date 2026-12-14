package com.stommarket24.ai;

import com.stommarket24.domain.Product;
import com.stommarket24.domain.StockStatus;
import com.stommarket24.repo.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Free consultant without an AI model: answers common questions (delivery, payment, ordering, order status,
 * clinic accounts, contacts, prices, originals) from ready texts in the site's language and searches the catalog
 * by the words in the question. Used when no Claude API key is set.
 */
@Service
public class BasicConsultant {
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+");
    private static final int STEM = 5;

    private record Topic(String id, List<String> keys, Map<String, String> answer) {}

    private final ProductRepository products;
    private final String instagram;
    private final List<Topic> topics;

    public BasicConsultant(ProductRepository products, @Value("${app.contact.instagram:}") String instagram,
                           @Value("${app.contact.phone:}") String phone) {
        this.products = products;
        this.instagram = instagram;
        String ig = "[Instagram](" + instagram + ")" + (phone.isBlank() ? "" : ", " + phone);
        this.topics = List.of(
            new Topic("hello", List.of("привет", "здравств", "добрый", "hello", "hi", "բարև", "ողջույն", "გამარჯობ", "სალამ"), Map.of(
                "ru", "Здравствуйте! Спросите про доставку, оплату или заказ, либо напишите название материала, бренда или категории, и я найду его в каталоге.",
                "en", "Hello! Ask about delivery, payment or ordering, or type a material, brand or category and I'll find it in the catalog.",
                "hy", "Բարև Ձեզ։ Հարցրեք առաքման, վճարման կամ պատվերի մասին, կամ գրեք նյութի, բրենդի կամ կատեգորիայի անունը, և ես կգտնեմ այն կատալոգում։",
                "ka", "გამარჯობა! მკითხეთ მიწოდების, გადახდის ან შეკვეთის შესახებ, ან დაწერეთ მასალის, ბრენდის ან კატეგორიის სახელი და კატალოგში მოვძებნი.")),
            new Topic("delivery", List.of("доставк", "достав", "привез", "курьер", "сроки", "deliver", "shipping", "ship", "courier", "առաքում", "առաքմ", "առաքի", "მიწოდ", "მიტან", "კურიერ"), Map.of(
                "ru", "**Доставка бесплатная** по Армении и Грузии. После оформления заказа менеджер позвонит, подтвердит наличие, цену и удобное время доставки. Подробнее: [Доставка и оплата](/delivery.html).",
                "en", "**Delivery is free** across Armenia and Georgia. After you order, our manager calls to confirm availability, price and a convenient delivery time. More: [Delivery & payment](/delivery.html).",
                "hy", "**Առաքումն անվճար է** Հայաստանում և Վրաստանում։ Պատվերից հետո մենեջերը կզանգահարի՝ հաստատելու առկայությունը, գինը և առաքման հարմար ժամը։ Մանրամասն՝ [Առաքում և վճարում](/delivery.html)։",
                "ka", "**მიწოდება უფასოა** სომხეთსა და საქართველოში. შეკვეთის შემდეგ მენეჯერი დაგირეკავთ და დაადასტურებს მარაგს, ფასს და მიწოდების მოსახერხებელ დროს. დეტალურად: [მიწოდება და გადახდა](/delivery.html).")),
            new Topic("payment", List.of("оплат", "оплач", "платит", "налич", "карт", "pay", "payment", "cash", "card", "վճար", "կանխիկ", "քարտ", "გადახდ", "გადავიხ", "გადაიხ", "ნაღდ", "ბარათ"), Map.of(
                "ru", "Оплата **наличными курьеру** при получении, после проверки заказа. Онлайн-оплата картой появится в ближайшее время.",
                "en", "You pay **in cash to the courier** on delivery, after checking your order. Online card payment is coming soon.",
                "hy", "Վճարումը՝ **կանխիկ առաքիչին** ստանալիս, պատվերը ստուգելուց հետո։ Առցանց վճարումը քարտով շուտով կլինի։",
                "ka", "გადახდა — **ნაღდი ფულით კურიერთან** მიღებისას, შეკვეთის შემოწმების შემდეგ. ბარათით ონლაინ გადახდა მალე დაემატება.")),
            new Topic("order", List.of("заказ", "заказа", "оформ", "купить", "корзин", "order", "buy", "cart", "checkout", "պատվեր", "գնել", "զամբյուղ", "შეკვეთ", "ყიდვ", "კალათ"), Map.of(
                "ru", "Как заказать: добавьте товары в [корзину](/cart.html), затем нажмите «Оформить заказ» и укажите имя и телефон. Менеджер перезвонит и подтвердит заказ. Весь ассортимент в [каталоге](/catalog.html).",
                "en", "To order: add products to the [cart](/cart.html), then go to checkout and enter your name and phone. Our manager will call to confirm. Everything we sell is in the [catalog](/catalog.html).",
                "hy", "Ինչպես պատվիրել՝ ավելացրեք ապրանքները [զամբյուղ](/cart.html), ապա ձևակերպեք պատվերը՝ նշելով անունը և հեռախոսը։ Մենեջերը կզանգահարի և կհաստատի պատվերը։ Ամբողջ տեսականին՝ [կատալոգում](/catalog.html)։",
                "ka", "როგორ შევუკვეთოთ: დაამატეთ პროდუქცია [კალათაში](/cart.html), გააფორმეთ შეკვეთა და მიუთითეთ სახელი და ტელეფონი. მენეჯერი დაგირეკავთ და დაადასტურებს. სრული ასორტიმენტი — [კატალოგში](/catalog.html).")),
            new Topic("track", List.of("статус", "отслед", "где мой", "track", "status", "կարգավիճակ", "հետևել", "სტატუს", "თვალყურ"), Map.of(
                "ru", "Статус заказа можно проверить на странице [Статус заказа](/track.html): введите номер заказа и телефон, указанный при оформлении.",
                "en", "Check your order on the [Order status](/track.html) page: enter the order number and the phone you used.",
                "hy", "Պատվերի կարգավիճակը կարող եք ստուգել [Պատվերի կարգավիճակ](/track.html) էջում՝ մուտքագրելով պատվերի համարը և հեռախոսահամարը։",
                "ka", "შეკვეთის სტატუსი შეგიძლიათ ნახოთ გვერდზე [შეკვეთის სტატუსი](/track.html): შეიყვანეთ შეკვეთის ნომერი და ტელეფონი.")),
            new Topic("account", List.of("клиник", "кабинет", "регистр", "аккаунт", "врач", "clinic", "account", "register", "sign", "doctor", "կլինիկ", "գրանցվ", "անձնական", "բժիշկ", "კლინიკ", "რეგისტრ", "კაბინეტ", "ექიმ"), Map.of(
                "ru", "В [личном кабинете](/account.html) видны ваши заказы. Владелец клиники может зарегистрировать клинику, пригласить своих врачей и собирать от них один общий заказ.",
                "en", "Your orders are in your [account](/account.html). A clinic owner can register the clinic, invite their doctors and collect one shared order from them.",
                "hy", "[Անձնական էջում](/account.html) երևում են Ձեր պատվերները։ Կլինիկայի սեփականատերը կարող է գրանցել կլինիկան, հրավիրել իր բժիշկներին և հավաքել մեկ ընդհանուր պատվեր։",
                "ka", "[პირად კაბინეტში](/account.html) ჩანს თქვენი შეკვეთები. კლინიკის მფლობელს შეუძლია დაარეგისტრიროს კლინიკა, მოიწვიოს ექიმები და შეაგროვოს ერთი საერთო შეკვეთა.")),
            new Topic("price", List.of("цен", "цена", "стоим", "сколько", "дорог", "скидк", "price", "cost", "how much", "discount", "գին", "արժե", "զեղչ", "ფას", "ღირ", "ფასდაკლ"), Map.of(
                "ru", "Цены указаны в карточках товаров в [каталоге](/catalog.html). Цену товаров «по запросу» менеджер подтвердит по телефону после оформления заказа.",
                "en", "Prices are on the product pages in the [catalog](/catalog.html). For \"price on request\" items our manager confirms the price by phone after you order.",
                "hy", "Գները նշված են ապրանքների էջերում՝ [կատալոգում](/catalog.html)։ «Ըստ հարցման» գները մենեջերը կհաստատի հեռախոսով։",
                "ka", "ფასები მითითებულია პროდუქტის გვერდებზე [კატალოგში](/catalog.html). „მოთხოვნით“ ფასს მენეჯერი ტელეფონით დაადასტურებს.")),
            new Topic("original", List.of("оригинал", "подделк", "срок годн", "original", "genuine", "fake", "expiry", "օրիգինալ", "կեղծ", "ორიგინალ", "ყალბ"), Map.of(
                "ru", "Мы продаём **только оригинальную продукцию** мировых брендов и проверяем срок годности перед отправкой.",
                "en", "We sell **only original products** from global brands and check the expiry date before shipping.",
                "hy", "Մենք վաճառում ենք **միայն օրիգինալ արտադրանք** համաշխարհային բրենդներից և ստուգում ենք պիտանիության ժամկետը առաքումից առաջ։",
                "ka", "ვყიდით **მხოლოდ ორიგინალ პროდუქციას** მსოფლიო ბრენდებისგან და გაგზავნამდე ვამოწმებთ ვარგისიანობის ვადას.")),
            new Topic("contacts", List.of("контакт", "телефон", "связ", "менеджер", "инстаграм", "instagram", "contact", "phone", "manager", "կապ", "հեռախոս", "մենեջեր", "კონტაქტ", "ტელეფონ", "მენეჯერ"), Map.of(
                "ru", "Связаться с нами: " + ig + ". Или оставьте номер в форме «Не нашли нужный материал?» на [главной странице](/#callback), и менеджер перезвонит.",
                "en", "Contact us: " + ig + ". Or leave your number in the \"Can't find a material?\" form on the [home page](/#callback) and our manager will call you back.",
                "hy", "Կապ մեզ հետ՝ " + ig + "։ Կամ թողեք Ձեր համարը [գլխավոր էջի](/#callback) ձևում, և մենեջերը կզանգահարի։",
                "ka", "დაგვიკავშირდით: " + ig + ". ან დაგვიტოვეთ ნომერი [მთავარ გვერდზე](/#callback) ფორმაში და მენეჯერი დაგირეკავთ.")));
    }

    private static final Map<String, String> FOUND = Map.of(
        "ru", "Вот что нашлось в каталоге:", "en", "Here's what I found in the catalog:",
        "hy", "Ահա թե ինչ գտա կատալոգում՝", "ka", "აი, რა ვიპოვე კატალოგში:");
    private static final Map<String, String> MISS = Map.of(
        "ru", "Я автоматический помощник: отвечаю на вопросы о доставке, оплате и заказе и ищу товары в каталоге. Напишите название материала, бренда или категории (например, «композит», «Kerr», «эндодонтия»). Если нужного нет, оставьте номер в форме «Не нашли нужный материал?» на [главной странице](/#callback): найдём и привезём под заказ.",
        "en", "I'm an automatic assistant: I answer questions about delivery, payment and ordering and search the catalog. Type a material, brand or category (for example \"composite\", \"Kerr\", \"endodontics\"). If we don't have it, leave your number in the \"Can't find a material?\" form on the [home page](/#callback) and we'll source it for you.",
        "hy", "Ես ավտոմատ օգնական եմ՝ պատասխանում եմ առաքման, վճարման և պատվերի մասին հարցերին և որոնում եմ ապրանքներ կատալոգում։ Գրեք նյութի, բրենդի կամ կատեգորիայի անունը (օրինակ՝ «կոմպոզիտ», «Kerr»)։ Եթե անհրաժեշտը չկա, թողեք Ձեր համարը [գլխավոր էջի](/#callback) ձևում, և մենք կգտնենք այն։",
        "ka", "მე ავტომატური ასისტენტი ვარ: ვპასუხობ კითხვებს მიწოდების, გადახდისა და შეკვეთის შესახებ და ვეძებ პროდუქციას კატალოგში. დაწერეთ მასალის, ბრენდის ან კატეგორიის სახელი (მაგ. „კომპოზიტი“, „Kerr“). თუ საჭირო არ გვაქვს, დაგვიტოვეთ ნომერი [მთავარ გვერდზე](/#callback) და შეკვეთით ჩამოვიტანთ.");
    private static final Map<String, String> ON_REQUEST = Map.of("ru", "цена по запросу", "en", "price on request", "hy", "գինը՝ ըստ հարցման", "ka", "ფასი მოთხოვნით");
    private static final Map<String, String> ON_ORDER = Map.of("ru", "под заказ", "en", "on order", "hy", "պատվերով", "ka", "შეკვეთით");
    private static final Map<String, String> OUT = Map.of("ru", "нет в наличии", "en", "out of stock", "hy", "առկա չէ", "ka", "არ არის მარაგში");

    @Transactional(readOnly = true)
    public String reply(String lang, String question) {
        String l = FOUND.containsKey(lang) ? lang : "ru";
        String q = question.toLowerCase(Locale.ROOT);
        Set<String> stems = stems(q);

        List<String> parts = new ArrayList<>();
        List<Topic> hit = topics.stream().filter(t -> !t.id().equals("hello") && matches(t, q, stems)).limit(2).toList();
        for (Topic t : hit) parts.add(t.answer().get(l));

        List<Product> found = search(stems);
        if (!found.isEmpty()) {
            StringBuilder sb = new StringBuilder(FOUND.get(l)).append('\n');
            for (Product p : found) sb.append("- ").append(line(p, l)).append('\n');
            parts.add(sb.toString().trim());
        }
        if (parts.isEmpty()) {
            Topic hello = topics.get(0);
            parts.add(matches(hello, q, stems) && stems.size() <= 3 ? hello.answer().get(l) : MISS.get(l));
        }
        return String.join("\n\n", parts);
    }

    private static boolean matches(Topic t, String q, Set<String> stems) {
        for (String k : t.keys()) {
            if (k.contains(" ")) { if (q.contains(k)) return true; continue; }
            String ks = k.length() > STEM ? k.substring(0, STEM) : k;
            for (String s : stems) {
                if (k.length() <= 3 ? s.equals(k) : s.startsWith(ks) || (s.length() >= 4 && ks.startsWith(s))) return true;
            }
        }
        return false;
    }

    private List<Product> search(Set<String> stems) {
        // Short words ("для", "the", "и") match too much; keep them only in a one- or two-word query (a brand like "3M", "AH").
        boolean shortQuery = stems.size() <= 2;
        List<String> useful = stems.stream().filter(s -> s.length() >= 4 || (shortQuery && s.length() >= 2) || s.chars().anyMatch(Character::isDigit)).toList();
        if (useful.isEmpty()) return List.of();
        record Scored(Product p, int score) {}
        List<Scored> scored = new ArrayList<>();
        for (Product p : products.findByActiveTrue()) {
            Set<String> strong = stems(String.join(" ", nz(p.getNameRu()), nz(p.getNameEn()), nz(p.getNameHy()), nz(p.getNameKa()),
                    p.getBrand() == null ? "" : p.getBrand().getName(),
                    p.getCategory() == null ? "" : String.join(" ", nz(p.getCategory().getNameRu()), nz(p.getCategory().getNameEn()),
                            nz(p.getCategory().getNameHy()), nz(p.getCategory().getNameKa()))).toLowerCase(Locale.ROOT));
            Set<String> weak = stems(String.join(" ", nz(p.getShortRu()), nz(p.getShortEn()), nz(p.getShortHy()), nz(p.getShortKa())).toLowerCase(Locale.ROOT));
            int score = 0;
            for (String s : useful) {
                if (strong.contains(s)) score += 3;
                else if (s.length() >= 4 && weak.contains(s)) score += 1;
            }
            if (score >= 3) scored.add(new Scored(p, score));
        }
        scored.sort(Comparator.comparingInt(Scored::score).reversed());
        return scored.stream().limit(5).map(Scored::p).toList();
    }

    private String line(Product p, String l) {
        String name = switch (l) { case "hy" -> p.getNameHy(); case "en" -> p.getNameEn(); case "ka" -> p.getNameKa(); default -> p.getNameRu(); };
        if (name == null || name.isBlank()) name = p.getNameRu();
        String s = "[" + name.replace("[", "(").replace("]", ")") + "](/product.html?slug=" + p.getSlug() + ")";
        s += " — " + (p.getPrice() == null ? ON_REQUEST.get(l) : String.format(Locale.ROOT, "%,d ֏", p.getPrice()).replace(',', ' '));
        if (p.getStock() == StockStatus.on_order) s += ", " + ON_ORDER.get(l);
        else if (p.getStock() == StockStatus.out || (p.getStockQty() != null && p.getStockQty() <= 0)) s += ", " + OUT.get(l);
        return s;
    }

    /** Word stems: the first few letters of each word, so "композиты" and "композит" or "эндодонтии" and "эндодонтия" meet. */
    static Set<String> stems(String text) {
        Set<String> out = new LinkedHashSet<>();
        Matcher m = WORD.matcher(text);
        while (m.find()) {
            String w = m.group();
            out.add(w.length() > STEM ? w.substring(0, STEM) : w);
        }
        return out;
    }

    private static String nz(String s) { return s == null ? "" : s; }
}
