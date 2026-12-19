import 'package:image_picker/image_picker.dart';
import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';

import '../models.dart';
import 'common.dart';

/// Native admin panel: the same /api/v1/admin endpoints as the web admin (products, photos, prices,
/// 4-language texts, stock, categories, brands, orders, stats, callback requests, settings, push).
class AdminScreen extends StatelessWidget {
  const AdminScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return DefaultTabController(
      length: 4,
      child: Scaffold(
        appBar: AppBar(
          title: Text(context.t('adm.title')),
          bottom: TabBar(
            isScrollable: true,
            tabAlignment: TabAlignment.start,
            tabs: [
              Tab(text: context.t('adm.products')),
              Tab(text: context.t('adm.orders')),
              Tab(text: context.t('adm.dicts')),
              Tab(text: context.t('adm.more')),
            ],
          ),
        ),
        body: const TabBarView(children: [_ProductsTab(), _OrdersTab(), _DictsTab(), _MoreTab()]),
      ),
    );
  }
}

List<Map<String, dynamic>> _list(dynamic d) => d is List ? d.map((e) => Map<String, dynamic>.from(e as Map)).toList() : [];
String _str(dynamic v) => v == null ? '' : '$v';

Future<bool> _confirm(BuildContext context, String text) async {
  final ok = await showDialog<bool>(
    context: context,
    builder: (ctx) => AlertDialog(
      content: Text(text),
      actions: [
        TextButton(onPressed: () => Navigator.pop(ctx, false), child: Text(ctx.t('app.cancel'))),
        TextButton(
          onPressed: () => Navigator.pop(ctx, true),
          style: TextButton.styleFrom(foregroundColor: C.red),
          child: Text(ctx.t('adm.delete')),
        ),
      ],
    ),
  );
  return ok == true;
}

/* ---------------- Products ---------------- */

class _ProductsTab extends StatefulWidget {
  const _ProductsTab();
  @override
  State<_ProductsTab> createState() => _ProductsTabState();
}

class _ProductsTabState extends State<_ProductsTab> {
  final _key = GlobalKey<State>();
  String _q = '';
  int _gen = 0;

  Future<void> _open(Map<String, dynamic>? p) async {
    await Navigator.of(context).push<bool>(MaterialPageRoute(builder: (_) => ProductEditor(product: p)));
    if (mounted) setState(() => _gen++); // reload: the product may have been saved, re-photographed or deleted
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      floatingActionButton: FloatingActionButton.extended(onPressed: () => _open(null), icon: const Icon(Icons.add), label: Text(context.t('adm.add'))),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 4),
            child: TextField(
              decoration: InputDecoration(prefixIcon: const Icon(Icons.search), hintText: context.t('adm.search'), isDense: true),
              onChanged: (v) => setState(() => _q = v.trim().toLowerCase()),
            ),
          ),
          Expanded(
            child: Loader<List<Map<String, dynamic>>>(
              key: ValueKey('p$_gen'),
              load: () async => _list(await context.api.get('/admin/products')),
              builder: (context, items, reload) {
                final lang = context.lang;
                final shown = _q.isEmpty
                    ? items
                    : items
                          .where(
                            (p) => '${p['name_ru']} ${p['name_en']} ${p['name_hy']} ${p['name_ka']} ${p['sku']} ${p['brand_name']}'.toLowerCase().contains(_q),
                          )
                          .toList();
                return RefreshIndicator(
                  onRefresh: reload,
                  child: ListView.separated(
                    key: _key,
                    padding: const EdgeInsets.only(bottom: 96),
                    itemCount: shown.length,
                    separatorBuilder: (_, _) => const Divider(height: 1),
                    itemBuilder: (context, i) {
                      final p = shown[i];
                      final price = p['price'];
                      return ListTile(
                        leading: SizedBox(
                          width: 52,
                          height: 52,
                          child: ClipRRect(borderRadius: BorderRadius.circular(8), child: ProductImage(Product(p))),
                        ),
                        title: Text(pickLang(p, 'name', lang), maxLines: 2, overflow: TextOverflow.ellipsis),
                        subtitle: Text(
                          [
                            if (_str(p['brand_name']).isNotEmpty) _str(p['brand_name']),
                            price == null ? context.t('p.priceRequest') : formatPrice((price as num).toInt()),
                            context.t('adm.stock.${p['stock_setting'] ?? p['stock']}'),
                          ].join(' · '),
                        ),
                        trailing: p['is_active'] == false
                            ? Chip(label: Text(context.t('adm.hidden')), visualDensity: VisualDensity.compact)
                            : const Icon(Icons.chevron_right),
                        onTap: () => _open(p),
                      );
                    },
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}

class ProductEditor extends StatefulWidget {
  const ProductEditor({super.key, this.product});
  final Map<String, dynamic>? product;
  @override
  State<ProductEditor> createState() => _ProductEditorState();
}

class _ProductEditorState extends State<ProductEditor> {
  static const _langs = ['ru', 'hy', 'en', 'ka'];
  late Map<String, dynamic>? _p = widget.product;
  final _c = <String, TextEditingController>{};
  String _lang = 'ru';
  String _stock = 'in_stock';
  int? _category, _brand;
  bool _active = true, _featured = false, _isNew = false, _busy = false;
  List<Map<String, dynamic>> _cats = [], _brands = [];
  Map<String, dynamic>? _draft;
  bool _uploading = false;

  TextEditingController c(String k) => _c.putIfAbsent(k, () => TextEditingController());

  @override
  void initState() {
    super.initState();
    _fill();
    _loadRefs();
  }

  void _fill() {
    final p = _p ?? {};
    for (final f in ['name', 'short', 'desc']) {
      for (final l in _langs) {
        c('${f}_$l').text = _str(p['${f}_$l']);
      }
    }
    c('sku').text = _str(p['sku']);
    c('price').text = _str(p['price']);
    c('old_price').text = _str(p['old_price']);
    c('stock_qty').text = _str(p['stock_qty']);
    _stock = _str(p['stock_setting'] ?? p['stock']).isEmpty ? 'in_stock' : _str(p['stock_setting'] ?? p['stock']);
    _category = (p['category_id'] as num?)?.toInt();
    _brand = (p['brand_id'] as num?)?.toInt();
    _active = p['is_active'] != false;
    _featured = p['is_featured'] == true;
    _isNew = p['is_new'] == true;
  }

  Future<void> _loadRefs() async {
    try {
      final api = context.api;
      final r = await Future.wait([api.get('/admin/categories'), api.get('/admin/brands')]);
      Map<String, dynamic>? draft;
      if (_p != null) draft = (await api.get('/admin/products/${_p!['id']}/photo-draft'))?['draft'] as Map<String, dynamic>?;
      if (!mounted) return;
      setState(() {
        _cats = _list(r[0]);
        _brands = _list(r[1]);
        _draft = draft;
      });
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    }
  }

  @override
  void dispose() {
    for (final x in _c.values) {
      x.dispose();
    }
    super.dispose();
  }

  Map<String, dynamic> _form() => {
    for (final f in ['name', 'short', 'desc'])
      for (final l in _langs) '${f}_$l': c('${f}_$l').text.trim(),
    'sku': c('sku').text.trim(),
    'price': c('price').text.trim(),
    'old_price': c('old_price').text.trim(),
    'stock_qty': c('stock_qty').text.trim(),
    'stock': _stock,
    'category_id': _category ?? 0,
    'brand_id': _brand ?? 0,
    'is_active': _active,
    'is_featured': _featured,
    'is_new': _isNew,
  };

  Future<void> _save() async {
    if (c('name_ru').text.trim().isEmpty) {
      setState(() => _lang = 'ru');
      context.toast('${context.tr('adm.name')} (RU): ${context.tr('a.required')}', error: true);
      return;
    }
    setState(() => _busy = true);
    try {
      final res = _p == null ? await context.api.post('/admin/products', _form()) : await context.api.put('/admin/products/${_p!['id']}', _form());
      if (!mounted) return;
      setState(() => _p = Map<String, dynamic>.from(res as Map));
      context.toast(context.tr('adm.saved'));
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _delete() async {
    if (!await _confirm(context, context.tr('adm.deleteQ'))) return;
    if (!mounted) return;
    try {
      await context.api.delete('/admin/products/${_p!['id']}');
      if (!mounted) return;
      context.toast(context.tr('adm.deleted'));
      Navigator.pop(context, true);
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    }
  }

  Future<void> _pick(ImageSource source) async {
    final XFile? f;
    try {
      f = await ImagePicker().pickImage(source: source, maxWidth: 2400, maxHeight: 2400, imageQuality: 90);
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
      return;
    }
    if (f == null || !mounted) return;
    setState(() => _uploading = true);
    try {
      final bytes = await f.readAsBytes();
      if (!mounted) return;
      final res = await context.api.upload('/admin/products/${_p!['id']}/photo-draft', bytes, f.name.isEmpty ? 'photo.jpg' : f.name, mimeType: f.mimeType);
      if (mounted) setState(() => _draft = res?['draft'] as Map<String, dynamic>?);
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    } finally {
      if (mounted) setState(() => _uploading = false);
    }
  }

  Future<void> _decide(bool accept) async {
    final id = _p!['id'];
    try {
      if (accept) {
        final res = await context.api.post('/admin/products/$id/photo-draft/accept');
        if (mounted) setState(() => _p = Map<String, dynamic>.from(res as Map));
      } else {
        await context.api.delete('/admin/products/$id/photo-draft');
      }
      if (mounted) {
        setState(() => _draft = null);
      }
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    }
  }

  Widget _field(String key, String label, {int lines = 1, TextInputType? type}) => Padding(
    padding: const EdgeInsets.only(bottom: 12),
    child: TextField(
      controller: c(key),
      minLines: lines,
      maxLines: lines == 1 ? 1 : lines + 4,
      keyboardType: type,
      decoration: InputDecoration(labelText: label, alignLabelWithHint: lines > 1),
    ),
  );

  Widget _img(String? path, String label) => Expanded(
    child: Column(
      children: [
        AspectRatio(
          aspectRatio: 1,
          child: ClipRRect(
            borderRadius: BorderRadius.circular(10),
            child: Container(
              color: C.cream,
              child: path == null
                  ? const Icon(Icons.image_not_supported_outlined, color: C.muted)
                  : Image.network(context.api.image(path)!, fit: BoxFit.contain),
            ),
          ),
        ),
        const SizedBox(height: 4),
        Text(label, style: const TextStyle(color: C.muted, fontSize: 12)),
      ],
    ),
  );

  @override
  Widget build(BuildContext context) {
    final p = _p;
    return Scaffold(
      appBar: AppBar(
        title: Text(p == null ? context.t('adm.newProduct') : context.t('adm.edit')),
        actions: [
          if (p != null)
            IconButton(
              tooltip: context.t('adm.delete'),
              onPressed: _delete,
              icon: const Icon(Icons.delete_outline, color: C.red),
            ),
        ],
      ),
      bottomNavigationBar: SafeArea(
        child: Padding(
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 8),
          child: FilledButton(onPressed: _busy ? null : _save, child: Text(_busy ? '…' : context.t('adm.save'))),
        ),
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          // Photo: upload -> processed draft -> publish or reject (the web admin's flow).
          SectionTitle(context.t('adm.photo')),
          if (p == null)
            Text(context.t('adm.photoSaveFirst'), style: const TextStyle(color: C.muted))
          else ...[
            if (_draft != null) ...[
              Text(context.t('adm.photoDraft'), style: const TextStyle(color: C.amber)),
              const SizedBox(height: 8),
              Row(
                children: [
                  _img(_str(_draft!['original']).isEmpty ? null : _str(_draft!['original']), context.t('adm.original')),
                  const SizedBox(width: 12),
                  _img(_str(_draft!['styled']).isEmpty ? null : _str(_draft!['styled']), context.t('adm.styled')),
                ],
              ),
              const SizedBox(height: 8),
              Row(
                children: [
                  Expanded(
                    child: FilledButton(onPressed: () => _decide(true), child: Text(context.t('adm.accept'))),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: OutlinedButton(onPressed: () => _decide(false), child: Text(context.t('adm.reject'))),
                  ),
                ],
              ),
            ] else
              Row(children: [_img(_str(p['image']).isEmpty ? null : _str(p['image']), ''), const SizedBox(width: 12), const Spacer()]),
            const SizedBox(height: 8),
            if (_uploading)
              Row(
                children: [
                  const SizedBox(width: 18, height: 18, child: CircularProgressIndicator(strokeWidth: 2)),
                  const SizedBox(width: 12),
                  Text(context.t('adm.uploading')),
                ],
              )
            else
              Wrap(
                spacing: 8,
                children: [
                  OutlinedButton.icon(
                    onPressed: () => _pick(ImageSource.gallery),
                    icon: const Icon(Icons.photo_library_outlined),
                    label: Text(context.t('adm.photoUpload')),
                  ),
                  OutlinedButton.icon(
                    onPressed: () => _pick(ImageSource.camera),
                    icon: const Icon(Icons.photo_camera_outlined),
                    label: Text(context.t('adm.photoCamera')),
                  ),
                ],
              ),
          ],
          const SizedBox(height: 20),
          // Texts in 4 languages.
          SegmentedButton<String>(
            segments: [for (final l in _langs) ButtonSegment(value: l, label: Text(l.toUpperCase()))],
            selected: {_lang},
            onSelectionChanged: (s) => setState(() => _lang = s.first),
          ),
          const SizedBox(height: 12),
          for (final l in _langs)
            Offstage(
              offstage: l != _lang,
              child: Column(
                children: [
                  _field('name_$l', '${context.t('adm.name')} (${l.toUpperCase()})${l == 'ru' ? ' *' : ''}', lines: 2),
                  _field('short_$l', '${context.t('adm.short')} (${l.toUpperCase()})', lines: 2),
                  _field('desc_$l', '${context.t('adm.desc')} (${l.toUpperCase()})', lines: 5),
                ],
              ),
            ),
          const SizedBox(height: 8),
          Row(
            children: [
              Expanded(child: _field('price', context.t('adm.price'), type: TextInputType.number)),
              const SizedBox(width: 12),
              Expanded(child: _field('old_price', context.t('adm.oldPrice'), type: TextInputType.number)),
            ],
          ),
          DropdownButtonFormField<String>(
            initialValue: _stock,
            decoration: InputDecoration(labelText: context.t('adm.stock')),
            items: [
              for (final s in ['in_stock', 'on_order', 'out']) DropdownMenuItem(value: s, child: Text(context.t('adm.stock.$s'))),
            ],
            onChanged: (v) => setState(() => _stock = v ?? 'in_stock'),
          ),
          const SizedBox(height: 12),
          _field('stock_qty', context.t('adm.stockQty'), type: TextInputType.number),
          DropdownButtonFormField<int>(
            key: ValueKey('cat${_cats.length}'),
            initialValue: _cats.any((x) => x['id'] == _category) ? _category : 0,
            isExpanded: true,
            decoration: InputDecoration(labelText: context.t('adm.category')),
            items: [
              DropdownMenuItem(value: 0, child: Text(context.t('adm.none'))),
              for (final x in _cats)
                DropdownMenuItem(
                  value: (x['id'] as num).toInt(),
                  child: Text(pickLang(x, 'name', context.lang), overflow: TextOverflow.ellipsis),
                ),
            ],
            onChanged: (v) => setState(() => _category = v == 0 ? null : v),
          ),
          const SizedBox(height: 12),
          DropdownButtonFormField<int>(
            key: ValueKey('br${_brands.length}'),
            initialValue: _brands.any((x) => x['id'] == _brand) ? _brand : 0,
            isExpanded: true,
            decoration: InputDecoration(labelText: context.t('adm.brand')),
            items: [
              DropdownMenuItem(value: 0, child: Text(context.t('adm.none'))),
              for (final x in _brands) DropdownMenuItem(value: (x['id'] as num).toInt(), child: Text(_str(x['name']))),
            ],
            onChanged: (v) => setState(() => _brand = v == 0 ? null : v),
          ),
          const SizedBox(height: 12),
          _field('sku', context.t('adm.sku')),
          SwitchListTile(contentPadding: EdgeInsets.zero, value: _active, onChanged: (v) => setState(() => _active = v), title: Text(context.t('adm.active'))),
          SwitchListTile(
            contentPadding: EdgeInsets.zero,
            value: _featured,
            onChanged: (v) => setState(() => _featured = v),
            title: Text(context.t('adm.featured')),
          ),
          SwitchListTile(contentPadding: EdgeInsets.zero, value: _isNew, onChanged: (v) => setState(() => _isNew = v), title: Text(context.t('adm.isNew'))),
          const SizedBox(height: 24),
        ],
      ),
    );
  }
}

/* ---------------- Orders ---------------- */

class _OrdersTab extends StatefulWidget {
  const _OrdersTab();
  @override
  State<_OrdersTab> createState() => _OrdersTabState();
}

class _OrdersTabState extends State<_OrdersTab> {
  static const statuses = ['NEW', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED'];
  static const payments = ['PENDING', 'PAID', 'REFUNDED', 'FAILED'];
  String _status = '';
  int _gen = 0;

  Future<void> _patch(Map<String, dynamic> o, Map<String, String> body) async {
    try {
      await context.api.patch('/admin/orders/${o['id']}', body);
      if (!mounted) return;
      context.toast(context.tr('adm.saved'));
      setState(() => _gen++);
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    }
  }

  void _details(Map<String, dynamic> o) {
    final items = _list(o['items']);
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      showDragHandle: true,
      builder: (ctx) => DraggableScrollableSheet(
        expand: false,
        initialChildSize: .75,
        builder: (ctx, scroll) => ListView(
          controller: scroll,
          padding: const EdgeInsets.fromLTRB(20, 0, 20, 24),
          children: [
            Text('№ ${o['number']}', style: Theme.of(ctx).textTheme.titleLarge),
            Text(formatDate(DateTime.tryParse(_str(o['created_at'])))),
            const SizedBox(height: 12),
            for (final line in [
              _str(o['customer_name']),
              _str(o['phone']),
              _str(o['email']),
              _str(o['clinic']),
              [_str(o['country']), _str(o['city']), _str(o['address'])].where((x) => x.isNotEmpty).join(', '),
              _str(o['comment']),
            ].where((x) => x.isNotEmpty))
              Padding(padding: const EdgeInsets.only(bottom: 4), child: SelectableText(line)),
            const Divider(height: 24),
            for (final it in items)
              Padding(
                padding: const EdgeInsets.only(bottom: 6),
                child: Row(
                  children: [
                    Expanded(child: Text('${it['name']} × ${it['qty']}')),
                    Text(it['price'] == null ? context.t('a.onRequest') : formatPrice((it['price'] as num).toInt() * ((it['qty'] as num?)?.toInt() ?? 1))),
                  ],
                ),
              ),
            const Divider(height: 24),
            Row(
              children: [
                Text(context.t('a.total'), style: const TextStyle(fontWeight: FontWeight.w700)),
                const Spacer(),
                Text(formatPrice(((o['total'] as num?) ?? 0).toInt()), style: const TextStyle(fontWeight: FontWeight.w700)),
              ],
            ),
            const SizedBox(height: 16),
            DropdownButtonFormField<String>(
              initialValue: _str(o['status']),
              decoration: InputDecoration(labelText: context.t('a.orders')),
              items: [for (final s in statuses) DropdownMenuItem(value: s, child: Text(context.t('a.status.$s')))],
              onChanged: (v) {
                if (v == null || v == o['status']) return;
                Navigator.pop(ctx);
                _patch(o, {'status': v});
              },
            ),
            const SizedBox(height: 12),
            DropdownButtonFormField<String>(
              initialValue: payments.contains(o['payment_status']) ? _str(o['payment_status']) : 'PENDING',
              decoration: InputDecoration(labelText: context.t('adm.payment')),
              items: [for (final s in payments) DropdownMenuItem(value: s, child: Text(context.t('adm.pay.$s')))],
              onChanged: (v) {
                if (v == null || v == o['payment_status']) return;
                Navigator.pop(ctx);
                _patch(o, {'payment_status': v});
              },
            ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        SizedBox(
          height: 52,
          child: ListView(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
            children: [
              for (final s in ['', ...statuses])
                Padding(
                  padding: const EdgeInsets.only(right: 8),
                  child: ChoiceChip(
                    label: Text(s.isEmpty ? context.t('app.all') : context.t('a.status.$s')),
                    selected: _status == s,
                    onSelected: (_) => setState(() => _status = s),
                  ),
                ),
            ],
          ),
        ),
        Expanded(
          child: Loader<List<Map<String, dynamic>>>(
            key: ValueKey('o$_status$_gen'),
            load: () async => _list(await context.api.get('/admin/orders', query: {'status': _status})),
            builder: (context, orders, reload) => orders.isEmpty
                ? EmptyBox(icon: Icons.receipt_long_outlined, title: context.t('adm.noOrders'))
                : RefreshIndicator(
                    onRefresh: reload,
                    child: ListView.separated(
                      itemCount: orders.length,
                      separatorBuilder: (_, _) => const Divider(height: 1),
                      itemBuilder: (context, i) {
                        final o = orders[i];
                        return ListTile(
                          title: Text('№ ${o['number']} · ${o['customer_name']}'),
                          subtitle: Text(
                            '${o['phone']} · ${formatPrice(((o['total'] as num?) ?? 0).toInt())} · ${context.t('adm.pay.${o['payment_status'] ?? 'PENDING'}')}\n${formatDate(DateTime.tryParse(_str(o['created_at'])))}',
                          ),
                          isThreeLine: true,
                          trailing: StatusPill(_str(o['status'])),
                          onTap: () => _details(o),
                        );
                      },
                    ),
                  ),
          ),
        ),
      ],
    );
  }
}

/* ---------------- Categories & brands ---------------- */

class _DictsTab extends StatefulWidget {
  const _DictsTab();
  @override
  State<_DictsTab> createState() => _DictsTabState();
}

class _DictsTabState extends State<_DictsTab> {
  int _gen = 0;

  Future<void> _edit(String kind, Map<String, dynamic>? item) async {
    final fields = kind == 'categories' ? ['name_ru', 'name_hy', 'name_en', 'name_ka', 'icon', 'sort'] : ['name', 'country'];
    final ctl = {for (final f in fields) f: TextEditingController(text: _str(item?[f]))};
    String label(String f) => switch (f) {
      'icon' => context.t('adm.icon'),
      'sort' => context.t('adm.sort'),
      'country' => context.t('adm.country'),
      'name' => context.t('adm.name'),
      _ => '${context.t('adm.name')} (${f.substring(5).toUpperCase()})',
    };
    final save = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(item == null ? ctx.t('adm.add') : ctx.t('adm.edit')),
        content: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              for (final f in fields)
                Padding(
                  padding: const EdgeInsets.only(bottom: 8),
                  child: TextField(
                    controller: ctl[f],
                    keyboardType: f == 'sort' ? TextInputType.number : null,
                    decoration: InputDecoration(labelText: label(f)),
                  ),
                ),
            ],
          ),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: Text(ctx.t('app.cancel'))),
          FilledButton(onPressed: () => Navigator.pop(ctx, true), child: Text(ctx.t('adm.save'))),
        ],
      ),
    );
    final body = {for (final f in fields) f: ctl[f]!.text.trim()};
    for (final x in ctl.values) {
      x.dispose();
    }
    if (save != true || !mounted) return;
    try {
      if (item == null) {
        await context.api.post('/admin/$kind', body);
      } else {
        await context.api.put('/admin/$kind/${item['id']}', body);
      }
      if (mounted) setState(() => _gen++);
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    }
  }

  Future<void> _delete(String kind, Map<String, dynamic> item) async {
    if (!await _confirm(context, context.tr('adm.deleteQ'))) return;
    if (!mounted) return;
    try {
      await context.api.delete('/admin/$kind/${item['id']}');
      if (mounted) setState(() => _gen++);
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    }
  }

  Widget _section(String kind, String title, List<Map<String, dynamic>> items) => Card(
    child: Column(
      children: [
        ListTile(
          title: Text(title, style: const TextStyle(fontWeight: FontWeight.w700)),
          trailing: TextButton.icon(onPressed: () => _edit(kind, null), icon: const Icon(Icons.add), label: Text(context.t('adm.add'))),
        ),
        for (final x in items)
          ListTile(
            dense: true,
            leading: kind == 'categories' ? Text(_str(x['icon']), style: const TextStyle(fontSize: 20)) : null,
            title: Text(kind == 'categories' ? pickLang(x, 'name', context.lang) : _str(x['name'])),
            subtitle: kind == 'brands' && _str(x['country']).isNotEmpty ? Text(_str(x['country'])) : null,
            onTap: () => _edit(kind, x),
            trailing: IconButton(onPressed: () => _delete(kind, x), icon: const Icon(Icons.delete_outline, size: 20)),
          ),
      ],
    ),
  );

  @override
  Widget build(BuildContext context) {
    return Loader<List<List<Map<String, dynamic>>>>(
      key: ValueKey('d$_gen'),
      load: () async {
        final r = await Future.wait([context.api.get('/admin/categories'), context.api.get('/admin/brands')]);
        return [_list(r[0]), _list(r[1])];
      },
      builder: (context, d, reload) => RefreshIndicator(
        onRefresh: reload,
        child: ListView(
          padding: const EdgeInsets.all(12),
          children: [_section('categories', context.t('adm.categories'), d[0]), const SizedBox(height: 12), _section('brands', context.t('adm.brands'), d[1])],
        ),
      ),
    );
  }
}

/* ---------------- Stats, callback requests, settings, push ---------------- */

class _MoreTab extends StatefulWidget {
  const _MoreTab();
  @override
  State<_MoreTab> createState() => _MoreTabState();
}

class _MoreTabState extends State<_MoreTab> {
  final _title = TextEditingController();
  final _body = TextEditingController();
  bool? _soon;
  bool _sending = false;

  @override
  void dispose() {
    _title.dispose();
    _body.dispose();
    super.dispose();
  }

  Future<void> _setSoon(bool v) async {
    setState(() => _soon = v);
    try {
      final r = await context.api.put('/admin/settings', {'soon_notice': v});
      if (mounted) setState(() => _soon = r?['soon_notice'] == true);
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    }
  }

  Future<void> _push() async {
    if (_title.text.trim().isEmpty) return;
    setState(() => _sending = true);
    try {
      final r = await context.api.post('/admin/push/broadcast', {'title': _title.text.trim(), 'body': _body.text.trim()});
      if (!mounted) return;
      context.toast(context.tr('adm.pushDone', {'n': r?['devices'] ?? 0}));
      _title.clear();
      _body.clear();
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    } finally {
      if (mounted) setState(() => _sending = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Loader<List<dynamic>>(
      load: () async {
        final r = await Future.wait([context.api.get('/admin/stats'), context.api.get('/admin/messages'), context.api.get('/admin/settings')]);
        _soon ??= r[2]?['soon_notice'] == true;
        return r;
      },
      builder: (context, d, reload) {
        final stats = Map<String, dynamic>.from(d[0] as Map);
        final messages = _list(d[1]);
        return RefreshIndicator(
          onRefresh: reload,
          child: ListView(
            padding: const EdgeInsets.all(12),
            children: [
              SectionTitle(context.t('adm.stats')),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (final k in ['orders_new', 'orders_total', 'revenue', 'products', 'no_price', 'no_image', 'photos_pending', 'messages'])
                    Container(
                      width: (MediaQuery.sizeOf(context).width - 32) / 2,
                      padding: const EdgeInsets.all(12),
                      decoration: BoxDecoration(
                        color: Colors.white,
                        border: Border.all(color: C.line),
                        borderRadius: BorderRadius.circular(12),
                      ),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            k == 'revenue' ? formatPrice(((stats[k] as num?) ?? 0).toInt()) : _str(stats[k] ?? 0),
                            style: const TextStyle(fontSize: 20, fontWeight: FontWeight.w800),
                          ),
                          Text(context.t('adm.st.$k'), style: const TextStyle(color: C.muted, fontSize: 12)),
                        ],
                      ),
                    ),
                ],
              ),
              const SizedBox(height: 16),
              Card(
                child: SwitchListTile(value: _soon ?? false, onChanged: _setSoon, title: Text(context.t('adm.soon'))),
              ),
              const SizedBox(height: 16),
              SectionTitle(context.t('adm.push')),
              Text(context.t('adm.pushOff'), style: const TextStyle(color: C.muted, fontSize: 13)),
              const SizedBox(height: 8),
              TextField(
                controller: _title,
                maxLength: 100,
                decoration: InputDecoration(labelText: context.t('adm.pushTitle')),
              ),
              TextField(
                controller: _body,
                maxLength: 500,
                minLines: 2,
                maxLines: 4,
                decoration: InputDecoration(labelText: context.t('adm.pushBody')),
              ),
              Align(
                alignment: Alignment.centerRight,
                child: FilledButton.icon(onPressed: _sending ? null : _push, icon: const Icon(Icons.send), label: Text(context.t('adm.pushSend'))),
              ),
              const SizedBox(height: 16),
              SectionTitle(context.t('adm.messages')),
              if (messages.isEmpty) Text(context.t('adm.noMessages'), style: const TextStyle(color: C.muted)),
              for (final m in messages)
                Card(
                  child: ListTile(
                    title: Text('${m['name']} · ${m['phone']}'),
                    subtitle: Text([_str(m['text']), formatDate(DateTime.tryParse(_str(m['created_at'])))].where((x) => x.isNotEmpty).join('\n')),
                  ),
                ),
              const SizedBox(height: 16),
              TextButton.icon(
                onPressed: () => launchUrl(Uri.parse('${context.api.base}/admin/'), mode: LaunchMode.externalApplication),
                icon: const Icon(Icons.open_in_new),
                label: Text(context.t('adm.web')),
              ),
            ],
          ),
        );
      },
    );
  }
}
