import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';
import 'package:url_launcher/url_launcher.dart';

import '../api.dart';
import '../models.dart';
import '../state.dart';
import 'auth.dart';
import 'catalog.dart';
import 'common.dart';

void _push(BuildContext context, Widget screen) => Navigator.of(context).push(MaterialPageRoute(builder: (_) => screen));

class AccountTab extends StatelessWidget {
  const AccountTab({super.key});

  @override
  Widget build(BuildContext context) {
    final session = context.watch<Session>();
    final p = session.profile;
    return Scaffold(
      appBar: AppBar(title: Text(context.t('a.title')), actions: const [LangButton(), SizedBox(width: 8)]),
      body: RefreshIndicator(
        onRefresh: () async {
          if (p != null) await session.refresh().catchError((_) => session.profile!);
        },
        child: ListView(padding: const EdgeInsets.all(16), children: [
          if (p == null) ..._signedOut(context) else ..._signedIn(context, session, p),
          const SizedBox(height: 16),
          Card(
            child: Column(children: [
              if (p?.isAdmin == true)
                ListTile(
                  leading: const Icon(Icons.admin_panel_settings_outlined),
                  title: Text(context.t('app.adminPanel')),
                  subtitle: Text(context.t('app.adminPanelHint')),
                  onTap: () => launchUrl(Uri.parse('${context.api.base}/admin/'), mode: LaunchMode.externalApplication),
                ),
              ListTile(
                leading: const Icon(Icons.local_shipping_outlined),
                title: Text(context.t('delivery.title')),
                onTap: () => _push(context, const DeliveryScreen()),
              ),
              if (p == null)
                ListTile(
                  leading: const Icon(Icons.search),
                  title: Text(context.t('track.title')),
                  onTap: () => _push(context, const TrackScreen()),
                ),
              ListTile(
                leading: const Icon(Icons.privacy_tip_outlined),
                title: Text(context.t('app.privacy')),
                onTap: () => launchUrl(Uri.parse('${context.api.base}/privacy.html'), mode: LaunchMode.externalApplication),
              ),
              ListTile(
                leading: const Icon(Icons.photo_camera_outlined),
                title: const Text('Instagram @stommarket24_'),
                onTap: () => launchUrl(Uri.parse(instagramUrl), mode: LaunchMode.externalApplication),
              ),
            ]),
          ),
          if (p != null) ...[
            const SizedBox(height: 16),
            OutlinedButton.icon(
              onPressed: () => session.logout(),
              icon: const Icon(Icons.logout),
              label: Text(context.t('a.logout')),
            ),
            TextButton(
              style: TextButton.styleFrom(foregroundColor: C.red),
              onPressed: () => _deleteAccount(context),
              child: Text(context.t('app.deleteAccount')),
            ),
          ],
        ]),
      ),
    );
  }

  List<Widget> _signedOut(BuildContext context) => [
        Card(
          color: C.mint,
          child: Padding(
            padding: const EdgeInsets.all(18),
            child: Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
              const Icon(Icons.account_circle_outlined, size: 44, color: C.teal),
              const SizedBox(height: 8),
              Text(context.t('app.signInPrompt'), style: const TextStyle(fontSize: 15)),
              const SizedBox(height: 14),
              FilledButton(onPressed: () => openAuth(context), child: Text(context.t('qa.login'))),
              const SizedBox(height: 8),
              OutlinedButton(onPressed: () => openAuth(context, register: true), child: Text(context.t('qa.register'))),
            ]),
          ),
        ),
      ];

  List<Widget> _signedIn(BuildContext context, Session session, Profile p) => [
        Card(
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Row(children: [
              CircleAvatar(
                radius: 26,
                backgroundColor: C.lime,
                child: const Icon(Icons.person, color: C.ink, size: 28),
              ),
              const SizedBox(width: 14),
              Expanded(
                // The person's name is not shown here (it is only needed in the profile form and on orders).
                child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
                  Text(p.email, style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w800)),
                  if (p.phone.isNotEmpty) Text(p.phone, style: const TextStyle(color: C.muted, fontSize: 13)),
                  const SizedBox(height: 6),
                  _statusBadge(context, p),
                ]),
              ),
            ]),
          ),
        ),
        if (!p.verified)
          Padding(
            padding: const EdgeInsets.only(top: 10),
            child: FilledButton.icon(
              style: FilledButton.styleFrom(backgroundColor: C.amber),
              onPressed: () => showPhoneVerify(context, phone: p.phone),
              icon: const Icon(Icons.phone_iphone),
              label: Text(context.t('app.verifyNow')),
            ),
          ),
        const SizedBox(height: 16),
        Card(
          child: Column(children: [
            ListTile(
              leading: const Icon(Icons.receipt_long_outlined),
              title: Text(context.t('a.orders')),
              trailing: const Icon(Icons.chevron_right),
              onTap: () => _push(context, const OrdersScreen()),
            ),
            ListTile(
              leading: badgeIcon(Icons.notifications_outlined, session.unread),
              title: Text(context.t('a.notifications')),
              trailing: const Icon(Icons.chevron_right),
              onTap: () => _push(context, const NotificationsScreen()),
            ),
            ListTile(
              leading: const Icon(Icons.badge_outlined),
              title: Text(context.t('a.profile')),
              trailing: const Icon(Icons.chevron_right),
              onTap: () => _push(context, const ProfileScreen()),
            ),
          ]),
        ),
        if (p.clinics.isNotEmpty || p.isClinicOwner) ...[
          SectionTitle(context.t('app.myClinics')),
          Card(
            child: Column(children: [
              for (final c in p.clinics)
                ListTile(
                  leading: const Icon(Icons.local_hospital_outlined, color: C.teal),
                  title: Text(c.name, style: const TextStyle(fontWeight: FontWeight.w600)),
                  subtitle: Text(context.t(c.isOwner ? 'a.owner' : 'a.doctor')),
                  trailing: const Icon(Icons.chevron_right),
                  onTap: () => _push(context, ClinicScreen(clinicId: c.id)),
                ),
              if (p.isClinicOwner)
                ListTile(
                  leading: const Icon(Icons.add_circle_outline),
                  title: Text(context.t('a.newClinic')),
                  onTap: () => _createClinic(context),
                ),
            ]),
          ),
        ],
      ];

  Widget _statusBadge(BuildContext context, Profile p) {
    final color = p.verified ? C.teal : C.amber;
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
      decoration: BoxDecoration(color: color.withValues(alpha: .12), borderRadius: BorderRadius.circular(20)),
      child: Row(mainAxisSize: MainAxisSize.min, children: [
        Icon(p.verified ? Icons.check : Icons.phone_iphone, size: 14, color: color),
        const SizedBox(width: 4),
        Text(context.t('st.${p.status}'), style: TextStyle(color: color, fontSize: 12, fontWeight: FontWeight.w700)),
      ]),
    );
  }

  /// Account deletion inside the app (App Store requirement). The server asks for the password.
  Future<void> _deleteAccount(BuildContext context) async {
    final pw = TextEditingController();
    final ok = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(ctx.t('app.deleteAccount')),
        content: Column(mainAxisSize: MainAxisSize.min, children: [
          Text(ctx.t('app.deleteText')),
          const SizedBox(height: 12),
          TextField(controller: pw, obscureText: true, autofocus: true, decoration: InputDecoration(labelText: ctx.t('qa.password'))),
        ]),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: Text(ctx.t('app.cancel'))),
          FilledButton(
            style: FilledButton.styleFrom(backgroundColor: C.red),
            onPressed: () => Navigator.pop(ctx, true),
            child: Text(ctx.t('app.deleteAccount')),
          ),
        ],
      ),
    );
    if (ok != true || !context.mounted) return;
    final session = context.read<Session>();
    try {
      await context.api.post('/account/delete', {'password': pw.text});
      await session.logout();
      if (context.mounted) context.toast(context.tr('app.deleted'));
    } on ApiError catch (e) {
      if (context.mounted) context.toast(e.code == 'invalid_password' ? context.tr('app.badPassword') : context.errorText(e), error: true);
    }
  }

  Future<void> _createClinic(BuildContext context) async {
    final c = TextEditingController();
    final name = await showDialog<String>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(ctx.t('a.newClinic')),
        content: TextField(controller: c, autofocus: true, decoration: InputDecoration(labelText: ctx.t('a.clinicName'))),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: Text(ctx.t('app.cancel'))),
          FilledButton(onPressed: () => Navigator.pop(ctx, c.text.trim()), child: Text(ctx.t('a.create'))),
        ],
      ),
    );
    if (name == null || name.isEmpty || !context.mounted) return;
    try {
      await context.api.post('/clinics', {'name': name});
      if (context.mounted) await context.read<Session>().refresh();
    } catch (e) {
      if (context.mounted) context.toast(context.errorText(e), error: true);
    }
  }
}

/* ---------------- Profile ---------------- */

class ProfileScreen extends StatefulWidget {
  const ProfileScreen({super.key});
  @override
  State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  late final Profile _p = context.read<Session>().profile!;
  late final _name = TextEditingController(text: _p.name);
  late final _clinic = TextEditingController(text: _p.clinicName);
  late final _address = TextEditingController(text: _p.clinicAddress);
  bool _busy = false;

  @override
  void dispose() {
    _name.dispose();
    _clinic.dispose();
    _address.dispose();
    super.dispose();
  }

  Future<void> _save() async {
    setState(() => _busy = true);
    try {
      final r = await context.api.patch('/account/me', {'name': _name.text.trim(), 'clinic_name': _clinic.text.trim(), 'clinic_address': _address.text.trim()});
      if (!mounted) return;
      context.read<Session>().setProfile(r);
      context.toast(context.tr('a.saved'));
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final p = context.watch<Session>().profile;
    if (p == null) return const Scaffold();
    return Scaffold(
      appBar: AppBar(title: Text(context.t('a.profile'))),
      body: ListView(padding: const EdgeInsets.all(16), children: [
        TextField(controller: _name, decoration: InputDecoration(labelText: context.t('a.name'))),
        const SizedBox(height: 12),
        TextField(enabled: false, controller: TextEditingController(text: p.email), decoration: InputDecoration(labelText: context.t('a.email'))),
        const SizedBox(height: 12),
        Card(
          child: ListTile(
            leading: Icon(p.verified ? Icons.verified : Icons.phone_iphone, color: p.verified ? C.teal : C.amber),
            title: Text(p.phone.isEmpty ? '—' : p.phone),
            subtitle: Text(context.t('st.${p.status}')),
            trailing: TextButton(
              onPressed: () => showPhoneVerify(context, phone: p.verified ? '' : p.phone),
              child: Text(p.verified ? context.t('a.phoneChange') : context.t('app.verifyNow')),
            ),
          ),
        ),
        const SizedBox(height: 16),
        Text(context.t('a.clinicOptional'), style: const TextStyle(color: C.muted, fontSize: 12)),
        const SizedBox(height: 10),
        TextField(controller: _clinic, decoration: InputDecoration(labelText: context.t('a.clinicName'))),
        const SizedBox(height: 12),
        TextField(controller: _address, decoration: InputDecoration(labelText: context.t('a.clinicAddress'))),
        const SizedBox(height: 20),
        FilledButton(onPressed: _busy ? null : _save, child: Text(context.t('a.save'))),
      ]),
    );
  }
}

/* ---------------- Orders ---------------- */

class OrdersScreen extends StatelessWidget {
  const OrdersScreen({super.key, this.clinicId, this.title});
  final int? clinicId;
  final String? title;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text(title ?? context.t('a.orders'))),
      body: Loader<List<OrderSummary>>(
        load: () async {
          final r = await context.api.get(clinicId == null ? '/account/orders' : '/clinics/$clinicId/orders');
          return (r as List).map((e) => OrderSummary(Map<String, dynamic>.from(e))).toList();
        },
        builder: (context, orders, reload) {
          if (orders.isEmpty) return EmptyBox(icon: Icons.receipt_long_outlined, title: context.t('a.noOrders'));
          return RefreshIndicator(
            onRefresh: reload,
            child: ListView.separated(
              padding: const EdgeInsets.all(16),
              itemCount: orders.length,
              separatorBuilder: (_, _) => const SizedBox(height: 10),
              itemBuilder: (context, i) => OrderCard(orders[i]),
            ),
          );
        },
      ),
    );
  }
}

class OrderCard extends StatelessWidget {
  const OrderCard(this.o, {super.key});
  final OrderSummary o;
  @override
  Widget build(BuildContext context) {
    final items = o.items;
    return Card(
      child: ExpansionTile(
        shape: const Border(),
        tilePadding: const EdgeInsets.symmetric(horizontal: 14, vertical: 4),
        title: Row(children: [
          Expanded(child: Text(o.number, style: const TextStyle(fontWeight: FontWeight.w800))),
          StatusPill(o.status),
        ]),
        subtitle: Padding(
          padding: const EdgeInsets.only(top: 4),
          child: Text('${formatDate(o.createdAt)} · ${formatPrice(o.total)}${o.hasPriceRequests ? ' + ${context.t('a.onRequest')}' : ''}'),
        ),
        childrenPadding: const EdgeInsets.fromLTRB(14, 0, 14, 14),
        expandedCrossAxisAlignment: CrossAxisAlignment.start,
        children: [
          for (final it in items)
            Padding(
              padding: const EdgeInsets.symmetric(vertical: 3),
              child: Row(children: [
                Expanded(child: Text('${it.name} × ${it.qty}')),
                Text(it.price == null ? context.t('a.onRequest') : formatPrice(it.price! * it.qty), style: const TextStyle(fontWeight: FontWeight.w600)),
              ]),
            ),
          const Divider(),
          if (o.clinic.isNotEmpty) Text(o.clinic, style: const TextStyle(fontWeight: FontWeight.w600)),
          Text([o.city, o.address].where((s) => s.isNotEmpty).join(', '), style: const TextStyle(color: C.muted)),
          const SizedBox(height: 4),
          Text(context.t('a.cash'), style: const TextStyle(color: C.muted, fontSize: 12)),
        ],
      ),
    );
  }
}

/// Order status for guests: order number + the phone used at checkout.
class TrackScreen extends StatefulWidget {
  const TrackScreen({super.key});
  @override
  State<TrackScreen> createState() => _TrackScreenState();
}

class _TrackScreenState extends State<TrackScreen> {
  final _number = TextEditingController();
  final _phone = TextEditingController();
  OrderSummary? _order;
  String? _error;
  bool _busy = false;

  Future<void> _check() async {
    setState(() {
      _busy = true;
      _error = null;
      _order = null;
    });
    try {
      final r = await context.api.get('/orders/${Uri.encodeComponent(_number.text.trim().toUpperCase())}', query: {'phone': _phone.text.trim()});
      setState(() => _order = OrderSummary(Map<String, dynamic>.from(r)));
    } on ApiError catch (e) {
      if (mounted) setState(() => _error = e.status == 404 ? context.tr('track.notFound') : context.errorText(e));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text(context.t('track.title'))),
      body: ListView(padding: const EdgeInsets.all(16), children: [
        TextField(controller: _number, textCapitalization: TextCapitalization.characters, decoration: InputDecoration(labelText: context.t('track.number'), hintText: 'SM241206-ABCD')),
        const SizedBox(height: 12),
        TextField(controller: _phone, keyboardType: TextInputType.phone, decoration: InputDecoration(labelText: context.t('track.phone'))),
        const SizedBox(height: 16),
        FilledButton(onPressed: _busy ? null : _check, child: Text(context.t('track.check'))),
        if (_error != null) Padding(padding: const EdgeInsets.only(top: 16), child: Text(_error!, style: const TextStyle(color: C.red))),
        if (_order != null) Padding(padding: const EdgeInsets.only(top: 16), child: OrderCard(_order!)),
      ]),
    );
  }
}

class DeliveryScreen extends StatelessWidget {
  const DeliveryScreen({super.key});
  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: Text(context.t('delivery.title'))),
        body: ListView(padding: const EdgeInsets.all(20), children: [
          const Icon(Icons.local_shipping_outlined, size: 48, color: C.teal),
          const SizedBox(height: 12),
          Text(context.t('delivery.text'), style: const TextStyle(fontSize: 16, height: 1.5)),
        ]),
      );
}

/* ---------------- Notifications and invitations ---------------- */

class NotificationsScreen extends StatefulWidget {
  const NotificationsScreen({super.key});
  @override
  State<NotificationsScreen> createState() => _NotificationsScreenState();
}

class _NotificationsScreenState extends State<NotificationsScreen> {
  int _rev = 0;

  Future<void> _answer(int invitationId, bool accept) async {
    try {
      await context.api.post('/account/invitations/$invitationId/${accept ? 'accept' : 'decline'}');
      if (!mounted) return;
      await context.read<Session>().refresh(); // new clinic appears in the profile
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    }
    if (mounted) setState(() => _rev++);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text(context.t('a.notifications'))),
      body: Loader<Map<String, dynamic>>(
        key: ValueKey(_rev),
        load: () async {
          final api = context.api;
          final session = context.read<Session>();
          final r = Map<String, dynamic>.from(await api.get('/account/notifications'));
          // Opening the list marks everything as read (pending invitations stay answerable).
          if ((r['unread'] as num? ?? 0) > 0) {
            api.post('/account/notifications/read-all').then((_) => session.refreshUnread(), onError: (_) {});
          }
          return r;
        },
        builder: (context, data, reload) {
          final items = (data['items'] as List).cast<Map>();
          if (items.isEmpty) return EmptyBox(icon: Icons.notifications_none, title: context.t('a.noNotes'));
          return RefreshIndicator(
            onRefresh: reload,
            child: ListView.separated(
              padding: const EdgeInsets.all(16),
              itemCount: items.length,
              separatorBuilder: (_, _) => const SizedBox(height: 10),
              itemBuilder: (context, i) => _note(context, items[i]),
            ),
          );
        },
      ),
    );
  }

  Widget _note(BuildContext context, Map n) {
    final type = '${n['type']}';
    final text = context.t('a.n_$type').replaceAll('{a}', '${n['actor_name'] ?? ''}').replaceAll('{c}', '${n['clinic_name'] ?? ''}');
    final inv = n['invitation'] as Map?;
    final pending = inv != null && inv['status'] == 'PENDING' && type == 'CLINIC_INVITATION';
    final icon = switch (type) {
      'CLINIC_INVITATION' => Icons.group_add_outlined,
      'INVITATION_ACCEPTED' => Icons.check_circle_outline,
      'INVITATION_DECLINED' => Icons.cancel_outlined,
      _ => Icons.logout,
    };
    return Card(
      color: n['read'] == true ? Colors.white : C.mint,
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Row(crossAxisAlignment: CrossAxisAlignment.start, children: [
            Icon(icon, color: C.teal),
            const SizedBox(width: 10),
            Expanded(child: Text(text)),
          ]),
          const SizedBox(height: 6),
          Row(children: [
            Text(formatDate(DateTime.tryParse('${n['created_at']}')), style: const TextStyle(color: C.muted, fontSize: 12)),
            const Spacer(),
            if (inv != null && !pending && type == 'CLINIC_INVITATION')
              Text(context.t('a.inv.${inv['status']}'), style: const TextStyle(color: C.muted, fontSize: 12, fontWeight: FontWeight.w600)),
          ]),
          if (pending) ...[
            const SizedBox(height: 10),
            Row(children: [
              Expanded(child: FilledButton(onPressed: () => _answer((inv['id'] as num).toInt(), true), child: Text(context.t('a.accept')))),
              const SizedBox(width: 10),
              Expanded(child: OutlinedButton(onPressed: () => _answer((inv['id'] as num).toInt(), false), child: Text(context.t('a.decline')))),
            ]),
          ],
        ]),
      ),
    );
  }
}

/* ---------------- Clinic: members, invitations, orders ---------------- */

class ClinicScreen extends StatefulWidget {
  const ClinicScreen({super.key, required this.clinicId});
  final int clinicId;
  @override
  State<ClinicScreen> createState() => _ClinicScreenState();
}

class _ClinicScreenState extends State<ClinicScreen> {
  int _rev = 0;
  final _q = TextEditingController();
  List<Map>? _found;
  bool _searching = false;

  String get _base => '/clinics/${widget.clinicId}';

  @override
  void dispose() {
    _q.dispose();
    super.dispose();
  }

  Future<(Map<String, dynamic>, List<Map>)> _load() async {
    final api = context.api;
    final c = Map<String, dynamic>.from(await api.get(_base));
    final invs = c['my_role'] == 'OWNER' ? ((await api.get('$_base/invitations')) as List).cast<Map>() : <Map>[];
    return (c, invs);
  }

  Future<void> _act(Future<dynamic> Function() call, {String? ok}) async {
    try {
      await call();
      if (ok != null && mounted) context.toast(ok);
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    }
    if (mounted) setState(() => _rev++);
  }

  Future<void> _search() async {
    if (_q.text.trim().isEmpty) return;
    setState(() => _searching = true);
    try {
      final r = await context.api.get('$_base/user-search', query: {'q': _q.text.trim()});
      setState(() => _found = (r as List).cast<Map>());
    } catch (e) {
      if (mounted) context.toast(context.errorText(e), error: true);
    } finally {
      if (mounted) setState(() => _searching = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final name = context.watch<Session>().profile?.clinics.where((c) => c.id == widget.clinicId).firstOrNull?.name ?? '';
    return Scaffold(
      appBar: AppBar(title: Text(name)),
      body: Loader<(Map<String, dynamic>, List<Map>)>(
      key: ValueKey(_rev),
      load: _load,
      builder: (context, data, reload) {
        final (c, invitations) = data;
        final owner = c['my_role'] == 'OWNER';
        final members = (c['members'] as List).cast<Map>();
        final pending = invitations.where((i) => i['status'] == 'PENDING').toList();
        return RefreshIndicator(
            onRefresh: reload,
            child: ListView(padding: const EdgeInsets.all(16), children: [
              Card(
                child: Column(children: [
                  if (owner)
                    ListTile(
                      leading: const Icon(Icons.receipt_long_outlined),
                      title: Text(context.t('a.clinicOrders')),
                      trailing: const Icon(Icons.chevron_right),
                      onTap: () => _push(context, OrdersScreen(clinicId: widget.clinicId, title: context.tr('a.clinicOrders'))),
                    ),
                  ListTile(
                    leading: const Icon(Icons.info_outline),
                    title: Text(context.t(owner ? 'a.owner' : 'a.doctor')),
                    subtitle: Text(owner ? context.t('a.typeOwnerHint') : context.t('a.onlyOwner')),
                  ),
                ]),
              ),
              SectionTitle('${context.t('a.members')} (${members.length})'),
              Card(
                child: Column(children: [
                  for (final m in members)
                    ListTile(
                      leading: CircleAvatar(backgroundColor: C.mint, child: Text('${m['name']}'.characters.firstOrNull?.toUpperCase() ?? '?')),
                      title: Text('${m['name']}'),
                      subtitle: Text('${context.t(m['role'] == 'OWNER' ? 'a.owner' : 'a.doctor')} · ${m['email']}'),
                      trailing: owner && m['role'] != 'OWNER'
                          ? IconButton(
                              tooltip: context.t('a.remove'),
                              icon: const Icon(Icons.person_remove_outlined),
                              onPressed: () async {
                                final yes = await _confirm(context, context.tr('app.removeMember'));
                                if (yes == true) _act(() => context.api.delete('$_base/members/${m['user_id']}'));
                              })
                          : null,
                    ),
                ]),
              ),
              if (owner) ...[
                SectionTitle(context.t('a.invite')),
                Text(context.t('a.searchHint'), style: const TextStyle(color: C.muted, fontSize: 12)),
                const SizedBox(height: 8),
                Row(children: [
                  Expanded(
                    child: TextField(
                      controller: _q,
                      textInputAction: TextInputAction.search,
                      onSubmitted: (_) => _search(),
                      decoration: InputDecoration(hintText: context.t('a.searchPh')),
                    ),
                  ),
                  const SizedBox(width: 8),
                  FilledButton(onPressed: _searching ? null : _search, child: Text(context.t('a.find'))),
                ]),
                if (_found != null) ...[
                  const SizedBox(height: 8),
                  if (_found!.isEmpty)
                    Padding(padding: const EdgeInsets.all(8), child: Text(context.t('a.notFound'), style: const TextStyle(color: C.muted)))
                  else
                    Card(
                      child: Column(children: [
                        for (final u in _found!)
                          ListTile(
                            title: Text('${u['name']}'),
                            subtitle: Text('${u['email']}'),
                            trailing: u['member'] == true
                                ? Text(context.t('a.isMember'), style: const TextStyle(color: C.muted))
                                : u['invitation_status'] == 'PENDING'
                                    ? Text(context.t('a.inv.PENDING'), style: const TextStyle(color: C.muted))
                                    : FilledButton(
                                        onPressed: () => _act(() async {
                                          await context.api.post('$_base/invitations', {'user_id': u['id']});
                                          _found = null;
                                          _q.clear();
                                        }, ok: context.tr('a.invited')),
                                        child: Text(context.t('a.sendInvite')),
                                      ),
                          ),
                      ]),
                    ),
                ],
                if (pending.isNotEmpty) ...[
                  SectionTitle(context.t('a.invitations')),
                  Card(
                    child: Column(children: [
                      for (final i in pending)
                        ListTile(
                          title: Text('${i['invitee']?['name'] ?? ''}'),
                          subtitle: Text('${i['invitee']?['email'] ?? ''} · ${context.t('a.inv.PENDING')}'),
                          trailing: TextButton(
                            onPressed: () => _act(() => context.api.delete('$_base/invitations/${i['id']}')),
                            child: Text(context.t('a.cancelInv')),
                          ),
                        ),
                    ]),
                  ),
                ],
              ],
              const SizedBox(height: 24),
            ]),
        );
      },
      ),
    );
  }
}

Future<bool?> _confirm(BuildContext context, String text) => showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        content: Text(text),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: Text(ctx.t('app.cancel'))),
          FilledButton(onPressed: () => Navigator.pop(ctx, true), child: Text(ctx.t('a.remove'))),
        ],
      ),
    );
