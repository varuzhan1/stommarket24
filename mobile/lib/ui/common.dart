import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../api.dart';
import '../models.dart';
import '../state.dart';

/// Brand colours from the website (styles.css).
class C {
  static const ink = Color(0xFF0F2420);
  static const ink2 = Color(0xFF163430);
  static const cream = Color(0xFFECF5F1);
  static const paper = Color(0xFFF8FBF9);
  static const line = Color(0xFFD8E6E0);
  static const lime = Color(0xFF9FE3C9);
  static const teal = Color(0xFF13806A);
  static const mint = Color(0xFFE1F5EE);
  static const muted = Color(0xFF6E7773);
  static const red = Color(0xFFE0533D);
  static const amber = Color(0xFFB7791F);
}

ThemeData buildTheme() {
  final scheme = ColorScheme.fromSeed(seedColor: C.teal, primary: C.teal, surface: Colors.white, error: C.red);
  final border = OutlineInputBorder(borderRadius: BorderRadius.circular(12), borderSide: const BorderSide(color: C.line));
  return ThemeData(
    colorScheme: scheme,
    scaffoldBackgroundColor: C.paper,
    appBarTheme: const AppBarTheme(backgroundColor: C.paper, foregroundColor: C.ink, elevation: 0, scrolledUnderElevation: 0.5, centerTitle: false),
    inputDecorationTheme: InputDecorationTheme(
      filled: true,
      fillColor: Colors.white,
      border: border,
      enabledBorder: border,
      focusedBorder: border.copyWith(borderSide: const BorderSide(color: C.teal, width: 1.6)),
      contentPadding: const EdgeInsets.symmetric(horizontal: 14, vertical: 14),
    ),
    filledButtonTheme: FilledButtonThemeData(
      style: FilledButton.styleFrom(
        backgroundColor: C.ink,
        foregroundColor: Colors.white,
        minimumSize: const Size(0, 50),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
        textStyle: const TextStyle(fontWeight: FontWeight.w700, fontSize: 16),
      ),
    ),
    outlinedButtonTheme: OutlinedButtonThemeData(
      style: OutlinedButton.styleFrom(
        foregroundColor: C.ink,
        minimumSize: const Size(0, 48),
        side: const BorderSide(color: C.line, width: 1.5),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
      ),
    ),
    cardTheme: CardThemeData(
      color: Colors.white,
      elevation: 0,
      margin: EdgeInsets.zero,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18), side: const BorderSide(color: C.line)),
    ),
    navigationBarTheme: const NavigationBarThemeData(backgroundColor: Colors.white, indicatorColor: C.mint),
    chipTheme: const ChipThemeData(side: BorderSide(color: C.line)),
  );
}

extension Ctx on BuildContext {
  String t(String key, [Map<String, Object?> params = const {}]) => watch<AppState>().t(key, params);
  String tr(String key, [Map<String, Object?> params = const {}]) => read<AppState>().t(key, params);
  String get lang => watch<AppState>().lang;
  Api get api => read<Api>();

  void toast(String text, {bool error = false}) {
    ScaffoldMessenger.of(this)
      ..hideCurrentSnackBar()
      ..showSnackBar(SnackBar(content: Text(text), backgroundColor: error ? C.red : C.ink, behavior: SnackBarBehavior.floating, duration: Duration(seconds: error ? 4 : 2)));
  }

  /// Friendly text for an API error.
  String errorText(Object e) {
    final a = read<AppState>();
    if (e is ApiError) {
      if (e.isNetwork) return a.t('app.netError');
      final known = {
        'invalid_credentials': 'qa.badLogin',
        'admin_account': 'app.adminNoDelete', // an account with the ADMIN role can't be deleted from the app
        'customers_only': 'qa.badLogin',
        'phone_taken': 'app.phoneTaken',
        'email_taken': 'qa.emailTaken',
        'already_member': 'a.already_member',
        'already_invited': 'a.already_invited',
        'cannot_invite_self': 'a.cannot_invite_self',
        'invitation_not_pending': 'a.invitation_not_pending',
        'only_owner': 'a.onlyOwner',
        'phone_verification_required': 'a.verifyFirst',
        'cart_empty': 'cart.empty',
      };
      if (known[e.code] != null) return a.t(known[e.code]!);
      if (e.code == 'insufficient_stock' || e.code == 'unavailable') {
        final n = (e.data['available'] as num?)?.toInt() ?? 0;
        final name = e.data['product_name'] ?? '';
        return '$name: ${n > 0 ? a.t('stock.left', {'n': n}) : a.t('stock.none')}';
      }
    }
    return a.t('app.error');
  }
}

String formatPrice(int n) {
  final s = n.toString();
  final b = StringBuffer();
  for (var i = 0; i < s.length; i++) {
    if (i > 0 && (s.length - i) % 3 == 0) b.write(' ');
    b.write(s[i]);
  }
  return '$b ֏';
}

String formatDate(DateTime? d) {
  if (d == null) return '';
  String two(int v) => v.toString().padLeft(2, '0');
  return '${two(d.day)}.${two(d.month)}.${d.year}';
}

class PriceText extends StatelessWidget {
  const PriceText(this.p, {super.key, this.big = false});
  final Product p;
  final bool big;
  @override
  Widget build(BuildContext context) {
    if (p.price == null) {
      return Text(context.t('p.priceRequest'), style: TextStyle(color: C.teal, fontWeight: FontWeight.w700, fontSize: big ? 18 : 13));
    }
    return Wrap(crossAxisAlignment: WrapCrossAlignment.end, spacing: 6, children: [
      Text(formatPrice(p.price!), style: TextStyle(fontWeight: FontWeight.w800, fontSize: big ? 24 : 15, color: C.ink)),
      if (p.oldPrice != null)
        Text(formatPrice(p.oldPrice!),
            style: TextStyle(decoration: TextDecoration.lineThrough, color: C.muted, fontSize: big ? 15 : 12)),
    ]);
  }
}

class StockChip extends StatelessWidget {
  const StockChip(this.p, {super.key});
  final Product p;
  @override
  Widget build(BuildContext context) {
    final (label, color) = switch (p.stock) {
      'out' => (context.t('p.out'), C.red),
      'on_order' => (context.t('p.onOrder'), C.amber),
      _ => (context.t('p.inStock'), C.teal),
    };
    return Row(mainAxisSize: MainAxisSize.min, children: [
      Container(width: 8, height: 8, decoration: BoxDecoration(color: color, shape: BoxShape.circle)),
      const SizedBox(width: 6),
      Text(label, style: TextStyle(color: color, fontWeight: FontWeight.w600, fontSize: 13)),
    ]);
  }
}

class ProductImage extends StatelessWidget {
  const ProductImage(this.p, {super.key, this.fit = BoxFit.cover});
  final Product p;
  final BoxFit fit;
  @override
  Widget build(BuildContext context) {
    final url = context.api.image(p.image);
    final empty = Container(
      color: C.cream,
      alignment: Alignment.center,
      child: Column(mainAxisSize: MainAxisSize.min, children: [
        const Icon(Icons.medical_services_outlined, color: C.teal, size: 40),
        if (p.brandName != null) Text(p.brandName!, style: const TextStyle(color: C.muted, fontSize: 12)),
      ]),
    );
    if (url == null) return empty;
    return Image.network(url, fit: fit, errorBuilder: (_, _, _) => empty);
  }
}

class QtyStepper extends StatelessWidget {
  const QtyStepper({super.key, required this.value, required this.onChanged, this.max = 999});
  final int value;
  final int max;
  final ValueChanged<int>? onChanged;
  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: BoxDecoration(border: Border.all(color: C.line), borderRadius: BorderRadius.circular(12), color: Colors.white),
      child: Row(mainAxisSize: MainAxisSize.min, children: [
        IconButton(
            visualDensity: VisualDensity.compact,
            onPressed: onChanged == null || value <= 1 ? null : () => onChanged!(value - 1),
            icon: const Icon(Icons.remove, size: 18)),
        SizedBox(width: 28, child: Text('$value', textAlign: TextAlign.center, style: const TextStyle(fontWeight: FontWeight.w700))),
        IconButton(
            visualDensity: VisualDensity.compact,
            onPressed: onChanged == null || value >= max ? null : () => onChanged!(value + 1),
            icon: const Icon(Icons.add, size: 18)),
      ]),
    );
  }
}

/// Loads [future] and shows a spinner, an error with "Retry", or [builder].
class Loader<T> extends StatefulWidget {
  const Loader({super.key, required this.load, required this.builder});
  final Future<T> Function() load;
  final Widget Function(BuildContext context, T data, Future<void> Function() reload) builder;
  @override
  State<Loader<T>> createState() => _LoaderState<T>();
}

class _LoaderState<T> extends State<Loader<T>> {
  late Future<T> _f = widget.load();
  Future<void> _reload() async {
    final f = widget.load();
    setState(() => _f = f);
    try {
      await f;
    } catch (_) {}
  }

  @override
  Widget build(BuildContext context) {
    return FutureBuilder<T>(
      future: _f,
      builder: (context, s) {
        if (s.connectionState != ConnectionState.done) return const Center(child: CircularProgressIndicator());
        if (s.hasError) return ErrorBox(text: context.errorText(s.error!), onRetry: _reload);
        return widget.builder(context, s.data as T, _reload);
      },
    );
  }
}

class ErrorBox extends StatelessWidget {
  const ErrorBox({super.key, required this.text, this.onRetry});
  final String text;
  final VoidCallback? onRetry;
  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Column(mainAxisSize: MainAxisSize.min, children: [
          const Icon(Icons.wifi_off_rounded, size: 44, color: C.muted),
          const SizedBox(height: 12),
          Text(text, textAlign: TextAlign.center, style: const TextStyle(color: C.muted)),
          if (onRetry != null) ...[
            const SizedBox(height: 16),
            OutlinedButton(onPressed: onRetry, child: Text(context.t('app.retry'))),
          ],
        ]),
      ),
    );
  }
}

class EmptyBox extends StatelessWidget {
  const EmptyBox({super.key, required this.icon, required this.title, this.text, this.action});
  final IconData icon;
  final String title;
  final String? text;
  final Widget? action;
  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Column(mainAxisSize: MainAxisSize.min, children: [
          Icon(icon, size: 56, color: C.teal),
          const SizedBox(height: 12),
          Text(title, textAlign: TextAlign.center, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w700)),
          if (text != null) ...[const SizedBox(height: 6), Text(text!, textAlign: TextAlign.center, style: const TextStyle(color: C.muted))],
          if (action != null) ...[const SizedBox(height: 18), action!],
        ]),
      ),
    );
  }
}

class SectionTitle extends StatelessWidget {
  const SectionTitle(this.text, {super.key, this.trailing});
  final String text;
  final Widget? trailing;
  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 20, 8, 10),
      child: Row(children: [
        Expanded(child: Text(text, style: const TextStyle(fontSize: 19, fontWeight: FontWeight.w800, color: C.ink))),
        ?trailing,
      ]),
    );
  }
}

/// Order status pill (NEW, CONFIRMED, SHIPPED, DELIVERED, CANCELLED).
class StatusPill extends StatelessWidget {
  const StatusPill(this.status, {super.key});
  final String status;
  @override
  Widget build(BuildContext context) {
    final color = switch (status) {
      'CANCELLED' => C.red,
      'DELIVERED' => C.teal,
      'SHIPPED' => const Color(0xFF2B6CB0),
      'CONFIRMED' => C.amber,
      _ => C.muted,
    };
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(color: color.withValues(alpha: .12), borderRadius: BorderRadius.circular(20)),
      child: Text(context.t('a.status.$status'), style: TextStyle(color: color, fontWeight: FontWeight.w700, fontSize: 12)),
    );
  }
}

Widget badgeIcon(IconData icon, int n) => n > 0
    ? Badge(label: Text('$n'), backgroundColor: C.red, child: Icon(icon))
    : Icon(icon);

/// Lets screens outside the tab stacks (the consultant chat) switch tabs. Set by HomeShell.
class ShellNav {
  static void Function({String category, String q})? openCatalog;
  static void Function(int tab)? openTab;
}
