import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../models.dart';
import '../state.dart';
import 'catalog.dart';
import 'checkout.dart';
import 'common.dart';

/// Cart tab: the personal cart and, for clinic members, each clinic's shared cart.
class CartTab extends StatefulWidget {
  const CartTab({super.key, required this.openCatalog});
  final VoidCallback openCatalog;
  @override
  State<CartTab> createState() => _CartTabState();
}

class _CartTabState extends State<CartTab> {
  int? _clinicId; // null = my cart

  @override
  Widget build(BuildContext context) {
    final clinics = context.watch<Session>().profile?.clinics ?? const <Membership>[];
    if (_clinicId != null && !clinics.any((c) => c.id == _clinicId)) _clinicId = null;
    return Scaffold(
      appBar: AppBar(title: Text(context.t('cart.title'))),
      body: Column(children: [
        if (clinics.isNotEmpty)
          SizedBox(
            height: 48,
            child: ListView(
              scrollDirection: Axis.horizontal,
              padding: const EdgeInsets.symmetric(horizontal: 16),
              children: [
                _tab(context.t('app.myCart'), Icons.person_outline, _clinicId == null, () => setState(() => _clinicId = null)),
                for (final c in clinics) _tab(c.name, Icons.groups_outlined, _clinicId == c.id, () => setState(() => _clinicId = c.id)),
              ],
            ),
          ),
        Expanded(child: _clinicId == null ? _MyCart(openCatalog: widget.openCatalog) : ClinicCart(key: ValueKey(_clinicId), clinicId: _clinicId!, openCatalog: widget.openCatalog)),
      ]),
    );
  }

  Widget _tab(String label, IconData icon, bool selected, VoidCallback onTap) => Padding(
        padding: const EdgeInsets.only(right: 8),
        child: ChoiceChip(
          avatar: Icon(icon, size: 18),
          label: Text(label),
          selected: selected,
          selectedColor: C.lime,
          showCheckmark: false,
          onSelected: (_) => onTap(),
        ),
      );
}

class _MyCart extends StatelessWidget {
  const _MyCart({required this.openCatalog});
  final VoidCallback openCatalog;
  @override
  Widget build(BuildContext context) {
    final cart = context.watch<CartState>();
    final lang = context.lang;
    if (cart.lines.isEmpty) {
      return EmptyBox(
        icon: Icons.shopping_cart_outlined,
        title: context.t('cart.empty'),
        text: context.t('cart.emptyText'),
        action: FilledButton(onPressed: openCatalog, child: Text(context.t('nav.catalog'))),
      );
    }
    return Column(children: [
      Expanded(
        child: ListView.separated(
          padding: const EdgeInsets.all(16),
          itemCount: cart.lines.length,
          separatorBuilder: (_, _) => const SizedBox(height: 10),
          itemBuilder: (context, i) {
            final l = cart.lines[i];
            return CartRow(
              product: l.product,
              title: l.product.name(lang),
              qty: l.qty,
              onQty: (v) => cart.setQty(l.product.id, v),
              onRemove: () => cart.remove(l.product.id),
            );
          },
        ),
      ),
      TotalBar(
        total: cart.total,
        priceRequests: cart.hasPriceRequests,
        button: FilledButton(
          onPressed: () => Navigator.of(context).push(MaterialPageRoute(builder: (_) => const CheckoutScreen())),
          child: Text(context.t('cart.checkout')),
        ),
      ),
    ]);
  }
}

class CartRow extends StatelessWidget {
  const CartRow({super.key, required this.product, required this.title, required this.qty, this.onQty, this.onRemove, this.subtitle});
  final Product product;
  final String title;
  final String? subtitle;
  final int qty;
  final ValueChanged<int>? onQty;
  final VoidCallback? onRemove;

  @override
  Widget build(BuildContext context) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(10),
        child: Row(crossAxisAlignment: CrossAxisAlignment.start, children: [
          GestureDetector(
            onTap: () => openProduct(context, product),
            child: ClipRRect(borderRadius: BorderRadius.circular(12), child: SizedBox(width: 72, height: 72, child: ProductImage(product))),
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
              Text(title, maxLines: 2, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.w600)),
              if (subtitle != null) Text(subtitle!, style: const TextStyle(color: C.muted, fontSize: 12)),
              const SizedBox(height: 4),
              product.price == null
                  ? Text(context.t('p.priceRequest'), style: const TextStyle(color: C.teal, fontWeight: FontWeight.w600, fontSize: 13))
                  : Text(formatPrice(product.price! * qty), style: const TextStyle(fontWeight: FontWeight.w800)),
              const SizedBox(height: 6),
              Row(children: [
                QtyStepper(value: qty, onChanged: onQty),
                const Spacer(),
                if (onRemove != null)
                  IconButton(tooltip: context.t('cart.remove'), onPressed: onRemove, icon: const Icon(Icons.delete_outline, color: C.muted)),
              ]),
            ]),
          ),
        ]),
      ),
    );
  }
}

class TotalBar extends StatelessWidget {
  const TotalBar({super.key, required this.total, required this.priceRequests, required this.button, this.note});
  final int total;
  final bool priceRequests;
  final Widget button;
  final String? note;
  @override
  Widget build(BuildContext context) {
    return SafeArea(
      top: false,
      child: Container(
        padding: const EdgeInsets.fromLTRB(16, 12, 16, 12),
        decoration: const BoxDecoration(color: Colors.white, border: Border(top: BorderSide(color: C.line))),
        child: Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.stretch, children: [
          Row(children: [
            Text(context.t('cart.delivery'), style: const TextStyle(color: C.muted)),
            const Spacer(),
            Text(context.t('cart.free'), style: const TextStyle(color: C.teal, fontWeight: FontWeight.w700)),
          ]),
          const SizedBox(height: 4),
          Row(children: [
            Text(context.t('cart.total'), style: const TextStyle(fontSize: 17, fontWeight: FontWeight.w700)),
            const Spacer(),
            Text(formatPrice(total), style: const TextStyle(fontSize: 20, fontWeight: FontWeight.w800)),
          ]),
          if (priceRequests) Padding(padding: const EdgeInsets.only(top: 4), child: Text(context.t('cart.priceNote'), style: const TextStyle(color: C.muted, fontSize: 12))),
          if (note != null) Padding(padding: const EdgeInsets.only(top: 4), child: Text(note!, style: const TextStyle(color: C.muted, fontSize: 12))),
          const SizedBox(height: 10),
          button,
        ]),
      ),
    );
  }
}

/// A clinic's shared cart. Doctors add items; only the owner places the order.
class ClinicCart extends StatefulWidget {
  const ClinicCart({super.key, required this.clinicId, required this.openCatalog});
  final int clinicId;
  final VoidCallback openCatalog;
  @override
  State<ClinicCart> createState() => _ClinicCartState();
}

class _ClinicCartState extends State<ClinicCart> {
  int _rev = 0;

  Future<Map<String, dynamic>> _load() async => Map<String, dynamic>.from(await context.api.get('/clinics/${widget.clinicId}/cart'));

  Future<void> _do(Future<dynamic> Function() call) async {
    try {
      await call();
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    }
    if (mounted) setState(() => _rev++);
  }

  @override
  Widget build(BuildContext context) {
    final lang = context.lang;
    final outside = context.select<Session, int>((s) => s.clinicCartRev);
    return Loader<Map<String, dynamic>>(
      key: ValueKey('$_rev/$outside'),
      load: _load,
      builder: (context, cart, reload) {
        final items = (cart['items'] as List).cast<Map>();
        final canCheckout = cart['can_checkout'] == true;
        if (items.isEmpty) {
          return RefreshIndicator(
            onRefresh: reload,
            child: ListView(children: [
              const SizedBox(height: 40),
              EmptyBox(
                icon: Icons.groups_outlined,
                title: context.t('cart.empty'),
                text: context.t('a.cartEmpty'),
                action: FilledButton(onPressed: widget.openCatalog, child: Text(context.t('nav.catalog'))),
              ),
            ]),
          );
        }
        return Column(children: [
          Expanded(
            child: RefreshIndicator(
              onRefresh: reload,
              child: ListView.separated(
                padding: const EdgeInsets.all(16),
                itemCount: items.length,
                separatorBuilder: (_, _) => const SizedBox(height: 10),
                itemBuilder: (context, i) {
                  final it = items[i];
                  final p = Product(Map<String, dynamic>.from(it['product']));
                  final canEdit = it['can_edit'] == true;
                  final id = it['id'];
                  return CartRow(
                    product: p,
                    title: p.name(lang),
                    subtitle: '${context.t('a.addedBy')}: ${it['added_by']?['name'] ?? ''}',
                    qty: (it['qty'] as num).toInt(),
                    onQty: canEdit ? (v) => _do(() => context.api.patch('/clinics/${widget.clinicId}/cart/items/$id', {'qty': v})) : null,
                    onRemove: canEdit ? () => _do(() => context.api.delete('/clinics/${widget.clinicId}/cart/items/$id')) : null,
                  );
                },
              ),
            ),
          ),
          TotalBar(
            total: (cart['total'] as num).toInt(),
            priceRequests: cart['has_price_requests'] == true,
            note: canCheckout ? null : context.t('a.onlyOwner'),
            button: FilledButton(
              onPressed: canCheckout
                  ? () async {
                      final done = await Navigator.of(context).push<bool>(MaterialPageRoute(
                          builder: (_) => CheckoutScreen(clinicId: widget.clinicId, clinicName: '${cart['clinic']?['name'] ?? ''}')));
                      if (done == true && mounted) setState(() => _rev++);
                    }
                  : null,
              child: Text(context.t('a.checkout')),
            ),
          ),
        ]);
      },
    );
  }
}
