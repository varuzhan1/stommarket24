import 'dart:async';

import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';
import 'package:url_launcher/url_launcher.dart';

import '../api.dart';
import '../models.dart';
import '../state.dart';
import 'assistant.dart';
import 'common.dart';
import 'product.dart';

const instagramUrl = 'https://www.instagram.com/stommarket24_/';

Future<List<Product>> fetchProducts(Api api, {String q = '', String category = '', String brand = '', String sort = 'popular', bool featured = false}) async {
  final r = await api.get('/products', query: {
    'q': q,
    'category': category,
    'brand': brand,
    'sort': sort,
    if (featured) 'featured': '1',
  });
  return (r as List).map((e) => Product(Map<String, dynamic>.from(e))).toList();
}

void openProduct(BuildContext context, Product p) =>
    Navigator.of(context).push(MaterialPageRoute(builder: (_) => ProductScreen(slug: p.slug, initial: p)));

// Card layout: the photo box and the room for up to four lines of the name, so names fit whole.
const _imageRatio = 1.15;
const _titleLines = 4;
const _titleSize = 14.0;
const _titleHeight = 1.25;

class ProductCard extends StatelessWidget {
  const ProductCard(this.p, {super.key});
  final Product p;
  @override
  Widget build(BuildContext context) {
    final lang = context.lang;
    return Card(
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: () => openProduct(context, p),
        child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          AspectRatio(
            aspectRatio: _imageRatio,
            child: Stack(fit: StackFit.expand, children: [
              // The whole product is visible: the photo is fitted inside a white box, never cropped.
              Container(color: Colors.white, padding: const EdgeInsets.all(8), child: ProductImage(p, fit: BoxFit.contain)),
              Positioned(
                left: 8,
                top: 8,
                child: Wrap(spacing: 4, children: [
                  if (p.isNew) _tag(context.t('p.new'), C.lime, C.ink),
                  if (p.isFeatured) _tag(context.t('p.hit'), C.ink, Colors.white),
                ]),
              ),
            ]),
          ),
          Expanded(
            child: Padding(
              padding: const EdgeInsets.fromLTRB(10, 8, 6, 6),
              child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
                if (p.brandName != null)
                  Text(p.brandName!.toUpperCase(), style: const TextStyle(fontSize: 11, color: C.teal, fontWeight: FontWeight.w700, letterSpacing: .5)),
                Text(p.name(lang),
                    maxLines: _titleLines, overflow: TextOverflow.ellipsis, style: const TextStyle(fontSize: _titleSize, fontWeight: FontWeight.w600, height: _titleHeight)),
                const Spacer(),
                Row(children: [
                  Expanded(child: PriceText(p)),
                  IconButton.filled(
                    style: IconButton.styleFrom(backgroundColor: C.lime, foregroundColor: C.ink, disabledBackgroundColor: C.cream),
                    visualDensity: VisualDensity.compact,
                    tooltip: context.t('p.add'),
                    onPressed: p.available
                        ? () {
                            context.read<CartState>().add(p);
                            context.toast(context.tr('app.added'));
                          }
                        : null,
                    icon: const Icon(Icons.add_shopping_cart_rounded, size: 20),
                  ),
                ]),
              ]),
            ),
          ),
        ]),
      ),
    );
  }

  Widget _tag(String text, Color bg, Color fg) => Container(
        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
        decoration: BoxDecoration(color: bg, borderRadius: BorderRadius.circular(20)),
        child: Text(text, style: TextStyle(color: fg, fontSize: 11, fontWeight: FontWeight.w700)),
      );
}

SliverGridDelegate productGrid(BuildContext context) {
  final w = MediaQuery.sizeOf(context).width;
  final cols = w > 900 ? 4 : (w > 600 ? 3 : 2);
  return SliverGridDelegateWithFixedCrossAxisCount(
      crossAxisCount: cols, mainAxisSpacing: 12, crossAxisSpacing: 12, mainAxisExtent: productCardHeight(context, (w - 32 - 12 * (cols - 1)) / cols));
}

/// Height of a ProductCard of the given width: photo + brand + four lines of name + price row (follows the text size setting).
double productCardHeight(BuildContext context, double width) {
  final scale = MediaQuery.textScalerOf(context).scale(1);
  return width / _imageRatio + 14 + scale * (15 + _titleLines * _titleSize * _titleHeight + 4) + 48;
}

/* ---------------- Home ---------------- */

class HomeScreen extends StatelessWidget {
  const HomeScreen({super.key, required this.openCatalog});
  final void Function({String category, String q}) openCatalog;

  @override
  Widget build(BuildContext context) {
    final app = context.watch<AppState>();
    final lang = app.lang;
    return Scaffold(
      floatingActionButton: const AssistantFab(),
      appBar: AppBar(
        title: Row(children: [
          Image.asset('assets/logo.png', width: 34, height: 34),
          const SizedBox(width: 8),
          const Text.rich(TextSpan(children: [
            TextSpan(text: 'stommarket', style: TextStyle(fontWeight: FontWeight.w800)),
            TextSpan(text: '24', style: TextStyle(fontWeight: FontWeight.w800, color: C.teal)),
          ])),
        ]),
        actions: [const LangButton(), const SizedBox(width: 8)],
      ),
      body: Loader<(Meta, List<Product>)>(
        load: () async {
          final api = context.api;
          return (await app.loadMeta(force: true), await fetchProducts(api, featured: true));
        },
        builder: (context, data, reload) {
          final (meta, featured) = data;
          final cats = meta.categories.where((c) => c.count > 0).toList();
          return RefreshIndicator(
            onRefresh: reload,
            child: CustomScrollView(slivers: [
              if (meta.soonNotice)
                SliverToBoxAdapter(
                  child: Container(
                    margin: const EdgeInsets.fromLTRB(16, 8, 16, 0),
                    padding: const EdgeInsets.all(12),
                    decoration: BoxDecoration(color: C.mint, borderRadius: BorderRadius.circular(14)),
                    child: Row(children: [
                      const Icon(Icons.auto_awesome, color: C.teal, size: 20),
                      const SizedBox(width: 10),
                      Expanded(child: Text(context.t('soon.text'), style: const TextStyle(fontSize: 13))),
                    ]),
                  ),
                ),
              SliverToBoxAdapter(child: _hero(context)),
              if (cats.isNotEmpty) SliverToBoxAdapter(child: SectionTitle(context.t('home.categories'))),
              if (cats.isNotEmpty) SliverPadding(
                padding: const EdgeInsets.symmetric(horizontal: 16),
                sliver: SliverGrid.builder(
                  gridDelegate: const SliverGridDelegateWithMaxCrossAxisExtent(
                      maxCrossAxisExtent: 220, mainAxisExtent: 64, mainAxisSpacing: 10, crossAxisSpacing: 10),
                  itemCount: cats.length,
                  itemBuilder: (context, i) {
                    final c = cats[i];
                    return Material(
                      color: Colors.white,
                      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14), side: const BorderSide(color: C.line)),
                      child: InkWell(
                        borderRadius: BorderRadius.circular(14),
                        onTap: () => openCatalog(category: c.slug),
                        child: Padding(
                          padding: const EdgeInsets.symmetric(horizontal: 12),
                          child: Row(children: [
                            const Icon(Icons.category_outlined, color: C.teal, size: 20),
                            const SizedBox(width: 8),
                            Expanded(
                              child: Column(mainAxisAlignment: MainAxisAlignment.center, crossAxisAlignment: CrossAxisAlignment.start, children: [
                                Text(c.name(lang), maxLines: 2, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 13, height: 1.2)),
                                Text('${c.count} ${context.t('cat.items')}', style: const TextStyle(fontSize: 11, color: C.muted)),
                              ]),
                            ),
                          ]),
                        ),
                      ),
                    );
                  },
                ),
              ),
              if (featured.isNotEmpty) ...[
                SliverToBoxAdapter(
                  child: SectionTitle(context.t('home.featured'),
                      trailing: TextButton(onPressed: () => openCatalog(), child: Text(context.t('home.all')))),
                ),
                SliverPadding(
                  padding: const EdgeInsets.symmetric(horizontal: 16),
                  sliver: SliverGrid.builder(
                    gridDelegate: productGrid(context),
                    itemCount: featured.length,
                    itemBuilder: (_, i) => ProductCard(featured[i]),
                  ),
                ),
              ],
              SliverToBoxAdapter(
                child: Padding(
                  padding: const EdgeInsets.fromLTRB(16, 24, 16, 24),
                  child: OutlinedButton.icon(
                    onPressed: () => launchUrl(Uri.parse(instagramUrl), mode: LaunchMode.externalApplication),
                    icon: const Icon(Icons.chat_bubble_outline),
                    label: Text(context.t('app.contactUs')),
                  ),
                ),
              ),
            ]),
          );
        },
      ),
    );
  }

  Widget _hero(BuildContext context) {
    return Container(
      margin: const EdgeInsets.fromLTRB(16, 12, 16, 0),
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(22),
        gradient: const LinearGradient(colors: [C.ink, C.ink2], begin: Alignment.topLeft, end: Alignment.bottomRight),
      ),
      child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Text(context.lang == 'ka' ? context.t('hero.kicker') : context.t('hero.kicker').toUpperCase(), style: const TextStyle(color: C.lime, fontSize: 12, fontWeight: FontWeight.w700, letterSpacing: 1)),
        const SizedBox(height: 8),
        Text('${context.t('hero.title1')} ${context.t('hero.title2')} ${context.t('hero.title3')}',
            style: const TextStyle(color: Colors.white, fontSize: 24, fontWeight: FontWeight.w800, height: 1.15)),
        const SizedBox(height: 8),
        Text(context.t('top.note'), style: TextStyle(color: Colors.white.withValues(alpha: .75), fontSize: 13)),
        const SizedBox(height: 16),
        TextField(
          textInputAction: TextInputAction.search,
          onSubmitted: (q) => openCatalog(q: q.trim()),
          decoration: InputDecoration(
            hintText: context.t('search.placeholder'),
            prefixIcon: const Icon(Icons.search),
            border: OutlineInputBorder(borderRadius: BorderRadius.circular(14), borderSide: BorderSide.none),
            enabledBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(14), borderSide: BorderSide.none),
          ),
        ),
      ]),
    );
  }
}

class LangButton extends StatelessWidget {
  const LangButton({super.key});
  @override
  Widget build(BuildContext context) {
    final app = context.watch<AppState>();
    return PopupMenuButton<String>(
      tooltip: app.t('app.language'),
      initialValue: app.lang,
      onSelected: app.setLang,
      itemBuilder: (_) => [for (final l in langs) PopupMenuItem(value: l, child: Text(langName(l)))],
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
        decoration: BoxDecoration(border: Border.all(color: C.line), borderRadius: BorderRadius.circular(20)),
        child: Row(mainAxisSize: MainAxisSize.min, children: [
          const Icon(Icons.language, size: 18),
          const SizedBox(width: 4),
          Text(app.lang.toUpperCase(), style: const TextStyle(fontWeight: FontWeight.w700)),
        ]),
      ),
    );
  }
}

String langName(String l) => const {'hy': 'Հայերեն', 'ru': 'Русский', 'en': 'English', 'ka': 'ქართული'}[l] ?? l;

/* ---------------- Catalog ---------------- */

class CatalogScreen extends StatefulWidget {
  const CatalogScreen({super.key, this.category = '', this.q = ''});
  final String category;
  final String q;
  @override
  State<CatalogScreen> createState() => _CatalogScreenState();
}

class _CatalogScreenState extends State<CatalogScreen> {
  late String _category = widget.category;
  late final _search = TextEditingController(text: widget.q);
  final Set<String> _brands = {};
  String _sort = 'popular';
  late Future<List<Product>> _f;
  Timer? _debounce;

  @override
  void initState() {
    super.initState();
    _f = _load();
    context.read<AppState>().loadMeta().then((_) {}, onError: (_) {});
  }

  @override
  void didUpdateWidget(CatalogScreen old) {
    super.didUpdateWidget(old);
    if (old.category != widget.category || old.q != widget.q) {
      _category = widget.category;
      _search.text = widget.q;
      _reload();
    }
  }

  @override
  void dispose() {
    _debounce?.cancel();
    _search.dispose();
    super.dispose();
  }

  Future<List<Product>> _load() =>
      fetchProducts(context.api, q: _search.text.trim(), category: _category, brand: _brands.join(','), sort: _sort);

  void _reload() => setState(() => _f = _load());

  @override
  Widget build(BuildContext context) {
    final app = context.watch<AppState>();
    final meta = app.meta;
    final lang = app.lang;
    return Scaffold(
      floatingActionButton: const AssistantFab(),
      appBar: AppBar(
        title: Text(context.t('catalog.title')),
        actions: [
          PopupMenuButton<String>(
            icon: const Icon(Icons.sort),
            tooltip: context.t('catalog.sort'),
            initialValue: _sort,
            onSelected: (s) {
              _sort = s;
              _reload();
            },
            itemBuilder: (_) => [
              for (final s in ['popular', 'new', 'price_asc', 'price_desc', 'name']) PopupMenuItem(value: s, child: Text(app.t('sort.$s'))),
            ],
          ),
          IconButton(
            tooltip: context.t('catalog.brands'),
            icon: Badge(isLabelVisible: _brands.isNotEmpty, label: Text('${_brands.length}'), child: const Icon(Icons.tune)),
            onPressed: meta == null ? null : () => _pickBrands(meta),
          ),
        ],
      ),
      body: Column(children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 4, 16, 8),
          child: TextField(
            controller: _search,
            textInputAction: TextInputAction.search,
            onChanged: (_) {
              _debounce?.cancel();
              _debounce = Timer(const Duration(milliseconds: 450), _reload);
            },
            onSubmitted: (_) => _reload(),
            decoration: InputDecoration(
              hintText: context.t('search.placeholder'),
              prefixIcon: const Icon(Icons.search),
              suffixIcon: _search.text.isEmpty
                  ? null
                  : IconButton(
                      icon: const Icon(Icons.close),
                      onPressed: () {
                        _search.clear();
                        _reload();
                      }),
            ),
          ),
        ),
        if (meta != null)
          SizedBox(
            height: 44,
            child: ListView(
              scrollDirection: Axis.horizontal,
              padding: const EdgeInsets.symmetric(horizontal: 16),
              children: [
                _chip(context.t('catalog.all'), _category.isEmpty, () => _category = ''),
                for (final c in meta.categories) _chip(c.name(lang), _category == c.slug, () => _category = c.slug),
              ],
            ),
          ),
        Expanded(
          child: FutureBuilder<List<Product>>(
            future: _f,
            builder: (context, s) {
              if (s.connectionState != ConnectionState.done) return const Center(child: CircularProgressIndicator());
              if (s.hasError) return ErrorBox(text: context.errorText(s.error!), onRetry: _reload);
              final items = s.data!;
              if (items.isEmpty) {
                return EmptyBox(
                  icon: Icons.search_off,
                  title: context.t('catalog.empty'),
                  action: OutlinedButton(
                      onPressed: () => launchUrl(Uri.parse(instagramUrl), mode: LaunchMode.externalApplication),
                      child: Text(context.t('app.contactUs'))),
                );
              }
              return RefreshIndicator(
                onRefresh: () async => _reload(),
                child: CustomScrollView(slivers: [
                  SliverToBoxAdapter(
                    child: Padding(
                      padding: const EdgeInsets.fromLTRB(16, 4, 16, 8),
                      child: Text('${context.t('catalog.found')}: ${items.length}', style: const TextStyle(color: C.muted)),
                    ),
                  ),
                  SliverPadding(
                    padding: const EdgeInsets.fromLTRB(16, 0, 16, 24),
                    sliver: SliverGrid.builder(gridDelegate: productGrid(context), itemCount: items.length, itemBuilder: (_, i) => ProductCard(items[i])),
                  ),
                ]),
              );
            },
          ),
        ),
      ]),
    );
  }

  Widget _chip(String label, bool selected, VoidCallback onTap) => Padding(
        padding: const EdgeInsets.only(right: 8),
        child: ChoiceChip(
          label: Text(label),
          selected: selected,
          selectedColor: C.lime,
          showCheckmark: false,
          onSelected: (_) {
            onTap();
            _reload();
          },
        ),
      );

  Future<void> _pickBrands(Meta meta) async {
    final picked = Set<String>.of(_brands);
    final ok = await showModalBottomSheet<bool>(
      context: context,
      isScrollControlled: true,
      showDragHandle: true,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, set) => SafeArea(
          child: ConstrainedBox(
            constraints: BoxConstraints(maxHeight: MediaQuery.sizeOf(ctx).height * .75),
            child: Column(mainAxisSize: MainAxisSize.min, children: [
              Padding(
                padding: const EdgeInsets.fromLTRB(20, 0, 8, 8),
                child: Row(children: [
                  Expanded(child: Text(ctx.t('catalog.brands'), style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w800))),
                  TextButton(onPressed: () => set(picked.clear), child: Text(ctx.t('catalog.reset'))),
                ]),
              ),
              Flexible(
                child: ListView(shrinkWrap: true, children: [
                  for (final b in meta.brands)
                    CheckboxListTile(
                      value: picked.contains(b.slug),
                      title: Text(b.name),
                      secondary: Text('${b.count}', style: const TextStyle(color: C.muted)),
                      onChanged: (v) => set(() => v == true ? picked.add(b.slug) : picked.remove(b.slug)),
                    ),
                ]),
              ),
              Padding(
                padding: const EdgeInsets.all(16),
                child: SizedBox(width: double.infinity, child: FilledButton(onPressed: () => Navigator.pop(ctx, true), child: Text(ctx.t('app.done')))),
              ),
            ]),
          ),
        ),
      ),
    );
    if (ok == true) {
      _brands
        ..clear()
        ..addAll(picked);
      _reload();
    }
  }
}
