import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';
import 'package:url_launcher/url_launcher.dart';

import '../models.dart';
import '../state.dart';
import 'catalog.dart';
import 'common.dart';

class ProductScreen extends StatefulWidget {
  const ProductScreen({super.key, required this.slug, this.initial});
  final String slug;
  final Product? initial;
  @override
  State<ProductScreen> createState() => _ProductScreenState();
}

class _ProductScreenState extends State<ProductScreen> {
  int _qty = 1;

  Future<(Product, List<Product>)> _load() async {
    final r = await context.api.get('/products/${Uri.encodeComponent(widget.slug)}');
    return (
      Product(Map<String, dynamic>.from(r['product'])),
      (r['related'] as List? ?? []).map((e) => Product(Map<String, dynamic>.from(e))).toList(),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(),
      body: Loader<(Product, List<Product>)>(
        load: _load,
        builder: (context, data, _) => _body(context, data.$1, data.$2),
      ),
    );
  }

  Widget _body(BuildContext context, Product p, List<Product> related) {
    final lang = context.lang;
    final session = context.watch<Session>();
    final clinics = session.profile?.clinics ?? const <Membership>[];
    final specs = p.specs(lang);
    final maxQty = p.stockQty != null && p.stockQty! > 0 ? p.stockQty!.clamp(1, 999) : 999;
    return Column(children: [
      Expanded(
        child: ListView(padding: EdgeInsets.zero, children: [
          AspectRatio(aspectRatio: 1.2, child: Container(color: Colors.white, child: ProductImage(p, fit: BoxFit.contain))),
          Padding(
            padding: const EdgeInsets.all(16),
            child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
              if (p.brandName != null)
                Text(p.brandName!.toUpperCase(), style: const TextStyle(color: C.teal, fontWeight: FontWeight.w700, letterSpacing: .5)),
              const SizedBox(height: 4),
              Text(p.name(lang), style: const TextStyle(fontSize: 22, fontWeight: FontWeight.w800, height: 1.2)),
              if (p.short(lang).isNotEmpty) ...[const SizedBox(height: 6), Text(p.short(lang), style: const TextStyle(color: C.muted))],
              const SizedBox(height: 14),
              PriceText(p, big: true),
              const SizedBox(height: 8),
              Row(children: [
                StockChip(p),
                if (p.stockQty != null && p.stockQty! > 0 && p.stockQty! <= 10) ...[
                  const SizedBox(width: 10),
                  Text(context.t('stock.left', {'n': p.stockQty}), style: const TextStyle(color: C.muted, fontSize: 13)),
                ],
              ]),
              const SizedBox(height: 14),
              _perks(context),
              if (p.desc(lang).isNotEmpty) ...[
                const SizedBox(height: 20),
                Text(context.t('p.description'), style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w800)),
                const SizedBox(height: 6),
                Text(p.desc(lang), style: const TextStyle(height: 1.5)),
              ],
              if (specs.isNotEmpty) ...[
                const SizedBox(height: 20),
                Text(context.t('p.specs'), style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w800)),
                const SizedBox(height: 6),
                for (final s in specs)
                  Container(
                    padding: const EdgeInsets.symmetric(vertical: 9),
                    decoration: const BoxDecoration(border: Border(bottom: BorderSide(color: C.line))),
                    child: Row(crossAxisAlignment: CrossAxisAlignment.start, children: [
                      Expanded(child: Text(s.name, style: const TextStyle(color: C.muted))),
                      const SizedBox(width: 12),
                      Expanded(child: Text(s.value, style: const TextStyle(fontWeight: FontWeight.w600))),
                    ]),
                  ),
              ],
              if (p.sku != null && p.sku!.isNotEmpty) ...[const SizedBox(height: 12), Text('SKU: ${p.sku}', style: const TextStyle(color: C.muted, fontSize: 12))],
              if (p.instagramUrl != null && p.instagramUrl!.isNotEmpty)
                Padding(
                  padding: const EdgeInsets.only(top: 12),
                  child: TextButton.icon(
                    onPressed: () => launchUrl(Uri.parse(p.instagramUrl!), mode: LaunchMode.externalApplication),
                    icon: const Icon(Icons.photo_camera_outlined),
                    label: Text(context.t('p.instagram')),
                  ),
                ),
            ]),
          ),
          if (related.isNotEmpty) ...[
            SectionTitle(context.t('p.related')),
            SizedBox(
              height: productCardHeight(context, 170) + 16,
              child: ListView.separated(
                scrollDirection: Axis.horizontal,
                padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                itemCount: related.length,
                separatorBuilder: (_, _) => const SizedBox(width: 12),
                itemBuilder: (_, i) => SizedBox(width: 170, child: ProductCard(related[i])),
              ),
            ),
          ],
        ]),
      ),
      SafeArea(
        top: false,
        child: Container(
          padding: const EdgeInsets.fromLTRB(16, 10, 16, 10),
          decoration: const BoxDecoration(color: Colors.white, border: Border(top: BorderSide(color: C.line))),
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            Row(children: [
              QtyStepper(value: _qty, max: maxQty, onChanged: p.available ? (v) => setState(() => _qty = v) : null),
              const SizedBox(width: 12),
              Expanded(
                child: FilledButton.icon(
                  style: FilledButton.styleFrom(backgroundColor: C.lime, foregroundColor: C.ink),
                  onPressed: p.available
                      ? () {
                          context.read<CartState>().add(p, _qty);
                          context.toast(context.tr('app.added'));
                        }
                      : null,
                  icon: const Icon(Icons.add_shopping_cart_rounded),
                  label: Text(p.available ? context.t('p.add') : context.t('p.out')),
                ),
              ),
            ]),
            if (clinics.isNotEmpty && p.available) ...[
              const SizedBox(height: 8),
              SizedBox(
                width: double.infinity,
                child: OutlinedButton.icon(
                  onPressed: () => _addToClinic(p, clinics),
                  icon: const Icon(Icons.groups_outlined),
                  label: Text(context.t('app.addClinic')),
                ),
              ),
            ],
          ]),
        ),
      ),
    ]);
  }

  Widget _perks(BuildContext context) {
    Widget row(IconData i, String k) => Padding(
          padding: const EdgeInsets.symmetric(vertical: 3),
          child: Row(children: [Icon(i, size: 18, color: C.teal), const SizedBox(width: 8), Expanded(child: Text(context.t(k), style: const TextStyle(fontSize: 13)))]),
        );
    return Container(
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(color: C.mint, borderRadius: BorderRadius.circular(14)),
      child: Column(children: [
        row(Icons.verified_outlined, 'p.original'),
        row(Icons.local_shipping_outlined, 'p.freeDelivery'),
        row(Icons.payments_outlined, 'p.cash'),
      ]),
    );
  }

  Future<void> _addToClinic(Product p, List<Membership> clinics) async {
    var clinic = clinics.first;
    if (clinics.length > 1) {
      final picked = await showModalBottomSheet<Membership>(
        context: context,
        showDragHandle: true,
        builder: (ctx) => SafeArea(
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            Text(ctx.t('app.chooseClinic'), style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w800)),
            for (final c in clinics)
              ListTile(
                leading: const Icon(Icons.local_hospital_outlined),
                title: Text(c.name),
                subtitle: Text(ctx.t(c.isOwner ? 'a.owner' : 'a.doctor')),
                onTap: () => Navigator.pop(ctx, c),
              ),
          ]),
        ),
      );
      if (picked == null) return;
      clinic = picked;
    }
    if (!mounted) return;
    try {
      await context.api.post('/clinics/${clinic.id}/cart/items', {'id': p.id, 'qty': _qty});
      if (!mounted) return;
      context.read<Session>().clinicCartChanged();
      context.toast('${context.tr('app.addedClinic')}: ${clinic.name}');
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    }
  }
}
