package com.stommarket24.config;

import com.stommarket24.domain.Category;
import com.stommarket24.domain.Product;
import com.stommarket24.domain.Spec;
import com.stommarket24.repo.CategoryRepository;
import com.stommarket24.repo.ProductRepository;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Georgian texts for the starter catalog, plus the Armenian texts the starter catalog was missing.
 * Runs at every start and only fills EMPTY fields, so anything typed in the admin panel is never overwritten.
 * Machine translation: worth a review by a native speaker (the admin panel has a tab for each language).
 */
final class CatalogTranslations {
    private CatalogTranslations() {}

    private static final Map<String, String> CATEGORY_KA = Map.ofEntries(
            Map.entry("endodontics", "ენდოდონტია"),
            Map.entry("composites", "კომპოზიტები"),
            Map.entry("composite-tints", "კომპოზიტის საღებავები"),
            Map.entry("adhesives", "ადჰეზივები"),
            Map.entry("whitening", "გათეთრება"),
            Map.entry("impression", "ანაბეჭდის მასალები"),
            Map.entry("cements", "ცემენტები"),
            Map.entry("apex-locators", "აპექსლოკატორები"),
            Map.entry("handpieces", "ბუნიკები"),
            Map.entry("orthodontics", "ორთოდონტია"),
            Map.entry("photo", "დენტალური ფოტოგრაფია"),
            Map.entry("disinfection", "დეზინფექცია"),
            Map.entry("books", "წიგნები"));

    /** Product slug -> {name, short, description}. */
    private static final Map<String, String[]> PRODUCT_KA = Map.ofEntries(
            Map.entry("ah-plus", new String[]{"AH Plus — არხების სილერი",
                    "ეპოქსიდური ფისის ბაზაზე დამზადებული სილერი ფესვის არხების მუდმივი დაბჟენისთვის.",
                    "მსოფლიოში ერთ-ერთი ყველაზე შესწავლილი ენდოდონტიური სილერი. ორი პასტა (ეპოქსიდური და ამინური) ირევა თანაბარი მოცულობით. რენტგენკონტრასტულია."}),
            Map.entry("ah-temp-kit", new String[]{"AH Temp — ნაკრები",
                    "დროებითი პასტა კალციუმის ჰიდროქსიდის ბაზაზე: 4 შპრიცი × 0,75 მლ, 20 წვერი.",
                    "Dentsply Sirona-ს AH Temp ნაკრები ფესვის არხების დროებითი შევსებისთვის ვიზიტებს შორის."}),
            Map.entry("philips-zoom-whitening-kit", new String[]{"Philips Zoom — ნაკრები კაბინეტში გათეთრებისთვის",
                    "ორიგინალი Philips Zoom ქარხნულ შეფუთვაში, ვარგისიანობის ახალი ვადებით.",
                    "მკაცრად ორიგინალი Philips Zoom-ის პროდუქცია. ქარხნული შეფუთვა, პლომბები ხელუხლებელია. იმპორტირებული, გამოუყენებელი. ვარგისიანობის ახალი ვადები (მოთხოვნით)."}),
            Map.entry("philips-zoom-4-whitespeed", new String[]{"Philips Zoom 4 WhiteSpeed — ნაკრები",
                    "გათეთრება 8 ტონამდე ერთ პროცედურაში, ცივი LED შუქი.",
                    "ZOOM 4 ნათურა კბილებს ერთ პროცედურაში 8 ტონამდე ათეთრებს. შესაფერისია მომატებული მგრძნობელობის მქონე პაციენტებისთვის. შედეგი სულ მცირე ერთი წელი ნარჩუნდება. ცივი LED შუქი გამორიცხავს კბილისა და ღრძილების გადახურებას. არათხელებს და არ აზიანებს მინანქარს."}),
            Map.entry("philips-zoom-4-ch-double-kit", new String[]{"Philips Zoom 4 WhiteSpeed + Zoom CH Double Kit",
                    "ნაკრები კაბინეტში გათეთრებისთვის (ნიდერლანდები / აშშ).",
                    "Philips Zoom 4 WhiteSpeed და Zoom CH Double Kit — ორი ნაკრები კაბინეტში გათეთრების პროცედურებისთვის."}),
            Map.entry("estelite-color", new String[]{"Estelite Color — კომპოზიტის საღებავი",
                    "დენადი, სინათლით გამყარებადი მასალა რესტავრაციის ფერის ინდივიდუალიზაციისთვის.",
                    "ESTELITE COLOR — დენადი, სინათლით გამყარებადი მასალა კომპოზიტით შესრულებული პირდაპირი და არაპირდაპირი რესტავრაციებისთვის ინდივიდუალური ფერის მისაცემად."}),
            Map.entry("optishade", new String[]{"OptiShade — უნივერსალური კომპოზიტი",
                    "უნივერსალური კომპოზიტების ოპტიმიზებული სისტემა: სულ სამი ფერი.",
                    "OptiShade — უნივერსალური კომპოზიტების ოპტიმიზებული სისტემა. სამი ფერი რესტავრაციის გასამარტივებლად."}),
            Map.entry("harmonize", new String[]{"Harmonize — ნანოჰიბრიდული კომპოზიტი",
                    "უნივერსალური ნანოჰიბრიდული კომპოზიტი ART ტექნოლოგიით.",
                    "Harmonize — ახალი თაობის უნივერსალური ნანოჰიბრიდული კომპოზიტი, შექმნილი ადაპტური რეაგირების ტექნოლოგიით ART (Adaptive Response Technology)."}),
            Map.entry("optibond-fl", new String[]{"OptiBond FL — ადჰეზიური სისტემა",
                    "პრაიმერი 8 მლ, ადჰეზივი 8 მლ, ეჩინგ-გელი 3 გ, აქსესუარები.",
                    "Kerr-ის ადჰეზიური სისტემა OptiBond FL: OptiBond FL პრაიმერი 8 მლ, OptiBond FL ადჰეზივი 8 მლ, 1 × 3 გ ეჩინგ-გელი, აქსესუარები."}),
            Map.entry("modeling-resin", new String[]{"Modeling Resin — მოდელირების სითხე, 10 მლ",
                    "მოდელირების ფისოვანი სითხე კომპოზიტთან სამუშაოდ.",
                    "Modeling Resin (10 მლ) — მოდელირების ფისოვანი სითხე, რომელიც აადვილებს კომპოზიტური რესტავრაციების მოდელირებას."}),
            Map.entry("speedex-kit", new String[]{"Speedex — ანაბეჭდის მასალის ნაკრები",
                    "C-სილიკონის ანაბეჭდის მასალა: ბაზა, კორექტორი და აქტივატორი.",
                    "Coltene-ის Speedex ანაბეჭდის მასალის ნაკრები ზუსტი ანაბეჭდების მისაღებად."}));

    /** Armenian texts the starter catalog left empty. Slug -> {name, short, description}. */
    private static final Map<String, String[]> PRODUCT_HY = Map.ofEntries(
            Map.entry("ah-temp-kit", new String[]{null,
                    "Ժամանակավոր մածուկ կալցիումի հիդրօքսիդի հիմքով՝ 4 ներարկիչ × 0,75 մլ, 20 ծայրադիր։",
                    "Dentsply Sirona-ի AH Temp հավաքածուն՝ արմատախողովակների ժամանակավոր լցման համար այցելությունների միջև։"}),
            Map.entry("philips-zoom-whitening-kit", new String[]{null,
                    "Օրիգինալ Philips Zoom՝ գործարանային փաթեթավորմամբ, թարմ պիտանելիության ժամկետներով։",
                    "Խիստ օրիգինալ Philips Zoom արտադրանք։ Գործարանային փաթեթավորում, կնիքներն անվնաս են։ Ներմուծված, չօգտագործված։ Պիտանելիության թարմ ժամկետներ (ըստ հարցման)։"}),
            Map.entry("philips-zoom-4-whitespeed", new String[]{null,
                    "Սպիտակեցում մինչև 8 տոնով մեկ պրոցեդուրայում, սառը LED լույս։",
                    "ZOOM 4 լամպը թույլ է տալիս ատամները սպիտակեցնել մինչև 8 տոնով մեկ պրոցեդուրայում։ Հարմար է բարձր զգայունությամբ պացիենտների համար։ Արդյունքը պահպանվում է առնվազն մեկ տարի։ Սառը LED լույսը բացառում է ատամի և լնդերի գերտաքացումը։ Չի բարակեցնում և չի վնասում էմալը։"}),
            Map.entry("philips-zoom-4-ch-double-kit", new String[]{"Philips Zoom 4 WhiteSpeed + Zoom CH Double Kit",
                    "Կաբինետային սպիտակեցման հավաքածու (Նիդերլանդներ / ԱՄՆ)։",
                    "Philips Zoom 4 WhiteSpeed և Zoom CH Double Kit՝ երկու հավաքածու կաբինետային սպիտակեցման պրոցեդուրաների համար։"}),
            Map.entry("estelite-color", new String[]{"Estelite Color — ներկ կոմպոզիտների համար",
                    "Հոսուն, լույսով պնդացող նյութ՝ վերականգնման երանգն անհատականացնելու համար։",
                    "ESTELITE COLOR — հոսուն, լույսով պնդացող նյութ՝ կոմպոզիտով ուղղակի և անուղղակի վերականգնումներին անհատական երանգ հաղորդելու համար։"}),
            Map.entry("optishade", new String[]{"OptiShade — ունիվերսալ կոմպոզիտ",
                    "Ունիվերսալ կոմպոզիտների օպտիմալացված համակարգ՝ ընդամենը երեք երանգ։",
                    "OptiShade — ունիվերսալ կոմպոզիտների օպտիմալացված համակարգ։ Երեք երանգ՝ վերականգնումը պարզեցնելու համար։"}),
            Map.entry("harmonize", new String[]{"Harmonize — նանոհիբրիդային կոմպոզիտ",
                    "Ունիվերսալ նանոհիբրիդային կոմպոզիտ ART տեխնոլոգիայով։",
                    "Harmonize — նոր սերնդի ունիվերսալ նանոհիբրիդային կոմպոզիտ՝ ստեղծված ադապտիվ արձագանքի ART (Adaptive Response Technology) տեխնոլոգիայով։"}),
            Map.entry("optibond-fl", new String[]{"OptiBond FL — ադհեզիվ համակարգ",
                    "Պրայմեր 8 մլ, ադհեզիվ 8 մլ, խածատման գել 3 գ, պարագաներ։",
                    "Kerr-ի OptiBond FL ադհեզիվ համակարգ՝ OptiBond FL պրայմեր 8 մլ, OptiBond FL ադհեզիվ 8 մլ, 1 × 3 գ խածատման գել, պարագաներ։"}),
            Map.entry("modeling-resin", new String[]{"Modeling Resin — մոդելավորման հեղուկ, 10 մլ",
                    "Մոդելավորման խեժային հեղուկ՝ կոմպոզիտի հետ աշխատելու համար։",
                    "Modeling Resin (10 մլ)՝ մոդելավորման խեժային հեղուկ, որը հեշտացնում է կոմպոզիտային վերականգնումների մոդելավորումը։"}),
            Map.entry("speedex-kit", new String[]{"Speedex — դրոշմանյութի հավաքածու",
                    "C-սիլիկոնային դրոշմանյութ՝ հիմք, կորեկտոր և ակտիվատոր։",
                    "Coltene-ի Speedex դրոշմանյութի հավաքածու՝ ճշգրիտ դրոշմներ ստանալու համար։"}));

    /** Characteristic labels: Russian label -> Georgian. */
    private static final Map<String, String> SPEC_KA = Map.of(
            "Рабочее время", "სამუშაო დრო",
            "Отверждение", "გამყარება",
            "Фасовка", "შეფუთვა",
            "Комплект", "კომპლექტი",
            "Результат", "შედეგი");

    static int apply(CategoryRepository categories, ProductRepository products) {
        int changed = 0;
        for (Category c : categories.findAll()) {
            if (fill(c::getNameKa, c::setNameKa, CATEGORY_KA.get(c.getSlug()))) { categories.save(c); changed++; }
        }
        for (Product p : products.findAll()) {
            boolean dirty = false;
            String[] ka = PRODUCT_KA.get(p.getSlug());
            if (ka != null) {
                dirty |= fill(p::getNameKa, p::setNameKa, ka[0]);
                dirty |= fill(p::getShortKa, p::setShortKa, ka[1]);
                dirty |= fill(p::getDescKa, p::setDescKa, ka[2]);
            }
            String[] hy = PRODUCT_HY.get(p.getSlug());
            if (hy != null) {
                dirty |= fill(p::getNameHy, p::setNameHy, hy[0]);
                dirty |= fill(p::getShortHy, p::setShortHy, hy[1]);
                dirty |= fill(p::getDescHy, p::setDescHy, hy[2]);
            }
            for (Spec s : p.getSpecs()) dirty |= fill(s::getKa, s::setKa, s.getRu() == null ? null : SPEC_KA.get(s.getRu().strip()));
            if (dirty) { products.save(p); changed++; }
        }
        return changed;
    }

    private static boolean fill(Supplier<String> get, Consumer<String> set, String value) {
        if (value == null || (get.get() != null && !get.get().isBlank())) return false;
        set.accept(value);
        return true;
    }
}
