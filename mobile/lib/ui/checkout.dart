import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../api.dart';
import '../state.dart';
import 'account.dart';
import 'auth.dart';
import 'common.dart';

/// Order form. Personal cart (guest or signed in) or, with [clinicId], the clinic's shared cart (owner only).
/// Clinic name and address come from the profile and can be changed for this order only.
class CheckoutScreen extends StatefulWidget {
  const CheckoutScreen({super.key, this.clinicId, this.clinicName});
  final int? clinicId;
  final String? clinicName;
  @override
  State<CheckoutScreen> createState() => _CheckoutScreenState();
}

class _CheckoutScreenState extends State<CheckoutScreen> {
  final _form = GlobalKey<FormState>();
  final _name = TextEditingController();
  final _phone = TextEditingController();
  final _email = TextEditingController();
  final _clinic = TextEditingController();
  final _address = TextEditingController();
  final _city = TextEditingController();
  final _comment = TextEditingController();
  String _country = 'AM';
  bool _guest = false;
  bool _sending = false;
  bool _prefilled = false;
  bool _fromProfile = false;
  Map<String, String> _serverErrors = {};

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    _prefill();
  }

  void _prefill() {
    final p = context.read<Session>().profile;
    if (p == null || _prefilled) return;
    _prefilled = true;
    if (_name.text.isEmpty) _name.text = p.name;
    if (_phone.text.isEmpty) _phone.text = p.phone;
    if (_email.text.isEmpty) _email.text = p.email;
    if (p.clinicName.isNotEmpty) _clinic.text = p.clinicName;
    if (widget.clinicName != null && _clinic.text.isEmpty) _clinic.text = widget.clinicName!;
    if (p.clinicAddress.isNotEmpty) _address.text = p.clinicAddress;
    _fromProfile = p.clinicName.isNotEmpty || p.clinicAddress.isNotEmpty;
  }

  @override
  void dispose() {
    for (final c in [_name, _phone, _email, _clinic, _address, _city, _comment]) {
      c.dispose();
    }
    super.dispose();
  }

  String? _req(String? v) => (v ?? '').trim().isEmpty ? context.tr('co.required') : null;
  String? _phoneCheck(String? v) {
    if (_req(v) != null) return _req(v);
    return RegExp(r'^[+\d][\d\s()-]{5,}$').hasMatch(v!.trim()) ? null : context.tr('co.invalidPhone');
  }

  Future<void> _submit() async {
    setState(() => _serverErrors = {});
    if (!_form.currentState!.validate()) return;
    final session = context.read<Session>();
    final cart = context.read<CartState>();
    final api = context.read<Api>();
    final lang = context.read<AppState>().lang;

    // Signed-in customer with an unconfirmed phone: confirm once before the first order (the server checks it too).
    if (session.profile != null && !session.profile!.verified) {
      final ok = await showPhoneVerify(context, phone: _phone.text.trim());
      if (ok != true || !mounted) return;
      _phone.text = session.profile!.phone;
    }

    setState(() => _sending = true);
    final body = {
      'name': _name.text.trim(),
      'phone': _phone.text.trim(),
      'email': _email.text.trim(),
      'clinic': _clinic.text.trim(),
      'country': _country,
      'city': _city.text.trim(),
      'address': _address.text.trim(),
      'comment': _comment.text.trim(),
      'payment_method': 'cash',
      'lang': lang,
      if (widget.clinicId == null) 'items': [for (final l in cart.lines) {'id': l.product.id, 'qty': l.qty}],
    };
    try {
      final r = widget.clinicId == null ? await api.post('/orders', body) : await api.post('/clinics/${widget.clinicId}/cart/checkout', body);
      if (widget.clinicId == null) cart.clear();
      if (!mounted) return;
      Navigator.of(context).pushReplacement(
        MaterialPageRoute(builder: (_) => DoneScreen(number: '${r['number']}', phone: _phone.text.trim())),
        result: true,
      );
    } on ApiError catch (e) {
      if (!mounted) return;
      setState(() => _sending = false);
      if (e.code == 'phone_verification_required') {
        final ok = await showPhoneVerify(context, phone: _phone.text.trim());
        if (ok == true && mounted) _submit();
      } else if (e.code == 'validation' && e.fields.isNotEmpty) {
        setState(() => _serverErrors = e.fields.map((k, v) => MapEntry(k, k == 'phone' ? context.tr('co.invalidPhone') : context.tr('co.required'))));
        _form.currentState!.validate();
      } else {
        context.toast(context.errorText(e), error: true);
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final session = context.watch<Session>();
    final cart = context.watch<CartState>();
    final p = session.profile;
    if (p != null) _prefill();
    final lang = context.lang;
    final showForm = p != null || _guest;

    return Scaffold(
      appBar: AppBar(title: Text(widget.clinicId == null ? context.t('co.title') : context.t('app.clinicOrder'))),
      body: Form(
        key: _form,
        child: ListView(padding: const EdgeInsets.all(16), children: [
          if (p == null) _authCard(context) else _signedIn(context, p.name, p.email, p.verified),
          if (showForm) ...[
            _section('1', context.t('co.contact')),
            _field(_name, 'co.name', validator: _req, hints: const [AutofillHints.name]),
            _field(_phone, 'co.phone', validator: _phoneCheck, keyboard: TextInputType.phone, hint: '+374 XX XXX XXX'),
            _field(_email, 'co.email', keyboard: TextInputType.emailAddress),
            _section('2', context.t('co.deliveryT')),
            SegmentedButton<String>(
              segments: [
                ButtonSegment(value: 'AM', label: Text('🇦🇲 ${context.t('co.AM')}')),
                ButtonSegment(value: 'GE', label: Text('🇬🇪 ${context.t('co.GE')}')),
              ],
              selected: {_country},
              showSelectedIcon: false,
              onSelectionChanged: (s) => setState(() => _country = s.first),
            ),
            const SizedBox(height: 12),
            _field(_clinic, 'co.clinic', validator: _req, name: 'clinic'),
            _field(_address, 'co.address', validator: _req, name: 'address'),
            if (_fromProfile)
              Padding(padding: const EdgeInsets.only(bottom: 10), child: Text(context.t('co.clinicHint'), style: const TextStyle(color: C.muted, fontSize: 12))),
            _field(_city, 'co.city', validator: _req, hint: context.t(_country == 'GE' ? 'co.cityGE' : 'co.cityAM'), name: 'city'),
            _field(_comment, 'co.comment', lines: 3),
            _section('3', context.t('co.paymentT')),
            Card(
              child: ListTile(
                leading: const Icon(Icons.payments_outlined, color: C.teal),
                title: Text(context.t('co.cash'), style: const TextStyle(fontWeight: FontWeight.w700)),
                subtitle: Text(context.t('co.cashText')),
                trailing: const Icon(Icons.check_circle, color: C.teal),
              ),
            ),
            const SizedBox(height: 6),
            Text(context.t('co.onlineSoon'), style: const TextStyle(color: C.muted, fontSize: 12)),
            if (widget.clinicId == null) ...[
              _section('', context.t('co.summary')),
              for (final l in cart.lines)
                Padding(
                  padding: const EdgeInsets.symmetric(vertical: 4),
                  child: Row(children: [
                    Expanded(child: Text('${l.product.name(lang)} × ${l.qty}')),
                    Text(l.product.price == null ? context.t('p.priceRequest') : formatPrice(l.product.price! * l.qty),
                        style: const TextStyle(fontWeight: FontWeight.w700)),
                  ]),
                ),
              const Divider(height: 24),
              Row(children: [
                Text(context.t('cart.total'), style: const TextStyle(fontSize: 17, fontWeight: FontWeight.w700)),
                const Spacer(),
                Text(formatPrice(cart.total), style: const TextStyle(fontSize: 20, fontWeight: FontWeight.w800)),
              ]),
            ],
            const SizedBox(height: 20),
            FilledButton(
              style: FilledButton.styleFrom(backgroundColor: C.lime, foregroundColor: C.ink, minimumSize: const Size(0, 54)),
              onPressed: _sending ? null : _submit,
              child: Text(_sending ? context.t('co.sending') : context.t('co.submit')),
            ),
            const SizedBox(height: 24),
          ],
        ]),
      ),
    );
  }

  Widget _authCard(BuildContext context) {
    return Card(
      color: C.mint,
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
          Text(context.t('qa.title'), style: const TextStyle(fontWeight: FontWeight.w800, fontSize: 16)),
          const SizedBox(height: 6),
          Text(context.t('qa.text'), style: const TextStyle(fontSize: 13)),
          const SizedBox(height: 12),
          FilledButton(onPressed: () => openAuth(context), child: Text(context.t('qa.login'))),
          const SizedBox(height: 8),
          OutlinedButton(
            style: OutlinedButton.styleFrom(backgroundColor: Colors.white),
            onPressed: () => openAuth(context, register: true),
            child: Text(context.t('qa.register')),
          ),
          if (widget.clinicId == null && !_guest) ...[
            const SizedBox(height: 4),
            TextButton(onPressed: () => setState(() => _guest = true), child: Text(context.t('app.guest'))),
          ],
        ]),
      ),
    );
  }

  Widget _signedIn(BuildContext context, String name, String email, bool verified) {
    return Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
      Row(children: [
        const Icon(Icons.check_circle, color: C.teal, size: 18),
        const SizedBox(width: 6),
        Expanded(child: Text('${context.t('qa.signedIn')} $name · $email', style: const TextStyle(fontSize: 13))),
      ]),
      if (!verified)
        Card(
          margin: const EdgeInsets.only(top: 10),
          color: const Color(0xFFFFF6E5),
          child: ListTile(
            leading: const Icon(Icons.phone_iphone, color: C.amber),
            title: Text(context.t('pv.title'), style: const TextStyle(fontWeight: FontWeight.w700)),
            subtitle: Text(context.t('a.verifyFirst')),
            trailing: TextButton(onPressed: () => showPhoneVerify(context, phone: _phone.text.trim()), child: Text(context.t('pv.send'))),
          ),
        ),
    ]);
  }

  Widget _section(String n, String title) => Padding(
        padding: const EdgeInsets.only(top: 22, bottom: 10),
        child: Row(children: [
          if (n.isNotEmpty) ...[
            CircleAvatar(radius: 13, backgroundColor: C.lime, child: Text(n, style: const TextStyle(color: C.ink, fontWeight: FontWeight.w800, fontSize: 13))),
            const SizedBox(width: 8),
          ],
          Text(title, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w800)),
        ]),
      );

  Widget _field(TextEditingController c, String label,
      {String? Function(String?)? validator, TextInputType? keyboard, String? hint, int lines = 1, String? name, List<String>? hints}) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 10),
      child: TextFormField(
        controller: c,
        keyboardType: keyboard,
        maxLines: lines,
        autofillHints: hints,
        validator: (v) => validator?.call(v) ?? (name != null ? _serverErrors[name] : null),
        decoration: InputDecoration(labelText: context.t(label), hintText: hint),
      ),
    );
  }
}

class DoneScreen extends StatelessWidget {
  const DoneScreen({super.key, required this.number, required this.phone});
  final String number;
  final String phone;
  @override
  Widget build(BuildContext context) {
    final signedIn = context.watch<Session>().signedIn;
    return Scaffold(
      appBar: AppBar(automaticallyImplyLeading: false),
      body: Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            const CircleAvatar(radius: 40, backgroundColor: C.lime, child: Icon(Icons.check_rounded, size: 46, color: C.ink)),
            const SizedBox(height: 20),
            Text(context.t('done.title'), textAlign: TextAlign.center, style: const TextStyle(fontSize: 24, fontWeight: FontWeight.w800)),
            const SizedBox(height: 10),
            Text(context.t('done.text'), style: const TextStyle(color: C.muted)),
            const SizedBox(height: 4),
            SelectableText(number, style: const TextStyle(fontSize: 26, fontWeight: FontWeight.w800, color: C.teal, letterSpacing: 1)),
            const SizedBox(height: 14),
            Text(context.t('done.next'), textAlign: TextAlign.center),
            const SizedBox(height: 28),
            FilledButton(
              onPressed: () {
                Navigator.of(context).popUntil((r) => r.isFirst);
                if (signedIn) Navigator.of(context).push(MaterialPageRoute(builder: (_) => const OrdersScreen()));
              },
              child: Text(signedIn ? context.t('a.orders') : context.t('done.home')),
            ),
          ]),
        ),
      ),
    );
  }
}
