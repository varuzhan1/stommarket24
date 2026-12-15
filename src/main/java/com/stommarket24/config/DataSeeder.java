package com.stommarket24.config;

import com.stommarket24.domain.*;
import com.stommarket24.repo.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Fills an empty database with the starter catalog taken from the @stommarket24_ Instagram account
 * and creates the admin account. Prices are not published on Instagram, so they start empty
 * ("price on request") and are set in the admin panel.
 */
@Component
public class DataSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String IG = "https://www.instagram.com/stommarket24_";

    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final ProductRepository products;
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(CategoryRepository categories, BrandRepository brands, ProductRepository products, AppUserRepository users,
                      PasswordEncoder encoder,
                      @Value("${app.admin.email}") String adminEmail, @Value("${app.admin.password}") String adminPassword) {
        this.categories = categories; this.brands = brands; this.products = products; this.users = users;
        this.encoder = encoder; this.adminEmail = adminEmail; this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedAdmin();
        if (categories.count() == 0) seedCatalog();
        int translated = CatalogTranslations.apply(categories, products);
        if (translated > 0) log.info("Catalog translations filled in for {} categories/products", translated);
    }

    /**
     * The first admin: an ordinary store account with the ADMIN role. Only when nobody holds the role yet, and never by
     * promoting an existing account (whoever registered that e-mail would get the admin panel).
     */
    private void seedAdmin() {
        if (users.existsWithRole(Role.ADMIN)) return;
        String email = adminEmail.strip().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            log.warn("No admin account, and {} already belongs to a store user: not promoting it. Set ADMIN_EMAIL to a free login.", email);
            return;
        }
        AppUser admin = new AppUser(email, encoder.encode(adminPassword), "Администратор", null, AccountType.CUSTOMER);
        admin.grantRole(Role.ADMIN);
        users.save(admin);
        log.info("Admin account created: {} (password from app.admin.password)", email);
    }

    private void seedCatalog() {
        int i = 0;
        for (String[] c : new String[][]{
                {"endodontics", "Эндодонтия", "Էնդոդոնտիա", "Endodontics", "root"},
                {"composites", "Композиты", "Կոմպոզիտներ", "Composites", "tooth"},
                {"composite-tints", "Красители для композитов", "Կոմպոզիտի ներկեր", "Composite tints", "palette"},
                {"adhesives", "Адгезивы", "Ադհեզիվներ", "Adhesives", "drop"},
                {"whitening", "Отбеливание", "Սպիտակեցում", "Whitening", "sparkle"},
                {"impression", "Слепочные материалы", "Դրոշմանյութեր", "Impression materials", "layers"},
                {"cements", "Цементы", "Ցեմենտներ", "Cements", "flask"},
                {"apex-locators", "Апекслокаторы", "Ապեքսլոկատորներ", "Apex locators", "gauge"},
                {"handpieces", "Наконечники", "Ծայրադիրներ", "Handpieces", "tool"},
                {"orthodontics", "Ортодонтия", "Օրթոդոնտիա", "Orthodontics", "brace"},
                {"photo", "Для фотопротокола", "Լուսանկարման համար", "Dental photography", "camera"},
                {"disinfection", "Дезинфекция", "Ախտահանում", "Disinfection", "shield"},
                {"books", "Книги", "Գրքեր", "Books", "book"}}) {
            categories.save(new Category(c[0], c[1], c[2], c[3], c[4], i++));
        }
        brands.saveAll(List.of(
                new Brand("dentsply-sirona", "Dentsply Sirona", "USA"),
                new Brand("philips", "Philips", "Netherlands"),
                new Brand("tokuyama", "Tokuyama", "Japan"),
                new Brand("kerr", "Kerr", "USA"),
                new Brand("coltene", "Coltene", "Switzerland")));

        Product ah = product("ah-plus", "endodontics", "dentsply-sirona", "/p/DgkJjoCDeLj/", true, true,
                new String[]{"AH Plus — силер для каналов", "AH Plus — արմատախողովակային սիլեր", "AH Plus — root canal sealer"},
                new String[]{"Силер на основе эпоксидной смолы для постоянного пломбирования корневых каналов.",
                        "Էպօքսիդային խեժի հիմքով սիլեր՝ արմատախողովակների մշտական լցման համար։",
                        "Epoxy resin–based sealer for permanent root canal obturation."},
                new String[]{"Один из самых изученных эндодонтических силеров в мире. Две пасты (эпоксидная и аминная) смешиваются в равных объёмах. Рентгеноконтрастный.",
                        "Աշխարհում ամենաշատ ուսումնասիրված էնդոդոնտիկ սիլերներից մեկը։ Երկու մածուկ (էպօքսիդային և ամինային), խառնվում են հավասար ծավալներով։ Ռենտգենակոնտրաստ է։",
                        "One of the most researched endodontic sealers in the world. Two pastes (epoxide and amine), mixed in equal volumes. Radiopaque."});
        ah.getSpecs().addAll(List.of(
                new Spec("Рабочее время", "Աշխատանքային ժամանակ", "Working time", "~4 ч / h"),
                new Spec("Отверждение", "Պնդացում", "Setting", "24 ч / h"),
                new Spec("Фасовка", "Փաթեթավորում", "Pack", "4 мл + 4 мл")));

        Product temp = product("ah-temp-kit", "endodontics", "dentsply-sirona", "/p/DXe7U4FkQhh/", false, false,
                new String[]{"AH Temp — набор", "AH Temp — հավաքածու", "AH Temp — kit"},
                new String[]{"Временная паста на основе гидроксида кальция: 4 шприца × 0,75 мл, 20 насадок.", null,
                        "Calcium hydroxide temporary paste: 4 syringes × 0.75 ml, 20 tips."},
                new String[]{"Набор AH Temp от Dentsply Sirona для временного заполнения корневых каналов между посещениями.", null,
                        "AH Temp by Dentsply Sirona for temporary root canal filling between visits."});
        temp.getSpecs().add(new Spec("Комплект", "Կազմ", "Contents", "4 × 0,75 ml + 20 tips"));

        product("philips-zoom-whitening-kit", "whitening", "philips", "/reel/DXfBKgmkUk7/", true, false,
                new String[]{"Philips Zoom — набор для кабинетного отбеливания", "Philips Zoom — կաբինետային սպիտակեցման հավաքածու", "Philips Zoom — in-office whitening kit"},
                new String[]{"Оригинальная продукция Philips Zoom в заводской упаковке, свежие сроки годности.", null,
                        "Original Philips Zoom kit, sealed factory packaging, fresh expiry dates."},
                new String[]{"Строго оригинальная продукция Philips Zoom. Заводская упаковка, пломбы сохранены. Импортный товар, не использовался. Срок годности — свежие (по запросу).", null,
                        "Strictly original Philips Zoom product. Factory packaging with seals intact. Imported, unused. Fresh expiry dates on request."});

        Product zoom4 = product("philips-zoom-4-whitespeed", "whitening", "philips", "/reel/DXe_yDYkbfk/", true, false,
                new String[]{"Philips Zoom 4 WhiteSpeed — набор", "Philips Zoom 4 WhiteSpeed — հավաքածու", "Philips Zoom 4 WhiteSpeed — kit"},
                new String[]{"Отбеливание до 8 тонов за одну процедуру, холодный LED-свет.", null, "Up to 8 shades whiter in one session, cool LED light."},
                new String[]{"Лампа ZOOM 4 позволяет отбелить зубы до 8 тонов за одну процедуру. Подходит для пациентов с повышенной чувствительностью. Результат держится минимум год. Холодный светодиодный источник света исключает перегрев зуба и дёсен. Не истончает и не повреждает эмаль.", null,
                        "The ZOOM 4 lamp whitens teeth by up to 8 shades in a single session. Suitable for sensitive patients. Results last at least a year. Cool LED light prevents overheating of teeth and gums. Does not thin or damage enamel."});
        zoom4.getSpecs().add(new Spec("Результат", "Արդյունք", "Result", "до 8 тонов / up to 8 shades"));

        product("philips-zoom-4-ch-double-kit", "whitening", "philips", "/reel/DXe-66JkY1x/", false, false,
                new String[]{"Philips Zoom 4 WhiteSpeed + Zoom CH Double Kit", null, "Philips Zoom 4 WhiteSpeed + Zoom CH Double Kit"},
                new String[]{"Комплект для кабинетного отбеливания (Нидерланды / США).", null, "In-office whitening set (Netherlands / USA)."},
                new String[]{"Комплект Philips Zoom 4 WhiteSpeed и Zoom CH Double Kit — два набора для процедур кабинетного отбеливания.", null,
                        "Philips Zoom 4 WhiteSpeed together with the Zoom CH Double Kit for in-office whitening procedures."});

        product("estelite-color", "composite-tints", "tokuyama", "/reel/DXe5JOpkUL1/", false, true,
                new String[]{"Estelite Color — краситель для композитов", null, "Estelite Color — composite tint"},
                new String[]{"Текучий светоотверждаемый материал для индивидуализации оттенка реставраций.", null,
                        "Flowable light-cured tint for characterising composite restorations."},
                new String[]{"ESTELITE COLOR — текучий, светоотверждаемый материал для придания индивидуального оттенка при прямых и непрямых реставрациях композиционными материалами.", null,
                        "ESTELITE COLOR is a flowable light-cured material for individual shading of direct and indirect composite restorations."});

        product("optishade", "composites", "kerr", "/reel/DXe4UkpkShm/", true, false,
                new String[]{"OptiShade — универсальный композит", null, "OptiShade — universal composite"},
                new String[]{"Оптимизированная система универсальных композитов: всего три оттенка.", null, "Simplified universal composite system: just three shades."},
                new String[]{"OptiShade — оптимизированная система универсальных композитов. Три оттенка для оптимизации реставрации.", null,
                        "OptiShade is a simplified universal composite system with three shades covering most restorations."});

        product("harmonize", "composites", "kerr", "/reel/DXe3iqekeyo/", false, false,
                new String[]{"Harmonize — наногибридный композит", null, "Harmonize — nanohybrid composite"},
                new String[]{"Универсальный наногибридный композит с технологией ART.", null, "Universal nanohybrid composite with ART technology."},
                new String[]{"Harmonize — универсальный наногибридный композит нового поколения, созданный с помощью технологии адаптивного реагирования ART (Adaptive Response Technology).", null,
                        "Harmonize is a next-generation universal nanohybrid composite built on Adaptive Response Technology (ART)."});

        Product opti = product("optibond-fl", "adhesives", "kerr", "/reel/DXe2UYgkffI/", true, false,
                new String[]{"OptiBond FL — адгезивная система", null, "OptiBond FL — adhesive system"},
                new String[]{"Праймер 8 мл, адгезив 8 мл, протравочный гель 3 г, аксессуары.", null, "Primer 8 ml, adhesive 8 ml, etchant gel 3 g, accessories."},
                new String[]{"Адгезивная система OptiBond FL (Kerr): праймер OptiBond FL 8 мл, адгезив OptiBond FL 8 мл, 1 × 3 г протравочного геля, аксессуары.", null,
                        "OptiBond FL adhesive system by Kerr: OptiBond FL primer 8 ml, OptiBond FL adhesive 8 ml, 1 × 3 g etchant gel, accessories."});
        opti.getSpecs().add(new Spec("Комплект", "Կազմ", "Contents", "8 ml + 8 ml + 3 g"));

        product("modeling-resin", "composites", "kerr", "/reel/DXe1csHEazZ/", false, false,
                new String[]{"Modeling Resin — моделирующая жидкость, 10 мл", null, "Modeling Resin — sculpting liquid, 10 ml"},
                new String[]{"Моделирующая жидкость-смола для работы с композитом.", null, "Sculpting resin for composite layering."},
                new String[]{"Моделирующая жидкость-смола Modeling Resin (10 мл) для облегчения моделирования композитных реставраций.", null,
                        "Modeling Resin (10 ml) sculpting liquid that makes composite layering easier."});

        product("speedex-kit", "impression", "coltene", "/p/DMC992QMkHA/", false, false,
                new String[]{"Speedex — набор слепочного материала", null, "Speedex — impression material kit"},
                new String[]{"С-силиконовый слепочный материал: база, корректор и активатор.", null, "C-silicone impression material: putty, light body and activator."},
                new String[]{"Набор слепочного материала Speedex (Coltene) для получения точных оттисков.", null, "Speedex impression kit by Coltene for precise impressions."});

        log.info("Starter catalog created: {} categories, {} brands, {} products", categories.count(), brands.count(), products.count());
    }

    private Product product(String slug, String cat, String brand, String igPath, boolean featured, boolean isNew,
                            String[] name, String[] shortText, String[] desc) {
        Product p = new Product();
        p.setSlug(slug);
        p.setCategory(categories.findBySlug(cat).orElse(null));
        p.setBrand(brands.findBySlug(brand).orElse(null));
        p.setNameRu(name[0]); p.setNameHy(name[1]); p.setNameEn(name[2]);
        p.setShortRu(shortText[0]); p.setShortHy(shortText[1]); p.setShortEn(shortText[2]);
        p.setDescRu(desc[0]); p.setDescHy(desc[1]); p.setDescEn(desc[2]);
        p.setInstagramUrl(IG + igPath);
        p.setFeatured(featured); p.setNewArrival(isNew);
        return products.save(p);
    }
}
