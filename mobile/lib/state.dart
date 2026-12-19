import 'dart:async';
import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'api.dart';
import 'push.dart';
import 'models.dart';

const langs = ['hy', 'ru', 'en', 'ka'];

/// Language, translations and catalog meta (categories, brands).
class AppState extends ChangeNotifier {
  AppState(this.api, this._prefs);
  final Api api;
  final SharedPreferences _prefs;
  Map<String, Map<String, String>> _dict = {};
  String lang = 'ru';
  Meta? meta;

  Future<void> init() async {
    final raw = jsonDecode(await rootBundle.loadString('assets/i18n.json')) as Map<String, dynamic>;
    _dict = raw.map((l, v) => MapEntry(l, Map<String, String>.from(v as Map)));
    final saved = _prefs.getString('sm24_lang');
    if (saved != null && langs.contains(saved)) {
      lang = saved;
    } else {
      // First start: phone language if we have it, otherwise Russian (same default as the site).
      final sys = PlatformDispatcher.instance.locale.languageCode;
      lang = langs.contains(sys) ? sys : 'ru';
    }
  }

  String t(String key, [Map<String, Object?> params = const {}]) {
    var s = _dict[lang]?[key] ?? _dict['ru']?[key] ?? key;
    params.forEach((k, v) => s = s.replaceAll('{$k}', '${v ?? ''}'));
    return s;
  }

  Future<void> setLang(String l) async {
    lang = l;
    await _prefs.setString('sm24_lang', l);
    notifyListeners();
  }

  Future<Meta> loadMeta({bool force = false}) async {
    if (meta != null && !force) return meta!;
    meta = Meta.fromJson(Map<String, dynamic>.from(await api.get('/meta')));
    notifyListeners();
    return meta!;
  }
}

class CartLine {
  CartLine(this.product, this.qty);
  final Product product;
  int qty;
  Map<String, dynamic> toJson() => {'p': product.json, 'qty': qty};
}

/// Personal cart, kept on the phone (like the website keeps it in the browser).
class CartState extends ChangeNotifier {
  CartState(this._prefs) {
    try {
      final raw = jsonDecode(_prefs.getString(_key) ?? '[]') as List;
      lines.addAll(raw.map((e) => CartLine(Product(Map<String, dynamic>.from(e['p'])), e['qty'] as int)));
    } catch (_) {}
  }
  static const _key = 'sm24_cart';
  final SharedPreferences _prefs;
  final List<CartLine> lines = [];

  int get count => lines.fold(0, (s, l) => s + l.qty);
  int get total => lines.fold(0, (s, l) => s + (l.product.price ?? 0) * l.qty);
  bool get hasPriceRequests => lines.any((l) => l.product.price == null);

  void add(Product p, [int qty = 1]) {
    final i = lines.indexWhere((l) => l.product.id == p.id);
    if (i >= 0) {
      lines[i].qty = (lines[i].qty + qty).clamp(1, 999);
    } else {
      lines.add(CartLine(p, qty.clamp(1, 999)));
    }
    _save();
  }

  void setQty(int id, int qty) {
    for (final l in lines) {
      if (l.product.id == id) l.qty = qty.clamp(1, 999);
    }
    _save();
  }

  void remove(int id) {
    lines.removeWhere((l) => l.product.id == id);
    _save();
  }

  void clear() {
    lines.clear();
    _save();
  }

  void _save() {
    _prefs.setString(_key, jsonEncode(lines.map((l) => l.toJson()).toList()));
    notifyListeners();
  }
}

/// The signed-in customer (or null) and the notification badge.
class Session extends ChangeNotifier {
  Session(this.api) {
    api.onUnauthorized = () {
      if (profile != null) {
        profile = null;
        api.clearSession();
        notifyListeners();
      }
    };
  }
  final Api api;
  Profile? profile;
  int unread = 0;
  bool ready = false;
  Timer? _poll;

  bool get signedIn => profile != null;

  /// Bumped when a clinic cart may have changed (item added here, or the cart tab opened), so open carts reload.
  int clinicCartRev = 0;
  void clinicCartChanged() {
    clinicCartRev++;
    notifyListeners();
  }

  /// Restores the saved session on start. Network errors keep the user signed out for now, not logged out.
  Future<void> init() async {
    if (api.hasSession) {
      try {
        await refresh();
    Push.register(api, ''); // no-op until push is switched on
      } catch (_) {}
    }
    ready = true;
    notifyListeners();
    _poll = Timer.periodic(const Duration(seconds: 60), (_) => refreshUnread());
  }

  Future<Profile> refresh() async {
    final p = Profile(Map<String, dynamic>.from(await api.get('/account/me')));
    _set(p);
    return p;
  }

  void _set(Profile? p) {
    profile = p;
    unread = p?.unread ?? 0;
    notifyListeners();
  }

  /// Sets the profile from a response that already has it (register, phone verify, profile edit).
  void setProfile(dynamic json) => _set(Profile(Map<String, dynamic>.from(json)));

  Future<void> refreshUnread() async {
    if (profile == null) return;
    try {
      final r = await api.get('/account/notifications/unread-count');
      final n = (r['unread'] as num?)?.toInt() ?? 0;
      if (n != unread) {
        unread = n;
        notifyListeners();
      }
    } catch (_) {}
  }

  Future<void> login(String login, String password) async {
    final r = await api.post('/auth/login', {'email': login.trim(), 'password': password});
    final roles = (r['roles'] as List? ?? []).map((e) => '$e').toList();
    if (!roles.contains('USER')) {
      // Every account is a USER (admins too, they just also have ADMIN); this only guards against an odd server answer.
      await logout();
      throw ApiError(403, {'error': 'customers_only'});
    }
    await refresh();
  }

  Future<void> register(Map<String, dynamic> body) async {
    setProfile(await api.post('/account/register', body));
  }

  Future<void> logout() async {
    await Push.unregister(api);
    try {
      await api.post('/auth/logout');
    } catch (_) {}
    await api.clearSession();
    _set(null);
  }

  @override
  void dispose() {
    _poll?.cancel();
    super.dispose();
  }
}
