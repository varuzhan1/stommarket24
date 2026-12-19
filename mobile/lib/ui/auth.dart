import 'dart:async';

import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../api.dart';
import '../state.dart';
import 'common.dart';

Future<bool?> openAuth(BuildContext context, {bool register = false}) =>
    Navigator.of(context).push<bool>(MaterialPageRoute(builder: (_) => AuthScreen(register: register)));

/// Sign in (e-mail or phone + password) and registration (customer or clinic owner).
class AuthScreen extends StatefulWidget {
  const AuthScreen({super.key, this.register = false});
  final bool register;
  @override
  State<AuthScreen> createState() => _AuthScreenState();
}

class _AuthScreenState extends State<AuthScreen> with SingleTickerProviderStateMixin {
  late final _tabs = TabController(length: 2, vsync: this, initialIndex: widget.register ? 1 : 0);
  final _loginForm = GlobalKey<FormState>();
  final _regForm = GlobalKey<FormState>();
  final _login = TextEditingController();
  final _password = TextEditingController();
  final _rName = TextEditingController();
  final _rEmail = TextEditingController();
  final _rPhone = TextEditingController();
  final _rPassword = TextEditingController();
  final _rClinic = TextEditingController();
  final _rAddress = TextEditingController();
  String _type = 'CUSTOMER';
  bool _busy = false;
  String? _loginError;
  String? _loginInfo;
  Map<String, String> _regErrors = {};

  @override
  void dispose() {
    _tabs.dispose();
    for (final c in [_login, _password, _rName, _rEmail, _rPhone, _rPassword, _rClinic, _rAddress]) {
      c.dispose();
    }
    super.dispose();
  }

  Future<void> _doLogin() async {
    setState(() => _loginError = null);
    if (!_loginForm.currentState!.validate()) return;
    setState(() => _busy = true);
    try {
      await context.read<Session>().login(_login.text, _password.text);
      if (mounted) Navigator.of(context).pop(true);
    } catch (e) {
      if (mounted) setState(() => _loginError = context.errorText(e));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _doRegister() async {
    setState(() => _regErrors = {});
    if (!_regForm.currentState!.validate()) return;
    setState(() => _busy = true);
    try {
      await context.read<Session>().register({
        'email': _rEmail.text.trim(),
        'password': _rPassword.text,
        'name': _rName.text.trim(),
        'phone': _rPhone.text.trim(),
        'account_type': _type,
        'clinic_name': _rClinic.text.trim(),
        'clinic_address': _rAddress.text.trim(),
      });
      if (mounted) Navigator.of(context).pop(true);
    } on ApiError catch (e) {
      if (!mounted) return;
      if (e.code == 'phone_taken' || e.code == 'email_taken') {
        // Already registered: switch to sign-in with the login filled in (no second account).
        setState(() {
          _login.text = e.code == 'phone_taken' ? _rPhone.text.trim() : _rEmail.text.trim();
          _loginInfo = context.errorText(e);
          _password.clear();
        });
        _tabs.animateTo(0);
      } else if (e.code == 'validation') {
        setState(() => _regErrors = e.fields.map((k, v) => MapEntry(k, switch ('$v') {
              'min_8' => context.tr('qa.f.password'),
              'required' => context.tr('co.required'),
              _ => k == 'email' ? context.tr('qa.f.email') : (k == 'phone' ? context.tr('qa.f.phone') : context.tr('a.invalid')),
            })));
        _regForm.currentState!.validate();
      } else {
        context.toast(context.errorText(e), error: true);
      }
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  String? _req(String? v) => (v ?? '').trim().isEmpty ? context.tr('co.required') : null;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(context.t('a.title')),
        bottom: TabBar(controller: _tabs, tabs: [Tab(text: context.t('a.login')), Tab(text: context.t('a.register'))]),
      ),
      body: TabBarView(controller: _tabs, children: [_loginTab(context), _registerTab(context)]),
    );
  }

  Widget _loginTab(BuildContext context) {
    return Form(
      key: _loginForm,
      child: ListView(padding: const EdgeInsets.all(20), children: [
        if (_loginInfo != null) _note(_loginInfo!, C.mint, C.teal),
        TextFormField(
          controller: _login,
          keyboardType: TextInputType.emailAddress,
          autofillHints: const [AutofillHints.username],
          validator: _req,
          decoration: InputDecoration(labelText: context.t('qa.loginPh'), prefixIcon: const Icon(Icons.person_outline)),
        ),
        const SizedBox(height: 12),
        TextFormField(
          controller: _password,
          obscureText: true,
          autofillHints: const [AutofillHints.password],
          validator: _req,
          onFieldSubmitted: (_) => _doLogin(),
          decoration: InputDecoration(labelText: context.t('qa.password'), prefixIcon: const Icon(Icons.lock_outline)),
        ),
        if (_loginError != null) Padding(padding: const EdgeInsets.only(top: 12), child: Text(_loginError!, style: const TextStyle(color: C.red))),
        const SizedBox(height: 20),
        FilledButton(onPressed: _busy ? null : _doLogin, child: Text(context.t('qa.loginBtn'))),
      ]),
    );
  }

  Widget _registerTab(BuildContext context) {
    Widget field(TextEditingController c, String label, String key,
            {String? Function(String?)? validator, TextInputType? keyboard, bool obscure = false, String? hint}) =>
        Padding(
          padding: const EdgeInsets.only(bottom: 12),
          child: TextFormField(
            controller: c,
            keyboardType: keyboard,
            obscureText: obscure,
            validator: (v) => validator?.call(v) ?? _regErrors[key],
            decoration: InputDecoration(labelText: label, hintText: hint),
          ),
        );
    return Form(
      key: _regForm,
      child: ListView(padding: const EdgeInsets.all(20), children: [
        Row(children: [
          Expanded(child: _typeCard('CUSTOMER', Icons.person_outline, context.t('a.typeCustomer'), context.t('a.typeCustomerHint'))),
          const SizedBox(width: 10),
          Expanded(child: _typeCard('CLINIC_OWNER', Icons.local_hospital_outlined, context.t('a.typeOwner'), context.t('a.typeOwnerHint'))),
        ]),
        const SizedBox(height: 16),
        field(_rName, context.t('a.name'), 'name', validator: _req),
        field(_rEmail, context.t('a.email'), 'email', validator: _req, keyboard: TextInputType.emailAddress),
        field(_rPhone, context.t('a.phone'), 'phone', validator: _req, keyboard: TextInputType.phone, hint: '+374 XX XXX XXX'),
        field(_rPassword, context.t('qa.newPassword'), 'password',
            obscure: true, validator: (v) => (v ?? '').length < 8 ? context.tr('qa.f.password') : null),
        const SizedBox(height: 4),
        Text(context.t('a.clinicOptional'), style: const TextStyle(color: C.muted, fontSize: 12)),
        const SizedBox(height: 10),
        field(_rClinic, context.t('a.clinicName'), 'clinic_name'),
        field(_rAddress, context.t('a.clinicAddress'), 'clinic_address'),
        const SizedBox(height: 8),
        FilledButton(onPressed: _busy ? null : _doRegister, child: Text(context.t('qa.registerBtn'))),
      ]),
    );
  }

  Widget _typeCard(String type, IconData icon, String title, String hint) {
    final sel = _type == type;
    return InkWell(
      borderRadius: BorderRadius.circular(16),
      onTap: () => setState(() => _type = type),
      child: Container(
        padding: const EdgeInsets.all(12),
        decoration: BoxDecoration(
          color: sel ? C.mint : Colors.white,
          borderRadius: BorderRadius.circular(16),
          border: Border.all(color: sel ? C.teal : C.line, width: sel ? 2 : 1),
        ),
        child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Icon(icon, color: C.teal),
          const SizedBox(height: 6),
          Text(title, style: const TextStyle(fontWeight: FontWeight.w700)),
          Text(hint, style: const TextStyle(color: C.muted, fontSize: 12)),
        ]),
      ),
    );
  }

  Widget _note(String text, Color bg, Color fg) => Container(
        margin: const EdgeInsets.only(bottom: 14),
        padding: const EdgeInsets.all(12),
        decoration: BoxDecoration(color: bg, borderRadius: BorderRadius.circular(12)),
        child: Text(text, style: TextStyle(color: fg, fontWeight: FontWeight.w600)),
      );
}

/* ---------------- Phone confirmation (NEW -> VERIFIED) ---------------- */

/// Bottom sheet: send an SMS code, enter it. Returns true when the phone is confirmed.
Future<bool?> showPhoneVerify(BuildContext context, {String phone = ''}) => showModalBottomSheet<bool>(
      context: context,
      useRootNavigator: true,
      isScrollControlled: true,
      showDragHandle: true,
      // The sheet's own context: it rebuilds when the keyboard opens, so the phone field stays above the keyboard.
      builder: (ctx) => Padding(
        padding: EdgeInsets.only(bottom: MediaQuery.viewInsetsOf(ctx).bottom),
        child: _PhoneVerify(phone: phone),
      ),
    );

class _PhoneVerify extends StatefulWidget {
  const _PhoneVerify({required this.phone});
  final String phone;
  @override
  State<_PhoneVerify> createState() => _PhoneVerifyState();
}

class _PhoneVerifyState extends State<_PhoneVerify> {
  late final _phone = TextEditingController(text: widget.phone);
  final _code = TextEditingController();
  bool _sent = false;
  bool _busy = false;
  String? _error;
  String? _devCode;
  int _wait = 0;
  Timer? _timer;

  @override
  void dispose() {
    _timer?.cancel();
    _phone.dispose();
    _code.dispose();
    super.dispose();
  }

  void _countdown(int s) {
    _timer?.cancel();
    setState(() => _wait = s);
    _timer = Timer.periodic(const Duration(seconds: 1), (t) {
      if (!mounted) return t.cancel();
      setState(() => _wait--);
      if (_wait <= 0) t.cancel();
    });
  }

  String _err(ApiError e) {
    final a = context.read<AppState>();
    if (e.isNetwork) return a.t('app.netError');
    return switch (e.code) {
      'invalid_code' => a.t('pv.invalid', {'n': e.data['attempts_left']}),
      'resend_too_soon' || 'too_many_codes' => a.t('pv.wait', {'n': e.data['retry_after']}),
      'validation' => a.t('co.invalidPhone'),
      'code_expired' || 'too_many_attempts' || 'no_active_code' || 'phone_taken' || 'already_verified' => a.t('pv.${e.code}'),
      _ => a.t('app.error'),
    };
  }

  Future<void> _send() async {
    setState(() {
      _busy = true;
      _error = null;
    });
    final session = context.read<Session>();
    try {
      final r = await context.api.post('/account/phone/send', {'phone': _phone.text.trim()});
      setState(() {
        _sent = true;
        _devCode = r['dev_code']?.toString();
      });
      _countdown((r['resend_in'] as num?)?.toInt() ?? 60);
    } on ApiError catch (e) {
      if (e.code == 'already_verified') {
        await session.refresh();
        if (mounted) Navigator.pop(context, true);
        return;
      }
      setState(() => _error = _err(e));
      if (e.data is Map && e.data['retry_after'] is num) _countdown((e.data['retry_after'] as num).toInt());
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _verify() async {
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      final r = await context.api.post('/account/phone/verify', {'code': _code.text.trim()});
      if (!mounted) return;
      context.read<Session>().setProfile(r);
      context.toast('${context.tr('pv.done')} ${r['phone'] ?? ''}');
      Navigator.pop(context, true);
    } on ApiError catch (e) {
      setState(() => _error = _err(e));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return SafeArea(
      child: Padding(
        padding: const EdgeInsets.fromLTRB(20, 0, 20, 20),
        child: Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.stretch, children: [
          Text(context.t('pv.title'), style: const TextStyle(fontSize: 20, fontWeight: FontWeight.w800)),
          const SizedBox(height: 6),
          Text(context.t('pv.text'), style: const TextStyle(color: C.muted)),
          const SizedBox(height: 16),
          TextField(
            controller: _phone,
            keyboardType: TextInputType.phone,
            enabled: !_sent,
            decoration: InputDecoration(labelText: context.t('co.phone'), hintText: '+374 XX XXX XXX', prefixIcon: const Icon(Icons.phone_outlined)),
          ),
          if (_sent) ...[
            const SizedBox(height: 12),
            TextField(
              controller: _code,
              autofocus: true,
              keyboardType: TextInputType.number,
              maxLength: 6,
              autofillHints: const [AutofillHints.oneTimeCode],
              onSubmitted: (_) => _verify(),
              decoration: InputDecoration(labelText: context.t('pv.code'), counterText: ''),
            ),
            if (_devCode != null)
              Padding(padding: const EdgeInsets.only(top: 6), child: Text('${context.t('pv.dev')} $_devCode', style: const TextStyle(color: C.amber, fontSize: 12))),
          ],
          if (_error != null) Padding(padding: const EdgeInsets.only(top: 10), child: Text(_error!, style: const TextStyle(color: C.red))),
          const SizedBox(height: 16),
          if (!_sent)
            FilledButton(onPressed: _busy || _wait > 0 ? null : _send, child: Text(_wait > 0 ? '${context.t('pv.send')} ($_wait)' : context.t('pv.send')))
          else ...[
            FilledButton(onPressed: _busy ? null : _verify, child: Text(context.t('pv.verify'))),
            TextButton(
              onPressed: _busy || _wait > 0 ? null : _send,
              child: Text(_wait > 0 ? '${context.t('pv.resend')} ($_wait)' : context.t('pv.resend')),
            ),
          ],
        ]),
      ),
    );
  }
}
