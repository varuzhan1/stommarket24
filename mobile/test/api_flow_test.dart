// End-to-end check of the app's API layer against a running server (native cookie handling, response shapes).
// Skipped unless a server is given:
//   flutter test test/api_flow_test.dart --dart-define=API_BASE=http://localhost:8080
// Uses the local SMS mode (app.sms.provider=log), where the server returns the code as dev_code.
@TestOn('vm')
library;

import 'dart:math';

import 'package:flutter_test/flutter_test.dart';
import 'package:stommarket24/api.dart';
import 'package:stommarket24/models.dart';

const _base = String.fromEnvironment('API_BASE');

void main() {
  final skip = _base.isEmpty || _base.contains('stommarket24.shop') ? 'needs --dart-define=API_BASE=<local server>' : null;
  final rnd = Random().nextInt(899999) + 100000;

  Future<Api> signUp(String who, String type, {String? clinic}) async {
    final api = Api();
    final r = await api.post('/account/register', {
      'email': '$who$rnd@test.am',
      'password': 'secret123',
      'name': '$who $rnd',
      'phone': '+37499${who == 'owner' ? 1 : (who == 'doc' ? 2 : (who == 'login' ? 4 : 3))}${rnd.toString().substring(0, 5)}',
      'account_type': type,
      'clinic_name': clinic,
    });
    expect(Profile(Map<String, dynamic>.from(r)).status, 'NEW');
    return api;
  }

  Future<void> verify(Api api) async {
    final me = Profile(Map<String, dynamic>.from(await api.get('/account/me')));
    final sent = await api.post('/account/phone/send', {'phone': me.phone});
    final p = Profile(Map<String, dynamic>.from(await api.post('/account/phone/verify', {'code': sent['dev_code']})));
    expect(p.verified, isTrue);
  }

  Map<String, dynamic> delivery(String name) =>
      {'name': name, 'phone': '+37499000000', 'country': 'AM', 'city': 'Yerevan', 'payment_method': 'cash', 'lang': 'ru'};

  test('customer: register, phone check, order, my orders, logout', () async {
    final products = (await Api().get('/products') as List).map((e) => Product(Map<String, dynamic>.from(e))).toList();
    final p = products.firstWhere((p) => p.available);

    final api = await signUp('cust', 'CUSTOMER');
    // Unconfirmed phone: the server refuses the order.
    final order = {...delivery('Cust'), 'clinic': 'Smile', 'address': 'Abovyan 1', 'items': [{'id': p.id, 'qty': 1}]};
    await expectLater(api.post('/orders', order), throwsA(isA<ApiError>().having((e) => e.code, 'code', 'phone_verification_required')));
    await verify(api);
    final created = await api.post('/orders', order);
    expect('${created['number']}', startsWith('SM'));

    final mine = (await api.get('/account/orders') as List).map((e) => OrderSummary(Map<String, dynamic>.from(e))).toList();
    expect(mine.single.number, created['number']);
    expect(mine.single.items.single.qty, 1);

    await api.post('/auth/logout');
    await expectLater(api.get('/account/me'), throwsA(isA<ApiError>().having((e) => e.status, 'status', 401)));
  }, skip: skip);

  test('sign in by phone keeps the session', () async {
    final first = await signUp('login', 'CUSTOMER');
    final phone = Profile(Map<String, dynamic>.from(await first.get('/account/me'))).phone;
    final api = Api();
    await api.post('/auth/login', {'email': phone, 'password': 'secret123'});
    expect(Profile(Map<String, dynamic>.from(await api.get('/account/me'))).phone, phone);
  }, skip: skip);

  test('clinic: invite doctor, doctor adds to shared cart, only owner checks out', () async {
    final products = (await Api().get('/products') as List).map((e) => Product(Map<String, dynamic>.from(e))).toList();
    final p = products.firstWhere((p) => p.available);

    final owner = await signUp('owner', 'CLINIC_OWNER', clinic: 'Clinic $rnd');
    final ownerMe = Profile(Map<String, dynamic>.from(await owner.get('/account/me')));
    final clinicId = ownerMe.clinics.single.id;
    expect(ownerMe.clinics.single.isOwner, isTrue);

    final doc = await signUp('doc', 'CUSTOMER');
    final found = await owner.get('/clinics/$clinicId/user-search', query: {'q': 'doc$rnd@test.am'}) as List;
    await owner.post('/clinics/$clinicId/invitations', {'user_id': found.single['id']});

    final notes = await doc.get('/account/notifications');
    final inv = (notes['items'] as List).firstWhere((n) => n['type'] == 'CLINIC_INVITATION')['invitation'];
    await doc.post('/account/invitations/${inv['id']}/accept');
    final docMe = Profile(Map<String, dynamic>.from(await doc.get('/account/me')));
    expect(docMe.clinics.single.role, 'DOCTOR');

    await doc.post('/clinics/$clinicId/cart/items', {'id': p.id, 'qty': 2});
    final cart = await owner.get('/clinics/$clinicId/cart');
    expect((cart['items'] as List).single['qty'], 2);
    expect(cart['can_checkout'], isTrue);

    final d = {...delivery('Owner'), 'address': 'Tbilisi ave 5'};
    await expectLater(doc.post('/clinics/$clinicId/cart/checkout', d), throwsA(isA<ApiError>()));
    await verify(owner);
    final placed = await owner.post('/clinics/$clinicId/cart/checkout', d);
    expect('${placed['number']}', startsWith('SM'));
    final orders = await owner.get('/clinics/$clinicId/orders') as List;
    expect(OrderSummary(Map<String, dynamic>.from(orders.single)).clinic, 'Clinic $rnd'); // clinic name from the profile
  }, skip: skip);
}
