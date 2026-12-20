package com.stommarket24.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stommarket24.domain.Category;
import com.stommarket24.domain.Product;
import com.stommarket24.domain.Spec;
import com.stommarket24.domain.StockStatus;
import com.stommarket24.repo.CategoryRepository;
import com.stommarket24.service.CatalogService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Makes the storefront visible to search engines and AI assistants.
 * <p>
 * The storefront pages are static HTML filled in by JavaScript. Many crawlers (Yandex in part, and almost
 * all AI bots) do not run JavaScript, so for the public pages this controller serves the same HTML with
 * the important parts already in it: title, description, canonical and hreflang links, Open Graph tags,
 * schema.org JSON-LD and a plain-text version of the page content inside {@code <main id="app">}.
 * The page script replaces that content as before, so visitors see no difference.
 * <p>
 * Languages: {@code ?lang=hy|ru|en|ka} selects the language (Russian by default). Also serves robots.txt,
 * sitemap.xml and llms.txt.
 */
@Hidden
@Controller
public class SeoController {
    static final List<String> LANGS = List.of("hy", "ru", "en", "ka");
    static final String DEFAULT_LANG = "ru";
    private static final MediaType HTML = new MediaType("text", "html", StandardCharsets.UTF_8);
    private static final MediaType TEXT = new MediaType("text", "plain", StandardCharsets.UTF_8);

    private static final Map<String, Map<String, String>> T = Map.of(
            "ru", Map.ofEntries(
                    Map.entry("home.title", "Stommarket24 — стоматологические материалы в Армении"),
                    Map.entry("home.desc", "Интернет-магазин оригинальных стоматологических материалов для клиник и врачей. Бесплатная доставка по Армении и Грузии, оплата при получении."),
                    Map.entry("catalog.title", "Каталог стоматологических материалов"),
                    Map.entry("catalog.desc", "Каталог оригинальных стоматологических материалов: композиты, адгезивы, эндодонтия, отбеливание и другое. Доставка по Армении и Грузии."),
                    Map.entry("category.desc", "%s — оригинальные стоматологические материалы в Stommarket24. Бесплатная доставка по Армении и Грузии."),
                    Map.entry("delivery.title", "Доставка и оплата"),
                    Map.entry("delivery.desc", "Бесплатная доставка стоматологических материалов по Армении и Грузии. Оплата наличными при получении."),
                    Map.entry("catalog", "Каталог"),
                    Map.entry("categories", "Категории"),
                    Map.entry("products", "Товары"),
                    Map.entry("price", "Цена"),
                    Map.entry("priceRequest", "Цена по запросу"),
                    Map.entry("brand", "Бренд"),
                    Map.entry("inStock", "В наличии"),
                    Map.entry("onOrder", "Под заказ"),
                    Map.entry("out", "Нет в наличии"),
                    Map.entry("contacts", "Контакты"),
                    Map.entry("loading", "Загрузка…")),
            "hy", Map.ofEntries(
                    Map.entry("home.title", "Stommarket24 — ատամնաբուժական նյութեր Հայաստանում"),
                    Map.entry("home.desc", "Օրիգինալ ատամնաբուժական նյութերի առցանց խանութ կլինիկաների և բժիշկների համար։ Անվճար առաքում Հայաստանում և Վրաստանում, վճարում ստանալիս։"),
                    Map.entry("catalog.title", "Ատամնաբուժական նյութերի կատալոգ"),
                    Map.entry("catalog.desc", "Օրիգինալ ատամնաբուժական նյութերի կատալոգ՝ կոմպոզիտներ, ադհեզիվներ, էնդոդոնտիա, սպիտակեցում և այլն։ Առաքում Հայաստանում և Վրաստանում։"),
                    Map.entry("category.desc", "%s — օրիգինալ ատամնաբուժական նյութեր Stommarket24-ում։ Անվճար առաքում Հայաստանում և Վրաստանում։"),
                    Map.entry("delivery.title", "Առաքում և վճարում"),
                    Map.entry("delivery.desc", "Ատամնաբուժական նյութերի անվճար առաքում Հայաստանում և Վրաստանում։ Վճարում կանխիկ՝ ստանալիս։"),
                    Map.entry("catalog", "Կատալոգ"),
                    Map.entry("categories", "Կատեգորիաներ"),
                    Map.entry("products", "Ապրանքներ"),
                    Map.entry("price", "Գին"),
                    Map.entry("priceRequest", "Գինը՝ ըստ հարցման"),
                    Map.entry("brand", "Բրենդ"),
                    Map.entry("inStock", "Առկա է"),
                    Map.entry("onOrder", "Պատվերով"),
                    Map.entry("out", "Առկա չէ"),
                    Map.entry("contacts", "Կոնտակտներ"),
                    Map.entry("loading", "Բեռնվում է…")),
            "en", Map.ofEntries(
                    Map.entry("home.title", "Stommarket24 — dental materials in Armenia"),
                    Map.entry("home.desc", "Online store of original dental materials for clinics and dentists. Free delivery across Armenia and Georgia, pay on delivery."),
                    Map.entry("catalog.title", "Dental materials catalog"),
                    Map.entry("catalog.desc", "Catalog of original dental materials: composites, adhesives, endodontics, whitening and more. Delivery across Armenia and Georgia."),
                    Map.entry("category.desc", "%s — original dental materials at Stommarket24. Free delivery across Armenia and Georgia."),
                    Map.entry("delivery.title", "Delivery and payment"),
                    Map.entry("delivery.desc", "Free delivery of dental materials across Armenia and Georgia. Cash payment on delivery."),
                    Map.entry("catalog", "Catalog"),
                    Map.entry("categories", "Categories"),
                    Map.entry("products", "Products"),
                    Map.entry("price", "Price"),
                    Map.entry("priceRequest", "Price on request"),
                    Map.entry("brand", "Brand"),
                    Map.entry("inStock", "In stock"),
                    Map.entry("onOrder", "On order"),
                    Map.entry("out", "Out of stock"),
                    Map.entry("contacts", "Contacts"),
                    Map.entry("loading", "Loading…")),
            "ka", Map.ofEntries(
                    Map.entry("home.title", "Stommarket24 — სტომატოლოგიური მასალები სომხეთსა და საქართველოში"),
                    Map.entry("home.desc", "ორიგინალი სტომატოლოგიური მასალების ონლაინ მაღაზია კლინიკებისა და ექიმებისთვის. უფასო მიწოდება სომხეთსა და საქართველოში, გადახდა მიღებისას."),
                    Map.entry("catalog.title", "სტომატოლოგიური მასალების კატალოგი"),
                    Map.entry("catalog.desc", "ორიგინალი სტომატოლოგიური მასალების კატალოგი: კომპოზიტები, ადჰეზივები, ენდოდონტია, გათეთრება და სხვა. მიწოდება სომხეთსა და საქართველოში."),
                    Map.entry("category.desc", "%s — ორიგინალი სტომატოლოგიური მასალები Stommarket24-ში. უფასო მიწოდება სომხეთსა და საქართველოში."),
                    Map.entry("delivery.title", "მიწოდება და გადახდა"),
                    Map.entry("delivery.desc", "სტომატოლოგიური მასალების უფასო მიწოდება სომხეთსა და საქართველოში. ნაღდი ფულით გადახდა მიღებისას."),
                    Map.entry("catalog", "კატალოგი"),
                    Map.entry("categories", "კატეგორიები"),
                    Map.entry("products", "პროდუქტები"),
                    Map.entry("price", "ფასი"),
                    Map.entry("priceRequest", "ფასი მოთხოვნით"),
                    Map.entry("brand", "ბრენდი"),
                    Map.entry("inStock", "მარაგშია"),
                    Map.entry("onOrder", "შეკვეთით"),
                    Map.entry("out", "არ არის მარაგში"),
                    Map.entry("contacts", "კონტაქტები"),
                    Map.entry("loading", "იტვირთება…")));
    private static final Map<String, String> OG_LOCALE = Map.of("ru", "ru_RU", "hy", "hy_AM", "en", "en_US", "ka", "ka_GE");

    private final CatalogService catalog;
    private final CategoryRepository categories;
    private final ObjectMapper json;
    private final String site;
    private final String instagram;
    private final String phone;
    private final String email;
    private final String city;
    private final String street;
    /** false on the local and test environments: robots.txt then forbids everything. */
    private final boolean indexing;
    private final Map<String, String> templates = new ConcurrentHashMap<>();

    public SeoController(CatalogService catalog, CategoryRepository categories, ObjectMapper json,
                         @Value("${app.site-url:https://stommarket24.shop}") String site,
                         @Value("${app.contact.instagram:https://www.instagram.com/stommarket24_/}") String instagram,
                         @Value("${app.contact.phone:}") String phone,
                         @Value("${app.contact.email:}") String email,
                         @Value("${app.contact.city:}") String city,
                         @Value("${app.contact.street:}") String street,
                         @Value("${app.seo.indexing:true}") boolean indexing) {
        this.indexing = indexing;
        this.catalog = catalog; this.categories = categories; this.json = json;
        this.site = site.replaceAll("/+$", "");
        this.instagram = instagram; this.phone = phone.strip(); this.email = email.strip();
        this.city = city.strip(); this.street = street.strip();
    }

    /* ---------------- Pages ---------------- */

    @GetMapping({"/", "/index.html"})
    ResponseEntity<String> home(@RequestParam(required = false) String lang) {
        String l = lang(lang);
        Map<String, String> t = T.get(l);
        List<Product> featured = catalog.search(null, null, List.of(), false, "popular");
        String image = featured.stream().map(Product::getImage).filter(Objects::nonNull).findFirst()
                .map(this::abs).orElse(site + "/media/hero.jpg");
        StringBuilder body = new StringBuilder()
                .append("<h1>").append(esc(t.get("home.title"))).append("</h1>")
                .append("<p>").append(esc(t.get("home.desc"))).append("</p>")
                .append(categoryLinks(l))
                .append(productList(l, featured.stream().limit(24).toList()))
                .append(contactsHtml(l));
        Page page = new Page("index.html", l, "/", Map.of(), t.get("home.title"), t.get("home.desc"), image, "website",
                List.of(organization(), website(l)), body.toString());
        return html(render(page), HttpStatus.OK);
    }

    @GetMapping("/catalog.html")
    ResponseEntity<String> catalogPage(@RequestParam(required = false) String lang,
                                       @RequestParam(required = false) String category) {
        String l = lang(lang);
        Map<String, String> t = T.get(l);
        Optional<Category> cat = category == null ? Optional.empty() : categories.findBySlug(category);
        List<Product> items = catalog.search(null, cat.map(Category::getSlug).orElse(null), List.of(), false, "popular");
        String title, desc, h1;
        Map<String, String> params;
        List<Object> ld = new ArrayList<>();
        if (cat.isPresent()) {
            h1 = name(cat.get(), l);
            title = h1 + " — Stommarket24";
            desc = String.format(t.get("category.desc"), h1);
            params = Map.of("category", cat.get().getSlug());
            ld.add(breadcrumbs(l, List.of(
                    Map.entry(t.get("catalog"), url("/catalog.html", Map.of(), l)),
                    Map.entry(h1, url("/catalog.html", params, l)))));
        } else {
            h1 = t.get("catalog.title");
            title = h1 + " — Stommarket24";
            desc = t.get("catalog.desc");
            params = Map.of();
        }
        ld.add(itemList(l, items));
        String body = "<h1>" + esc(h1) + "</h1><p>" + esc(desc) + "</p>" + categoryLinks(l) + productList(l, items);
        String image = items.stream().map(Product::getImage).filter(Objects::nonNull).findFirst()
                .map(this::abs).orElse(site + "/media/hero.jpg");
        Page page = new Page("catalog.html", l, "/catalog.html", params, title, desc, image, "website", ld, body);
        return html(render(page), category != null && cat.isEmpty() ? HttpStatus.NOT_FOUND : HttpStatus.OK);
    }

    @GetMapping("/product.html")
    ResponseEntity<String> productPage(@RequestParam(required = false) String lang,
                                       @RequestParam(required = false) String slug) {
        String l = lang(lang);
        Map<String, String> t = T.get(l);
        Optional<Product> found = slug == null ? Optional.empty() : catalog.bySlug(slug);
        if (found.isEmpty()) {
            Page page = new Page("product.html", l, "/catalog.html", Map.of(), "Stommarket24", t.get("home.desc"),
                    site + "/media/hero.jpg", "website", List.of(), "");
            return html(render(page).replace("<head>", "<head>\n  <meta name=\"robots\" content=\"noindex\">"), HttpStatus.NOT_FOUND);
        }
        Product p = found.get();
        String name = name(p, l);
        String shortText = firstNonBlank(pick(p::getShortRu, p::getShortHy, p::getShortEn, p::getShortKa, l), pick(p::getDescRu, p::getDescHy, p::getDescEn, p::getDescKa, l));
        String desc = trim((p.getBrand() == null ? "" : p.getBrand().getName() + " — ") + name + ". "
                + firstNonBlank(shortText, t.get("home.desc")), 300);
        Map<String, String> params = Map.of("slug", p.getSlug());
        String self = url("/product.html", params, l);
        String image = p.getImage() == null ? site + "/media/hero.jpg" : abs(p.getImage());

        List<Map.Entry<String, String>> crumbs = new ArrayList<>();
        crumbs.add(Map.entry(t.get("catalog"), url("/catalog.html", Map.of(), l)));
        if (p.getCategory() != null) crumbs.add(Map.entry(name(p.getCategory(), l), url("/catalog.html", Map.of("category", p.getCategory().getSlug()), l)));
        crumbs.add(Map.entry(name, self));

        StringBuilder body = new StringBuilder();
        body.append("<nav><a href=\"").append(esc(link("/catalog.html", Map.of(), l))).append("\">").append(esc(t.get("catalog"))).append("</a>");
        if (p.getCategory() != null) {
            body.append(" / <a href=\"").append(esc(link("/catalog.html", Map.of("category", p.getCategory().getSlug()), l))).append("\">")
                    .append(esc(name(p.getCategory(), l))).append("</a>");
        }
        body.append("</nav><h1>").append(esc(name)).append("</h1>");
        if (p.getImage() != null) body.append("<img src=\"").append(esc(p.getImage())).append("\" alt=\"").append(esc(name)).append("\" width=\"320\">");
        if (p.getBrand() != null) body.append("<p>").append(esc(t.get("brand"))).append(": ").append(esc(p.getBrand().getName())).append("</p>");
        body.append("<p>").append(esc(t.get("price"))).append(": ").append(esc(priceText(p, l))).append(" · ").append(esc(stockText(p, l))).append("</p>");
        if (!shortText.isBlank()) body.append("<p>").append(esc(shortText)).append("</p>");
        String full = pick(p::getDescRu, p::getDescHy, p::getDescEn, p::getDescKa, l);
        if (!full.isBlank() && !full.equals(shortText)) body.append("<p>").append(esc(full)).append("</p>");
        if (!p.getSpecs().isEmpty()) {
            body.append("<ul>");
            for (Spec s : p.getSpecs()) {
                body.append("<li>").append(esc(pick(s::getRu, s::getHy, s::getEn, s::getKa, l))).append(": ").append(esc(Objects.toString(s.getValue(), ""))).append("</li>");
            }
            body.append("</ul>");
        }
        body.append(productList(l, catalog.related(p)));

        Page page = new Page("product.html", l, "/product.html", params, name + " — Stommarket24", desc, image, "product",
                List.of(product(p, l, self, image, shortText), breadcrumbs(l, crumbs)), body.toString());
        return html(render(page), HttpStatus.OK);
    }

    @GetMapping("/delivery.html")
    ResponseEntity<String> delivery(@RequestParam(required = false) String lang) {
        String l = lang(lang);
        Map<String, String> t = T.get(l);
        String body = "<h1>" + esc(t.get("delivery.title")) + "</h1><p>" + esc(t.get("delivery.desc")) + "</p>" + contactsHtml(l);
        Page page = new Page("delivery.html", l, "/delivery.html", Map.of(), t.get("delivery.title") + " — Stommarket24",
                t.get("delivery.desc"), site + "/media/hero.jpg", "website", List.of(organization()), body);
        return html(render(page), HttpStatus.OK);
    }

    /* ---------------- robots.txt, sitemap.xml, llms.txt ---------------- */

    @GetMapping("/robots.txt")
    ResponseEntity<String> robots() {
        if (!indexing) {
            return ResponseEntity.ok().contentType(TEXT).cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                    .body("User-agent: *\nDisallow: /\n");
        }
        // /api/v1/products and /api/v1/meta stay open: Google runs the page scripts and they need them.
        String body = """
                User-agent: *
                Allow: /
                Disallow: /admin
                Disallow: /api/v1/admin/
                Disallow: /api/v1/account/
                Disallow: /api/v1/clinics/
                Disallow: /api/v1/orders
                Disallow: /api/v1/auth/
                Disallow: /swagger-ui
                Disallow: /v3/api-docs
                Disallow: /cart.html
                Disallow: /checkout.html
                Disallow: /account.html
                Disallow: /order.html
                Disallow: /track.html

                Sitemap: %s/sitemap.xml
                """.formatted(site);
        return ResponseEntity.ok().contentType(TEXT).cacheControl(CacheControl.maxAge(Duration.ofHours(1))).body(body);
    }

    @GetMapping("/sitemap.xml")
    ResponseEntity<String> sitemap() {
        StringBuilder x = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
                .append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\" xmlns:xhtml=\"http://www.w3.org/1999/xhtml\">\n");
        List<Product> products = catalog.search(null, null, List.of(), false, "popular");
        String lastProductChange = products.stream().map(Product::getUpdatedAt).filter(Objects::nonNull).max(Comparator.naturalOrder())
                .map(d -> d.format(DateTimeFormatter.ISO_LOCAL_DATE)).orElse(null);
        sitemapEntry(x, "/", Map.of(), lastProductChange, "1.0");
        sitemapEntry(x, "/catalog.html", Map.of(), lastProductChange, "0.9");
        Set<Long> usedCategories = new HashSet<>();
        products.forEach(p -> { if (p.getCategory() != null) usedCategories.add(p.getCategory().getId()); });
        for (Category c : categories.findAllByOrderBySortAscNameRuAsc()) {
            if (usedCategories.contains(c.getId())) sitemapEntry(x, "/catalog.html", Map.of("category", c.getSlug()), lastProductChange, "0.8");
        }
        for (Product p : products) {
            sitemapEntry(x, "/product.html", Map.of("slug", p.getSlug()),
                    p.getUpdatedAt() == null ? null : p.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE), "0.7");
        }
        sitemapEntry(x, "/delivery.html", Map.of(), null, "0.5");
        x.append("</urlset>\n");
        return ResponseEntity.ok().contentType(new MediaType("application", "xml", StandardCharsets.UTF_8))
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1))).body(x.toString());
    }

    /** llms.txt: a short plain description of the shop for AI assistants (see llmstxt.org). */
    @GetMapping("/llms.txt")
    ResponseEntity<String> llms() {
        StringBuilder s = new StringBuilder("# Stommarket24\n\n")
                .append("> Online store of original dental materials for dental clinics and dentists in Armenia. ")
                .append("Free delivery across Armenia and Georgia, cash payment on delivery. Site languages: Armenian, Russian, English, Georgian.\n\n")
                .append("Интернет-магазин оригинальных стоматологических материалов для клиник и врачей в Армении. ")
                .append("Бесплатная доставка по Армении и Грузии, оплата наличными при получении.\n\n")
                .append("## Contacts\n\n")
                .append("- Website: ").append(site).append("\n")
                .append("- Country: Armenia").append(city.isEmpty() ? "" : ", " + city).append(street.isEmpty() ? "" : ", " + street).append("\n");
        if (!phone.isEmpty()) s.append("- Phone: ").append(phone).append("\n");
        if (!email.isEmpty()) s.append("- Email: ").append(email).append("\n");
        if (!instagram.isEmpty()) s.append("- Instagram: ").append(instagram).append("\n");
        s.append("\n## Pages\n\n")
                .append("- [Catalog](").append(site).append("/catalog.html?lang=en)\n")
                .append("- [Delivery and payment](").append(site).append("/delivery.html?lang=en)\n")
                .append("- [Sitemap](").append(site).append("/sitemap.xml)\n\n## Categories\n\n");
        for (Category c : categories.findAllByOrderBySortAscNameRuAsc()) {
            s.append("- [").append(name(c, "en")).append(" / ").append(c.getNameRu()).append("](")
                    .append(url("/catalog.html", Map.of("category", c.getSlug()), "en")).append(")\n");
        }
        s.append("\n## Products\n\n");
        for (Product p : catalog.search(null, null, List.of(), false, "popular")) {
            s.append("- [").append(name(p, "en")).append("](").append(url("/product.html", Map.of("slug", p.getSlug()), "en")).append(")");
            if (p.getBrand() != null) s.append(" — ").append(p.getBrand().getName());
            s.append(" — ").append(priceText(p, "en")).append("\n");
        }
        return ResponseEntity.ok().contentType(TEXT).cacheControl(CacheControl.maxAge(Duration.ofHours(1))).body(s.toString());
    }

    /* ---------------- Rendering ---------------- */

    private record Page(String template, String lang, String path, Map<String, String> params, String title, String description,
                        String image, String ogType, List<Object> jsonLd, String body) {}

    private String render(Page p) {
        StringBuilder head = new StringBuilder();
        head.append("<title>").append(esc(p.title())).append("</title>\n")
                .append("  <meta name=\"description\" content=\"").append(esc(p.description())).append("\">\n")
                .append("  <link rel=\"canonical\" href=\"").append(esc(url(p.path(), p.params(), p.lang()))).append("\">\n");
        for (String l : LANGS) {
            head.append("  <link rel=\"alternate\" hreflang=\"").append(l).append("\" href=\"").append(esc(url(p.path(), p.params(), l))).append("\">\n");
        }
        head.append("  <link rel=\"alternate\" hreflang=\"x-default\" href=\"").append(esc(url(p.path(), p.params(), DEFAULT_LANG))).append("\">\n")
                .append("  <meta property=\"og:site_name\" content=\"Stommarket24\">\n")
                .append("  <meta property=\"og:type\" content=\"").append(p.ogType()).append("\">\n")
                .append("  <meta property=\"og:title\" content=\"").append(esc(p.title())).append("\">\n")
                .append("  <meta property=\"og:description\" content=\"").append(esc(p.description())).append("\">\n")
                .append("  <meta property=\"og:url\" content=\"").append(esc(url(p.path(), p.params(), p.lang()))).append("\">\n")
                .append("  <meta property=\"og:image\" content=\"").append(esc(p.image())).append("\">\n")
                .append("  <meta property=\"og:locale\" content=\"").append(OG_LOCALE.get(p.lang())).append("\">\n")
                .append("  <meta name=\"twitter:card\" content=\"summary_large_image\">\n");
        for (Object ld : p.jsonLd()) {
            head.append("  <script type=\"application/ld+json\">").append(toJson(ld)).append("</script>\n");
        }
        String html = template(p.template())
                .replaceFirst("<html lang=\"[a-z]+\">", "<html lang=\"" + p.lang() + "\">")
                .replaceFirst("(?s)\\s*<meta name=\"description\"[^>]*>", "")
                .replaceFirst("(?s)<title>.*?</title>", java.util.regex.Matcher.quoteReplacement(head.toString().stripTrailing()));
        String fallback = p.body().isEmpty() ? "" : "<div class=\"container page seo-content\">" + p.body() + "</div>";
        return html.replace("<main id=\"app\"></main>", "<main id=\"app\">" + fallback + "</main>");
    }

    private String template(String name) {
        return templates.computeIfAbsent(name, n -> {
            try (var in = new ClassPathResource("static/" + n).getInputStream()) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) { throw new UncheckedIOException(e); }
        });
    }

    private static ResponseEntity<String> html(String body, HttpStatus status) {
        return ResponseEntity.status(status).contentType(HTML).cacheControl(CacheControl.noCache()).body(body);
    }

    private String categoryLinks(String l) {
        StringBuilder s = new StringBuilder("<h2>").append(esc(T.get(l).get("categories"))).append("</h2><ul>");
        for (Category c : categories.findAllByOrderBySortAscNameRuAsc()) {
            s.append("<li><a href=\"").append(esc(link("/catalog.html", Map.of("category", c.getSlug()), l))).append("\">")
                    .append(esc(name(c, l))).append("</a></li>");
        }
        return s.append("</ul>").toString();
    }

    private String productList(String l, List<Product> items) {
        if (items.isEmpty()) return "";
        StringBuilder s = new StringBuilder("<h2>").append(esc(T.get(l).get("products"))).append("</h2><ul>");
        for (Product p : items) {
            s.append("<li><a href=\"").append(esc(link("/product.html", Map.of("slug", p.getSlug()), l))).append("\">")
                    .append(esc(name(p, l))).append("</a>");
            if (p.getBrand() != null) s.append(" — ").append(esc(p.getBrand().getName()));
            s.append(" — ").append(esc(priceText(p, l))).append("</li>");
        }
        return s.append("</ul>").toString();
    }

    private String contactsHtml(String l) {
        StringBuilder s = new StringBuilder("<h2>").append(esc(T.get(l).get("contacts"))).append("</h2><ul>");
        if (!phone.isEmpty()) s.append("<li><a href=\"tel:").append(esc(phone.replaceAll("[^+0-9]", ""))).append("\">").append(esc(phone)).append("</a></li>");
        if (!email.isEmpty()) s.append("<li><a href=\"mailto:").append(esc(email)).append("\">").append(esc(email)).append("</a></li>");
        String where = String.join(", ", java.util.stream.Stream.of(street, city, l.equals("hy") ? "Հայաստան" : l.equals("en") ? "Armenia" : l.equals("ka") ? "სომხეთი" : "Армения")
                .filter(v -> !v.isEmpty()).toList());
        s.append("<li>").append(esc(where)).append("</li>");
        if (!instagram.isEmpty()) s.append("<li><a href=\"").append(esc(instagram)).append("\">Instagram</a></li>");
        return s.append("</ul>").toString();
    }

    /* ---------------- schema.org ---------------- */

    private Map<String, Object> organization() {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("@context", "https://schema.org");
        o.put("@type", "OnlineStore");
        o.put("@id", site + "/#organization");
        o.put("name", "Stommarket24");
        o.put("url", site + "/");
        o.put("logo", site + "/logo.svg");
        o.put("image", site + "/media/hero.jpg");
        o.put("description", T.get("en").get("home.desc"));
        Map<String, Object> address = new LinkedHashMap<>();
        address.put("@type", "PostalAddress");
        if (!street.isEmpty()) address.put("streetAddress", street);
        if (!city.isEmpty()) address.put("addressLocality", city);
        address.put("addressCountry", "AM");
        o.put("address", address);
        o.put("areaServed", List.of(Map.of("@type", "Country", "name", "Armenia"), Map.of("@type", "Country", "name", "Georgia")));
        o.put("currenciesAccepted", "AMD");
        o.put("paymentAccepted", "Cash");
        o.put("knowsLanguage", List.of("hy", "ru", "en", "ka"));
        if (!phone.isEmpty()) o.put("telephone", phone);
        if (!email.isEmpty()) o.put("email", email);
        Map<String, Object> contact = new LinkedHashMap<>();
        contact.put("@type", "ContactPoint");
        contact.put("contactType", "customer service");
        contact.put("areaServed", List.of("AM", "GE"));
        contact.put("availableLanguage", List.of("Armenian", "Russian", "English", "Georgian"));
        if (!phone.isEmpty()) contact.put("telephone", phone);
        if (!email.isEmpty()) contact.put("email", email);
        if (!instagram.isEmpty()) contact.put("url", instagram);
        o.put("contactPoint", contact);
        if (!instagram.isEmpty()) o.put("sameAs", List.of(instagram));
        return o;
    }

    private Map<String, Object> website(String l) {
        Map<String, Object> w = new LinkedHashMap<>();
        w.put("@context", "https://schema.org");
        w.put("@type", "WebSite");
        w.put("@id", site + "/#website");
        w.put("name", "Stommarket24");
        w.put("url", site + "/");
        w.put("inLanguage", LANGS);
        w.put("publisher", Map.of("@id", site + "/#organization"));
        w.put("potentialAction", Map.of("@type", "SearchAction",
                "target", Map.of("@type", "EntryPoint", "urlTemplate", site + "/catalog.html?q={search_term_string}"),
                "query-input", "required name=search_term_string"));
        return w;
    }

    private Map<String, Object> product(Product p, String l, String self, String image, String shortText) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("@context", "https://schema.org");
        m.put("@type", "Product");
        m.put("name", name(p, l));
        m.put("url", self);
        m.put("image", List.of(image));
        String d = firstNonBlank(pick(p::getDescRu, p::getDescHy, p::getDescEn, p::getDescKa, l), shortText);
        if (!d.isBlank()) m.put("description", trim(d, 5000));
        if (p.getSku() != null && !p.getSku().isBlank()) m.put("sku", p.getSku());
        if (p.getBrand() != null) m.put("brand", Map.of("@type", "Brand", "name", p.getBrand().getName()));
        if (p.getCategory() != null) m.put("category", name(p.getCategory(), l));
        if (p.getPrice() != null) {
            Map<String, Object> offer = new LinkedHashMap<>();
            offer.put("@type", "Offer");
            offer.put("url", self);
            offer.put("price", p.getPrice());
            offer.put("priceCurrency", "AMD");
            offer.put("availability", switch (p.effectiveStock()) {
                case in_stock -> "https://schema.org/InStock";
                case on_order -> "https://schema.org/BackOrder";
                case out -> "https://schema.org/OutOfStock";
            });
            offer.put("itemCondition", "https://schema.org/NewCondition");
            offer.put("areaServed", List.of("AM", "GE"));
            offer.put("seller", Map.of("@id", site + "/#organization"));
            m.put("offers", offer);
        }
        return m;
    }

    private Map<String, Object> breadcrumbs(String l, List<Map.Entry<String, String>> items) {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(Map.of("@type", "ListItem", "position", 1, "name", "Stommarket24", "item", url("/", Map.of(), l)));
        for (int i = 0; i < items.size(); i++) {
            list.add(Map.of("@type", "ListItem", "position", i + 2, "name", items.get(i).getKey(), "item", items.get(i).getValue()));
        }
        return Map.of("@context", "https://schema.org", "@type", "BreadcrumbList", "itemListElement", list);
    }

    private Map<String, Object> itemList(String l, List<Product> items) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            Product p = items.get(i);
            list.add(Map.of("@type", "ListItem", "position", i + 1, "name", name(p, l),
                    "url", url("/product.html", Map.of("slug", p.getSlug()), l)));
        }
        return Map.of("@context", "https://schema.org", "@type", "ItemList", "itemListElement", list);
    }

    private String toJson(Object o) {
        try {
            // "</" would end the <script> element early.
            return json.writeValueAsString(o).replace("</", "<\\/");
        } catch (JsonProcessingException e) { throw new IllegalStateException(e); }
    }

    /* ---------------- Helpers ---------------- */

    private void sitemapEntry(StringBuilder x, String path, Map<String, String> params, String lastmod, String priority) {
        for (String l : LANGS) {
            x.append("  <url>\n    <loc>").append(esc(url(path, params, l))).append("</loc>\n");
            for (String alt : LANGS) {
                x.append("    <xhtml:link rel=\"alternate\" hreflang=\"").append(alt).append("\" href=\"").append(esc(url(path, params, alt))).append("\"/>\n");
            }
            x.append("    <xhtml:link rel=\"alternate\" hreflang=\"x-default\" href=\"").append(esc(url(path, params, DEFAULT_LANG))).append("\"/>\n");
            if (lastmod != null) x.append("    <lastmod>").append(lastmod).append("</lastmod>\n");
            x.append("    <priority>").append(priority).append("</priority>\n  </url>\n");
        }
    }

    /** Absolute URL of a page in a language. Russian (the default) has no lang parameter. */
    String url(String path, Map<String, String> params, String lang) { return site + link(path, params, lang); }

    static String link(String path, Map<String, String> params, String lang) {
        List<String> q = new ArrayList<>();
        new TreeMap<>(params).forEach((k, v) -> q.add(k + "=" + URLEncoder.encode(v, StandardCharsets.UTF_8)));
        if (!DEFAULT_LANG.equals(lang)) q.add("lang=" + lang);
        return q.isEmpty() ? path : path + "?" + String.join("&", q);
    }

    private String abs(String path) {
        if (path.startsWith("http://") || path.startsWith("https://")) return path;
        return site + (path.startsWith("/") ? "" : "/") + path;
    }

    private static String lang(String l) { return l != null && LANGS.contains(l) ? l : DEFAULT_LANG; }

    private static String name(Product p, String l) { return pick(p::getNameRu, p::getNameHy, p::getNameEn, p::getNameKa, l); }

    private static String name(Category c, String l) { return pick(c::getNameRu, c::getNameHy, c::getNameEn, c::getNameKa, l); }

    /** The value in the language, falling back to Russian, then English (same order as the site scripts). */
    private static String pick(java.util.function.Supplier<String> ru, java.util.function.Supplier<String> hy,
                               java.util.function.Supplier<String> en, java.util.function.Supplier<String> ka, String l) {
        String v = switch (l) { case "hy" -> hy.get(); case "en" -> en.get(); case "ka" -> ka.get(); default -> ru.get(); };
        return firstNonBlank(v, ru.get(), en.get());
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) if (v != null && !v.isBlank()) return v.strip();
        return "";
    }

    private static String priceText(Product p, String l) {
        if (p.getPrice() == null) return T.get(l).get("priceRequest");
        return String.format(Locale.ROOT, "%,d", p.getPrice()).replace(',', ' ') + " ֏";
    }

    private static String stockText(Product p, String l) {
        StockStatus s = p.effectiveStock();
        return T.get(l).get(s == StockStatus.in_stock ? "inStock" : s == StockStatus.on_order ? "onOrder" : "out");
    }

    private static String trim(String s, int max) {
        String one = s.replaceAll("\\s+", " ").strip();
        return one.length() <= max ? one : one.substring(0, max - 1).strip() + "…";
    }

    static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
}
