/// Data classes for the JSON the server returns (snake_case, see Dtos.java / controllers).
library;

String? _s(dynamic v) => v?.toString();
int? _i(dynamic v) => v is int ? v : (v is num ? v.toInt() : int.tryParse('${v ?? ''}'));

/// Picks `<field>_<lang>` with the same fallbacks as the website: chosen language, then Russian, then English.
String pickLang(Map<String, dynamic> j, String field, String lang) {
  for (final l in [lang, 'ru', 'en']) {
    final v = j['${field}_$l'];
    if (v is String && v.trim().isNotEmpty) return v;
  }
  return '';
}

class Product {
  Product(this.json);
  final Map<String, dynamic> json;

  factory Product.fromJson(Map<String, dynamic> j) => Product(j);

  int get id => _i(json['id'])!;
  String get slug => _s(json['slug']) ?? '';
  String? get sku => _s(json['sku']);
  String? get brandName => _s(json['brand_name']);
  String? get brandSlug => _s(json['brand_slug']);
  String? get categorySlug => _s(json['category_slug']);
  int? get price => _i(json['price']);
  int? get oldPrice => _i(json['old_price']);

  /// in_stock | on_order | out
  String get stock => _s(json['stock']) ?? 'in_stock';
  int? get stockQty => _i(json['stock_qty']);
  String? get image => _s(json['image']);
  String? get instagramUrl => _s(json['instagram_url']);
  bool get isNew => json['is_new'] == true;
  bool get isFeatured => json['is_featured'] == true;
  bool get available => stock != 'out';

  String name(String lang) => pickLang(json, 'name', lang);
  String short(String lang) => pickLang(json, 'short', lang);
  String desc(String lang) => pickLang(json, 'desc', lang);
  String category(String lang) => pickLang(json, 'category', lang);

  /// Specs are `{ru, hy, en, ka, value}`: the name per language, one value.
  List<Spec> specs(String lang) => (json['specs'] as List? ?? [])
      .whereType<Map>()
      .map((m) {
        final name = [lang, 'ru', 'en'].map((l) => _s(m[l]) ?? '').firstWhere((v) => v.trim().isNotEmpty, orElse: () => '');
        return Spec(name, _s(m['value']) ?? '');
      })
      .where((s) => s.name.isNotEmpty || s.value.isNotEmpty)
      .toList();
}

class Spec {
  Spec(this.name, this.value);
  final String name;
  final String value;
}

class Category {
  Category(this.json);
  final Map<String, dynamic> json;
  int get id => _i(json['id'])!;
  String get slug => _s(json['slug']) ?? '';
  String? get icon => _s(json['icon']);
  int get count => _i(json['count']) ?? 0;
  String name(String lang) => pickLang(json, 'name', lang);
}

class Brand {
  Brand(this.json);
  final Map<String, dynamic> json;
  String get slug => _s(json['slug']) ?? '';
  String get name => _s(json['name']) ?? '';
  int get count => _i(json['count']) ?? 0;
}

class Meta {
  Meta(this.categories, this.brands, this.soonNotice);
  final List<Category> categories;
  final List<Brand> brands;
  final bool soonNotice;

  factory Meta.fromJson(Map<String, dynamic> j) => Meta(
        (j['categories'] as List? ?? []).map((e) => Category(Map<String, dynamic>.from(e))).toList(),
        (j['brands'] as List? ?? []).map((e) => Brand(Map<String, dynamic>.from(e))).toList(),
        j['soon_notice'] == true,
      );
}

class Membership {
  Membership(this.id, this.name, this.role);
  final int id;
  final String name;

  /// OWNER | DOCTOR
  final String role;
  bool get isOwner => role == 'OWNER';

  factory Membership.fromJson(Map j) => Membership(_i(j['id'])!, _s(j['name']) ?? '', _s(j['role']) ?? 'DOCTOR');
}

class Profile {
  Profile(this.json);
  final Map<String, dynamic> json;

  int get id => _i(json['id'])!;
  String get email => _s(json['email']) ?? '';
  String get name => _s(json['name']) ?? '';
  String get phone => _s(json['phone']) ?? '';

  /// CUSTOMER | CLINIC_OWNER
  String get accountType => _s(json['account_type']) ?? 'CUSTOMER';
  bool get isClinicOwner => accountType == 'CLINIC_OWNER';

  /// Extra rights from the server (role-based access), e.g. ["ADMIN"]. The server checks them on every request;
  /// the app only uses them to show the admin panel link.
  List<String> get roles => (json['roles'] as List? ?? []).map((e) => '$e').toList();
  bool get isAdmin => roles.contains('ADMIN');
  String get clinicName => _s(json['clinic_name']) ?? '';
  String get clinicAddress => _s(json['clinic_address']) ?? '';

  /// NEW | VERIFIED
  String get status => _s(json['status']) ?? 'NEW';
  bool get verified => status == 'VERIFIED';
  int get unread => _i(json['unread_notifications']) ?? 0;
  List<Membership> get clinics => (json['clinics'] as List? ?? []).whereType<Map>().map(Membership.fromJson).toList();
}

class OrderItem {
  OrderItem(this.name, this.price, this.qty);
  final String name;
  final int? price;
  final int qty;
  factory OrderItem.fromJson(Map j) => OrderItem(_s(j['name']) ?? '', _i(j['price']), _i(j['qty']) ?? 1);
}

class OrderSummary {
  OrderSummary(this.json);
  final Map<String, dynamic> json;
  String get number => _s(json['number']) ?? '';

  /// NEW | CONFIRMED | SHIPPED | DELIVERED | CANCELLED
  String get status => _s(json['status']) ?? 'NEW';
  int get total => _i(json['total']) ?? 0;
  bool get hasPriceRequests => json['has_price_requests'] == true;
  DateTime? get createdAt => DateTime.tryParse(_s(json['created_at']) ?? '');
  String get clinic => _s(json['clinic']) ?? '';
  String get city => _s(json['city']) ?? '';
  String get address => _s(json['address']) ?? '';
  int? get clinicId => _i(json['clinic_id']);
  List<OrderItem> get items => (json['items'] as List? ?? []).whereType<Map>().map(OrderItem.fromJson).toList();
}
