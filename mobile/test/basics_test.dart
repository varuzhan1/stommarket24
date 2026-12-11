import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:stommarket24/models.dart';
import 'package:stommarket24/state.dart';
import 'package:stommarket24/ui/common.dart';

void main() {
  test('price format matches the site: 12 500 ֏', () {
    expect(formatPrice(12500), '12 500 ֏');
    expect(formatPrice(900), '900 ֏');
  });

  test('product text falls back to Russian, then English', () {
    final p = Product({'id': 1, 'name_ru': 'Композит', 'name_en': 'Composite', 'name_ka': '', 'specs': [{'ru': 'Объём', 'en': 'Volume', 'value': '4 g'}]});
    expect(p.name('ka'), 'Композит');
    expect(p.name('en'), 'Composite');
    expect(p.specs('en').single.name, 'Volume');
    expect(p.specs('hy').single.value, '4 g');
  });

  test('cart keeps lines on the phone and merges the same product', () async {
    SharedPreferences.setMockInitialValues({});
    final prefs = await SharedPreferences.getInstance();
    final cart = CartState(prefs);
    final p = Product({'id': 7, 'price': 1000, 'stock': 'in_stock'});
    cart.add(p);
    cart.add(p, 2);
    expect(cart.count, 3);
    expect(cart.total, 3000);
    expect(CartState(prefs).count, 3); // survives a restart
    cart.remove(7);
    expect(cart.lines, isEmpty);
  });
}
