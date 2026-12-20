import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'api.dart';
import 'state.dart';
import 'ui/account.dart';
import 'ui/cart.dart';
import 'ui/catalog.dart';
import 'ui/common.dart';
import 'ui/intro.dart';
import 'update.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  final prefs = await SharedPreferences.getInstance();
  final api = Api();
  await api.init();
  final app = AppState(api, prefs);
  await app.init();
  final session = Session(api);
  session.init(); // restores the saved sign-in in the background
  OpeningIntro.enabled = true; // opening animation, once per app launch (as on the site, once per visit)
  runApp(StommarketApp(api: api, app: app, cart: CartState(prefs), session: session));
}

class StommarketApp extends StatelessWidget {
  const StommarketApp({super.key, required this.api, required this.app, required this.cart, required this.session});
  final Api api;
  final AppState app;
  final CartState cart;
  final Session session;

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        Provider.value(value: api),
        ChangeNotifierProvider.value(value: app),
        ChangeNotifierProvider.value(value: cart),
        ChangeNotifierProvider.value(value: session),
      ],
      child: Consumer<AppState>(
        builder: (context, app, _) => MaterialApp(
          title: 'Stommarket24',
          debugShowCheckedModeBanner: false,
          theme: buildTheme(),
          locale: Locale(app.lang),
          supportedLocales: [for (final l in langs) Locale(l)],
          localizationsDelegates: GlobalMaterialLocalizations.delegates,
          home: const HomeShell(),
          builder: (context, child) => OpeningIntro(child: child ?? const SizedBox()),
        ),
      ),
    );
  }
}

/// Bottom navigation: Home, Catalog, Cart, Account. Each tab keeps its own navigation stack.
class HomeShell extends StatefulWidget {
  const HomeShell({super.key});
  @override
  State<HomeShell> createState() => _HomeShellState();
}

class _HomeShellState extends State<HomeShell> {
  int _tab = 0;
  final _navs = List.generate(4, (_) => GlobalKey<NavigatorState>());
  String _category = '';
  String _q = '';

  void _openCatalog({String category = '', String q = ''}) {
    setState(() {
      _category = category;
      _q = q;
      _tab = 1;
      _navs[1] = GlobalKey<NavigatorState>(); // fresh catalog stack with the new filter
    });
  }

  @override
  void initState() {
    super.initState();
    ShellNav.openCatalog = _openCatalog;
    // After the first frame: offer the new App Store version if one is out (iOS).
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (mounted) UpdateCheck.run(context, context.read<AppState>());
    });
    ShellNav.openTab = (i) => setState(() {
          _navs[i].currentState?.popUntil((r) => r.isFirst);
          _tab = i;
        });
  }

  Widget _tabRoot(int i) => switch (i) {
        0 => HomeScreen(openCatalog: _openCatalog),
        1 => CatalogScreen(category: _category, q: _q),
        2 => CartTab(openCatalog: _openCatalog),
        _ => const AccountTab(),
      };

  @override
  Widget build(BuildContext context) {
    final cartCount = context.watch<CartState>().count;
    final unread = context.watch<Session>().unread;
    return PopScope(
      canPop: false,
      onPopInvokedWithResult: (didPop, _) {
        if (didPop) return;
        final nav = _navs[_tab].currentState;
        if (nav != null && nav.canPop()) {
          nav.pop();
        } else if (_tab != 0) {
          setState(() => _tab = 0);
        } else {
          Navigator.of(context).maybePop();
        }
      },
      child: Scaffold(
        body: IndexedStack(
          index: _tab,
          children: [
            for (var i = 0; i < 4; i++)
              Navigator(
                key: _navs[i],
                onGenerateRoute: (_) => MaterialPageRoute(builder: (_) => _tabRoot(i)),
              ),
          ],
        ),
        bottomNavigationBar: NavigationBar(
          selectedIndex: _tab,
          onDestinationSelected: (i) {
            if (i == _tab) _navs[i].currentState?.popUntil((r) => r.isFirst);
            if (i == 2) context.read<Session>().clinicCartChanged(); // pick up what clinic colleagues added
            setState(() => _tab = i);
          },
          destinations: [
            NavigationDestination(icon: const Icon(Icons.home_outlined), selectedIcon: const Icon(Icons.home), label: context.t('tab.home')),
            NavigationDestination(icon: const Icon(Icons.grid_view_outlined), selectedIcon: const Icon(Icons.grid_view_rounded), label: context.t('nav.catalog')),
            NavigationDestination(icon: badgeIcon(Icons.shopping_cart_outlined, cartCount), selectedIcon: badgeIcon(Icons.shopping_cart, cartCount), label: context.t('nav.cart')),
            NavigationDestination(icon: badgeIcon(Icons.person_outline, unread), selectedIcon: badgeIcon(Icons.person, unread), label: context.t('tab.account')),
          ],
        ),
      ),
    );
  }
}
